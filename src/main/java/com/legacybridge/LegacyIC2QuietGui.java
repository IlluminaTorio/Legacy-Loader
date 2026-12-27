package com.legacybridge;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;



final class LegacyIC2QuietGui {
    private static final String ORIGINAL =
            "729e12bdf0bffe8d14d89d33c3256b3256f8b9535a6368f2c96338119490d3a8";
    private LegacyIC2QuietGui() {}
    static byte[] remapOriginal(byte[] source) {
        try {
            ClassReader reader=new ClassReader(source);
            if(!"mod_IC2".equals(reader.getClassName())
                    ||!ORIGINAL.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(source))))return source;
            ClassNode type=new ClassNode();
            reader.accept(type,0);
            for(MethodNode m:type.methods){
                if(!"OnTickInGUI".equals(m.name)||!"(Lnet/minecraft/client/Minecraft;Lda;)Z".equals(m.desc))continue;
                AbstractInsnNode out=m.instructions.getFirst();
                while(out!=null&&out.getOpcode()<0)out=out.getNext();
                if(!(out instanceof FieldInsnNode f)||f.getOpcode()!=Opcodes.GETSTATIC||!"java/lang/System".equals(f.owner)
                        ||!"out".equals(f.name)||!"Ljava/io/PrintStream;".equals(f.desc))return source;
                if(!(out.getNext() instanceof LdcInsnNode str)||!"GUI".equals(str.cst))return source;
                if(!(str.getNext() instanceof MethodInsnNode call)||call.getOpcode()!=Opcodes.INVOKEVIRTUAL
                        ||!"java/io/PrintStream".equals(call.owner)||!"println".equals(call.name)
                        ||!"(Ljava/lang/String;)V".equals(call.desc))return source;
                m.instructions.remove(call);
                m.instructions.remove(str);
                m.instructions.remove(out);
                ClassWriter writer=new ClassWriter(0);
                type.accept(writer);
                return writer.toByteArray();
            }
        }catch(NoSuchAlgorithmException failure){
            Logger.warn("IC2 GUI cleanup could not be verified: "+failure);
        }
        return source;
    }
}
