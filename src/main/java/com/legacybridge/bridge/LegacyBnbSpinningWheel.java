package com.legacybridge.bridge;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;





public final class LegacyBnbSpinningWheel {
 private static final String OWNER="paulevs/bnb/block/entity/SpinningWheelBlockEntity", NBT="com/mojang/nbt/tags/CompoundTag";
 private LegacyBnbSpinningWheel(){}
 public static byte[] transform(byte[] raw){
  ClassReader reader=new ClassReader(raw);if(!reader.getClassName().equals(OWNER))return raw;
  var c=new ClassNode();reader.accept(c,0);int count=0;
  for(var m:c.methods)if(m.name.equals("readAdditionalData")&&m.desc.equals("(L"+NBT+";)V")){
   for(var i:m.instructions.toArray())if(i instanceof MethodInsnNode call&&call.owner.equals(NBT)&&call.name.equals("getByte")&&call.desc.equals("(Ljava/lang/String;)B")){
    AbstractInsnNode prev=i.getPrevious();while(prev!=null&&prev.getOpcode()<0)prev=prev.getPrevious();AbstractInsnNode next=i.getNext();while(next!=null&&next.getOpcode()<0)next=next.getNext();
    if(!(prev instanceof LdcInsnNode tag)||!"process".equals(tag.cst)||!(next instanceof FieldInsnNode f)||f.getOpcode()!=Opcodes.PUTFIELD||!f.owner.equals(OWNER)||!f.name.equals("process")||!f.desc.equals("I"))continue;
    InsnList fix=new InsnList();fix.add(new IntInsnNode(Opcodes.SIPUSH,255));fix.add(new InsnNode(Opcodes.IAND));fix.add(new IntInsnNode(Opcodes.SIPUSH,200));fix.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"java/lang/Math","min","(II)I",false));m.instructions.insert(i,fix);count++;
   }
  }
  if(count!=1)throw new IllegalStateException("Unexpected original BNB wheel process NBT contract: "+count);
  var out=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(out);return out.toByteArray();
 }
}
