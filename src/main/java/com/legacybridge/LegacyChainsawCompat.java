package com.legacybridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.security.MessageDigest;
import java.util.HexFormat;

                                                                           
                                                                          
                                                                         
                                                                 
public final class LegacyChainsawCompat {
    private LegacyChainsawCompat(){}
    public static byte[] remapOriginal(byte[] b){
        ClassReader r=new ClassReader(b);if(!r.getClassName().equals("mod_Chainsaw"))return b;
        try{
            if(!"fdf12b87937cddd4b79a1c193176472fa1c4612b62fba1673d5039bbece047af".equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b))))return b;
            ClassNode n=new ClassNode();r.accept(n,0);int count=0;
            for(MethodNode m:n.methods)if(m.name.equals("<init>"))for(AbstractInsnNode i:m.instructions)if(i instanceof FieldInsnNode f&&f.getOpcode()==Opcodes.GETSTATIC&&f.owner.equals("gm")&&f.name.equals("chainlink")&&f.desc.equals("Lgm;")){f.owner="mod_Chainlink";f.name="itemChainlink";count++;}
            if(count!=1)throw new IllegalStateException("expected one original chainlink stock alias, got "+count);
            ClassWriter w=new ClassWriter(0);n.accept(w);Logger.info("[Chainsaw] original crafting ingredient bound to actual Chainlink item");return w.toByteArray();
        }catch(Exception e){Logger.warn("[Chainsaw] original recipe alias rejected: "+e);return b;}
    }
}
