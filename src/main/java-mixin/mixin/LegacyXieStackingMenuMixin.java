package com.legacybridge.mixin;
import com.legacybridge.LegacyXieStackingHotbarCompat;
import net.minecraft.core.InventoryAction;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.player.inventory.menu.MenuAbstract;
import net.minecraft.core.player.inventory.slot.Slot;
import it.unimi.dsi.fastutil.ints.IntList;
import java.lang.ref.WeakReference;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
@Mixin(value=MenuAbstract.class,remap=false)
public abstract class LegacyXieStackingMenuMixin {



 @Unique private WeakReference<Slot> lb$xieLastListSlot;
 @Unique private WeakReference<IntList> lb$xieLastList;
 @Unique private WeakReference<Slot> lb$xieLastSlot;
 @Inject(method="getSlotFromList",at=@At("RETURN"),require=1)
 private void lb$xieCaptureMergeSlot(IntList list,int index,CallbackInfoReturnable<Slot> cir){
  if(!LegacyXieStackingHotbarCompat.active())return;var slot=cir.getReturnValue();
  lb$xieLastList=new WeakReference<>(list);lb$xieLastListSlot=new WeakReference<>(slot);
 }
 @Inject(method="getSlot",at=@At("RETURN"),require=1)
 private void lb$xieCaptureDragSlot(int index,CallbackInfoReturnable<Slot> cir){
  if(!LegacyXieStackingHotbarCompat.active())return;lb$xieLastSlot=new WeakReference<>(cir.getReturnValue());
 }
 @Unique private Slot lb$xieMergeSlot(IntList list){return lb$xieLastList!=null&&lb$xieLastList.get()==list&&lb$xieLastListSlot!=null?lb$xieLastListSlot.get():null;}


 @ModifyVariable(method="clicked",at=@At(value="STORE",ordinal=3),index=11,require=1)
 private int lb$xieSourceEmptyClick(int normal,InventoryAction action,int[] args,Player player){
  if(args==null||args.length<1||!LegacyXieStackingHotbarCompat.eligible(player.inventory.getHeldItemStack()))return normal;
  var slot=((MenuAbstract)(Object)this).getSlot(args[0]);return LegacyXieStackingHotbarCompat.hotbar(slot)?Math.min(normal,1):normal;
 }
 @Inject(method="clicked",at=@At("HEAD"),cancellable=true,require=1)
 private void lb$xieSourceNoMerge(InventoryAction action,int[] args,Player player,CallbackInfoReturnable<ItemStack> cir){
  if((action!=InventoryAction.CLICK_LEFT&&action!=InventoryAction.CLICK_RIGHT)||args==null||args.length<1)return;
  var incoming=player.inventory.getHeldItemStack();
  if(!LegacyXieStackingHotbarCompat.eligible(incoming))return;
  var slot=((MenuAbstract)(Object)this).getSlot(args[0]);if(!LegacyXieStackingHotbarCompat.hotbar(slot))return;var old=slot.getItemStack();
  if(old!=null&&(old.canStackWith(incoming)||incoming.stackSize>1)){slot.setChanged();cir.setReturnValue(old.copy());}
 }


 @ModifyVariable(method="mergeItems(Lnet/minecraft/core/item/ItemStack;Lit/unimi/dsi/fastutil/ints/IntList;)V",at=@At(value="STORE",ordinal=1),index=6,require=1)
 private int lb$xieSourceExistingTransfer(int normal,ItemStack item,IntList indices){return LegacyXieStackingHotbarCompat.eligible(item)&&LegacyXieStackingHotbarCompat.hotbar(lb$xieMergeSlot(indices))?Math.min(normal,0):normal;}
 @ModifyVariable(method="mergeItems(Lnet/minecraft/core/item/ItemStack;Lit/unimi/dsi/fastutil/ints/IntList;)V",at=@At(value="STORE",ordinal=3),index=6,require=1)
 private int lb$xieSourceEmptyTransfer(int normal,ItemStack item,IntList indices){return LegacyXieStackingHotbarCompat.eligible(item)&&LegacyXieStackingHotbarCompat.hotbar(lb$xieMergeSlot(indices))?Math.min(normal,1):normal;}
 @ModifyVariable(method="dragItemsAcrossSlots",at=@At(value="STORE",ordinal=3),index=9,require=1)
 private int lb$xieSourceDragAmount(int normal,Player player,InventoryAction action,int[] indices){
  var slot=lb$xieLastSlot==null?null:lb$xieLastSlot.get();var stack=player.inventory.getHeldItemStack();
  if(!LegacyXieStackingHotbarCompat.eligible(stack)||!LegacyXieStackingHotbarCompat.hotbar(slot))return normal;
  return Math.min(normal,slot.getItemStack()==null?1:0);
 }
 @Inject(method="getFreeSpace",at=@At("HEAD"),cancellable=true,require=1)
 private void lb$xieSourceTransferSpace(ItemStack item,IntList indices,CallbackInfoReturnable<Integer> cir){
  if(!LegacyXieStackingHotbarCompat.eligible(item))return;
  var menu=(MenuAbstract)(Object)this;boolean affected=false;
  for(int i=0;i<indices.size();i++)if(LegacyXieStackingHotbarCompat.hotbar(menu.getSlotFromList(indices,i))){affected=true;break;}
  if(!affected)return;
  int space=0;for(int i=0;i<indices.size();i++){var slot=menu.getSlotFromList(indices,i);if(slot==null||slot.isLocked()||!slot.mayPlace(item))continue;var old=slot.getItemStack();if(old!=null&&!old.canStackWith(item))continue;int cap=Math.min(item.getMaxStackSize(),LegacyXieStackingHotbarCompat.cap(slot,item));space+=Math.max(0,cap-(old==null?0:old.stackSize));if(space>=item.getMaxStackSize())break;}cir.setReturnValue(space);
 }
 @Inject(method="handleHotbarSwap",at=@At("HEAD"),cancellable=true,require=1)
 private void lb$xieNoBulkHotbarSwap(int[] args,Player player,CallbackInfo ci){
  if(args==null||args.length<2||args[1]<1||args[1]>9)return;var menu=(MenuAbstract)(Object)this;var source=menu.getSlot(args[0]);var dest=menu.getSlot(menu.getHotbarSlotId(args[1]));if(source==null||dest==null||source==dest)return;
  var a=source.getItemStack();var b=dest.getItemStack();
  if((a!=null&&a.stackSize>1&&LegacyXieStackingHotbarCompat.eligible(a)&&LegacyXieStackingHotbarCompat.hotbar(dest))||(b!=null&&b.stackSize>1&&LegacyXieStackingHotbarCompat.eligible(b)&&LegacyXieStackingHotbarCompat.hotbar(source)))ci.cancel();
 }
}
