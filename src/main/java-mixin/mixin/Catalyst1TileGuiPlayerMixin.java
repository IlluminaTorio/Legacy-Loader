package com.legacybridge.mixin;
import com.legacybridge.compat.catalyst1.TileGuiServer;
import net.minecraft.core.player.inventory.menu.MenuAbstract;
import net.minecraft.server.entity.player.PlayerServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(PlayerServer.class)
public abstract class Catalyst1TileGuiPlayerMixin implements TileGuiServer.Window {
    @Shadow private int currentWindowId;
    @Shadow private void getNextWindowId(){throw new AssertionError();}
    @Override public int legacybridge$nextCatalystWindow(){getNextWindowId();return currentWindowId;}
    @Inject(method="updateCraftingInventoryInfo",at=@At("HEAD"),cancellable=true,require=1)
    private void legacybridge$catalystProgress(MenuAbstract menu,int id,int value,CallbackInfo ci){if(TileGuiServer.progress((PlayerServer)(Object)this,menu,id,value))ci.cancel();}
    @Inject(method="onUpdateEntity",at=@At("HEAD"),require=1)
    private void legacybridge$catalystValidateBefore(CallbackInfo ci){TileGuiServer.validate((PlayerServer)(Object)this);}
    @Inject(method="onUpdateEntity",at=@At("TAIL"),require=1)
    private void legacybridge$catalystValidate(CallbackInfo ci){TileGuiServer.tick((PlayerServer)(Object)this);}
}
