package com.legacybridge;

import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Map;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;





public final class LegacyRareMinerCompat {
 private static final Map<String,String> HASHES=Map.of("EntityHenry","d368c1224d90c654c8844eed3eafbf6726cc8a47015db4d6507bd82141b1f8fd","EntityTechdude","e2acf7956f73b9bb163b856213f5043ffa8417e865e31358545644eb5e44324e");
 public static boolean matches(byte[] raw){try{var r=new ClassReader(raw);var h=HASHES.get(r.getClassName());return h!=null&&h.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(raw)));}catch(Exception e){return false;}}
 public static byte[] remapMapped(byte[] bytes){
  var r=new ClassReader(bytes);var c=new ClassNode();r.accept(c,0);
  String hook="net/minecraft/src/hook/EntityLivingHook", nativeMob="net/minecraft/core/entity/Mob", nbt="(Lcom/mojang/nbt/tags/CompoundTag;)V";
  if(!HASHES.containsKey(c.name)||!hook.equals(c.superName)||c.methods.stream().anyMatch(m->m.name.equals("getMaxHealth")&&m.desc.equals("()I")))return bytes;
  int read=0,write=0,health=0;
  for(var m:c.methods)for(var i:m.instructions.toArray())if(i instanceof MethodInsnNode call){
   if(m.name.equals("<init>")&&call.getOpcode()==Opcodes.INVOKESTATIC&&call.owner.equals("com/legacybridge/bridge/LegacyEntityBridge")&&call.name.equals("legacyMobHealth")&&call.desc.equals("(Lnet/minecraft/core/entity/Mob;I)V")&&i.getPrevious() instanceof IntInsnNode v&&v.operand==25)health++;
   if(m.desc.equals(nbt)&&call.getOpcode()==Opcodes.INVOKESPECIAL&&call.owner.equals(nativeMob)&&call.desc.equals(nbt)){
    if(m.name.equals("readAdditionalSaveData")&&call.name.equals(m.name)){call.owner=hook;call.name="lb$readNativeMobData";read++;}
    if(m.name.equals("addAdditionalSaveData")&&call.name.equals(m.name)){call.owner=hook;call.name="lb$writeNativeMobData";write++;}
   }
  }
  if(read!=1||write!=1||health!=1)return bytes;
  var m=new MethodNode(Opcodes.ACC_PUBLIC,"getMaxHealth","()I",null,null);m.instructions.add(new IntInsnNode(Opcodes.BIPUSH,25));m.instructions.add(new InsnNode(Opcodes.IRETURN));m.maxStack=1;m.maxLocals=1;c.methods.add(m);
  var out=new ClassWriter(r,0);c.accept(out);Logger.info("[RareMiner] exact source 25 health and native Mob super NBT dispatch "+c.name);return out.toByteArray();
 }
}
