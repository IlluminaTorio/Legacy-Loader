package com.legacybridge.mixin;
import com.legacybridge.bridge.LegacyBnbBiomes;
import net.minecraft.core.world.World;
import net.minecraft.core.world.biome.Biome;
import net.minecraft.core.world.biome.provider.BiomeProvider;
import net.minecraft.core.world.type.nether.WorldTypeNether;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(value=WorldTypeNether.class,remap=false)public abstract class LegacyBnbBiomeMixin{
    @Inject(method="createBiomeProvider",at=@At("HEAD"),cancellable=true,require=1)
    private void ll$bnbBiomeProvider(World world,CallbackInfoReturnable<BiomeProvider> cir){
        if(((Object)this).getClass()!=WorldTypeNether.class)return;
        var provider=LegacyBnbBiomes.provider(world);if(provider!=null)cir.setReturnValue(provider);
    }
    @Inject(method="allBiomes",at=@At("HEAD"),cancellable=true,require=1)
    private void ll$bnbAllBiomes(CallbackInfoReturnable<Biome[]> cir){
        if(((Object)this).getClass()!=WorldTypeNether.class)return;
        var biomes=LegacyBnbBiomes.allBiomes();if(biomes!=null)cir.setReturnValue(biomes);
    }
}
