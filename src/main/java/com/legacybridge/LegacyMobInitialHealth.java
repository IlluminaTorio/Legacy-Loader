package com.legacybridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

                                                                        
                                                                             
                                                                               
                                                                               
                                                                                    
                                                          
final class LegacyMobInitialHealth {
    private static AbstractInsnNode prior(AbstractInsnNode n){
        do { n=n.getPrevious(); } while(n!=null&&n.getOpcode()<0);return n;
    }
    private static Integer constant(AbstractInsnNode n){
        if(n instanceof IntInsnNode i&&(i.getOpcode()==Opcodes.BIPUSH||i.getOpcode()==Opcodes.SIPUSH))return i.operand;
        if(n instanceof LdcInsnNode l&&l.cst instanceof Integer i)return i;
        if(n!=null&&n.getOpcode()>=Opcodes.ICONST_M1&&n.getOpcode()<=Opcodes.ICONST_5)return n.getOpcode()-Opcodes.ICONST_0;
        return null;
    }
    static byte[] remap(byte[] bytes){
        ClassNode c=new ClassNode();new ClassReader(bytes).accept(c,0);
        if(!java.util.Set.of("net/minecraft/core/entity/monster/MobMonster","net/minecraft/core/entity/animal/MobAnimal").contains(c.superName)||
           c.methods.stream().anyMatch(m->m.name.equals("getMaxHealth")&&m.desc.equals("()I")))return bytes;
        Integer health=null;int ctorCount=0;
        for(MethodNode m:c.methods){
            if(!m.name.equals("<init>"))continue;
            ctorCount++;int writes=0;
            for(AbstractInsnNode n:m.instructions){
                if(!(n instanceof MethodInsnNode call)||call.getOpcode()!=Opcodes.INVOKESTATIC||
                   !call.owner.equals("com/legacybridge/bridge/LegacyEntityBridge")||!call.name.equals("legacyMobHealth")||
                   !call.desc.equals("(Lnet/minecraft/core/entity/Mob;I)V"))continue;
                AbstractInsnNode k=prior(n);Integer value=constant(k);AbstractInsnNode target=k==null?null:prior(k);
                if(!(target instanceof VarInsnNode v)||v.getOpcode()!=Opcodes.ALOAD||v.var!=0||value==null||value<=20||value>32767||++writes!=1)return bytes;
                if(health!=null&&!health.equals(value))return bytes;
                health=value;
            }
                                                                             
                                                                        
            if(writes!=1)return bytes;
        }
        if(ctorCount==0||health==null)return bytes;
        MethodNode m=new MethodNode(Opcodes.ACC_PUBLIC,"getMaxHealth","()I",null,null);
        m.visitLdcInsn(health);m.visitInsn(Opcodes.IRETURN);m.visitMaxs(1,1);c.methods.add(m);
        ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(writer);
        Logger.info("[mob-health] original constructor maximum "+c.name+" = "+health);
        return writer.toByteArray();
    }
}
