package com.legacybridge.bridge;

import com.legacybridge.*;
import java.lang.annotation.Annotation;
import java.lang.invoke.*;
import java.lang.reflect.Modifier;
import java.util.*;
import java.util.function.IntFunction;
import net.minecraft.src.Block;
import net.minecraft.src.Item;
import net.minecraft.src.ItemBlock;




public final class LegacyStationAnnotatedBlockItems {
 private static final String API="net.modificationstation.stationapi.api.";
 private static final String HANDLER="net.modificationstation.stationapi.impl.block.HasCustomBlockItemFactoryImpl";
 private static final StackWalker CALLERS=StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE);
 private static final ThreadLocal<Context> ACTIVE=new ThreadLocal<>();
 private static final Map<net.minecraft.core.item.Item,ItemBlock> LIVE=Collections.synchronizedMap(new IdentityHashMap<>());
 private static ClassLoader LIVE_SOURCE;
 private LegacyStationAnnotatedBlockItems(){}
 private static final class Context {
  final Block block; final net.minecraft.core.item.Item physical; final Class<?> expected; final ClassLoader source; final int autoId;
  Token token;
  Context(Block b,net.minecraft.core.item.Item p,Class<?> e,ClassLoader s,int autoId){block=b;physical=p;expected=e;source=s;this.autoId=autoId;}
 }
 public record Token(Block block,net.minecraft.core.item.Item physical,int raw,int slot,int previousHighest){}


 public static Token claim(int originalArg){
  Context c=ACTIVE.get();if(c==null)return null;
  if(c.token!=null||originalArg!=c.autoId||!CALLERS.walk(frames->frames.anyMatch(f->f.getMethodName().equals("<init>")&&f.getDeclaringClass()==c.expected)))
   throw new IllegalStateException("Foreign or nested Station annotated item constructor");
  int slot=LegacyContentRegistryBridge.nextVanillaItemSlot();
  if(slot<0||slot>=net.minecraft.core.item.Item.itemsList.length||net.minecraft.core.item.Item.itemsList[slot]!=null)throw new IllegalStateException("No free transient source block-item token slot");
  return c.token=new Token(c.block,c.physical,c.block.legacyId,slot,net.minecraft.core.item.Item.highestItemId);
 }



 private static boolean authenticBuiltinMetaFactory(Class<?> type,ClassLoader source){
  if(type==null||type.getClassLoader()!=source)return false;
  String name=type.getName(),module,sha;
  switch(name){
   case API+"template.item.MetaNamedBlockItem"->{module="station-blockitems-v0";sha="ceed97097565381d7343a26454c88680f4a04fd33370c6d368e4e998e6fd012b";}
   case API+"template.item.MetaBlockItem"->{module="station-blockitems-v0";sha="1a4a6fb818add57657224d403cb584a385ef0d72811eb479f45a75da1abd919a";}
   case API+"template.item.TemplateBlockItem"->{module="station-templates-v0";sha="6f3974651f8068c535cb551c864629100a0bbac58c3affd2920d9a30f9132f24";}
   default->{return false;}
  }
  var owner=BridgeRuntime.ownerOfClass(name);if(owner==null||!module.equals(owner.id)||owner.classLoader!=source||owner.jar==null)return false;
  try(var archive=new java.util.zip.ZipFile(owner.jar)){
   var entry=archive.getEntry(name.replace('.','/')+".class");if(entry==null||entry.getSize()<0||entry.getSize()>65536)return false;
   try(var in=archive.getInputStream(entry)){return sha.equals(java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(in.readAllBytes())));}
  }catch(java.io.IOException|java.security.GeneralSecurityException|RuntimeException failure){return false;}
 }
 private static boolean ordinary(Class<?> target,ClassLoader source,LegacyModContainer owner){
  if(target==ItemBlock.class||!ItemBlock.class.isAssignableFrom(target)||target.getClassLoader()!=source)return false;
  for(Class<?> c=target;c!=ItemBlock.class;c=c.getSuperclass()){
   if(c==null||c.getClassLoader()!=source)return false;
   boolean builtin=authenticBuiltinMetaFactory(c,source);
   if(!builtin&&BridgeRuntime.ownerOfClass(c.getName())!=owner)return false;
   try{
    var ctors=c.getDeclaredConstructors();if(ctors.length!=1||ctors[0].getParameterCount()!=1||ctors[0].getParameterTypes()[0]!=int.class||!Modifier.isPublic(ctors[0].getModifiers()))return false;
    boolean nfcPlacer=LegacyNfcPlacementCompat.authoredClass(c,owner);
    for(var f:c.getDeclaredFields())if(!Modifier.isStatic(f.getModifiers())&&!(nfcPlacer&&(f.getName().equals("slabPlacer")&&f.getType().getName().equals("net.newfrontiercraft.nfc.utils.block.SlabPlacer")||f.getName().equals("stairPlacer")&&f.getType().getName().equals("net.newfrontiercraft.nfc.utils.block.StairPlacer"))))return false;
    for(var m:c.getDeclaredMethods()){
     var p=m.getParameterTypes();String n=m.getName();
     boolean nfcPlant="nfc".equals(owner.id)&&Set.of("net.newfrontiercraft.nfc.block.item.BioluminescentMushroomBlockItem","net.newfrontiercraft.nfc.block.item.BloodMoonFlowerBlockItem").contains(c.getName())&&LegacyNfcMaterialCompat.verified(owner.jar);
     if(nfcPlant&&(n.equals("getItemIconFromDamage")||n.equals("getIconFromDamage"))&&m.getReturnType()==int.class&&Arrays.equals(p,new Class<?>[]{int.class})&&!Modifier.isStatic(m.getModifiers()))continue;
     if(nfcPlacer&&n.equals("onItemUse")&&m.getReturnType()==boolean.class&&Arrays.equals(p,new Class<?>[]{net.minecraft.src.ItemStack.class,net.minecraft.core.entity.player.Player.class,net.minecraft.core.world.World.class,int.class,int.class,int.class,int.class})&&!Modifier.isStatic(m.getModifiers()))continue;
     if((nfcPlacer||nfcPlant||builtin&&c.getName().equals(API+"template.item.MetaNamedBlockItem"))&&n.equals("getItemNameIS")&&m.getReturnType()==String.class&&Arrays.equals(p,new Class<?>[]{net.minecraft.src.ItemStack.class})&&!Modifier.isStatic(m.getModifiers()))continue;
     if(n.equals("getTooltip")&&m.getReturnType()==String[].class&&Arrays.equals(p,new Class<?>[]{net.minecraft.src.ItemStack.class,String.class})&&!Modifier.isStatic(m.getModifiers()))continue;
     if((n.equals("getPlacedBlockMetadata")||n.equals("getMetadata"))&&m.getReturnType()==int.class&&Arrays.equals(p,new Class<?>[]{int.class})&&!Modifier.isStatic(m.getModifiers()))continue;
     return false;
    }
   }catch(RuntimeException|LinkageError failure){return false;}
  }
  return true;
 }
 @SuppressWarnings("unchecked")
 static ItemBlock construct(ClassLoader source,Block block,Item old,Object replacement)throws ReflectiveOperationException{
  if(block==null||block.vanillaStatic||!LegacyStationContent.namedBlock(block)||block.handle()==null||!(replacement instanceof IntFunction<?> factory))return null;
  if(old==null||!(old.toCore() instanceof net.minecraft.core.item.block.ItemBlock<?> nativeItem)||nativeItem.getBlock()!=block.handle()||
      nativeItem!=block.handle().asItem()||nativeItem!=net.minecraft.core.item.Item.getItem(nativeItem.id))return null;


  Class<?> lambda=replacement.getClass(),host=lambda.getNestHost();
  if(host.getClassLoader()!=source||!host.getName().equals(HANDLER))return null;
  Class<?> annotation=Class.forName(API+"block.HasCustomBlockItemFactory",false,source);
  if(annotation.getClassLoader()!=source||!annotation.isAnnotation())return null;
  Annotation annotated=block.getClass().getAnnotation((Class<? extends Annotation>)annotation);if(annotated==null)return null;
  Object target=annotation.getMethod("value").invoke(annotated);if(!(target instanceof Class<?> type))return null;
  LegacyModContainer owner=BridgeRuntime.ownerOfClass(block.getClass().getName());
  if(owner==null||owner.classLoader!=source||!"babric".equals(owner.kind)||!ordinary(type,source,owner))return null;
  if(ACTIVE.get()!=null)throw new IllegalStateException("Recursive source annotated item construction");
  int autoId=Class.forName(API+"registry.ItemRegistry",true,source).getField("AUTO_ID").getInt(null);
  Context c=new Context(block,nativeItem,type,source,autoId);ACTIVE.set(c);BridgeRuntime.pushOwner(owner);
  try{
   Object built=factory.apply(autoId);
   if(!(built instanceof ItemBlock original)||built.getClass()!=type||c.token==null||original.ll$stationFactoryBlock()!=block||
       original.blockLegacyId!=block.legacyId||original.toCore()!=nativeItem||!original.vanillaStatic||
       net.minecraft.core.item.Item.getItem(nativeItem.id)!=nativeItem||block.handle().asItem()!=nativeItem)
     throw new IllegalStateException("Original annotated block item did not return constructor-proven source token");
   if(net.minecraft.core.item.Item.itemsList[c.token.slot()]!=null||net.minecraft.core.item.Item.highestItemId!=c.token.previousHighest())
     throw new IllegalStateException("Original annotated item left transient native registry residue");
   return original;
  }finally{BridgeRuntime.popOwner();ACTIVE.remove();}
 }

 static synchronized void publish(ClassLoader source,Block block,ItemBlock original){
  if(original.ll$stationFactoryBlock()!=block||original.toCore()!=block.handle().asItem()||net.minecraft.core.item.Item.getItem(original.toCore().id)!=original.toCore())
   throw new IllegalStateException("Invalid source annotated block-item publication");
  if(LIVE_SOURCE!=source){LIVE.clear();LIVE_SOURCE=source;}
  var physical=original.toCore();ItemBlock prior=LIVE.putIfAbsent(physical,original);
  if(prior!=null&&prior!=original)throw new IllegalStateException("Conflicting source annotated block item");
  Boolean subtypes=original.ll$stationExplicitSubtypes();
  if(subtypes!=null){try{var method=net.minecraft.core.item.Item.class.getDeclaredMethod("setHasSubtypes",boolean.class);method.setAccessible(true);method.invoke(physical,subtypes.booleanValue());}catch(ReflectiveOperationException failure){throw new IllegalStateException("Native annotated source subtype callback unavailable",failure);}}
 }
 static synchronized void release(ClassLoader source){if(LIVE_SOURCE==source){LIVE.clear();LIVE_SOURCE=null;}}
 public static synchronized ItemBlock token(net.minecraft.core.item.Item physical){
  if(physical==null||LIVE_SOURCE==null||LIVE_SOURCE!=LegacyClassLoader.sharedOrNull())return null;
  ItemBlock b=LIVE.get(physical);return b!=null&&b.toCore()==physical&&b.ll$stationFactoryBlock()!=null&&
      b.ll$stationFactoryBlock().handle().asItem()==physical&&net.minecraft.core.item.Item.getItem(physical.id)==physical?b:null;
 }


 public static Integer placedMeta(Block b,net.minecraft.core.item.ItemStack stack){
  if(stack==null||b==null)return null;ItemBlock original=token(stack.getItem());if(original==null||original.ll$stationFactoryBlock()!=b)return null;
  try{
   for(Class<?> c=original.getClass();c!=ItemBlock.class;c=c.getSuperclass()){
    for(var m:c.getDeclaredMethods()){
     if(!Arrays.equals(m.getParameterTypes(),new Class<?>[]{int.class})||m.getReturnType()!=int.class)continue;
     if(m.getName().equals("getPlacedBlockMetadata"))return original.getPlacedBlockMetadata(stack.getMetadata());
     if(m.getName().equals("getMetadata"))return original.getMetadata(stack.getMetadata());
    }
   }
   return null;
  }catch(RuntimeException|LinkageError failure){Logger.warn("Original source annotated metadata callback failed: "+failure);return null;}
 }
 public static List<String> tooltip(net.minecraft.core.item.ItemStack stack,String text){
  if(stack==null||text==null||text.isEmpty())return List.of();ItemBlock original=token(stack.getItem());if(original==null)return List.of();
  try{
   var view=net.minecraft.src.ItemStack.of(stack.copy());if(view==null||view.getItem()!=original)return List.of();
   var fn=MethodHandles.publicLookup().findVirtual(original.getClass(),"getTooltip",MethodType.methodType(String[].class,net.minecraft.src.ItemStack.class,String.class));
   String[] lines=(String[])fn.invoke(original,view,text);
   if(lines==null||lines.length>32)return List.of();var out=new ArrayList<String>();
   for(String line:lines)if(line!=null&&!line.isBlank()&&line.length()<=1024)out.add(line);
   return List.copyOf(out);
  }catch(NoSuchMethodException absent){return List.of();}
  catch(Throwable failure){if(failure instanceof VirtualMachineError v)throw v;if(failure instanceof ThreadDeath d)throw d;Logger.warn("Original source annotated tooltip callback unavailable: "+failure);return List.of();}
 }
}
