package com.legacybridge;
                                                                          
                                                                        
public final class LegacyUsefulTntCompat {
 private static java.io.File checkedJar;
 private static boolean verified;
 public static boolean cube(LegacyContentRegistry.PendingBlock p){
  if(p==null||!"usefultnt".equals(p.modId)||p.shimBlock==null||!"usefulTNT.BlockCubeTNT".equals(p.shimBlock.getClass().getName()))return false;
  var owner=BridgeRuntime.ownerOfClass("mod_usefulTNT");if(owner==null)return false;
  synchronized(LegacyUsefulTntCompat.class){if(!owner.jar.equals(checkedJar)){
   checkedJar=owner.jar;verified=false;
   try(var zip=LegacyArchiveLayout.open(owner.jar)){
    String root=owner.classRoot==null?"":owner.classRoot;
    var a=zip.getEntry(root+"mod_usefulTNT.class");var b=zip.getEntry(root+"usefulTNT/BlockCubeTNT.class");if(a!=null&&b!=null){
    verified="7d314b44608a5e39bb23bdeee12dd0374768c15b2b8bf4a88d025b5f5d3f94f6".equals(LegacyArchiveCache.hex(LegacyArchiveCache.newDigest().digest(LegacyArchiveLayout.readClass(zip,a))))&&
    "aef0dc7924ba0070d01de4e40dc3661781061e1ff1548799e0ce30706c69994c".equals(LegacyArchiveCache.hex(LegacyArchiveCache.newDigest().digest(LegacyArchiveLayout.readClass(zip,b))));}
   }catch(Exception e){Logger.warn("[usefultnt] cube variants "+e);}
  }return verified;}
 }
 public static boolean tnt(net.minecraft.src.Block block){return block!=null&&(block==net.minecraft.src.Block.tnt||block instanceof net.minecraft.src.BlockTNT);}
                                                                                                                                                                                             
 public static boolean betaOre(net.minecraft.src.Block b){return b==net.minecraft.src.Block.bedrock||b==net.minecraft.src.Block.oreGold||b==net.minecraft.src.Block.oreIron||b==net.minecraft.src.Block.oreCoal||b==net.minecraft.src.Block.oreLapis||b==net.minecraft.src.Block.oreDiamond;}
 private record ContainerAt(net.minecraft.core.world.World world,net.minecraft.core.world.pos.TilePos pos,net.minecraft.core.block.entity.TileEntityDispenser tile){}
 private static final ThreadLocal<ContainerAt> clusterContents=new ThreadLocal<>();
 private static net.minecraft.core.block.entity.TileEntityDispenser dispenser(net.minecraft.core.world.World world,int x,int y,int z){
  var pos=new net.minecraft.core.world.pos.TilePos(x,y,z);var saved=clusterContents.get();
  if(saved!=null&&saved.world()==world&&saved.pos().equals(pos))return saved.tile();
  var tile=world.getTileEntity(pos);return tile instanceof net.minecraft.core.block.entity.TileEntityDispenser d?d:null;
 }
 public static boolean openCluster(net.minecraft.core.world.World world,int x,int y,int z,net.minecraft.core.entity.player.Player p){
  if(world.isClientSide)return true;var d=dispenser(world,x,y,z);if(d==null)return false;p.displayDispenserScreen(d);return true;
 }
 public static void clusterPower(net.minecraft.src.Block block,net.minecraft.core.world.World world,int x,int y,int z,int neighbor){
  if(world.isClientSide)return;var pos=new net.minecraft.core.world.pos.TilePos(x,y,z);
  if(world.getBlockType(pos)!=block.handle()||!world.hasNeighborSignal(pos))return;
  var tile=dispenser(world,x,y,z);var old=clusterContents.get();clusterContents.set(new ContainerAt(world,pos,tile));
  try{world.setBlockTypeNotify(pos,net.minecraft.core.block.Blocks.AIR);}finally{if(old==null)clusterContents.remove();else clusterContents.set(old);}
 }
 public static net.minecraft.core.block.entity.TileEntityDispenser clusterTile(net.minecraft.core.world.World world,int x,int y,int z){return dispenser(world,x,y,z);}
 public static int clusterSize(net.minecraft.core.block.entity.TileEntityDispenser d){return d.getContainerSize();}
 public static net.minecraft.src.ItemStack clusterStack(net.minecraft.core.block.entity.TileEntityDispenser d,int slot){var stack=d.getItem(slot);return stack==null?null:LegacyCompat.stackOf(stack.copy());}
 public static byte[] remapOriginal(byte[] data){
  var reader=new org.objectweb.asm.ClassReader(data);String type=reader.getClassName();
  String expected=switch(type){
   case "usefulTNT/BlockTNTRapper"->"dd677565413e257425bdc957a95f0c5023d64a2407d43d803b6e76d3569fcae0";
   case "usefulTNT/ItemTNTLauncher"->"a86c6674918d0b3fa67fac196b58f7082080c2e2a7e9fe9bcaaef70f8be3667d";
   case "usefulTNT/EntityClusterBomb"->"46af3cf8b885bed1143dd7c87f9a43c88ceb69b82c8f8806634210013ca9c46c";
   case "usefulTNT/ExplosionWeathering"->"066a0ee10709f6c7356d5a94d2b195d8cd64e5c7a3059b8fe6531ae21eb19b93";
   case "usefulTNT/BlockClusterBomb"->"1213cd772cf7221480a1dcd577732a1e4fac33d7df16057c0e263a58d9259231";
   default->null;};
  if(expected==null||!expected.equals(LegacyArchiveCache.hex(LegacyArchiveCache.newDigest().digest(data))))return data;
  var c=new org.objectweb.asm.tree.ClassNode();reader.accept(c,0);
  String self="com/legacybridge/LegacyUsefulTntCompat";
  int changed=0;
  if(type.equals("usefulTNT/BlockTNTRapper")){
   if(!"ah".equals(reader.getSuperName()))return data;c.superName="net/minecraft/src/BlockTNT";
   for(var m:c.methods)for(var i:m.instructions.toArray())if(i instanceof org.objectweb.asm.tree.MethodInsnNode call&&call.owner.equals("ah")&&call.name.equals("<init>")&&call.desc.equals("(II)V")){call.owner=c.superName;changed++;}
   if(changed!=1)return data;
  }else if(type.equals("usefulTNT/BlockClusterBomb")){
   for(var m:c.methods){
    if(m.name.equals("a")&&m.desc.equals("(Lfd;IIILgs;)Z")){
     m.instructions.clear();m.localVariables=null;m.tryCatchBlocks.clear();
     m.instructions.add(new org.objectweb.asm.tree.VarInsnNode(25,1));for(int idx=2;idx<=4;idx++)m.instructions.add(new org.objectweb.asm.tree.VarInsnNode(21,idx));m.instructions.add(new org.objectweb.asm.tree.VarInsnNode(25,5));
     m.instructions.add(new org.objectweb.asm.tree.MethodInsnNode(184,self,"openCluster","(Lfd;IIILgs;)Z",false));m.instructions.add(new org.objectweb.asm.tree.InsnNode(172));changed++;
    }else if(m.name.equals("b")&&m.desc.equals("(Lfd;IIII)V")){
     m.instructions.clear();m.localVariables=null;m.tryCatchBlocks.clear();
     m.instructions.add(new org.objectweb.asm.tree.VarInsnNode(25,0));m.instructions.add(new org.objectweb.asm.tree.VarInsnNode(25,1));for(int idx=2;idx<=5;idx++)m.instructions.add(new org.objectweb.asm.tree.VarInsnNode(21,idx));
     m.instructions.add(new org.objectweb.asm.tree.MethodInsnNode(184,self,"clusterPower","(Luu;Lfd;IIII)V",false));m.instructions.add(new org.objectweb.asm.tree.InsnNode(177));changed++;
    }else if(m.name.equals("addBlocksToEntity")){
     for(var i:m.instructions.toArray())if(i instanceof org.objectweb.asm.tree.MethodInsnNode call){
      String name=null,desc=null;
      if(call.owner.equals("fd")&&call.name.equals("b")&&call.desc.equals("(III)Low;")){name="clusterTile";desc="(Lfd;III)Laz;";}
      if(call.owner.equals("az")&&call.name.equals("a")&&call.desc.equals("()I")){name="clusterSize";desc="(Laz;)I";}
      if(call.owner.equals("az")&&call.name.equals("f_")&&call.desc.equals("(I)Liz;")){name="clusterStack";desc="(Laz;I)Liz;";}
      if(name!=null){m.instructions.set(call,new org.objectweb.asm.tree.MethodInsnNode(184,self,name,desc,false));changed++;}
     }
    }
   }
   if(changed!=5){Logger.warn("[usefultnt] cluster raw patch expected 5, got "+changed);return data;}
  }else{
   String checkType=type.equals("usefulTNT/ExplosionWeathering")?"mt":"ah";
   for(var m:c.methods)for(var i:m.instructions.toArray())if(i instanceof org.objectweb.asm.tree.TypeInsnNode t&&t.getOpcode()==193&&t.desc.equals(checkType)){
    m.instructions.set(t,new org.objectweb.asm.tree.MethodInsnNode(184,self,checkType.equals("mt")?"betaOre":"tnt","(Luu;)Z",false));changed++;
   }
   if(changed!=1)return data;
  }
  var writer=new org.objectweb.asm.ClassWriter(org.objectweb.asm.ClassWriter.COMPUTE_MAXS);c.accept(writer);return writer.toByteArray();
 }
}
