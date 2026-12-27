package com.legacybridge;

import java.security.MessageDigest;
import java.util.HexFormat;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;





public final class LegacyEasyHarvestCompat {
 private static final String HASH="8de44002079d83ec8c76e8c88916776575c1a504d17093a01665f4fc3cc3d020";
 public static byte[] remapOriginal(byte[] b){
  ClassReader r=new ClassReader(b);if(!"mod_EasyHarvest".equals(r.getClassName()))return b;
  try{
   if(!HASH.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b))))return b;
   ClassNode n=new ClassNode();r.accept(n,0);int count=0;
   for(var m:n.methods)if(m.name.equals("OnTickInGame")&&m.desc.equals("(Lnet/minecraft/client/Minecraft;)Z")){
    for(var i:m.instructions.toArray())if(i instanceof FieldInsnNode f&&f.getOpcode()==Opcodes.GETSTATIC&&f.owner.equals("gm")&&f.name.equals("R")&&f.desc.equals("Lgm;")
       &&i.getPrevious() instanceof MethodInsnNode query&&query.owner.equals("uu")&&query.name.equals("a")&&query.desc.equals("(ILjava/util/Random;)I")
       &&i.getNext() instanceof FieldInsnNode wheat&&wheat.owner.equals("gm")&&wheat.name.equals("bf")
       &&wheat.getNext() instanceof JumpInsnNode done&&done.getOpcode()==Opcodes.IF_ICMPEQ){
     AbstractInsnNode start=query;
     while(start!=null&&!(start instanceof FieldInsnNode blocks&&blocks.getOpcode()==Opcodes.GETSTATIC&&blocks.owner.equals("uu")&&blocks.name.equals("m")&&blocks.desc.equals("[Luu;")))start=start.getPrevious();
     if(start==null||!(start.getPrevious() instanceof JumpInsnNode branch)||branch.getOpcode()!=Opcodes.IF_ICMPNE)throw new IllegalStateException("unexpected wheat branch");
     InsnList maturity=new InsnList();maturity.add(new VarInsnNode(Opcodes.ILOAD,6));maturity.add(new IntInsnNode(Opcodes.BIPUSH,7));m.instructions.insertBefore(start,maturity);
     for(AbstractInsnNode p=start;p!=done;){AbstractInsnNode next=p.getNext();m.instructions.remove(p);p=next;}count++;
    }
   }
   if(count!=1)throw new IllegalStateException("unexpected wheat site count "+count);
   ClassWriter out=new ClassWriter(0);n.accept(out);Logger.info("[EasyHarvest] exact wheat maturity query uses native BTA crop stage");return out.toByteArray();
  }catch(Exception e){Logger.warn("[EasyHarvest] exact source adaptation rejected: "+e);return b;}
 }
}
