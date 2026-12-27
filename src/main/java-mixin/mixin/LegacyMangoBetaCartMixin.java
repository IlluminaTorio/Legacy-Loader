package com.legacybridge.mixin;
import com.legacybridge.LegacyMangoBetaTweaksCompat;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.vehicle.EntityMinecart;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
@Mixin(value=EntityMinecart.class,remap=false)public abstract class LegacyMangoBetaCartMixin {
 @Unique double ll$mangoX,ll$mangoZ,ll$mangoOtherX,ll$mangoOtherZ;
 @Inject(method="push(Lnet/minecraft/core/entity/Entity;)V",at=@At("HEAD"),require=1)
 private void ll$mangoDirectionBefore(Entity e,CallbackInfo ci){var a=(EntityMinecart)(Object)this;ll$mangoX=a.xd;ll$mangoZ=a.zd;ll$mangoOtherX=e.xd;ll$mangoOtherZ=e.zd;}
 @Inject(method="push(Lnet/minecraft/core/entity/Entity;)V",at=@At("RETURN"),require=1)
 private void ll$mangoDirectionAfter(Entity e,CallbackInfo ci){var a=(EntityMinecart)(Object)this;if(!a.world.isClientSide&&e instanceof EntityMinecart){LegacyMangoBetaTweaksCompat.keepDirection(a,ll$mangoX,ll$mangoZ,.010000000149011612);LegacyMangoBetaTweaksCompat.keepDirection(e,ll$mangoOtherX,ll$mangoOtherZ,.010000000149011612);}}
}
