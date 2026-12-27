package com.legacybridge;

import net.minecraft.src.ItemStack;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;






public final class LegacyE22GrillCompat implements Opcodes {
    private static final String TYPE="E22_TileEntityGrill",S="Lnet/minecraft/src/ItemStack;",STACK="net/minecraft/src/ItemStack",ITEM="Lnet/minecraft/src/Item;",HELPER="com/legacybridge/LegacyE22GrillCompat";
    private static final String SOURCE="34a83ece17c16c633ba0527cc1e32f176c51ecb2dce70ecb4c52eb0bf9ad3daf";
    private LegacyE22GrillCompat(){}
    static boolean matches(byte[] bytes){return new ClassReader(bytes).getClassName().equals(TYPE)&&LegacyPortalOriginCompat.sourceClass(bytes,SOURCE);}
    private static boolean getItem(AbstractInsnNode insn){return insn instanceof MethodInsnNode call&&call.getOpcode()==INVOKEVIRTUAL&&call.owner.equals(STACK)&&call.name.equals("getItem")&&call.desc.equals("()"+ITEM);}
    static byte[] remapMapped(byte[] bytes){
        var node=new ClassNode();new ClassReader(bytes).accept(node,0);int checks=0,drops=0;
        for(var method:node.methods){
            if(method.name.equals("canSmelt")&&method.desc.equals("()Z"))for(var insn:method.instructions.toArray()){
                if(insn instanceof MethodInsnNode call&&call.owner.equals("com/legacybridge/LegacyE22Compat")&&call.name.equals("isFood")&&call.desc.equals("(Ljava/lang/Object;)Z")&&getItem(insn.getPrevious())){
                    method.instructions.remove(insn.getPrevious());method.instructions.set(insn,new MethodInsnNode(INVOKESTATIC,HELPER,"isPhysicalFood","("+S+")Z",false));checks++;
                }
            }
            if(method.name.equals("smeltItem")&&method.desc.equals("()V"))for(var insn:method.instructions.toArray()){
                if(insn instanceof TypeInsnNode alloc&&alloc.getOpcode()==NEW&&alloc.desc.equals(STACK)&&insn.getNext().getOpcode()==DUP&&insn.getNext().getNext() instanceof VarInsnNode load&&load.getOpcode()==ALOAD&&load.var==1&&getItem(load.getNext())&&load.getNext().getNext() instanceof MethodInsnNode constructor&&constructor.getOpcode()==INVOKESPECIAL&&constructor.owner.equals(STACK)&&constructor.name.equals("<init>")&&constructor.desc.equals("("+ITEM+")V")){
                    method.instructions.remove(insn.getNext());method.instructions.remove(insn);method.instructions.remove(load.getNext());method.instructions.set(constructor,new MethodInsnNode(INVOKESTATIC,HELPER,"oneFood","("+S+")"+S,false));drops++;
                }
            }
        }
        if(checks!=1||drops!=1)throw new IllegalStateException("E22 original grill physical-result source shape "+checks+"/"+drops);
        var writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);node.accept(writer);Logger.info("[E22] exact Grill physical food admission and one-unit result");return writer.toByteArray();
    }
    public static boolean isPhysicalFood(ItemStack result){
        var physical=result==null?null:result.toCore();return physical!=null&&LegacyE22Compat.isFood(physical.getItem());
    }
    public static ItemStack oneFood(ItemStack result){
        var physical=result==null?null:result.toCore();
        if(physical==null||!LegacyE22Compat.isFood(physical.getItem()))throw new IllegalStateException("Original grill result no longer identifies a physical food");


        return ItemStack.of(new net.minecraft.core.item.ItemStack(physical.getItem(),1,0));
    }
}
