package com.legacybridge.bridge;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;



public final class LegacyStationOldBlockItemsTransform implements Opcodes {
    private static final String OWNER="net/modificationstation/stationapi/impl/vanillafix/block/VanillaBlockFixImpl",BLOCK="net/minecraft/src/Block";
    private LegacyStationOldBlockItemsTransform(){}
    public static byte[] transform(byte[] raw){
        ClassReader reader=new ClassReader(raw);if(!reader.getClassName().equals(OWNER))return raw;
        ClassNode node=new ClassNode();reader.accept(node,0);int count=0;
        for(MethodNode m:node.methods)if((m.name.equals("lambda$registerBlockItems$2")||m.name.equals("lambda$registerBlockItems$3"))&&m.desc.equals("(L"+BLOCK+";)V")){
            boolean register=false;for(AbstractInsnNode n:m.instructions.toArray())if(n instanceof MethodInsnNode call&&call.owner.equals("net/modificationstation/stationapi/api/registry/Registry")&&call.name.equals("register"))register=true;
            if(!register)throw new IllegalStateException("Exact old source block-item lambda ABI changed");
            m.instructions.clear();m.tryCatchBlocks.clear();if(m.localVariables!=null)m.localVariables.clear();m.visibleLocalVariableAnnotations=null;m.invisibleLocalVariableAnnotations=null;
            m.instructions.add(new VarInsnNode(ALOAD,0));m.instructions.add(new LdcInsnNode(Type.getObjectType(OWNER)));m.instructions.add(new InsnNode(m.name.endsWith("$3")?ICONST_1:ICONST_0));
            m.instructions.add(new MethodInsnNode(INVOKESTATIC,"com/legacybridge/bridge/LegacyStationBlockItems","registerVanillaOld","(L"+BLOCK+";Ljava/lang/Class;Z)V",false));m.instructions.add(new InsnNode(RETURN));count++;
        }
        if(count!=2)throw new IllegalStateException("Expected two exact old source block-item lambdas, found "+count);
        ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);node.accept(writer);return writer.toByteArray();
    }
}
