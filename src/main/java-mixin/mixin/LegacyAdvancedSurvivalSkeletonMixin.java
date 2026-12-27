package com.legacybridge.mixin;
import com.legacybridge.LegacyAdvancedSurvivalCompat;
import net.minecraft.core.entity.monster.MobSkeleton;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
@Mixin(value=MobSkeleton.class,remap=false,priority=1100)
public abstract class LegacyAdvancedSurvivalSkeletonMixin {
 @ModifyConstant(method="attackEntity",constant=@Constant(intValue=30),require=0)
 private int lb$originalCooldown(int v){return LegacyAdvancedSurvivalCompat.active()?15:v;}
}
