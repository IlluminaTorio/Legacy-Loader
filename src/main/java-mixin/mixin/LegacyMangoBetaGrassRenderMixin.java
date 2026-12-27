package com.legacybridge.mixin;
import com.legacybridge.LegacyMangoBetaTweaksCompat;
import net.minecraft.client.render.block.model.BlockModelCrossedSquares;
import net.minecraft.client.render.block.model.BlockModel;
import net.minecraft.client.render.tessellator.TessellatorGeneral;
import net.minecraft.core.world.WorldSource;
import net.minecraft.core.world.pos.TilePosc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
@Mixin(value=BlockModelCrossedSquares.class,remap=false)public abstract class LegacyMangoBetaGrassRenderMixin {
 @Inject(method="render(Lnet/minecraft/client/render/tessellator/TessellatorGeneral;Lnet/minecraft/core/world/WorldSource;Lnet/minecraft/core/world/pos/TilePosc;)Z",at=@At("HEAD"),cancellable=true,require=1)
 private void ll$mangoHide(TessellatorGeneral t,WorldSource w,TilePosc p,CallbackInfoReturnable<Boolean> ci){if(LegacyMangoBetaTweaksCompat.hidden(((BlockModel)(Object)this).block))ci.setReturnValue(false);}
}
