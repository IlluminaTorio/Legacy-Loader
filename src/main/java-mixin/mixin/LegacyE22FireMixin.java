package com.legacybridge.mixin;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.BlockLogicFire;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.core.world.pos.TilePosc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(value=BlockLogicFire.class,remap=false)
public abstract class LegacyE22FireMixin {


    @ModifyVariable(method="updateTick(Lnet/minecraft/core/world/World;Lnet/minecraft/core/world/pos/TilePosc;Ljava/util/Random;Z)V",at=@At("STORE"),index=7,require=1)
    private boolean lb$originalInfiniteBurn(boolean normal,World world,TilePosc pos){
        if(normal||!com.legacybridge.LegacyE22Compat.active())return normal;
        Block<?> support=world.getBlockType(pos.down(new TilePos()));
        return net.minecraft.src.BlockFire.infiniteBurnList.contains(com.legacybridge.LegacyIdMap.legacyBlockId(support));
    }
}
