package com.legacybridge.mixin;
import com.legacybridge.bridge.Legacy73WatchSync;
import net.minecraft.client.Minecraft;
import net.minecraft.client.net.handler.PacketHandlerClient;
import net.minecraft.client.world.WorldClientMP;
import net.minecraft.core.net.packet.PacketCustomPayload;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(PacketHandlerClient.class)
public abstract class Legacy73WatchClientMixin {
    @Shadow private WorldClientMP worldClientMP;
    @Shadow @Final private Minecraft mc;
    @Inject(method="handleCustomPayload",at=@At("HEAD"),cancellable=true,require=1)
    private void lb$watchPayload(PacketCustomPayload payload,CallbackInfo ci){
        if(!Legacy73WatchSync.CHANNEL.equals(payload.channel))return;
        ci.cancel();
        byte[] data=payload.data;
        if(worldClientMP==null||data==null||data.length<42||data.length>Legacy73WatchSync.LIMIT)return;
        int id=java.nio.ByteBuffer.wrap(data).getInt();
        var e=worldClientMP.getEntityFromId(id);
        if(e==null&&mc.thePlayer!=null&&mc.thePlayer.id==id)e=mc.thePlayer;
        Legacy73WatchSync.apply(e,data);
    }
}
