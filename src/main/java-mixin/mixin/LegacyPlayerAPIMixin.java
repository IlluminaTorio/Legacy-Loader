package com.legacybridge.mixin;

import com.legacybridge.LegacyPlayerBases;
import java.util.*;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.block.Block;
import net.minecraft.core.util.helper.DamageType;
import net.minecraft.src.Container;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value=Player.class,remap=false)
public abstract class LegacyPlayerAPIMixin implements LegacyPlayerBases.Access{
                                                                                  
    @Unique public List<Object> playerBases=new ArrayList<>();
    @Unique public Container inventorySlots;
    @Unique private Set<Class<?>> legacy$attempts=new HashSet<>();
    @Override public List<Object> legacy$playerBases(){return playerBases;}
    @Override public Set<Class<?>> legacy$attemptedBases(){return legacy$attempts;}
    @Override public void legacy$rememberMenu(Object menu){if(menu instanceof Container c)inventorySlots=c;}
    @Inject(method="getMaxHealth",at=@At("RETURN"),cancellable=true)
    private void legacy$maxHealth(CallbackInfoReturnable<Integer> cir){
        Player player=(Player)(Object)this;
        cir.setReturnValue(LegacyPlayerBases.maxHealth(player,com.legacybridge.LegacyMoreHealthCompat.maximum(player,cir.getReturnValue())));
    }
    @Inject(method="defineSynchedData",at=@At("TAIL"),require=1)
    private void legacy$moreHealthDefine(CallbackInfo ci){com.legacybridge.LegacyMoreHealthCompat.define((Player)(Object)this);}
    @Inject(method="tick",at=@At("TAIL"),require=1)
    private void legacy$moreHealthTick(CallbackInfo ci){com.legacybridge.LegacyMoreHealthCompat.tick((Player)(Object)this);}
    @Inject(method="addAdditionalSaveData",at=@At("TAIL"),require=1)
    private void legacy$moreHealthSave(com.mojang.nbt.tags.CompoundTag tag,CallbackInfo ci){com.legacybridge.LegacyMoreHealthCompat.save((Player)(Object)this,tag);}
    @Inject(method="readAdditionalSaveData",at=@At("HEAD"),require=1)
    private void legacy$moreHealthLoad(com.mojang.nbt.tags.CompoundTag tag,CallbackInfo ci){com.legacybridge.LegacyMoreHealthCompat.load((Player)(Object)this,tag);}
    @Inject(method="hurt",at=@At("HEAD"),cancellable=true)
    private void legacy$hurt(Entity attacker,int amount,DamageType type,CallbackInfoReturnable<Boolean> cir){
        if(LegacyPlayerBases.hurt((Player)(Object)this,attacker,amount))cir.setReturnValue(false);
    }
    @Inject(method="onDeath",at=@At("HEAD"))
    private void legacy$death(Entity killer,CallbackInfo ci){LegacyPlayerBases.death((Player)(Object)this,killer);}
    @Inject(method="getCurrentPlayerStrVsBlock",at=@At("RETURN"),cancellable=true)
    private void legacy$strength(Block<?> block,CallbackInfoReturnable<Float> cir){
        cir.setReturnValue(LegacyPlayerBases.strength((Player)(Object)this,block,cir.getReturnValue()));
    }
}
