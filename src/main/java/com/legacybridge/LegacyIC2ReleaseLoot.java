package com.legacybridge;

import java.io.File;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;





final class LegacyIC2ReleaseLoot implements Opcodes {
    private LegacyIC2ReleaseLoot(){}
    private static final String SHA="5346a2189af3c4c1c21fd1cb201db84e2a8661a7dd7c0c24a92a51d156a98f95";
    static boolean verified(File source){
        if(source==null||source.length()!=2680257L)return false;
        try{return SHA.equals(LegacyArchiveCache.fingerprint(source.toPath()));}
        catch(java.io.IOException bad){return false;}
    }
    static byte[] remapMapped(byte[] bytes){
        ClassReader r=new ClassReader(bytes);
        if(!r.getClassName().equals("ic2/common/ItemScrapbox"))return bytes;
        ClassNode c=new ClassNode();r.accept(c,0);
        int count=0;
        for(MethodNode m:c.methods){
            if(!m.name.equals("addDrop")||!m.desc.equals("(Lnet/minecraft/src/ItemStack;F)V")||(m.access&ACC_STATIC)==0)continue;
            LabelNode keep=new LabelNode();
            InsnList insn=new InsnList();
            insn.add(new VarInsnNode(ALOAD,0));
            insn.add(new MethodInsnNode(INVOKESTATIC,"com/legacybridge/FutureContent","unavailableOriginalStock","(Lnet/minecraft/src/ItemStack;)Z",false));
            insn.add(new JumpInsnNode(IFEQ,keep));
            insn.add(new InsnNode(RETURN));
            insn.add(keep);
            insn.add(new FrameNode(F_SAME,0,null,0,null));
            m.instructions.insert(insn);count++;
        }
        if(count!=1)throw new IllegalStateException("Unexpected source IC2 loot registration "+count);
        ClassWriter writer=new ClassWriter(r,ClassWriter.COMPUTE_MAXS);c.accept(writer);return writer.toByteArray();
    }
}
