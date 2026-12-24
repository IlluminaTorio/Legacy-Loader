package com.legacybridge.mixin;
import com.legacybridge.LegacyAdvancedSurvivalCompat;
import net.minecraft.core.entity.vehicle.EntityBoat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
@Mixin(value=EntityBoat.class,remap=false)
public abstract class LegacyAdvancedSurvivalBoatMixin {
 @ModifyConstant(method="hurt",constant=@Constant(intValue=40),require=1)
 private int lb$originalResistance(int v){return LegacyAdvancedSurvivalCompat.active()?400:v;}
}
