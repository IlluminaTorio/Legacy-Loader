package com.legacybridge.bridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

public final class LegacyStationRegistrationAbi {
    private static final String EVENT="net/modificationstation/stationapi/api/event/block/entity/BlockEntityRegisterEvent";
    private static final String CURRENT="(Ljava/lang/String;Ljava/lang/Class;)V";
    private static final String OLD="(Ljava/lang/Class;Ljava/lang/String;)V";
    private LegacyStationRegistrationAbi(){}
    public static byte[] transform(byte[] raw){
        ClassReader reader=new ClassReader(raw);
        if(!reader.getClassName().equals(EVENT))return raw;
        ClassNode node=new ClassNode();reader.accept(node,0);
        if(!"net/mine_diver/unsafeevents/Event".equals(node.superName)||
            node.methods.stream().anyMatch(m->m.name.equals("register")&&m.desc.equals(OLD))||
            node.fields.stream().noneMatch(f->f.name.equals("register")&&f.desc.equals("Ljava/util/function/BiConsumer;")&&(f.access&(Opcodes.ACC_PUBLIC|Opcodes.ACC_FINAL|Opcodes.ACC_STATIC))==(Opcodes.ACC_PUBLIC|Opcodes.ACC_FINAL))||
            node.methods.stream().noneMatch(m->m.name.equals("register")&&m.desc.equals(CURRENT)&&(m.access&(Opcodes.ACC_PUBLIC|Opcodes.ACC_FINAL|Opcodes.ACC_STATIC))==(Opcodes.ACC_PUBLIC|Opcodes.ACC_FINAL)))return raw;
        var method=new MethodNode(Opcodes.ACC_PUBLIC|Opcodes.ACC_FINAL,"register",OLD,null,null);
        method.visitVarInsn(Opcodes.ALOAD,0);method.visitVarInsn(Opcodes.ALOAD,2);method.visitVarInsn(Opcodes.ALOAD,1);
        method.visitMethodInsn(Opcodes.INVOKEVIRTUAL,EVENT,"register",CURRENT,false);method.visitInsn(Opcodes.RETURN);
        node.methods.add(method);
        ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);node.accept(writer);return writer.toByteArray();
    }
}
