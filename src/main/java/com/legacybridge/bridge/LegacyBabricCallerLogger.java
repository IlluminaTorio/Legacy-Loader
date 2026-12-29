package com.legacybridge.bridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

public final class LegacyBabricCallerLogger {
    private LegacyBabricCallerLogger(){}
    public static byte[] transform(byte[] raw){
        ClassNode node=new ClassNode();new ClassReader(raw).accept(node,0);
        boolean changed=false;
        for(MethodNode method:node.methods)for(AbstractInsnNode insn:method.instructions.toArray()){
            if(!(insn instanceof MethodInsnNode call)||call.getOpcode()!=Opcodes.INVOKESTATIC||call.itf||
                !call.owner.equals("org/apache/logging/log4j/LogManager")||!call.name.equals("getLogger")||
                !call.desc.equals("()Lorg/apache/logging/log4j/Logger;"))continue;
            method.instructions.insertBefore(call,new LdcInsnNode(Type.getObjectType(node.name)));
            call.desc="(Ljava/lang/Class;)Lorg/apache/logging/log4j/Logger;";
            changed=true;
        }
        if(!changed)return raw;
        ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);node.accept(writer);return writer.toByteArray();
    }
}
