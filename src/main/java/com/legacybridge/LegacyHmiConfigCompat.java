package com.legacybridge;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.util.HexFormat;
import java.security.MessageDigest;
final class LegacyHmiConfigCompat {
 static byte[] remapOriginal(byte[] b){
  try{
   ClassReader r=new ClassReader(b);
   if(!r.getClassName().equals("hmi/Config")||!HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b)).equals("5c26cf9c87f867858c0dbac20c3a3f340bf348358e872626a1d7db672a5c6daf"))return b;
   ClassNode n=new ClassNode();r.accept(n,0);int count=0;
   for(MethodNode m:n.methods)if(m.name.equals("writeConfig")&&m.desc.equals("()V")){
                                                                         
                                                                           
                                                                              
    LabelNode ready=new LabelNode();InsnList p=new InsnList();
    p.add(new FieldInsnNode(Opcodes.GETSTATIC,"hmi/GuiOverlay","hiddenItems","Ljava/util/ArrayList;"));
    p.add(new JumpInsnNode(Opcodes.IFNONNULL,ready));
    p.add(new FieldInsnNode(Opcodes.GETSTATIC,"hmi/Utils","hiddenItems","Ljava/util/ArrayList;"));
    p.add(new FieldInsnNode(Opcodes.PUTSTATIC,"hmi/GuiOverlay","hiddenItems","Ljava/util/ArrayList;"));
    p.add(ready);p.add(new FrameNode(Opcodes.F_SAME,0,null,0,null));m.instructions.insert(p);count++;
   }
   if(count!=1)throw new IllegalStateException("HMI original config writer count "+count);
   ClassWriter w=new ClassWriter(ClassWriter.COMPUTE_MAXS);n.accept(w);return w.toByteArray();
  }catch(Exception e){throw new IllegalStateException("HMI original config adapter",e);}
 }
}
