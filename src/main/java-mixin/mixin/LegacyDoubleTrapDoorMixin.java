package com.legacybridge.mixin;
import com.legacybridge.LegacyDoubleDoorCompat;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.BlockLogicTrapDoor;
import net.minecraft.core.block.entity.TileEntityActivator;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.util.helper.Direction;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePosc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(value=BlockLogicTrapDoor.class,remap=false)
public abstract class LegacyDoubleTrapDoorMixin {
 @Inject(method="onInteracted",at=@At(value="INVOKE",target="Lnet/minecraft/core/world/World;playBlockEvent(Lnet/minecraft/core/entity/player/Player;Lnet/minecraft/core/world/pos/TilePosc;II)V",shift=At.Shift.AFTER),require=1)
 private void lb$pairedManual(World w,TilePosc p,Player player,Side s,double hx,double hy,CallbackInfoReturnable<Boolean> ci){LegacyDoubleDoorCompat.trapChanged(w,p);}
 @Inject(method="onNeighborChanged",at=@At(value="INVOKE",target="Lnet/minecraft/core/world/World;playBlockEvent(Lnet/minecraft/core/entity/player/Player;Lnet/minecraft/core/world/pos/TilePosc;II)V",shift=At.Shift.AFTER),require=1)
 private void lb$pairedPower(World w,TilePosc p,Block<?> block,CallbackInfo ci){LegacyDoubleDoorCompat.trapChanged(w,p);}
 @Inject(method="onActivatorInteracted",at=@At(value="INVOKE",target="Lnet/minecraft/core/world/World;playBlockEvent(Lnet/minecraft/core/entity/player/Player;Lnet/minecraft/core/world/pos/TilePosc;II)V",shift=At.Shift.AFTER),require=1)
 private void lb$pairedActivator(World w,TilePosc p,TileEntityActivator activator,Direction d,CallbackInfo ci){LegacyDoubleDoorCompat.trapChanged(w,p);}
}
