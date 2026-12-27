package com.legacybridge;

import java.util.HexFormat;
import java.security.MessageDigest;
import java.util.zip.ZipFile;
import java.util.IdentityHashMap;
import net.minecraft.core.item.*;
import net.minecraft.core.player.inventory.container.ContainerInventory;
import net.minecraft.core.player.inventory.slot.Slot;




public final class LegacyXieStackingHotbarCompat {
 private static final String ARCHIVE="ec6a5e8a7fddbdbfed81c501406b6cb7c9262729cc971ffd5d21971ab6f4c5ae";
 private static final String MOD="f1da46bcc7ee689763ab76589c43e157b479ccbdc7e5dafc2e57a2defdcc35f8";
 private static final String INV="0cf65d4c263f140171ca308e9448b96577fc788766068ec9ea82aa24ea2e5906";
 private static final String MENU="683e5e06de678e521f02d398c0abccd2a66a7fa6a0527e8ded05c2359d237670";
 private static LegacyModContainer verifiedOwner;private static boolean verified;
 private static boolean hash(ZipFile zip,String path,String expected)throws Exception{var e=zip.getEntry(path);if(e==null)return false;try(var in=zip.getInputStream(e)){return expected.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(in.readAllBytes())));}}
 public static synchronized boolean active(){
  var owner=BridgeRuntime.ownerOfClass("mod_XieFoodStacking");
  if(owner==null||!owner.active()||!"xiefoodstacking".equals(owner.id)||owner.jar==null)return false;
  if(owner==verifiedOwner)return verified;
  verifiedOwner=owner;verified=false;
  try(var zip=LegacyArchiveLayout.open(owner.jar)){
   if(owner.jar.length()!=8994||!ARCHIVE.equals(LegacyArchiveCache.fingerprint(owner.jar.toPath()))||!hash(zip,"mod_XieFoodStacking.class",MOD)||!hash(zip,"ix.class",INV)||!hash(zip,"dw.class",MENU))return false;
   verified=true;Logger.info("[XieStacking] exact standalone original inventory and hotbar rules");
   return true;
  }catch(Exception e){return false;}
 }
 private static volatile java.util.Set<Item> stock;
 public static boolean eligible(ItemStack stack){
  if(stack==null||!active()||!VanillaItems.ready())return false;
  var item=stack.getItem();if(item==Items.FOOD_COOKIE)return false;
  var known=stock;
  if(known==null){var s=java.util.Collections.newSetFromMap(new IdentityHashMap<Item,Boolean>());for(int id=256;id<360;id++){if(id==357)continue;Object obj=VanillaItems.byLegacyId(id);if(obj instanceof ItemFood food)s.add(food);}stock=known=s;}
  if(known.contains(item))return true;
  for(var row:LegacyContentRegistry.items())if(row.registered&&row.btaItem==item&&row.shimItem instanceof net.minecraft.src.ItemFood&&!row.shimItem.getClass().getName().equals("XieWatermelonPiece"))return true;
  return false;
 }
 public static boolean hotbar(ContainerInventory inv,int index){return index>=0&&index<inv.mainInventory.length&&Math.floorMod(index-inv.getHotbarOffset(),inv.mainInventory.length)<9;}
 public static boolean hotbar(Slot slot){if(slot==null||!(slot.getContainer() instanceof ContainerInventory inv))return false;for(int i=0;i<inv.mainInventory.length;i++)if(hotbar(inv,i)&&slot.isAt(inv,i))return true;return false;}
 public static int cap(Slot slot,ItemStack incoming){
  int base=slot.getMaxStackSize();if(!eligible(incoming)||!hotbar(slot))return base;
  var existing=slot.getItemStack();return Math.min(base,existing!=null&&existing.canStackWith(incoming)?Math.max(1,existing.stackSize):1);
 }
 public static boolean insert(ContainerInventory inv,ItemStack stack,boolean hotbarFirst){
  if(!eligible(stack))return false;if(!inv.player.getGamemode().canInteract())return true;
  var slots=inv.mainInventory;
  for(int phase=0;phase<2;phase++)for(int i=0;i<slots.length&&stack.stackSize>0;i++){
   int index=hotbarFirst?Math.floorMod(i+inv.getHotbarOffset(),slots.length):i;
   if(inv.locked(index))continue;var existing=slots[index];boolean hot=hotbar(inv,index);
   if(phase==0&&existing!=null&&!hot&&existing.canStackWith(stack)){
    int qty=Math.max(0,Math.min(stack.stackSize,Math.min(stack.getMaxStackSize(),existing.getMaxStackSize()-existing.stackSize)));
    if(qty>0){existing.stackSize+=qty;stack.stackSize-=qty;existing.animationsToGo=5;}
   }else if(phase==1&&existing==null){
    int qty=Math.min(stack.stackSize,hot?1:stack.getMaxStackSize());if(qty<=0)continue;
    var copy=stack.copy();copy.stackSize=qty;copy.animationsToGo=5;slots[index]=copy;stack.stackSize-=qty;
   }
  }return true;
 }
}
