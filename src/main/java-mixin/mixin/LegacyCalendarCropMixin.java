package com.legacybridge.mixin;

import com.legacybridge.LegacyCalendarBridge;
import java.util.ArrayList;
import net.minecraft.core.block.BlockLogicCropsWheat;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.enums.EnumDropCause;
import net.minecraft.core.item.*;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePosc;
import net.minecraft.core.world.season.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

                                                                              
                                                          
@Mixin(value=BlockLogicCropsWheat.class,remap=false)
public abstract class LegacyCalendarCropMixin {
    @Redirect(method="getGrowthRate",at=@At(value="FIELD",target="Lnet/minecraft/core/world/season/Season;cropGrowthFactor:F"),require=1)
    private float lb$growth(Season season,World world,TilePosc pos){
        var policy=LegacyCalendarBridge.cropPolicy(world);
        if(policy==null)return season.cropGrowthFactor;
        float rate=season==Seasons.OVERWORLD_SUMMER?policy.summerFactor():1f;
        return Float.isFinite(rate)?Math.max(0,Math.min(4,rate)):1f;
    }
    @Inject(method="getBreakResult",at=@At("RETURN"),cancellable=true,require=1)
    private void lb$harvest(World world,EnumDropCause cause,int data,TileEntity tile,CallbackInfoReturnable<ItemStack[]> ci){
        var policy=LegacyCalendarBridge.cropPolicy(world);
        if(policy==null||world.isClientSide||cause==EnumDropCause.PICK_BLOCK||cause==EnumDropCause.SILK_TOUCH||data!=7||ci.getReturnValue()==null)return;
        var list=new ArrayList<ItemStack>();
        for(ItemStack item:ci.getReturnValue())if(item!=null&&item.getItem()!=Items.SEEDS_WHEAT)list.add(item);
                                                                             
                                                                    
        int extra=0;
        if(world.getSeasonManager().getCurrentSeason()==Seasons.OVERWORLD_FALL)
            for(int i=0;i<Math.max(0,Math.min(63,policy.autumnBonus()));i++)if(world.rand.nextInt(2)==0)extra++;
        if(extra>0)list.add(new ItemStack(Items.WHEAT,extra));
        if(!policy.disableMatureSeeds()&&world.rand.nextInt(2)==0)list.add(new ItemStack(Items.SEEDS_WHEAT));
        ci.setReturnValue(list.toArray(new ItemStack[0]));
    }
}
