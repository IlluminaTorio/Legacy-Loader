package com.legacybridge.bridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

public final class LegacyNyaManagedInventoryTransform implements Opcodes {
    private static final String MANAGED="net/danygames2014/nyalib/item/block/ManagedItemHandler", MANAGER="net/danygames2014/nyalib/item/InventoryManager";
    private LegacyNyaManagedInventoryTransform(){}
    public static byte[] transform(byte[] raw){
        ClassReader reader=new ClassReader(raw);if(!MANAGED.equals(reader.getClassName()))return raw;
        ClassNode node=new ClassNode();reader.accept(node,0);


        String mutation="(Lnet/minecraft/src/ItemStack;ILnet/modificationstation/stationapi/api/util/math/Direction;)Z";
        int marked=0;
        for(MethodNode method:node.methods)if(method.name.equals("setItem")&&method.desc.equals(mutation)){
            AbstractInsnNode exit=null;int delegate=0;
            for(var insn:method.instructions.toArray()){
                if(insn instanceof MethodInsnNode c&&c.getOpcode()==INVOKEVIRTUAL&&c.owner.equals(MANAGER)&&c.name.equals("setItem")&&c.desc.equals(mutation))delegate++;
                if(insn.getOpcode()==IRETURN){if(exit!=null)throw new IllegalStateException("Ambiguous source Nya managed setItem result");exit=insn;}
            }
            if(exit==null||delegate!=1)throw new IllegalStateException("Unreviewed source Nya managed setItem mutation");
            InsnList dirty=new InsnList();dirty.add(new VarInsnNode(ALOAD,0));dirty.add(new MethodInsnNode(INVOKESTATIC,"com/legacybridge/bridge/LegacyNyaManagedInventory","changed","(ZLjava/lang/Object;)Z",false));method.instructions.insertBefore(exit,dirty);marked++;
        }
        if(marked!=1)throw new IllegalStateException("Missing exact source Nya managed setItem mutation callback");

        for(MethodNode m:node.methods)if(m.name.equals("getInventoryManager")&&m.desc.equals("()L"+MANAGER+";")){
            boolean verified=false;
            for(var i:m.instructions.toArray())if(i instanceof MethodInsnNode c&&c.getOpcode()==INVOKESTATIC&&c.owner.equals("net/modificationstation/stationapi/api/util/Util")&&c.name.equals("assertImpl")&&c.desc.equals("()Ljava/lang/Object;"))verified=true;
            if(!verified)throw new IllegalStateException("Unreviewed source NyaLib ManagedItemHandler.getInventoryManager");
            m.instructions.clear();m.tryCatchBlocks.clear();if(m.localVariables!=null)m.localVariables.clear();
            m.instructions.add(new VarInsnNode(ALOAD,0));m.instructions.add(new LdcInsnNode(Type.getObjectType(MANAGED)));
            m.instructions.add(new MethodInsnNode(INVOKESTATIC,"com/legacybridge/bridge/LegacyNyaManagedInventory","get","(Ljava/lang/Object;Ljava/lang/Class;)Ljava/lang/Object;",false));
            m.instructions.add(new TypeInsnNode(CHECKCAST,MANAGER));m.instructions.add(new InsnNode(ARETURN));m.maxStack=2;m.maxLocals=1;
            ClassWriter writer=new ClassWriter(0);node.accept(writer);return writer.toByteArray();
        }
        throw new IllegalStateException("Missing exact NyaLib ManagedItemHandler#getInventoryManager");
    }
}
