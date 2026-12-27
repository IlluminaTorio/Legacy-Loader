package com.legacybridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;




public final class LegacyMillenaireVillagePrices implements Opcodes {
    private LegacyMillenaireVillagePrices(){}
    static boolean source(byte[] raw){return LegacyPortalOriginCompat.sourceClass(raw,"437f40c46cdd21d28d7a79c4dae64b5c2d57471629ace8dd216d604b030f2b9c");}
    private static AbstractInsnNode prior(AbstractInsnNode i){do{i=i.getPrevious();}while(i!=null&&i.getOpcode()<0);return i;}
    static byte[] remapVerified(byte[] raw){
        ClassReader reader=new ClassReader(raw);if(!reader.getClassName().equals("MLGood"))return raw;ClassNode node=new ClassNode();reader.accept(node,0);int changed=0,methods=0;
        for(MethodNode m:node.methods)if((m.name.equals("getSellingPrice")||m.name.equals("getBuyingPrice"))&&m.desc.equals("(LMLTileEntityBuilding;)I")){
            String prices=m.name.equals("getSellingPrice")?"sellingPrices":"buyingPrices";int count=0;
            for(AbstractInsnNode i:m.instructions.toArray())if(i instanceof MethodInsnNode c&&c.owner.equals("java/util/HashMap")&&(c.name.equals("containsKey")&&c.desc.equals("(Ljava/lang/Object;)Z")||c.name.equals("get")&&c.desc.equals("(Ljava/lang/Object;)Ljava/lang/Object;"))){
                AbstractInsnNode key=prior(i),map=prior(key);if(!(key instanceof VarInsnNode v)||v.getOpcode()!=ALOAD||v.var!=0||!(map instanceof FieldInsnNode f)||!f.owner.equals("MLVillageType")||!f.name.equals(prices)||!f.desc.equals("Ljava/util/HashMap;"))return raw;
                m.instructions.insert(key,new FieldInsnNode(GETFIELD,"MLGood","item","LMLEntityVillager$InvItem;"));count++;
            }
            if(count!=2)return raw;changed+=count;methods++;
        }
        if(changed!=4||methods!=2)return raw;
        ClassWriter writer=new ClassWriter(reader,ClassWriter.COMPUTE_MAXS);node.accept(writer);Logger.info("[millenaire] exact original village override prices use their existing typed goods keys");return writer.toByteArray();
    }
}
