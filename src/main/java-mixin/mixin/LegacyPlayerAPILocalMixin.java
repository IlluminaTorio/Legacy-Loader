package com.legacybridge.mixin;
import com.legacybridge.LegacyPlayerBases;
import com.mojang.nbt.tags.CompoundTag;
import net.minecraft.core.entity.player.Player;
import net.minecraft.client.entity.player.PlayerLocal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(value=PlayerLocal.class,remap=false)
public abstract class LegacyPlayerAPILocalMixin {
    @Inject(method="checkAndPushInTile",at=@At("HEAD"),cancellable=true,require=1)
    private void legacy$pushOut(double x,double y,double z,org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<Boolean> cir){
        if(com.legacybridge.LegacyPlayerAPIMovement.pushOut((Player)(Object)this,x,y,z))cir.setReturnValue(false);
    }
    @Inject(method="updateAI",at=@At("HEAD"),cancellable=true,require=1)
    private void legacy$input(CallbackInfo ci){if(com.legacybridge.LegacyPlayerAPIMovement.updateInput((Player)(Object)this))ci.cancel();}

    @Inject(method="<init>",at=@At("TAIL"))
    private void legacy$attach(CallbackInfo ci){LegacyPlayerBases.initialize((Player)(Object)this);com.legacybridge.LegacySkillsState.initialize((Player)(Object)this);}
    @Inject(method="onLivingUpdate",at=@At("TAIL"))
    private void legacy$update(CallbackInfo ci){LegacyPlayerBases.tick((Player)(Object)this);com.legacybridge.LegacySkillsState.tick((Player)(Object)this);}
    @Inject(method="readAdditionalSaveData",at=@At("TAIL"))
    private void legacy$read(CompoundTag tag,CallbackInfo ci){LegacyPlayerBases.read((Player)(Object)this,tag);com.legacybridge.LegacySkillsState.read((Player)(Object)this,tag);}
    @Inject(method="addAdditionalSaveData",at=@At("TAIL"))
    private void legacy$write(CompoundTag tag,CallbackInfo ci){LegacyPlayerBases.write((Player)(Object)this,tag);com.legacybridge.LegacySkillsState.write((Player)(Object)this,tag);}
    @Inject(method="closeScreen",at=@At("TAIL"))
    private void legacy$close(CallbackInfo ci){LegacyPlayerBases.override((Player)(Object)this,"onExitGUI",new Class<?>[0]);}
}
