package com.legacybridge.mixin;
import com.legacybridge.client.LegacyE22AmmoHud;
import net.minecraft.client.gui.hud.HudIngame;
import net.minecraft.client.gui.hud.component.HudComponentHotbar;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(value=HudComponentHotbar.class,remap=false)
public abstract class LegacyE22HotbarMixin {
 @Inject(method="render",at=@At("TAIL"),require=1)
 private void lb$ammo(HudIngame hud,int w,int h,float pt,CallbackInfo ci){LegacyE22AmmoHud.render((HudComponentHotbar)(Object)this,w,h,pt);}
}
