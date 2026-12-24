package com.legacybridge;
import java.util.zip.ZipFile;
import java.util.HexFormat;
import java.security.MessageDigest;
import net.minecraft.core.block.entity.TileEntityDispenser;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.player.inventory.menu.MenuDispenser;
import net.minecraft.core.player.inventory.slot.Slot;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.core.world.pos.TilePosc;
import net.minecraft.src.IInventory;
import net.minecraft.src.Container;
                                                                         
                                                                          
                                                                           
                                                                            
public final class LegacyLightPillarsGui {
 private LegacyLightPillarsGui(){}
 private static boolean hash(ZipFile zip,String path,String expected)throws Exception{var e=zip.getEntry(path);if(e==null)return false;try(var in=zip.getInputStream(e)){return expected.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(in.readAllBytes())));}}
 public static Boolean openServer(Object shim,World world,TilePosc pos,Player player){
  if(!LegacyLightPillarsCompat.exactBase("lightpillars",shim)||world==null||world.isClientSide||player==null)return null;
  Class<?> server;
  try{server=Class.forName("net.minecraft.server.entity.player.PlayerServer");if(!server.isInstance(player))return null;}catch(ClassNotFoundException e){return null;}
  if(com.legacybridge.bridge.LegacyEngineBridge.isBlockGettingPowered(world,pos.x(),pos.y(),pos.z()))return false;
  Object tile=world.getTileEntity(pos);
  if(!(tile instanceof IInventory inv)||!tile.getClass().getName().equals("TileEntityLightPillar")||tile.getClass().getClassLoader()!=shim.getClass().getClassLoader()||player.world!=world||player.removed||!player.isAlive()||!inv.canInteractWith(player))return false;
  for(var c:LegacyModManager.loaded()){
   if(!c.active()||!"lightpillars".equals(c.id)||!c.entryClasses.contains("mod_LightPillars")||c.classLoader!=tile.getClass().getClassLoader())continue;
   try(var zip=new ZipFile(c.jar)){
    String root=c.classRoot==null?"":c.classRoot;
    if(!hash(zip,root+"TileEntityLightPillar.class","923fbb081b9785aa9598d4f8b2073cd73e835620797e0534005adbe18a293dbf")||
       !hash(zip,root+"ContainerLightPillar.class","f332411653c77847e354db83ab819bc95174c36a67f8a22df8f876504e0642cb")||
       !hash(zip,root+"SlotLightPillar.class","6ec23aafbb8390402e9849ae39ed2d9ee4575c0e3ba94c7508b90d2590e0a853"))continue;
    Class<?> menuClass=Class.forName("ContainerLightPillar",false,c.classLoader);
    var original=(Container)menuClass.getConstructor(IInventory.class,tile.getClass()).newInstance(com.legacybridge.bridge.LegacyEngineBridge.getInventoryPlayer(player),tile);
    if(original.slots.size()!=45||inv.getSizeInventory()!=9||inv.getInventoryStackLimit()!=1||!original.slots.subList(0,9).stream().allMatch(s->s.getClass().getName().equals("SlotLightPillar")))return false;
    var adapter=new PillarInventory(inv,original,world,new TilePos(pos.x(),pos.y(),pos.z()));
    var menu=new PillarMenu(player.inventory,adapter);
                                                                         
                                                                             
                                                     
    server.getMethod("displayDispenserScreen",TileEntityDispenser.class).invoke(player,adapter);
    if(!(player.containerMenu instanceof MenuDispenser sent)||sent.slots.size()!=45||sent.dispenser!=adapter||!(player instanceof net.minecraft.core.crafting.ContainerListener listener))return false;
    menu.containerId=sent.containerId;menu.stateId=sent.stateId;
    player.containerMenu=menu;menu.addSlotListener(listener);
    return true;
   }catch(Exception|LinkageError err){Logger.warn("[lightpillars] dedicated 3x3 menu failed: "+err);return false;}
  }
  return false;
 }
 private static final class PillarMenu extends MenuDispenser {
  PillarMenu(net.minecraft.core.player.inventory.container.Container player,PillarInventory adapter){
   super(player,adapter);
   if(slots.size()!=45)throw new IllegalStateException("unexpected native dispenser layout");
   for(int i=0;i<9;i++){
    var old=getSlot(i);if(old==null||old.getContainer()!=adapter)throw new IllegalStateException("unexpected original plan slot");
    final int index=i;
    Slot slot=new Slot(adapter,i,old.x,old.y){@Override public boolean mayPlace(ItemStack stack){return adapter.admits(index,stack);}};
    slot.index=old.index;slots.set(i,slot);
   }
  }
  @Override public void handleHotbarSwap(int[] args,Player player){
                                                                    
                                                                      
                                                          
   if(args!=null&&args.length>=2&&args[0]>=0&&args[0]<9&&args[1]>=1&&args[1]<=9){
    var target=getSlot(args[0]);var hot=getSlot(getHotbarSlotId(args[1]));
    if(target==null||hot==null)return;
    var stack=hot.getItemStack();
    if(stack!=null&&(!target.mayPlace(stack)||stack.stackSize>target.getMaxStackSize()))return;
   }
   super.handleHotbarSwap(args,player);
  }
 }
 private static final class PillarInventory extends TileEntityDispenser {
  final IInventory source;final Container original;final World world;final TilePosc pos;
  PillarInventory(IInventory source,Container original,World world,TilePosc pos){
   this.source=source;this.original=original;this.world=world;this.pos=pos;
                                                                          
                                                                           
                                                              
   for(int i=0;i<9;i++){var s=source.getStackInSlot(i);if(s!=null){if(s.backing==null)s.backing=s.toCore();s.syncToBacking();}}
  }
  private boolean valid(int i){return i>=0&&i<9;}
  boolean admits(int i,ItemStack stack){if(!valid(i)||stack==null||stack.stackSize<=0)return false;try{return original.getSlot(i).isItemValid(net.minecraft.src.ItemStack.of(stack));}catch(RuntimeException|LinkageError e){return false;}}
  private boolean mirror(int i){
   var s=source.getStackInSlot(i);if(s==null||s.backing==null)return false;
   if(s.backing.stackSize<=0){source.setInventorySlotContents(i,null);return true;}
   int count=s.backing.stackSize,damage=s.backing.getMetadata();if(s.stackSize==count&&s.itemDamage==damage)return false;s.stackSize=count;s.itemDamage=damage;return true;
  }
  @Override public int getContainerSize(){return 9;}
  @Override public ItemStack getItem(int i){if(!valid(i))return null;if(mirror(i))source.onInventoryChanged();var s=source.getStackInSlot(i);if(s==null)return null;if(s.backing==null)s.backing=s.toCore();return s.backing;}
  @Override public ItemStack removeItem(int i,int amount){if(!valid(i)||amount<=0)return null;mirror(i);var old=source.decrStackSize(i,amount);var remain=source.getStackInSlot(i);if(remain!=null)remain.syncToBacking();return old==null?null:old.toCore();}
  @Override public void setItem(int i,ItemStack stack){if(valid(i)&&(stack==null||admits(i,stack)&&stack.stackSize==1)){var view=stack==null?null:net.minecraft.src.ItemStack.of(stack);source.setInventorySlotContents(i,view);if(view!=null)view.syncToBacking();}}
  @Override public String getNameTranslationKey(){return source.getInvName();}
  @Override public int getMaxStackSize(){return source.getInventoryStackLimit();}
  @Override public void setChanged(){for(int i=0;i<9;i++)mirror(i);source.onInventoryChanged();}
  @Override public boolean stillValid(Player p){return p!=null&&p.world==world&&!p.removed&&p.isAlive()&&world.getTileEntity(pos)==source&&source.canInteractWith(p);}
  @Override public void sort(){}                                           
 }
}
