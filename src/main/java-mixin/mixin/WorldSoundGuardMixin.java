package com.legacybridge.mixin;

import net.minecraft.core.block.Block;
import net.minecraft.core.enums.EnumBlockSoundEffectType;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

   
                                           
  
                                                                 
                                                                          
                                                                     
                                                                    
                                                                          
                                                                            
                                                                          
                                                            
   
@Mixin(World.class)
public class WorldSoundGuardMixin {

        @Inject(method = "playBlockSoundEffect", at = @At("HEAD"), cancellable = true)
        private void lb$skipNullBlockSound(Entity player, double x, double y, double z,
                        Block<?> block, EnumBlockSoundEffectType soundType, CallbackInfo ci) {
                if (block == null) {
                        ci.cancel();
                }
        }
}
