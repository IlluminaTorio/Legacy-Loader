package com.legacybridge;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.util.HexFormat;
import java.security.MessageDigest;
                                                                            
                                                                               
                                                                                 
public final class LegacyOreTreesCompat{
 private LegacyOreTreesCompat(){}
 public static byte[] remapOriginal(byte[] b){
  ClassReader r=new ClassReader(b);String hash=switch(r.getClassName()){
   case "WorldGenOreTrees"->"2d9f250010cda9ee9345a688154023138a6de0bc882892a11109282b31fc336e";
   case "WorldGenStoneTrees"->"5934d6b24c434825a06899b948d204300663c2f6166c2ae4c46e692b5d0818be";
   default->null;};if(hash==null)return b;
  try{if(!hash.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b))))return b;}catch(Exception e){return b;}
  ClassNode n=new ClassNode();r.accept(n,0);int count=0;
  for(MethodNode m:n.methods)if(m.name.equals("a")&&m.desc.equals("(Lfd;Ljava/util/Random;III)Z"))for(var i:m.instructions.toArray())if(i instanceof IntInsnNode v&&v.getOpcode()==Opcodes.SIPUSH&&v.operand==128){InsnList list=new InsnList();list.add(new VarInsnNode(Opcodes.ALOAD,1));list.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL,"net/minecraft/core/world/World","getHeightBlocks","()I",false));m.instructions.insertBefore(i,list);m.instructions.remove(i);count++;}
  if(count!=3)return b;ClassWriter cw=new ClassWriter(ClassWriter.COMPUTE_MAXS);n.accept(cw);Logger.info("[OreTrees] exact original "+n.name+" native world height checks: 3");return cw.toByteArray();
 }
}
