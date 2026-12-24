package com.legacybridge;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.security.MessageDigest;
import java.util.HexFormat;
                                                                              
                                                                              
                                                                             
public final class LegacyFriendlyCreeperCompat {
 private static final String SOURCE="9a3e83bcd940ab7355638a739e4b309090f596dbc6e14625db20c3481410d93b";
 private LegacyFriendlyCreeperCompat(){}
 public static byte[] remapOriginal(byte[] b){
  ClassReader r=new ClassReader(b);if(!r.getClassName().equals("EntityFriendlyCreeper"))return b;
  try{
   if(!SOURCE.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b))))return b;
   ClassNode n=new ClassNode();r.accept(n,0);int count=0;
   for(var m:n.methods)if(m.name.equals("b")&&m.desc.equals("()V"))for(var i:m.instructions.toArray())if(i instanceof FieldInsnNode f&&f.getOpcode()==Opcodes.GETFIELD&&f.name.equals("Y")&&f.desc.equals("I")){
    InsnList ins=new InsnList();ins.add(new InsnNode(Opcodes.POP));ins.add(new InsnNode(Opcodes.ICONST_0));m.instructions.insertBefore(f,ins);m.instructions.remove(f);count++;
   }
   if(count!=1)throw new IllegalStateException("expected source pre-Mob-health read");
   ClassWriter w=new ClassWriter(ClassWriter.COMPUTE_MAXS);n.accept(w);return w.toByteArray();
  }catch(Exception e){Logger.warn("[FriendlyCreeper] original constructor patch rejected: "+e);return b;}
 }
}
