package com.legacybridge.mixin;
import com.legacybridge.LegacyArrowRecoveryCompat;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.monster.MobSkeleton;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
@Mixin(value=MobSkeleton.class,remap=false,priority=1100)
public abstract class LegacyArrowRecoveryMixin {
 @ModifyArg(method="attackEntity",at=@At(value="INVOKE",target="Lnet/minecraft/core/world/World;entityJoinedWorld(Lnet/minecraft/core/entity/Entity;)Z"),index=0,require=0)
 private Entity lb$recoverableOriginalArrow(Entity arrow){return LegacyArrowRecoveryCompat.onSkeletonFire(arrow);}
}
