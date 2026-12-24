package com.legacybridge;
import java.security.MessageDigest;
import java.util.HexFormat;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
                                                                            
                                                                       
public final class LegacyArmorStandRemap implements Opcodes {
 private LegacyArmorStandRemap(){}
 public static boolean matches(byte[] b){try{return new ClassReader(b).getClassName().equals("TileEntityArmor")&&HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b)).equals("0cf086e6897839f0c9ed01ca1e5e5926cfa68a865283f2333d37ad44e8dea972");}catch(Exception e){return false;}}
 public static byte[] remapMapped(byte[] b){
  ClassReader r=new ClassReader(b);ClassNode c=new ClassNode();r.accept(c,0);
  if(!c.name.equals("TileEntityArmor"))return b;
  for(MethodNode m:c.methods)if(m.name.equals("getSkin")&&m.desc.equals("()I")){
   m.instructions.clear();m.tryCatchBlocks.clear();m.localVariables=null;
   m.instructions.add(new VarInsnNode(ALOAD,0));
   m.instructions.add(new FieldInsnNode(GETFIELD,c.name,"skin","I"));
   m.instructions.add(new MethodInsnNode(INVOKESTATIC,"com/legacybridge/client/LegacyArmorStandSkin","getSkin","(I)I",false));
   m.instructions.add(new InsnNode(IRETURN));
   ClassWriter out=new ClassWriter(r,ClassWriter.COMPUTE_MAXS);c.accept(out);return out.toByteArray();
  }
  return b;
 }
}
