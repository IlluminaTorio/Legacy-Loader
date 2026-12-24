package com.legacybridge;
import java.security.MessageDigest;
import java.util.HexFormat;
import org.objectweb.asm.*;
import org.objectweb.asm.commons.*;
import org.objectweb.asm.tree.*;
                                                                           
                                                                             
                                                                            
public final class LegacyMagicChestTypeCompat {
 private static final String OLD="net/minecraft/core/block/entity/TileEntityChest";
 private static final String SHIM="net/minecraft/src/LegacyChestTile";
 public static boolean matches(byte[] bytes){
  try{String name=new ClassReader(bytes).getClassName(),expected=switch(name){
   case "EasyChest_TileEntityEasyChest" -> "d649c08f2746476aca1235aeaddddea1296ce5f60a8796980d606919aa13154e";
   case "EasyChest_BlockEasyChest" -> "141e7688a0152a5dc4e97e23712f95ca82fac28f294cfa3c200614d09b7ed5ae";
   default -> "";};
   return !expected.isEmpty()&&expected.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes)));
  }catch(Exception e){return false;}
 }
 public static byte[] remapOriginal(byte[] bytes){
  var cr=new ClassReader(bytes);if(!cr.getClassName().equals("EasyChest_TileEntityEasyChest"))return bytes;
  var node=new ClassNode();cr.accept(node,0);
                                                                            
                                                                           
                                                                   
  for(var m:node.methods)if(m.name.equals("getNearbyChest")||m.name.equals("dropEverything")){
   for(var i:m.instructions.toArray())if(i instanceof MethodInsnNode c&&c.owner.equals("ModLoader")&&c.name.equals("getMinecraftInstance")){
    var next=i.getNext();
    if(next instanceof FieldInsnNode f&&f.owner.equals("net/minecraft/client/Minecraft")&&f.name.equals("f")&&f.desc.equals("Lfd;")){
      m.instructions.set(i,new VarInsnNode(Opcodes.ALOAD,0));
      m.instructions.set(next,new FieldInsnNode(Opcodes.GETFIELD,node.name,"d","Lfd;"));
    }
   }
  }
  var cw=new ClassWriter(0);node.accept(cw);return cw.toByteArray();
 }
 public static byte[] remapMapped(byte[] bytes){
  var cr=new ClassReader(bytes);var node=new ClassNode();cr.accept(node,0);
                                                                              
                                                                           
  if(node.name.equals("EasyChest_TileEntityEasyChest"))for(var m:node.methods)if(m.name.equals("setChestContents"))for(var i:m.instructions)if(i instanceof LdcInsnNode l&&"a".equals(l.cst))l.cst="chestContents";
  var cw=new ClassWriter(0);
  node.accept(new ClassRemapper(cw,new Remapper(){@Override public String map(String n){return OLD.equals(n)?SHIM:n;}}));
  return cw.toByteArray();
 }
}
