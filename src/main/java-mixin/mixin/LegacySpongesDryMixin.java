package com.legacybridge.mixin;
import com.legacybridge.LegacySpongesBaseCompat;
import net.minecraft.core.block.BlockLogic;import net.minecraft.core.block.BlockLogicSponge;import net.minecraft.core.world.World;import net.minecraft.core.world.pos.TilePosc;
import org.spongepowered.asm.mixin.Mixin;import org.spongepowered.asm.mixin.injection.*;import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(value=BlockLogicSponge.class,remap=false)
public abstract class LegacySpongesDryMixin {
 @Inject(method="onPlacedByWorld",at=@At("HEAD"),cancellable=true,require=1)
 private void lb$sourceDryPlace(World w,TilePosc pos,CallbackInfo ci){
  if(LegacySpongesBaseCompat.exactDry((BlockLogic)(Object)this)){LegacySpongesBaseCompat.absorb(w,pos);ci.cancel();}
 }
 @ModifyConstant(method="onRemoved",constant=@Constant(intValue=2),require=6)
 private int lb$sourceDryRemovedRadius(int v){return LegacySpongesBaseCompat.exactDry((BlockLogic)(Object)this)?3:v;}
}
