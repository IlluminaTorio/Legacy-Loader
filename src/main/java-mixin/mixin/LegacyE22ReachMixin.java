package com.legacybridge.mixin;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.core.player.gamemode.Gamemode;
import com.legacybridge.LegacyE22Compat;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
@Mixin(value=WorldRenderer.class,remap=false)
public abstract class LegacyE22ReachMixin {
 @Shadow @Final private Minecraft mc;
 @Redirect(method="getMouseOver",at=@At(value="INVOKE",target="Lnet/minecraft/core/player/gamemode/Gamemode;getEntityReachDistance()F"),require=1)
 private float lb$sourceSpearReach(Gamemode mode){float normal=mode.getEntityReachDistance();return mc.thePlayer!=null&&LegacyE22Compat.spear(mc.thePlayer.inventory.getCurrentItem())?Math.max(normal,3.5f):normal;}
}
