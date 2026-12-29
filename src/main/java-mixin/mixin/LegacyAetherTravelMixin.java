package com.legacybridge.mixin;
import com.legacybridge.client.LegacyAetherTravel;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(value=Minecraft.class,remap=false)
public abstract class LegacyAetherTravelMixin{
    @Inject(method="runTick",at=@At("TAIL"))
    private void aetherPortalDwell(CallbackInfo ci){LegacyAetherTravel.tick((Minecraft)(Object)this);com.legacybridge.client.LegacyNfcPortalClient.tick((Minecraft)(Object)this);com.legacybridge.client.LegacyWirelessClient.tick((Minecraft)(Object)this);com.legacybridge.client.LegacySdkClient.tick((Minecraft)(Object)this);com.legacybridge.client.LegacyAnimatedItems.tick((Minecraft)(Object)this);com.legacybridge.client.LegacyMachineBridgeClient.tick((Minecraft)(Object)this);}
}
