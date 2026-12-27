package com.legacybridge.mixin;

import com.legacybridge.Logger;
import com.legacybridge.bridge.LegacyMinecartMotionObserver;
import net.minecraft.core.entity.vehicle.EntityMinecart;
import net.minecraft.core.util.helper.MathHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;




@Mixin(value=EntityMinecart.class,remap=false)
public abstract class LegacyMinecartMotionObserverMixin implements LegacyMinecartMotionObserver.Attachment {
    @Unique private LegacyMinecartMotionObserver legacybridge$observer;
    @Unique private boolean legacybridge$observeTick;
    @Unique private int legacybridge$samples;
    @Unique private double legacybridge$fromX,legacybridge$fromZ,legacybridge$rawX,legacybridge$rawZ,legacybridge$limitX,legacybridge$limitZ;
    @Override public void legacybridge$observeMinecart(LegacyMinecartMotionObserver observer){legacybridge$observer=observer;}
    @Inject(method="tick",at=@At("HEAD"),require=1)
    private void legacybridge$beginObservation(CallbackInfo ci){
        if(legacybridge$observer==null)return;EntityMinecart cart=(EntityMinecart)(Object)this;
        if(cart.world.isClientSide)return;
        legacybridge$observeTick=true;legacybridge$samples=0;legacybridge$fromX=cart.x;legacybridge$fromZ=cart.z;
        legacybridge$rawX=legacybridge$rawZ=legacybridge$limitX=legacybridge$limitZ=0;
    }
    @Inject(method="motionIteration",at=@At(value="INVOKE",target="Lnet/minecraft/core/entity/vehicle/EntityMinecart;move(DDD)V",ordinal=0),require=1)
    private void legacybridge$observeRailMovement(CallbackInfo ci){
        if(!legacybridge$observeTick)return;EntityMinecart cart=(EntityMinecart)(Object)this;
        double riderScale=cart.passenger==null?1.0:0.75;
        double x=cart.xd*riderScale,z=cart.zd*riderScale;

        legacybridge$sample(x,z,MathHelper.clamp(x,-0.4,0.4),MathHelper.clamp(z,-0.4,0.4));
    }
    @Inject(method="motionIteration",at=@At(value="INVOKE",target="Lnet/minecraft/core/entity/vehicle/EntityMinecart;move(DDD)V",ordinal=1),require=1)
    private void legacybridge$observeOffRailMovement(CallbackInfo ci){
        if(!legacybridge$observeTick)return;EntityMinecart cart=(EntityMinecart)(Object)this;double x=cart.xd,z=cart.zd;legacybridge$sample(x,z,x,z);
    }
    @Unique private void legacybridge$sample(double rawX,double rawZ,double limitedX,double limitedZ){
        legacybridge$samples++;legacybridge$rawX+=rawX;legacybridge$rawZ+=rawZ;legacybridge$limitX+=limitedX;legacybridge$limitZ+=limitedZ;
    }
    @Inject(method="tick",at=@At("TAIL"),require=1)
    private void legacybridge$finishObservation(CallbackInfo ci){
        if(!legacybridge$observeTick)return;legacybridge$observeTick=false;LegacyMinecartMotionObserver observer=legacybridge$observer;
        if(observer==null||legacybridge$samples==0)return;
        try{if(!observer.onMotion((EntityMinecart)(Object)this,legacybridge$fromX,legacybridge$fromZ,legacybridge$rawX,legacybridge$rawZ,legacybridge$limitX,legacybridge$limitZ))legacybridge$observer=null;}
        catch(RuntimeException|LinkageError failure){legacybridge$observer=null;Logger.warn("[minecart] optional motion observer disabled: "+failure);}
    }
}
