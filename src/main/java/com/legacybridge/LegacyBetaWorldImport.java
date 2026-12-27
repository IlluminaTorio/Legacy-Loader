package com.legacybridge;

import com.mojang.nbt.NbtIo;
import com.mojang.nbt.tags.*;
import net.minecraft.core.block.*;
import net.minecraft.core.block.entity.TileEntityDispatcher;
import net.minecraft.core.entity.EntityDispatcher;
import net.minecraft.core.item.*;
import net.minecraft.core.item.block.ItemBlock;
import net.minecraft.core.util.collection.NamespaceID;
import net.minecraft.core.world.Dimension;
import net.minecraft.core.world.save.DimensionData;
import net.minecraft.core.world.save.conversion.ChunkConverter;
import net.minecraft.core.world.save.mcregion.RegionFile;
import net.minecraft.core.world.settings.WorldConfiguration;
import net.minecraft.core.world.type.WorldTypeGroups;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;
import java.util.zip.*;



public final class LegacyBetaWorldImport {
  private static final String MAP="legacybridge-beta-import.properties", EXT="LegacyBridgeNativeStack", MARK="LegacyBridgeBetaImport";
  private static final Pattern REGION=Pattern.compile("r\\.(-?\\d+)\\.(-?\\d+)\\.mcr"), DIM=Pattern.compile("DIM(-?\\d+)");
  private LegacyBetaWorldImport(){}
  public static boolean needsImport(Path directory)throws IOException{
    Path main=directory.resolve("level.dat"),backup=directory.resolve("level.dat_old");
    CompoundTag level;
    try{
      if(Files.isRegularFile(main))level=read(main).getCompound("Data");
      else if(Files.isRegularFile(backup))level=read(backup).getCompound("Data");
      else return false;
    }catch(IOException bad){
      if(Files.isRegularFile(backup))level=read(backup).getCompound("Data");
      else throw bad;
    }
    return level!=null && level.containsKey("version") && level.getInteger("version")==19132;
  }


  public static CompoundTag nativeStackTag(CompoundTag old){
    if(old==null||!old.getBoolean(MARK))return old;
    CompoundTag extra=old.getCompound(EXT);
    if(extra==null)throw new IllegalStateException("Missing imported item identity");
    Item it;try{it=Item.itemsMap.get(NamespaceID.fromPool(extra.getString("Item")));}catch(Exception bad){throw new IllegalStateException("Invalid imported item identity",bad);}
    if(!registered(it))throw new IllegalStateException("Imported item not registered: "+extra.getString("Item"));
    CompoundTag copy=old.clone();
    copy.putShort("id",(short)it.id);copy.putByte("Count",(byte)old.getShort("Count"));
    copy.putShort("Damage",(short)extra.getInteger("NativeDamage"));copy.putByte("Expanded",(byte)1);copy.putInt("Version",19135);
    copy.putCompound("Data",extra.getCompound("Data").clone());copy.getValue().remove(MARK);
    return copy;
  }
  private record Stamp(long size,java.nio.file.attribute.FileTime time){}
  private static Map<Path,Stamp> snapshot(Path source)throws IOException{
    Map<Path,Stamp> out=new HashMap<>();
    try(var paths=Files.walk(source)){for(Path p:paths.toList()){
      if(Files.isSymbolicLink(p))throw new IOException("Symbolic link in source world: "+source.relativize(p));
      if(Files.isRegularFile(p,LinkOption.NOFOLLOW_LINKS))out.put(source.relativize(p),new Stamp(Files.size(p),Files.getLastModifiedTime(p,LinkOption.NOFOLLOW_LINKS)));
    }}return out;
  }
  static boolean registered(Item i){return i!=null&&i.id>=0&&i.id<Item.itemsList.length&&Item.itemsList[i.id]==i;}
  public static String importWorld(Path saves,String sourceName,String username,UUID uuid)throws IOException{
    if(sourceName==null||sourceName.isBlank()||sourceName.contains("/")||sourceName.contains("\\")||sourceName.equals(".")||sourceName.equals(".."))throw new IOException("Invalid world folder name");
    Path source=saves.resolve(sourceName);
    if(Files.isSymbolicLink(source)||!needsImport(source))throw new IOException("Not raw Beta McRegion world: "+sourceName);
    String name=sourceName+"-BTA";for(int i=2;Files.exists(saves.resolve(name));i++)name=sourceName+"-BTA-"+i;
    Path temp=Files.createTempDirectory(saves.toAbsolutePath().getParent(),".ll-beta-import-");
    boolean done=false;
    try{
      Importer m=new Importer(source,temp);var before=snapshot(source);m.copy();m.convert(username,uuid);if(!before.equals(snapshot(source)))throw new IOException("Original changed during import; close the old game and retry");
      Files.move(temp,saves.resolve(name));done=true;
      Logger.info("[world-import] imported Beta save "+sourceName+" as "+name+"; "+m.stats());
      return name;
    }finally{if(!done)try(var files=Files.walk(temp)){for(Path p:files.sorted(Comparator.reverseOrder()).toList())Files.deleteIfExists(p);}}
  }
  private static CompoundTag read(Path p)throws IOException{try(InputStream in=Files.newInputStream(p)){return NbtIo.readCompressed(in);}}
  private static void write(Path p,CompoundTag t)throws IOException{Files.createDirectories(p.getParent());try(OutputStream out=Files.newOutputStream(p)){NbtIo.writeCompressed(t,out);}}
  private record Mapped(int id,int data){}
  private record Choice<T>(String key,T object){}
  private static final class Importer {
    final Path source,dest;
    final Properties overrides=new Properties();
    final Map<Integer,List<Choice<Block<?>>>> blocks=new HashMap<>();
    final Map<Integer,List<Choice<Item>>> items=new HashMap<>();
    final Map<Integer,Mapped> cache=new HashMap<>();
    final Map<Integer,Dimension> dimensions=new LinkedHashMap<>();
    long chunks,stacks,entities,tiles;String where="level.dat";
    Importer(Path source,Path dest)throws IOException{
      this.source=source;this.dest=dest;
      Path map=source.resolve(MAP);
      if(Files.isSymbolicLink(map))throw error("Symbolic link not permitted");
      if(Files.isRegularFile(map))try(Reader r=Files.newBufferedReader(map)){overrides.load(r);}
      for(var p:LegacyContentRegistry.blocks())if(p.registered&&p.btaBlock instanceof Block<?> b&&b.id()>0&&b.id()<Blocks.blocksList.length&&Blocks.blocksList[b.id()]==b)
        add(blocks,p.legacyId,new Choice<>(LegacyContentRegistry.namespaceIdOf(b,""),b));
      for(var p:LegacyContentRegistry.items())if(p.registered&&p.btaItem instanceof Item it&&registered(it))
        add(items,p.legacyId,new Choice<>(it.namespaceID.toString(),it));
      for(var e:blocks.entrySet())for(var c:e.getValue()){
        int id=c.object.id();if(id<Item.itemsList.length&&Item.itemsList[id] instanceof ItemBlock<?> it&&it.getBlock()==c.object)
          add(items,e.getKey(),new Choice<>(it.namespaceID.toString(),it));
      }
      dimensions.put(0,Dimension.OVERWORLD);dimensions.put(-1,Dimension.NETHER);
    }
    static <T>void add(Map<Integer,List<Choice<T>>> map,int id,Choice<T> c){var l=map.computeIfAbsent(id,k->new ArrayList<>());if(l.stream().noneMatch(o->o.object==c.object))l.add(c);}
    IOException error(String s){return new IOException(where+": "+s+". Original unchanged.");}
    String stats(){return "chunks="+chunks+", stacks="+stacks+", tile entities="+tiles+", entities="+entities;}
    <T>Choice<T> choose(String kind,int id,List<Choice<T>> choices,boolean stock)throws IOException{
      String key=kind+"."+id,value=overrides.getProperty(key);
      if(value!=null){
        if(stock&&value.equals("vanilla"))return null;
        for(var c:choices)if(c.key.equals(value))return c;
        throw error("Invalid "+key+"="+value+"; registered candidates "+choices.stream().map(Choice::key).toList());
      }
      if(stock&&choices.isEmpty())return null;
      if(!stock&&choices.size()==1)return choices.get(0);
      if(choices.isEmpty())throw error("Unresolved original "+kind+" ID "+id+"; install original mod/config");
      throw error("Ambiguous original "+kind+" ID "+id+"; specify "+key+" in "+MAP+": "+(stock?"vanilla or ":"")+choices.stream().map(Choice::key).toList());
    }
    Mapped block(int id,int metadata)throws IOException{
      if(id==0)return new Mapped(0,0);
      int c=(id<<8)|metadata;Mapped cached=cache.get(c);if(cached!=null)return cached;
      var choice=choose("block",id,blocks.getOrDefault(id,List.of()),id<=96);
      Mapped result;
      if(choice!=null)result=new Mapped(choice.object.id(),metadata);
      else result=stockBlock(id,metadata);
      cache.put(c,result);return result;
    }
    Mapped stockBlock(int id,int metadata)throws IOException{
      short[] ids={(short)id};byte[] metas={(byte)metadata};
      try{ChunkConverter.converters[0].convertBlocksAndMetadata(ids,metas);}catch(RuntimeException invalid){throw error("Unsupported native equivalent for stock Beta block "+id+":"+metadata);}
      int nativeId=ids[0]&65535;
      if(nativeId==0||nativeId>=Blocks.blocksList.length||Blocks.blocksList[nativeId]==null)throw error("No native equivalent for stock Beta block "+id+":"+metadata);
      return new Mapped(nativeId,metas[0]&255);
    }
    ItemStack stockStack(int id,int count,int damage)throws IOException{
      if(id<256){
        Mapped block=stockBlock(id,damage);
        return new ItemStack(Blocks.blocksList[block.id],count,block.data);
      }
      if(id==325||id==326||id==327||id==335){

        return new net.minecraft.src.ItemStack(id,count,damage).toCore();
      }
      Object known=VanillaItems.resolve(id);
      if(!(known instanceof Item it))throw error("No stock item equivalent "+id);
      return new ItemStack(it,count,damage);
    }
    Dimension dimension(int old)throws IOException{
      Dimension d=dimensions.get(old);if(d!=null)return d;
      String key="dimension."+old,spec=overrides.getProperty(key);
      if(spec==null)throw error("Unknown Beta dimension "+old+"; specify "+key+"=<registered BTA dimension number> in "+MAP);
      int id;try{id=Integer.parseInt(spec);}catch(NumberFormatException e){throw error("Invalid "+key);}
      d=Dimension.getDimensionList().get(id);
      if(d==null||dimensions.containsValue(d))throw error("Missing or duplicate target dimension "+id);
      dimensions.put(old,d);return d;
    }
    void copy()throws IOException{
      try(var stream=Files.walk(source)){
        for(Path p:stream.toList()){
          Path rel=source.relativize(p),out=dest.resolve(rel);
          if(Files.isSymbolicLink(p))throw error("Symbolic link: "+rel);
          if(Files.isDirectory(p)){Files.createDirectories(out);continue;}
          if(!Files.isRegularFile(p))throw error("Non-regular source file: "+rel);
          String n=p.getFileName().toString();
          if(n.matches("c\\.[-0-9a-z]+\\.[-0-9a-z]+\\.dat"))throw error("Pre-McRegion chunk file requires separate import: "+rel);
          if(n.endsWith(".mcr")||n.endsWith(".mca")){
            boolean valid=rel.getNameCount()==2&&rel.getName(0).toString().equals("region")||rel.getNameCount()==3&&DIM.matcher(rel.getName(0).toString()).matches()&&rel.getName(1).toString().equals("region");
            if(!valid||!REGION.matcher(n).matches())throw error("Unsupported region path "+rel);
            continue;
          }
          if(rel.toString().equals("session.lock"))continue;
          Files.copy(p,out);
        }
      }
    }
    void convert(String username,UUID uuid)throws IOException{
      CompoundTag root=read(source.resolve("level.dat")),level=root.getCompound("Data");
      if(level==null||level.getInteger("version")!=19132)throw error("Expected McRegion version 19132");
      if(Files.exists(source.resolve("dimensions")))throw error("Mixed native/legacy dimension layout");
      regionDir(source.resolve("region"),dimension(0));
      try(var dirs=Files.list(source)){for(Path p:dirs.filter(Files::isDirectory).toList()){
        Matcher m=DIM.matcher(p.getFileName().toString());if(m.matches())regionDir(p.resolve("region"),dimension(Integer.parseInt(m.group(1))));
      }}
      if(chunks==0)throw error("No Beta McRegion chunks found");
      Path players=dest.resolve("players");Files.createDirectories(players);
      try(var fs=Files.list(players)){for(Path p:fs.filter(Files::isRegularFile).filter(p->p.toString().endsWith(".dat")).toList()){
        where="players/"+p.getFileName();CompoundTag tag=read(p);player(tag);write(p,tag);
      }}
      where="level.dat";
      if(level.containsKey("Player")){
        CompoundTag player=level.getCompound("Player");player(player);
        Path target;
        if(uuid!=null)target=players.resolve(uuid+".dat");
        else if(username!=null&&username.matches("[a-zA-Z0-9_]{1,32}"))target=players.resolve(username+".dat");
        else throw error("Cannot assign embedded local player to current session");
        if(Files.exists(target))throw error("Both embedded and explicit current player records exist");
        write(target,player);
      }
      level.putInt("version",19135);level.putString("LevelName",level.getString("LevelName")+" (Beta import)");
      write(dest.resolve("level.dat"),root);
      Files.deleteIfExists(dest.resolve("level.dat_old"));Files.deleteIfExists(dest.resolve("level.dat_new"));
      for(Dimension d:Dimension.getDimensionList().values())writeDimension(d,level.getLong("RandomSeed"));
      Files.writeString(dest.resolve("legacybridge-beta-import-report.txt"),"Source="+source.getFileName()+"\n"+stats()+"\nOriginal remains unchanged. Arbitrary mod-private auxiliary files/fields are copied, not generically translated. Generated terrain outside imported chunks uses native world generation.\n");
    }
    void writeDimension(Dimension d,long seed)throws IOException{
      WorldConfiguration cfg=new WorldConfiguration();cfg.setNumericSeed(seed);
      for(var g:WorldTypeGroups.GROUPS)if(g.get(d)==d.defaultWorldType){cfg.setWorldTypeGroup(g);break;}
      CompoundTag outer=new CompoundTag();outer.putCompound("Data",DimensionData.toCompoundTag(new DimensionData(d,cfg),new CompoundTag()));
      write(dest.resolve("dimensions").resolve(Integer.toString(d.id)).resolve("dimension.dat"),outer);
    }
    void player(CompoundTag t)throws IOException{if(t.containsKey("Dimension"))t.putInt("Dimension",dimension(t.getInteger("Dimension")).id);walk(t,0);}
    void regionDir(Path folder,Dimension dim)throws IOException{
      if(!Files.exists(folder))return;
      Path output=dest.resolve("dimensions").resolve(Integer.toString(dim.id)).resolve("region");Files.createDirectories(output);
      try(var files=Files.list(folder)){for(Path p:files.toList()){
        Matcher name=REGION.matcher(p.getFileName().toString());if(!name.matches())continue;
        where=source.relativize(p).toString();int rx=Integer.parseInt(name.group(1)),rz=Integer.parseInt(name.group(2));
        Path out=output.resolve(p.getFileName());if(Files.exists(out))throw error("Duplicate destination region");
        try(RandomAccessFile input=new RandomAccessFile(p.toFile(),"r")){
          if(input.length()<8192||input.length()%4096!=0)throw error("Invalid region size");
          int[] entries=new int[1024];for(int i=0;i<1024;i++)entries[i]=input.readInt();
          BitSet used=new BitSet();used.set(0,2);
          RegionFile writer=new RegionFile(out.toFile());
          try{for(int i=0;i<1024;i++){
            int entry=entries[i];if(entry==0)continue;int sector=entry>>>8,count=entry&255;
            int cx=rx*32+(i&31),cz=rz*32+(i>>>5);
            where=source.relativize(p)+" chunk="+cx+","+cz;
            int overlap=used.nextSetBit(sector);
            if(sector<2||count==0||((long)sector+count)*4096>input.length()||overlap>=0&&overlap<sector+count)throw error("Corrupt or overlapping region sectors");
            used.set(sector,sector+count);input.seek((long)sector*4096);
            int len=input.readInt();if(len<2||len>count*4096-4)throw error("Invalid compressed chunk length");
            int kind=input.readUnsignedByte();byte[] compressed=new byte[len-1];input.readFully(compressed);
            InputStream raw=new ByteArrayInputStream(compressed),decoded=kind==1?new GZIPInputStream(raw):kind==2?new InflaterInputStream(raw):null;
            if(decoded==null)throw error("Unsupported compression "+kind);
            CompoundTag chunk;try(DataInputStream in=new DataInputStream(new BoundedInput(decoded,32L*1024*1024))){chunk=NbtIo.read(in);}
            CompoundTag l=chunk.getCompound("Level");if(l==null||l.getInteger("xPos")!=cx||l.getInteger("zPos")!=cz)throw error("Wrong chunk location");
            chunk(l);
            DataOutputStream stream=writer.getChunkDataOutputStream(i&31,i>>>5);if(stream==null)throw error("Could not write region");
            try(stream){NbtIo.write(chunk,stream);}
            try(DataInputStream check=writer.getChunkDataInputStream(i&31,i>>>5)){
              if(check==null)throw error("Native writer lost converted chunk");
              CompoundTag reread=NbtIo.read(check);
              if(!sameTag(chunk,reread))throw error("Converted region verification mismatch");
            }
            chunks++;
          }}finally{writer.close();}
        }
      }}
    }
    void chunk(CompoundTag l)throws IOException{
      if(l.containsKey("Sections")||l.getInteger("Version")!=0||l.containsKey("Add")||l.containsKey("AddBlocks")||l.containsKey("BlocksHigh"))throw error("Not an ordinary raw Beta chunk (extended IDs/sections require dedicated migration)");
      byte[] ids=l.getByteArray("Blocks"),data=l.getByteArray("Data"),sky=l.getByteArray("SkyLight"),light=l.getByteArray("BlockLight");
      if(ids.length!=32768||data.length!=16384||sky.length!=16384||light.length!=16384)throw error("Expected Beta 16x16x128 arrays");
      if(l.containsKey("TileTicks")&&!l.getList("TileTicks").getValue().isEmpty())throw error("BTA 8.0.1 does not serialize scheduled ticks; refusing nonempty TileTicks");
      ListTag sections=new ListTag();
      for(int s=0;s<8;s++){
        short[] bi=new short[4096];byte[] bd=new byte[4096],sl=new byte[2048],bl=new byte[2048];
        for(int x=0;x<16;x++)for(int z=0;z<16;z++)for(int y=0;y<16;y++){
          int old=(x*16+z)*128+s*16+y,index=(y*16+z)*16+x;
          Mapped m=block(ids[old]&255,nibble(data,old));bi[index]=(short)m.id;bd[index]=(byte)m.data;
          putNibble(sl,index,nibble(sky,old));putNibble(bl,index,nibble(light,old));
        }
        CompoundTag sec=new CompoundTag();sec.putInt("yPos",s);sec.putShortArray("Blocks",bi);sec.putByteArray("Data",bd);sec.putByteArray("SkyLight",sl);sec.putByteArray("BlockLight",bl);sections.addTag(sec);
      }
      l.putList("Sections",sections);l.putInt("Version",3);l.putLong("TicksOnUnload",l.getLong("LastUpdate"));


      l.getValue().remove("HeightMap");
      for(String key:List.of("Blocks","Data","SkyLight","BlockLight"))l.getValue().remove(key);
      if(l.containsKey("Entities"))for(Tag<?> t:l.getList("Entities"))if(t instanceof CompoundTag e){entity(e);entities++;}
      if(l.containsKey("TileEntities"))for(Tag<?> t:l.getList("TileEntities"))if(t instanceof CompoundTag tile){tile(tile);tiles++;}
    }
    String entityKey(String old)throws IOException{
      Set<Class<?>> types=new LinkedHashSet<>();
      for(var entry:LegacyEntityRegistry.entities())if(old.equals(entry.name)&&entry.registered&&!entry.failed)types.add(entry.entityClass);
      Class<?> stock=EntityDispatcher.Legacy.getClassFromEncodeID(old);if(stock!=null)types.add(stock);
      if(types.size()!=1)throw error("Unknown/ambiguous entity id '"+old+"' candidates="+types);
      var entry=EntityDispatcher.getInstance().entryForClass(types.iterator().next().asSubclass(net.minecraft.core.entity.Entity.class));
      if(entry==null)throw error("Entity has no native dispatcher mapping: "+old);
      return entry.namespaceID.toString();
    }
    void entity(CompoundTag e)throws IOException{
      String old=e.getString("id");
      if(old.equals("FallingSand"))throw error("In-flight falling block requires dedicated old block-state migration");
      e.putString("id",entityKey(old));walk(e,0);
    }
    void tile(CompoundTag tile)throws IOException{
      String old=tile.getString("id");Set<String> declarations=new HashSet<>();
      for(String[] r:BridgeRuntime.REGISTRY_LOG)if(r.length>=3&&"tileentity".equals(r[1])&&r[2].endsWith(" = "+old))declarations.add(r[0]+":"+r[2]);
      if(declarations.size()>1)throw error("Ambiguous tile id '"+old+"' declarations="+declarations);
      Class<?> c=TileEntityDispatcher.getClassFromID(old);if(c==null)throw error("Unregistered tile entity '"+old+"'");
      NamespaceID canonical=TileEntityDispatcher.getIDFromClass(c.asSubclass(net.minecraft.core.block.entity.TileEntity.class));if(canonical==null)throw error("No native tile mapping '"+old+"'");
      if(old.equals("Piston"))throw error("In-flight piston requires dedicated old block-state migration");
      if(old.equals("MobSpawner")&&!tile.getString("EntityId").isBlank())tile.putString("EntityId",entityKey(tile.getString("EntityId")));
      tile.putString("id",canonical.toString());walk(tile,0);
    }
    void walk(Tag<?> tag,int depth)throws IOException{
      if(depth>128)throw error("NBT nesting too deep");
      if(tag instanceof CompoundTag c){

        if(c.getValue().get("id") instanceof ShortTag && c.getValue().get("Damage") instanceof ShortTag&&(c.getValue().get("Count") instanceof ByteTag||c.getValue().get("Count") instanceof ShortTag))stack(c);
        for(var e:new ArrayList<>(c.getValue().entrySet()))if(!e.getKey().equals(EXT))walk(e.getValue(),depth+1);
      }else if(tag instanceof ListTag list){for(Tag<?> v:list)walk(v,depth+1);}
    }
    void stack(CompoundTag c)throws IOException{
      if(c.getBoolean(MARK))return;
      int id=c.getShort("id")&65535,damage=c.getShort("Damage"),count=c.getValue().get("Count") instanceof ByteTag?c.getByte("Count"):c.getShort("Count");
      if(count<=0||count>127||damage<0)throw error("Unsupported old stack count/damage "+count+"/"+damage+" for id "+id);
      boolean stock=id>0&&id<=96||id>=256&&id<=359||id==2256||id==2257;
      var item=choose("item",id,items.getOrDefault(id,List.of()),stock);
      ItemStack nativeStack=item!=null?new ItemStack(item.object,count,damage):stockStack(id,count,damage);
      if(nativeStack==null||!registered(nativeStack.getItem()))throw error("No physical native item for Beta stack "+id+":"+damage);
      CompoundTag extra=new CompoundTag(),nativeData=nativeStack.getData().clone();
      if(c.containsKey("tag"))nativeData.getValue().putAll(c.getCompound("tag").getValue());
      extra.putString("Item",nativeStack.getItem().namespaceID.toString());extra.putInt("LegacyId",id);extra.putInt("LegacyDamage",damage);extra.putInt("NativeDamage",nativeStack.getMetadata());extra.putCompound("Data",nativeData);
      c.putShort("Count",(short)count);c.putCompound(EXT,extra);c.putBoolean(MARK,true);stacks++;
    }
  }
  static int nibble(byte[] a,int i){return (a[i>>1]>>((i&1)*4))&15;}
  static void putNibble(byte[] a,int i,int value){int shift=(i&1)*4;a[i>>1]=(byte)((a[i>>1]&~(15<<shift))|(value<<shift));}
  static boolean sameTag(Tag<?> a,Tag<?> b){
    if(a==null||b==null)return a==b;if(a.getClass()!=b.getClass())return false;
    if(a instanceof CompoundTag ca&&b instanceof CompoundTag cb){
      if(!ca.getValue().keySet().equals(cb.getValue().keySet()))return false;
      for(String k:ca.getValue().keySet())if(!sameTag(ca.getValue().get(k),cb.getValue().get(k)))return false;
      return true;
    }
    if(a instanceof ListTag la&&b instanceof ListTag lb){
      if(la.getValue().size()!=lb.getValue().size())return false;
      for(int i=0;i<la.getValue().size();i++)if(!sameTag(la.tagAt(i),lb.tagAt(i)))return false;return true;
    }
    return Objects.deepEquals(a.getValue(),b.getValue());
  }
  private static final class BoundedInput extends FilterInputStream{
    long remaining;BoundedInput(InputStream in,long max){super(in);remaining=max;}
    @Override public int read()throws IOException{if(remaining<=0)throw new IOException("NBT exceeds decompression limit");int n=super.read();if(n>=0)remaining--;return n;}
    @Override public int read(byte[] b,int off,int len)throws IOException{if(remaining<=0)throw new IOException("NBT exceeds decompression limit");int n=super.read(b,off,(int)Math.min(len,remaining));if(n>0)remaining-=n;return n;}
  }
}
