package com.legacybridge.mixin;
import net.minecraft.server.entity.player.PlayerServer;
import net.minecraft.server.net.handler.PacketHandlerServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;


@Mixin(value=PacketHandlerServer.class,remap=false)
public abstract class LegacyStationPacketPlayerMixin{
 @Shadow private PlayerServer playerEntity;
 @Unique public PlayerServer legacybridge$getStationPlayer(){return playerEntity;}
}
