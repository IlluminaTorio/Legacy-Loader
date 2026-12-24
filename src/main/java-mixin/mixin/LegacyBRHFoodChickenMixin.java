package com.legacybridge.mixin;
import com.legacybridge.LegacyBRHFoodCompat;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.Mob;
import net.minecraft.core.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(value=Mob.class,remap=false)
public abstract class LegacyBRHFoodChickenMixin extends Entity {
    protected LegacyBRHFoodChickenMixin(World world){super(world);}
    @Inject(method="dropDeathItems()V",at=@At("HEAD"),cancellable=true,require=1)
    private void ll$exactBRHChickenDrops(CallbackInfo ci){if(LegacyBRHFoodCompat.drops((Mob)(Object)this,random))ci.cancel();}
}
