package com.legacybridge.mixin;

import com.mojang.nbt.tags.CompoundTag;
import net.minecraft.core.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;




@Mixin(value=Player.class,remap=false)
public abstract class FutureExperienceMixin {
    @Unique public int ll$betaXp, ll$betaLevel, ll$betaTotal;
    @Unique public int ll$releaseLevel, ll$releaseTotal;
    @Unique public float ll$releaseXp;

    @Unique private static long ll$xpClamp(long value,long low,long high){return Math.max(low,Math.min(value,high));}
    @Unique public int ll$betaXpCap(){
        return (int)Math.min(Integer.MAX_VALUE,10L*(1L+Math.max(0,ll$betaLevel)));
    }
    @Unique public int ll$releaseXpCap(){
        return (int)Math.min(Integer.MAX_VALUE,7L+(Math.max(0,ll$releaseLevel)*7L>>1));
    }
    @Unique public void ll$addBetaXp(int amount){
        long points=(long)ll$betaXp+amount;
        ll$betaTotal=(int)ll$xpClamp((long)ll$betaTotal+amount,Integer.MIN_VALUE,Integer.MAX_VALUE);
        if(ll$betaLevel<0)ll$betaLevel=0;
        while(points>=ll$betaXpCap() && ll$betaLevel<Integer.MAX_VALUE){
            points-=ll$betaXpCap();
            ll$betaLevel++;
        }
        ll$betaXp=(int)ll$xpClamp(points,Integer.MIN_VALUE,Integer.MAX_VALUE);
    }
    @Unique public void ll$addReleaseXp(int amount){
        ((Player)(Object)this).score+=amount;
        int granted=(int)ll$xpClamp((long)amount,Integer.MIN_VALUE,(long)Integer.MAX_VALUE-Math.max(0,ll$releaseTotal));
        ll$releaseTotal=(int)ll$xpClamp((long)ll$releaseTotal+granted,Integer.MIN_VALUE,Integer.MAX_VALUE);
        if(!Float.isFinite(ll$releaseXp) || ll$releaseXp>1F)ll$releaseXp=0;
        if(ll$releaseLevel<0)ll$releaseLevel=0;
        ll$releaseXp+=granted/(float)ll$releaseXpCap();
        while(ll$releaseXp>=1F && ll$releaseLevel<Integer.MAX_VALUE){
            float remainder=(ll$releaseXp-1F)*ll$releaseXpCap();
            ll$releaseLevel++;
            ll$releaseXp=remainder/ll$releaseXpCap();
        }
    }
    @Unique public void ll$removeReleaseLevels(int count){
        ll$releaseLevel=(int)ll$xpClamp((long)ll$releaseLevel-count,0,Integer.MAX_VALUE);
    }

    @Inject(method="addAdditionalSaveData",at=@At("TAIL"))
    private void ll$writeExperience(CompoundTag root,CallbackInfo ci){
        if(ll$betaXp==0 && ll$betaLevel==0 && ll$betaTotal==0 &&
           ll$releaseXp==0 && ll$releaseLevel==0 && ll$releaseTotal==0)return;
        var tag=new CompoundTag();
        tag.putInt("BetaPoints",ll$betaXp);
        tag.putInt("BetaLevel",ll$betaLevel);
        tag.putInt("BetaTotal",ll$betaTotal);
        tag.putFloat("ReleaseFraction",ll$releaseXp);
        tag.putInt("ReleaseLevel",ll$releaseLevel);
        tag.putInt("ReleaseTotal",ll$releaseTotal);
        root.putCompound("LegacyBridgeFutureXP",tag);
    }
    @Inject(method="readAdditionalSaveData",at=@At("TAIL"))
    private void ll$readExperience(CompoundTag root,CallbackInfo ci){
        var tag=root.containsKey("LegacyBridgeFutureXP")?root.getCompound("LegacyBridgeFutureXP"):new CompoundTag();
        ll$betaXp=tag.getInteger("BetaPoints");
        ll$betaLevel=Math.max(0,tag.getInteger("BetaLevel"));
        ll$betaTotal=tag.getInteger("BetaTotal");
        ll$releaseXp=tag.getFloat("ReleaseFraction");
        if(!Float.isFinite(ll$releaseXp)||ll$releaseXp>1F)ll$releaseXp=0;
        ll$releaseLevel=Math.max(0,tag.getInteger("ReleaseLevel"));
        ll$releaseTotal=tag.getInteger("ReleaseTotal");
    }
}
