package com.legacybridge.mixin;

import com.legacybridge.LegacyPamHarvestCompat;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePosc;
import net.minecraft.core.util.helper.Side;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

                                                                                                        
@Mixin(value=net.minecraft.src.Block.class,remap=false)
public abstract class LegacyPamFertilizeMixin {
    @Inject(method="onBonemealUsed",at=@At("HEAD"),cancellable=true,require=1)
    private void lb$pamVoid(ItemStack stack,Player player,World world,TilePosc pos,Side side,double h,double v,CallbackInfoReturnable<Boolean> ci) {
        Boolean changed=LegacyPamHarvestCompat.fertilize(this,stack,player,world,pos);
        if(changed!=null)ci.setReturnValue(changed);
    }
}
