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
@Mixin(targets="toufoumaster.btwaila.gui.components.WailaTextComponent",remap=false)
public abstract class LegacyWailaNameMixin {
    @Unique private static final String METHOD="getEntityName(Lnet/minecraft/core/entity/Entity;)Ljava/lang/String;";
    @Inject(method=METHOD,at=@At("HEAD"),cancellable=true,require=0,remap=false)
    private static void lb$legacyName(Entity actor,CallbackInfoReturnable<String> ci){
        String name=LegacyWailaData.villagerLabel(actor);
        if(name!=null)ci.setReturnValue(name);
    }
}
