package com.legacybridge;

import java.util.Map;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;





final class LegacyIC2ToolChargeCompat {
    private static final Map<String,String> EXACT=Map.of(
            "ic2/ElectricItem","943ddd3ac97cb612cee972e7f502c84b74c8abda9be8a244b95c72dae18ecb74",
            "ic2/ItemBattery","f851f70ed8f30bec57189b0441d0366e20f38fc4abc3e50c4041e9c585f125bf",
            "ic2/ItemElectricTool","f5da2ac43c77e54ad5d44b16557c465569cb392f9e8f8b4377ea5e63952532a4",
            "ic2/ItemToolWrenchElectric","19c561dbfcef8378b0788fa54ea514da98dd3393becacbd5be3b6b5eca33e4d9");
    private LegacyIC2ToolChargeCompat(){}
    private static AbstractInsnNode prior(AbstractInsnNode ins){
        do{ins=ins.getPrevious();}while(ins!=null&&ins.getOpcode()<0);
        return ins;
    }
    private static boolean damageRead(AbstractInsnNode ins){
        if(!(ins instanceof MethodInsnNode call)||call.getOpcode()!=Opcodes.INVOKEVIRTUAL
                ||!call.owner.equals("iz")||!call.name.equals("i")||!call.desc.equals("()I"))return false;
        return prior(ins) instanceof VarInsnNode load&&load.getOpcode()==Opcodes.ALOAD&&load.var==1;
    }
    static byte[] remapOriginal(byte[] bytes){
        ClassReader reader=new ClassReader(bytes);
        String expected=EXACT.get(reader.getClassName());
        if(expected==null||!LegacyPortalOriginCompat.sourceClass(bytes,expected))return bytes;
        ClassNode node=new ClassNode();reader.accept(node,0);
        boolean wrench=node.name.equals("ic2/ItemToolWrenchElectric"),battery=node.name.equals("ic2/ItemBattery");
        int charge=0,discharge=0;
        for(MethodNode method:node.methods){
            if(method.name.equals("giveEnergyTo")&&method.desc.equals("(Liz;II)I")){
                for(AbstractInsnNode ins:method.instructions.toArray()){
                    if(!wrench&&ins instanceof JumpInsnNode jump&&jump.getOpcode()==Opcodes.IF_ICMPNE){
                        AbstractInsnNode one=prior(jump),call=one==null?null:prior(one);
                        if(one!=null&&one.getOpcode()==Opcodes.ICONST_1&&damageRead(call)){
                            jump.setOpcode(Opcodes.IF_ICMPGT);charge++;
                        }
                    }else if(wrench&&ins instanceof VarInsnNode maxgain&&maxgain.getOpcode()==Opcodes.ISTORE&&maxgain.var==4){
                        AbstractInsnNode sub=prior(ins),one=sub==null?null:prior(sub),call=one==null?null:prior(one);
                        if(sub!=null&&sub.getOpcode()==Opcodes.ISUB&&one!=null&&one.getOpcode()==Opcodes.ICONST_1&&damageRead(call)){
                            InsnList clamp=new InsnList();clamp.add(new InsnNode(Opcodes.ICONST_0));
                            clamp.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"java/lang/Math","max","(II)I",false));
                            method.instructions.insertBefore(ins,clamp);charge++;
                        }
                    }
                }
            }else if(battery&&method.name.equals("getEnergyFrom")&&method.desc.equals("(Liz;II)I")){
                for(AbstractInsnNode ins:method.instructions.toArray())if(ins instanceof JumpInsnNode jump&&jump.getOpcode()==Opcodes.IF_ICMPNE){
                    AbstractInsnNode limit=prior(jump),call=limit==null?null:prior(limit);
                    if(limit instanceof IntInsnNode value&&value.getOpcode()==Opcodes.SIPUSH&&value.operand==10001&&damageRead(call)
                            &&prior(prior(call)) instanceof JumpInsnNode tierGate&&tierGate.getOpcode()==Opcodes.IF_ICMPLT){
                        jump.setOpcode(Opcodes.IF_ICMPLT);discharge++;
                    }
                }
            }
        }
        if(charge!=1||discharge!=(battery?1:0))throw new IllegalStateException("Exact IC2 tool charging sites "+node.name+": "+charge+"/"+discharge);
        ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);node.accept(writer);
        Logger.info("[IC2] "+node.name+" exact nonnegative tool charging guard"+(battery?" and battery discharge guard":""));
        return writer.toByteArray();
    }
}
