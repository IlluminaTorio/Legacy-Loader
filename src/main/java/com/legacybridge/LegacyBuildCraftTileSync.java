package com.legacybridge;

import java.io.*;
import java.util.HexFormat;
import java.security.MessageDigest;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.world.World;
import net.minecraft.core.block.Block;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.src.Packet230ModLoader;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;




public final class LegacyBuildCraftTileSync {
    private LegacyBuildCraftTileSync(){}
    static final String QUARRY="buildcraft.factory.TileQuarry";
    private static final String FACTORY="4fee9290f59ad7a5060276f7d2a0c3d81e453698a4bff6f41cfda81937981199";
    private static final String SOURCE="b4d66d6700ae626fa9523e024e67752e9d25b3ecfdeb87f9dc7981823f3ef5b2";
    private static final String[] BOUNDS={"xMin","yMin","zMin","xMax","yMax","zMax"};
    private static final String[] TARGETS={"targetX","targetY","targetZ"};
    private static final String[] HEADS={"headPosX","headPosY","headPosZ"};
    private static final ClassValue<Boolean> EXACT=new ClassValue<>(){
        protected Boolean computeValue(Class<?> c){
            if(!QUARRY.equals(c.getName())||!(c.getClassLoader() instanceof LegacyClassLoader)||!TileEntity.class.isAssignableFrom(c))return false;
            try{var o=BridgeRuntime.ownerOfClass(c.getName());if(o==null||!"buildcraftfactory".equals(o.id)||!FACTORY.equals(LegacyArchiveCache.fingerprint(o.jar.toPath())))return false;
                try(var z=LegacyArchiveLayout.open(o.jar)){var e=z.getEntry(o.classRoot+c.getName().replace('.','/')+".class");if(e==null)return false;
                    try(var in=z.getInputStream(e)){return SOURCE.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(in.readAllBytes())));}}
            }catch(Exception|LinkageError bad){return false;}
        }
    };
    static boolean accepts(TileEntity t){return t!=null&&EXACT.get(t.getClass());}
    private static boolean physical(TileEntity t){
        if(t.worldObj==null||t.tilePos==null||!t.worldObj.isBlockLoaded(t.tilePos)||t.worldObj.getTileEntity(t.tilePos)!=t)return false;
        var b=t.worldObj.getBlockType(t.tilePos);Object shim=LegacyContentRegistry.shimOf(b);
        return shim!=null&&"buildcraft.factory.BlockQuarry".equals(shim.getClass().getName())&&shim.getClass().getClassLoader() instanceof LegacyClassLoader;
    }
    private record State(int[] box,int[] target,double[] head,double speed,boolean active){}
    private static boolean valid(State s,TilePos p){
        int[] b=s.box;int[] t=s.target;double[] h=s.head;
        if(b[0]>b[3]||b[1]>b[4]||b[2]>b[5]||((long)b[3]-b[0])>128||((long)b[4]-b[1])>32||((long)b[5]-b[2])>128)return false;
        if(Math.abs((long)b[0]-p.x())>132||Math.abs((long)b[3]-p.x())>132||Math.abs((long)b[2]-p.z())>132||Math.abs((long)b[5]-p.z())>132||Math.abs((long)b[1]-p.y())>32||Math.abs((long)b[4]-p.y())>32)return false;
        if(!Double.isFinite(s.speed)||s.speed<0||s.speed>1)return false;
        for(double v:h)if(!Double.isFinite(v))return false;
        if(h[0]<b[0]-2.0||h[0]>b[3]+2.0||h[2]<b[2]-2.0||h[2]>b[5]+2.0||h[1]<p.y()-512.0||h[1]>p.y()+32.0)return false;
        return t[0]>=b[0]-2L&&t[0]<=b[3]+2L&&t[2]>=b[2]-2L&&t[2]<=b[5]+2L&&t[1]>=p.y()-512L&&t[1]<=p.y()+32L;
    }
    static byte[] encode(TileEntity tile)throws ReflectiveOperationException,IOException{
        if(!accepts(tile)||tile.worldObj==null||tile.worldObj.isClientSide||tile.isInvalid()||!physical(tile))return null;
        Class<?> c=tile.getClass();Object arm=c.getField("arm").get(tile),box=c.getField("box").get(tile);if(arm==null||box==null)return null;
        int[] b=new int[6],t=new int[3];double[] h=new double[3];Class<?> bc=box.getClass(),ac=arm.getClass();
        for(int i=0;i<6;i++)b[i]=bc.getField(BOUNDS[i]).getInt(box);
        for(int i=0;i<3;i++){t[i]=c.getField(TARGETS[i]).getInt(tile);h[i]=ac.getField(HEADS[i]).getDouble(arm);}
        double speed=ac.getField("speed").getDouble(arm);boolean active=c.getField("inProcess").getBoolean(tile);
        var st=new State(b,t,h,speed,active);if(!valid(st,tile.tilePos))return null;
        var buf=new ByteArrayOutputStream();try(var out=new DataOutputStream(buf)){for(int v:b)out.writeInt(v);for(int v:t)out.writeInt(v);for(double v:h)out.writeDouble(v);out.writeDouble(speed);out.writeBoolean(active);}return buf.toByteArray();
    }


    static boolean apply(TileEntity tile,byte[] body)throws ReflectiveOperationException,IOException{
        if(!accepts(tile)||body.length!=69||tile.worldObj==null||!tile.worldObj.isClientSide||!physical(tile))return false;
        int[] b=new int[6],t=new int[3];double[] h=new double[3];double speed;boolean active;
        try(var in=new DataInputStream(new ByteArrayInputStream(body))){for(int i=0;i<6;i++)b[i]=in.readInt();for(int i=0;i<3;i++)t[i]=in.readInt();for(int i=0;i<3;i++)h[i]=in.readDouble();speed=in.readDouble();active=in.readBoolean();}
        if(!valid(new State(b,t,h,speed,active),tile.tilePos))return false;
        Class<?> c=tile.getClass();Object box=c.getField("box").get(tile);if(box==null)return false;
        box.getClass().getMethod("initialize",int.class,int.class,int.class,int.class,int.class,int.class).invoke(box,b[0],b[1],b[2],b[3],b[4],b[5]);
        for(int i=0;i<3;i++){c.getField(TARGETS[i]).setInt(tile,t[i]);c.getField(HEADS[i]).setDouble(tile,h[i]);}
        c.getField("speed").setDouble(tile,speed);c.getField("inProcess").setBoolean(tile,active);


        c.getMethod("postPacketHandling",Packet230ModLoader.class).invoke(tile,new Packet230ModLoader(0));
        Object arm=c.getField("arm").get(tile);if(arm==null)return false;
        return attachVisual(tile,arm);
    }
    private record Visual(java.lang.ref.WeakReference<TileEntity> tile,Block<?> block,Entity[] parts){}
    private static final java.util.Map<TilePos,Visual> visuals=new java.util.HashMap<>();
    private static java.lang.ref.WeakReference<World> visualWorld=new java.lang.ref.WeakReference<>(null);
    private static void removeVisual(World w,Visual v){if(w==null)return;for(Entity e:v.parts){if(e!=null&&!e.removed){w.setEntityDead(e);e.remove();}}}
    private static synchronized void switchVisualWorld(World w){World old=visualWorld.get();if(old!=w){for(Visual v:visuals.values())removeVisual(old,v);visuals.clear();visualWorld=new java.lang.ref.WeakReference<>(w);}}




    private static synchronized boolean attachVisual(TileEntity tile,Object arm)throws ReflectiveOperationException{
        if(!(arm instanceof Entity a)||!a.getClass().getName().equals("buildcraft.factory.EntityMechanicalArm")||!(a.getClass().getClassLoader() instanceof LegacyClassLoader))return false;
        World w=tile.worldObj;switchVisualWorld(w);var pos=tile.tilePos;Entity[] parts=new Entity[5];parts[0]=a;int i=1;
        for(String name:new String[]{"xArm","yArm","zArm","head"}){var f=arm.getClass().getDeclaredField(name);f.setAccessible(true);Object e=f.get(arm);if(!(e instanceof Entity part)||!part.getClass().getName().equals("buildcraft.core.EntityBlock")||!(part.getClass().getClassLoader() instanceof LegacyClassLoader))return false;parts[i++]=part;}
        var old=visuals.get(pos);if(old!=null&&old.tile.get()==tile&&old.parts[0]==a)return true;
        if(old!=null)removeVisual(w,old);
        if(visuals.size()>=512){var it=visuals.entrySet().iterator();var e=it.next();removeVisual(w,e.getValue());it.remove();}
        for(Entity e:parts){if(e.world!=w||e.removed||!Double.isFinite(e.x)||!Double.isFinite(e.y)||!Double.isFinite(e.z)||Math.abs(e.x-pos.x())>132||Math.abs(e.z-pos.z())>132||Math.abs(e.y-pos.y())>512)return false;}
        for(Entity e:parts)if(!w.getLoadedEntityList().contains(e))w.entityJoinedWorld(e);
        visuals.put(pos,new Visual(new java.lang.ref.WeakReference<>(tile),w.getBlockType(pos),parts));return true;
    }
    public static synchronized void tickClient(World w){
        if(w==null||!w.isClientSide){switchVisualWorld(null);return;}switchVisualWorld(w);
        for(var it=visuals.entrySet().iterator();it.hasNext();){var entry=it.next();var p=entry.getKey();var v=entry.getValue();var t=v.tile.get();
            boolean loaded=w.isBlockLoaded(p);if(!loaded||t==null||t.isInvalid()||w.getBlockType(p)!=v.block||w.getTileEntity(p)!=t){
                removeVisual(w,v);it.remove();



                if(loaded&&t!=null&&w.getBlockType(p)!=v.block&&w.getTileEntity(p)==t)w.removeTileEntity(p);
            }
        }
    }
    private static final java.util.WeakHashMap<TileEntity,byte[]> last=new java.util.WeakHashMap<>();
    public static synchronized void tick(TileEntity tile){
        if(!accepts(tile)||tile.worldObj==null||tile.worldObj.isClientSide||tile.tilePos==null||tile.isInvalid())return;
        long n=tile.worldObj.getTotalWorldTime();if(Math.floorMod(n+tile.tilePos.x()+tile.tilePos.z(),5)!=0)return;
        try{byte[] next=encode(tile);if(next==null){last.remove(tile);return;}byte[] before=last.get(tile);if(java.util.Arrays.equals(next,before))return;last.put(tile,next);tile.worldObj.updateTileEntityChunkAndSendToPlayer(tile.tilePos,tile);}
        catch(ReflectiveOperationException|IOException|RuntimeException|LinkageError bad){last.remove(tile);}
    }
    public static byte[] remapOriginal(byte[] original,byte[] compatible){
        ClassReader r=new ClassReader(original);if(!r.getClassName().equals("buildcraft/factory/TileQuarry")||!LegacyPortalOriginCompat.sourceClass(original,SOURCE))return compatible;
        ClassNode n=new ClassNode();new ClassReader(compatible).accept(n,0);int count=0;
        for(var m:n.methods)if(m.name.equals("n_")&&m.desc.equals("()V")){for(var i:m.instructions.toArray())if(i.getOpcode()==Opcodes.RETURN){InsnList x=new InsnList();x.add(new VarInsnNode(Opcodes.ALOAD,0));x.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyBuildCraftTileSync","tick","(Lnet/minecraft/core/block/entity/TileEntity;)V",false));m.instructions.insertBefore(i,x);count++;}}
        if(count!=1)return compatible;ClassWriter w=new ClassWriter(ClassWriter.COMPUTE_MAXS);n.accept(w);Logger.info("[bc-quarry] original tile sync boundary enabled");return w.toByteArray();
    }
}
