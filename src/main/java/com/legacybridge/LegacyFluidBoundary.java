package com.legacybridge;

import net.minecraft.core.block.Block;
import net.minecraft.core.block.BlockLogicFluid;
import net.minecraft.core.block.material.Material;
import net.minecraft.core.block.material.Materials;
import net.minecraft.core.world.WorldSource;
import net.minecraft.core.world.pos.TilePosc;

public final class LegacyFluidBoundary {
    private LegacyFluidBoundary(){}
    public static Material visualMaterial(Block<?> own,WorldSource world,TilePosc pos){
        Material actual=world.getBlockMaterial(pos);
        if(actual!=own.getMaterial()||!actual.isLiquid())return actual;
        Block<?> other=world.getBlockType(pos);
        if(other==own||other.getLogic() instanceof BlockLogicFluid)return actual;
        if(other.getLogic() instanceof net.minecraft.src.Block legacy&&!legacy.vanillaStatic&&LegacyShapeRegistry.FLUID.equals(legacy.lb$shapeTag()))return Materials.AIR;
        if(other.getLogic() instanceof net.minecraft.src.BlockLogicLegacy logic&&logic.legacyBlock instanceof net.minecraft.src.Block legacy&&!legacy.vanillaStatic&&LegacyShapeRegistry.FLUID.equals(legacy.lb$shapeTag()))return Materials.AIR;
        return actual;
    }
}
