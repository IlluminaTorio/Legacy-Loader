package com.legacybridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;



public final class LegacyMillenaireBuilderCompat implements Opcodes {
    private LegacyMillenaireBuilderCompat(){}
    static boolean source(byte[] raw){return LegacyPortalOriginCompat.sourceClass(raw,"4006d33e0ec5c701171988fb63bfbc3e5b142fb9c2cf307b2c46e7b09e16a528");}
    static byte[] mapped(byte[] bytes){
        ClassReader reader=new ClassReader(bytes);if(!reader.getClassName().equals("MLGoalWifeGetResourcesForBuild"))return bytes;
        ClassNode node=new ClassNode();reader.accept(node,0);MethodInsnNode found=null;
        for(MethodNode m:node.methods)if(m.name.equals("performAction")&&m.desc.equals("(LMLEntityVillager;)Z"))
            for(AbstractInsnNode i:m.instructions.toArray())if(i instanceof MethodInsnNode call&&call.getOpcode()==INVOKESTATIC&&call.owner.equals("com/legacybridge/LegacyMillenaireMaterials")&&call.name.equals("reserve")&&call.desc.equals("(Ljava/lang/Object;)Z")){
                if(found!=null)return bytes;found=call;
            }
        if(found==null)return bytes;found.name="reserveExactProject";
        ClassWriter writer=new ClassWriter(reader,0);node.accept(writer);Logger.info("[millenaire] exact original builder reserves all plan costs across interruptions");return writer.toByteArray();
    }
}
