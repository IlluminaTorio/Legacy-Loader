package com.legacybridge.mixin;
import com.legacybridge.LegacyMangoBetaTweaksCompat;
import net.minecraft.core.block.BlockLogicTNT;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePosc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(value=BlockLogicTNT.class,remap=false)public abstract class LegacyMangoBetaTNTMixin {
 @Inject(method="onAttacked(Lnet/minecraft/core/world/World;Lnet/minecraft/core/world/pos/TilePosc;Lnet/minecraft/core/entity/player/Player;Lnet/minecraft/core/util/helper/Side;DD)V",at=@At("HEAD"),cancellable=true,require=1)
 private void ll$mangoPunch(World w,TilePosc p,Player a,Side s,double x,double y,CallbackInfo ci){if(LegacyMangoBetaTweaksCompat.tnt((BlockLogicTNT)(Object)this,w,p,a))ci.cancel();}
}
