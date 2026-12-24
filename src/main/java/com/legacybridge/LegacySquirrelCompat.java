package com.legacybridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.security.MessageDigest;
import java.util.HexFormat;

                                                                         
                                                                            
public final class LegacySquirrelCompat {
 public static byte[] remapOriginal(byte[] b){
  ClassReader r=new ClassReader(b);if(!r.getClassName().equals("EntitySquirrel"))return b;
  try{
   if(!HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b)).equals("6e2d92c0085ea1612b4ba2bcfbfcf5d47ec66c64fceee80ed04c427c1e8857db"))return b;
   ClassNode n=new ClassNode();r.accept(n,0);int count=0;
   for(MethodNode m:n.methods)if(m.name.equals("p_")&&m.desc.equals("()Ljava/lang/String;")){m.name="getEntityTexture";count++;}
   if(count!=1){Logger.warn("[Squirrel] unexpected source texture sites "+count);return b;}
   ClassWriter w=new ClassWriter(0);n.accept(w);return w.toByteArray();
  }catch(Exception e){Logger.warn("[Squirrel] exact source patch rejected "+e);return b;}
 }
}
