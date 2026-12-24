package com.legacybridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.util.*;
import java.security.MessageDigest;
import net.minecraft.core.item.*;
import net.minecraft.core.data.registry.Registries;
import net.minecraft.core.data.registry.recipe.SearchQuery;
import net.minecraft.core.data.registry.recipe.entry.RecipeEntryCraftingDynamic;
import net.minecraft.core.player.inventory.container.ContainerCrafting;

                                                                               
                                                                                  
public final class LegacyDeepStorageCompat {
 private static final String SELF="com/legacybridge/LegacyDeepStorageCompat";
 private static final Map<String,String> EXACT=Map.of(
 "TmimMod","21fe326c34dccea45a49d40d0f0802701bec6d63448f56c3c86878a9f599c7d9",
 "mod_blockStorage","7c2350b88d431ecb1b19deab44bd91460af729417c3ea2ead36a03b0a91c6dc3",
 "ItemBlockStorage","c76c210502de349773a285f8368fa2355c915f958d897dac1f3a046e4eb8d001",
 "ItemBlockStorer","ce53b87cac59555335522c290913cb7031e5a0e01cb36473bebddedf7154bb01",
 "StorageRecipe","8fbaecb9e7c55e9ece24db1c4727ee49422272b92298cb4ce44c3d6f96e62018",
 "StorageRecipeUndo","5b233fa57b46c933cf3d37d07b92e2cb9a68a00d7ee0889fb9602980085f8b60");
 private static final Map<Class<?>,Boolean> VERIFIED=new WeakHashMap<>();
 private static synchronized boolean original(Object instance,String name){
  if(instance==null||!instance.getClass().getName().equals(name))return false;
  return VERIFIED.computeIfAbsent(instance.getClass(),c->exactOwner(name));
 }
 private static boolean exactOwner(String name){
  try{
   var owner=BridgeRuntime.ownerOfClass(name);if(owner==null)return false;
   try(var archive=new java.util.zip.ZipFile(owner.jar)){
    var entry=archive.getEntry(owner.classRoot+name+".class");if(entry==null)return false;
    try(var in=archive.getInputStream(entry)){
      return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(in.readAllBytes())).equals(EXACT.get(name));
    }
   }
  }catch(Exception e){return false;}
 }
 public static boolean storage(Object item){return original(item,"ItemBlockStorage");}
 public static boolean piece(Object item){return original(item,"ItemBlockStorer");}
 public static java.awt.image.BufferedImage atlasTile(int tile){
  var owner=BridgeRuntime.ownerOfClass("TmimMod");
  if(owner==null||!exactOwner("TmimMod"))return null;
  var sheet=BridgeRuntime.textures().loadImageForModStrict(owner.id,"/tmim/items.png");
  if(sheet==null||sheet.getWidth()!=256||sheet.getHeight()!=256||tile<32||tile>48)return null;
  return sheet.getSubimage((tile&15)*16,(tile>>>4)*16,16,16);
 }
 public static byte[] remapOriginal(byte[] b){
  ClassReader reader=new ClassReader(b);String name=reader.getClassName(),expected=EXACT.get(name);
  if(expected==null||name.startsWith("StorageRecipe"))return b;
  try{
   if(!HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b)).equals(expected))return b;
   ClassNode n=new ClassNode();reader.accept(n,0);int count=0;
   for(MethodNode m:n.methods)for(AbstractInsnNode x:m.instructions.toArray())if(x instanceof MethodInsnNode t){
    if(name.equals("TmimMod")&&m.name.equals("<clinit>")&&t.owner.equals("ge")&&t.desc.equals("(I)Ljava/nio/ByteBuffer;")){
      t.owner="java/nio/ByteBuffer";t.name="allocateDirect";count++;
    }
    if(name.equals("mod_blockStorage")&&m.name.equals("<init>")&&t.name.equals("registerItemTexture")&&t.desc.equals("(I)I")){
      t.setOpcode(Opcodes.INVOKESTATIC);t.owner=SELF;t.name="originalAtlasTile";t.desc="(Ljava/lang/Object;I)I";t.itf=false;count++;
    }
    if(name.equals("mod_blockStorage")&&m.name.equals("<init>")&&t.owner.equals("ModLoader")&&t.name.equals("AddRecipe")&&t.desc.equals("(Liz;[Ljava/lang/Object;)V")){
      t.owner=SELF;t.name="addPieceRecipe";t.desc="(Lnet/minecraft/src/ItemStack;[Ljava/lang/Object;)V";count++;
    }
    if(name.equals("mod_blockStorage")&&m.name.equals("<init>")&&t.owner.equals("java/util/List")&&t.name.equals("add")&&t.desc.equals("(Ljava/lang/Object;)Z")){
      t.setOpcode(Opcodes.INVOKESTATIC);t.owner=SELF;t.name="registerRecipe";t.desc="(Ljava/util/List;Ljava/lang/Object;)Z";t.itf=false;count++;
    }
    if(name.startsWith("ItemBlockStor")&&m.name.equals("<init>")&&t.owner.equals("gm")&&t.name.equals("<init>")&&t.desc.equals("(I)V")){
      m.instructions.insertBefore(x,new IntInsnNode(Opcodes.SIPUSH,256));
      m.instructions.insertBefore(x,new InsnNode(Opcodes.IADD));count++;
    }
    if(name.startsWith("ItemBlockStor")&&t.owner.equals("TmimMod")&&t.name.equals("bindIconFromIndex")&&t.desc.equals("(I)I")){
      t.owner=SELF;t.name=name.equals("ItemBlockStorage")?"storageTile":"pieceTile";count++;
    }
   }
   if(name.equals("ItemBlockStorage"))for(MethodNode m:n.methods)if(m.name.equals("a")&&m.desc.equals("(Liz;)Ljava/lang/String;")){
    m.instructions.clear();m.tryCatchBlocks.clear();if(m.localVariables!=null)m.localVariables.clear();
    m.instructions.add(new VarInsnNode(Opcodes.ALOAD,1));
    m.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"storageName","(Lnet/minecraft/src/ItemStack;)Ljava/lang/String;",false));
    m.instructions.add(new InsnNode(Opcodes.ARETURN));count++;
   }
   if(count!=(name.equals("mod_blockStorage")?5:name.equals("TmimMod")?1:name.equals("ItemBlockStorage")?4:3))return b;
   ClassWriter w=new ClassWriter(ClassWriter.COMPUTE_MAXS);n.accept(w);
   return w.toByteArray();
  }catch(Exception e){Logger.warn("[DeepStorage] exact remap failed "+e);return b;}
 }
 public static void addPieceRecipe(net.minecraft.src.ItemStack out,Object[] original){
  if(original.length!=3||!"#".equals(original[0])||!Character.valueOf('#').equals(original[1]))throw new IllegalArgumentException("Unexpected original chest-piece recipe");
  Object[] adjusted=original.clone();
                                                                         
                                                                     
  adjusted[2]=List.of(original[2],"minecraft:chests");
  BridgeRuntime.shimAddRecipe(LegacyClassLoader.sharedOrNull(),out,adjusted);
 }
 public static int originalAtlasTile(Object owner,int tile){return tile;}
 public static int storageTile(int tier){return 33+(tier&15);}
 public static int pieceTile(int tile){return tile;}
                                                                                     
 public static String storageName(net.minecraft.src.ItemStack stack){
  if(stack==null)return "StorageBlock";
  int m=stack.itemDamage&65535;
  try{
   var nativeStack=new net.minecraft.src.ItemStack(m&255,1,(m>>>8)&15).toCore();
   if(nativeStack!=null&&originalBlockId(nativeStack)==(m&255))return nativeStack.getItem().getLanguageKey(nativeStack);
  }catch(RuntimeException ignored){}
  return "StorageBlock";
 }
 private static boolean plain(ItemStack s){return s!=null&&s.stackSize>0&&s.getItem()!=null
    &&(s.getData()==null||s.getData().getValues().isEmpty());}
 private static int originalMeta(ItemStack s){return s.getMetadata()&65535;}
 private static boolean validMeta(ItemStack s){return s.getMetadata()>=-32768&&s.getMetadata()<=65535;}
 private static int originalBlockId(ItemStack s){
  if(!plain(s)||s.getMetadata()<0||s.getMetadata()>15
     ||s.getItem().getContainerItem()!=null||s.getItem() instanceof IItemContainer
     ||s.getItem().getItemStackLimit(s)<8)return -1;
  if(!(s.getItem() instanceof net.minecraft.core.item.block.ItemBlock<?> it))return -1;
  int id=LegacyIdMap.legacyBlockId(it.getBlock());if(id<=0||id>255)return -1;
  try{
   var round=new net.minecraft.src.ItemStack(id,1,s.getMetadata()).toCore();
   if(round==null||round.getItem()!=s.getItem()||round.getMetadata()!=s.getMetadata())return -1;
  }catch(RuntimeException e){return -1;}
  return id;
 }
 private static boolean packedValid(int m){
  int id=m&255,meta=(m>>>8)&15;if(id==0)return false;
  try{var s=new net.minecraft.src.ItemStack(id,8,meta).toCore();return s!=null&&originalBlockId(s)==id;}
  catch(RuntimeException e){return false;}
 }
 private static ItemStack fromOriginal(net.minecraft.src.ItemStack old){
  return old==null?null:old.toCore();
 }
 private static final List<net.minecraft.src.IRecipe> QUEUE=new ArrayList<>();
 public static synchronized boolean registerRecipe(List<?> ignored,Object source){
  if(!(source instanceof net.minecraft.src.IRecipe recipe))return false;
  QUEUE.add(recipe);return true;
 }
 public static synchronized void flush(){
  if(QUEUE.isEmpty()||!VanillaItems.ready()||Registries.RECIPES==null)return;
  var batch=new ArrayList<>(QUEUE);QUEUE.clear();
  for(var source:batch)try{registerNative(source);}catch(Exception|LinkageError ex){Logger.warn("[DeepStorage] native recipe rejected "+ex);}
 }
 private static boolean registerNative(Object source){
  if(!(source instanceof net.minecraft.src.IRecipe recipe))return false;
  String cls=source.getClass().getName();if(!original(source,cls))return false;
  boolean expansion="StorageRecipeUndo".equals(cls);if(!expansion&&!"StorageRecipe".equals(cls))return false;
  try{
   Class<?> mod=Class.forName("mod_blockStorage",false,source.getClass().getClassLoader());
   Item storage=(Item)mod.getField("storage").get(null),piece=(Item)mod.getField("storer").get(null);
   if(!storage(storage)||!piece(piece))throw new IllegalStateException("DeepStorage item unavailable");
   var entry=new Adapter(recipe,new ItemStack(storage,1,0),piece,expansion);
  LegacyContentRegistry.registerNamespace("blockstorage");
  Registries.RECIPES.WORKBENCH.register("blockstorage:workbench/"+(expansion?"expand":"compress"),entry);
  LegacyCraftingChoices.register(entry);Registries.RECIPES.invalidateCaches();
  Logger.info("[DeepStorage] native original recipe "+cls);
  return true;
  }catch(ReflectiveOperationException e){throw new IllegalStateException("DeepStorage original item fields",e);}
 }
 private static class Adapter extends RecipeEntryCraftingDynamic{
  final net.minecraft.src.IRecipe recipe;final Item item,piece;final boolean expansion;final int storageId;
  Adapter(net.minecraft.src.IRecipe recipe,ItemStack storage,Item piece,boolean expansion){
   super();this.recipe=recipe;this.item=storage.getItem();this.piece=piece;this.expansion=expansion;storageId=recipe.getRecipeOutput().itemID;
  }
  private ItemStack exactOutput(net.minecraft.src.ItemStack out){
   if(out==null)return null;
   if(out.itemID==storageId)return new ItemStack(item,out.stackSize,(short)(out.itemDamage&65535));
   return fromOriginal(out);
  }
  @Override public boolean matches(ContainerCrafting grid){return getCraftingResult(grid)!=null;}
  @Override public int getRecipeSize(){return expansion?1:9;}
  @Override public boolean matchesQuery(SearchQuery q){return false;}
  @Override public ItemStack getCraftingResult(ContainerCrafting grid){
   try{
    int size=grid.getContainerSize();
    if(expansion){
     ItemStack found=null;
     for(int i=0;i<size;i++){var s=grid.getItem(i);if(s==null)continue;if(found!=null||s.getItem()!=item||!plain(s)||!validMeta(s))return null;found=s;}
     if(found==null)return null;int packed=originalMeta(found);
     if(!packedValid(packed))return null;
     var legacy=new net.minecraft.src.InventoryCrafting();
     legacy.setInventorySlotContents(0,new net.minecraft.src.ItemStack(storageId,1,packed));
     return exactOutput(recipe.getCraftingResult(legacy));
    }
    if(size!=9)return null;
    var center=grid.getItem(4);if(!plain(center)||center.getItem()!=piece||center.getMetadata()!=0)return null;
    var centerLegacy=net.minecraft.src.ItemStack.of(center);
    var first=grid.getItem(0);if(!plain(first)||!validMeta(first))return null;
    boolean nested=first.getItem()==item;
    int packed=nested?originalMeta(first):first.getMetadata();
    int id=nested?storageId:originalBlockId(first);
    if(id<=0||nested&&(!packedValid(packed)||(packed>>>12)==15))return null;
    var legacy=new net.minecraft.src.InventoryCrafting();
    for(int i=0;i<9;i++){
     if(i==4){legacy.setInventorySlotContents(i,centerLegacy);continue;}
     var s=grid.getItem(i);if(!plain(s)||!validMeta(s)||s.getItem()!=first.getItem()||originalMeta(s)!=packed)return null;
     if(!nested&&originalBlockId(s)!=id)return null;
     legacy.setInventorySlotContents(i,new net.minecraft.src.ItemStack(id,1,packed));
    }
    return exactOutput(recipe.getCraftingResult(legacy));
   }catch(RuntimeException|LinkageError e){return null;}
  }
 }
}
