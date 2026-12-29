package com.legacybridge.bridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;



public final class LegacyStationItemNbtTransform {
    private static final String SETTER="net/modificationstation/stationapi/impl/item/StationNBTSetter";
    private static final String STACK="net/minecraft/src/ItemStack";
    private LegacyStationItemNbtTransform(){}
    public static byte[] transform(byte[] raw){
        ClassReader reader=new ClassReader(raw);
        if(!reader.getClassName().equals(SETTER))return raw;
        ClassNode node=new ClassNode();reader.accept(node,0);
        int changes=0;
        for(MethodNode method:node.methods)if(method.name.equals("cast")&&method.desc.equals("(L"+STACK+";)L"+SETTER+";")){
            if((method.access&Opcodes.ACC_STATIC)==0)throw new IllegalStateException("Unexpected Station NBT setter cast flags");
            int casts=0,returns=0;
            for(AbstractInsnNode insn:method.instructions.toArray()){
                if(insn instanceof MethodInsnNode c&&c.getOpcode()==Opcodes.INVOKEVIRTUAL&&c.owner.equals("java/lang/Class")&&
                        c.name.equals("cast")&&c.desc.equals("(Ljava/lang/Object;)Ljava/lang/Object;"))casts++;
                if(insn.getOpcode()==Opcodes.ARETURN)returns++;
            }
            if(casts!=1||returns!=1)throw new IllegalStateException("Unexpected Station NBT setter cast bytecode");
            method.instructions.clear();method.tryCatchBlocks.clear();method.localVariables=null;
            method.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));
            method.instructions.add(new LdcInsnNode(Type.getObjectType(SETTER)));
            method.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/bridge/LegacyStationItemNbt",
                    "setter","(L"+STACK+";Ljava/lang/Class;)Ljava/lang/Object;",false));
            method.instructions.add(new TypeInsnNode(Opcodes.CHECKCAST,SETTER));
            method.instructions.add(new InsnNode(Opcodes.ARETURN));
            changes++;
        }
        if(changes!=1)throw new IllegalStateException("Missing exact Station NBT setter helper");
        ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);node.accept(writer);return writer.toByteArray();
    }
}
