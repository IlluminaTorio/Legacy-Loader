package com.legacybridge;

import java.io.File;
import java.util.Map;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;







final class LegacyIC2ArmorChargeCompat {
    private static final String ARCHIVE="c6653359f6e6dbbb3d5a49945f25d27abed30c08a58b03b1fae5dca6198e682d";
    private static final Map<String,String> EXACT=Map.of(
            "ic2/ItemArmorNanoSuit","d19a9aa26fdb4bfbfb916cf562363c1776005a5f7c98b8ea9a7e4e3474e32793",
            "ic2/ItemArmorJetpackElectric","cf85ec266664e4aa90ff875b9f2ffaccb2d82f78727c9e302ed628ceec2aac16",
            "ic2/ItemArmorBatpack","50f348de6d85d3630806a05be26826b4e9cf319bee6e7783ceb5aabed901b7c3");
    private LegacyIC2ArmorChargeCompat(){}
    static boolean verified(File jar){
        try{return jar.length()==371783L&&ARCHIVE.equals(LegacyArchiveCache.fingerprint(jar.toPath()));}
        catch(Exception unavailable){return false;}
    }
    private static AbstractInsnNode prior(AbstractInsnNode ins){
        do{ins=ins.getPrevious();}while(ins!=null&&ins.getOpcode()<0);
        return ins;
    }
    static byte[] remapOriginal(byte[] bytes){
        ClassReader reader=new ClassReader(bytes);
        String expected=EXACT.get(reader.getClassName());
        if(expected==null||!LegacyPortalOriginCompat.sourceClass(bytes,expected))return bytes;
        ClassNode node=new ClassNode();reader.accept(node,0);
        int changes=0;
        for(MethodNode method:node.methods)if(method.name.equals("giveEnergyTo")&&method.desc.equals("(Liz;II)I")){
            for(AbstractInsnNode ins:method.instructions.toArray())if(ins instanceof JumpInsnNode jump&&jump.getOpcode()==Opcodes.IF_ICMPNE){
                AbstractInsnNode one=prior(jump),call=one==null?null:prior(one),arg=call==null?null:prior(call);
                if(one==null||one.getOpcode()!=Opcodes.ICONST_1||!(call instanceof MethodInsnNode get)
                        ||get.getOpcode()!=Opcodes.INVOKEVIRTUAL||!get.owner.equals("iz")||!get.name.equals("i")||!get.desc.equals("()I")
                        ||!(arg instanceof VarInsnNode load)||load.getOpcode()!=Opcodes.ALOAD||load.var!=1)continue;
                jump.setOpcode(Opcodes.IF_ICMPGT);changes++;
            }
        }
        if(changes!=1)throw new IllegalStateException("Exact IC2 armor charge guard mismatch "+node.name+": "+changes);
        ClassWriter writer=new ClassWriter(0);node.accept(writer);
        Logger.info("[IC2] "+node.name+" exact zero-meta charge guard");
        return writer.toByteArray();
    }
}
