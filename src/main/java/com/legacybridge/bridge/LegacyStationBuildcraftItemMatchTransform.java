package com.legacybridge.bridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;



public final class LegacyStationBuildcraftItemMatchTransform {
    private static final String TYPE="net/danygames2014/buildcraft/recipe/machine/input/ItemRecipeInput", STACK="net/minecraft/src/ItemStack", ITEM="Lnet/minecraft/src/Item;";
    private LegacyStationBuildcraftItemMatchTransform(){}
    private static AbstractInsnNode prior(AbstractInsnNode n){do{n=n.getPrevious();}while(n!=null&&n.getOpcode()<0);return n;}
    private static AbstractInsnNode next(AbstractInsnNode n){do{n=n.getNext();}while(n!=null&&n.getOpcode()<0);return n;}
    public static byte[] transform(byte[] raw){
        ClassReader reader=new ClassReader(raw);if(!TYPE.equals(reader.getClassName()))return raw;
        ClassNode node=new ClassNode();reader.accept(node,0);int changed=0;
        for(var m:node.methods)if(m.name.equals("matches")&&m.desc.equals("(L"+STACK+";)Z"))for(var i:m.instructions.toArray()){
            if(!(i instanceof MethodInsnNode call)||call.getOpcode()!=Opcodes.INVOKEVIRTUAL||!call.owner.equals(STACK)||!call.name.equals("getItem")||!call.desc.equals("()"+ITEM))continue;
            var load=prior(call);var field=prior(load);var branch=next(call);
            if(!(load instanceof VarInsnNode v)||v.getOpcode()!=Opcodes.ALOAD||v.var!=1||!(field instanceof FieldInsnNode f)||f.getOpcode()!=Opcodes.GETFIELD||!f.owner.equals(TYPE)||!f.name.equals("item")||!f.desc.equals(ITEM)||!(branch instanceof JumpInsnNode jump)||jump.getOpcode()!=Opcodes.IF_ACMPEQ)throw new IllegalStateException("Unexpected source ItemRecipeInput equality descriptor");
            call.setOpcode(Opcodes.INVOKESTATIC);call.owner="com/legacybridge/bridge/LegacyStationBlockItems";call.name="matchesRegisteredBlockToken";call.desc="("+ITEM+"L"+STACK+";)Z";call.itf=false;jump.setOpcode(Opcodes.IFNE);changed++;
        }
        if(changed!=1)throw new IllegalStateException("Expected exactly one original BuildCraft ItemRecipeInput equality: "+changed);
        ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);node.accept(writer);return writer.toByteArray();
    }
}
