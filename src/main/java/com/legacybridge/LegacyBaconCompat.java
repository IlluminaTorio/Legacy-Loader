package com.legacybridge;

import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Map;
import java.nio.file.Files;
import net.minecraft.core.entity.Mob;
import net.minecraft.core.entity.animal.MobCow;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.Item;
import net.minecraft.core.item.ItemStack;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;




public final class LegacyBaconCompat {
 private static final String HASH="09e6669ff83d0fea82d128ea2d8ae295eeced9aee38cafd37f0d5e967465697e";
 private static final Map<Integer,String> INPUTS=Map.of(1332,"item_rawBacon",1339,"item_treeBucketMilk",1343,"item_beef",1347,"item_beefSoup");
 public static byte[] remapOriginal(byte[] b){
  ClassReader r=new ClassReader(b);if("treeBucket".equals(r.getClassName()))return remapBucket(b,r);if(!"mod_Bacon".equals(r.getClassName()))return b;
  try{
   if(!HASH.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b))))return b;
   ClassNode n=new ClassNode();r.accept(n,0);int count=0;
   for(var m:n.methods)if(m.name.equals("<init>")&&m.desc.equals("()V"))for(var i:m.instructions.toArray())if(i instanceof IntInsnNode p&&p.getOpcode()==Opcodes.SIPUSH&&INPUTS.containsKey(p.operand)&&i.getNext() instanceof TypeInsnNode next&&next.getOpcode()==Opcodes.NEW&&next.desc.equals("iz")){
    var call=i.getNext();for(int j=0;j<4;j++)call=call.getNext();
    if(!(call instanceof MethodInsnNode c)||!c.owner.equals("ModLoader")||!c.name.equals("AddSmelting")||!c.desc.equals("(ILiz;)V"))throw new IllegalStateException("unexpected source furnace site "+p.operand);
    InsnList ins=new InsnList();ins.add(new FieldInsnNode(Opcodes.GETSTATIC,"mod_Bacon",INPUTS.get(p.operand),"Lgm;"));ins.add(new FieldInsnNode(Opcodes.GETFIELD,"gm","bf","I"));m.instructions.insertBefore(i,ins);m.instructions.remove(i);count++;
   }
   if(count!=4)throw new IllegalStateException("unexpected source furnace count "+count);
   ClassWriter out=new ClassWriter(0);n.accept(out);Logger.info("[Bacon] exact four source furnace inputs resolved by registered item identity");return out.toByteArray();
  }catch(Exception e){Logger.warn("[Bacon] exact source furnace adaptation rejected: "+e);return b;}
 }

 private static final String BUCKET_HASH="3c3e83d1c22335ab49475ab7655615d12f2a9b53b21e63dd241a6bf0ec0e314e";
 private static final String ARCHIVE_HASH="781468ec1cfd83dda67b46f3575224b64c377e7ce69f448ac5fa4a03a105fdd6";
 private static final String ACTION="(Lnet/minecraft/core/item/ItemStack;Lnet/minecraft/core/entity/player/Player;Lnet/minecraft/core/entity/Mob;)Z";


 private static byte[] remapBucket(byte[] b,ClassReader r){
  try{
   if(!BUCKET_HASH.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b))))return b;
   ClassNode n=new ClassNode();r.accept(n,0);if(n.methods.stream().anyMatch(m->m.name.equals("useOnEntity")&&m.desc.equals(ACTION)))return b;
   MethodNode m=new MethodNode(Opcodes.ACC_PUBLIC,"useOnEntity",ACTION,null,null);
   for(int i=0;i<4;i++)m.instructions.add(new VarInsnNode(Opcodes.ALOAD,i));
   m.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyBaconCompat","milk","(Ljava/lang/Object;"+ACTION.substring(1),false));m.instructions.add(new InsnNode(Opcodes.IRETURN));m.maxStack=4;m.maxLocals=4;n.methods.add(m);
   ClassWriter out=new ClassWriter(0);n.accept(out);Logger.info("[Bacon] exact wooden bucket native cow interaction restored");return out.toByteArray();
  }catch(Exception e){Logger.warn("[Bacon] exact source bucket adaptation rejected: "+e);return b;}
 }
 private record BucketSource(LegacyModContainer owner,Item empty,Item milk,Class<?> beefCow){}
 private static volatile BucketSource bucketSource;
 private static BucketSource buckets(Object receiver){
  if(!(receiver instanceof net.minecraft.src.Item shim)||!"treeBucket".equals(receiver.getClass().getName()))return null;
  var source=bucketSource;if(source!=null&&source.owner.active()&&source.empty==shim)return source;
  try{
   var owner=BridgeRuntime.ownerOfClass("mod_Bacon");if(owner==null||!owner.active()||owner.classLoader!=receiver.getClass().getClassLoader())return null;
   if(!ARCHIVE_HASH.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(owner.jar.toPath())))))return null;
   var mod=Class.forName("mod_Bacon",false,owner.classLoader);var empty=(net.minecraft.src.Item)mod.getField("item_treeBucket").get(null);var milk=(net.minecraft.src.Item)mod.getField("item_treeBucketMilk").get(null);
   if(empty!=shim)return null;var a=LegacyContentRegistry.itemOf(empty);var b=LegacyContentRegistry.itemOf(milk);
   if(a==null||b==null||!a.registered||!b.registered||!owner.id.equals(a.modId)||!owner.id.equals(b.modId)||a.shimItem!=empty||b.shimItem!=milk)return null;
   var beef=Class.forName("bxbeef",false,owner.classLoader);if(!MobCow.class.isAssignableFrom(beef))return null;
   source=new BucketSource(owner,empty.toCore(),milk.toCore(),beef);bucketSource=source;return source;
  }catch(Exception|LinkageError e){Logger.warn("[Bacon] exact source bucket activation rejected: "+e);return null;}
 }
 public static boolean milk(Object receiver,ItemStack held,Player player,Mob target){
  if(player==null||target==null||target.removed||held==null||held.stackSize!=1||player.getCurrentEquippedItem()!=held||player.world!=target.world)return false;
  var source=buckets(receiver);if(source==null||held.getItem()!=source.empty||(target.getClass()!=MobCow.class&&target.getClass()!=source.beefCow))return false;

  player.inventory.setItem(player.inventory.getCurrentSlot(),new ItemStack(source.milk,1,0));return true;
 }

 private static volatile Object sandwichBlock;
 public static boolean exactSandwich(String id,Object shim){
  if(!"bacon".equals(id)||shim==null||!"baconSandwichBlock".equals(shim.getClass().getName()))return false;
  if(sandwichBlock==shim)return true;
  try{var owner=BridgeRuntime.ownerOfClass("mod_Bacon");if(owner==null||!owner.active()||owner.classLoader!=shim.getClass().getClassLoader())return false;
   if(!ARCHIVE_HASH.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(owner.jar.toPath())))))return false;
   if(Class.forName("mod_Bacon",false,owner.classLoader).getField("block_baconSandwich").get(null)!=shim)return false;
   sandwichBlock=shim;return true;
  }catch(Exception|LinkageError failure){return false;}
 }



 public static int writeSandwichModel(java.io.File file,String textureId,int meta){
  int x=1+2*Math.max(0,Math.min(5,meta));
  String[] names={"down","up","north","south","west","east"};
  int[][] uv={{x,1,15,15},{x,1,15,15},{1,8,16-x,16},{x,8,15,16},{1,8,15,16},{1,8,15,16}};
  try{var root=new com.google.gson.JsonObject();root.addProperty("parent","block/block");var textures=new com.google.gson.JsonObject();for(String face:names){textures.addProperty(face,textureId+"_"+face);textures.addProperty("particle_"+face,"#"+face);}textures.addProperty("overlay","#north");root.add("textures",textures);
   var elem=new com.google.gson.JsonObject();elem.add("from",numbers(x,0,1));elem.add("to",numbers(15,8,15));var faces=new com.google.gson.JsonObject();for(int i=0;i<6;i++){var face=new com.google.gson.JsonObject();face.addProperty("texture","#"+names[i]);face.add("uv",numbers(uv[i]));faces.add(names[i],face);}elem.add("faces",faces);var elements=new com.google.gson.JsonArray();elements.add(elem);root.add("elements",elements);
   Files.createDirectories(file.toPath().getParent());Files.writeString(file.toPath(),root.toString());return 1;
  }catch(Exception failure){Logger.warn("[Bacon] sandwich model write failed: "+failure);return 0;}
 }
 private static com.google.gson.JsonArray numbers(int... values){var a=new com.google.gson.JsonArray();for(int i:values)a.add(i);return a;}
}
