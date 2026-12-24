package com.legacybridge.mixin;
import com.legacybridge.client.LegacyE22Visuals;
import net.minecraft.client.render.ItemRenderer;
import net.minecraft.client.render.item.model.ItemModel;
import net.minecraft.client.render.tessellator.TessellatorGeneral;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(value=ItemModel.class,remap=false)
public abstract class LegacyE22ItemPoseMixin {
 @Inject(method="renderFirstPerson",at=@At(value="INVOKE",target="Lnet/minecraft/client/render/item/model/ItemModel;render(Lnet/minecraft/client/render/tessellator/TessellatorGeneral;Lnet/minecraft/core/entity/Entity;Lnet/minecraft/core/item/ItemStack;Ljava/lang/String;ZIBFZ)V"),require=2)
 private void lb$slingPose(TessellatorGeneral t,ItemRenderer r,Player p,ItemStack s,byte light,float pt,CallbackInfo ci){LegacyE22Visuals.slingPose(p,s);}
}
