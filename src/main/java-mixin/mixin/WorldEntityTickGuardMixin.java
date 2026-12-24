package com.legacybridge.mixin;

import com.legacybridge.bridge.LegacyEntityTickPolicy;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(World.class)
public class WorldEntityTickGuardMixin {
    @Redirect(method = "updateEntityWithOptionalForce",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/core/entity/Entity;tick()V"))
    private void legacybridge$guardedEntityTick(Entity entity) {
        LegacyEntityTickPolicy.tick(entity);
    }
}
