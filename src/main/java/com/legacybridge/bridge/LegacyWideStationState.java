package com.legacybridge.bridge;

import com.legacybridge.Logger;
import com.mojang.nbt.tags.CompoundTag;
import java.io.*;
import java.lang.ref.WeakReference;
import java.util.*;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.net.packet.PacketCustomPayload;
import net.minecraft.core.world.World;
import net.minecraft.core.world.chunk.Chunk;
import net.minecraft.core.world.pos.ChunkPos;
import net.minecraft.core.world.pos.ChunkTilePos;
import net.minecraft.core.world.pos.ChunkTilePosc;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.core.world.pos.TilePosc;






public final class LegacyWideStationState {
    public static final String CHANNEL="LL:WideState";
    private static final String NBT="LLStationWideV1";
    private static final int MAGIC=0x4c4c5731,MAX_STATES=4096,MAX_ENTRIES=65536,PART=1024,MAX_PAYLOAD=8192;
    private record Entry(int blockId,String name,int ordinal){}
    private static final class ChunkData{
        final Map<Integer,Entry> entries=new HashMap<>();
        final Set<Integer> dirty=new HashSet<>();
    }
    private static final Map<Chunk,ChunkData> data=new WeakHashMap<>();
    private static final class Write {
        final World world;final TilePos pos;final Block<?> dest;final int ordinal;boolean superseded;
        Write(World world,TilePos pos,Block<?> dest,int ordinal){this.world=world;this.pos=pos;this.dest=dest;this.ordinal=ordinal;}
    }
    private static final ThreadLocal<ArrayDeque<Write>> staging=ThreadLocal.withInitial(ArrayDeque::new);
    private static volatile boolean present;
    private LegacyWideStationState(){}
    static void enable(){present=true;}
    public static boolean present(){return present;}
    private static int key(int x,int y,int z){return ((y&255)<<8)|((z&15)<<4)|(x&15);}
    private static int key(ChunkTilePosc p){return key(p.x(),p.y(),p.z());}
    private static ChunkTilePos local(int key){return new ChunkTilePos(key&15,(key>>>8)&255,(key>>>4)&15);}
    private static TilePos absolute(Chunk chunk,int key){var p=local(key);return new TilePos(chunk.pos,p);}
    private static Entry of(Block<?> block,int state){return new Entry(block.id(),block.namespaceId().toString(),state);}
    private static boolean same(Entry e,Block<?> b){return e!=null&&b!=null&&e.blockId==b.id()&&e.name.equals(b.namespaceId().toString());}
    private static Chunk chunk(World w, TilePosc p){return w==null||!w.isBlockLoaded(p)?null:w.getChunk(p);}
    public static int ordinal(World w,TilePosc pos,Block<?> actual){
        if(!present||w==null||pos==null||!LegacyStationState.wideNative(actual))return 0;
        ArrayDeque<Write> stack=staging.get();for(Write write:stack)if(!write.superseded&&write.world==w&&write.dest==actual&&write.pos.equals(pos))return write.ordinal;
        if(stack.isEmpty())staging.remove();
        Chunk c=chunk(w,pos);if(c==null)return 0;
        synchronized(data){ChunkData d=data.get(c);Entry e=d==null?null:d.entries.get(key(pos.x(),pos.y(),pos.z()));return same(e,actual)?e.ordinal:0;}
    }


    static int ordinalInChunk(Chunk c,ChunkTilePosc pos,Block<?> actual){
        if(!present||c==null||pos==null||!LegacyStationState.wideNative(actual))return 0;
        TilePos abs=new TilePos(c.pos,pos);
        ArrayDeque<Write> stack=staging.get();for(Write write:stack)if(!write.superseded&&write.world==c.world&&write.dest==actual&&write.pos.equals(abs))return write.ordinal;
        if(stack.isEmpty())staging.remove();
        synchronized(data){ChunkData d=data.get(c);Entry e=d==null?null:d.entries.get(key(pos));return same(e,actual)?e.ordinal:0;}
    }
    private static void store(Chunk c,int k,Block<?> block,int ordinal){
        synchronized(data){var d=data.get(c);if(d==null&&ordinal==0)return;if(d==null){d=new ChunkData();data.put(c,d);}
            Entry before=d.entries.get(k),next=ordinal==0?null:of(block,ordinal);if(Objects.equals(before,next))return;
            if(next==null)d.entries.remove(k);else d.entries.put(k,next);
            if(!c.world.isClientSide)d.dirty.add(k);
        }
        if(!c.world.isClientSide)c.setChunkModified();
    }


    static boolean set(World w,TilePos pos,Block<?> dest,int ordinal,int dataByte,boolean notify){
        if(w==null||w.isClientSide||!LegacyStationState.wideNative(dest)||ordinal<0||ordinal>=MAX_STATES||!pos.inBounds(w))return false;
        Chunk c=chunk(w,pos);if(c==null)return false;
        Block<?> before=w.getBlockType(pos);int oldByte=w.getBlockData(pos);int oldOrdinal=before==dest?ordinal(w,pos,dest):0;
        if(before==dest&&oldByte==dataByte&&oldOrdinal==ordinal)return false;
        var stack=staging.get();if(stack.size()>=32)throw new IllegalStateException("Nested wide Station state updates");var write=new Write(w,pos,dest,ordinal);stack.push(write);boolean changed=false;
        try{
            if(before!=dest)changed=notify?w.setBlockTypeDataNotify(pos,dest,dataByte):w.setBlockTypeData(pos,dest,dataByte);
            else if(oldByte!=dataByte)changed=notify?w.setBlockDataNotify(pos,dataByte):w.setBlockData(pos,dataByte);
            if(w.getBlockType(pos)!=dest)return changed;


            if(w.getBlockData(pos)!=dataByte||write.superseded)return changed;
            store(c,key(pos.x(),pos.y(),pos.z()),dest,ordinal);
            for(Write outer:stack)if(outer!=write&&outer.world==w&&outer.pos.equals(pos))outer.superseded=true;
            if(!changed&&oldOrdinal!=ordinal){if(notify)w.notifyBlockChange(pos,dest);else w.markBlockNeedsUpdate(pos);changed=true;}
            if(changed)w.markBlockNeedsUpdate(pos);
            return changed;
        }finally{stack.pop();if(stack.isEmpty())staging.remove();}
    }


    public static void physicalChanged(Chunk c,ChunkTilePosc p,int newId){
        if(!present||c==null||p==null||!p.inBounds())return;
        LegacyStationHarvest.replaced(c.world,c,p,newId);
        int k=key(p);synchronized(data){var d=data.get(c);if(d==null)return;var e=d.entries.get(k);if(e==null||e.blockId==newId)return;var absolute=absolute(c,k);LegacyStationHarvest.removed(c.world,absolute.x(),absolute.y(),absolute.z(),e.blockId,e.ordinal);d.entries.remove(k);if(!c.world.isClientSide)d.dirty.add(k);}
    }
    public static void save(Chunk c,CompoundTag tag){
        Map<Integer,Entry> snapshot;synchronized(data){var d=data.get(c);if(d==null||d.entries.isEmpty())return;snapshot=new TreeMap<>(d.entries);}
        try{var names=new TreeSet<String>();for(var e:snapshot.values())names.add(e.name);if(names.size()>MAX_STATES)throw new IOException("Wide state palette size");
            String[] palette=names.toArray(String[]::new);var index=new HashMap<String,Integer>();for(int i=0;i<palette.length;i++)index.put(palette[i],i);
            var bytes=new ByteArrayOutputStream();try(var out=new DataOutputStream(bytes)){out.writeInt(MAGIC);out.writeShort(palette.length);for(String s:palette)out.writeUTF(s);out.writeInt(snapshot.size());for(var item:snapshot.entrySet()){out.writeShort(item.getKey());out.writeShort(index.get(item.getValue().name));out.writeShort(item.getValue().ordinal);}}
            tag.putByteArray(NBT,bytes.toByteArray());
        }catch(IOException failure){throw new IllegalStateException("Cannot save original wide Station state",failure);}
    }
    public static void load(Chunk c,CompoundTag tag){
        if(c==null||!tag.containsKey(NBT))return;
        byte[] raw=tag.getByteArray(NBT);if(raw==null||raw.length<10||raw.length>(2<<20))throw new IllegalStateException("Invalid original wide Station state chunk record");
        try(var in=new DataInputStream(new ByteArrayInputStream(raw))){if(in.readInt()!=MAGIC)throw new IOException("Wide state format");int n=in.readUnsignedShort();if(n<1||n>MAX_STATES)throw new IOException("Wide state palette");String[] palette=new String[n];for(int i=0;i<n;i++){palette[i]=in.readUTF();if(palette[i].length()>192||!palette[i].matches("[a-z0-9_.-]+:[a-z0-9_./-]+"))throw new IOException("Wide state block identity");}
            int size=in.readInt();if(size<0||size>MAX_ENTRIES||in.available()!=size*6)throw new IOException("Wide state record count");ChunkData d=new ChunkData();
            for(int i=0;i<size;i++){int k=in.readUnsignedShort(),pi=in.readUnsignedShort(),ord=in.readUnsignedShort();if(pi>=n||ord<=0||ord>=MAX_STATES||d.entries.containsKey(k))throw new IOException("Wide state record");
                Block<?> b=c.getBlock(local(k));if(b==null||!palette[pi].equals(b.namespaceId().toString())||!LegacyStationState.wideNative(b)||ord>=LegacyStationState.stateCount(b))throw new IOException("Original wide Station state layout/physical block mismatch at "+c.pos+":"+k);
                d.entries.put(k,of(b,ord));}
            synchronized(data){data.put(c,d);}
        }catch(IOException|RuntimeException failure){throw new IllegalStateException("Cannot restore original wide Station state; retain original chunk, do not overwrite",failure);}
    }
    private record Wire(int key,int blockId,int ordinal){}
    private static List<PacketCustomPayload> packets(Chunk c,List<Wire> entries,boolean snapshot){
        var out=new ArrayList<PacketCustomPayload>();int n=entries.size();if(n==0&&!snapshot)return out;
        for(int i=0;i<Math.max(1,n);i+=PART){int end=Math.min(n,i+PART);var buf=new ByteArrayOutputStream();try(var w=new DataOutputStream(buf)){w.writeByte(1);w.writeByte(snapshot?(i==0?0:1):2);w.writeInt(c.pos.x);w.writeInt(c.pos.z);w.writeShort(end-i);for(int k=i;k<end;k++){var e=entries.get(k);w.writeShort(e.key);w.writeShort(e.blockId);w.writeShort(e.ordinal);}}
            catch(IOException impossible){throw new IllegalStateException(impossible);}out.add(new PacketCustomPayload(CHANNEL,buf.toByteArray()));}
        return out;
    }
    public static List<PacketCustomPayload> snapshot(Chunk c){
        if(!present||c==null||c.world.isClientSide)return List.of();var entries=new ArrayList<Wire>();
        synchronized(data){var d=data.get(c);if(d!=null)for(var e:d.entries.entrySet())entries.add(new Wire(e.getKey(),e.getValue().blockId,e.getValue().ordinal));}
        entries.sort(Comparator.comparingInt(Wire::key));return packets(c,entries,true);
    }
    public static List<PacketCustomPayload> takeChanges(Chunk c){
        if(!present||c==null||c.world.isClientSide)return List.of();var entries=new ArrayList<Wire>();
        synchronized(data){var d=data.get(c);if(d==null||d.dirty.isEmpty())return List.of();for(int k:d.dirty){var e=d.entries.get(k);entries.add(new Wire(k,e==null?0:e.blockId,e==null?0:e.ordinal));}d.dirty.clear();}
        entries.sort(Comparator.comparingInt(Wire::key));return packets(c,entries,false);
    }
    private record Incoming(int mode,List<Wire> entries){}
    private record ChunkKey(int x,int z){}
    private static WeakReference<World> remote=new WeakReference<>(null);
    private static final LinkedHashMap<ChunkKey,List<Incoming>> pending=new LinkedHashMap<>();
    private static void remoteWorld(World w){if(remote.get()!=w){pending.clear();remote=new WeakReference<>(w);}}



    public static synchronized boolean receive(World w,PacketCustomPayload p){
        if(!CHANNEL.equals(p.channel))return false;if(!present||w==null||!w.isClientSide||p.data==null||p.data.length>MAX_PAYLOAD)return true;remoteWorld(w);
        try(var in=new DataInputStream(new ByteArrayInputStream(p.data))){if(in.readUnsignedByte()!=1)return true;int mode=in.readUnsignedByte(),x=in.readInt(),z=in.readInt(),n=in.readUnsignedShort();
            if(mode>2||Math.abs((long)x)>2000001||Math.abs((long)z)>2000001||n>PART||in.available()!=n*6)return true;
            var values=new ArrayList<Wire>(n);var seen=new HashSet<Integer>();for(int i=0;i<n;i++){int k=in.readUnsignedShort(),id=in.readUnsignedShort(),ord=in.readUnsignedShort();if(!seen.add(k)||ord>=MAX_STATES||id>32767||id==0&&ord!=0||id!=0&&ord==0)return true;values.add(new Wire(k,id,ord));}
            var incoming=new Incoming(mode,List.copyOf(values));var key=new ChunkKey(x,z);if(w.isChunkLoaded(x,z)){var c=w.getChunk(new ChunkPos(x,z),false);apply(c,incoming);}
            else{if(mode==0)pending.remove(key);if(!pending.containsKey(key)&&pending.size()>=64)pending.remove(pending.keySet().iterator().next());var q=pending.computeIfAbsent(key,k->new ArrayList<>());if(q.size()<64)q.add(incoming);}
        }catch(IOException|RuntimeException ignored){}return true;
    }
    private static void apply(Chunk c,Incoming incoming){if(c==null||!c.world.isClientSide)return;
        synchronized(data){var d=data.computeIfAbsent(c,k->new ChunkData());if(incoming.mode==0)d.entries.clear();for(Wire e:incoming.entries){if(e.blockId==0){d.entries.remove(e.key);continue;}Block<?> b=Blocks.getBlock(e.blockId);if(LegacyStationState.wideNative(b)&&e.ordinal<LegacyStationState.stateCount(b))d.entries.put(e.key,of(b,e.ordinal));}}
    }
    public static synchronized void clientTick(World w){remoteWorld(w==null||!w.isClientSide?null:w);if(w==null||!w.isClientSide||pending.isEmpty())return;
        for(var it=pending.entrySet().iterator();it.hasNext();){var e=it.next();var k=e.getKey();if(w.isChunkLoaded(k.x,k.z)){Chunk c=w.getChunk(new ChunkPos(k.x,k.z),false);for(Incoming in:e.getValue())apply(c,in);it.remove();}}
    }
}
