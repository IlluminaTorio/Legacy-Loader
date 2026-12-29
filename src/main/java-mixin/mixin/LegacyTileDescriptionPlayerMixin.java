package com.legacybridge.mixin;
import com.legacybridge.LegacyTileDescriptions;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.net.packet.Packet;
import net.minecraft.server.entity.player.PlayerServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
@Mixin(PlayerServer.class)
public abstract class LegacyTileDescriptionPlayerMixin {
 @Redirect(method="getTileEntityInfo",at=@At(value="INVOKE",target="Lnet/minecraft/core/block/entity/TileEntity;getDescriptionPacket()Lnet/minecraft/core/net/packet/Packet;"),require=1)
 private Packet ll$tileInitial(TileEntity tile){return LegacyTileDescriptions.describe(tile);}
}
