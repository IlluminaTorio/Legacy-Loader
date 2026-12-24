package com.legacybridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.util.ArrayList;
import java.security.MessageDigest;
import java.util.HexFormat;

                                                                             
public final class LegacyRegenOresCompat {
 private LegacyRegenOresCompat(){}
 public static boolean normalDrop(Class<?> c){
  if(!c.getName().equals("BlockOreRegen")&&!c.getName().equals("BlockOreRegenR"))return false;
  LegacyModContainer owner=BridgeRuntime.ownerOfClass(c.getName());
  return owner!=null&&"regenores".equals(owner.id);
 }
 public static byte[] remapOriginal(byte[] b){
  ClassReader r=new ClassReader(b);if(!r.getClassName().equals("mod_RegenOres"))return b;
  try{
   if(!HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b)).equals("9d994d28d71d16db0cb3cf57f6bb80b7688812365a353f8f74f262bac9542de2"))return b;
   ClassNode n=new ClassNode();r.accept(n,0);ArrayList<MethodInsnNode> sites=new ArrayList<>();
   for(MethodNode m:n.methods)for(AbstractInsnNode i:m.instructions.toArray())if(i instanceof MethodInsnNode v&&v.getOpcode()==Opcodes.INVOKESPECIAL&&v.owner.equals("gm")&&v.name.equals("<init>")&&v.desc.equals("(I)V")){
     AbstractInsnNode d=i.getPrevious();while(d!=null&&d.getOpcode()<0)d=d.getPrevious();
     if(d instanceof FieldInsnNode f&&f.getOpcode()==Opcodes.GETSTATIC&&f.owner.equals("mod_RegenOres")&&(f.name.equals("ironNuggetID")||f.name.equals("goldNuggetID")))sites.add(v);
   }
   if(sites.size()!=2){Logger.warn("[RegenOres] unexpected nugget constructor count "+sites.size());return b;}
   for(MethodNode m:n.methods)for(AbstractInsnNode i:m.instructions.toArray())if(sites.contains(i)){
    InsnList add=new InsnList();add.add(new IntInsnNode(Opcodes.SIPUSH,256));add.add(new InsnNode(Opcodes.IADD));m.instructions.insertBefore(i,add);
   }
   ClassWriter w=new ClassWriter(ClassWriter.COMPUTE_MAXS);n.accept(w);
   Logger.info("[RegenOres] restored original +256 nugget IDs");return w.toByteArray();
  }catch(Exception e){Logger.warn("[RegenOres] exact ID patch rejected "+e);return b;}
 }
}
