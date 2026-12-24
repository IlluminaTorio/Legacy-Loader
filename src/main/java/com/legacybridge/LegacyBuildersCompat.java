package com.legacybridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.security.MessageDigest;
import java.util.HexFormat;

                                                                         
                                                                            
                                                                          
                                                                 
public final class LegacyBuildersCompat {
    private LegacyBuildersCompat(){}
    private static void widen(java.util.List<Object> values){if(values!=null)for(int i=0;i<values.size();i++)if("ii".equals(values.get(i)))values.set(i,"ls");}
    public static byte[] remapOriginal(byte[] b){
        ClassReader r=new ClassReader(b);if(!r.getClassName().equals("BLDREntityExplorer"))return b;
        try{
            if(!"831461c7f870793eaa9c1a4497eb847a14802b706f0e5c264aeeb8073d282e45".equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b))))return b;
            ClassNode n=new ClassNode();r.accept(n,0);int count=0;
            for(MethodNode m:n.methods)if((m.name.equals("h")&&m.desc.equals("(Lsn;)V"))||m.name.equals("rideAnimal")){
                int here=0;
                for(AbstractInsnNode i:m.instructions)if(i instanceof TypeInsnNode t&&t.getOpcode()==Opcodes.CHECKCAST&&t.desc.equals("ii")){t.desc="ls";here++;}
                if(here>0){for(AbstractInsnNode i:m.instructions)if(i instanceof FrameNode f){widen(f.local);widen(f.stack);}
                    if(m.localVariables!=null)for(LocalVariableNode v:m.localVariables)if(v.desc.equals("Lii;"))v.desc="Lls;";count+=here;}
            }
            if(count!=2)throw new IllegalStateException("expected exactly two Explorer animal casts, got "+count);
            ClassWriter w=new ClassWriter(0);n.accept(w);Logger.info("[Builders] original Explorer animal casts widened to native Mob (riding/collision/path)");return w.toByteArray();
        }catch(Exception e){Logger.warn("[Builders] exact source cast patch rejected: "+e);return b;}
    }
}
