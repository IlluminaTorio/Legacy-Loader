package com.legacybridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.security.MessageDigest;
import java.util.HexFormat;

                                                                           
public final class LegacyTodoCompat {
 private LegacyTodoCompat(){}
 public static byte[] remapOriginal(byte[] b){
  ClassReader r=new ClassReader(b);if(!r.getClassName().equals("mod_Todo"))return b;
  try{
   if(!HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b)).equals("fe5052d7508b86a86ffdb1f5213f5cddef22cca2d8b65d0ee6c491a8140ddc95"))return b;
   ClassNode n=new ClassNode();r.accept(n,0);String nativeStorage="net/minecraft/core/world/save/LevelStorage";int casts=0,calls=0;
   for(MethodNode m:n.methods)if(m.name.equals("readFile")||m.name.equals("addChampPoints"))for(AbstractInsnNode insn:m.instructions.toArray()){
    if(insn instanceof TypeInsnNode t&&t.getOpcode()==Opcodes.CHECKCAST&&t.desc.equals("fm")){t.desc=nativeStorage;casts++;}
    else if(insn instanceof MethodInsnNode c&&c.owner.equals("fm")&&c.name.equals("a")&&c.desc.equals("()Ljava/io/File;")){m.instructions.set(c,new MethodInsnNode(Opcodes.INVOKESTATIC,"net/minecraft/src/MillenaireBlocks","saveDirectory","(L"+nativeStorage+";)Ljava/io/File;",false));calls++;}
    else if(insn instanceof FrameNode f){if(f.local!=null)java.util.Collections.replaceAll(f.local,"fm",nativeStorage);if(f.stack!=null)java.util.Collections.replaceAll(f.stack,"fm",nativeStorage);}
   }
   if(casts!=2||calls!=2)return b;
   ClassWriter w=new ClassWriter(0);n.accept(w);return w.toByteArray();
  }catch(Exception e){Logger.warn("[ToDo] original world persistence patch rejected "+e);return b;}
 }
}
