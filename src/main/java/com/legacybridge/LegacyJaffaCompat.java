package com.legacybridge;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.util.HexFormat;
import java.security.MessageDigest;
final class LegacyJaffaCompat {
 static byte[] remapOriginal(byte[] b){
  try{
   ClassReader r=new ClassReader(b);
   if(!r.getClassName().equals("Entityjaffamob")||!HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b)).equals("8dcfaa8b8241fb984e3a25c2b8deaafe3413470e1f603c45faf5d87e3f986bf3"))return b;
   ClassNode c=new ClassNode();r.accept(c,0);int count=0;
   for(MethodNode m:c.methods)if(m.name.equals("j")&&m.desc.equals("()I"))for(AbstractInsnNode i:m.instructions.toArray())if(i instanceof IntInsnNode t&&t.operand==376){
    InsnList x=new InsnList();x.add(new FieldInsnNode(Opcodes.GETSTATIC,"mod_jaffamod","jaffacake","Lgm;"));x.add(new FieldInsnNode(Opcodes.GETFIELD,"gm","bf","I"));m.instructions.insertBefore(i,x);m.instructions.remove(i);count++;
   }
   if(count!=1)throw new IllegalStateException("Original Jaffa drop ID count "+count);
   ClassWriter w=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(w);return w.toByteArray();
  }catch(Exception e){throw new IllegalStateException("Jaffa original source drop",e);}
 }
}
