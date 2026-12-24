package com.legacybridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.util.HexFormat;
import java.security.MessageDigest;
import net.minecraft.core.world.World;
import net.minecraft.core.enums.EnumDropCause;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.block.Blocks;
import net.minecraft.src.Block;
import net.minecraft.src.ColorizerFoliage;

                                                                            
                                                                           
                                                                       
                                                                                 
public final class LegacyHedgeCompat implements Opcodes {
 private static final String HELPER="com/legacybridge/LegacyHedgeCompat";
 private static final String BLOCK="net/minecraft/src/Block";
 private static final String NATIVE_DROP="(Lnet/minecraft/core/world/World;Lnet/minecraft/core/enums/EnumDropCause;Lnet/minecraft/core/world/pos/TilePosc;ILnet/minecraft/core/block/entity/TileEntity;)[Lnet/minecraft/core/item/ItemStack;";
 private LegacyHedgeCompat(){}
 public static boolean matches(byte[] b){
  try{String name=new ClassReader(b).getClassName();String sha=HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b));
   return name.equals("BlockHedge_Kaevator")&&sha.equals("2bbea9388f9e7d4c3c869f11b022d0f712cf375705f1e1f93136b2beb4ce14f1")
     ||name.equals("mod_Kaevator_Hedges")&&sha.equals("1ec5763b858c9534c929712cd5d5d16442b78289cba171d608d13559938ec049")
     ||name.equals("ItemHedgeShears_Kaevator")&&sha.equals("f5a13a0810a4b6261ece1e0ff455343ff1ae80175e495ea96540ddeb4fcce594");}catch(Exception e){return false;}
 }
 public static byte[] remapMapped(byte[] b){
  ClassReader r=new ClassReader(b);ClassNode c=new ClassNode();r.accept(c,0);
  if(c.name.equals("ItemHedgeShears_Kaevator")){
                                                                            
   int count=0;for(MethodNode m:c.methods)if(m.name.equals("onItemUse"))for(AbstractInsnNode i:m.instructions.toArray())if(i instanceof MethodInsnNode x&&x.getOpcode()==INVOKESTATIC&&x.owner.equals("com/legacybridge/bridge/LegacyEngineBridge")&&x.name.equals("getBlockId")&&x.desc.equals("(Lnet/minecraft/core/world/World;III)I")){x.owner=HELPER;x.name="leafId";count++;}
   if(count!=2)return b;ClassWriter out=new ClassWriter(r,0);c.accept(out);return out.toByteArray();
  }
  if(c.name.equals("mod_Kaevator_Hedges")){
   int all=0,flip=0;for(MethodNode m:c.methods)for(AbstractInsnNode i:m.instructions.toArray())if(i instanceof FieldInsnNode f&&f.getOpcode()==GETFIELD&&f.owner.equals("net/minecraft/src/RenderBlocks")&&f.desc.equals("Z")){
    if(m.name.equals("renderHedgesBlockWithColorMultiplier")&&f.name.equals("renderAllFaces")){
     m.instructions.set(i,new MethodInsnNode(INVOKESTATIC,HELPER,"allFaces","(Ljava/lang/Object;)Z",false));all++;
    }else if(m.name.startsWith("renderHedges")&&f.name.equals("flipTexture")){
     m.instructions.set(i,new MethodInsnNode(INVOKESTATIC,HELPER,"flip","(Ljava/lang/Object;)Z",false));flip++;
    }
   }
   if(all!=6||flip!=4)return b;
   ClassWriter out=new ClassWriter(r,ClassWriter.COMPUTE_MAXS);c.accept(out);return out.toByteArray();
  }
  if(!c.name.equals("BlockHedge_Kaevator")||!c.superName.equals(BLOCK))return b;
  boolean ctor=false,texture=false;
  for(MethodNode m:c.methods){
   if(m.name.equals("<init>")&&m.desc.equals("(II)V"))for(AbstractInsnNode insn:m.instructions.toArray())if(insn instanceof MethodInsnNode x&&x.getOpcode()==INVOKESPECIAL&&x.owner.equals(BLOCK)&&x.name.equals("<init>")&&x.desc.equals("(II)V")){
    m.instructions.insertBefore(x,new FieldInsnNode(GETSTATIC,"net/minecraft/src/Material","leaves","Lnet/minecraft/src/Material;"));
    x.desc="(IILnet/minecraft/src/Material;)V";InsnList tags=new InsnList();tags.add(new VarInsnNode(ALOAD,0));tags.add(new MethodInsnNode(INVOKESTATIC,HELPER,"markLeaves","(L"+BLOCK+";)V",false));m.instructions.insert(x,tags);ctor=true;
   }
   if(m.name.equals("getBlockTextureFromSideAndMetadata")&&m.desc.equals("(II)I")){
    boolean found=false;for(AbstractInsnNode i:m.instructions.toArray())if(i instanceof FieldInsnNode f&&f.name.equals("ignoreUpdates")&&f.desc.equals("Z"))found=true;
    if(!found)return b;
    m.instructions.clear();m.tryCatchBlocks.clear();m.localVariables=null;
    m.instructions.add(new VarInsnNode(ALOAD,0));
    m.instructions.add(new MethodInsnNode(INVOKESTATIC,HELPER,"texture","(L"+BLOCK+";)I",false));
    m.instructions.add(new InsnNode(IRETURN));texture=true;
   }
  }
  if(!ctor||!texture)return b;
                                                                          
  add(c,"idDropped","(ILjava/util/Random;)I",new IntInsnNode(BIPUSH,6),new InsnNode(IRETURN));
  add(c,"quantityDropped","(Ljava/util/Random;)I",new VarInsnNode(ALOAD,1),new MethodInsnNode(INVOKESTATIC,HELPER,"quantity","(Ljava/util/Random;)I",false),new InsnNode(IRETURN));
  add(c,"damageDropped","(I)I",new VarInsnNode(ILOAD,1),new InsnNode(ICONST_3),new InsnNode(IAND),new InsnNode(IRETURN));
  add(c,"getRenderColor","(I)I",new VarInsnNode(ILOAD,1),new MethodInsnNode(INVOKESTATIC,HELPER,"inventoryColor","(I)I",false),new InsnNode(IRETURN));
  add(c,"getBreakResult",NATIVE_DROP,new VarInsnNode(ALOAD,0),new VarInsnNode(ALOAD,1),new VarInsnNode(ALOAD,2),new VarInsnNode(ILOAD,4),
      new MethodInsnNode(INVOKESTATIC,HELPER,"drops","(L"+BLOCK+";Lnet/minecraft/core/world/World;Lnet/minecraft/core/enums/EnumDropCause;I)[Lnet/minecraft/core/item/ItemStack;",false),new InsnNode(ARETURN));
  ClassWriter writer=new ClassWriter(r,ClassWriter.COMPUTE_MAXS);c.accept(writer);return writer.toByteArray();
 }
 private static void add(ClassNode c,String name,String desc,AbstractInsnNode... instructions){
  for(MethodNode m:c.methods)if(m.name.equals(name)&&m.desc.equals(desc))throw new IllegalStateException("duplicate hedge method "+name);
  MethodNode m=new MethodNode(ACC_PUBLIC,name,desc,null,null);for(var i:instructions)m.instructions.add(i);c.methods.add(m);
 }
                                                                           
                                                                         
 private static volatile java.lang.reflect.Field renderAllFaces, flipTexture;
 public static boolean allFaces(Object renderer){return renderFlag(renderer,false);}
 public static boolean flip(Object renderer){return renderFlag(renderer,true);}
 private static boolean renderFlag(Object renderer,boolean flip){
  if(renderer==null)return false;
  try{var f=flip?flipTexture:renderAllFaces;if(f==null){f=renderer.getClass().getDeclaredField(flip?"flipTexture":"renderAllFaces");f.setAccessible(true);if(flip)flipTexture=f;else renderAllFaces=f;}return f.getBoolean(renderer);}catch(ReflectiveOperationException|RuntimeException ignored){return false;}
 }
                                                                           
 public static int leafId(World w,int x,int y,int z){if(w!=null){var b=w.getBlockType(new net.minecraft.core.world.pos.TilePos(x,y,z));if(b==Blocks.LEAVES_PINE||b==Blocks.LEAVES_BIRCH||b==Blocks.LEAVES_OAK_RETRO)return 18;}return com.legacybridge.bridge.LegacyEngineBridge.getBlockId(w,x,y,z);}
 public static void markLeaves(Block b){if(b.handle()!=null)b.handle().withTags(net.minecraft.core.block.tag.BlockTags.MINEABLE_BY_SHEARS);}
 public static int quantity(java.util.Random r){return r.nextInt(20)==0?1:0;}
 public static int inventoryColor(int meta){return (meta&1)==1?ColorizerFoliage.getFoliageColorPine():(meta&2)==2?ColorizerFoliage.getFoliageColorBirch():ColorizerFoliage.getFoliageColorDefault();}
 public static int texture(Block block){
  boolean fast=false;
  try{
   var settings=Class.forName("net.minecraft.client.option.GameSettings",false,LegacyHedgeCompat.class.getClassLoader());
   var option=settings.getField("LEAVES_QUALITY").get(null);
   var quality=option.getClass().getField("value").get(option);fast=quality instanceof Enum<?> q&&q.name().equals("FAST");
  }catch(ReflectiveOperationException|LinkageError ignored){}
                                                                       
  return block.blockIndexInTexture=fast?53:52;
 }
 public static ItemStack[] drops(Block b,World w,EnumDropCause cause,int meta){
  if(cause==EnumDropCause.PICK_BLOCK)return new ItemStack[]{new ItemStack(b.handle(),1,0)};
  int species=meta&3;
                                                                                  
  if(cause==EnumDropCause.SILK_TOUCH){var leaf=species==1?Blocks.LEAVES_PINE:species==2?Blocks.LEAVES_BIRCH:Blocks.LEAVES_OAK;return new ItemStack[]{new ItemStack(leaf,1,0)};}
  if(quantity(w.rand)==0)return new ItemStack[0];
  var sapling=species==1?Blocks.SAPLING_PINE:species==2?Blocks.SAPLING_BIRCH:Blocks.SAPLING_OAK;
  return new ItemStack[]{new ItemStack(sapling,1,0)};
 }
}
