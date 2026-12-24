package com.legacybridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.util.HexFormat;
import java.security.MessageDigest;
import java.util.IdentityHashMap;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.item.Item;
import net.minecraft.core.item.ItemStack;

                                                                     
                                                                              
                                                                     
public final class LegacyRarityCompat {
 private static final String[] COLORS={"","§a","§b","§5","§e","§c"};
 private static final Map<Item,Integer> types=new IdentityHashMap<>();
 private record Exact(Item item,int meta){}
 private static final Map<Exact,Integer> variants=new HashMap<>();
 private static volatile boolean active;
 public static boolean active(){return active;}
 public static synchronized void record(Object rarity,Object original){
  if(!(rarity instanceof Enum<?> v)||v.ordinal()>=COLORS.length)return;
  boolean exact=original instanceof net.minecraft.src.ItemStack;
  net.minecraft.src.ItemStack old=null;
  if(original instanceof net.minecraft.src.Item i)old=new net.minecraft.src.ItemStack(i,1,0);
  else if(original instanceof net.minecraft.src.Block b)old=new net.minecraft.src.ItemStack(b,1,0);
  else if(original instanceof net.minecraft.src.ItemStack s)old=s;
  if(old==null)return;
  ItemStack nativeStack=old.toCore();if(nativeStack==null||nativeStack.getItem()==null)return;
  int level=v.ordinal();if(exact)variants.put(new Exact(nativeStack.getItem(),nativeStack.getMetadata()),level);
  else types.put(nativeStack.getItem(),level);active=true;
 }
 public static synchronized int level(ItemStack s){
  if(!active||s==null||s.getItem()==null)return 0;
  return variants.getOrDefault(new Exact(s.getItem(),s.getMetadata()),types.getOrDefault(s.getItem(),0));
 }
 public static String colored(ItemStack s,String name){
  int level=level(s);if(level<=0||name==null)return name;
  for(String color:COLORS)if(!color.isEmpty()&&name.startsWith(color)){name=name.substring(color.length());break;}
  return COLORS[level]+name;
 }
 static byte[] remapOriginal(byte[] b){
  try{
   ClassReader r=new ClassReader(b);if(!r.getClassName().equals("EnumRarity")||
     !HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b)).equals("68ef093764458e31453343f55c6fcfc632b578932ac6d4bd82b10e6b0d1f8b0b"))return b;
   ClassNode n=new ClassNode();r.accept(n,0);int count=0;
   for(MethodNode m:n.methods)if(m.name.equals("setRarity")&&m.desc.equals("(LEnumRarity;Ljava/lang/Object;)V")){
    m.instructions.clear();m.tryCatchBlocks.clear();m.localVariables=null;
    m.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));m.instructions.add(new VarInsnNode(Opcodes.ALOAD,1));
    m.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyRarityCompat","record","(Ljava/lang/Object;Ljava/lang/Object;)V",false));
    m.instructions.add(new InsnNode(Opcodes.RETURN));count++;
   }
   if(count!=1)throw new IllegalStateException("Rarity original registration count "+count);
   ClassWriter w=new ClassWriter(ClassWriter.COMPUTE_MAXS);n.accept(w);return w.toByteArray();
  }catch(Exception e){throw new IllegalStateException("Rarity original source",e);}
 }
}
