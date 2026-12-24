package com.legacybridge.mixin;
import net.minecraft.core.data.registry.recipe.RecipeSymbol;
import net.minecraft.core.data.registry.recipe.entry.RecipeEntryCraftingShaped;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.player.inventory.container.ContainerCrafting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
                                                                               
                                                                              
                                                                                       
@Mixin(value=RecipeEntryCraftingShaped.class,remap=false)
public abstract class LegacyExtendedShapedCraftingMixin {
    @Inject(method="matches(Lnet/minecraft/core/player/inventory/container/ContainerCrafting;)Z",at=@At("HEAD"),cancellable=true,require=1)
    private void legacybridge$matchExtended(ContainerCrafting grid,CallbackInfoReturnable<Boolean> cir){
        int width=((LegacyCraftGridSizeAccessor)(Object)grid).legacybridge$gridWidth();
        if(width<=0)return;
        int height=grid.getContainerSize()/width;
        if(width<=3&&height<=3)return;
        RecipeEntryCraftingShaped recipe=(RecipeEntryCraftingShaped)(Object)this;
        int rw=recipe.recipeWidth,rh=recipe.recipeHeight;
        RecipeSymbol[] symbols=recipe.getInput();
        for(int x=0;x<=width-rw;x++)for(int y=0;y<=height-rh;y++){
            if((recipe.allowMirrored&&legacybridge$matchesAt(grid,symbols,width,height,rw,rh,x,y,true))||legacybridge$matchesAt(grid,symbols,width,height,rw,rh,x,y,false)){
                cir.setReturnValue(true);return;
            }
        }
        cir.setReturnValue(false);
    }
    private static boolean legacybridge$matchesAt(ContainerCrafting grid,RecipeSymbol[] symbols,int width,int height,int rw,int rh,int ox,int oy,boolean mirror){
        for(int y=0;y<height;y++)for(int x=0;x<width;x++){
            int rx=x-ox,ry=y-oy;
            RecipeSymbol symbol=rx>=0&&ry>=0&&rx<rw&&ry<rh?symbols[(mirror?rw-rx-1:rx)+ry*rw]:null;
            ItemStack stack=grid.getItem(x+y*width);
            if(stack==null&&symbol==null)continue;
            if(stack==null||symbol==null||!symbol.matches(stack))return false;
        }
        return true;
    }
}
