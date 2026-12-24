package com.legacybridge.mixin;

import com.legacybridge.bridge.Enchanting73Network;
import net.minecraft.server.entity.player.PlayerServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(PlayerServer.class)
public abstract class Enchanting73PlayerServerMixin implements Enchanting73Network.Window {
    @Shadow private int currentWindowId;
    @Shadow private void getNextWindowId() { throw new AssertionError(); }

    @Override public int legacybridge$nextEnchantWindow() {
        getNextWindowId();
        return currentWindowId;
    }
}
