package com.legacybridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.util.HexFormat;
import java.security.MessageDigest;

                                                                             
                                                                                
final class LegacyHeavyArmorCompat {
    static byte[] remapOriginal(byte[] raw) {
        try {
            ClassReader r=new ClassReader(raw);
            if(!"mod_heavyarmor".equals(r.getClassName())||
                !"c3fbca545c98d3ca297d7289299f70ba33f5e9f963ba490637eedbecb94a0858".equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(raw))))return raw;
            ClassNode n=new ClassNode();r.accept(n,0);int count=0;
            for(MethodNode m:n.methods)if(m.name.equals("MovementModTick")&&m.desc.equals("(Lgs;)V"))
                for(AbstractInsnNode i:m.instructions)if(i instanceof MethodInsnNode c&&c.owner.equals("gs")&&c.name.equals("h")&&c.desc.equals("(DDD)V")){
                    c.name="d";count++;
                }
            if(count!=1)throw new IllegalStateException("HeavyArmor expected one force callback, found "+count);
            ClassWriter w=new ClassWriter(0);n.accept(w);return w.toByteArray();
        }catch(Exception e){throw new IllegalStateException("HeavyArmor original force patch",e);}
    }
}
