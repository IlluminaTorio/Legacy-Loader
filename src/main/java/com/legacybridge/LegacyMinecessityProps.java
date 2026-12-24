package com.legacybridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.util.HexFormat;
import java.security.MessageDigest;
import java.util.Set;

                                                                           
                                                                         
                                                                      
public final class LegacyMinecessityProps {
    private LegacyMinecessityProps(){}
    public static byte[] remapOriginal(byte[] b){
        ClassReader r=new ClassReader(b);if(!r.getClassName().equals("mod_Minecessity"))return b;
        try{
            String hash=HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b));
            if(!Set.of("3be5c2790f37651d4b34506e203a515929e9a6d70a33d60cac5269d529823f3a","3bb30fa8398352ade3c5bdf251412ef48c21e15f34bcfb7d0ee59a5039cb23be").contains(hash))return b;
            ClassNode n=new ClassNode();r.accept(n,0);int num=0;
            for(MethodNode m:n.methods)if(m.name.equals("<clinit>")){
                FieldInsnNode assignment=null;MethodInsnNode prepare=null;
                for(AbstractInsnNode i:m.instructions.toArray()){
                    if(i instanceof FieldInsnNode f&&f.getOpcode()==Opcodes.PUTSTATIC&&f.owner.equals(n.name)&&f.name.equals("props")&&f.desc.equals("LY_PropFile;"))assignment=f;
                    if(i instanceof MethodInsnNode c&&c.getOpcode()==Opcodes.INVOKESTATIC&&c.owner.equals(n.name)&&c.name.equals("prepareProps")&&c.desc.equals("()V"))prepare=c;
                }
                if(assignment==null||prepare==null)return b;
                m.instructions.remove(prepare);m.instructions.insert(assignment,prepare);num++;
            }
            if(num!=1)return b;ClassWriter w=new ClassWriter(0);n.accept(w);
            Logger.info("[Minecessity] original default property initialization placed before ID reads");return w.toByteArray();
        }catch(Exception e){Logger.warn("[Minecessity] source defaults reorder rejected: "+e);return b;}
    }
}
