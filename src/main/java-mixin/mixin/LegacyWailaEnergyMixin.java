package com.legacybridge.mixin;

import com.legacybridge.LegacyWailaData;
import com.legacybridge.client.LegacyWailaOverlay;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.item.ItemStack;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Pseudo
@Mixin(targets="toufoumaster.btwaila.gui.components.AdvancedInfoComponent",remap=false)
public abstract class LegacyWailaEnergyMixin {
    @Unique private static final String METHOD="drawFunctionalBlocksData(Lnet/minecraft/core/block/entity/TileEntity;)V";
    @Inject(method=METHOD,at=@At("TAIL"),require=0,remap=false)
    private void lb$legacyEnergy(TileEntity tile,CallbackInfo ci){
        LegacyWailaOverlay.appendEnergy(this,tile);
    }
}
