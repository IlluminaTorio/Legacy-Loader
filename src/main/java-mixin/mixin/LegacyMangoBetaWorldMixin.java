package com.legacybridge.mixin;
import com.legacybridge.LegacyMangoBetaTweaksCompat;
import net.minecraft.core.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
@Mixin(value=World.class,remap=false)public abstract class LegacyMangoBetaWorldMixin {
 @Inject(method="updateEntities()V",at=@At("RETURN"),require=1)
 private void ll$mangoVehicles(CallbackInfo ci){LegacyMangoBetaTweaksCompat.worldTick((World)(Object)this);}
}
