package com.legacybridge.mixin;

import net.minecraft.core.world.World;
import net.minecraft.core.world.generate.feature.WorldFeatureFlowers;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Random;

   
                                                                      
                                                        
                                                                          
  
                                                                          
                                                                      
                                                                         
                                                                       
                                                                        
                                                           
   
@Mixin(WorldFeatureFlowers.class)
public class WorldFeatureFlowersMixin {

    @Inject(method = "place(Lnet/minecraft/core/world/World;Ljava/util/Random;III)Z", at = @At("HEAD"))
    private void lb$enterFlowerGen(World world, Random random, int x, int y, int z,
                    CallbackInfoReturnable<Boolean> cir) {
        com.legacybridge.bridge.Legacy73Compat.enterFlowerGen();
    }

    @Inject(method = "place(Lnet/minecraft/core/world/World;Ljava/util/Random;III)Z", at = @At("RETURN"))
    private void lb$exitFlowerGen(World world, Random random, int x, int y, int z,
                    CallbackInfoReturnable<Boolean> cir) {
        com.legacybridge.bridge.Legacy73Compat.exitFlowerGen();
    }
}
