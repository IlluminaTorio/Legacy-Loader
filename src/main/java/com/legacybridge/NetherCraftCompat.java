package com.legacybridge;

import java.awt.image.BufferedImage;
import java.io.*;
import java.util.*;
import java.util.zip.*;
import java.security.*;
import net.minecraft.core.world.World;
import net.minecraft.core.world.chunk.Chunk;
import net.minecraft.core.world.biome.Biome;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.enums.MobCategory;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.src.BiomeGenBase;



public final class NetherCraftCompat {
  private static LegacyModContainer owner;
  private static final String HASH="b3096478e1596bb8c8e2088a6ffefca9a772cd1fd195a98349d7ceb940c322f8";
  private static final String[] BASE={"netherdirt","netherglass","netherlog","glowleaves","fouliteore","neridiumore","foulitetorch","netherwood","glowsapling","nethersand","greenshroom","purpleshroom","pyridiumore","slowglass","netherwood","nethersmooth","charcoaltorch","netherwood","netherrack","ghastbombbl","ncside","inactivefurnace","activefurnace","sidechest","waterblock","liniumore","crops0","netherreed","bookshelf","neridiumblock","pyridiumblock","liniumblock","gloladder","doorbottom","gloplate"};
  private static final Map<String,BufferedImage> cache=new HashMap<>();
  private static boolean initialized;
  private static java.lang.reflect.Method treeMethod;
  private static java.lang.reflect.Constructor<?> treeCtor;
  private static BufferedImage texture(String name)throws IOException{
    BufferedImage im=cache.get(name);
    if(im!=null)return im;
    try(ZipFile zip=new ZipFile(owner.jar)){
      ZipEntry e=zip.getEntry("scokeev/"+name+".png");
      if(e==null&&owner.classRoot!=null)e=zip.getEntry(owner.classRoot+"scokeev/"+name+".png");
      if(e==null)throw new IOException(name);
      try(InputStream in=zip.getInputStream(e)){im=javax.imageio.ImageIO.read(in);}
    }
    cache.put(name,im);return im;
  }
  private static BufferedImage[] faces(String down,String up,String north,String south,String west,String east)throws IOException {
    return new BufferedImage[]{texture(down),texture(up),texture(north),texture(south),texture(west),texture(east)};
  }
  public static void register(Map<String,LegacyContentRegistry.PendingBlock> blocks,
       Map<String,BufferedImage> base,Map<String,BufferedImage[]> sides,Map<String,BufferedImage[][]> metas) {
    if(initialized)return;
    initialized=true;
    try{
      for(var c:LegacyBridge.get().getModManager().getLoaded()){
        if(!"nether".equals(c.id)||!"loaded".equals(c.status))continue;
        String sha=HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(java.nio.file.Files.readAllBytes(c.jar.toPath())));
        if(!Set.of(HASH,"43c63e1b016e65c4e80ec94534bfbb959a961644d5e5ce4d472726176845c5f8","0f9e2c59d9438b7bdfb64592df348bd2e17786ad4bcd87f0107e89be34ce43ba").contains(sha))continue;
        owner=c;break;
      }
      if(owner==null)return;
      int count=0;
      for(var p:blocks.values()){
        if(!"nether".equals(p.modId)||p.legacyId<181||p.legacyId>215)continue;
        int id=p.legacyId;String key=p.modId+":"+p.slug;
        base.put(key,texture(BASE[id-181]));count++;
        if(id==183)sides.put(key,faces("glowoodinside","glowoodinside","netherlog","netherlog","netherlog","netherlog"));
        else if(id==201)sides.put(key,faces("nctop","nctop","ncmain","ncmain","ncside","ncside"));
        else if(id==202||id==203)sides.put(key,faces("nctop","nctop",BASE[id-181],"sidefurnace","sidefurnace","sidefurnace"));
        else if(id==204)sides.put(key,faces("topchest","topchest","sidechest","frontchest","sidechest","sidechest"));
        else if(id==207){
          BufferedImage[][] stages=new BufferedImage[16][];
          for(int i=0;i<16;i++){BufferedImage im=texture("crops"+Math.min(i,5));stages[i]=new BufferedImage[]{im,im,im,im,im,im};}
          metas.put(key,stages);
        }
        else if(id==214){
          BufferedImage[][] stages=new BufferedImage[16][];
          if(isGlowoodDoor(p.shimBlock)&&p.shimBlock instanceof net.minecraft.src.BlockDoor door){


            var mod=Class.forName("mod_Nether",false,owner.classLoader);
            int sourceTop=mod.getField("doortopTexture").getInt(null);
            BufferedImage lower=texture("doorbottom"),upper=texture("doortop");
            for(int i=0;i<16;i++){stages[i]=new BufferedImage[6];for(int face=0;face<6;face++)stages[i][face]=Math.abs(door.getBlockTextureFromSideAndMetadata(face,i))==sourceTop?upper:lower;}
          }else for(int i=0;i<16;i++){BufferedImage im=texture((i&8)==0?"doorbottom":"doortop");stages[i]=new BufferedImage[]{im,im,im,im,im,im};}
          metas.put(key,stages);
        }
      }

      String[] classes={"EntityArcherPigZombie","EntityTribal","EntityTribalTrainee","EntityTribalArcher","EntityImpRed","EntityNetherSpider","EntityBlackZombie","EntityNetherSlime"};
      int[] weights={6,8,3,5,6,7,8,4};
      for(int i=0;i<classes.length;i++){
        Class<?> c=Class.forName(classes[i],false,owner.classLoader);
        if(MobCategory.MONSTER.getBaseClass().isAssignableFrom(c)) {
          LegacySpawnOverlay.add(c,weights[i],MobCategory.MONSTER,new Object[]{BiomeGenBase.hell});
        } else if(net.minecraft.core.entity.Mob.class.isAssignableFrom(c)) {


          java.lang.reflect.Method record=LegacySpawnOverlay.class.getDeclaredMethod("record",Class.class,int.class,MobCategory.class,Object.class);
          record.setAccessible(true);
          record.invoke(null,c,weights[i],MobCategory.MONSTER,new Object[]{BiomeGenBase.hell});
        }
      }
      Class<?> t=Class.forName("WorldGenNetherTrees",false,owner.classLoader);
      treeCtor=t.getDeclaredConstructor();treeCtor.setAccessible(true);
      treeMethod=t.getMethod("generate",World.class,Random.class,int.class,int.class,int.class);
      Logger.info("[nethercraft] restored source textures for "+count+" blocks and original Nether spawn weights");
    }catch(Throwable failure){Logger.error("[nethercraft] compatibility initialization",failure);}
  }



  private static final ClassValue<Boolean> LADDER_SOURCE=new ClassValue<>(){
    @Override protected Boolean computeValue(Class<?> type){
      if(!"BlockGloLadder".equals(type.getName()))return false;
      var container=BridgeRuntime.ownerOfClass(type.getName());
      if(container==null||!container.active()||!"nether".equals(container.id))return false;
      try(ZipFile zip=new ZipFile(container.jar)){
        String root=container.classRoot==null?"":container.classRoot;
        var entry=zip.getEntry(root+"BlockGloLadder.class");if(entry==null)return false;
        try(var in=zip.getInputStream(entry)){return Set.of("3cebea8ff931798ad7f95b0366ec4df7d49826a12fdbfab4dfe17650f5e4f8a3", "4bdea31f2de2ccf623cf81e8af535579f2aff1a7ad6b74d60921830bcaa85871").contains(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(in.readAllBytes())));}
      }catch(Exception|LinkageError incompatible){return false;}
    }
  };
  public static boolean isGlowoodLadder(Object shim){return shim!=null&&LADDER_SOURCE.get(shim.getClass());}



  private static final ClassValue<Boolean> DOOR_SOURCE=new ClassValue<>(){
    @Override protected Boolean computeValue(Class<?> type){
      if(!"BlockNDoor".equals(type.getName()))return false;
      var container=BridgeRuntime.ownerOfClass(type.getName());
      if(container==null||!container.active()||!"nether".equals(container.id))return false;
      try(ZipFile zip=new ZipFile(container.jar)){
        String root=container.classRoot==null?"":container.classRoot;
        var entry=zip.getEntry(root+"BlockNDoor.class");if(entry==null)return false;
        try(var in=zip.getInputStream(entry)){return Set.of("31fbebfed4db336b0fc2c9db5ee7eed08d8f4e40d578046fddeeffadbbcf2ca6", "d5d39c35e2267eecc3f4b3b47c5426fe17af0b416ac82ca0adaf6e6cbd18df60").contains(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(in.readAllBytes())));}
      }catch(Exception|LinkageError incompatible){return false;}
    }
  };
  public static boolean isGlowoodDoor(Object shim){return shim!=null&&DOOR_SOURCE.get(shim.getClass());}


  public static int chestFacing(float yaw){return switch((int)Math.floor(yaw*4.0/360.0+0.5)&3){case 0->2;case 1->5;case 2->3;default->4;};}
  private static final ClassValue<Boolean> CHEST_SOURCE=new ClassValue<>(){
    @Override protected Boolean computeValue(Class<?> type){
      if(!"BlockNChest".equals(type.getName()))return false;
      var container=BridgeRuntime.ownerOfClass(type.getName());if(container==null||!"nether".equals(container.id))return false;
      if(container==owner)return true;


      try(ZipFile zip=new ZipFile(container.jar)){
        String root=container.classRoot==null?"":container.classRoot;
        var entry=zip.getEntry(root+"BlockNChest.class");if(entry==null)return false;
        try(var in=zip.getInputStream(entry)){return "225c8b430c89d62b0f48a8f363872cf3734438fc05de0e70e067e3ef8a8b97e7".equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(in.readAllBytes())));}
      }catch(Exception|LinkageError incompatible){return false;}
    }
  };
  public static boolean isGlowoodChest(Object shim){return shim!=null&&CHEST_SOURCE.get(shim.getClass());}
  public static int chestWorldTexture(net.minecraft.src.Block shim,net.minecraft.core.world.WorldSource source,net.minecraft.core.world.pos.TilePosc pos,int side,int original){
    if(side<2||!isGlowoodChest(shim))return original;
    int meta=source.getBlockData(pos);if(meta<2||meta>5)return original;
    var self=source.getBlockType(pos);
    for(int[] d:new int[][]{{0,-1},{0,1},{-1,0},{1,0}}){var q=new TilePos(pos.x()+d[0],pos.y(),pos.z()+d[1]);if(source.getBlockType(q)==self||source.isBlockOpaqueCube(q))return original;}
    try{var container=BridgeRuntime.ownerOfClass(shim.getClass().getName());if(container==null)return original;Class<?> mod=Class.forName("mod_Nether",false,container.classLoader);return mod.getField(side==meta?"frontchestTexture":"sidechestTexture").getInt(null);}catch(ReflectiveOperationException|RuntimeException e){return original;}
  }
  private static Block<?> block(int id){Object b=LegacyIdMap.blockHandleById("nether",id);return b instanceof Block<?>?(Block<?>)b:null;}
  private static int blockId(int id){Block<?> b=block(id);return b==null?0:b.id();}


  public static void decorate(World w,Chunk chunk){
    if(owner==null||treeMethod==null)return;
    int dirt=blockId(181),sand=blockId(190),purple=blockId(192),green=blockId(191);
    if(dirt==0||sand==0)return;
    int cx=chunk.pos.x(),cz=chunk.pos.z();long seed=w.getRandomSeed();
    Random rand=new Random(seed ^ ((long)cx*341873128712L) ^ ((long)cz*132897987541L));
    int rock=Blocks.NETHERRACK.id();int soulsand=Blocks.SOULSAND.id();
    int dirtCount=0,sandCount=0;int height=w.getHeightBlocks();
    for(int x=0;x<16;x++)for(int z=0;z<16;z++){
      int wx=cx*16+x,wz=cz*16+z;
      double pattern=Math.sin(wx*.083+seed%71)*Math.cos(wz*.071+seed%29)+.32*Math.sin((wx+wz)*.17);
      for(int y=2;y<height-2;y++){
        int id=chunk.getBlockID(x,y,z);
        if(id!=rock&&id!=soulsand)continue;
        if(chunk.getBlockID(x,y+1,z)!=0)continue;
        if(id==soulsand&&pattern>0.15){chunk.setBlockIDWithMetadataRaw(x,y,z,sand,0);sandCount++;}
        else if(id==rock&&pattern>-.15){chunk.setBlockIDWithMetadataRaw(x,y,z,dirt,0);dirtCount++;}
      }
    }
    int log=blockId(183),leaves=blockId(184),treeCount=0;
    int attempts=35+rand.nextInt(5);
    for(int i=0;i<attempts;i++){
      int x=2+rand.nextInt(12),z=2+rand.nextInt(12);
      java.util.ArrayList<Integer> positions=new java.util.ArrayList<>();
      for(int q=2;q<height-8;q++){int under=chunk.getBlockID(x,q-1,z);if((under==dirt||under==rock)&&chunk.getBlockID(x,q,z)==0&&chunk.getBlockID(x,q+5,z)==0)positions.add(q);}
      if(positions.isEmpty())continue;
      int y=positions.get(rand.nextInt(positions.size()));
      int h=4+rand.nextInt(3);boolean clear=true;
      for(int dy=0;dy<=h+1&&clear;dy++){
        int r=dy==0?0:dy>=h-1?2:1;
        for(int dx=-r;dx<=r&&clear;dx++)for(int dz=-r;dz<=r;dz++){
          int id=chunk.getBlockID(x+dx,y+dy,z+dz);
          if(id!=0&&id!=leaves){clear=false;break;}
        }
      }
      if(!clear)continue;

      for(int dy=h-3;dy<=h;dy++){
        int relative=dy-h,r=1-relative/2;
        for(int dx=-r;dx<=r;dx++)for(int dz=-r;dz<=r;dz++){
          if(Math.abs(dx)==r&&Math.abs(dz)==r&&(relative==0||rand.nextInt(2)==0))continue;
          if(chunk.getBlockID(x+dx,y+dy,z+dz)==0)
            chunk.setBlockIDWithMetadataRaw(x+dx,y+dy,z+dz,leaves,0);
        }
      }
      for(int dy=0;dy<h;dy++)chunk.setBlockIDWithMetadataRaw(x,y+dy,z,log,0);
      treeCount++;if(treeCount>=2)break;
    }
    for(int i=0;i<32;i++){
      int x=rand.nextInt(16),z=rand.nextInt(16),y=1+rand.nextInt(Math.max(1,height-2));
      if(chunk.getBlockID(x,y,z)==0&&chunk.getBlockID(x,y-1,z)==dirt)
        chunk.setBlockIDWithMetadataRaw(x,y,z,rand.nextInt(4)==0?purple:green,0);
    }
    int reed=blockId(208),lava=Blocks.FLUID_LAVA_STILL.id(),flow=Blocks.FLUID_LAVA_FLOWING.id();
    for(int i=0;i<8;i++){
      int x=1+rand.nextInt(14),z=1+rand.nextInt(14);
      for(int y=2;y<height-4;y++){
        if(chunk.getBlockID(x,y,z)!=0||chunk.getBlockID(x,y-1,z)!=dirt)continue;
        int a=chunk.getBlockID(x-1,y-1,z),b=chunk.getBlockID(x+1,y-1,z),c=chunk.getBlockID(x,y-1,z-1),d=chunk.getBlockID(x,y-1,z+1);
        if(a==lava||a==flow||b==lava||b==flow||c==lava||c==flow||d==lava||d==flow){
          chunk.setBlockIDWithMetadataRaw(x,y,z,reed,0);
          if(chunk.getBlockID(x,y+1,z)==0)chunk.setBlockIDWithMetadataRaw(x,y+1,z,reed,0);
          break;
        }
      }
    }
    if(dirtCount+sandCount>0&&Boolean.getBoolean("legacybridge.nethercraft.probe"))Logger.info("[nethercraft] terrain "+cx+","+cz+" dirt="+dirtCount+" sand="+sandCount+" trees="+treeCount);
  }
}
