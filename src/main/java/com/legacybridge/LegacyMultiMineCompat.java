package com.legacybridge;
import org.objectweb.asm.*;import org.objectweb.asm.tree.*;import java.util.*;import java.security.MessageDigest;
                                                                          
                                                                          
                                                                       
public final class LegacyMultiMineCompat{
 public static byte[] remapOriginal(byte[] b){try{
  var r=new ClassReader(b);if(!r.getClassName().equals("mod_MultiMine")||!HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b)).equals("8f5325fa5e740ba9c41597444d44e3b9e8482a8e8cdb6436b95233420d207718"))return b;
  var c=new ClassNode();r.accept(c,0);int n=0;for(var m:c.methods)if(m.name.equals("OnTickInGame")&&m.desc.endsWith(")Z")){
   m.instructions.clear();m.tryCatchBlocks.clear();if(m.localVariables!=null)m.localVariables.clear();m.instructions.add(new InsnNode(Opcodes.ICONST_1));m.instructions.add(new InsnNode(Opcodes.IRETURN));n++;
  }if(n!=1)return b;var w=new ClassWriter(0);c.accept(w);return w.toByteArray();
 }catch(Exception e){Logger.warn("[MultiMine] exact native hook patch failed "+e);return b;}}
}
