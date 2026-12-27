package com.legacybridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;






final class LegacyEarlyMobWatcherHealth {
    private static final String OWNER="com/legacybridge/bridge/LegacyEntityBridge";
    private static final String READ="(Lnet/minecraft/core/entity/Mob;)I";
    private static final String WRITE="(Lnet/minecraft/core/entity/Mob;I)V";
    private LegacyEarlyMobWatcherHealth(){}
    static byte[] remap(byte[] bytes){
        ClassNode c=new ClassNode();new ClassReader(bytes).accept(c,0);
        int changed=0;
        for(MethodNode m:c.methods){
            if(!m.name.equals("defineSynchedData")||!m.desc.equals("()V"))continue;
            boolean writes=false;
            for(AbstractInsnNode i:m.instructions)if(i instanceof MethodInsnNode call&&call.owner.equals(OWNER)&&call.name.equals("legacyMobHealth")&&call.desc.equals(WRITE))writes=true;
            if(writes)continue;
            for(AbstractInsnNode i:m.instructions.toArray())if(i instanceof MethodInsnNode call&&call.getOpcode()==Opcodes.INVOKESTATIC&&call.owner.equals(OWNER)&&call.name.equals("legacyMobHealth")&&call.desc.equals(READ)){
                AbstractInsnNode prev=i.getPrevious();while(prev!=null&&prev.getOpcode()<0)prev=prev.getPrevious();
                if(!(prev instanceof VarInsnNode v)||v.getOpcode()!=Opcodes.ALOAD||v.var!=0)continue;

                InsnList ins=new InsnList();ins.add(new InsnNode(Opcodes.POP));ins.add(new InsnNode(Opcodes.ICONST_0));m.instructions.insertBefore(i,ins);m.instructions.remove(i);changed++;
            }
        }
        if(changed==0)return bytes;
        ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(writer);
        Logger.info("[entity] original constructor health watcher default "+c.name+" sites="+changed);
        return writer.toByteArray();
    }
}
