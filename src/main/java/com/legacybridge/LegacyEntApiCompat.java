package com.legacybridge;
import org.objectweb.asm.*;
import org.objectweb.asm.commons.*;
import org.objectweb.asm.tree.*;
import java.util.*;
import java.security.MessageDigest;
import net.minecraft.core.entity.*;
import net.minecraft.core.world.World;
import com.mojang.nbt.tags.CompoundTag;
                                                                             
                                                                             
public final class LegacyEntApiCompat{
 private static final Set<String> HASHES=Set.of(
 "7a98509a4a040c7317be238b8a036bf79f76999cb7e999057f0a720970c1f5ed","9c81995dff8237541525ab6280dd0dfe08a42178ef19f1a80c4c3c7463abc68f",
 "5b5e855e6284c0c870d0c961ab274701c86bc6203740a8900787eaa73f1fbcb3","688ae834b17aec7e9b9a74e6f235a5ae1ca825019326069c31992b7d90fbaea6",
 "1d82a3d141a7dcfc49491754c13432a65dd5c29648c29b8f82dcd5723f27f344","c4d7661a4289b1c264a849885163bb7e30e629f3b805d10600cbe3446ce04562",
 "0083f8110ac40141fce1bac68b1a1d90991e88136d7204c60565d506b4d306e0","e0fe87b3b1fe452f371d5bbf0c3f6cda74a22fd01022fbb2c103830e561f3508");
 public static boolean matches(byte[] b){try{return HASHES.contains(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b)));}catch(Exception e){return false;}}
 public static byte[] remapMapped(byte[] b){
  ClassReader r=new ClassReader(b);ClassWriter w=new ClassWriter(0);
  r.accept(new ClassRemapper(w,new Remapper(){
   @Override public String map(String n){return n.equals("net/minecraft/src/EntityCreature")||n.equals("EntityHooks")?"net/minecraft/core/entity/MobPathfinder":n;}
  }),0);
  ClassNode c=new ClassNode();new ClassReader(w.toByteArray()).accept(c,0);
  for(MethodNode m:c.methods){
   if(c.name.equals("mod_AITools")&&m.name.equals("isPet"))for(AbstractInsnNode i:m.instructions.toArray())if(i instanceof MethodInsnNode x&&x.owner.equals("java/lang/Class")&&x.name.equals("getDeclaredField"))x.name="getField";
   if(c.name.equals("mod_AITools")&&m.name.equals("getTargetField")&&m.desc.equals("(Lnet/minecraft/core/entity/Entity;)Ljava/lang/reflect/Field;")){
    m.instructions.clear();m.tryCatchBlocks.clear();m.localVariables=null;
    m.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));m.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyEntApiCompat","targetField",m.desc,false));m.instructions.add(new InsnNode(Opcodes.ARETURN));
   }
                                                                          
                                                                            
                                                                             
   if(c.name.equals("mod_PathingActivated")&&m.name.equals("doMobList"))for(AbstractInsnNode i:m.instructions.toArray())if(i instanceof MethodInsnNode x&&x.owner.equals("net/minecraft/src/ModLoader")&&x.name.equals("getPrivateValue")&&x.desc.equals("(Ljava/lang/Class;Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/Object;")){
    x.owner="com/legacybridge/LegacyEntApiCompat";x.name="legacyEntityNameMap";
   }
   if(c.name.equals("mod_PathingActivated")&&m.name.equals("doMobList"))for(AbstractInsnNode i:m.instructions.toArray())if(i instanceof MethodInsnNode x&&x.owner.equals("java/lang/Class")&&x.name.equals("isAssignableFrom")&&x.desc.equals("(Ljava/lang/Class;)Z")){
    x.setOpcode(Opcodes.INVOKESTATIC);x.owner="com/legacybridge/LegacyEntApiCompat";x.name="isHostileClass";x.desc="(Ljava/lang/Class;Ljava/lang/Class;)Z";x.itf=false;
   }
   if(c.name.equals("EntFetcher")&&m.name.equals("<init>")&&m.desc.equals("(Lnet/minecraft/core/world/World;Lnet/minecraft/core/entity/Mob;I)V"))for(AbstractInsnNode i:m.instructions.toArray())if(i instanceof FieldInsnNode x&&x.getOpcode()==Opcodes.GETFIELD&&x.name.equals("bbHeight")&&x.desc.equals("F")){
    m.instructions.set(x,new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyEntApiCompat","rodEyeCorrection","(Lnet/minecraft/core/entity/Mob;)F",false));
   }
   if(c.name.equals("mod_PathingActivated"))for(AbstractInsnNode i:m.instructions.toArray())if(i instanceof MethodInsnNode x&&x.getOpcode()==Opcodes.INVOKESTATIC&&x.owner.equals("net/minecraft/core/entity/MobPathfinder")&&x.name.equals("notMoving")&&x.desc.equals("(Lnet/minecraft/core/entity/Mob;F)Z")){
    x.owner="com/legacybridge/LegacyNightmareCompat";x.desc="(Lnet/minecraft/core/entity/Entity;F)Z";
   }
                                                                           
                                                                          
                                                                         
   if(c.name.equals("EntFetcher")&&m.name.equals("tick")&&m.desc.equals("()V")&&c.methods.stream().anyMatch(h->h.name.equals("tick$lbdup0")&&h.desc.equals("()V"))){
    for(AbstractInsnNode i:m.instructions.toArray())if(i instanceof MethodInsnNode x&&x.getOpcode()==Opcodes.INVOKEVIRTUAL&&x.owner.equals("EntFetcher")&&x.name.equals("tick")&&x.desc.equals("()V"))x.name="tick$lbdup0";
   }
   if(c.name.equals("EntFetcher")&&m.name.equals("getEntityLivingSpeedField"))for(AbstractInsnNode i:m.instructions.toArray())if(i instanceof LdcInsnNode x&&"aq".equals(x.cst))x.cst="moveSpeed";
   for(AbstractInsnNode i:m.instructions.toArray())if(i instanceof MethodInsnNode x&&x.owner.equals("mod_AITools")&&x.name.equals("notMoving")&&x.desc.equals("(Lnet/minecraft/core/entity/MobPathfinder;F)Z")){
    x.owner="com/legacybridge/LegacyNightmareCompat";x.desc="(Lnet/minecraft/core/entity/Entity;F)Z";
   }
  }
  ClassWriter out=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(out);return out.toByteArray();
 }
 public static boolean isHostileClass(Class<?> originalMarker,Class<?> actual){
  return actual!=null&&(originalMarker.isAssignableFrom(actual)||net.minecraft.core.entity.monster.Enemy.class.isAssignableFrom(actual));
 }
 public static float rodEyeCorrection(Mob mob){return 1.62F-mob.getHeadHeight();}
 public static Object legacyEntityNameMap(Class<?> unused,Object receiver,String field){
  Map<String,Class<?>> result=new LinkedHashMap<>();
  result.putAll(net.minecraft.core.entity.EntityDispatcher.Legacy.keyToClassMap);
  for(var e:net.minecraft.core.entity.EntityDispatcher.getInstance().classToEntryMap.entrySet())
   if(e.getKey()!=null&&e.getValue()!=null&&!result.containsValue(e.getKey()))
    result.put(e.getValue().namespaceID.toString(),e.getKey());
  for(var e:LegacyEntityRegistry.entities())if(e.entityClass!=null&&e.name!=null&&!e.failed)result.put(e.name,e.entityClass);
  return new HashMap<>(result);
 }
 public static java.lang.reflect.Field targetField(Entity e){
  if(e==null)return null;
  for(Class<?> c=e.getClass();c!=null;c=c.getSuperclass())for(String name:new String[]{"target","targetedEntity","currentTarget"})try{var f=c.getDeclaredField(name);f.setAccessible(true);return f;}catch(NoSuchFieldException ignored){}
  return null;
 }
 private static volatile Class<?> api;private static boolean resolved;
 private static final Set<String> warned=new HashSet<>();
 private static final Map<String,java.lang.reflect.Method> methods=new HashMap<>();
 public static boolean active(){
  if(api!=null)return true;
  if(resolved)return false;
  var cl=LegacyClassLoader.sharedOrNull();if(cl==null)return false;
  if(BridgeRuntime.ownerOfClass("EntAPI")==null){resolved=true;return false;}
  try{api=Class.forName("EntAPI",false,cl);resolved=true;return true;}catch(ClassNotFoundException e){resolved=true;return false;}
 }
 public static Object hook(String name,Class<?>[] sig,Object... args){
  if(!active())return null;
  try{var m=methods.get(name);if(m==null){m=api.getMethod("RunHooks_"+name,sig);methods.put(name,m);}return m.invoke(null,args);}
  catch(ReflectiveOperationException|LinkageError bad){if(warned.add(name)){Logger.warn("[EntAPI] original hook "+name+": "+bad.getCause());bad.printStackTrace();}return null;}
 }
 public static net.minecraft.src.PathEntity path(MobPathfinder m){
  try{var f=MobPathfinder.class.getDeclaredField("pathToEntity");f.setAccessible(true);var p=(net.minecraft.core.world.pathfinder.Path)f.get(m);return p==null?null:new net.minecraft.src.PathEntity(p);}
  catch(ReflectiveOperationException e){throw new IllegalStateException(e);}
 }
}
