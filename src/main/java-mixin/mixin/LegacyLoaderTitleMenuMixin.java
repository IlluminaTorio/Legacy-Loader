package com.legacybridge.mixin;

import com.legacybridge.client.LegacyLoaderMenuScreen;
import net.minecraft.client.gui.ScreenMainMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;


@Mixin(value=ScreenMainMenu.class,priority=500)
public abstract class LegacyLoaderTitleMenuMixin {
    @Inject(method="init",at=@At("TAIL"),remap=false,order=1200)
    private void legacybridge$addLoaderButton(CallbackInfo ci){LegacyLoaderMenuScreen.installTitleButton((ScreenMainMenu)(Object)this);}
}
