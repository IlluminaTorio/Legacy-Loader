package com.legacybridge.mixin;
import com.legacybridge.LegacyAdvancedSurvivalCompat;
import net.minecraft.core.entity.monster.MobSpider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
@Mixin(value=MobSpider.class,remap=false)
public abstract class LegacyAdvancedSurvivalSpiderMixin {
 @ModifyConstant(method="<init>",constant=@Constant(floatValue=.8f),require=1)
 private float lb$originalSpeed(float v){return LegacyAdvancedSurvivalCompat.active()?1f:v;}
}
