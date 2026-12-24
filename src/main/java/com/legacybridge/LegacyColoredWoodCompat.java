package com.legacybridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Set;

                                                                             
                                                                                 
                                                                             
                                                                                
public final class LegacyColoredWoodCompat {
    private static final Set<String> SOURCES=Set.of("3fed250009f12a1c1a6305016cc0a813d9aba2df91c90b29ff44834ee3101cbc","b58823f4e3a922c39e0abc092ae268ab478ca89def1e64ddbb87f19a17d885a7","fdccdf340f7c50b2cd1b0340a6be5b59eb75467ae6c431edacfc9097434625e4");
    private LegacyColoredWoodCompat(){}
    public static byte[] remapOriginal(byte[] b){
        ClassReader r=new ClassReader(b);if(!r.getClassName().equals("mod_ColoredWood")&&!r.getClassName().equals("mod_PaintedWoods"))return b;
        try{if(!SOURCES.contains(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b))))return b;
            ClassNode n=new ClassNode();r.accept(n,0);int count=0;
            for(MethodNode m:n.methods)if(m.name.equals("<init>"))for(AbstractInsnNode i:m.instructions.toArray()){
                if(!(i instanceof FieldInsnNode f)||f.getOpcode()!=Opcodes.GETSTATIC||!f.owner.equals("gm")||!f.name.equals("c")||!f.desc.equals("[Lgm;"))continue;
                AbstractInsnNode p=i.getNext(),id=p==null?null:p.getNext(),load=id==null?null:id.getNext(),one=load==null?null:load.getNext(),ctor=one==null?null:one.getNext();
                if(!(p instanceof FieldInsnNode pl)||pl.getOpcode()!=Opcodes.GETSTATIC||!pl.owner.equals("uu")||!pl.name.equals("y")||!pl.desc.equals("Luu;")||!(id instanceof FieldInsnNode fi)||!fi.owner.equals("uu")||!fi.name.equals("bn")||!fi.desc.equals("I")||load.getOpcode()!=Opcodes.AALOAD||one.getOpcode()!=Opcodes.ICONST_1 )continue;
                boolean explicit=ctor!=null&&ctor.getOpcode()==Opcodes.ICONST_0;
                if(explicit)ctor=ctor.getNext();
                if(!(ctor instanceof MethodInsnNode c)||!c.owner.equals("iz")||!c.name.equals("<init>")||!c.desc.equals(explicit?"(Lgm;II)V":"(Lgm;I)V"))continue;
                m.instructions.remove(i);m.instructions.remove(id);m.instructions.remove(load);c.desc=explicit?"(Luu;II)V":"(Luu;I)V";count++;
            }
            if(count!=1)throw new IllegalStateException("expected one original stack of stock planks, got "+count);
            ClassWriter w=new ClassWriter(0);n.accept(w);Logger.info("[ColoredWood] original dye + stock planks recipe input restored");return w.toByteArray();
        }catch(Exception e){Logger.warn("[ColoredWood] exact source patch rejected: "+e);return b;}
    }
}
