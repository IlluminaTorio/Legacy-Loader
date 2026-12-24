package com.legacybridge;

import java.util.IdentityHashMap;
import java.util.HexFormat;
import java.security.MessageDigest;
import java.util.zip.ZipFile;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.block.Block;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePosc;
import net.minecraft.core.player.inventory.container.Container;
import net.minecraft.src.IInventory;

                                                                         
                                                                             
                                                                        
                                                     
public final class LegacyShelfCompat {
 private record Exact(Block<?> block,Class<?> tile){}
 private static final IdentityHashMap<Object,Exact> exact=new IdentityHashMap<>();
 private LegacyShelfCompat(){}
 private static boolean hash(ZipFile zip,String path,String expected)throws Exception {
  var entry=zip.getEntry(path);if(entry==null)return false;
  try(var in=zip.getInputStream(entry)){return expected.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(in.readAllBytes())));}
 }
 private static synchronized Exact resolve(Object shim){
  if(shim==null||!"BlockShelf".equals(shim.getClass().getName()))return null;
  var cached=exact.get(shim);if(cached!=null)return cached;
  var pending=LegacyContentRegistry.blockOf(shim);
  if(pending==null||!pending.registered||!(pending.btaBlock instanceof Block<?> b)||b.asItem()==null)return null;
  for(var c:LegacyModManager.loaded()){
   if(!c.active()||!c.entryClasses.contains("mod_Shelf")||c.classLoader!=shim.getClass().getClassLoader()||!c.id.equals(pending.modId))continue;
   try(var zip=new ZipFile(c.jar)){
    String root=c.classRoot==null?"":c.classRoot;
    if(!hash(zip,root+"mod_Shelf.class","cfebfe7c6754dd7e2545ff09f6c145a163a6457d9116429cffa9516e7f499a7f")
    ||!hash(zip,root+"BlockShelf.class","c0757370650fec8d1c5da14bb7eadd9031cb7c24a4b57608c1ac0e32eb09f25f")
    ||!hash(zip,root+"ItemShelf.class","723a3d93486b6202a1fbb64709be8dc04d1b7533cdbc27a17fb2f7ea088e8677")
    ||!hash(zip,root+"TileEntityShelf.class","552e504b15df1be9ca04b85a1d064b8b02d84fc2ea07cf110215cd3956137fac"))continue;
    Class<?> mod=Class.forName("mod_Shelf",false,c.classLoader);
    if(mod.getField("shelf").get(null)!=shim)continue;
    var old=LegacyContentRegistry.originalBlockItem(b);
    if(old==null||old.getClass()!=Class.forName("ItemShelf",false,c.classLoader))continue;
    var r=new Exact(b,Class.forName("TileEntityShelf",false,c.classLoader));exact.put(shim,r);return r;
   }catch(Exception|LinkageError ignored){}
  }
  return null;
 }
 public static ItemStack[] pick(Object shim,int meta){
  if(meta<0||meta>15)return null;
  var e=resolve(shim);
  return e==null?null:new ItemStack[]{new ItemStack(e.block(),1,meta&12)};
 }
                                                    
 public static Boolean openServer(Object shim, World world, TilePosc pos, Player player) {
  if(world==null||world.isClientSide||player==null)return null;
  var e=resolve(shim);if(e==null)return null;
  try {
                                                                                           
   Class<?> server=Class.forName("net.minecraft.server.entity.player.PlayerServer",false,LegacyShelfCompat.class.getClassLoader());
   if(!server.isInstance(player))return null;
   var tile=world.getTileEntity(pos);
   if(player.world!=world||player.removed||!player.isAlive()||world.getBlockType(pos)!=e.block()||tile==null||tile.getClass()!=e.tile()||!(tile instanceof IInventory inv)||inv.getSizeInventory()!=9||!inv.canInteractWith(player))return false;
   if(server.getField("playerNetServerHandler").get(player)==null)return false;
   server.getMethod("displayContainerScreen",Container.class).invoke(player,new ShelfInventory(inv,world,new net.minecraft.core.world.pos.TilePos(pos.x(),pos.y(),pos.z())));
   return true;
  }catch(ReflectiveOperationException|LinkageError err){Logger.warn("[shelf] could not open native dedicated menu: "+err);return false;}
 }
                                                                             
                                                                               
 private static final class ShelfInventory implements Container {
  final IInventory source;final World world;final TilePosc pos;
  ShelfInventory(IInventory source,World world,TilePosc pos){this.source=source;this.world=world;this.pos=pos;}
  private boolean valid(int i){return i>=0&&i<9;}
  private boolean mirror(int i){
   var s=source.getStackInSlot(i);if(s==null||s.backing==null)return false;
   if(s.backing.stackSize<=0){source.setInventorySlotContents(i,null);return true;}
   int count=s.backing.stackSize,damage=s.backing.getMetadata();
   if(s.stackSize==count&&s.itemDamage==damage)return false;
   s.stackSize=count;s.itemDamage=damage;return true;
  }
  @Override public int getContainerSize(){return 9;}
  @Override public ItemStack getItem(int i){if(!valid(i))return null;if(mirror(i))source.onInventoryChanged();var s=source.getStackInSlot(i);if(s==null)return null;if(s.backing==null)s.backing=s.toCore();return s.backing;}
  @Override public ItemStack removeItem(int i,int amount){if(!valid(i)||amount<=0)return null;mirror(i);var old=source.decrStackSize(i,amount);var remain=source.getStackInSlot(i);if(remain!=null)remain.syncToBacking();return old==null?null:old.toCore();}
  @Override public void setItem(int i,ItemStack s){if(valid(i)){var view=s==null?null:net.minecraft.src.ItemStack.of(s);source.setInventorySlotContents(i,view);if(view!=null)view.syncToBacking();}}
  @Override public String getNameTranslationKey(){return source.getInvName();}
  @Override public int getMaxStackSize(){return source.getInventoryStackLimit();}
  @Override public void setChanged(){for(int i=0;i<9;i++)mirror(i);source.onInventoryChanged();}
  @Override public boolean stillValid(Player p){return p!=null&&p.world==world&&!p.removed&&p.isAlive()&&world.getTileEntity(pos)==source&&source.canInteractWith(p);}
  @Override public void sort(){}
 }
}
