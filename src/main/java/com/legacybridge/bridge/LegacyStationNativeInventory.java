package com.legacybridge.bridge;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.HexFormat;
import net.minecraft.core.block.entity.TileEntityChest;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.src.IInventory;
import net.minecraft.src.ItemStack;
import net.minecraft.src.TileEntity;
import java.io.File;
import java.util.Objects;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

public final class LegacyStationNativeInventory {
 private static final String BC="cff031cf003e107a16b1f0ed77a6a2fbc9e8cb52cb80806f3c4bc7f122d3901e",NYA="a8611898ca907824f9ccc7c8f6703dfb5642311a614fac2480d8b97eb108f0e2";
 private static final String PIPE="net/danygames2014/buildcraft/block/entity/pipe/PipeBlockEntity",BASE="net/danygames2014/nyalib/capability/block/itemhandler/",PROVIDER=BASE+"ItemHandlerInventoryBlockCapabilityProvider",CAP=BASE+"ItemHandlerInventoryBlockCapability";
 private static final String SELF="com/legacybridge/bridge/LegacyStationNativeInventory",STACK="Lnet/minecraft/src/ItemStack;",INVENTORY="Lnet/minecraft/src/IInventory;",TILE="Lnet/minecraft/src/TileEntity;",WORLD="Lnet/minecraft/core/world/World;";
 private LegacyStationNativeInventory(){}
 public static boolean verifiedBuildcraft(File f){return exact(f,1250370,BC);}
 public static boolean verifiedNya(File f){return exact(f,726760,NYA);}
 private static boolean exact(File f,long bytes,String sha){
  if(f==null||f.length()!=bytes)return false;
  try(var in=Files.newInputStream(f.toPath())){var digest=MessageDigest.getInstance("SHA-256");byte[] data=new byte[65536];long seen=0;for(int n;(n=in.read(data))!=-1;){seen+=n;if(seen>bytes)return false;digest.update(data,0,n);}return seen==bytes&&sha.equals(HexFormat.of().formatHex(digest.digest()));}
  catch(java.io.IOException|java.security.GeneralSecurityException failure){return false;}
 }
 public static byte[] transform(byte[] raw,boolean bc,boolean nya){
  ClassReader reader=new ClassReader(raw);String name=reader.getClassName();
  boolean pipe=bc&&name.equals(PIPE),provider=nya&&name.equals(PROVIDER),cap=nya&&name.equals(CAP);
  if(!pipe&&!provider&&!cap)return raw;
  ClassNode node=new ClassNode();reader.accept(node,0);int changes=0;
  if(pipe||provider){
   for(MethodNode m:node.methods)if(m.name.equals(pipe?"canConnectTo":"getCapability"))for(var i:m.instructions.toArray())if(i instanceof MethodInsnNode c&&c.getOpcode()==Opcodes.INVOKESTATIC&&c.owner.equals("com/legacybridge/bridge/LegacyEngineBridge")&&c.name.equals("getBlockTileEntity")&&c.desc.equals("("+WORLD+"III)"+TILE)){
    c.owner=SELF;c.name="lookup";changes++;
   }
  }else if(cap){
   LegacyStationNativeFurnace.patchCapability(node);
   String methodDesc="("+STACK+"ILnet/modificationstation/stationapi/api/util/math/Direction;)"+STACK;
   LegacyStationIndustryMacerator.patchCapability(node);
   for(MethodNode m:node.methods)if(m.name.equals("insertItem")&&m.desc.equals(methodDesc)){
    if(node.fields.stream().noneMatch(f->f.name.equals("inventory")&&f.desc.equals(INVENTORY)))throw new IllegalStateException("Original source inventory capability field unavailable");
    InsnList code=new InsnList();LabelNode vanilla=new LabelNode();
    code.add(new VarInsnNode(Opcodes.ALOAD,0));code.add(new FieldInsnNode(Opcodes.GETFIELD,CAP,"inventory",INVENTORY));
    code.add(new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"isStockChest","("+INVENTORY+")Z",false));
    code.add(new JumpInsnNode(Opcodes.IFEQ,vanilla));
    code.add(new VarInsnNode(Opcodes.ALOAD,0));code.add(new FieldInsnNode(Opcodes.GETFIELD,CAP,"inventory",INVENTORY));
    code.add(new VarInsnNode(Opcodes.ALOAD,1));code.add(new VarInsnNode(Opcodes.ILOAD,2));
    code.add(new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"insertStockChest","("+INVENTORY+STACK+"I)"+STACK,false));code.add(new InsnNode(Opcodes.ARETURN));
    code.add(vanilla);code.add(new FrameNode(Opcodes.F_SAME,0,null,0,null));m.instructions.insert(code);changes++;
   }
  }
  if(changes!=1)throw new IllegalStateException("Expected one exact source inventory boundary: "+name+" "+changes);
  ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);node.accept(writer);return writer.toByteArray();
 }
 public static TileEntity lookup(World world,int x,int y,int z){
  if(world==null)return null;
  TilePos pos=new TilePos(x,y,z);
  if(!LegacyFarChunkAccess.ensure(world,pos,false))return null;
  var tile=world.getTileEntity(pos);
  var macerator=LegacyStationIndustryMacerator.view(world,pos,tile);if(macerator!=null)return macerator;
  if(tile instanceof TileEntity source)return source;
  var furnace=LegacyStationNativeFurnace.view(world,pos,tile);if(furnace!=null)return furnace;
  if(LegacyWorldBridge.isRemote(world)||tile==null||tile.getClass()!=TileEntityChest.class||world.getBlockType(pos)==null||world.getBlockType(pos).namespaceId()==null||!world.getBlockType(pos).namespaceId().namespace().equals("minecraft"))return null;
  return new StockChest((TileEntityChest)tile);
 }
 private static final class StockChest extends TileEntity implements IInventory {
  private final TileEntityChest chest;
  private boolean live(){return worldObj!=null&&worldObj.getTileEntity(tilePos)==chest;}
  StockChest(TileEntityChest chest){this.chest=chest;worldObj=chest.worldObj;tilePos=chest.tilePos;xCoord=tilePos.x();yCoord=tilePos.y();zCoord=tilePos.z();}
  public int getSizeInventory(){return chest.getContainerSize();}
  public ItemStack getStackInSlot(int slot){return live()?ItemStack.ofLiveInventory(chest.getItem(slot),chest::setChanged):null;}
  public ItemStack decrStackSize(int slot,int amount){return amount>0&&live()?ItemStack.of(chest.removeItem(slot,amount)):null;}
  public void setInventorySlotContents(int slot,ItemStack stack){if(!live())return;if(stack==null)chest.setItem(slot,null);else {var physical=stack.toCore();if(physical!=null)chest.setItem(slot,physical);}}
  public String getInvName(){return chest.getNameTranslationKey();}
  public int getInventoryStackLimit(){return chest.getMaxStackSize();}
  public void onInventoryChanged(){chest.setChanged();}
  public boolean isUseableByPlayer(Player p){return p!=null&&chest.stillValid(p);}
  public boolean canInteractWith(Player p){return isUseableByPlayer(p);}
 }
 public static boolean isStockChest(IInventory inventory){return inventory instanceof StockChest;}
 public static ItemStack insertStockChest(IInventory inventory,ItemStack stack,int slot){
  if(!(inventory instanceof StockChest view)||!view.live()||stack==null||slot<0||slot>=view.chest.getContainerSize())return stack;
  var nativeStack=stack.toCore();if(nativeStack==null||nativeStack.stackSize<=0)return stack;
  var existing=view.chest.getItem(slot);if(existing==nativeStack)return stack;int limit=Math.min(view.chest.getMaxStackSize(),nativeStack.getMaxStackSize());
  if(existing!=null&&(existing.getItem()!=nativeStack.getItem()||existing.getMetadata()!=nativeStack.getMetadata()||!Objects.equals(existing.getData(),nativeStack.getData())))return stack;
  int accepted=Math.min(nativeStack.stackSize,Math.max(0,limit-(existing==null?0:existing.stackSize)));
  if(accepted<=0)return stack;
  if(existing==null){var copy=nativeStack.copy();copy.stackSize=accepted;view.chest.setItem(slot,copy);}
  else {existing.stackSize+=accepted;view.chest.setChanged();}
  int remainder=nativeStack.stackSize-accepted;
  if(remainder<=0)return null;
  var returned=stack.copy();ItemStack.legacyStackCount(returned,remainder);return returned;
 }
}
