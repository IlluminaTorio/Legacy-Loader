package com.legacybridge.mixin;
import com.legacybridge.bridge.*;
import net.minecraft.core.entity.Mob;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.world.World;
import net.minecraft.core.block.*;
import net.minecraft.core.block.material.Materials;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value=Player.class,remap=false)
public abstract class LegacyEarlySwimPlayerMixin extends Mob implements LegacyEarlySwimPlayerControl {
    protected LegacyEarlySwimPlayerMixin(World world){super(world);}
    @Unique private boolean lb$swimming;
    @Unique private float lb$amount,lb$lastAmount;
    @Override public boolean isSwimming(){return lb$swimming;}
    @Override public float getSwimAmount(float p){return lb$lastAmount+(lb$amount-lb$lastAmount)*p;}
    @Override public void setSwimming(boolean value){
        if(!LegacyEarlySwim.active())return;
        if(value!=lb$swimming)lb$swimming=LegacyEarlySwim.resize((Player)(Object)this,value);
    }
    @Override public void lb$applyServerSwimPose(boolean value){
        if(!LegacyEarlySwim.active()||value==lb$swimming)return;
        lb$swimming=LegacyEarlySwim.resize((Player)(Object)this,value,false);
    }
    @Inject(method="setupScale",at=@At("RETURN"))
    private void lb$size(CallbackInfo ci){if(lb$swimming&&LegacyEarlySwim.active())LegacyEarlySwim.resize((Player)(Object)this,true);}
    @Inject(method="onLivingUpdate",at=@At("TAIL"))
    private void lb$tick(CallbackInfo ci){
        if(!LegacyEarlySwim.active())return;
        if(lb$swimming){
            Block<?> above=LegacyEarlySwim.oldBlock(world,(int)x,(int)Math.floor(y+1),(int)z);
            boolean free=above==null||above.getLogic() instanceof BlockLogicFluid;



            if(free&&(!isInWater()||(!LegacyEarlySwim.dedicated()&&moveForward==0&&moveStrafing==0)))setSwimming(false);
        }
        lb$lastAmount=lb$amount;
        lb$amount=lb$swimming?Math.min(1,lb$amount+.09F):Math.max(0,lb$amount-.09F);
    }
    @Inject(method="moveEntityWithHeading",at=@At("RETURN"))
    private void lb$motion(float strafe,float forward,CallbackInfo ci){
        if(!lb$swimming||!LegacyEarlySwim.active()||!isInWater()||isPassenger())return;
        var look=getViewVector(1);
        double vertical=look.y(),factor=vertical<-.2?.04:.1;
        if(vertical<=0||isJumping||world.isMaterialInBB(bb,Materials.WATER))yd+=(vertical-yd)*factor;
        xd+=(look.x()-xd)*.02500000037252903;zd+=(look.z()-zd)*.02500000037252903;
    }
}
