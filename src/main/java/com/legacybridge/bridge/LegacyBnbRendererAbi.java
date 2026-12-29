package com.legacybridge.bridge;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;




public final class LegacyBnbRendererAbi{
 private static final String BOAT="paulevs/bnb/entity/renderer/ObsidianBoatRenderer", SPIDER="paulevs/bnb/entity/renderer/NetherSpiderRenderer";
 private static final String E="net/minecraft/core/entity/Entity",B="net/minecraft/core/entity/vehicle/EntityBoat",M="net/minecraft/core/entity/Mob",S="net/minecraft/core/entity/monster/MobSpider";
 private static String t(String n){return "L"+n+";";}
 private LegacyBnbRendererAbi(){}
 public static byte[] transform(byte[] raw){
  ClassReader reader=new ClassReader(raw);String owner=reader.getClassName();if(!owner.equals(BOAT)&&!owner.equals(SPIDER))return raw;
  var c=new ClassNode();reader.accept(c,0);
  if(owner.equals(BOAT)){
   String typed="("+t(B)+"DDDFF)V",entry="("+t(E)+"DDDFF)V";
   if(c.methods.stream().noneMatch(m->m.name.equals("func_157_a")&&m.desc.equals(typed))||c.methods.stream().anyMatch(m->m.name.equals("doRender")&&m.desc.equals(entry)))throw new IllegalStateException("Unexpected original BNB boat renderer ABI");
   var m=new MethodNode(Opcodes.ACC_PUBLIC|Opcodes.ACC_SYNTHETIC,"doRender",entry,null,null);
   m.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));m.instructions.add(new VarInsnNode(Opcodes.ALOAD,1));m.instructions.add(new TypeInsnNode(Opcodes.CHECKCAST,B));
   for(int i=2;i<=6;i+=2)m.instructions.add(new VarInsnNode(Opcodes.DLOAD,i));
   m.instructions.add(new VarInsnNode(Opcodes.FLOAD,8));m.instructions.add(new VarInsnNode(Opcodes.FLOAD,9));
   m.instructions.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL,owner,"func_157_a",typed,false));m.instructions.add(new InsnNode(Opcodes.RETURN));c.methods.add(m);
  }else{
   String typed="("+t(S)+"IF)Z",entry="("+t(M)+"IF)Z";
   if(c.methods.stream().noneMatch(m->m.name.equals("setSpiderEyeBrightness")&&m.desc.equals(typed))||c.methods.stream().anyMatch(m->m.name.equals("shouldRenderPass")&&m.desc.equals(entry)))throw new IllegalStateException("Unexpected original BNB spider renderer ABI");
   var m=new MethodNode(Opcodes.ACC_PROTECTED|Opcodes.ACC_SYNTHETIC,"shouldRenderPass",entry,null,null);
   m.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));m.instructions.add(new VarInsnNode(Opcodes.ALOAD,1));m.instructions.add(new TypeInsnNode(Opcodes.CHECKCAST,S));m.instructions.add(new VarInsnNode(Opcodes.ILOAD,2));m.instructions.add(new VarInsnNode(Opcodes.FLOAD,3));m.instructions.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL,owner,"setSpiderEyeBrightness",typed,false));m.instructions.add(new InsnNode(Opcodes.IRETURN));c.methods.add(m);


   var death=new MethodNode(Opcodes.ACC_PROTECTED|Opcodes.ACC_SYNTHETIC,"getDeathMaxRotation","("+t(M)+")F",null,null);
   death.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));death.instructions.add(new VarInsnNode(Opcodes.ALOAD,1));death.instructions.add(new TypeInsnNode(Opcodes.CHECKCAST,S));death.instructions.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL,"net/minecraft/src/RenderSpider","setSpiderDeathMaxRotation","("+t(S)+")F",false));death.instructions.add(new InsnNode(Opcodes.FRETURN));c.methods.add(death);
  }
  var out=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(out);return out.toByteArray();
 }
}
