package com.legacybridge;
import java.security.MessageDigest;
import java.util.HexFormat;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.block.entity.TileEntityFurnace;
import net.minecraft.core.world.pos.TilePos;
import org.objectweb.asm.*;import org.objectweb.asm.tree.*;
                                                                            
                                                                             
                                                                              
public final class LegacyMagicChestFurnaceCompat {
 private static final String SELF="com/legacybridge/LegacyMagicChestFurnaceCompat";
 private static final String FURNACE="net/minecraft/core/block/entity/TileEntityFurnace";
 private static final String STACK="net/minecraft/src/ItemStack";
 public static TileEntityFurnace[] adjacentFurnaces(TileEntity chest){
  TileEntityFurnace[] found=new TileEntityFurnace[4];if(chest==null||chest.worldObj==null||chest.tilePos==null)return found;
  var w=chest.worldObj;var p=chest.tilePos;if(w.isClientSide||w.getTileEntity(p)!=chest||hasUnsupportedChestStacks(chest))return found;
                                             
  int[][] steps={{1,0},{-1,0},{0,1},{0,-1}};
  for(int i=0;i<steps.length;i++){
    var q=new TilePos(p.x()+steps[i][0],p.y(),p.z()+steps[i][1]);if(!w.isBlockLoaded(q))continue;
    var adjacent=w.getTileEntity(q);
                                                                             
                                                                   
    if(adjacent!=null&&adjacent.getClass()==chest.getClass()&&hasUnsupportedChestStacks(adjacent))return new TileEntityFurnace[4];
    if(adjacent instanceof TileEntityFurnace f&&!hasUnsupportedFurnaceStacks(f))found[i]=f;
  }
  return found;
 }
 private static boolean unsupported(net.minecraft.core.item.ItemStack s){
  return s!=null&&s.getData()!=null&&!s.getData().getValues().isEmpty();
 }
 private static boolean hasUnsupportedChestStacks(TileEntity chest){
  if(!(chest instanceof net.minecraft.src.IInventory v))return true;
  try{for(int i=0;i<v.getSizeInventory();i++){var stack=v.getStackInSlot(i);if(stack!=null&&unsupported(stack.toCore()))return true;}return false;}catch(RuntimeException|LinkageError failure){return true;}
 }
 private static boolean hasUnsupportedFurnaceStacks(TileEntityFurnace furnace){
  for(int i=0;i<furnace.getContainerSize();i++)if(unsupported(furnace.getItem(i)))return true;
  return false;
 }
 public static net.minecraft.src.ItemStack getStack(TileEntityFurnace furnace,int slot){
  var s=furnace.getItem(slot);return s==null?null:net.minecraft.src.ItemStack.of(s);
 }
 public static void setStack(TileEntityFurnace furnace,int slot,net.minecraft.src.ItemStack stack){furnace.setItem(slot,stack==null?null:stack.toCore());}
 public static byte[] remapOriginal(byte[] bytes){
  ClassReader cr=new ClassReader(bytes);
  if(!cr.getClassName().equals("EasyChest_ItemFurnaceSoftware"))return bytes;
  try{if(!"3e13711bcb8e12857f9cac5e62c118403c76e864cea46e2aec2d326f70ba9517".equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes))))return bytes;}catch(Exception e){return bytes;}
  var node=new ClassNode();cr.accept(node,0);
  for(var m:node.methods){
   if(m.name.equals("searchFurnace")&&m.desc.equals("(LEasyChest_TileEntityEasyChest;)V")){
    m.instructions.clear();m.localVariables=null;m.tryCatchBlocks.clear();
    m.instructions.add(new VarInsnNode(Opcodes.ALOAD,1));
    m.instructions.add(new VarInsnNode(Opcodes.ALOAD,1));
    m.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"adjacentFurnaces","(Lnet/minecraft/core/block/entity/TileEntity;)[L"+FURNACE+";",false));
    m.instructions.add(new FieldInsnNode(Opcodes.PUTFIELD,"EasyChest_TileEntityEasyChest","majorSoftwareData","Ljava/lang/Object;"));
    m.instructions.add(new InsnNode(Opcodes.RETURN));
    m.maxStack=2;m.maxLocals=2;
    continue;
   }
   for(var i:m.instructions.toArray()){
    if(i instanceof FieldInsnNode f&&f.owner.equals("sk")&&f.desc.equals("I")&&(f.name.equals("a")||f.name.equals("c"))){
      f.owner=FURNACE;f.name=f.name.equals("a")?"currentBurnTime":"currentCookTime";
    }else if(i instanceof MethodInsnNode c&&c.owner.equals("sk")){
      if(c.name.equals("f_")&&c.desc.equals("(I)Liz;"))m.instructions.set(c,new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"getStack","(L"+FURNACE+";I)L"+STACK+";",false));
      else if(c.name.equals("a")&&c.desc.equals("(ILiz;)V"))m.instructions.set(c,new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"setStack","(L"+FURNACE+";IL"+STACK+";)V",false));
    }
   }
  }
  var cw=new ClassWriter(0);node.accept(cw);return cw.toByteArray();
 }
}
