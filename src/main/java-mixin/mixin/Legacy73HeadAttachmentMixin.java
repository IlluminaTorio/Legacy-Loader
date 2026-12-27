package com.legacybridge.mixin;
import com.legacybridge.bridge.Legacy73HeadAttachment;
import net.minecraft.client.render.entity.MobRendererBiped;
import net.minecraft.client.render.block.model.BlockModelDispatcher;
import net.minecraft.core.block.Blocks;
import net.minecraft.client.render.item.model.ItemModelDispatcher;
import net.minecraft.client.render.renderer.GLRenderer;
import net.minecraft.client.render.tessellator.TessellatorGeneral;
import net.minecraft.core.entity.Mob;
import org.useless.dragonfly.models.entity.StaticEntityModel;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(MobRendererBiped.class)
public abstract class Legacy73HeadAttachmentMixin {
    @Shadow protected abstract StaticEntityModel getActiveModel(Mob mob);
    @Inject(method="renderAdditional(Lnet/minecraft/client/render/tessellator/TessellatorGeneral;Lnet/minecraft/core/entity/Mob;F)V",at=@At("HEAD"),require=1)
    private void lb$sourceHeadAttachment(TessellatorGeneral tess,Mob mob,float partialTick,CallbackInfo ci){
        var stack=Legacy73HeadAttachment.attachment(mob);if(stack==null)return;
        if(stack.itemID<0||stack.itemID>=Blocks.blocksList.length||Blocks.blocksList[stack.itemID]==null)return;
        var blockModel=BlockModelDispatcher.getInstance().getDispatch(Blocks.blocksList[stack.itemID]);
        if(blockModel==null||!blockModel.shouldItemRender3d())return;
        StaticEntityModel model=getActiveModel(mob);if(model==null||model.getTransform("head")==null||model.getTransform("head")==model.getTransform("legacybridge$missing_head"))return;
        var item=ItemModelDispatcher.getInstance().getDispatch(stack);if(item==null)return;
        GLRenderer.pushFrame();
        try{
            model.translateToBone("head");
            GLRenderer.modelM4f().scale(16,-16,16).translate(0,-.25f,0).scale(.625f,-.625f,.625f);
            item.render(tess,mob,stack,"legacybridge_head_attachment",true,1,GLRenderer.getLightIndex(),partialTick,false);
        }finally{GLRenderer.popFrame();}
    }
}
