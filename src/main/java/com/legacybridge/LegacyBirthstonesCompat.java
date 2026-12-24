package com.legacybridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.security.MessageDigest;
import java.util.HexFormat;

                                                                            
                                                                         
                                                                          
                                                                  
public final class LegacyBirthstonesCompat {
    private LegacyBirthstonesCompat(){}
    private static final java.util.Map<LegacyModContainer,Boolean> SOURCE=new java.util.WeakHashMap<>();
    public static synchronized boolean isArchive(LegacyModContainer owner){
        if(owner==null||!"birthstones".equals(owner.id)||owner.jar==null)return false;
        return SOURCE.computeIfAbsent(owner,c->{try(var zip=new java.util.zip.ZipFile(c.jar)){
            var e=zip.getEntry((c.classRoot==null?"":c.classRoot)+"mod_Birthstones.class");
            return e!=null&&"be8582b00e00f9f8a3b14c1ded12157e520ba34c8edb06765adc2b3f3c8cb94d".equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(LegacyArchiveLayout.readClass(zip,e))));
        }catch(Exception e){return false;}});
    }
    public static boolean exactOwner(String id){
        return "birthstones".equals(id)&&LegacyModManager.loaded().stream().anyMatch(LegacyBirthstonesCompat::isArchive);
    }
    private static AbstractInsnNode prev(AbstractInsnNode i){do{i=i.getPrevious();}while(i!=null&&i.getOpcode()<0);return i;}
    public static byte[] remapOriginal(byte[] b){
        ClassReader r=new ClassReader(b);if(!r.getClassName().equals("mod_Birthstones"))return b;
        try{
            if(!"be8582b00e00f9f8a3b14c1ded12157e520ba34c8edb06765adc2b3f3c8cb94d".equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b))))return b;
            ClassNode n=new ClassNode();r.accept(n,0);int count=0;
            for(MethodNode m:n.methods)if(m.name.equals("GenerateSurface"))for(AbstractInsnNode i:m.instructions.toArray()){
                if(!(i instanceof MethodInsnNode c)||!c.owner.equals("fl")||!c.name.equals("<init>")||!c.desc.equals("(II)V"))continue;
                AbstractInsnNode size=prev(c),id=prev(size),ore=prev(id);
                if(size.getOpcode()!=Opcodes.ICONST_2||!(id instanceof FieldInsnNode f)||!f.owner.equals("uu")||!f.name.equals("bn")||!(ore instanceof FieldInsnNode o)||!o.owner.equals("mod_Birthstones")||!o.name.equals("garnetOre"))continue;
                m.instructions.set(size,new InsnNode(Opcodes.ICONST_3));count++;
            }
            if(count!=1)throw new IllegalStateException("expected exactly one original garnet vein shape, got "+count);
            ClassWriter w=new ClassWriter(0);n.accept(w);Logger.info("[Birthstones] fixed original impossible garnet size-2 vein to minimum viable size 3");return w.toByteArray();
        }catch(Exception e){Logger.warn("[Birthstones] exact garnet patch rejected: "+e);return b;}
    }
}
