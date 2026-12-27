package com.legacybridge.mixin;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.WorldRenderer;
import com.legacybridge.LegacyE22Compat;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
@Mixin(value=WorldRenderer.class,remap=false)
public abstract class LegacyE22ReachMixin {
 @Shadow @Final private Minecraft mc;




 @ModifyVariable(method="getMouseOver(F)V",at=@At("STORE"),index=4,require=1)
 private double lb$sourceSpearReach(double normal){return mc.thePlayer!=null&&LegacyE22Compat.spear(mc.thePlayer.inventory.getCurrentItem())?Math.max(normal,3.5d):normal;}
}
