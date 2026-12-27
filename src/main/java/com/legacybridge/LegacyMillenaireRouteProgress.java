package com.legacybridge;

import java.lang.reflect.Field;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.ArrayList;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.world.pos.TilePos;
import java.util.List;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.MobPathfinder;
import net.minecraft.core.world.pathfinder.Path;
import net.minecraft.src.PathPoint;
import net.minecraft.src.PathEntity;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;



public final class LegacyMillenaireRouteProgress {
    private static final String ORIGINAL =
            "fb307ad1432b81b20b92b6dc7a8c4ecfeb25768a74ee0d55057fafd44dd985de";
    private static final double THRESHOLD=0.0002d;
    private static final Field NATIVE_PATH=nativePathField();
    private LegacyMillenaireRouteProgress() {}

    private static Field nativePathField(){
        try{
            Field f=MobPathfinder.class.getDeclaredField("pathToEntity");
            f.setAccessible(true);
            return f;
        }catch(ReflectiveOperationException|RuntimeException unavailable){
            return null;
        }
    }

    private static double toward(double previousX,double previousZ,double x,double z,double targetX,double targetZ) {
        double oldX=previousX-targetX,oldZ=previousZ-targetZ,newX=x-targetX,newZ=z-targetZ;
        return oldX*oldX+oldZ*oldZ-newX*newX-newZ*newZ;
    }

    public static double evaluate(double goalProgress,Entity actor,double previousX,double previousZ,List<?> sourcePath) {
        if(goalProgress>=THRESHOLD||actor==null||sourcePath==null||sourcePath.isEmpty())return goalProgress;
        if(!Double.isFinite(previousX)||!Double.isFinite(previousZ))return goalProgress;
        double x=actor.x,z=actor.z,dx=x-previousX,dz=z-previousZ;

        double moved=dx*dx+dz*dz;
        if(moved<0.000025d||moved>0.25d)return goalProgress;
        if(NATIVE_PATH!=null&&actor instanceof MobPathfinder npc)try{
            if(NATIVE_PATH.get(npc) instanceof Path path&&!path.isDone()){
                var pos=path.getPos(actor);
                if(pos!=null&&Double.isFinite(pos.x())&&Double.isFinite(pos.z()))
                    return Math.max(goalProgress,toward(previousX,previousZ,x,z,pos.x(),pos.z()));
            }
        }catch(ReflectiveOperationException|RuntimeException ignored){}


        try{
            for(int i=0,n=Math.min(2,sourcePath.size());i<n;i++){
                if(!(sourcePath.get(i) instanceof PathPoint point))break;
                double tx=point.xCoord+0.5d,tz=point.zCoord+0.5d,rx=x-tx,rz=z-tz;
                if(rx*rx+rz*rz<0.16d&&Math.abs(actor.y-point.yCoord)<1d)continue;
                return Math.max(goalProgress,toward(previousX,previousZ,x,z,tx,tz));
            }
        }catch(IndexOutOfBoundsException updatedRoute){
            return goalProgress;
        }
        return goalProgress;
    }

    private record IdleWander(String goal) {}





    public static boolean clearFinishedWorkPath(Entity actor,boolean stop,boolean random,String goal){
        if(actor==null||actor.world==null||actor.world.isClientSide||!(actor instanceof LegacyEntityState state))return stop;
        IdleWander previous=(IdleWander)state.lb$legacyAttachment(IdleWander.class);
        if(!stop||!random||!("gorest".equals(goal)||"patrol".equals(goal))){
            if(previous!=null)state.lb$setLegacyAttachment(IdleWander.class,null);
            return stop;
        }
        if(previous==null||!goal.equals(previous.goal())){
            state.lb$setLegacyAttachment(IdleWander.class,new IdleWander(goal));
            return true;
        }
        return false;
    }

    private static AbstractInsnNode prior(AbstractInsnNode node){
        do{node=node.getPrevious();}while(node!=null&&node.getOpcode()<0);
        return node;
    }

    private static boolean preserveIdleWander(MethodNode method,String owner){
        if(!"w_".equals(method.name)||!"()V".equals(method.desc))return false;
        for(AbstractInsnNode insn:method.instructions.toArray()){
            if(!(insn instanceof MethodInsnNode call)||call.getOpcode()!=Opcodes.INVOKESTATIC
                    ||!"MLHelper".equals(call.owner)||!"setPrivateValue".equals(call.name)
                    ||!"(Ljava/lang/Class;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;Ljava/lang/Object;)V".equals(call.desc))continue;
            AbstractInsnNode n=prior(insn);
            if(n==null||n.getOpcode()!=Opcodes.ACONST_NULL)continue;
            n=prior(n);if(!(n instanceof LdcInsnNode shortName)||!"a".equals(shortName.cst))continue;
            n=prior(n);if(!(n instanceof LdcInsnNode path)||!"pathToEntity".equals(path.cst))continue;
            n=prior(n);if(!(n instanceof VarInsnNode v)||v.getOpcode()!=Opcodes.ALOAD||v.var!=0)continue;
            n=prior(n);if(!(n instanceof LdcInsnNode type)||!Type.getObjectType("ii").equals(type.cst))continue;
            n=prior(n);if(!(n instanceof JumpInsnNode gate)||gate.getOpcode()!=Opcodes.IFEQ)continue;
            n=prior(n);if(!(n instanceof FieldInsnNode stop)||stop.getOpcode()!=Opcodes.GETFIELD
                    ||!owner.equals(stop.owner)||!"stopMoving".equals(stop.name)||!"Z".equals(stop.desc))continue;
            InsnList patch=new InsnList();
            patch.add(new InsnNode(Opcodes.DUP));
            patch.add(new FieldInsnNode(Opcodes.GETFIELD,owner,"stopMoving","Z"));
            patch.add(new VarInsnNode(Opcodes.ALOAD,0));
            patch.add(new FieldInsnNode(Opcodes.GETFIELD,owner,"allowRandomMoves","Z"));
            patch.add(new VarInsnNode(Opcodes.ALOAD,0));
            patch.add(new FieldInsnNode(Opcodes.GETFIELD,owner,"goalKey","Ljava/lang/String;"));
            patch.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyMillenaireRouteProgress",
                "clearFinishedWorkPath","(Lnet/minecraft/core/entity/Entity;ZZLjava/lang/String;)Z",false));
            method.instructions.insertBefore(stop,patch);
            method.instructions.remove(stop);
            method.maxStack=Math.max(method.maxStack,4);
            return true;
        }
        return false;
    }



    public static PathEntity markWorkPath(PathEntity path){
        if(path!=null)path.lb$markMillenaireWorkPath();
        return path;
    }




    public static List<?> normalizeOakDoorWaypoints(List<?> route,Entity actor){
        if(route==null||route.isEmpty()||actor==null||actor.world==null||actor.world.isClientSide)return route;
        List<Object> copy=null;
        int n=route.size();
        for(int i=0;i<n;i++){
            Object original=route.get(i);
            if(!(original instanceof PathPoint p)||p.yCoord<1||p.yCoord>=actor.world.getHeightBlocks())continue;
            if(!actor.world.isChunkLoaded(Math.floorDiv(p.xCoord,16),Math.floorDiv(p.zCoord,16)))continue;
            var upper=new TilePos(p.xCoord,p.yCoord,p.zCoord);
            if(actor.world.getBlockType(upper)!=Blocks.DOOR_PLANKS_OAK_TOP)continue;
            var lower=new TilePos(p.xCoord,p.yCoord-1,p.zCoord);
            if(actor.world.getBlockType(lower)!=Blocks.DOOR_PLANKS_OAK_BOTTOM)continue;
            if(copy==null)copy=new ArrayList<>(route);
            copy.set(i,new PathPoint(p.xCoord,p.yCoord-1,p.zCoord));
        }
        return copy==null?route:copy;
    }

    private static boolean markOriginalWorkPath(MethodNode method){
        if(!"moveToPoint".equals(method.name)||!"(LMLPoint;)V".equals(method.desc))return false;
        for(AbstractInsnNode insn:method.instructions.toArray()){
            if(!(insn instanceof MethodInsnNode call)||call.getOpcode()!=Opcodes.INVOKESPECIAL
                    ||!"dh".equals(call.owner)||!"<init>".equals(call.name)||!"([Ld;)V".equals(call.desc))continue;
            if(!(next(insn) instanceof VarInsnNode store)||store.getOpcode()!=Opcodes.ASTORE||store.var!=3)continue;
            method.instructions.insert(insn,new MethodInsnNode(Opcodes.INVOKESTATIC,
                    "com/legacybridge/LegacyMillenaireRouteProgress","markWorkPath",
                    "(Lnet/minecraft/src/PathEntity;)Lnet/minecraft/src/PathEntity;",false));
            return true;
        }
        return false;
    }

    static byte[] remapOriginal(byte[] source) {
        try {
            ClassReader reader=new ClassReader(source);
            if(!"MLEntityVillager".equals(reader.getClassName())
                    ||!ORIGINAL.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(source))))return source;
            ClassNode type=new ClassNode();
            reader.accept(type,0);
            boolean wanderPatched=false;
            for(MethodNode method:type.methods)wanderPatched|=preserveIdleWander(method,reader.getClassName());
            if(!wanderPatched)Logger.warn("[millenaire] exact idle wander gate was not found");
            boolean workPathMarked=false;
            for(MethodNode method:type.methods)workPathMarked|=markOriginalWorkPath(method);
            if(!workPathMarked)Logger.warn("[millenaire] exact work path construction was not found");
            boolean doorPathNormalized=false;
            for(MethodNode method:type.methods){
                if(!"moveToPoint".equals(method.name)||!"(LMLPoint;)V".equals(method.desc))continue;
                for(AbstractInsnNode insn:method.instructions.toArray()){
                    if(!(insn instanceof MethodInsnNode call)||call.getOpcode()!=Opcodes.INVOKEVIRTUAL
                            ||!reader.getClassName().equals(call.owner)||!"computeNewPath".equals(call.name)
                            ||!"(LMLPoint;)Ljava/util/List;".equals(call.desc))continue;
                    if(!(next(insn) instanceof FieldInsnNode write)||write.getOpcode()!=Opcodes.PUTFIELD
                            ||!"pathpoints".equals(write.name))continue;
                    InsnList patch=new InsnList();
                    patch.add(new VarInsnNode(Opcodes.ALOAD,0));
                    patch.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyMillenaireRouteProgress",
                        "normalizeOakDoorWaypoints","(Ljava/util/List;Lnet/minecraft/core/entity/Entity;)Ljava/util/List;",false));
                    method.instructions.insert(insn,patch);
                    method.maxStack=Math.max(method.maxStack,4);
                    doorPathNormalized=true;
                }
            }
            if(!doorPathNormalized)Logger.warn("[millenaire] exact door path boundary was not found");
            for(MethodNode method:type.methods){
                if(!"()V".equals(method.desc))continue;
                for(AbstractInsnNode insn:method.instructions.toArray()){
                    if(insn.getOpcode()!=Opcodes.DSUB)continue;
                    AbstractInsnNode threshold=next(insn),cmp=next(threshold),jump=next(cmp);
                    if(!(threshold instanceof LdcInsnNode constant)||!(constant.cst instanceof Double value)||value!=THRESHOLD
                            ||cmp==null||cmp.getOpcode()!=Opcodes.DCMPG||jump==null||jump.getOpcode()!=Opcodes.IFGE)continue;
                    InsnList patch=new InsnList();
                    patch.add(new VarInsnNode(Opcodes.ALOAD,0));
                    for(String axis:List.of("x","z")){
                        patch.add(new VarInsnNode(Opcodes.ALOAD,0));
                        patch.add(new FieldInsnNode(Opcodes.GETFIELD,reader.getClassName(),"prevPoint","LMLPoint;"));
                        patch.add(new FieldInsnNode(Opcodes.GETFIELD,"MLPoint",axis,"D"));
                    }
                    patch.add(new VarInsnNode(Opcodes.ALOAD,0));
                    patch.add(new FieldInsnNode(Opcodes.GETFIELD,reader.getClassName(),"pathpoints","Ljava/util/List;"));
                    patch.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyMillenaireRouteProgress","evaluate",
                        "(DLnet/minecraft/core/entity/Entity;DDLjava/util/List;)D",false));
                    method.instructions.insert(insn,patch);
                    method.maxStack=Math.max(method.maxStack,8);
                    ClassWriter writer=new ClassWriter(0);
                    type.accept(writer);
                    Logger.info("[millenaire] original stuck counter now also measures active route progress");
                    return writer.toByteArray();
                }
            }
        }catch(Exception|LinkageError failure){
            Logger.warn("[millenaire] route progress patch rejected: "+failure);
        }
        return source;
    }

    private static AbstractInsnNode next(AbstractInsnNode node){
        if(node==null)return null;
        do{node=node.getNext();}while(node!=null&&node.getOpcode()<0);
        return node;
    }
}
