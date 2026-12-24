package com.legacybridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.security.MessageDigest;
import java.util.HexFormat;

                                                                         
                                                                            
                                                                               
public final class LegacySpawnerBlockCompat {
 public static byte[] remapOriginal(byte[] b){
  ClassReader r=new ClassReader(b);if(!r.getClassName().equals("GuiSpawnerBlock"))return b;
  try{
   if(!HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b)).equals("36cdec9eabe91312672c1d1f721999923cde2d03c5c5f0eafd8276cec6b3a683"))return b;
   ClassNode n=new ClassNode();r.accept(n,0);int count=0;
   String human="net/minecraft/core/entity/monster/MobHuman";
   for(MethodNode m:n.methods)for(AbstractInsnNode x:m.instructions.toArray()){
    if(x instanceof TypeInsnNode t&&t.getOpcode()==Opcodes.NEW&&t.desc.equals("ii")){t.desc=human;count++;}
    if(x instanceof MethodInsnNode t&&t.getOpcode()==Opcodes.INVOKESPECIAL&&t.owner.equals("ii")&&t.name.equals("<init>")&&t.desc.equals("(Lfd;)V")){t.owner=human;count++;}
   }
   if(count!=2){Logger.warn("[SpawnerBlock] unexpected exact human constructor count "+count);return b;}
   ClassWriter w=new ClassWriter(ClassWriter.COMPUTE_MAXS);n.accept(w);return w.toByteArray();
  }catch(Exception e){Logger.warn("[SpawnerBlock] exact source patch rejected "+e);return b;}
 }
}
