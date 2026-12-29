package com.legacybridge.bridge;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;





public final class LegacyStationTemplateProperties{
 private static final String P="net/modificationstation/stationapi/api/template/block/";
 private static final String DESC="(Lnet/modificationstation/stationapi/api/state/StateManager$Builder;)V";
 private LegacyStationTemplateProperties(){}
 public static byte[] transform(byte[] bytes){
  ClassNode n=new ClassNode();new ClassReader(bytes).accept(n,0);
  if(!n.name.startsWith(P)||!n.interfaces.contains(P+"BlockTemplate")||
   !("net/minecraft/src/Block".equals(n.superName)||"net/minecraft/src/BlockContainer".equals(n.superName)))return bytes;
  for(MethodNode m:n.methods)if(m.name.equals("appendProperties")&&m.desc.equals(DESC))return bytes;
  MethodNode base=new MethodNode(Opcodes.ACC_PUBLIC,"appendProperties",DESC,null,null);
  base.instructions.add(new InsnNode(Opcodes.RETURN));n.methods.add(base);
  ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);n.accept(writer);return writer.toByteArray();
 }
}
