package com.legacybridge.mixin;
import com.legacybridge.client.LegacyAether101Visuals;
import net.minecraft.client.render.entity.MobRendererPlayer;
import net.minecraft.client.render.tessellator.TessellatorGeneral;
import net.minecraft.core.entity.player.Player;
import org.useless.dragonfly.models.entity.StaticEntityModel;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value=MobRendererPlayer.class,remap=false)
public abstract class LegacyAether101PlayerRenderMixin {
    @Shadow protected abstract StaticEntityModel getActiveModel(Player player,boolean armsOnly);
    @Inject(method="renderAdditional(Lnet/minecraft/client/render/tessellator/TessellatorGeneral;Lnet/minecraft/core/entity/player/Player;F)V",at=@At("TAIL"),require=1)
    private void aether101$accessories(TessellatorGeneral tess,Player p,float pt,CallbackInfo ci){
        if(LegacyAether101Visuals.supported(p))LegacyAether101Visuals.thirdPerson(tess,p,getActiveModel(p,false),pt);
        if(com.legacybridge.LegacyE22Compat.active())com.legacybridge.client.LegacyE22Visuals.thirdPerson(tess,p,getActiveModel(p,false),pt);
    }
    @Inject(method="drawFirstPersonHand",at=@At("HEAD"),cancellable=true,require=1)
    private void aether101$cloak(TessellatorGeneral tess,Player p,boolean left,CallbackInfo ci){
        if(LegacyAether101Visuals.invisible(p))ci.cancel();
    }
    @Inject(method="drawFirstPersonHand",at=@At("TAIL"),require=1)
    private void aether101$gloves(TessellatorGeneral tess,Player p,boolean left,CallbackInfo ci){
        if(LegacyAether101Visuals.supported(p))LegacyAether101Visuals.hand(tess,p,getActiveModel(p,true),left);
    }
    @Inject(method="preRenderTransform(Lnet/minecraft/core/entity/player/Player;DDDFF)V",at=@At("TAIL"),require=1)
    private void legacy$swimTransform(Player p,double x,double y,double z,float yaw,float pt,CallbackInfo ci){ com.legacybridge.client.LegacyEarlySwimVisuals.rotate(p,pt); }
    @Inject(method="setupAnimations(Lnet/minecraft/core/entity/player/Player;Lorg/useless/dragonfly/models/entity/StaticEntityModel;FI)Lorg/useless/dragonfly/models/entity/StaticEntityModel;",at=@At("RETURN"),require=1)
    private void legacy$playerModelPose(Player p,StaticEntityModel model,float pt,int layer,
               org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<StaticEntityModel> cir){
        com.legacybridge.client.LegacyPlayerModelTweaks.apply(p,cir.getReturnValue(),pt);
        if(layer==0)com.legacybridge.client.LegacySmartMovingPose.apply(p,cir.getReturnValue(),pt);
        com.legacybridge.client.LegacyEarlySwimVisuals.apply(p,cir.getReturnValue(),pt);
    }
}
