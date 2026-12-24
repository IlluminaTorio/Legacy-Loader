package com.legacybridge.mixin;
import java.util.Random;
import net.minecraft.core.block.BlockLogicFallingBlock;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePosc;
import com.legacybridge.LegacySandCastlesCompat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(BlockLogicFallingBlock.class)
public abstract class LegacySandCastlesFallingMixin {
 @Inject(method="updateTick",at=@At("HEAD"),cancellable=true,require=1)
 private void legacy$sandTick(World w,TilePosc p,Random r,boolean random,CallbackInfo ci){if(LegacySandCastlesCompat.tick(this,w,p,r))ci.cancel();}
 @Inject(method="onPlacedByWorld",at=@At("HEAD"),require=1)
 private void legacy$sandPlaced(World w,TilePosc p,CallbackInfo ci){LegacySandCastlesCompat.placed(this,w,p);}
}
