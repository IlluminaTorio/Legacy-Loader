package com.legacybridge.mixin;
import com.legacybridge.LegacyDoubleDoorCompat;
import net.minecraft.core.block.BlockLogicDoor;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePosc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(value=BlockLogicDoor.class,remap=false)
public abstract class LegacyDoubleDoorMixin {
 @Inject(method="onInteracted",at=@At(value="INVOKE",target="Lnet/minecraft/core/world/World;playBlockEvent(Lnet/minecraft/core/entity/player/Player;Lnet/minecraft/core/world/pos/TilePosc;II)V",shift=At.Shift.AFTER),require=1)
 private void lb$pairedManual(World w,TilePosc p,Player player,Side s,double hx,double hy,CallbackInfoReturnable<Boolean> ci){LegacyDoubleDoorCompat.doorChanged(w,p);}
 @Inject(method="onPoweredBlockChange",at=@At(value="INVOKE",target="Lnet/minecraft/core/world/World;playBlockEvent(Lnet/minecraft/core/world/pos/TilePosc;II)V",shift=At.Shift.AFTER),require=1)
 private void lb$pairedPower(World w,TilePosc p,boolean power,CallbackInfo ci){LegacyDoubleDoorCompat.doorChanged(w,p);}
}
