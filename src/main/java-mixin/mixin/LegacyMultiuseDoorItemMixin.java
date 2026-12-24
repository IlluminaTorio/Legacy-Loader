package com.legacybridge.mixin;
import com.legacybridge.*;
import net.minecraft.core.item.*;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePosc;
import net.minecraft.core.util.helper.Side;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
                                                                            
                                                                              
                                                                                
@Mixin(ItemPlaceablePair.class)
public abstract class LegacyMultiuseDoorItemMixin{
 @Inject(method="onUseOnBlock",at=@At("HEAD"),cancellable=true,require=1)
 private void lb$sourceDoor(ItemStack stack,World world,Player player,TilePosc pos,Side side,double hx,double hy,CallbackInfoReturnable<Boolean> cir){
  if(player==null||stack==null||stack.stackSize<=0)return;
  boolean wood=stack.getItem()==VanillaItems.byLegacyId(324),iron=stack.getItem()==VanillaItems.byLegacyId(330);if(!wood&&!iron)return;
  for(Object mod:BridgeRuntime.REGISTERED_MODS)if(mod.getClass().getName().equals("mod_MultiuseDoors"))try{
   if(!mod.getClass().getField("enableDoors").getBoolean(null))return;
   net.minecraft.src.Item original=wood?net.minecraft.src.Item.doorWood:net.minecraft.src.Item.doorSteel;
   if(original==null||!original.getClass().getName().equals("MUDoorI"))return;
   cir.setReturnValue(original.onUseOnBlock(stack,world,player,pos,side,hx,hy));return;
  }catch(Exception|LinkageError failure){Logger.warn("[MultiuseDoors] original native stock placement bridge "+failure);return;}
 }
}
