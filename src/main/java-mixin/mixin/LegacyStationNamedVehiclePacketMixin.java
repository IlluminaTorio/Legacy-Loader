package com.legacybridge.mixin;
import com.legacybridge.bridge.LegacyStationVehicleTransport;
import net.minecraft.core.net.entity.EntityTrackerEntry;
import net.minecraft.core.net.entity.NetEntityHandler;
import net.minecraft.core.net.packet.Packet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(value=NetEntityHandler.class,remap=false)public abstract class LegacyStationNamedVehiclePacketMixin{
 @Inject(method="getSpawnPacket(Lnet/minecraft/core/net/entity/EntityTrackerEntry;)Lnet/minecraft/core/net/packet/Packet;",at=@At("HEAD"),cancellable=true,require=1)
 private static void lb$namedSourcePacket(EntityTrackerEntry tracker,CallbackInfoReturnable<Packet> ci){
  var packet=LegacyStationVehicleTransport.packet(tracker);if(packet!=null)ci.setReturnValue(packet);
 }
}
