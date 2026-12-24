package com.legacybridge.mixin;
import com.legacybridge.LegacyXieCompat;
import net.minecraft.core.block.*;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePosc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(BlockLogicEdible.class)
public abstract class LegacyXieCakeMixin{
 @Inject(method="onInteracted",at=@At("HEAD"),cancellable=true,require=1)
 private void lb$xieSlice(World w,TilePosc pos,Player p,Side side,double x,double y,CallbackInfoReturnable<Boolean> cir){
  if(!LegacyXieCompat.hungerActive()||!((Object)this instanceof BlockLogicCake)||w.isClientSide)return;
  if(p.getHealth()>=p.getMaxHealth()&&!LegacyXieCompat.hungry())return;
  p.heal(3);LegacyXieCompat.feedCake(3);int data=w.getBlockData(pos)+1;
  if(data>=6)w.setBlockTypeNotify(pos,Blocks.AIR);else{w.setBlockDataNotify(pos,data);w.markBlockDirty(pos);}cir.setReturnValue(true);
 }
}
