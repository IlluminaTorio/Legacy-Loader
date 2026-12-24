package com.legacybridge;
import java.security.MessageDigest;
import java.util.HexFormat;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
                                                                            
                                                                                  
                                                                         
public final class LegacyAppleTreeCompat {
 private LegacyAppleTreeCompat(){}
 public static boolean matches(byte[] bytes){
  try{String n=new ClassReader(bytes).getClassName(),expected=switch(n){
   case "WorldGenAppleTrees" -> "91b7bca0f2c084ab280629c6505207eba772b0bc7219666874a39a384f586604";
   case "mod_AppleTree" -> "6190d5cc1ca8b6349159c623af5ad8291b249e2eba5a47d0ad7d6750b24efb5d";
   case "BlockAppleLeaves" -> "15bea01c50395160032c168b38881d7c00a6cea2206c56c98132eb29f6776722";
   case "BlockAppleWood" -> "919e40672e91a72564580fa12ef9981ed546dd8877f69f2a0d84b1ee766e5411";
   case "BlockAppleBooster" -> "e4f864cdda6e2ab353f81d7f7c60eb54e81d32f952f9952d6be6af5dc5090094";
   default -> "";};return !expected.isEmpty()&&expected.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes)));}catch(Exception e){return false;}
 }
 private static final java.util.IdentityHashMap<Object,Boolean> originals=new java.util.IdentityHashMap<>();
 private static boolean hash(java.util.zip.ZipFile z,String n,String h)throws Exception{var e=z.getEntry(n);if(e==null)return false;try(var in=z.getInputStream(e)){return h.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(in.readAllBytes())));}}
 private static synchronized boolean original(String ns,Object shim,String name,String field,String sha){
  if(!"appletree".equals(ns)||shim==null||!name.equals(shim.getClass().getName()))return false;
  if(originals.containsKey(shim))return true;
  var p=LegacyContentRegistry.blockOf(shim);if(p==null||!p.registered||!ns.equals(p.modId))return false;
  for(var c:LegacyModManager.loaded())if(c.active()&&ns.equals(c.id)&&c.classLoader==shim.getClass().getClassLoader()&&c.entryClasses.contains("mod_AppleTree"))try(var z=new java.util.zip.ZipFile(c.jar)){
   String root=c.classRoot==null?"":c.classRoot;
   if(!hash(z,root+"mod_AppleTree.class","6190d5cc1ca8b6349159c623af5ad8291b249e2eba5a47d0ad7d6750b24efb5d")||!hash(z,root+name+".class",sha))continue;
   if(Class.forName("mod_AppleTree",false,c.classLoader).getField(field).get(null)==shim){originals.put(shim,true);return true;}
  }catch(Exception|LinkageError ignored){}
  return false;
 }
 public static boolean originalSapling(String ns,Object shim){return original(ns,shim,"BlockAppleSapling","AppleSapling","92ae610dbe510b27cc0c0ea5c8a9e52def11c61aa85207fc1051a2d8edbeb691");}
 public static boolean stockArt(String ns,Object shim,int index){
  return index==21&&original(ns,shim,"BlockAppleWood","AppleWood","919e40672e91a72564580fa12ef9981ed546dd8877f69f2a0d84b1ee766e5411")||(index==63||index==79)&&originalSapling(ns,shim);
 }
 public static boolean forestBiome(net.minecraft.src.BiomeGenBase biome){
                                                                         
                                                                        
  return biome!=null&&(biome==net.minecraft.src.BiomeGenBase.forest||biome==net.minecraft.src.BiomeGenBase.rainforest||biome instanceof net.minecraft.src.BiomeGenForest||biome instanceof net.minecraft.src.BiomeGenRainforest);
 }
 public static byte[] remapMapped(byte[] b){
  ClassReader r=new ClassReader(b);ClassNode c=new ClassNode();r.accept(c,0);
  if(c.name.equals("WorldGenAppleTrees")){
   int count=0;for(MethodNode m:c.methods)if(m.name.equals("generate")&&m.desc.equals("(Lnet/minecraft/core/world/World;Ljava/util/Random;III)Z"))for(AbstractInsnNode i:m.instructions.toArray())if(i instanceof IntInsnNode t&&t.getOpcode()==Opcodes.SIPUSH&&t.operand==128){
    InsnList ins=new InsnList();ins.add(new VarInsnNode(Opcodes.ALOAD,1));ins.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL,"net/minecraft/core/world/World","getHeightBlocks","()I",false));m.instructions.insertBefore(t,ins);m.instructions.remove(t);count++;
   }
   if(count!=3)return b;ClassWriter out=new ClassWriter(r,ClassWriter.COMPUTE_MAXS);c.accept(out);return out.toByteArray();
  }
  if(c.name.equals("mod_AppleTree")){
   int count=0;for(MethodNode m:c.methods)if(m.name.equals("GenerateSurface"))for(AbstractInsnNode i:m.instructions.toArray())if(i instanceof TypeInsnNode t&&t.getOpcode()==Opcodes.INSTANCEOF&&(t.desc.equals("net/minecraft/src/BiomeGenForest")||t.desc.equals("net/minecraft/src/BiomeGenRainforest"))){
    m.instructions.set(t,new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyAppleTreeCompat","forestBiome","(Lnet/minecraft/src/BiomeGenBase;)Z",false));count++;
   }
   if(count!=2)return b;ClassWriter out=new ClassWriter(r,0);c.accept(out);return out.toByteArray();
  }
  for(MethodNode m:c.methods)if(m.name.equals("damageDropped")&&m.desc.equals("(I)I"))return b;
  MethodNode m=new MethodNode(Opcodes.ACC_PUBLIC,"damageDropped","(I)I",null,null);
  m.instructions.add(new InsnNode(Opcodes.ICONST_0));m.instructions.add(new InsnNode(Opcodes.IRETURN));m.maxStack=1;m.maxLocals=2;c.methods.add(m);ClassWriter out=new ClassWriter(r,0);c.accept(out);return out.toByteArray();
 }
}
