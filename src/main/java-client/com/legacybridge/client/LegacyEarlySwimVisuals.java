package com.legacybridge.client;
import com.legacybridge.bridge.*;
import net.minecraft.core.entity.player.Player;
import net.minecraft.client.render.model.ModelBiped;
import net.minecraft.client.render.model.Cube;
import net.minecraft.client.render.renderer.GLRenderer;
import org.useless.dragonfly.models.entity.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
public final class LegacyEarlySwimVisuals {
    private LegacyEarlySwimVisuals(){}
    private static ModelBiped source;
    private static java.lang.reflect.Method amount,animate;
    private static boolean warned;
    private static boolean load() throws ReflectiveOperationException{
        if(source!=null)return true;
        Class<?> c=Class.forName("baguchan.better_with_aquatic.client.LegacyBridgeSwimPose");
        source=(ModelBiped)c.getConstructor().newInstance();amount=c.getMethod("setSwimAmount",float.class);
        animate=c.getMethod("setRotationAngles",float.class,float.class,float.class,float.class,float.class,float.class,CallbackInfo.class);return true;
    }
    private static void seed(BoneTransform bone,Cube part){if(bone==null)return;part.rotateAngleX=(float)-bone.rotX;part.rotateAngleY=(float)bone.rotY;part.rotateAngleZ=(float)-bone.rotZ;}
    private static void write(BoneTransform bone,Cube part){if(bone==null)return;bone.rotX=-part.rotateAngleX;bone.rotY=part.rotateAngleY;bone.rotZ=-part.rotateAngleZ;}
    public static void apply(Player p,StaticEntityModel model,float pt){
        if(!LegacyEarlySwim.active()||!(p instanceof LegacyEarlySwimState state)||model==null)return;
        float swim=state.getSwimAmount(pt);if(swim<=0)return;
        try{
            if(!load())return;
            var left=model.getTransform("leftArm");var right=model.getTransform("rightArm");var leftLeg=model.getTransform("leftLeg");var rightLeg=model.getTransform("rightLeg");
            seed(left,source.armLeft);seed(right,source.armRight);seed(leftLeg,source.legLeft);seed(rightLeg,source.legRight);
            amount.invoke(source,swim);
            float walk=LegacyEntityBridge.getLimbSwing(p,pt),amp=LegacyEntityBridge.getLimbYaw(p,pt);
            animate.invoke(source,walk,amp,p.tickCount+pt,0F,p.xRot,.0625F,null);
            write(left,source.armLeft);write(right,source.armRight);write(leftLeg,source.legLeft);write(rightLeg,source.legRight);
        }catch(ReflectiveOperationException|LinkageError failure){if(!warned){warned=true;com.legacybridge.Logger.warn("[bta-early-swim] source bone animation failed: "+failure);}}
    }
    public static void rotate(Player p,float pt){
        if(!LegacyEarlySwim.active()||!(p instanceof LegacyEarlySwimState state)||!p.isAlive()||p.isPlayerSleeping())return;
        float amount=state.getSwimAmount(pt);if(amount<=0)return;
        float pitch=p.isInWater()?p.xRot:-0F;
        var matrix=GLRenderer.modelM4f();
        matrix.translate(0,4.8F*amount,0).rotateX((float)Math.toRadians((-90-pitch)*amount)).translate(0,-12F*amount,0);
    }
}
