package com.legacybridge.mixin;
import com.legacybridge.LegacyXieCompat;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.item.tool.ItemToolHoe;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePosc;
import net.minecraft.core.util.helper.Side;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(ItemToolHoe.class)
public abstract class LegacyXieHoeMixin{
 @Inject(method="onUseOnBlock",at=@At("HEAD"),cancellable=true,require=1)
 private void ll$futureHoe(ItemStack st,World w,Player p,TilePosc pos,Side side,double x,double y,CallbackInfoReturnable<Boolean> cir){
     if(p==null||st==null||!forge.ForgeHooks.hasHoeHandlers())return;
     var legacy=com.legacybridge.LegacyCompat.stackOf(st);
     boolean handled=forge.ForgeHooks.onUseNativeHoe(legacy,p,w,pos.x(),pos.y(),pos.z());
     com.legacybridge.LegacyCompat.syncBack(legacy);
     if(handled)cir.setReturnValue(true);
 }
 @Inject(method="onUseOnBlock",at=@At("RETURN"),cancellable=true,require=1)
 private void lb$xieHoe(ItemStack st,World w,Player p,TilePosc pos,Side side,double x,double y,CallbackInfoReturnable<Boolean> cir){LegacyXieCompat.onHoe(st,w,p,pos,side,cir);}
}
