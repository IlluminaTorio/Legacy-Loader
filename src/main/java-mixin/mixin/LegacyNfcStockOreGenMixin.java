package com.legacybridge.mixin;

import java.util.Random;
import it.unimi.dsi.fastutil.ints.Int2IntArrayMap;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePosc;
import net.minecraft.core.world.generate.feature.WorldFeatureOre;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value=WorldFeatureOre.class,remap=false)
public abstract class LegacyNfcStockOreGenMixin {
    @Shadow @Final private int minableBlockId;
    @Shadow @Final private Int2IntArrayMap variantMap;
    @Inject(method="place(Lnet/minecraft/core/world/World;Ljava/util/Random;Lnet/minecraft/core/world/pos/TilePosc;)Z",at=@At("HEAD"),cancellable=true,require=1)
    private void lb$nfcOre(World world,Random random,TilePosc pos,CallbackInfoReturnable<Boolean> ci){
        if(com.legacybridge.bridge.LegacyNfcOreProgression.suppress(world,minableBlockId,variantMap))ci.setReturnValue(false);
    }
}
