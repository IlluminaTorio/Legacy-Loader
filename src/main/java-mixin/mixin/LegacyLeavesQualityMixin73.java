package com.legacybridge.mixin;

import com.legacybridge.client.LegacyLeafQuality73;
import net.minecraft.client.option.GameSettings;
import net.minecraft.client.option.enums.LeavesQuality;
import net.minecraft.client.render.block.model.BlockModelLeaves;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.WorldSource;
import net.minecraft.core.world.pos.TilePosc;
import org.joml.primitives.AABBdc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockModelLeaves.class)
public abstract class LegacyLeavesQualityMixin73 implements LegacyLeafQuality73 {
    @Unique private boolean legacybridge$legacyLeafModel;

    @Override public void legacybridge$enableLeafQuality() { legacybridge$legacyLeafModel = true; }

    @Inject(method="shouldSideBeRendered(Lnet/minecraft/core/world/WorldSource;Lorg/joml/primitives/AABBdc;Lnet/minecraft/core/world/pos/TilePosc;Lnet/minecraft/core/util/helper/Side;)Z", at=@At("HEAD"), cancellable=true)
    private void legacybridge$matchNativeLeaves(WorldSource world, AABBdc bounds, TilePosc neighbor, Side side, CallbackInfoReturnable<Boolean> cir) {
        if (!legacybridge$legacyLeafModel) return;
        BlockModelLeaves<?> model = (BlockModelLeaves<?>)(Object)this;
        if (world.getBlockType(neighbor) != model.block) return;
        if (GameSettings.LEAVES_QUALITY.value != LeavesQuality.FANCY) {
            cir.setReturnValue(false);
        } else {
            cir.setReturnValue(!world.isBlockOpaqueCube(neighbor));
        }
    }
}
