package com.legacybridge.bridge;

import java.lang.invoke.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import net.minecraft.src.Item;
import net.minecraft.src.ItemStack;




public final class LegacyStationSifterCompat implements Opcodes {
 private static final String TYPE="net/danygames2014/tropicraft/block/sifter/SifterBlockEntity",REG="net/danygames2014/tropicraft/recipe/SiftingRecipeRegistry",STACK="net/minecraft/src/ItemStack",ITEM="net/minecraft/src/Item",SELF="com/legacybridge/bridge/LegacyStationSifterCompat";
 private static final ClassValue<MethodHandle> LOOKUP=new ClassValue<>(){
  @Override protected MethodHandle computeValue(Class<?> caller){
   if(!caller.getName().equals(TYPE.replace('/','.'))||caller.getClassLoader()!=com.legacybridge.LegacyClassLoader.sharedOrNull())throw new IllegalArgumentException("Foreign source sifter lookup");
   try{Class<?> registry=Class.forName(REG.replace('/','.'),false,caller.getClassLoader());return MethodHandles.publicLookup().findStatic(registry,"hasRecipe",MethodType.methodType(boolean.class,Item.class));}catch(ReflectiveOperationException e){throw new IllegalStateException("Actual source sifter registry lookup unavailable",e);}
  }
 };
 private LegacyStationSifterCompat(){}
 public static Item recipeKey(ItemStack stack,Class<?> source){
  Item original=stack.getItem();MethodHandle registered=LOOKUP.get(source);
  try{
   if(original!=null&&(boolean)registered.invokeExact(original))return original;
   Item alt=LegacyStationBlockItems.alternateStockRecipeBlockToken(stack);
   return alt!=null&&(boolean)registered.invokeExact(alt)?alt:original;
  }catch(RuntimeException|Error fatal){throw fatal;}catch(Throwable failure){throw new IllegalStateException("Original sifter registry lookup failed",failure);}
 }
 public static byte[] transform(byte[] raw){
  ClassReader reader=new ClassReader(raw);if(!reader.getClassName().equals(TYPE))return raw;var node=new ClassNode();reader.accept(node,0);int sift=0,finish=0;
  for(var m:node.methods)if(m.name.equals("sift")&&m.desc.equals("(L"+STACK+";)Z")||m.name.equals("finishSifting")&&m.desc.equals("()V"))for(var i:m.instructions.toArray())if(i instanceof MethodInsnNode call&&call.getOpcode()==INVOKEVIRTUAL&&call.owner.equals(STACK)&&call.name.equals("getItem")&&call.desc.equals("()L"+ITEM+";")){
   var next=call.getNext();while(next!=null&&next.getOpcode()<0)next=next.getNext();if(!(next instanceof MethodInsnNode lookup)||lookup.getOpcode()!=INVOKESTATIC||!lookup.owner.equals(REG)||!((lookup.name.equals("hasRecipe")&&lookup.desc.equals("(L"+ITEM+";)Z"))||(lookup.name.equals("getRecipe")&&lookup.desc.equals("(L"+ITEM+";)Lnet/danygames2014/tropicraft/recipe/SiftingRecipe;"))))throw new IllegalStateException("Original source sifter lookup shape changed");
   m.instructions.insertBefore(call,new LdcInsnNode(Type.getObjectType(TYPE)));call.setOpcode(INVOKESTATIC);call.owner=SELF;call.name="recipeKey";call.desc="(L"+STACK+";Ljava/lang/Class;)L"+ITEM+";";call.itf=false;if(m.name.equals("sift"))sift++;else finish++;
  }
  if(sift!=2||finish!=1)throw new IllegalStateException("Original source sifter lookup count changed "+sift+"/"+finish);var writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);node.accept(writer);return writer.toByteArray();
 }
}
