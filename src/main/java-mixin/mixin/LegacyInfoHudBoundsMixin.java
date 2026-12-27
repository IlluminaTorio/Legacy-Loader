package com.legacybridge.mixin;

import com.legacybridge.client.LegacyInfoHudBounds;
import net.minecraft.client.gui.hud.component.HudComponentInfoOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value=HudComponentInfoOverlay.class,remap=false)
public interface LegacyInfoHudBoundsMixin extends LegacyInfoHudBounds {
    @Override @Accessor("lineIndex") int legacybridge$lineCount();
}
