package com.legacybridge.mixin;

import com.legacybridge.bridge.LegacyStationLighting;
import net.minecraft.core.enums.LightLayer;
import net.minecraft.core.world.World;
import net.minecraft.core.world.lighting.LightingEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets="net.minecraft.core.world.lighting.LightingEngineLegacy$LightUpdate",remap=false)
public abstract class LegacyStationLightingMixin {
    @Redirect(method="performLightUpdate(Lnet/minecraft/core/world/lighting/LightingEngine;Lnet/minecraft/core/world/World;)V",
        at=@At(value="INVOKE",target="Lnet/minecraft/core/world/World;getBlockId(III)I"),require=1)
    private int lb$stationCapture(World world,int x,int y,int z){return LegacyStationLighting.capture(world,x,y,z);}
    @Redirect(method="performLightUpdate(Lnet/minecraft/core/world/lighting/LightingEngine;Lnet/minecraft/core/world/World;)V",
        at=@At(value="FIELD",target="Lnet/minecraft/core/block/Blocks;lightEmission:[I",args={"array=get","fuzz=4"}),require=1)
    private int lb$stationEmission(int[] stock,int id,LightingEngine engine,World world){return LegacyStationLighting.emission(stock,id,world);}
    @Redirect(method="neighborLightPropagationChanged(Lnet/minecraft/core/world/lighting/LightingEngine;Lnet/minecraft/core/world/World;Lnet/minecraft/core/enums/LightLayer;IIII)V",
        at=@At(value="FIELD",target="Lnet/minecraft/core/block/Blocks;lightEmission:[I",args={"array=get","fuzz=4"}),require=2)
    private static int lb$stationNeighborEmission(int[] stock,int id,LightingEngine engine,World world,LightLayer layer,int x,int y,int z,int light){
        return LegacyStationLighting.emission(stock,id,world,x,y,z);
    }
}
