package com.legacybridge.mixin;
import com.legacybridge.client.LegacyEarlySwimClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.net.handler.PacketHandlerClient;
import net.minecraft.core.net.packet.PacketCustomPayload;
import org.spongepowered.asm.mixin.*;import org.spongepowered.asm.mixin.injection.*;import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(PacketHandlerClient.class)
public abstract class LegacyEarlySwimClientHandlerMixin {
    @Shadow @Final private Minecraft mc;
    @Inject(method="handleCustomPayload",at=@At("HEAD"),cancellable=true,require=1)
    private void lb$swimAuthority(PacketCustomPayload payload,CallbackInfo ci){if(LegacyEarlySwimClient.receive((PacketHandlerClient)(Object)this,mc,payload))ci.cancel();}
}
