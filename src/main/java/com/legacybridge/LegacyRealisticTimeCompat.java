package com.legacybridge;
import java.security.MessageDigest;
import java.util.HexFormat;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

final class LegacyRealisticTimeCompat {
    static byte[] remapOriginal(byte[] b){
        ClassReader r=new ClassReader(b);if(!r.getClassName().equals("mod_RealisticTime"))return b;
        try{
            if(!HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b)).equals("f1dd19a558e665420567b5352e1d02a17d0637b5d7c57240a657c8e007f909d9"))return b;
            ClassNode n=new ClassNode();r.accept(n,0);int count=0;
            for(MethodNode m:n.methods)if(m.name.equals("createWorldProvider")&&m.desc.equals("(Lnet/minecraft/client/Minecraft;)Z")){
                m.instructions.clear();m.tryCatchBlocks.clear();m.localVariables=null;
                m.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));
                m.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyRealisticTime","install","(Ljava/lang/Object;)Z",false));
                m.instructions.add(new InsnNode(Opcodes.IRETURN));count++;
            }
            if(count!=1)throw new IllegalStateException("RealisticTime source method count "+count);
            ClassWriter w=new ClassWriter(ClassWriter.COMPUTE_MAXS);n.accept(w);return w.toByteArray();
        }catch(Exception e){Logger.warn("[RealisticTime] source patch "+e);return b;}
    }
}
