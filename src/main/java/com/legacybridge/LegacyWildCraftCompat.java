package com.legacybridge;

import java.security.MessageDigest;
import java.util.HexFormat;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;




public final class LegacyWildCraftCompat {
 private static final String HASH="0829f16a783776266d3bb4919361c0cfc80260f11bffb99a69c8d3cb51926be5";
 public static byte[] remapOriginal(byte[] b) {
  try {
   ClassReader r=new ClassReader(b);if(!"BlockBottler".equals(r.getClassName())||!HASH.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b))))return b;
   ClassNode n=new ClassNode();r.accept(n,0);int count=0;
   for(var m:n.methods)if(m.name.equals("<init>")&&m.desc.equals("(IZ)V")) {
    for(var i:m.instructions.toArray())if(i instanceof MethodInsnNode call&&call.getOpcode()==Opcodes.INVOKESPECIAL&&call.owner.equals("rw")&&call.name.equals("<init>")&&call.desc.equals("(ILln;)V")){
     InsnList ins=new InsnList();ins.add(new VarInsnNode(Opcodes.ALOAD,0));ins.add(new TypeInsnNode(Opcodes.NEW,"java/util/Random"));ins.add(new InsnNode(Opcodes.DUP));ins.add(new MethodInsnNode(Opcodes.INVOKESPECIAL,"java/util/Random","<init>","()V",false));ins.add(new FieldInsnNode(Opcodes.PUTFIELD,"BlockBottler","furnaceRand","Ljava/util/Random;"));m.instructions.insert(i,ins);m.maxStack=Math.max(m.maxStack,3);count++;
    }
   }
   if(count!=1)return b;
   ClassWriter out=new ClassWriter(0);n.accept(out);Logger.info("[WildCraft] exact original bottler drop RNG initialized like source upgrader");return out.toByteArray();
  } catch(Exception e) {Logger.warn("[WildCraft] exact source bottler adaptation rejected: "+e);return b;}
 }
}
