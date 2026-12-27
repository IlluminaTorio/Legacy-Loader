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
@Mixin(targets="toufoumaster.btwaila.gui.components.DropIconComponent",remap=false)
public abstract class LegacyWailaIconMixin {
    @Unique private static final String METHOD="getEntityIcon(Lnet/minecraft/core/entity/Entity;)Lnet/minecraft/core/item/ItemStack;";
    @Inject(method=METHOD,at=@At("HEAD"),cancellable=true,require=0,remap=false)
    private void lb$legacyIcon(Entity actor,CallbackInfoReturnable<ItemStack> ci){
        ItemStack icon=LegacyWailaData.villagerIcon(actor);
        if(icon!=null)ci.setReturnValue(icon);
    }
}
