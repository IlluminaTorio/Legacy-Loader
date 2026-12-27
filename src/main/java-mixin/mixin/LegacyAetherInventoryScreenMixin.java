package com.legacybridge.mixin;
import com.legacybridge.client.LegacyAetherInventoryScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import net.minecraft.core.entity.player.Player;
import com.legacybridge.LegacyAetherKeepItems;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(value=Minecraft.class,remap=false)
public abstract class LegacyAetherInventoryScreenMixin {
    @Unique private Player legacy$deadBeforeRespawn;
    @Inject(method="respawn",at=@At("HEAD"),require=1)
    private void legacy$aetherKeepBeforeRespawn(boolean throughPortal,int dimension,CallbackInfo ci){
        Player previous=((Minecraft)(Object)this).thePlayer;
        legacy$deadBeforeRespawn=previous!=null&&!previous.isAlive()?previous:null;
    }
    @Inject(method="respawn",at=@At("TAIL"),require=1)
    private void legacy$aetherKeepAfterRespawn(boolean throughPortal,int dimension,CallbackInfo ci){
        Player previous=legacy$deadBeforeRespawn;legacy$deadBeforeRespawn=null;
        if(previous!=null){
            Player current=((Minecraft)(Object)this).thePlayer;
            com.legacybridge.LegacyMoreHealthCompat.copyAfterRespawn(previous,current);
            LegacyAetherKeepItems.afterRespawn(previous,current);
            com.legacybridge.LegacySdkCompat.afterRespawn(previous,current);
            com.legacybridge.LegacyAether101State.afterNativeRespawn(previous,current);
        }
    }

    @Inject(method="displayScreen",at=@At("HEAD"),cancellable=true)
    private void legacy$aetherInventory(Screen screen,CallbackInfo ci){
        if(screen!=null&&screen.getClass()==net.minecraft.client.gui.container.ScreenInventory.class&&com.legacybridge.client.LegacyEmiAdapter.needsNativeInventoryContext())return;
        if(LegacyAetherInventoryScreen.open((Minecraft)(Object)this,screen)||com.legacybridge.client.LegacyE22InventoryScreen.open((Minecraft)(Object)this,screen))ci.cancel();
    }
}
