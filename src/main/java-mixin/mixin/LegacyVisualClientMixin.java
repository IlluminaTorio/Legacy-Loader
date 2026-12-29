package com.legacybridge.mixin;

import com.legacybridge.LegacyVisualState;
import net.minecraft.client.net.handler.PacketHandlerClient;
import net.minecraft.client.world.WorldClientMP;
import net.minecraft.core.net.packet.PacketCustomPayload;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PacketHandlerClient.class)
public abstract class LegacyVisualClientMixin {
    @Shadow private WorldClientMP worldClientMP;
    @Inject(method="handleCustomPayload",at=@At("HEAD"),cancellable=true,require=1)
    private void lb$visual(PacketCustomPayload payload,CallbackInfo ci){
        if(com.legacybridge.bridge.LegacyWideStationState.receive(worldClientMP,payload)||com.legacybridge.LegacyTileDescriptions.receive(worldClientMP,payload)||com.legacybridge.client.LegacyRedPowerSettingsClient.receive((PacketHandlerClient)(Object)this,net.minecraft.client.Minecraft.getMinecraft(),worldClientMP,payload)){ci.cancel();return;}
        if(!LegacyVisualState.CHANNEL.equals(payload.channel))return;
        ci.cancel();
        byte[] data=payload.data;
        if(worldClientMP==null||data==null||data.length<6||data.length>516)return;
        int id=java.nio.ByteBuffer.wrap(data).getInt();
        LegacyVisualState.applyUpdate(worldClientMP.getEntityFromId(id),data);
    }
}
