package com.legacybridge.mixin;
import com.legacybridge.LegacyShardsCompat;
import net.minecraft.core.block.BlockLogicIce;
import net.minecraft.core.enums.LightLayer;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePosc;
import java.util.Random;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(BlockLogicIce.class)
public abstract class LegacyShardsIceMixin {
 @Inject(method="updateTick",at=@At("HEAD"),require=1)
 private void legacyIceMelt(World w,TilePosc pos,Random r,boolean random,CallbackInfo ci){var b=w.getBlockType(pos);if(!w.isClientSide&&b.getLogic()==(Object)this&&w.getSavedLightValue(LightLayer.Block,pos)>11-b.lightBlock()){var stack=LegacyShardsCompat.melt(this);if(stack!=null)w.dropItem(pos,stack);}}
}
