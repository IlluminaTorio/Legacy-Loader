package com.legacybridge;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;


public final class NetherCraftRemap {
 private static final class TextureSlot {}
 private static final java.util.Set<String> MOBS=java.util.Set.of("EntityImp","EntityImpOrange","EntityImpRed","EntityNetherSpider","EntityBlackZombie","EntityTribal","EntityTribalTrainee","EntityTribalArcher","EntityArcherPigZombie","EntityNetherSlime","EntityTribalMobs");
 private static final java.util.Map<String,String> HASHES=java.util.Map.ofEntries(java.util.Map.entry("EntityImp","8eb76dd0bb77738b4db49e6615a9b43b7227568e080c5d9de1945a44204979f6"),java.util.Map.entry("EntityImpOrange","be1e77bf7ddcbfc205415dfd165b741b0494f0a926d52296aa26f4db57c539c9"),java.util.Map.entry("EntityImpRed","2e5e7cf01673a59b5b76fbe256ec7de762b95adcd401f76ba50aeb4f3f3cd3d2"),java.util.Map.entry("EntityNetherSpider","67a626b28e73657ae0e5021f9d03f9269edab7c5a0d3661d4dc43276ef846c99"),java.util.Map.entry("EntityBlackZombie","b87f03abe8106f30e4bc35080f507d005891e46d68f6f3d203d69bb44e1b226a"),java.util.Map.entry("EntityTribal","30488da1e4467f6a5c88e4397d6ea22dcb9f664848ec166bf866b12d06a072ad"),java.util.Map.entry("EntityTribalTrainee","d5c04affd57eed0833146bb32e265c8b57ce7f72d308a81b42fb14e1cd41cea9"),java.util.Map.entry("EntityTribalArcher","e71e74bb38c42d23cdd49bf94b77c8fac99dcac2bac70137dbf8ed99e85dfbe2"),java.util.Map.entry("EntityArcherPigZombie","5433e2c4543cfae96f5be4da657756833595bf2d24873889ef803d63530f821d"),java.util.Map.entry("EntityNetherSlime","9feb9e4f7efbc17845f93c2694dcb0bd890e9a6b7599df53446fe193518c814c"),java.util.Map.entry("EntityTribalMobs","ea8c433f05e152ccc6992ec67aaf8da20c1c30e8265a3e7e23314a41a23b2882"));
 private static final java.util.Map<String,String> FORGE_HASHES=java.util.Map.ofEntries(java.util.Map.entry("EntityImp","2a3952e4823c9c4852ebed62ffb7a41b9ca0f0192fa81f0bec861c50e2a59d83"),java.util.Map.entry("EntityImpOrange","2afee860da5887753f0106ff777704e89bd5ae90566000cc0c1f52e3d490cfe4"),java.util.Map.entry("EntityImpRed","c66ca90c140258b2745d1a2d062751a8e82b39d59c47dc2c210b1f1a7fa723bf"),java.util.Map.entry("EntityNetherSpider","7d489f342c505cc5af51c7d1ccb3e57818480d4533561df0270d25bc195d6815"),java.util.Map.entry("EntityBlackZombie","0a10474f5fcc506f04f77b0c8a8cb1ccc02ec1253a8d50122ca727d36987fd80"),java.util.Map.entry("EntityTribal","1183d0c20ea062a9e17e1915eab29236a15090dc87e4218970fa546532c6e964"),java.util.Map.entry("EntityTribalTrainee","e4decc290762c63d30a33ca3e2ec57d0a5e19a74a566bb750137e658784eb58b"),java.util.Map.entry("EntityTribalArcher","10cc925435c9080a3fe490cd7607807f0cee0dd9390f81311357e735717d0ad4"),java.util.Map.entry("EntityArcherPigZombie","18fbcf7be210ad5f9978325eaaffeb9522cff2799818c2b1b7fb8e93d7a696b1"),java.util.Map.entry("EntityNetherSlime","4fd5b8e1bd186fe0a4752fd7d71c0d7b7ae880d325a8c62c144962827b00ae28"),java.util.Map.entry("EntityTribalMobs","50b91e82ac686119418717c4e2b2c327ff19a48b087af9f5e7edb98ca64dd4ce"));
 private static final ThreadLocal<String> ACTIVE=new ThreadLocal<>();
 public static void setTexture(net.minecraft.core.entity.Entity mob,String path){
  if(!(mob instanceof LegacyEntityState state))return;
  if(path==null||path.isBlank()){state.lb$setLegacyAttachment(TextureSlot.class,null);return;}
  if(!path.startsWith("/"))path="/"+path;
  if(!path.contains("..")&&!path.contains(":")&&!path.contains("\\"))state.lb$setLegacyAttachment(TextureSlot.class,path);
 }
 public static void traceRemoval(net.minecraft.core.entity.Entity e){if(Boolean.getBoolean("legacybridge.nethercraft.probe"))new Exception("NETHER_SLIME_REMOVE "+e.x+","+e.y+","+e.z).printStackTrace();}
 public static String selectTexture(String fallback,net.minecraft.core.entity.Mob mob){


  if(mob instanceof LegacyEntityState state&&state.lb$legacyAttachment(TextureSlot.class) instanceof String path)return path;
  return fallback;
 }

 private static final class MaxHealthSlot {}
 public static void writeHealth(net.minecraft.core.entity.Mob mob,int hp){
  if(hp>0&&mob instanceof LegacyEntityState state){
   Object previous=state.lb$legacyAttachment(MaxHealthSlot.class);
   if(!(previous instanceof Integer old)||hp>old){

    synchronized(MaxHealthSlot.class){
     Object current=state.lb$legacyAttachment(MaxHealthSlot.class);
     if(!(current instanceof Integer cap)||hp>cap)state.lb$setLegacyAttachment(MaxHealthSlot.class,hp);
    }
   }
  }
  mob.setHealthRaw(hp);
 }


 public static void setVisualCap(net.minecraft.core.entity.Mob mob,int cap){
  if(mob.world!=null&&mob.world.isClientSide&&cap>0&&mob instanceof LegacyEntityState state){
   state.lb$setLegacyAttachment(MaxHealthSlot.class,cap);
   if(mob.getHealth()>cap)mob.setHealthRaw(cap);
  }
 }
 public static int readHealth(net.minecraft.core.entity.Mob mob){return mob.getHealth();}
 public static int maxHealth(net.minecraft.core.entity.Mob mob){
  if(mob instanceof LegacyEntityState state&&state.lb$legacyAttachment(MaxHealthSlot.class) instanceof Integer cap)return cap;
  return 10;
 }
 public static byte[] original(byte[] bytes){
  ClassReader r=new ClassReader(bytes);ACTIVE.remove();
  String expected=HASHES.get(r.getClassName());if(expected==null)return bytes;
  try {String sha=java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(bytes));if(!expected.equals(sha)&&!sha.equals(FORGE_HASHES.get(r.getClassName())))return bytes;}catch(java.security.NoSuchAlgorithmException e){return bytes;}
  ACTIVE.set(r.getClassName());
  ClassNode c=new ClassNode();r.accept(c,0);
  int patched=0;
  for(MethodNode m:c.methods)for(AbstractInsnNode i:m.instructions.toArray())if(i instanceof FieldInsnNode f&&f.name.equals("Y")&&f.desc.equals("I")&&MOBS.contains(f.owner)){
   if(f.getOpcode()==Opcodes.PUTFIELD)m.instructions.set(i,new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/NetherCraftRemap","writeHealth","(Lnet/minecraft/core/entity/Mob;I)V",false));
   else if(f.getOpcode()==Opcodes.GETFIELD)m.instructions.set(i,new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/NetherCraftRemap","readHealth","(Lnet/minecraft/core/entity/Mob;)I",false));
   else continue;patched++;
  }
  if(patched==0)return bytes;
  ClassWriter cw=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(cw);return cw.toByteArray();
 }
 private static final String OLD="net/minecraft/src/DataWatcher", NATIVE="net/minecraft/core/world/data/SynchedEntityData";
 public static byte[] mapped(byte[] bytes){
  ClassReader r=new ClassReader(bytes);
  String active=ACTIVE.get();ACTIVE.remove();if(!r.getClassName().equals(active))return bytes;
  ClassNode c=new ClassNode();r.accept(c,0);
  int patched=0;
  for(MethodNode m:c.methods)for(AbstractInsnNode i:m.instructions.toArray()){
   if(i instanceof LdcInsnNode constant && constant.cst instanceof String path && path.startsWith("/mob/") && i.getNext()!=null && i.getNext().getOpcode()==Opcodes.POP2){
    m.instructions.set(i.getNext(),new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/NetherCraftRemap","setTexture","(Lnet/minecraft/core/entity/Entity;Ljava/lang/String;)V",false));patched++;
   }else if("EntityNetherSlime".equals(c.name)&&i instanceof MethodInsnNode getter&&getter.getOpcode()==Opcodes.INVOKESTATIC&&getter.owner.equals("com/legacybridge/bridge/LegacyEntityBridge")&&getter.name.equals("legacyDataWatcher")&&getter.desc.equals("(Lnet/minecraft/core/entity/Entity;)L"+OLD+";")){
    m.instructions.set(i,new MethodInsnNode(Opcodes.INVOKEVIRTUAL,"net/minecraft/core/entity/Entity","getEntityData","()L"+NATIVE+";",false));patched++;
   }else if("EntityNetherSlime".equals(c.name)&&i instanceof FieldInsnNode f&&f.getOpcode()==Opcodes.GETFIELD&&f.name.equals("dataWatcher")&&f.desc.equals("L"+OLD+";")){
    m.instructions.set(i,new MethodInsnNode(Opcodes.INVOKEVIRTUAL,"net/minecraft/core/entity/Entity","getEntityData","()L"+NATIVE+";",false));patched++;
   }else if(i instanceof MethodInsnNode worldCall && worldCall.owner.equals("net/minecraft/core/world/World")){
    if(worldCall.name.equals("getSavedLightValue")&&worldCall.desc.equals("(Lnet/minecraft/src/EnumSkyBlock;III)I")){
      m.instructions.set(i,new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/bridge/LegacyWorldBridge","getSavedLightValue","(Lnet/minecraft/core/world/World;Lnet/minecraft/src/EnumSkyBlock;III)I",false));patched++;
    }else if(worldCall.name.equals("getLightBrightness")&&worldCall.desc.equals("(III)F")){
      m.instructions.set(i,new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/bridge/LegacyWorldBridge","getLightBrightness","(Lnet/minecraft/core/world/World;III)F",false));patched++;
    }else if((worldCall.name.equals("checkIfAABBIsClear")||worldCall.name.equals("getIsAnyLiquid"))&&worldCall.desc.equals("(Lorg/joml/primitives/AABBd;)Z")){
      worldCall.desc="(Lorg/joml/primitives/AABBdc;)Z";patched++;
    }
   }else if("EntityNetherSlime".equals(c.name)&&i instanceof MethodInsnNode call&&call.owner.equals(OLD)){
    if(call.name.equals("addObject")){
     m.instructions.set(i,new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyFossilCompat","defineWatcher","(L"+NATIVE+";ILjava/lang/Object;)V",false));
    }else if(call.name.equals("getWatchableObjectByte")){call.owner=NATIVE;call.name="getByte";}
    else if(call.name.equals("updateObject")){call.owner=NATIVE;call.name="set";}
    else throw new IllegalStateException("Unknown slime watcher "+call.name);
   }
  }
  if(c.name.equals("EntityNetherSlime"))for(MethodNode m:c.methods)if(m.name.equals("remove")&&m.desc.equals("()V")){
    InsnList pre=new InsnList();pre.add(new VarInsnNode(Opcodes.ALOAD,0));pre.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/NetherCraftRemap","traceRemoval","(Lnet/minecraft/core/entity/Entity;)V",false));m.instructions.insert(pre);
  }
  boolean hasMax=c.methods.stream().anyMatch(m->m.name.equals("getMaxHealth")&&m.desc.equals("()I"));
  if(!hasMax){
   MethodNode max=new MethodNode(Opcodes.ACC_PUBLIC,"getMaxHealth","()I",null,null);
   max.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));
   max.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/NetherCraftRemap","maxHealth","(Lnet/minecraft/core/entity/Mob;)I",false));
   max.instructions.add(new InsnNode(Opcodes.IRETURN));c.methods.add(max);patched++;
  }
  if(patched==0)return bytes;
  ClassWriter cw=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(cw);return cw.toByteArray();
 }
}
