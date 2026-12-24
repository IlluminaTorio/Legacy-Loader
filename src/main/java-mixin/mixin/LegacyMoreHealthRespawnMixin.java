package com.legacybridge.mixin;
import com.legacybridge.LegacyMoreHealthCompat;
import net.minecraft.server.net.PlayerList;
import net.minecraft.server.entity.player.PlayerServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(value=PlayerList.class,remap=false)
public abstract class LegacyMoreHealthRespawnMixin {
 @Inject(method="recreatePlayerEntity",at=@At("RETURN"),require=1)
 private void legacy$moreHealthRespawn(PlayerServer old,int dimension,CallbackInfoReturnable<PlayerServer> ci){LegacyMoreHealthCompat.copyAfterRespawn(old,ci.getReturnValue());}
}
