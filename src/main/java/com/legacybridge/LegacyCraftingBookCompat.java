package com.legacybridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Set;

                                                                   
                                                                           
                                                                               
public final class LegacyCraftingBookCompat {
    private static final Set<String> SOURCES=Set.of("878351629cd571de42574509554f47887abbe46c4d9676bcdace0751591a56ef");
    private LegacyCraftingBookCompat(){}
    public static byte[] remapOriginal(byte[] b){
        ClassReader r=new ClassReader(b);if(!r.getClassName().equals("InventoryRecipesCraft"))return b;
        try{if(!SOURCES.contains(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b))))return b;
            ClassNode n=new ClassNode();r.accept(n,0);int count=0;
            for(MethodNode m:n.methods)if(m.name.equals("<init>"))for(AbstractInsnNode i:m.instructions.toArray())if(i instanceof FieldInsnNode f&&f.getOpcode()==Opcodes.PUTFIELD&&f.owner.equals(n.name)&&f.name.equals("currentRecipes")&&f.desc.equals("Ljava/util/ArrayList;")&&i.getPrevious()!=null&&i.getPrevious().getOpcode()==Opcodes.ACONST_NULL){
                InsnList p=new InsnList();p.add(new TypeInsnNode(Opcodes.NEW,"java/util/ArrayList"));p.add(new InsnNode(Opcodes.DUP));p.add(new MethodInsnNode(Opcodes.INVOKESPECIAL,"java/util/ArrayList","<init>","()V",false));m.instructions.insertBefore(i.getPrevious(),p);m.instructions.remove(i.getPrevious());count++;
            }
            if(count!=1)throw new IllegalStateException("expected one source null recipe list, got "+count);
            ClassWriter w=new ClassWriter(ClassWriter.COMPUTE_MAXS);n.accept(w);Logger.info("[CraftingBook] original empty list initialized for safe first use");return w.toByteArray();
        }catch(Exception e){Logger.warn("[CraftingBook] exact empty list patch rejected: "+e);return b;}
    }
}
