package com.legacybridge.mixin;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.BlockLogic;
import net.minecraft.core.block.BlockLogicLeavesBase;
import net.minecraft.core.block.Blocks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
                                                                              
@Mixin(value=BlockLogicLeavesBase.class,remap=false)
public abstract class LegacyE22LeafMixin {
    @Redirect(method="updateTick",at=@At(value="INVOKE",target="Lnet/minecraft/core/block/Block;getLogic()Lnet/minecraft/core/block/BlockLogic;",ordinal=0),require=1)
    private BlockLogic lb$originalTrunkList(Block<?> cell){
        if(com.legacybridge.LegacyE22Compat.isTrunk(cell))return Blocks.LOG_OAK.getLogic();
        return cell.getLogic();
    }
}
