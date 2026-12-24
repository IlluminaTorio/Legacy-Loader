package com.legacybridge;
import java.security.MessageDigest;
import java.util.HexFormat;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
                                                                         
                                                                           
                                                                            
                                                                               
public final class LegacyCaveFlowerCompat {
 private static final String ORIGINAL="f1261991c8e1da7458b638b9d81e0b8d891a0c7b9b4d0d0c348c1b8c9922ee54";
 private LegacyCaveFlowerCompat(){}
 public static byte[] remapOriginal(byte[] b){
  ClassReader r=new ClassReader(b);if(!"BlockHanging".equals(r.getClassName()))return b;
  try{if(!ORIGINAL.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b))))return b;}catch(Exception e){return b;}
  ClassNode c=new ClassNode();r.accept(c,0);
  for(MethodNode m:c.methods)if(m.name.equals("b")&&m.desc.equals("(Lfd;IIII)V")){
   int count=0;AbstractInsnNode first=null;
   for(var i:m.instructions.toArray())if(i instanceof MethodInsnNode k&&k.getOpcode()==Opcodes.INVOKEVIRTUAL&&k.owner.equals("fd")&&k.name.equals("f")&&k.desc.equals("(IIII)Z")){
    count++;if(first==null&&i.getNext().getOpcode()==Opcodes.POP)first=i.getNext();
   }
   if(count!=2||first==null)return b;
   m.instructions.insert(first,new InsnNode(Opcodes.RETURN));
   ClassWriter out=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(out);Logger.info("[CaveFlower] exact original ceiling branch returns after native removal; prevents duplicate drop");return out.toByteArray();
  }
  return b;
 }
}
