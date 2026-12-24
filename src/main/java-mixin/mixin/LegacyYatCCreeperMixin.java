package com.legacybridge.mixin;
import net.minecraft.core.entity.monster.MobCreeper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
@Mixin(MobCreeper.class)
public abstract class LegacyYatCCreeperMixin {
 @ModifyArg(method="attackEntity",at=@At(value="INVOKE",target="Lnet/minecraft/core/world/World;createExplosion(Lnet/minecraft/core/entity/Entity;DDDF)Lnet/minecraft/core/world/Explosion;"),index=4,require=1)
 private float lb$yatcPower(float p){return com.legacybridge.LegacyYatCCompat.explosionPower((MobCreeper)(Object)this,p);}
}
