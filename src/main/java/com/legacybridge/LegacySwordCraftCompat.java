package com.legacybridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.security.MessageDigest;
import java.util.HexFormat;

                                                                        
                                                                         
public final class LegacySwordCraftCompat {
 public static byte[] remapOriginal(byte[] b){
  ClassReader r=new ClassReader(b);if(!r.getClassName().equals("ItemSwordFlint"))return b;
  try{
   if(!HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b)).equals("92f52ffe473d4a1ef7b26103a208f0a810b60a2f3d95c53401370f93ee18abb9"))return b;
   ClassNode n=new ClassNode();r.accept(n,0);if(n.methods.stream().noneMatch(m->m.name.equals("hitEntity")&&m.desc.equals("(Liz;Lls;)Z")))return b;
   MethodNode m=new MethodNode(Opcodes.ACC_PUBLIC,"a","(Liz;Lls;Lls;)Z",null,null);
   m.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));m.instructions.add(new VarInsnNode(Opcodes.ALOAD,1));m.instructions.add(new VarInsnNode(Opcodes.ALOAD,2));m.instructions.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL,n.name,"hitEntity","(Liz;Lls;)Z",false));m.instructions.add(new InsnNode(Opcodes.IRETURN));n.methods.add(m);
   ClassWriter w=new ClassWriter(ClassWriter.COMPUTE_MAXS);n.accept(w);return w.toByteArray();
  }catch(Exception e){Logger.warn("[SwordCraft] source patch rejected "+e);return b;}
 }
}
