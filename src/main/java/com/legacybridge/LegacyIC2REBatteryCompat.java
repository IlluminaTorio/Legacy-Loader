package com.legacybridge;

import net.minecraft.src.Item;
import net.minecraft.src.ItemStack;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;







public final class LegacyIC2REBatteryCompat {
    private static final String BATTERY="f851f70ed8f30bec57189b0441d0366e20f38fc4abc3e50c4041e9c585f125bf";
    private static final String DISCHARGED="101c9604953392487588129bd0e5e952063e7b7b3242c8d40cc324000053486f";
    private static final String HELPER="com/legacybridge/LegacyIC2REBatteryCompat";
    private LegacyIC2REBatteryCompat(){}
    static boolean matches(byte[] bytes){
        String name=new ClassReader(bytes).getClassName();
        return ("ic2/ItemBattery".equals(name)&&LegacyPortalOriginCompat.sourceClass(bytes,BATTERY))
                ||("ic2/ItemBatteryDischarged".equals(name)&&LegacyPortalOriginCompat.sourceClass(bytes,DISCHARGED));
    }
    private static AbstractInsnNode prior(AbstractInsnNode i){if(i==null)return null;do{i=i.getPrevious();}while(i!=null&&i.getOpcode()<0);return i;}
    private static boolean field(AbstractInsnNode i,int op,String owner,String name,String desc){
        return i instanceof FieldInsnNode f&&f.getOpcode()==op&&f.owner.equals(owner)&&f.name.equals(name)&&f.desc.equals(desc);
    }



    static byte[] remapVerified(byte[] bytes){
        var reader=new ClassReader(bytes);var node=new ClassNode();reader.accept(node,0);
        boolean discharge=node.name.equals("ic2/ItemBattery");
        String methodName=discharge?"getEnergyFrom":"giveEnergyTo",targetName=discharge?"itemBatREDischarged":"itemBatRE";
        int sites=0;
        for(var method:node.methods)if(method.name.equals(methodName)&&method.desc.equals("(Liz;II)I")){
            for(var ins:method.instructions.toArray())if(field(ins,Opcodes.PUTFIELD,"iz","c","I")){
                var id=prior(ins);var item=prior(id);var arg=prior(item);
                if(!field(id,Opcodes.GETFIELD,"gm","bf","I")||!field(item,Opcodes.GETSTATIC,"mod_IC2",targetName,"Lgm;")
                        ||!(arg instanceof VarInsnNode load)||load.getOpcode()!=Opcodes.ALOAD||load.var!=1)continue;
                method.instructions.remove(id);
                method.instructions.set(ins,new MethodInsnNode(Opcodes.INVOKESTATIC,HELPER,"switchBattery","(Lnet/minecraft/src/ItemStack;Lnet/minecraft/src/Item;)V",false));sites++;
            }
        }
        if(sites!=1)throw new IllegalStateException("Exact RE-Battery identity transition mismatch "+node.name+": "+sites);
        ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);node.accept(writer);
        Logger.info("[IC2] "+node.name+" exact RE-Battery live identity transition");return writer.toByteArray();
    }
    public static void switchBattery(ItemStack stack,Item target){
        if(stack==null||target==null)return;
        try{
            Class<?> mod=Class.forName("mod_IC2",false,target.getClass().getClassLoader());
            Object charged=mod.getField("itemBatRE").get(null),empty=mod.getField("itemBatREDischarged").get(null);
            Item old=stack.getItem();
            if((old==charged&&target==empty)||(old==empty&&target==charged))stack.lb$replaceItemIdentity(target);
        }catch(ReflectiveOperationException|LinkageError failure){
            Logger.warn("[IC2] exact RE-Battery identity transition unavailable: "+failure);
        }
    }
}
