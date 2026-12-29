package com.legacybridge.bridge;

import org.objectweb.asm.*;
import org.objectweb.asm.commons.ClassRemapper;
import org.objectweb.asm.commons.Remapper;
import org.objectweb.asm.tree.*;

public final class LegacyStationEntityTransform implements Opcodes {
    private static final String OLD="net/modificationstation/stationapi/api/event/entity/EntityRegister";
    private static final String MODERN=OLD+"Event",IDENTIFIER="net/modificationstation/stationapi/api/util/Identifier";
    private static final String NO_ID="(Ljava/lang/Class;Ljava/lang/String;)V",WRAPPER="(L"+MODERN+";Ljava/lang/Class;Ljava/lang/String;)V";
    private static final byte[] OLD_BYTES=OLD.getBytes(java.nio.charset.StandardCharsets.US_ASCII);
    private LegacyStationEntityTransform(){}
    private static boolean containsOld(byte[] raw){
        outer:for(int i=0;i<=raw.length-OLD_BYTES.length;i++){
            for(int j=0;j<OLD_BYTES.length;j++)if(raw[i+j]!=OLD_BYTES[j])continue outer;
            if(i+OLD_BYTES.length>=raw.length||raw[i+OLD_BYTES.length]!='E')return true;
        }return false;
    }
    public static byte[] transform(byte[] raw){
        if(!containsOld(raw))return raw;
        ClassNode node=new ClassNode();new ClassReader(raw).accept(node,0);
        if(node.name.startsWith("net/modificationstation/stationapi/"))return raw;
        boolean changed=false;
        for(MethodNode method:node.methods){


            for(AbstractInsnNode insn:method.instructions.toArray()){
                if(insn instanceof MethodInsnNode call&&call.owner.equals(OLD)){
                    if(call.getOpcode()!=INVOKEVIRTUAL||!call.name.equals("register")||!call.desc.equals(NO_ID))return raw;
                    changed=true;
                }else if(insn instanceof FieldInsnNode field&&field.owner.equals(OLD))return raw;
                else if(insn instanceof InvokeDynamicInsnNode dynamic){
                    for(Object bsm:dynamic.bsmArgs)if(bsm instanceof Handle h&&h.getOwner().equals(OLD))return raw;
                }else if(insn instanceof LdcInsnNode ldc&&ldc.cst instanceof Handle h&&h.getOwner().equals(OLD))return raw;
            }
        }
        if(!changed)return raw;
        String helper="lb$stationNamedEntity";
        for(MethodNode method:node.methods)if(method.name.equals(helper))return raw;
        boolean itf=(node.access&ACC_INTERFACE)!=0;
        for(MethodNode method:node.methods)for(AbstractInsnNode insn:method.instructions.toArray())if(insn instanceof MethodInsnNode call&&call.owner.equals(OLD)){
            call.setOpcode(INVOKESTATIC);call.name=helper;call.owner=node.name;call.desc=WRAPPER;call.itf=itf;
        }
        MethodNode wrapper=new MethodNode(ACC_PRIVATE|ACC_STATIC|ACC_SYNTHETIC,helper,WRAPPER,null,null);
        wrapper.visitCode();wrapper.visitVarInsn(ALOAD,0);wrapper.visitVarInsn(ALOAD,2);
        wrapper.visitMethodInsn(INVOKESTATIC,IDENTIFIER,"of","(Ljava/lang/String;)L"+IDENTIFIER+";",false);
        wrapper.visitVarInsn(ALOAD,1);wrapper.visitMethodInsn(INVOKEVIRTUAL,MODERN,"register","(L"+IDENTIFIER+";Ljava/lang/Class;)V",false);
        wrapper.visitInsn(RETURN);wrapper.visitMaxs(3,3);wrapper.visitEnd();node.methods.add(wrapper);
        ClassWriter writer=new ClassWriter(0);
        node.accept(new ClassRemapper(writer,new Remapper(){@Override public String map(String name){return OLD.equals(name)?MODERN:name;}}));
        return writer.toByteArray();
    }
}
