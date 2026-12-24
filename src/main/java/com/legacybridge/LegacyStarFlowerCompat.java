package com.legacybridge;
import java.security.MessageDigest;
import java.util.HexFormat;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
                                                                           
                                                                                     
public final class LegacyStarFlowerCompat {
 private static final String ORIGINAL="345f2e4217e379931bb5b99dfa7f746c834821e8014bc9f8a9b5e4ba839f3d97";
 private LegacyStarFlowerCompat(){}
 public static byte[] remapOriginal(byte[] b){
  ClassReader r=new ClassReader(b);if(!"mod_StarFlower".equals(r.getClassName()))return b;
  try{if(!ORIGINAL.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b))))return b;}catch(Exception e){return b;}
  ClassNode c=new ClassNode();r.accept(c,0);int count=0;
  for(MethodNode m:c.methods)if(m.name.equals("GenerateSurface")&&m.desc.equals("(Lfd;Ljava/util/Random;II)V"))for(var i:m.instructions.toArray())if(i instanceof IntInsnNode v&&v.getOpcode()==Opcodes.SIPUSH&&v.operand==128){InsnList replacement=new InsnList();replacement.add(new VarInsnNode(Opcodes.ALOAD,1));replacement.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL,"net/minecraft/core/world/World","getHeightBlocks","()I",false));m.instructions.insertBefore(i,replacement);m.instructions.remove(i);count++;}
  if(count!=1)return b;ClassWriter out=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(out);Logger.info("[StarFlower] exact source worldgen now uses native world height (two attempts unchanged)");return out.toByteArray();
 }
}
