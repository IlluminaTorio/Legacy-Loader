package com.legacybridge;

import java.security.MessageDigest;
import java.util.HexFormat;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;




public final class LegacyMultiuseDoorHeightCompat {
 private static final String FULL="MUDoorB",PANEL="MUDoorIB";
 public static byte[] remapOriginal(byte[] b){
  ClassReader r=new ClassReader(b);String name=r.getClassName();
  boolean full=FULL.equals(name);if(!full&&!PANEL.equals(name))return b;
  try{
   String expect=full?"e010633ba8940a099c31d5597cd642cfc754f5f724e1f1a1adb239928055aeb4":"13333f2d7290bed445afdaadf82ea95aa83ffedc0f489a2d1f5d533fc0902bde";
   if(!expect.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b))))return b;
   var n=new ClassNode();r.accept(n,0);int count=0;
   for(var m:n.methods)if(m.name.equals("a")&&m.desc.equals(full?"(Lfd;III)Z":"(Liz;Lgs;Lfd;IIII)Z"))
    for(var i:m.instructions.toArray())if(i instanceof IntInsnNode c&&c.getOpcode()==Opcodes.BIPUSH&&c.operand==127&&i.getNext() instanceof JumpInsnNode j&&j.getOpcode()==(full?Opcodes.IF_ICMPLT:Opcodes.IF_ICMPNE)){
     InsnList p=new InsnList();p.add(new VarInsnNode(Opcodes.ALOAD,full?1:3));
     p.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL,"fd","getHeightBlocks","()I",false));
     p.add(new InsnNode(Opcodes.ICONST_1));p.add(new InsnNode(Opcodes.ISUB));
     m.instructions.insertBefore(i,p);m.instructions.remove(i);count++;
    }
   if(count!=1)throw new IllegalStateException("unexpected exact source height checks "+count);
   var cw=new ClassWriter(0);n.accept(cw);Logger.info("[MultiuseDoors] exact source world height "+name);return cw.toByteArray();
  }catch(Exception e){Logger.warn("[MultiuseDoors] exact height patch rejected: "+e);return b;}
 }
}
