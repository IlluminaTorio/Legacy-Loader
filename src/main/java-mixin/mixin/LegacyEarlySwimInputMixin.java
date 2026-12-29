package com.legacybridge.mixin;
import com.legacybridge.bridge.*;
import net.minecraft.client.input.PlayerInput;
import net.minecraft.client.option.GameSettings;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.block.material.Materials;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(value=PlayerInput.class,remap=false)
public abstract class LegacyEarlySwimInputMixin {
    @Shadow public float moveForward;
    @Unique private int lb$tap;
    @Unique private boolean lb$wasForward;
    @Inject(method="tick",at=@At("HEAD"))
    private void lb$before(Player p,CallbackInfo ci){lb$wasForward=moveForward>=.8F;if(lb$tap>0)lb$tap--;}
    @Inject(method="tick",at=@At("TAIL"))
    private void lb$after(Player p,CallbackInfo ci){
        if(!LegacyEarlySwim.active()||!com.legacybridge.client.LegacyEarlySwimClient.canPredict(p)||!(p instanceof LegacyEarlySwimState state)||p.isSneaking()||!p.isUnderLiquid(Materials.WATER))return;
        if(GameSettings.KEY_SPRINT.isPressed()&&moveForward>.0F)state.setSwimming(true);
        if(!lb$wasForward&&moveForward>=.8F){
            if(lb$tap>0)state.setSwimming(true);lb$tap=7;
        }
    }
}
