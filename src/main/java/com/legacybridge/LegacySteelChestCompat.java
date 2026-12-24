package com.legacybridge;

import java.util.IdentityHashMap;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import com.mojang.nbt.tags.CompoundTag;
import java.util.HexFormat;
import java.util.zip.ZipFile;
import java.security.MessageDigest;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.block.Block;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePosc;
import net.minecraft.core.player.inventory.container.Container;
import net.minecraft.src.IInventory;

                                                                             
                                                                             
                                                                             
                                                                          
public final class LegacySteelChestCompat {
 private record Exact(Block<?> block,Class<?> tile){}
 private static final IdentityHashMap<Object,Exact> exact=new IdentityHashMap<>();
 private LegacySteelChestCompat(){}
 private static boolean hash(ZipFile zip,String path,String expected)throws Exception {
  var entry=zip.getEntry(path);if(entry==null)return false;
  try(var in=zip.getInputStream(entry)){return expected.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(in.readAllBytes())));}
 }
 private static synchronized Exact resolve(Object shim){
  if(shim==null||!"BlockSteelchest".equals(shim.getClass().getName()))return null;
  var cached=exact.get(shim);if(cached!=null)return cached;
  var pending=LegacyContentRegistry.blockOf(shim);
  if(pending==null||!pending.registered||!(pending.btaBlock instanceof Block<?> b)||b.asItem()==null)return null;
  for(var c:LegacyModManager.loaded()){
   if(!c.active()||!c.entryClasses.contains("mod_Steelchest")||c.classLoader!=shim.getClass().getClassLoader()||!c.id.equals(pending.modId))continue;
   try(var zip=new ZipFile(c.jar)){
    String root=c.classRoot==null?"":c.classRoot;
    if(!hash(zip,root+"mod_Steelchest.class","c7fb368a4fd9fac8de35fe90be44e5fc531940b50557a294821c340223ef91e8")
    ||!hash(zip,root+"BlockSteelchest.class","b2ef310544b8152e4b70b59259859e4f00e84fdf3d219d8471d6355072e6fd76")
    ||!hash(zip,root+"TileEntitySteelchest.class","b922cad25e4622a759b02a1fd1f347da9a5c04c3c44b42d2738869b71bee1ffc"))continue;
    Class<?> mod=Class.forName("mod_Steelchest",false,c.classLoader);
    if(mod.getField("steelchest").get(null)!=shim)continue;
    var r=new Exact(b,Class.forName("TileEntitySteelchest",false,c.classLoader));exact.put(shim,r);return r;
   }catch(Exception|LinkageError ignored){}
  }
  return null;
 }
                                                                           
                                                                            
 private static final String EXT="LegacyBridgeNativeStack";
 public static CompoundTag writeOriginal(net.minecraft.src.ItemStack s,CompoundTag tag){
  s.writeToNBT(tag);var core=s.toCore();
  if(core!=null&&core.stackSize>0)tag.putCompound(EXT,core.writeToNBT(new CompoundTag()));
  return tag;
 }
 public static net.minecraft.src.ItemStack readOriginal(CompoundTag tag){
  var old=new net.minecraft.src.ItemStack(tag);
  if(tag.containsKey(EXT))try{
   var core=ItemStack.readItemStackFromNbt(tag.getCompound(EXT));
   if(core!=null&&core.stackSize==old.stackSize&&core.getMetadata()==old.itemDamage){
    var result=net.minecraft.src.ItemStack.of(core);
    if(result.itemID==old.itemID||old.itemID>=30000)return result;
   }
  }catch(RuntimeException malformed){Logger.warn("[steelchest] invalid native stack sidecar; keeping original fields");}
  return old;
 }
 public static net.minecraft.src.ItemStack copyDrop(net.minecraft.src.ItemStack source,int count){
  var copy=source.copy();copy.stackSize=count;return copy;
 }
 private static final String HELPER="com/legacybridge/LegacySteelChestCompat";
 public static byte[] remapOriginal(byte[] b){
  try{
   ClassReader r=new ClassReader(b);String name=r.getClassName();
   String expected=switch(name){case "TileEntitySteelchest" -> "b922cad25e4622a759b02a1fd1f347da9a5c04c3c44b42d2738869b71bee1ffc";case "BlockSteelchest" -> "b2ef310544b8152e4b70b59259859e4f00e84fdf3d219d8471d6355072e6fd76";default -> "";};
   if(expected.isEmpty()||!expected.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b))))return b;
   ClassNode c=new ClassNode();r.accept(c,0);int writes=0,reads=0,drops=0;
   for(MethodNode m:c.methods)for(AbstractInsnNode i:m.instructions.toArray())if(i instanceof MethodInsnNode x&&x.owner.equals("iz")){
    if(name.equals("TileEntitySteelchest")&&x.name.equals("a")&&x.desc.equals("(Lnu;)Lnu;")){
     m.instructions.set(x,new MethodInsnNode(Opcodes.INVOKESTATIC,HELPER,"writeOriginal","(Liz;Lnu;)Lnu;",false));writes++;
    }else if(name.equals("TileEntitySteelchest")&&x.name.equals("<init>")&&x.desc.equals("(Lnu;)V")){
     var load=x.getPrevious();var dup=load.getPrevious();var nw=dup.getPrevious();
     if(load.getOpcode()!=Opcodes.ALOAD||dup.getOpcode()!=Opcodes.DUP||!(nw instanceof TypeInsnNode t)||t.getOpcode()!=Opcodes.NEW||!t.desc.equals("iz"))return b;
     m.instructions.remove(nw);m.instructions.remove(dup);m.instructions.set(x,new MethodInsnNode(Opcodes.INVOKESTATIC,HELPER,"readOriginal","(Lnu;)Liz;",false));reads++;
    }else if(name.equals("BlockSteelchest")&&x.name.equals("<init>")&&x.desc.equals("(III)V")){
     var meta=x.getPrevious();var source2=meta.getPrevious();var count=source2.getPrevious();var id=count.getPrevious();var source=id.getPrevious();var dup=source.getPrevious();var nw=dup.getPrevious();
     if(!(nw instanceof TypeInsnNode t)||!t.desc.equals("iz")||t.getOpcode()!=Opcodes.NEW||dup.getOpcode()!=Opcodes.DUP||!(source instanceof VarInsnNode a)||!(source2 instanceof VarInsnNode a2)||a.var!=a2.var||!(id instanceof FieldInsnNode f)||!f.owner.equals("iz")||!f.name.equals("c")||count.getOpcode()!=Opcodes.ILOAD||!(meta instanceof MethodInsnNode mm)||!mm.owner.equals("iz"))return b;
     m.instructions.remove(nw);m.instructions.remove(dup);m.instructions.remove(id);m.instructions.remove(source2);m.instructions.remove(meta);m.instructions.set(x,new MethodInsnNode(Opcodes.INVOKESTATIC,HELPER,"copyDrop","(Liz;I)Liz;",false));drops++;
    }
   }
   if(name.equals("TileEntitySteelchest")?(writes!=1||reads!=1||drops!=0):(drops!=1||writes!=0||reads!=0))return b;
   ClassWriter out=new ClassWriter(r,ClassWriter.COMPUTE_MAXS);c.accept(out);return out.toByteArray();
  }catch(Exception e){Logger.warn("[steelchest] exact source remap: "+e);return b;}
 }
 private static boolean near(Player p,World world,TilePosc pos){
  if(p==null||p.world!=world||p.removed||!p.isAlive())return false;
  double dx=p.x-(pos.x()+.5),dy=p.y-(pos.y()+.5),dz=p.z-(pos.z()+.5);
  double d=dx*dx+dy*dy+dz*dz;return Double.isFinite(d)&&d<=64;
 }
 public static Boolean open(Object shim, World world, TilePosc pos, Player player) {
  if(world==null||world.isClientSide||player==null)return null;
  var e=resolve(shim);if(e==null)return null;
  try {
                                                                                       
   String type=player.getClass().getName();
   if(!"net.minecraft.server.entity.player.PlayerServer".equals(type)&&!"net.minecraft.client.entity.player.PlayerLocal".equals(type))return null;
   var tile=world.getTileEntity(pos);
   if(player.world!=world||player.removed||!player.isAlive()||world.getBlockType(pos)!=e.block()||tile==null||tile.getClass()!=e.tile()||!(tile instanceof IInventory inv)||inv.getSizeInventory()!=54||!near(player,world,pos))return false;
   if(type.startsWith("net.minecraft.server.")&&player.getClass().getField("playerNetServerHandler").get(player)==null)return false;
   player.getClass().getMethod("displayContainerScreen",Container.class).invoke(player,new SteelInventory(inv,world,new net.minecraft.core.world.pos.TilePos(pos.x(),pos.y(),pos.z())));
   return true;
  }catch(ReflectiveOperationException|LinkageError err){Logger.warn("[steelchest] could not open native menu: "+err);return false;}
 }
 private static final class SteelInventory implements Container {
  final IInventory source;final World world;final TilePosc pos;
  SteelInventory(IInventory source,World world,TilePosc pos){this.source=source;this.world=world;this.pos=pos;}
  private boolean valid(int i){return i>=0&&i<54;}
  private boolean mirror(int i){
   var s=source.getStackInSlot(i);if(s==null||s.backing==null)return false;
   if(s.backing.stackSize<=0){source.setInventorySlotContents(i,null);return true;}
   int count=s.backing.stackSize,damage=s.backing.getMetadata();
   if(s.stackSize==count&&s.itemDamage==damage)return false;
   s.stackSize=count;s.itemDamage=damage;return true;
  }
  @Override public int getContainerSize(){return 54;}
  @Override public ItemStack getItem(int i){if(!valid(i))return null;if(mirror(i))source.onInventoryChanged();var s=source.getStackInSlot(i);if(s==null)return null;if(s.backing==null)s.backing=s.toCore();return s.backing;}
  @Override public ItemStack removeItem(int i,int amount){if(!valid(i)||amount<=0)return null;mirror(i);var old=source.decrStackSize(i,amount);var remain=source.getStackInSlot(i);if(remain!=null)remain.syncToBacking();return old==null?null:old.toCore();}
  @Override public void setItem(int i,ItemStack s){if(valid(i)){var view=s==null?null:net.minecraft.src.ItemStack.of(s);source.setInventorySlotContents(i,view);if(view!=null)view.syncToBacking();}}
  @Override public String getNameTranslationKey(){return source.getInvName();}
  @Override public int getMaxStackSize(){return source.getInventoryStackLimit();}
  @Override public void setChanged(){for(int i=0;i<54;i++)mirror(i);source.onInventoryChanged();}
  @Override public boolean stillValid(Player p){return near(p,world,pos)&&world.getTileEntity(pos)==source;}
  @Override public void sort(){}
 }
}
