package com.legacybridge;

import java.security.MessageDigest;
import java.util.HexFormat;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;




public final class LegacyMagicChestMiningCompat {
 private static final String SELF="com/legacybridge/LegacyMagicChestMiningCompat";
 private static final String SOURCE="EasyChest_ItemMiningSoftware";
 public static boolean ownsWorld(TileEntity tile){
  return tile!=null&&"EasyChest_TileEntityEasyChest".equals(tile.getClass().getName())&&tile.worldObj!=null&&tile.tilePos!=null&&!tile.worldObj.isClientSide&&tile.worldObj.getTileEntity(tile.tilePos)==tile;
 }
 public static float hardness(World w,int x,int y,int z){return w.getBlockType(new TilePos(x,y,z)).getHardness();}
 private static void effect(World world,int x,int y,int z,int id,int data,boolean destroy){
  if(net.fabricmc.loader.api.FabricLoader.getInstance().getEnvironmentType()!=net.fabricmc.api.EnvType.CLIENT)return;
  try{Class.forName("com.legacybridge.client.LegacyMagicMiningClient").getMethod("effect",World.class,int.class,int.class,int.class,int.class,int.class,boolean.class).invoke(null,world,x,y,z,id,data,destroy);}
  catch(ReflectiveOperationException|LinkageError ignored){}
 }
 public static void hit(World w,int x,int y,int z,int side){effect(w,x,y,z,side,0,false);}
 public static void destroy(World w,int x,int y,int z,int id,int data){effect(w,x,y,z,id,data,true);}
 private static boolean minecraft(MethodInsnNode c){return c.owner.equals("ModLoader")&&c.name.equals("getMinecraftInstance")&&c.desc.equals("()Lnet/minecraft/client/Minecraft;");}
 public static byte[] remapOriginal(byte[] b){
  ClassReader r=new ClassReader(b);if(!SOURCE.equals(r.getClassName()))return b;
  try{
   if(!"e45c4e3bf847428957a2baafd72284cf65b9d233b80b2c46085765dfd5fc0ca7".equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b))))return b;
   var n=new ClassNode();r.accept(n,0);int world=0,particles=0,hardness=0,hit=0,destroy=0;
   for(var m:n.methods)if(m.name.equals("update")&&m.desc.equals("(LEasyChest_TileEntityEasyChest;)V")){
    var ok=new LabelNode();InsnList prefix=new InsnList();prefix.add(new VarInsnNode(Opcodes.ALOAD,1));
    prefix.add(new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"ownsWorld","(Lnet/minecraft/core/block/entity/TileEntity;)Z",false));
    prefix.add(new JumpInsnNode(Opcodes.IFNE,ok));prefix.add(new InsnNode(Opcodes.RETURN));prefix.add(ok);prefix.add(new FrameNode(Opcodes.F_SAME,0,null,0,null));m.instructions.insert(prefix);
    for(var i:m.instructions.toArray()){
     if(i instanceof MethodInsnNode c&&minecraft(c)&&i.getNext() instanceof FieldInsnNode f&&f.owner.equals("net/minecraft/client/Minecraft")){
      if(f.name.equals("f")&&f.desc.equals("Lfd;")){
       m.instructions.set(c,new VarInsnNode(Opcodes.ALOAD,1));m.instructions.set(f,new FieldInsnNode(Opcodes.GETFIELD,"EasyChest_TileEntityEasyChest","d","Lfd;"));world++;
      }else if(f.name.equals("j")&&f.desc.equals("Ldn;")){
       m.instructions.set(c,new VarInsnNode(Opcodes.ALOAD,2));m.instructions.remove(f);particles++;
      }
     }else if(i instanceof FieldInsnNode f&&f.owner.equals("uu")&&f.name.equals("bo")&&f.desc.equals("F")&&i.getPrevious() instanceof VarInsnNode v&&v.getOpcode()==Opcodes.ALOAD&&v.var==6){


      InsnList p=new InsnList();p.add(new VarInsnNode(Opcodes.ALOAD,2));p.add(new VarInsnNode(Opcodes.ILOAD,3));p.add(new VarInsnNode(Opcodes.ILOAD,4));p.add(new InsnNode(Opcodes.ICONST_1));p.add(new InsnNode(Opcodes.IADD));p.add(new VarInsnNode(Opcodes.ILOAD,5));m.instructions.insertBefore(v,p);m.instructions.remove(v);m.instructions.set(f,new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"hardness","(Lfd;III)F",false));hardness++;
     }else if(i instanceof MethodInsnNode c&&c.owner.equals("dn")&&c.name.equals("a")){
      if(c.desc.equals("(IIII)V")){m.instructions.set(c,new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"hit","(Lfd;IIII)V",false));hit++;}
      if(c.desc.equals("(IIIII)V")){m.instructions.set(c,new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"destroy","(Lfd;IIIII)V",false));destroy++;}
     }
    }
   }
   if(world!=1||particles!=2||hardness!=1||hit!=1||destroy!=1)throw new IllegalStateException("unexpected exact mining shape");
   var cw=new ClassWriter(0);n.accept(cw);Logger.info("[MagicChest] original Mining Software uses native tile world/hardness");return cw.toByteArray();
  }catch(Exception e){Logger.warn("[MagicChest] exact mining patch refused: "+e);return b;}
 }
}
