package com.legacybridge;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.util.HexFormat;
import java.security.MessageDigest;
import java.util.Set;
                                                                 
                                                                  
                                                                           
final class LegacyJediOreCompat {
 static byte[] remapOriginal(byte[] b){
  try{
   ClassReader r=new ClassReader(b);if(!r.getClassName().equals("mod_Block")||
     !HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b)).equals("f152c1915cd5040cc29ada0d82a6f3a1b3cfb0d92e6e1c14ec591039428995fa"))return b;
   ClassNode c=new ClassNode();r.accept(c,0);int count=0;
   for(MethodNode m:c.methods)if(m.name.equals("GenerateSurface"))for(AbstractInsnNode i:m.instructions.toArray())if(i instanceof MethodInsnNode t&&t.owner.equals("fl")&&t.name.equals("<init>")&&t.desc.equals("(II)V")){
    AbstractInsnNode size=prev(i),id=prev(size),ore=prev(id);
    if(size.getOpcode()==Opcodes.ICONST_1&&id instanceof FieldInsnNode f&&f.name.equals("bn")&&ore instanceof FieldInsnNode o&&o.owner.equals("mod_Block")&&Set.of("blueoreBlock","redoreBlock","greenoreBlock","purpleoreBlock","yelloworeBlock").contains(o.name)){
      m.instructions.set(size,new InsnNode(Opcodes.ICONST_3));count++;
    }
   }
   if(count!=5)throw new IllegalStateException("Jedi original ore vein count "+count);
   ClassWriter w=new ClassWriter(0);c.accept(w);return w.toByteArray();
  }catch(Exception e){throw new IllegalStateException("Jedi source ore generation",e);}
 }
 private static AbstractInsnNode prev(AbstractInsnNode i){do{i=i.getPrevious();}while(i!=null&&i.getOpcode()<0);return i;}
}
