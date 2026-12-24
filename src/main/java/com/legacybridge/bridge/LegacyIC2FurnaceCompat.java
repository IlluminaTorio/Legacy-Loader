package com.legacybridge.bridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.util.ArrayList;
import java.util.List;

                                                                                          
public final class LegacyIC2FurnaceCompat {
    private static final String STACK="net/minecraft/src/ItemStack";
    private static final String RECIPE="net/minecraft/src/FurnaceRecipes";
    private static final String ITEM="net/minecraft/src/Item";
    private LegacyIC2FurnaceCompat() {}

    public static byte[] remap(byte[] bytes) {
        ClassReader reader=new ClassReader(bytes);
        if (!"ic2/TileEntityElecFurnace".equals(reader.getClassName())) return bytes;
        ClassNode node=new ClassNode();
        reader.accept(node,0);
        for(MethodNode method:node.methods) {
            if(!"getResultFor".equals(method.name) || !("(L"+STACK+";)L"+STACK+";").equals(method.desc)
                    || !method.tryCatchBlocks.isEmpty()) continue;
            List<AbstractInsnNode> code=new ArrayList<AbstractInsnNode>();
            for(AbstractInsnNode insn:method.instructions.toArray()) if(insn.getOpcode()>=0)code.add(insn);
            if(code.size()!=6 || !call(code.get(0),Opcodes.INVOKESTATIC,RECIPE,"smelting","()L"+RECIPE+";")
                    || !(code.get(1) instanceof VarInsnNode) || code.get(1).getOpcode()!=Opcodes.ALOAD
                    || ((VarInsnNode)code.get(1)).var!=1
                    || !call(code.get(2),Opcodes.INVOKEVIRTUAL,STACK,"getItem","()L"+ITEM+";")
                    || !(code.get(3) instanceof FieldInsnNode) || code.get(3).getOpcode()!=Opcodes.GETFIELD
                    || !ITEM.equals(((FieldInsnNode)code.get(3)).owner)
                    || !"shiftedIndex".equals(((FieldInsnNode)code.get(3)).name)
                    || !"I".equals(((FieldInsnNode)code.get(3)).desc)
                    || !call(code.get(4),Opcodes.INVOKEVIRTUAL,RECIPE,"getSmeltingResult","(I)L"+STACK+";")
                    || code.get(5).getOpcode()!=Opcodes.ARETURN) continue;
                                                                                 
                                                                                          
            method.instructions.remove(code.get(2));
            method.instructions.set(code.get(3),new FieldInsnNode(Opcodes.GETFIELD,STACK,"itemID","I"));
            ClassWriter writer=new ClassWriter(0);
            node.accept(writer);
            com.legacybridge.Logger.info("[ic2] electric furnace uses canonical legacy stack recipe id");
            return writer.toByteArray();
        }
        return bytes;
    }

    private static boolean call(AbstractInsnNode raw,int opcode,String owner,String name,String descriptor) {
        if(!(raw instanceof MethodInsnNode) || raw.getOpcode()!=opcode) return false;
        MethodInsnNode call=(MethodInsnNode)raw;
        return owner.equals(call.owner)&&name.equals(call.name)&&descriptor.equals(call.desc);
    }
}
