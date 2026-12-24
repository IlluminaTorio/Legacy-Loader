package com.legacybridge.mixin;
import com.legacybridge.LegacyRefreshingBedsCompat;
import net.minecraft.core.block.BlockLogicBed;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.enums.EnumSleepStatus;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
@Mixin(value=BlockLogicBed.class,remap=false)
public abstract class LegacyRefreshingBedsMixin {
 @Redirect(method="onInteracted",at=@At(value="INVOKE",target="Lnet/minecraft/core/entity/player/Player;sleepInBedAt(III)Lnet/minecraft/core/enums/EnumSleepStatus;"),require=1)
 private EnumSleepStatus lb$refreshOnSuccess(Player p,int x,int y,int z){
  var status=p.sleepInBedAt(x,y,z);
  LegacyRefreshingBedsCompat.onSuccessfulBed(p,status);
  return status;
 }
}
