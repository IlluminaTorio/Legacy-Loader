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
import net.minecraft.core.player.inventory.slot.Slot;
import net.minecraft.src.IInventory;

                                                                            
                                                                            
                                                                         
public final class LegacyArmorStandCompat {
 private record Exact(Block<?> block,Class<?> tile,Class<?> menu){}
 private static final IdentityHashMap<Object,Exact> exact=new IdentityHashMap<>();
 private LegacyArmorStandCompat(){}
 private static boolean hash(ZipFile zip,String path,String expected)throws Exception {
  var entry=zip.getEntry(path);if(entry==null)return false;
  try(var in=zip.getInputStream(entry)){return expected.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(in.readAllBytes())));}
 }
 private static synchronized Exact resolve(Object shim){
  if(shim==null||!"BlockArmor".equals(shim.getClass().getName()))return null;
  var cached=exact.get(shim);if(cached!=null)return cached;
  var pending=LegacyContentRegistry.blockOf(shim);
  if(pending==null||!pending.registered||!(pending.btaBlock instanceof Block<?> b))return null;
  for(var c:LegacyModManager.loaded()){
   if(!c.active()||!c.entryClasses.contains("mod_Armor")||c.classLoader!=shim.getClass().getClassLoader()||!c.id.equals(pending.modId))continue;
   try(var zip=new ZipFile(c.jar)){
    String root=c.classRoot==null?"":c.classRoot;
    if(!hash(zip,root+"mod_Armor.class","f46a8b5f7d7f90ae9c2cf75cdb6d51a4158b898c6c9dc809829fc9fe0b333530")
    ||!hash(zip,root+"BlockArmor.class","1d1e9f5f55dd2f10f579921eea8a2bf4152c68e944e203ce8146c1adc54f1b2b")
    ||!hash(zip,root+"CraftingInventoryArmorCB.class","3ef6b6d2c9d5b70522faa10d22dfae847eacd96175c3649678b8ef00163c27c0")
    ||!hash(zip,root+"SlotBlock.class","c4c09199140ddfbc55f418cfa16285536723c1eff0296c9a0c520a11c24ae90b")
    ||!hash(zip,root+"TileEntityArmor.class","0cf086e6897839f0c9ed01ca1e5e5926cfa68a865283f2333d37ad44e8dea972"))continue;
    Class<?> mod=Class.forName("mod_Armor",false,c.classLoader);
    if(mod.getField("armor").get(null)!=shim)continue;
    var r=new Exact(b,Class.forName("TileEntityArmor",false,c.classLoader),Class.forName("CraftingInventoryArmorCB",false,c.classLoader));exact.put(shim,r);return r;
   }catch(Exception|LinkageError ignored){}
  }
  return null;
 }
 public static boolean ownsBlock(Object shim){return resolve(shim)!=null;}
                                                    
 public static Boolean openServer(Object shim, World world, TilePosc pos, Player player) {
  if(world==null||world.isClientSide||player==null)return null;
  var e=resolve(shim);if(e==null)return null;
  try {
   Class<?> server=Class.forName("net.minecraft.server.entity.player.PlayerServer",false,LegacyArmorStandCompat.class.getClassLoader());
   if(!server.isInstance(player))return null;
   var tile=world.getTileEntity(pos);
   if(player.world!=world||player.removed||!player.isAlive()||world.getBlockType(pos)!=e.block()||tile==null||tile.getClass()!=e.tile()||!(tile instanceof IInventory inv)||inv.getSizeInventory()!=5||!inv.canInteractWith(player))return false;
   if(server.getField("playerNetServerHandler").get(player)==null)return false;
   var original=(net.minecraft.src.Container)e.menu().getConstructor(IInventory.class,e.tile()).newInstance(net.minecraft.src.InventoryPlayer.viewOf(player),tile);
   if(original.size()!=41)return false;
   var nativeInv=new StandInventory(inv,original,world,new net.minecraft.core.world.pos.TilePos(pos.x(),pos.y(),pos.z()));
   server.getMethod("displayContainerScreen",Container.class).invoke(player,nativeInv);
   var menu=player.containerMenu;
   if(menu==null||menu.slots.size()!=45)return false;
                                                                                
   for(int i=0;i<9;i++){
    var old=menu.getSlot(i);if(old==null||old.getContainer()!=nativeInv)return false;
    final int index=i;
    var slot=new Slot(nativeInv,i,old.x,old.y){
     @Override public boolean mayPlace(ItemStack stack){return nativeInv.admits(index,stack);}
     @Override public boolean isLocked(){return index>=5;}
     @Override public boolean allowItemInteraction(){return index<5;}
     @Override public boolean enableDragAndPickup(){return index<5;}
    };slot.index=old.index;menu.slots.set(i,slot);
   }
   return true;
  }catch(ReflectiveOperationException|LinkageError err){Logger.warn("[armorstand] could not open native dedicated menu: "+err);return false;}
 }
 private static final class StandInventory implements Container {
  final IInventory source;final net.minecraft.src.Container original;final World world;final TilePosc pos;
  StandInventory(IInventory source,net.minecraft.src.Container original,World world,TilePosc pos){this.source=source;this.original=original;this.world=world;this.pos=pos;}
  private boolean valid(int i){return i>=0&&i<5;}
  private int map(int i){return i==0?4:i-1;}
  boolean admits(int i,ItemStack stack){if(!valid(i)||stack==null||stack.stackSize<=0)return false;try{return original.getSlot(i).isItemValid(net.minecraft.src.ItemStack.of(stack));}catch(RuntimeException|LinkageError bad){return false;}}
  private boolean mirror(int index){if(!valid(index))return false;int i=map(index);
   var s=source.getStackInSlot(i);if(s==null||s.backing==null)return false;
   if(s.backing.stackSize<=0){source.setInventorySlotContents(i,null);return true;}
   int count=s.backing.stackSize,damage=s.backing.getMetadata();
   if(s.stackSize==count&&s.itemDamage==damage)return false;
   s.stackSize=count;s.itemDamage=damage;return true;
  }
  @Override public int getContainerSize(){return 9;}
  @Override public ItemStack getItem(int i){if(!valid(i))return null;if(mirror(i))source.onInventoryChanged();var s=source.getStackInSlot(map(i));if(s==null)return null;if(s.backing==null)s.backing=s.toCore();return s.backing;}
  @Override public ItemStack removeItem(int i,int amount){if(!valid(i)||amount<=0)return null;mirror(i);var old=source.decrStackSize(map(i),amount);var remain=source.getStackInSlot(map(i));if(remain!=null)remain.syncToBacking();return old==null?null:old.toCore();}
  @Override public void setItem(int i,ItemStack s){if(valid(i)&&(s==null||admits(i,s))){var view=s==null?null:net.minecraft.src.ItemStack.of(s);source.setInventorySlotContents(map(i),view);if(view!=null)view.syncToBacking();}}
  @Override public String getNameTranslationKey(){return source.getInvName();}
  @Override public int getMaxStackSize(){return 1;}
  @Override public void setChanged(){for(int i=0;i<5;i++)mirror(i);source.onInventoryChanged();}
  @Override public boolean stillValid(Player p){return p!=null&&p.world==world&&!p.removed&&p.isAlive()&&world.getTileEntity(pos)==source&&source.canInteractWith(p);}
  @Override public boolean locked(int i){return !valid(i);}
  @Override public void sort(){}
 }
}
