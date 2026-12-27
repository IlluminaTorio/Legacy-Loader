package com.legacybridge.mixin;
import com.legacybridge.bridge.Legacy73ArmorSkin;
import net.minecraft.client.render.entity.MobRendererBipedArmored;
import net.minecraft.core.entity.Mob;
import org.useless.dragonfly.models.entity.StaticEntityModel;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(MobRendererBipedArmored.class)
public abstract class Legacy73ArmorTextureMixin {
    @Unique private Legacy73ArmorSkin.Skin lb$sourceSkin;
    @Inject(method="getAndSetupModelForLayer(Lnet/minecraft/core/entity/Mob;FFI)Lorg/useless/dragonfly/models/entity/StaticEntityModel;",at=@At("HEAD"),require=1)
    private void lb$sourceArmorTexture(Mob mob,float brightness,float partialTick,int layer,CallbackInfoReturnable<StaticEntityModel> ci){
        lb$sourceSkin=Legacy73ArmorSkin.resolve(mob,layer);
    }
    @ModifyArg(method="getAndSetupModelForLayer(Lnet/minecraft/core/entity/Mob;FFI)Lorg/useless/dragonfly/models/entity/StaticEntityModel;",at=@At(value="INVOKE",target="Lnet/minecraft/client/render/entity/MobRendererBipedArmored;bindTexture(Ljava/lang/String;)V",ordinal=3),index=0,require=1)
    private String lb$sourceArmorResource(String nativeTexture){
        return lb$sourceSkin==null?nativeTexture:lb$sourceSkin.texture();
    }
}
