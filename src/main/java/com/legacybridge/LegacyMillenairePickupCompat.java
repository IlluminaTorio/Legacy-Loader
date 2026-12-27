package com.legacybridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;




final class LegacyMillenairePickupCompat implements Opcodes {
    private static final String VILLAGER_SHA="fb307ad1432b81b20b92b6dc7a8c4ecfeb25768a74ee0d55057fafd44dd985de";
    private static final String GATHER_SHA="e625b2b963f146fc6532647733180051a356f7e239eefb79d9cd7f623ddb5d48";
    private LegacyMillenairePickupCompat(){}
    static boolean source(byte[] data){
        String name=new ClassReader(data).getClassName();
        return ("MLEntityVillager".equals(name)&&LegacyPortalOriginCompat.sourceClass(data,VILLAGER_SHA))
            || ("MLGoalGatherGoods".equals(name)&&LegacyPortalOriginCompat.sourceClass(data,GATHER_SHA));
    }
    private static AbstractInsnNode prior(AbstractInsnNode i){do{i=i.getPrevious();}while(i!=null&&i.getOpcode()<0);return i;}


    static byte[] remapVerified(byte[] raw){
        ClassReader reader=new ClassReader(raw);ClassNode node=new ClassNode();reader.accept(node,0);
        if("MLGoalGatherGoods".equals(node.name)){



            int changed=0;
            for(MethodNode m:node.methods)if(m.name.equals("stuckAction")&&m.desc.equals("(LMLEntityVillager;)Z")){
                boolean removed=false;
                for(AbstractInsnNode i:m.instructions.toArray()){
                    if(i instanceof MethodInsnNode c&&c.getOpcode()==INVOKEVIRTUAL&&c.owner.equals("hl")&&c.name.equals("K")&&c.desc.equals("()V")){
                        AbstractInsnNode entity=prior(i);if(!(entity instanceof VarInsnNode v&&v.getOpcode()==ALOAD&&v.var==3))return raw;
                        removed=true;continue;
                    }
                    if(removed&&i instanceof MethodInsnNode c&&c.getOpcode()==INVOKEVIRTUAL&&c.owner.equals("MLEntityVillager")&&c.name.equals("addToInv")&&c.desc.equals("(III)V")){
                        AbstractInsnNode one=prior(i),metadata=prior(one),stack=prior(metadata),entity=prior(stack);
                        if(one.getOpcode()!=ICONST_1||!(metadata instanceof MethodInsnNode get&&get.owner.equals("iz")&&get.name.equals("i")&&get.desc.equals("()I"))
                            ||!(stack instanceof FieldInsnNode field&&field.getOpcode()==GETFIELD&&field.owner.equals("hl")&&field.name.equals("a")&&field.desc.equals("Liz;"))
                            ||!(entity instanceof VarInsnNode v&&v.getOpcode()==ALOAD&&v.var==3))return raw;
                        InsnList size=new InsnList();size.add(new VarInsnNode(ALOAD,3));size.add(new FieldInsnNode(GETFIELD,"hl","a","Liz;"));size.add(new FieldInsnNode(GETFIELD,"iz","a","I"));
                        m.instructions.insertBefore(one,size);m.instructions.remove(one);changed++;removed=false;
                    }
                }
            }
            if(changed!=1)return raw;
            ClassWriter writer=new ClassWriter(reader,ClassWriter.COMPUTE_MAXS);node.accept(writer);
            Logger.info("[millenaire] exact original GatherGoods stuck recovery preserves selected stack quantity");return writer.toByteArray();
        }
        if(!"MLEntityVillager".equals(node.name))return raw;
        int changed=0;
        for(MethodNode m:node.methods)if(m.name.equals("w_")&&m.desc.equals("()V")){
            boolean afterRemoval=false;
            for(AbstractInsnNode i:m.instructions.toArray()){
                if(i instanceof MethodInsnNode target&&target.owner.equals("hl")&&target.name.equals("K")&&target.desc.equals("()V")){afterRemoval=true;continue;}
                if(i instanceof MethodInsnNode target&&target.owner.equals("MLEntityVillager")&&target.name.equals("specificUpdate")){afterRemoval=false;continue;}
                if(afterRemoval&&i instanceof MethodInsnNode target&&target.owner.equals("MLEntityVillager")&&target.name.equals("addToInv")&&target.desc.equals("(III)V")){
                    AbstractInsnNode one=prior(i);if(one==null||one.getOpcode()!=ICONST_1)return raw;
                    InsnList size=new InsnList();size.add(new VarInsnNode(ALOAD,4));size.add(new FieldInsnNode(GETFIELD,"hl","a","Liz;"));size.add(new FieldInsnNode(GETFIELD,"iz","a","I"));
                    m.instructions.insertBefore(one,size);m.instructions.remove(one);changed++;
                }
            }
        }
        if(changed!=2)return raw;
        ClassWriter writer=new ClassWriter(reader,ClassWriter.COMPUTE_MAXS);node.accept(writer);
        Logger.info("[millenaire] exact original villager pickups preserve both log and ordinary stack quantities");
        return writer.toByteArray();
    }
}
