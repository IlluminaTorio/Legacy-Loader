package com.legacybridge;

import java.lang.reflect.Field;
import java.util.*;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.MobPathfinder;
import net.minecraft.core.world.pos.TilePos;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;






public final class LegacyMillenaireSaplingCompat implements Opcodes {
    private static final String SHA="faa0486b6269d0e054dc141a15165325e72f41dae79e2e50c9cfe612d9e23d36";
    private static final String CHOP_SHA="3d1af05e6b45a82f5459abbe6ec36130588f63d66147f1a83e16bc90767880c3";
    private static final String VILLAGER_SHA="fb307ad1432b81b20b92b6dc7a8c4ecfeb25768a74ee0d55057fafd44dd985de";
    private static final long RETRY_NANOS=30_000_000_000L;
    private static final Map<Object,Map<TilePos,Long>> BLOCKED=new WeakHashMap<>();
    private static final Set<Object> BAD_START=Collections.newSetFromMap(new WeakHashMap<>());
    private LegacyMillenaireSaplingCompat(){}
    private static Field declared(Object instance,String name)throws ReflectiveOperationException{
        for(Class<?> type=instance.getClass();type!=null;type=type.getSuperclass())try{Field f=type.getDeclaredField(name);f.setAccessible(true);return f;}catch(NoSuchFieldException ignored){}
        throw new NoSuchFieldException(name);
    }
    private static TilePos point(Object destination)throws ReflectiveOperationException{
        return new TilePos(((Number)destination.getClass().getMethod("getiX").invoke(destination)).intValue(),((Number)destination.getClass().getMethod("getiY").invoke(destination)).intValue(),((Number)destination.getClass().getMethod("getiZ").invoke(destination)).intValue());
    }
    private static synchronized boolean blocked(Object villager,TilePos p){
        Map<TilePos,Long> failures=BLOCKED.get(villager);if(failures==null)return false;
        long now=System.nanoTime();failures.values().removeIf(until->until-now<=0);
        return failures.containsKey(p);
    }



    public static Object plantingLocation(Object building,Object villager){
        try{
            Object first=building.getClass().getMethod("getPlantingLocation").invoke(building);
            if(first==null||!blocked(villager,point(first)))return first;
            if(!(villager instanceof Entity actor))return null;
            for(Object p:(Iterable<?>)declared(building,"woodspawn").get(building)){
                TilePos at=point(p);
                if(blocked(villager,at)||at.y<0||at.y>=actor.world.getHeightBlocks()||!actor.world.isBlockLoaded(at))continue;
                int id=com.legacybridge.bridge.LegacyEngineBridge.getBlockId(actor.world,at.x,at.y,at.z);
                if(id==0||id==78)return p;
            }
            return null;
        }catch(ReflectiveOperationException e){throw new IllegalStateException("Cannot inspect exact original planting sites",e);}
    }
    public static synchronized void rememberUnreachablePlanting(Object villager){
        if(BAD_START.remove(villager))return;
        try{
            Object p=declared(villager,"destPoint").get(villager);
            if(p==null)return;
            TilePos at=point(p);
            Map<TilePos,Long> failures=BLOCKED.computeIfAbsent(villager,k->new HashMap<>());
            long now=System.nanoTime();failures.values().removeIf(until->until-now<=0);
            if(!failures.containsKey(at))Logger.info("[millenaire] original planting destination unavailable for original path-cache window: "+villager+" "+at);
            failures.put(at,now+RETRY_NANOS);
        }catch(ReflectiveOperationException e){throw new IllegalStateException("Cannot record exact original failed planting target",e);}
    }



    public static void clearFailedPath(Object villager,Object destination,Throwable failure){
        try{
            Field pathpoints=declared(villager,"pathpoints");
            Object old=pathpoints.get(villager);int stale=old instanceof Collection<?> c?c.size():0;
            pathpoints.set(villager,null);clearNativePath(villager);
            int code=declared(failure,"errorCode").getInt(failure);
            synchronized(LegacyMillenaireSaplingCompat.class){if(code==0&&"plantsaplings".equals(declared(villager,"goalKey").get(villager)))BAD_START.add(villager);else BAD_START.remove(villager);}
            if(stale>0||"plantsaplings".equals(declared(villager,"goalKey").get(villager)))Logger.info("[millenaire] actual original PathingException code="+code+" stalePoints="+stale+" cleared=true goal="+declared(villager,"goalKey").get(villager)+" actor="+villager+" target="+destination);
        }catch(ReflectiveOperationException e){throw new IllegalStateException("Cannot clear exact original failed path",e);}
    }
    public static void clearNativePath(Object villager){
        if(villager instanceof MobPathfinder actor)actor.setPathToEntity(null);


        try{
            for(Class<?> type=villager.getClass();type!=null;type=type.getSuperclass())for(Field f:type.getDeclaredFields())if(f.getName().equals("pathToEntity")&&net.minecraft.src.PathEntity.class.isAssignableFrom(f.getType())){f.setAccessible(true);f.set(villager,null);}
        }catch(ReflectiveOperationException e){throw new IllegalStateException("Cannot clear failed original follower path",e);}
    }



    private static byte[] remapOriginalChop(ClassReader r,byte[] bytes){
        if(!LegacyPortalOriginCompat.sourceClass(bytes,CHOP_SHA))return bytes;
        ClassNode c=new ClassNode();r.accept(c,0);int changed=0;
        for(MethodNode m:c.methods)if(m.name.equals("priority")&&m.desc.equals("(LMLEntityVillager;)I"))
            for(AbstractInsnNode insn:m.instructions.toArray())if(insn instanceof MethodInsnNode call&&call.owner.equals("MLEntityVillager")&&call.name.equals("countInv")&&call.desc.equals("(II)I")){
                AbstractInsnNode meta=prev(call),id=prev(meta),wood=prev(id),actor=prev(wood);
                if(meta.getOpcode()!=ICONST_M1||!(id instanceof FieldInsnNode f)||!f.owner.equals("uu")||!f.name.equals("bn")||!(wood instanceof FieldInsnNode w)||!w.owner.equals("uu")||!w.name.equals("K")||!(actor instanceof VarInsnNode a)||a.var!=1||a.getOpcode()!=ALOAD||next(call).getOpcode()!=ISUB)return bytes;
                m.instructions.set(meta,new InsnNode(ICONST_0));
                InsnList sum=new InsnList();
                for(int species=1;species<=2;species++){
                    sum.add(new VarInsnNode(ALOAD,1));sum.add(new FieldInsnNode(GETSTATIC,"uu","K","Luu;"));sum.add(new FieldInsnNode(GETFIELD,"uu","bn","I"));
                    sum.add(new InsnNode(species==1?ICONST_1:ICONST_2));
                    sum.add(new MethodInsnNode(INVOKEVIRTUAL,"MLEntityVillager","countInv","(II)I",false));sum.add(new InsnNode(IADD));
                }
                m.instructions.insert(call,sum);changed++;
            }
        if(changed!=1)return bytes;
        ClassWriter writer=new ClassWriter(r,ClassWriter.COMPUTE_MAXS);c.accept(writer);
        Logger.info("[millenaire] exact original chop priority counts all three carried wood species (formula unchanged)");
        return writer.toByteArray();
    }
    private static byte[] remapOriginalVillager(ClassReader r,byte[] bytes){
        if(!LegacyPortalOriginCompat.sourceClass(bytes,VILLAGER_SHA))return bytes;
        ClassNode c=new ClassNode();r.accept(c,0);int catches=0,callbacks=0;
        for(MethodNode m:c.methods)if(m.name.equals("moveToPoint")&&m.desc.equals("(LMLPoint;)V")){
            for(TryCatchBlockNode tc:m.tryCatchBlocks)if("MLAStarPathing$PathingException".equals(tc.type)){
                AbstractInsnNode insn=tc.handler;while(insn!=null&&insn.getOpcode()<0)insn=insn.getNext();
                if(!(insn instanceof VarInsnNode store)||store.getOpcode()!=ASTORE)return bytes;
                InsnList clear=new InsnList();clear.add(new VarInsnNode(ALOAD,0));clear.add(new VarInsnNode(ALOAD,1));clear.add(new VarInsnNode(ALOAD,store.var));clear.add(new MethodInsnNode(INVOKESTATIC,"com/legacybridge/LegacyMillenaireSaplingCompat","clearFailedPath","(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Throwable;)V",false));m.instructions.insert(store,clear);catches++;
            }
            for(AbstractInsnNode insn:m.instructions.toArray())if(insn instanceof MethodInsnNode call&&call.owner.equals("MLGoal")&&call.name.equals("unreachableDestination")&&call.desc.equals("(LMLEntityVillager;)Z")){
                InsnList clear=new InsnList();clear.add(new VarInsnNode(ALOAD,0));clear.add(new MethodInsnNode(INVOKESTATIC,"com/legacybridge/LegacyMillenaireSaplingCompat","clearNativePath","(Ljava/lang/Object;)V",false));m.instructions.insertBefore(call,clear);callbacks++;
            }
        }
        if(catches!=1||callbacks!=1)return bytes;
        ClassWriter writer=new ClassWriter(r,ClassWriter.COMPUTE_MAXS);c.accept(writer);
        Logger.info("[millenaire] exact original failed path clears stale original and native follower routes");
        return writer.toByteArray();
    }



    public static boolean placeSapling(Object villager,Object destination,int id,int meta){
        if(!(villager instanceof net.minecraft.core.entity.Entity entity)||destination==null||id!=6||meta<0||meta>2)return false;
        try{
            int x=((Number)destination.getClass().getMethod("getiX").invoke(destination)).intValue();
            int y=((Number)destination.getClass().getMethod("getiY").invoke(destination)).intValue();
            int z=((Number)destination.getClass().getMethod("getiZ").invoke(destination)).intValue();
            return com.legacybridge.bridge.LegacyEngineBridge.setBlockAndMetadataWithNotify(entity.world,x,y,z,id,meta);
        }catch(ReflectiveOperationException e){throw new IllegalStateException("Cannot resolve exact original Millenaire planting coordinates",e);}
    }
    private static AbstractInsnNode prev(AbstractInsnNode n){do{n=n.getPrevious();}while(n!=null&&n.getOpcode()<0);return n;}
    private static AbstractInsnNode next(AbstractInsnNode n){do{n=n.getNext();}while(n!=null&&n.getOpcode()<0);return n;}
    static byte[] remapOriginal(byte[] bytes){
        ClassReader r=new ClassReader(bytes);
        if("MLEntityVillager".equals(r.getClassName()))return remapOriginalVillager(r,bytes);
        if("MLGoalLumbermanChopTrees".equals(r.getClassName()))return remapOriginalChop(r,bytes);
        if(!"MLGoalLumbermanPlantSaplings".equals(r.getClassName())||!LegacyPortalOriginCompat.sourceClass(bytes,SHA))return bytes;
        ClassNode c=new ClassNode();r.accept(c,0);
        int reads=0,display=0,placement=0,selection=0,unreachable=0;
        for(MethodNode m:c.methods){
            if((m.name.equals("isPossible")&&m.desc.equals("(LMLEntityVillager;)Z"))||(m.name.equals("getDestination")&&m.desc.equals("(LMLEntityVillager;)LMLPoint;"))){
                for(AbstractInsnNode insn:m.instructions.toArray())if(insn instanceof MethodInsnNode call&&call.owner.equals("MLTileEntityBuilding")&&call.name.equals("getPlantingLocation")&&call.desc.equals("()LMLPoint;")){
                    m.instructions.insertBefore(call,new VarInsnNode(ALOAD,1));
                    MethodInsnNode replacement=new MethodInsnNode(INVOKESTATIC,"com/legacybridge/LegacyMillenaireSaplingCompat","plantingLocation","(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;",false);
                    m.instructions.set(call,replacement);m.instructions.insert(replacement,new TypeInsnNode(CHECKCAST,"MLPoint"));selection++;
                }
            }else if(m.name.equals("unreachableDestination")&&m.desc.equals("(LMLEntityVillager;)Z")){
                for(AbstractInsnNode insn:m.instructions.toArray())if(insn.getOpcode()==IRETURN&&prev(insn).getOpcode()==ICONST_0){
                    InsnList mark=new InsnList();mark.add(new VarInsnNode(ALOAD,1));mark.add(new MethodInsnNode(INVOKESTATIC,"com/legacybridge/LegacyMillenaireSaplingCompat","rememberUnreachablePlanting","(Ljava/lang/Object;)V",false));m.instructions.insertBefore(prev(insn),mark);unreachable++;
                }
            }else if(m.name.equals("getHeldItemsTravelling")&&m.desc.equals("(LMLEntityVillager;)[Liz;")){
                for(AbstractInsnNode insn:m.instructions.toArray())if(insn instanceof MethodInsnNode call&&call.owner.equals("MLEntityVillager")&&call.name.equals("takeFromInv")&&call.desc.equals("(III)I")){
                    AbstractInsnNode count=prev(call),equalsOne=next(call),jump=next(equalsOne);
                    if(count==null||count.getOpcode()!=ICONST_1||equalsOne==null||equalsOne.getOpcode()!=ICONST_1||!(jump instanceof JumpInsnNode j)||j.getOpcode()!=IF_ICMPNE)return bytes;
                    m.instructions.remove(count);m.instructions.remove(equalsOne);call.name="countInv";call.desc="(II)I";m.instructions.set(j,new JumpInsnNode(IFLE,j.label));reads++;
                }
                for(AbstractInsnNode insn:m.instructions.toArray())if(insn instanceof TypeInsnNode a&&a.getOpcode()==ANEWARRAY&&a.desc.equals("iz")&&prev(a).getOpcode()==ICONST_1){
                    LabelNode have=new LabelNode();InsnList guard=new InsnList();
                    guard.add(new VarInsnNode(ILOAD,2));guard.add(new JumpInsnNode(IFGE,have));
                    guard.add(new InsnNode(ICONST_0));guard.add(new TypeInsnNode(ANEWARRAY,"iz"));guard.add(new InsnNode(ARETURN));
                    guard.add(have);guard.add(new FrameNode(F_SAME,0,null,0,null));
                    m.instructions.insertBefore(prev(a),guard);display++;
                }
            }else if(m.name.equals("performAction")&&m.desc.equals("(LMLEntityVillager;)Z")){
                for(AbstractInsnNode insn:m.instructions.toArray())if(insn instanceof MethodInsnNode call&&call.owner.equals("MLEntityVillager")&&call.name.equals("setBlockAndMetadata")&&call.desc.equals("(LMLPoint;II)Z")){
                    AbstractInsnNode load=prev(call);
                    if(!(load instanceof VarInsnNode v)||v.getOpcode()!=ILOAD||v.var!=3)return bytes;

                    AbstractInsnNode start=load;for(int n=0;n<5;n++)start=prev(start);
                    if(!(start instanceof VarInsnNode a)||a.getOpcode()!=ALOAD||a.var!=1||next(call).getOpcode()!=POP)return bytes;
                    LabelNode valid=new LabelNode();InsnList guard=new InsnList();guard.add(new VarInsnNode(ILOAD,3));guard.add(new JumpInsnNode(IFGE,valid));guard.add(new InsnNode(ICONST_1));guard.add(new InsnNode(IRETURN));guard.add(valid);guard.add(new FrameNode(F_SAME,0,null,0,null));m.instructions.insertBefore(start,guard);

                    AbstractInsnNode pop=next(call);LabelNode success=new LabelNode();InsnList refund=new InsnList();
                    refund.add(new JumpInsnNode(IFNE,success));refund.add(new VarInsnNode(ALOAD,1));refund.add(new FieldInsnNode(GETSTATIC,"uu","z","Luu;"));refund.add(new FieldInsnNode(GETFIELD,"uu","bn","I"));
                    refund.add(new VarInsnNode(ILOAD,3));refund.add(new InsnNode(ICONST_1));refund.add(new MethodInsnNode(INVOKEVIRTUAL,"MLEntityVillager","addToInv","(III)V",false));refund.add(new InsnNode(ICONST_1));refund.add(new InsnNode(IRETURN));refund.add(success);refund.add(new FrameNode(F_SAME,0,null,0,null));
                    m.instructions.insertBefore(pop,refund);m.instructions.remove(pop);
                    m.instructions.set(call,new MethodInsnNode(INVOKESTATIC,"com/legacybridge/LegacyMillenaireSaplingCompat","placeSapling","(Ljava/lang/Object;Ljava/lang/Object;II)Z",false));
                    placement++;
                }
            }
        }
        if(reads!=3||display!=1||placement!=1||selection!=2||unreachable!=1)return bytes;
        ClassWriter writer=new ClassWriter(r,ClassWriter.COMPUTE_MAXS);c.accept(writer);
        Logger.info("[millenaire] exact 1.4.4b sapling inventory conservation and transient original failed planting-target selection");
        return writer.toByteArray();
    }
}
