package com.legacybridge;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.world.World;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;







public final class LegacyMillenaireGenerationCompat implements Opcodes {
    private static final String SELF="com/legacybridge/LegacyMillenaireGenerationCompat";
    private static final String PATCH="c8ffc318104ef8fbd778f1efc3a86070753209b9c023057377d2c750fb6ee208";
    private static final String BASE_CLASS="1939b2490244b2fd6b0aac1311c725ff3fcdd6ff8acdfd116197eacea0d37ad0";
    private static final String PATCH_CLASS="154815e55a2abd1aac5fd9165083c1595e30a595468af051f776a5101e767ac6";
    public static final int CLEARANCE=32;
    static final int RECENT_LIMIT=1024;


    private static final Map<World,LinkedHashSet<Long>> RECENT=new WeakHashMap<>();
    private LegacyMillenaireGenerationCompat(){}



    static boolean verifiedPatch(File jar)throws IOException {
        return jar!=null&&jar.length()==1768026L&&PATCH.equals(LegacyArchiveCache.fingerprint(jar.toPath()));
    }

    private static long key(int x,int z){return ((long)Math.floorDiv(x,16)<<32)|(Math.floorDiv(z,16)&0xffffffffL);}
    private static long chunkKey(int x,int z){return ((long)x<<32)|(z&0xffffffffL);}
    private static boolean active(World world){return LegacyWorldGen.isDecorating()&&!world.players.isEmpty();}
    private static boolean near(World w,double minx,double minz,double maxx,double maxz){
        for(Player p:w.players){
            if(p==null)continue;
            double dx=Math.max(0,Math.max(minx-p.x,p.x-maxx));
            double dz=Math.max(0,Math.max(minz-p.z,p.z-maxz));
            if(dx*dx+dz*dz<(double)CLEARANCE*CLEARANCE)return true;
        }
        return false;
    }




    public static synchronized void remember(World world,int x,int z){
        if(!LegacyWorldGen.isDecorating())return;
        if(world.players.isEmpty()){RECENT.remove(world);return;}
        var recent=RECENT.computeIfAbsent(world,k->new LinkedHashSet<>());
        long k=key(x,z);
        recent.remove(k);
        recent.add(k);

        for(Player p:world.players){
            if(p==null)continue;
            int minx=(int)Math.floor((p.x-CLEARANCE)/16),maxx=(int)Math.floor((p.x+CLEARANCE)/16);
            int minz=(int)Math.floor((p.z-CLEARANCE)/16),maxz=(int)Math.floor((p.z+CLEARANCE)/16);
            for(int cx=minx;cx<=maxx;cx++)for(int cz=minz;cz<=maxz;cz++){
                double dx=p.x-(cx*16.0+8),dz=p.z-(cz*16.0+8);
                if(dx*dx+dz*dz<(double)CLEARANCE*CLEARANCE)recent.remove(chunkKey(cx,cz));
            }
        }
        while(recent.size()>RECENT_LIMIT){var first=recent.iterator();first.next();first.remove();}
    }



    public static boolean locationReady(World world,int minx,int miny,int minz,int maxx,int maxy,int maxz){
        int x=(int)(((long)minx+maxx)/2),z=(int)(((long)minz+maxz)/2);
        return siteAllowed(world,x,z)&&world.areBlocksLoaded(minx,miny,minz,maxx,maxy,maxz);
    }

    public static synchronized boolean siteAllowed(World world,int x,int z){
        if(!active(world))return true;
        long k=key(x,z);
        var recent=RECENT.get(world);
        if(recent==null||!recent.contains(k))return false;
        double cx=Math.floorDiv(x,16)*16.0+8,cz=Math.floorDiv(z,16)*16.0+8;


        if(near(world,x,z,x,z)||near(world,cx,cz,cx,cz)){
            recent.remove(k);
            return false;
        }
        return true;
    }

    private record Bounds(Field minx,Field minz,Field maxx,Field maxz){}
    private static Field declared(Class<?> type,String n)throws ReflectiveOperationException{
        Field f=type.getDeclaredField(n);f.setAccessible(true);return f;
    }
    private static final ClassValue<Bounds> BOUNDS=new ClassValue<>(){
        @Override protected Bounds computeValue(Class<?> type){
            try{return new Bounds(declared(type,"minxMargin"),declared(type,"minzMargin"),declared(type,"maxxMargin"),declared(type,"maxzMargin"));}
            catch(ReflectiveOperationException e){throw new IllegalStateException("Cannot read exact Millenaire building margins",e);}
        }
    };



    public static boolean footprintsAllowed(World world,List<?> plans){
        if(!active(world))return true;
        try{
            for(Object p:plans){
                var b=BOUNDS.get(p.getClass());
                if(near(world,b.minx.getInt(p),b.minz.getInt(p),b.maxx.getInt(p),b.maxz.getInt(p)))return false;
            }
            return true;
        }catch(ReflectiveOperationException|RuntimeException e){
            Logger.warn("[millenaire] Refused natural village without verified building margins: "+e);
            return false;
        }
    }

    private static AbstractInsnNode prev(AbstractInsnNode n){do{n=n.getPrevious();}while(n!=null&&n.getOpcode()<0);return n;}
    private static AbstractInsnNode next(AbstractInsnNode n){do{n=n.getNext();}while(n!=null&&n.getOpcode()<0);return n;}
    private static boolean call(AbstractInsnNode n,String owner,String name,String desc){return n instanceof MethodInsnNode m&&m.owner.equals(owner)&&m.name.equals(name)&&m.desc.equals(desc);}
    private static boolean variable(AbstractInsnNode n,int op,int id){return n instanceof VarInsnNode v&&v.getOpcode()==op&&v.var==id;}
    private static void vetoBefore(MethodNode method,AbstractInsnNode anchor,InsnList args,String name,String desc){
        vetoBefore(method,anchor,args,SELF,name,desc);
    }
    private static void vetoBefore(MethodNode method,AbstractInsnNode anchor,InsnList args,String owner,String name,String desc){
        LabelNode proceed=new LabelNode();
        args.add(new MethodInsnNode(INVOKESTATIC,owner,name,desc,false));
        args.add(new JumpInsnNode(IFNE,proceed));args.add(new InsnNode(ICONST_0));args.add(new InsnNode(IRETURN));
        args.add(proceed);args.add(new FrameNode(F_SAME,0,null,0,null));
        method.instructions.insertBefore(anchor,args);
    }






    private static final String LONE_HELPER="lb$millenaireLoneClear";
    private static final String LONE_DESC="(ZLMLPoint;I)Z";
    private static MethodNode loneHelper(){
        MethodNode m=new MethodNode(ACC_PRIVATE|ACC_STATIC|ACC_SYNTHETIC,LONE_HELPER,LONE_DESC,null,null);
        var i=m.instructions;LabelNode loop=new LabelNode(),pass=new LabelNode();
        i.add(new VarInsnNode(ILOAD,0));i.add(new JumpInsnNode(IFEQ,pass));
        i.add(new FieldInsnNode(GETSTATIC,"mod_Millenaire","loneBuildingsPos","Ljava/util/Vector;"));
        i.add(new MethodInsnNode(INVOKEVIRTUAL,"java/util/Vector","iterator","()Ljava/util/Iterator;",false));i.add(new VarInsnNode(ASTORE,3));
        i.add(loop);i.add(new FrameNode(F_APPEND,1,new Object[]{"java/util/Iterator"},0,null));
        i.add(new VarInsnNode(ALOAD,3));i.add(new MethodInsnNode(INVOKEINTERFACE,"java/util/Iterator","hasNext","()Z",true));i.add(new JumpInsnNode(IFEQ,pass));
        i.add(new VarInsnNode(ALOAD,1));i.add(new VarInsnNode(ALOAD,3));i.add(new MethodInsnNode(INVOKEINTERFACE,"java/util/Iterator","next","()Ljava/lang/Object;",true));i.add(new TypeInsnNode(CHECKCAST,"MLPoint"));
        i.add(new MethodInsnNode(INVOKEVIRTUAL,"MLPoint","distanceTo","(LMLPoint;)D",false));i.add(new VarInsnNode(ILOAD,2));i.add(new InsnNode(I2D));i.add(new InsnNode(DCMPG));i.add(new JumpInsnNode(IFGE,loop));
        i.add(new InsnNode(ICONST_0));i.add(new InsnNode(IRETURN));
        i.add(pass);i.add(new FrameNode(F_CHOP,1,null,0,null));i.add(new InsnNode(ICONST_1));i.add(new InsnNode(IRETURN));
        return m;
    }



    static byte[] remapOriginal(byte[] bytes){
        boolean base=LegacyPortalOriginCompat.sourceClass(bytes,BASE_CLASS);
        if(!base&&!LegacyPortalOriginCompat.sourceClass(bytes,PATCH_CLASS))return bytes;
        ClassReader reader=new ClassReader(bytes);ClassNode type=new ClassNode();reader.accept(type,0);
        if(!"MLWorldGenVillage".equals(type.name))return bytes;
        int marks=0,checks=0,sites=0,footprints=0,lones=0,catches=0;
        for(MethodNode m:type.methods){
            if(m.name.equals("a")&&m.desc.equals("(Lfd;Ljava/util/Random;III)Z")){
                InsnList in=new InsnList();in.add(new VarInsnNode(ALOAD,1));in.add(new VarInsnNode(ILOAD,3));in.add(new VarInsnNode(ILOAD,5));
                in.add(new MethodInsnNode(INVOKESTATIC,SELF,"remember","(Lfd;II)V",false));m.instructions.insert(in);marks++;
            }else if(m.name.equals("testLocation")&&m.desc.equals("(Lfd;Ljava/util/Random;IIIZZZILMLVillageType;Ljava/lang/String;)Z")){
                for(AbstractInsnNode n:m.instructions.toArray()){
                    if(base&&n instanceof FieldInsnNode f&&f.getOpcode()==GETSTATIC&&f.owner.equals("mod_Millenaire")&&f.name.equals("villagesPos")){
                        AbstractInsnNode jump=prev(n);
                        if(jump instanceof JumpInsnNode j&&j.getOpcode()==IFEQ&&variable(prev(jump),ILOAD,6)){
                            AbstractInsnNode anchor=next(j.label);
                            if(anchor instanceof FieldInsnNode debug&&debug.getOpcode()==GETSTATIC&&debug.owner.equals("MLN")&&debug.name.equals("WorldGeneration")){
                                InsnList a=new InsnList();a.add(new VarInsnNode(ILOAD,6));a.add(new VarInsnNode(ALOAD,12));a.add(new VarInsnNode(ILOAD,9));
                                vetoBefore(m,anchor,a,type.name,LONE_HELPER,LONE_DESC);lones++;
                            }
                        }
                    }else if(base&&call(n,"MLN","printException","(Ljava/lang/Exception;)V")){
                        AbstractInsnNode result=next(n);
                        if(result.getOpcode()==ICONST_1&&next(result).getOpcode()==IRETURN){m.instructions.set(result,new InsnNode(ICONST_0));catches++;}
                    }else if(call(n,"fd","a","(IIIIII)Z")){
                        m.instructions.set(n,new MethodInsnNode(INVOKESTATIC,SELF,"locationReady","(Lfd;IIIIII)Z",false));checks++;
                    }else if(n instanceof FieldInsnNode f&&f.getOpcode()==GETSTATIC&&f.owner.equals(type.name)&&f.name.equals("coordsTried")){

                        AbstractInsnNode store=prev(n),anchor=prev(store);
                        if(variable(store,LSTORE,14)&&call(anchor,"java/lang/System","nanoTime","()J")){
                            InsnList a=new InsnList();a.add(new VarInsnNode(ALOAD,1));a.add(new VarInsnNode(ILOAD,3));a.add(new VarInsnNode(ILOAD,5));
                            vetoBefore(m,anchor,a,"siteAllowed","(Lfd;II)Z");sites++;
                        }
                    }
                }
            }else if(m.name.equals("generate")&&m.desc.equals("(LMLPoint;Lfd;LMLVillageType;ZLjava/util/Random;ILjava/lang/String;)Z")){
                for(AbstractInsnNode n:m.instructions.toArray())if(n instanceof FieldInsnNode f&&f.getOpcode()==GETFIELD&&f.owner.equals("MLVillageType")&&f.name.equals("centreBuilding")){

                    AbstractInsnNode recv=prev(n),store=prev(recv),anchor=prev(store);
                    if(variable(recv,ALOAD,3)&&variable(store,LSTORE,8)&&call(anchor,"java/lang/System","nanoTime","()J")&&variable(next(n),ALOAD,2)){
                        InsnList a=new InsnList();a.add(new VarInsnNode(ALOAD,2));a.add(new VarInsnNode(ALOAD,11));
                        vetoBefore(m,anchor,a,"footprintsAllowed","(Lfd;Ljava/util/List;)Z");footprints++;
                    }
                }
            }
        }
        if(marks!=1||checks!=2||sites!=1||footprints!=1||lones!=(base?1:0)||catches!=(base?1:0)){Logger.warn("[millenaire] generation site audit refused "+marks+"/"+checks+"/"+sites+"/"+footprints+"/"+lones+"/"+catches);return bytes;}
        if(base)type.methods.add(loneHelper());
        ClassWriter writer=new ClassWriter(reader,ClassWriter.COMPUTE_MAXS);type.accept(writer);
        Logger.info("[millenaire] exact natural generation: fresh centre and 32-block player/plan clearance; manual generation unchanged"+(base?"; upstream 1.4.4b lone-building separation and caught-failure result backported":""));
        return writer.toByteArray();
    }
}
