package com.legacybridge;

import java.security.MessageDigest;
import java.util.HexFormat;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;



public final class LegacyBuildCraftTankHeightCompat{
 private static final String TANK="buildcraft/factory/TileTank";
 public static byte[] remapOriginal(byte[] b){
  ClassReader r=new ClassReader(b);if(!TANK.equals(r.getClassName()))return b;
  try{
   if(!"b166bb86e0aa728fb0d6b9174d4b66b5709d3d3ec7b4ee82952d32c85221354c".equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b))))return b;
   var n=new ClassNode();r.accept(n,0);int count=0;
   for(var m:n.methods)if(m.name.equals("empty")&&m.desc.equals("(IZ)I"))
    for(var i:m.instructions.toArray())if(i instanceof IntInsnNode p&&p.getOpcode()==Opcodes.SIPUSH&&p.operand==128&&i.getNext() instanceof JumpInsnNode j&&j.getOpcode()==Opcodes.IF_ICMPGT){
     InsnList bound=new InsnList();bound.add(new VarInsnNode(Opcodes.ALOAD,0));bound.add(new FieldInsnNode(Opcodes.GETFIELD,TANK,"d","Lfd;"));
     bound.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL,"fd","getHeightBlocks","()I",false));
     bound.add(new InsnNode(Opcodes.ICONST_1));bound.add(new InsnNode(Opcodes.ISUB));
     m.instructions.insertBefore(i,bound);m.instructions.remove(i);count++;
    }
   if(count!=1)throw new IllegalStateException("unexpected exact tank-height site count "+count);
   ClassWriter out=new ClassWriter(0);n.accept(out);Logger.info("[BuildCraft] exact tank column empty scan respects native world height");return out.toByteArray();
  }catch(Exception e){Logger.warn("[BuildCraft] exact tank-height adaptation rejected: "+e);return b;}
 }
}
