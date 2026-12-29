package com.legacybridge.mixin;
import com.legacybridge.client.Catalyst1TileGuiClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.net.handler.PacketHandlerClient;
import net.minecraft.core.net.packet.PacketLogin;
import net.minecraft.core.net.packet.PacketCustomPayload;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(PacketHandlerClient.class)
public abstract class Catalyst1TileGuiClientHandlerMixin {
    @Shadow @Final private Minecraft mc;
    @Inject(method="handleLogin",at=@At("RETURN"),require=1)
    private void legacybridge$catalystLogin(PacketLogin packet,CallbackInfo ci){com.legacybridge.client.LegacyMachineBridgeClient.login((PacketHandlerClient)(Object)this,mc);com.legacybridge.client.LegacyBetaGuiClient.login((PacketHandlerClient)(Object)this,mc);Catalyst1TileGuiClient.login((PacketHandlerClient)(Object)this,mc);}
    @Inject(method="tick",at=@At("TAIL"),require=1)
    private void legacybridge$catalystTick(CallbackInfo ci){com.legacybridge.client.LegacyBetaGuiClient.tick((PacketHandlerClient)(Object)this,mc);Catalyst1TileGuiClient.tick((PacketHandlerClient)(Object)this,mc);}
    @Inject(method="disconnect",at=@At("HEAD"),require=1)
    private void legacybridge$catalystDisconnect(CallbackInfo ci){com.legacybridge.client.LegacyMachineBridgeClient.disconnect((PacketHandlerClient)(Object)this);com.legacybridge.client.LegacyBetaGuiClient.disconnect((PacketHandlerClient)(Object)this);Catalyst1TileGuiClient.disconnect((PacketHandlerClient)(Object)this);}
    @Inject(method="handleCustomPayload",at=@At("HEAD"),cancellable=true,require=1)
    private void legacybridge$catalystPayload(PacketCustomPayload packet,CallbackInfo ci){if(com.legacybridge.client.LegacyMachineBridgeClient.receive((PacketHandlerClient)(Object)this,mc,packet)||com.legacybridge.client.LegacyBetaGuiClient.receive((PacketHandlerClient)(Object)this,mc,packet)||Catalyst1TileGuiClient.receive((PacketHandlerClient)(Object)this,mc,packet))ci.cancel();}
}
