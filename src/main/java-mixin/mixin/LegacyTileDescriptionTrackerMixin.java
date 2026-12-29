package com.legacybridge.mixin;
import com.legacybridge.LegacyTileDescriptions;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.net.packet.Packet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
@Mixin(targets="net.minecraft.server.player.PlayerManager$PlayerInstance")
public abstract class LegacyTileDescriptionTrackerMixin {
 @Redirect(method="updateTileEntity",at=@At(value="INVOKE",target="Lnet/minecraft/core/block/entity/TileEntity;getDescriptionPacket()Lnet/minecraft/core/net/packet/Packet;"),require=1)
 private Packet ll$tileUpdate(TileEntity tile){return LegacyTileDescriptions.describe(tile);}
}
