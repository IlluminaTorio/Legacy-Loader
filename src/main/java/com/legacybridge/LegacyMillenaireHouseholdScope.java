package com.legacybridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;


final class LegacyMillenaireHouseholdScope implements Opcodes {
    private LegacyMillenaireHouseholdScope() {}
    private static AbstractInsnNode prev(AbstractInsnNode i){for(i=i.getPrevious();i!=null&&i.getOpcode()<0;i=i.getPrevious());return i;}
    static byte[] remapOriginal(byte[] raw){
        ClassReader reader=new ClassReader(raw);
        if(!reader.getClassName().equals("MLGoalGetHouseTHResources")||
            !LegacyPortalOriginCompat.sourceClass(raw,"6a72bfc8f8ab5e69ed0e1459a3950d7c97440eb89c7fdaa2e5a4356bb518d59e"))return raw;
        ClassNode node=new ClassNode();reader.accept(node,0);int modified=0;
        for(MethodNode m:node.methods)if(m.name.equals("getDestination")&&m.desc.equals("(LMLEntityVillager;)LMLPoint;")){
            for(AbstractInsnNode i:m.instructions.toArray())if(i instanceof MethodInsnNode call&&call.getOpcode()==INVOKEVIRTUAL&&call.owner.equals("java/lang/String")&&call.name.equals("equals")&&call.desc.equals("(Ljava/lang/Object;)Z")){
                AbstractInsnNode key=prev(call),field=prev(key),self=prev(field);
                if(!(key instanceof VarInsnNode resident&&resident.getOpcode()==ALOAD&&resident.var==12)||!(field instanceof FieldInsnNode f&&f.getOpcode()==GETFIELD&&f.owner.equals("MLGoalGetHouseTHResources")&&f.name.equals("key")&&f.desc.equals("Ljava/lang/String;"))||!(self instanceof VarInsnNode v&&v.getOpcode()==ALOAD&&v.var==0))return raw;



                v.var=6;m.instructions.remove(field);call.owner="MLEntityVillager$InvItem";modified++;
            }
        }
        if(modified!=1)return raw;
        ClassWriter writer=new ClassWriter(reader,ClassWriter.COMPUTE_MAXS);node.accept(writer);
        Logger.info("[millenaire] exact original household shop export preview matches protected InvItem");return writer.toByteArray();
    }
}
