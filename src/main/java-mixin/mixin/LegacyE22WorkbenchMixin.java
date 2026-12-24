package com.legacybridge.mixin;
import net.minecraft.core.block.BlockLogic;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.enums.EnumDropCause;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePosc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(value=BlockLogic.class,remap=false)
public abstract class LegacyE22WorkbenchMixin {
 @Inject(method="dropWithCause",at=@At("HEAD"),cancellable=true,require=1)
 private void lb$sourceWorkbench(World world,EnumDropCause cause,TilePosc pos,int meta,TileEntity tile,Player player,CallbackInfo ci){
  if(((BlockLogic)(Object)this).id()==Blocks.WORKBENCH.id()&&!com.legacybridge.LegacyE22Compat.workbenchDrop(player))ci.cancel();
 }
}
