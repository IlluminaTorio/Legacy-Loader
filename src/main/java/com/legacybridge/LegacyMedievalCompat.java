package com.legacybridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.util.HexFormat;
import java.security.MessageDigest;

                                                                        
                                                                           
                                                         
public final class LegacyMedievalCompat {
    private LegacyMedievalCompat() {}
    public static byte[] remapOriginal(byte[] b) {
        ClassReader r=new ClassReader(b);
        if(!r.getClassName().equals("BlockDefence"))return b;
        try {
            if(!HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b)).equals("89182ba88663e83bbb1a8427b1f89b30521d772bb61c898041bd92d1ba41ba57"))return b;
            ClassNode n=new ClassNode();r.accept(n,0);int count=0;
            for(MethodNode m:n.methods)if(m.name.equals("a")&&m.desc.equals("(ILjava/util/Random;)I"))
                for(AbstractInsnNode i:m.instructions.toArray())if(i instanceof FieldInsnNode f&&f.getOpcode()==Opcodes.GETSTATIC&&f.owner.equals("mod_MB4D")&&f.name.equals("defenceBlock")&&f.desc.equals("Luu;")){f.owner="mod_Medival";count++;}
            if(count!=1){Logger.warn("[Medieval] unexpected drop reference "+count);return b;}
            ClassWriter w=new ClassWriter(0);n.accept(w);
            Logger.info("[Medieval] exact original fortification drop refers to its own registered block");return w.toByteArray();
        }catch(Exception e){Logger.warn("[Medieval] exact drop patch rejected "+e);return b;}
    }
}
