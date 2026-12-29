package com.legacybridge.mixin;
import java.util.ArrayList;
import com.legacybridge.LegacyShapelessMatcher;
import org.spongepowered.asm.mixin.Unique;
import net.minecraft.core.data.registry.recipe.RecipeSymbol;
import net.minecraft.core.data.registry.recipe.entry.RecipeEntryCraftingShapeless;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.player.inventory.container.ContainerCrafting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(value=RecipeEntryCraftingShapeless.class,remap=false)
public abstract class LegacyExtendedShapelessCraftingMixin implements LegacyShapelessMatcher.SourceEntry {
    @Unique private boolean legacybridge$sourceMatching;
    @Override public void legacybridge$enableSourceMatching(){legacybridge$sourceMatching=true;}
    @Inject(method="matches(Lnet/minecraft/core/player/inventory/container/ContainerCrafting;)Z",at=@At("HEAD"),cancellable=true,require=1)
    private void legacybridge$matchExtended(ContainerCrafting grid,CallbackInfoReturnable<Boolean> cir){
        if(legacybridge$sourceMatching){
            var input=((RecipeEntryCraftingShapeless)(Object)this).getInput();
            cir.setReturnValue(LegacyShapelessMatcher.matches(input,grid.getContainerSize(),grid::getItem,RecipeSymbol::matches));
            return;
        }
        int width=((LegacyCraftGridSizeAccessor)(Object)grid).legacybridge$gridWidth();
        if(width<=0||width<=3&&grid.getContainerSize()/width<=3)return;
        RecipeEntryCraftingShapeless recipe=(RecipeEntryCraftingShapeless)(Object)this;
        var remaining=new ArrayList<RecipeSymbol>(recipe.getInput());
        for(int i=0;i<grid.getContainerSize();i++){
            ItemStack stack=grid.getItem(i);if(stack==null)continue;
            boolean found=false;var iter=remaining.iterator();
            while(iter.hasNext())if(iter.next().matches(stack)){iter.remove();found=true;break;}
            if(!found){cir.setReturnValue(false);return;}
        }
        cir.setReturnValue(remaining.isEmpty());
    }
}
