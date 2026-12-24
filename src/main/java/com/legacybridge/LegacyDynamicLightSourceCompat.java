package com.legacybridge;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.security.MessageDigest;
import java.util.HexFormat;
                                                                             
                                                                   
public final class LegacyDynamicLightSourceCompat {
 private static final String SOURCE="a0b221db8d9c6345814d05d44162b0b695cd8be243d1e42bcabec12cae59c420";
 private LegacyDynamicLightSourceCompat(){}
 public static byte[] remapOriginal(byte[] b){
  ClassReader r=new ClassReader(b);if(!r.getClassName().equals("PlayerTorch"))return b;
  try{
   if(!SOURCE.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b))))return b;
   ClassNode n=new ClassNode();r.accept(n,0);int count=0;
   for(var m:n.methods)for(var i:m.instructions)if(i instanceof MethodInsnNode c&&c.getOpcode()==Opcodes.INVOKESTATIC&&c.owner.equals("eq")&&c.name.equals("getAvgFrameTime")&&c.desc.equals("()J")){
     c.owner="com/legacybridge/bridge/LegacyDynamicLightCompat";c.name="frameAverage";count++;
   }
   if(count!=1)throw new IllegalStateException("expected exact original frame timing call");
   ClassWriter w=new ClassWriter(0);n.accept(w);return w.toByteArray();
  }catch(Exception e){Logger.warn("[dynamiclights] exact frame timing source rejected: "+e);return b;}
 }
}
