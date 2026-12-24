package com.legacybridge;

import java.nio.file.*;
import java.util.*;
import java.util.zip.ZipFile;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.ItemStack;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

                                                                       
                                                                                    
public final class LegacySdkCompat {
 private static final Map<String,String> HASHES=Map.of(
  "SdkTools","74d5c90ddb688ebcd38246ed29a0ac1c4508430d80eed8e0a872042f1e80d600",
  "mod_SdkFps","df79b9ee6b646dd5dc331eb4fec61fdfa65007fd6ca3ee0ed64b6ac93fce8918",
  "mod_SdkGrapplingHook","299b3c8883f4fb0eb7f1cc96e4b64e949e7b31b74d7a845215af3160415aa536",
  "mod_SdkGuns","1d523707fa35caae7d2bfe58b1231a45a65bc5a43d5bcbb084f26db1c0be8e6c",
  "mod_SdkUtility","93b3982c72383cdaf2c2b0e67f6f895f6192c6cfe1e86225bf21983a8c60daed",
  "SdkTextureLightometerFX","e1d4fbfc2afadf2f5192d76d6b7a753714ab481adea155b5c80642783cca5b48");
 private static final Map<Player,Retained> SAVED=new WeakHashMap<>();
 private record Retained(ItemStack[] main,ItemStack[] armor){}
 private LegacySdkCompat(){}
 public static String configPath(String original){
  String name=Path.of(original).getFileName().toString();
  if(!name.endsWith(".properties")||!HASHES.containsKey(name.substring(0,name.length()-11)))return original;
  Path target=FabricPaths.gameDir().resolve(name);if(Files.isRegularFile(target))return target.toString();
  var owner=BridgeRuntime.owner(null);if(owner==null)owner=BridgeRuntime.ownerOfClass(name.substring(0,name.length()-11));
  if(owner!=null)for(var file:new java.io.File[]{owner.jar,owner.parentJar}){if(file==null)continue;try(var archive=new ZipFile(file)){
    var entries=archive.stream().filter(e->!e.isDirectory()&&(e.getName().equals(name)||e.getName().endsWith("/"+name))).toList();if(entries.size()!=1)continue;
    try(var in=archive.getInputStream(entries.get(0))){Files.copy(in,target);}return target.toString();
  }catch(java.io.IOException e){if(Files.isRegularFile(target))return target.toString();}}
  return target.toString();
 }
 private static boolean keepsInventory(){
  var owner=BridgeRuntime.ownerOfClass("mod_SdkFps");if(owner==null||!owner.active())return false;
  try {for(Object mod:owner.baseMods)if(mod.getClass().getName().equals("mod_SdkFps"))return !mod.getClass().getField("playersDropInventory").getBoolean(null);}
  catch(ReflectiveOperationException|LinkageError bad){Logger.warn("[SDK] inventory preference "+bad);}
  return false;
 }
 private static ItemStack[] copy(ItemStack[] a){var result=new ItemStack[a.length];for(int i=0;i<a.length;i++)if(a[i]!=null)result[i]=a[i].copy();return result;}
 public static synchronized void beforeDrop(Player player){
  if(player==null||!keepsInventory()||SAVED.containsKey(player))return;
  SAVED.put(player,new Retained(copy(player.inventory.mainInventory),copy(player.inventory.armorInventory)));
  Arrays.fill(player.inventory.mainInventory,null);Arrays.fill(player.inventory.armorInventory,null);
  com.legacybridge.bridge.LegacyEngineBridge.getInventoryPlayer(player).syncFromCore();
 }
 public static synchronized void afterRespawn(Player previous,Player current){
  if(previous==null||current==null||previous==current||!current.isAlive()||!previous.uuid.equals(current.uuid))return;
  var saved=SAVED.remove(previous);if(saved==null)return;
  System.arraycopy(saved.main(),0,current.inventory.mainInventory,0,saved.main().length);
  System.arraycopy(saved.armor(),0,current.inventory.armorInventory,0,saved.armor().length);
  com.legacybridge.bridge.LegacyEngineBridge.getInventoryPlayer(current).syncFromCore();
 }
                                                                                  
 public static org.joml.primitives.AABBdc plaqueBounds(int meta){
  return switch(meta){case 2->new org.joml.primitives.AABBd(0,0,.875,1,1,1);case 3->new org.joml.primitives.AABBd(0,0,0,1,1,.125);case 4->new org.joml.primitives.AABBd(.875,0,0,1,1,1);case 5->new org.joml.primitives.AABBd(0,0,0,.125,1,1);default->null;};
 }
 public static void utilityArmor(net.minecraft.src.ItemArmor item){item.setMaxDamage(0);item.damageReduceAmount=0;}
 public static void ignoreOldCameraField(Class<?> type,Object instance,String name,Object value){}
 public static byte[] remapOriginal(byte[] data){
  var reader=new ClassReader(data);String name=reader.getClassName(),expected=HASHES.get(name);
  if(expected==null||!expected.equals(LegacyArchiveCache.hex(LegacyArchiveCache.newDigest().digest(data))))return data;
  var c=new ClassNode();reader.accept(c,0);int changed=0;
  if(name.equals("SdkTextureLightometerFX")){
   for(var m:c.methods)for(var i:m.instructions.toArray())if(i instanceof LdcInsnNode l&&l.cst instanceof Type t&&t.getInternalName().equals("net/minecraft/client/Minecraft")){l.cst=Type.getObjectType(name);changed++;}
   if(changed!=2)return data;changed=1;
  }else if(name.equals("SdkTools")){
                                                                         
                                                                
   for(var m:c.methods)if(m.name.equals("replaceInventory")&&m.desc.equals("(Lgs;)V")){
    m.instructions.clear();m.localVariables=null;m.tryCatchBlocks.clear();m.instructions.add(new InsnNode(Opcodes.RETURN));changed++;}
   for(var m:c.methods)if(m.name.equals("setUtilityArmour")&&m.desc.equals("(Lwa;)V")){m.instructions.clear();m.localVariables=null;m.tryCatchBlocks.clear();m.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));m.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacySdkCompat","utilityArmor","(Lwa;)V",false));m.instructions.add(new InsnNode(Opcodes.RETURN));changed++;}
   if(changed!=2)return data;changed=1;
  }else{
   if(name.equals("mod_SdkUtility"))for(var m:c.methods)if(m.name.equals("handleZoom")){
    int fields=0,writes=0;
    for(var i:m.instructions.toArray()){
     if(i instanceof FieldInsnNode f&&f.getOpcode()==Opcodes.GETFIELD&&f.owner.equals("net/minecraft/client/Minecraft")&&f.name.equals("t")&&f.desc.equals("Lpx;")){
      var pop=new InsnList();pop.add(new InsnNode(Opcodes.POP));pop.add(new InsnNode(Opcodes.ACONST_NULL));m.instructions.insertBefore(f,pop);m.instructions.remove(f);fields++;
     }else if(i instanceof MethodInsnNode call&&call.owner.equals("ModLoader")&&call.name.equals("setPrivateValue")&&call.desc.equals("(Ljava/lang/Class;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/Object;)V")){
      call.owner="com/legacybridge/LegacySdkCompat";call.name="ignoreOldCameraField";writes++;
     }
    }
    if(fields!=2||writes!=2){Logger.warn("[SDK] obsolete telescope camera shape "+fields+"/"+writes);return data;}
   }
   for(var m:c.methods)for(var i:m.instructions.toArray())if(i instanceof MethodInsnNode call&&call.owner.equals("java/io/FileInputStream")&&call.name.equals("<init>")&&call.desc.equals("(Ljava/lang/String;)V")){
    m.instructions.insertBefore(call,new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacySdkCompat","configPath","(Ljava/lang/String;)Ljava/lang/String;",false));changed++;}
  }
  if(changed!=1){Logger.warn("[SDK] source patch unexpected "+name+" "+changed);return data;}
  var writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(writer);return writer.toByteArray();
 }
}
