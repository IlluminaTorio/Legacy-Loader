package com.legacybridge.mixin;

import com.legacybridge.compat.catalyst1.TileGuiServer;
import net.minecraft.core.entity.player.Player;
import net.minecraft.server.entity.player.PlayerServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;


@Mixin(Player.class)
public abstract class Catalyst1TileGuiInvalidationMixin {
    @Shadow protected abstract void closeScreen();
    @Redirect(method="tick()V",at=@At(value="INVOKE",target="Lnet/minecraft/core/entity/player/Player;closeScreen()V"),require=1)
    private void legacybridge$catalystInvalidMenuClose(Player receiver){
        if(receiver instanceof PlayerServer p){if(p.containerMenu instanceof com.legacybridge.LegacyBetaMenu){p.usePersonalCraftingInventory();return;}if(TileGuiServer.closeNativeInvalid(p))return;}

        closeScreen();
    }
}
