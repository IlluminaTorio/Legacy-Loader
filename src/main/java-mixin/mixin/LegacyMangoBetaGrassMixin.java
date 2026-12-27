package com.legacybridge.mixin;
import com.legacybridge.LegacyMangoBetaTweaksCompat;
import net.minecraft.core.block.BlockLogic;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePosc;
import net.minecraft.core.util.phys.HitResult;
import org.joml.Vector3dc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
@Mixin(value=BlockLogic.class,remap=false)public abstract class LegacyMangoBetaGrassMixin {
 @Inject(method="collisionRayTrace(Lnet/minecraft/core/world/World;Lnet/minecraft/core/world/pos/TilePosc;Lorg/joml/Vector3dc;Lorg/joml/Vector3dc;Z)Lnet/minecraft/core/util/phys/HitResult;",at=@At("HEAD"),cancellable=true,require=1)
 private void ll$mangoHidden(World w,TilePosc p,Vector3dc a,Vector3dc b,boolean allow,CallbackInfoReturnable<HitResult> ci){if(LegacyMangoBetaTweaksCompat.hidden(((BlockLogic)(Object)this).block))ci.setReturnValue(null);}
}
