package com.legacybridge.mixin;
import net.minecraft.core.player.inventory.container.ContainerCrafting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
                                                                              
                                                                                 
@Mixin(value=ContainerCrafting.class,remap=false)
public interface LegacyCraftGridSizeAccessor {
    @Accessor("xSize") int legacybridge$gridWidth();
}
