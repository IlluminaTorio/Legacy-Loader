package com.legacybridge.mixin;
import net.minecraft.client.render.entity.MobRendererPlayer;
import net.minecraft.client.render.tessellator.TessellatorGeneral;
import net.minecraft.core.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(MobRendererPlayer.class)
public abstract class LegacyYatCHandMixin {
 @Inject(method="drawFirstPersonHand",at=@At("HEAD"),cancellable=true,require=1)
 private void lb$yatcHand(TessellatorGeneral tess,Player player,boolean left,CallbackInfo ci){if(com.legacybridge.LegacyYatCCompat.active(player))ci.cancel();}
}
