package com.legacybridge.mixin;

import java.util.Set;
import net.minecraft.client.render.terrain.ChunkRendererMultiDraw;
import net.minecraft.client.render.block.model.BlockModel;
import net.minecraft.client.render.block.model.BlockModelFluid;
import net.minecraft.client.render.block.model.BlockModelDispatcher;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.block.material.Materials;
import net.minecraft.core.world.WorldSource;
import net.minecraft.core.world.chunk.ChunkCache;
import net.minecraft.core.world.pos.TilePos;
import com.legacybridge.bridge.LegacyEarlyBlockApi;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;



@Mixin(value=ChunkRendererMultiDraw.class,remap=false)
public abstract class LegacyEarlyFluidRenderMixin {
 @Shadow protected abstract boolean renderBlock(WorldSource world,BlockModel<?> model,TilePos pos);
 @Unique private int lb$renderPass;
 @Unique private boolean lb$compositeSeen;
 @Unique private static boolean lb$isComposite(BlockModel<?> model){
   if(model instanceof BlockModelFluid || model.renderLayer()!=0 || model.block.getMaterial()!=Materials.WATER)return false;
   Object logic=model.block.getLogic();
   return logic instanceof LegacyEarlyBlockApi.Flowing || logic instanceof LegacyEarlyBlockApi.Still;
 }
 @Inject(method="rebuild",at=@At("HEAD"),require=1)
 private void lb$reset(boolean priority,CallbackInfoReturnable<Boolean> ci){lb$renderPass=0;lb$compositeSeen=false;}
 @Inject(method="rebuild",at=@At(value="INVOKE",target="Lnet/minecraft/client/render/block/model/BlockModel;renderLayer()I"),locals=LocalCapture.CAPTURE_FAILHARD,require=1)
 private void lb$pass(boolean priority,CallbackInfoReturnable<Boolean> ci,int radius,int passCount,ChunkCache cache,Set<?> tiles,TilePos pos,int pass,boolean more,boolean drawn,boolean drawing,Block<?> block,BlockModel<?> model){
  lb$renderPass=pass;
  if(pass==0&&lb$isComposite(model))lb$compositeSeen=true;
 }
 @Redirect(method="rebuild",at=@At(value="INVOKE",target="Lnet/minecraft/client/render/block/model/BlockModel;renderLayer()I"),require=1)
 private int lb$layer(BlockModel<?> model){return lb$renderPass==1&&lb$isComposite(model)?1:model.renderLayer();}
 @Redirect(method="rebuild",at=@At(value="INVOKE",target="Lnet/minecraft/client/render/terrain/ChunkRendererMultiDraw;renderBlock(Lnet/minecraft/core/world/WorldSource;Lnet/minecraft/client/render/block/model/BlockModel;Lnet/minecraft/core/world/pos/TilePos;)Z"),require=1)
 private boolean lb$render(ChunkRendererMultiDraw self,WorldSource world,BlockModel<?> model,TilePos pos){
  if(lb$renderPass==1&&lb$isComposite(model))model=BlockModelDispatcher.getInstance().getDispatch(Blocks.FLUID_WATER_STILL);
  return renderBlock(world,model,pos);
 }
 @ModifyVariable(method="rebuild",at=@At("LOAD"),index=8,require=1)
 private boolean lb$more(boolean more){return more||lb$compositeSeen;}
}
