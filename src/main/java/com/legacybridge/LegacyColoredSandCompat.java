package com.legacybridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.security.MessageDigest;
import java.util.HexFormat;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.block.BlockLogicFallingBlock;
import net.minecraft.core.block.tag.BlockTags;
import net.minecraft.core.entity.EntityFallingBlock;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;

                                                                       
                                                                          
                                                                            
                                                                         
public final class LegacyColoredSandCompat {
 public static byte[] remapOriginal(byte[] b){
  ClassReader r=new ClassReader(b);String hash=switch(r.getClassName()){
   case "mod_coloredsand"->"9ffc9b9ae3cc612dbd3f6da791db6a7aaefe18f0cc27dfcd03fb277dd5ba1c6a";
   case "E22_BlockColoredSand"->"3bf3d37266243b3a4dad1bd52fc5be74d31f1a74353243b21d32a402760c8a29";
   case "E22_BlockGlowsand"->"0cb1889dd8ef2dd463735f74e026327c4752cc2174e31e39b59b718402dfe338";
   case "BlockColoredSand"->"04c985471321a29b9aa58b7ab6a91ad1b51334979c10740e8401951220d26d84";
   case "mod_StainedGlass"->"af3af3e3af7cfe5d94fd756e64c0c598d88bcb0af38e55eba4b5f55cf78fca0a";
   case "BlockSands"->"032b46242696059305caf95ec51e766d6e3d81600b51e78503507cdb5cb0c065";
   case "BlockGravels"->"bed9d8409b7721bb0b7affddaf972b9e501afac6494d9f6fa30c4243b81efcbb";
   default->null;};if(hash==null)return b;
  try{
   if(!HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b)).equals(hash))return b;
   ClassNode n=new ClassNode();r.accept(n,0);int count=0;
   for(MethodNode m:n.methods){
    if(n.name.equals("mod_coloredsand")&&m.name.equals("addSmeltingFor"))for(AbstractInsnNode x:m.instructions.toArray())if(x instanceof MethodInsnNode t&&t.getOpcode()==Opcodes.INVOKESTATIC&&t.name.equals("addSmelting")&&t.desc.equals("(IILiz;)V")){t.owner="com/legacybridge/LegacyColoredSandCompat";t.name="addSmelting";t.desc="(IILnet/minecraft/src/ItemStack;)V";count++;}
    if((n.name.equals("BlockColoredSand")||n.name.equals("E22_BlockColoredSand")||n.name.equals("E22_BlockGlowsand"))&&m.name.equals("h")&&m.desc.equals("(Lfd;III)V")){
     m.instructions.clear();m.tryCatchBlocks.clear();if(m.localVariables!=null)m.localVariables.clear();m.instructions.add(new VarInsnNode(Opcodes.ALOAD,1));for(int i=2;i<=4;i++)m.instructions.add(new VarInsnNode(Opcodes.ILOAD,i));m.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyColoredSandCompat",n.name.startsWith("E22_")?"fallE22":"fall","(Lnet/minecraft/core/world/World;III)V",false));m.instructions.add(new InsnNode(Opcodes.RETURN));count++;
    }
    if((n.name.equals("BlockSands")||n.name.equals("BlockGravels"))&&m.name.equals("tryToFall")&&m.desc.equals("(Lfd;III)V")){
     m.instructions.clear();m.tryCatchBlocks.clear();if(m.localVariables!=null)m.localVariables.clear();m.instructions.add(new VarInsnNode(Opcodes.ALOAD,1));for(int i=2;i<=4;i++)m.instructions.add(new VarInsnNode(Opcodes.ILOAD,i));m.instructions.add(new FieldInsnNode(Opcodes.GETSTATIC,n.name,"fallInstantly","Z"));m.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyColoredSandCompat","fallSticky","(Lnet/minecraft/core/world/World;IIIZ)V",false));m.instructions.add(new InsnNode(Opcodes.RETURN));count++;
    }
    if(n.name.equals("mod_StainedGlass")&&m.name.equals("<init>"))for(AbstractInsnNode x:m.instructions.toArray())if(x instanceof FieldInsnNode f&&f.getOpcode()==Opcodes.GETSTATIC&&f.owner.equals("gm")&&f.name.equals("c")&&f.desc.equals("[Lgm;")&&x.getNext() instanceof FieldInsnNode glass&&glass.owner.equals("uu")&&glass.name.equals("N")&&glass.desc.equals("Luu;")&&glass.getNext() instanceof FieldInsnNode id&&id.name.equals("bn")&&id.desc.equals("I")&&id.getNext().getOpcode()==Opcodes.AALOAD){
     AbstractInsnNode load=id.getNext();AbstractInsnNode c=load.getNext();if(c.getOpcode()!=Opcodes.ICONST_1||!(c.getNext() instanceof MethodInsnNode ctor)||!ctor.owner.equals("iz")||!ctor.desc.equals("(Lgm;I)V"))continue;
     m.instructions.remove(x);m.instructions.remove(id);m.instructions.remove(load);ctor.desc="(Luu;I)V";count++;
    }
   }
   if(count!=1){Logger.warn("[ColoredSand] exact source patch rejected, sites "+n.name+" "+count);return b;}
   ClassWriter w=new ClassWriter(ClassWriter.COMPUTE_MAXS);n.accept(w);return w.toByteArray();
  }catch(Exception e){Logger.warn("[ColoredSand] exact source patch rejected "+e);return b;}
 }
 public static void addSmelting(int id,int meta,net.minecraft.src.ItemStack out){
  var owner=BridgeRuntime.ownerOfClass("mod_coloredsand");
  BridgeRuntime.shimAddSmeltingWithDamage(owner==null?null:owner.classLoader,id,meta,out);
 }
 public static void fallE22(World w,int x,int y,int z){
  TilePos p=new TilePos(x,y,z);if(w.isClientSide||y<0||!net.minecraft.src.BlockLegacyFalling.canFallBelow(w,x,y-1,z))return;
  Block<?> b=w.getBlockType(p);if(b==Blocks.AIR)return;
  int meta=w.getBlockData(p);
  if(BlockLogicFallingBlock.fallInstantly||!w.areBlocksLoaded(x-32,y-32,z-32,x+32,y+32,z+32)){
   w.setBlockTypeNotify(p,Blocks.AIR);while(y>0&&net.minecraft.src.BlockLegacyFalling.canFallBelow(w,x,y-1,z))y--;
   if(y>0)w.setBlockTypeDataNotify(new TilePos(x,y,z),b,meta);
  }else{
   EntityFallingBlock e=new EntityFallingBlock(w,x+.5,y+.5,z+.5,b.id(),meta,null);
   e.fallChecker=(world,carried,dest)->net.minecraft.src.BlockLegacyFalling.canFallBelow(world,dest.x(),dest.y(),dest.z());
   if(w.entityJoinedWorld(e)){w.setBlockTypeNotify(p,Blocks.AIR);e.hasRemovedBlock=true;}
  }
 }
 private static boolean falling(World w, TilePos p){Block<?> b=w.getBlockType(p);return b==Blocks.AIR||b.hasTag(BlockTags.PLACE_OVERWRITES);}
 public static void fallSticky(World w,int x,int y,int z,boolean instant){
  for(int[] d:new int[][]{{0,-1,0},{0,1,0},{0,0,1},{1,0,0},{0,0,-1},{-1,0,0}})if(w.getBlockType(new TilePos(x+d[0],y+d[1],z+d[2]))!=Blocks.AIR)return;
  fall0(w,x,y,z,instant);
 }
 public static void fall(World w,int x,int y,int z){fall0(w,x,y,z,BlockLogicFallingBlock.fallInstantly);}
 private static void fall0(World w,int x,int y,int z,boolean instant){
  TilePos p=new TilePos(x,y,z);if(y<0||!falling(w,new TilePos(x,y-1,z)))return;
  Block<?> b=w.getBlockType(p);int meta=w.getBlockData(p);
  if(instant||!w.areBlocksLoaded(new TilePos(x-32,y-32,z-32),new TilePos(x+32,y+32,z+32))){
   w.setBlockTypeNotify(p,Blocks.AIR);while(p.y()>0&&falling(w,new TilePos(x,p.y()-1,z)))p.down();if(p.y()>0)w.setBlockTypeDataNotify(p,b,meta);
  }else w.entityJoinedWorld(new EntityFallingBlock(w,x+.5,y+.5,z+.5,b.id(),meta,null));
 }
}
