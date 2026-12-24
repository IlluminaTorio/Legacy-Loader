package com.legacybridge.mixin;
import com.legacybridge.LegacyAdvancedSurvivalCompat;
import net.minecraft.core.entity.monster.MobZombie;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
@Mixin(value=MobZombie.class,remap=false)
public abstract class LegacyAdvancedSurvivalZombieMixin {
 @ModifyConstant(method="<init>",constant=@Constant(floatValue=.5f),require=1)
 private float lb$originalSpeed(float v){return LegacyAdvancedSurvivalCompat.active()?.7f:v;}
 @ModifyConstant(method="<init>",constant=@Constant(intValue=5),require=1)
 private int lb$originalAttack(int v){return LegacyAdvancedSurvivalCompat.active()?6:v;}
}
