package com.legacybridge.mixin;
import com.legacybridge.client.LegacyItemModelPoses73;
import com.legacybridge.client.LegacyHeldItemPose73;
import net.minecraft.client.render.item.model.ItemModelStandard;
import net.minecraft.client.render.tessellator.TessellatorGeneral;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.item.ItemStack;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.useless.dragonfly.DisplayPos;
@Mixin(value=ItemModelStandard.class,remap=false)
public abstract class LegacyItemModelPoseMixin73 implements LegacyItemModelPoses73.State {
    @Unique private boolean legacybridge$full3D73,legacybridge$rotate73;
    @Override public void legacybridge$full3D73(){legacybridge$full3D73=true;}
    @Override public void legacybridge$rotate73(){legacybridge$rotate73=true;}
    @Override public boolean legacybridge$isFull3D73(){return legacybridge$full3D73;}
    @Override public boolean legacybridge$shouldRotate73(){return legacybridge$rotate73;}
    @Redirect(method="render",at=@At(value="INVOKE",target="Lnet/minecraft/client/render/item/model/ItemModelStandard;getDisplayPos(Ljava/lang/String;)Lorg/useless/dragonfly/DisplayPos;"))
    private DisplayPos legacybridge$authoredHeldPose(ItemModelStandard model,String display,TessellatorGeneral tess,Entity entity,ItemStack stack,String position,boolean items3d,int count,byte light,float partialTick,boolean mirror){
        return LegacyHeldItemPose73.apply(model,display,entity,stack,mirror);
    }
}
