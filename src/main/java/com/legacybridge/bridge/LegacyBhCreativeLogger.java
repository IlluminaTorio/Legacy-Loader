package com.legacybridge.bridge;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

public final class LegacyBhCreativeLogger {
    private LegacyBhCreativeLogger(){}
    public static byte[] transform(byte[] raw){
        ClassNode node=new ClassNode();new ClassReader(raw).accept(node,0);
        if(!node.name.equals("paulevs/bhcreative/BHCreative"))return raw;
        MethodInsnNode match=null;MethodNode owner=null;
        for(MethodNode m:node.methods)if(m.name.equals("<clinit>")&&m.desc.equals("()V"))for(AbstractInsnNode i:m.instructions){
            if(!(i instanceof MethodInsnNode call)||call.getOpcode()!=Opcodes.INVOKESTATIC||call.itf||!call.owner.equals("org/apache/logging/log4j/LogManager")||!call.name.equals("getLogger")||!call.desc.equals("()Lorg/apache/logging/log4j/Logger;"))continue;
            AbstractInsnNode next=call.getNext();while(next!=null&&next.getOpcode()<0)next=next.getNext();
            if(!(next instanceof FieldInsnNode field)||field.getOpcode()!=Opcodes.PUTSTATIC||!field.owner.equals(node.name)||!field.name.equals("LOGGER")||!field.desc.equals("Lorg/apache/logging/log4j/Logger;")||match!=null)return raw;
            match=call;owner=m;
        }
        if(match==null)return raw;
        owner.instructions.insertBefore(match,new LdcInsnNode(Type.getObjectType(node.name)));
        match.desc="(Ljava/lang/Class;)Lorg/apache/logging/log4j/Logger;";
        ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);node.accept(writer);return writer.toByteArray();
    }
}
