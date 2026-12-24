package com.legacybridge;

import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.src.BiomeGenBase;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

                                                                                          
                                                                                             
                                                                                            
public final class LegacyTerrariaCompat {
 private static final Map<ClassLoader, Map<String,BiomeGenBase>> BIOMES=new WeakHashMap<>();
 private LegacyTerrariaCompat(){}
 public static synchronized BiomeGenBase originalBiome(Class<?> owner,String name){
  if(!owner.getName().equals("mod_Terraria")||!(name.equals("Jungle")||name.equals("Corruption")))throw new IllegalArgumentException("Foreign Terraria biome request");
  ClassLoader loader=owner.getClassLoader();
  return BIOMES.computeIfAbsent(loader,k->new java.util.HashMap<>()).computeIfAbsent(name,k->{
   try{
    var instance=(BiomeGenBase)Class.forName("BiomeGen"+k,true,loader).getDeclaredConstructor().newInstance();
    instance.setBiomeName(k);return instance;
   }catch(ReflectiveOperationException e){throw new IllegalStateException("Missing original Terraria biome "+k,e);}
  });
 }
 public static byte[] remapOriginal(byte[] b){
  ClassReader r=new ClassReader(b);if(!r.getClassName().equals("mod_Terraria"))return b;
  try{
   if(!HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b)).equals("947e327eaeb586011909024b569233560959feb553341c3d7417a7f5d1dcecec"))return b;
   ClassNode n=new ClassNode();r.accept(n,0);int count=0;
   for(MethodNode m:n.methods)if(m.name.equals("<init>"))for(AbstractInsnNode insn:m.instructions.toArray())if(insn instanceof FieldInsnNode f&&f.getOpcode()==Opcodes.GETSTATIC&&f.owner.equals("kd")&&f.desc.equals("Lkd;")&&(f.name.equals("Corruption")||f.name.equals("Jungle"))){
    var code=new InsnList();code.add(new LdcInsnNode(Type.getObjectType("mod_Terraria")));code.add(new LdcInsnNode(f.name));code.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyTerrariaCompat","originalBiome","(Ljava/lang/Class;Ljava/lang/String;)Lkd;",false));m.instructions.insertBefore(f,code);m.instructions.remove(f);count++;
   }
   if(count!=2)return b;
   ClassWriter w=new ClassWriter(ClassWriter.COMPUTE_MAXS);n.accept(w);return w.toByteArray();
  }catch(Exception e){Logger.warn("[Terraria] source biome patch rejected "+e);return b;}
 }
}
