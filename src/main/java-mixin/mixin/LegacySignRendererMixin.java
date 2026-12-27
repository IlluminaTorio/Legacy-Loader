package com.legacybridge.mixin;

import com.legacybridge.LegacyContentRegistry;
import net.minecraft.client.render.tileentity.TileEntityRendererSign;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.BlockLogic;
import net.minecraft.core.block.BlockLogicSign;
import net.minecraft.core.block.Blocks;
import net.minecraft.src.MillenaireBlocks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;



@Mixin(TileEntityRendererSign.class)
public abstract class LegacySignRendererMixin {
    @Redirect(method="doRender(Lnet/minecraft/client/render/tessellator/TessellatorGeneral;Lnet/minecraft/core/block/entity/TileEntitySign;DDDF)V",
            at=@At(value="INVOKE",target="Lnet/minecraft/core/block/Block;getLogic()Lnet/minecraft/core/block/BlockLogic;",ordinal=0),require=1)
    private BlockLogic lb$signLogic(Block<?> nativeBlock) {
        BlockLogic logic=nativeBlock.getLogic();
        if(logic instanceof BlockLogicSign) return logic;
        Object shim=LegacyContentRegistry.shimOf(nativeBlock);
        if(shim instanceof MillenaireBlocks.Panel panel && panel.getRenderType()==-1) {
            return (panel.lb$isStandingPanel()?Blocks.SIGN_POST_PLANKS_OAK:Blocks.SIGN_WALL_PLANKS_OAK).getLogic();
        }
        return logic;
    }
}
