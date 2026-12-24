package com.legacybridge.mixin;
import com.legacybridge.LegacySpongesBaseCompat;
import net.minecraft.core.block.BlockLogic;import net.minecraft.core.block.Block;import net.minecraft.core.world.World;import net.minecraft.core.world.pos.TilePosc;
import org.spongepowered.asm.mixin.Mixin;import org.spongepowered.asm.mixin.injection.*;import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(value=BlockLogic.class,remap=false)
public abstract class LegacySpongesNeighborMixin {
 @Inject(method="onNeighborChanged",at=@At("HEAD"),require=1)
 private void lb$sourceSpongeNeighbor(World w,TilePosc pos,Block<?> neighbor,CallbackInfo ci){
  if(LegacySpongesBaseCompat.exactDry((BlockLogic)(Object)this))LegacySpongesBaseCompat.absorb(w,pos);
 }
}
