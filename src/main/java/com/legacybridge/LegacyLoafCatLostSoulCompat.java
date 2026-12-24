package com.legacybridge;
import java.security.MessageDigest;import java.util.HexFormat;import org.objectweb.asm.*;import org.objectweb.asm.tree.*;
                                                                       
                                                                           
                                                                          
final class LegacyLoafCatLostSoulCompat {
 static byte[] remapOriginal(byte[] b){try{var r=new ClassReader(b);String n=r.getClassName();if(!n.equals("EntityAlphacat")&&!n.equals("mod_MyMod"))return b;String sha=HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b));if(n.equals("EntityAlphacat")&&!sha.equals("10eab49d2be94f8c3b4fd8f09c04abd28d0cf12df6d1ce556b17ab60f5446e45")||n.equals("mod_MyMod")&&!sha.equals("bf7841eadc1da659ed063b0b389989181131a86d70533d5cc44927e11cd3d584"))return b;
  var c=new ClassNode();r.accept(c,0);int count=0;for(var m:c.methods){if(n.equals("EntityAlphacat")&&m.name.equals("b")&&m.desc.equals("()V")){for(var i:m.instructions.toArray())if(i instanceof FieldInsnNode f&&f.getOpcode()==Opcodes.GETFIELD&&f.name.equals("Y")&&f.desc.equals("I")){m.instructions.insertBefore(i,new InsnNode(Opcodes.POP));m.instructions.set(i,new InsnNode(Opcodes.ICONST_0));count++;}}else if(n.equals("mod_MyMod")&&m.name.equals("AddARenderer")&&m.desc.equals("(Ljava/util/Map;)V")){m.name="addRenderer";count++;}}
  if(count!=1)throw new IllegalStateException("original source callback mismatch "+n+" "+count);var w=new ClassWriter(0);c.accept(w);return w.toByteArray();
 }catch(Exception e){throw new IllegalStateException("original LoafCat/Lost Soul bridge",e);}}
}
