package com.legacybridge.mixin;
import com.legacybridge.LegacyRefreshingBedsCompat;
import net.minecraft.core.block.BlockLogicBed;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.enums.EnumSleepStatus;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePosc;
import net.minecraft.core.util.helper.Side;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(value=BlockLogicBed.class,remap=false)
public abstract class LegacyRefreshingBedsMixin {



 @Inject(method="onInteracted(Lnet/minecraft/core/world/World;Lnet/minecraft/core/world/pos/TilePosc;Lnet/minecraft/core/entity/player/Player;Lnet/minecraft/core/util/helper/Side;DD)Z",
  at=@At(value="INVOKE",target="Lnet/minecraft/core/world/World;setBlockData(Lnet/minecraft/core/world/pos/TilePosc;I)Z",ordinal=1),require=1)
 private void lb$refreshOnSuccess(World world,TilePosc pos,Player p,Side side,double xHit,double yHit,CallbackInfoReturnable<Boolean> ci){
  LegacyRefreshingBedsCompat.onSuccessfulBed(p,EnumSleepStatus.OK);
 }
}
