package com.legacybridge;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
                                                                              
public final class LegacyWecraftCompat {
 public static boolean block(String mod,Object shim){return "wecraft".equals(mod)&&shim!=null&&java.util.Set.of("BlockWtConveyorBelt","BlockWtDrillHead","BlockWtDrill","BlockWtGitter","BlockWtGrill","BlockWtSensorArrow","BlockWtSensorFire","BlockWtSensorTime","BlockWtWaterMaker").contains(shim.getClass().getName());}
 public static boolean hidden(LegacyContentRegistry.PendingBlock p){return p!=null&&block(p.modId,p.shimBlock)&&p.shimBlock.getClass().getName().equals("BlockWtDrillHead");}
 public static boolean hiddenItem(LegacyContentRegistry.PendingItem p){return p!=null&&"wecraft".equals(p.modId)&&p.shimItem instanceof net.minecraft.src.ItemBlock item&&LegacyContentRegistry.blocks().stream().anyMatch(b->hidden(b)&&b.legacyId==item.getBlockID());}
 public static boolean stockArt(String mod,Object shim,int index){
  if(!block(mod,shim))return false;
  return switch(shim.getClass().getName()){
   case "BlockWtDrillHead"->index==22;
   case "BlockWtDrill"->index==25;
   case "BlockWtGrill"->index==45||index==62;
   case "BlockWtSensorArrow"->index==114;
   case "BlockWtSensorFire","BlockWtWaterMaker"->index==5||index==6;
   case "BlockWtSensorTime"->index==4;
   default->false;
  };
 }
 public static boolean nonCube(Object block){return block!=null&&java.util.Set.of("BlockWtConveyorBelt","BlockWtDrillHead","BlockWtGitter").contains(block.getClass().getName());}
 public static boolean sensor(Object block){if(block==null)return false;String n=block.getClass().getName();return n.equals("BlockWtSensorFire")||n.equals("BlockWtSensorTime");}
                                                                       
                                                                        
                                                                               
 public static boolean burnerNeighbor(Object logic,World world,net.minecraft.core.world.pos.TilePosc pos){
  if(logic==null||!logic.getClass().getName().equals("BlockWtGrill")||world.isClientSide)return false;
  boolean powered=world.hasNeighborSignal(pos),previous=(world.getBlockData(pos)&1)!=0;
  if(powered==previous)return false;
  int data=world.getBlockData(pos);
  world.setBlockData(pos,powered?data|1:data&~1);
  if(!powered){
   var above=new TilePos(pos.x(),pos.y()+1,pos.z());
   if(world.getBlockType(above)==VanillaBlocks.byLegacyId(51))world.setBlockTypeNotify(above,net.minecraft.core.block.Blocks.AIR);
   return true;
  }
  return false;
 }
                                                                              
                                                                              
 public static void drillDrop(net.minecraft.src.Block legacy,World world,int x,int outputY,int z,int meta,int minedY){
  var mined=new TilePos(x,minedY,z);var output=new TilePos(x,outputY,z);var actual=world.getBlockType(mined);
  if(actual==null)return;
  if("minecraft".equals(actual.namespaceId().namespace())){
   var drops=actual.getBreakResult(world,net.minecraft.core.enums.EnumDropCause.PROPER_TOOL,mined,meta,world.getTileEntity(mined));
   if(drops!=null)for(var d:drops)if(d!=null&&d.stackSize>0)world.dropItem(output,d.copy());
  }else if(legacy!=null)legacy.dropBlockAsItem(world,x,outputY,z,meta);
 }
 public static byte[] remapOriginal(byte[] data){
  ClassReader reader=new ClassReader(data);if(!reader.getClassName().equals("BlockWtDrill"))return data;
  try{if(!"82d851f788d1c1cf5058f00d50ad8a8b0afdc8d61f2fcb9d7aa6d8c6a591921e".equals(java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(data))))return data;}catch(Exception e){return data;}
  ClassNode c=new ClassNode();reader.accept(c,0);
  for(MethodNode m:c.methods)if(m.name.equals("b")&&m.desc.equals("(Lfd;IIILjava/util/Random;)V"))for(AbstractInsnNode i:m.instructions.toArray())if(i instanceof MethodInsnNode call&&call.owner.equals("uu")&&call.name.equals("g")&&call.desc.equals("(Lfd;IIII)V")){
                                                                
   m.instructions.insertBefore(i,new VarInsnNode(Opcodes.ILOAD,6));m.instructions.set(i,new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyWecraftCompat","drillDrop","(Luu;Lfd;IIIII)V",false));
  }
  ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(writer);return writer.toByteArray();
 }
}
