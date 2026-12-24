package com.legacybridge.mixin;

import com.legacybridge.LegacyCalendarBridge;
import net.minecraft.core.world.World;
import net.minecraft.core.world.season.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value=SeasonManagerCycle.class,remap=false)
public abstract class LegacyCalendarMixin extends SeasonManager {
    protected LegacyCalendarMixin(World world){super(world);}
    @Inject(method="getCurrentSeason",at=@At("HEAD"),cancellable=true,require=1)
    private void lb$season(CallbackInfoReturnable<Season> ci){var c=LegacyCalendarBridge.get(world);if(c!=null)ci.setReturnValue(c.season());}
    @Inject(method="getSeasonProgress",at=@At("HEAD"),cancellable=true,require=1)
    private void lb$progress(CallbackInfoReturnable<Float> ci){var c=LegacyCalendarBridge.get(world);if(c!=null)ci.setReturnValue(c.progress());}
    @Inject(method="getDayInSeason",at=@At("HEAD"),cancellable=true,require=1)
    private void lb$day(CallbackInfoReturnable<Integer> ci){var c=LegacyCalendarBridge.get(world);if(c!=null)ci.setReturnValue(c.day());}
    @Inject(method="getSeasonLengthTicks",at=@At("HEAD"),cancellable=true,require=1)
    private void lb$length(Season season,CallbackInfoReturnable<Integer> ci){var c=LegacyCalendarBridge.get(world);if(c!=null&&getSeasons().contains(season))ci.setReturnValue(c.length()*24000);}
    @Inject(method="getYearLengthTicks",at=@At("HEAD"),cancellable=true,require=1)
    private void lb$yearLength(CallbackInfoReturnable<Integer> ci){var c=LegacyCalendarBridge.get(world);if(c!=null)ci.setReturnValue(c.length()*96000);}
    @Inject(method="getYearProgress",at=@At("HEAD"),cancellable=true,require=1)
    private void lb$yearProgress(CallbackInfoReturnable<Float> ci){var c=LegacyCalendarBridge.get(world);if(c!=null)ci.setReturnValue((getSeasons().indexOf(c.season())+c.progress())/4f);}
}
