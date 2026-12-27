package com.legacybridge.mixin;

import com.legacybridge.LegacyBridge;
import com.legacybridge.LegacyModContainer;
import com.mojang.nbt.tags.CompoundTag;
import java.util.UUID;
import java.util.Map;
import java.util.ConcurrentModificationException;
import net.minecraft.core.entity.animal.MobWolf;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.util.helper.UUIDHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;




@Mixin(MobWolf.class)
public abstract class LegacyWolfOwnerMixin {
    @Unique private static final String LB_OWNER_KEY = "LegacyBridgeWolfOwner";


    @Unique private volatile Map.Entry<UUID,String> lb$ownerIdentity;
    @Unique private volatile String lb$pendingOwnerName;
    @Unique private volatile boolean lb$ownerApiUsed;
    @Unique private boolean lb$loadingOwner;

    @Unique private MobWolf lb$wolf(){return (MobWolf)(Object)this;}
    @Unique private static boolean lb$legacyModsActive(){
        LegacyBridge bridge=LegacyBridge.get();
        return bridge!=null&&bridge.getModManager().getLoaded().stream().anyMatch(LegacyModContainer::active);
    }
    @Unique private static boolean lb$nonempty(String name){return name!=null&&!name.isEmpty();}
    @Unique private void lb$bindKnown(UUID uuid,String username){
        Map.Entry<UUID,String> old=lb$ownerIdentity;
        if(old==null||!uuid.equals(old.getKey())||!username.equals(old.getValue()))
            lb$ownerIdentity=Map.entry(uuid,username);
        lb$pendingOwnerName=null;
    }
    @Unique private void lb$clearName(){lb$ownerIdentity=null;lb$pendingOwnerName=null;}
    @Unique private Player lb$actualOwner(UUID uuid){
        MobWolf wolf=lb$wolf();if(uuid==null||wolf.world==null)return null;
        try{
            Player player=wolf.world.getPlayerEntityByUUID(uuid);
            return player!=null&&uuid.equals(player.uuid)&&lb$nonempty(player.username)?player:null;
        }catch(ConcurrentModificationException ignored){return null;}
    }
    @Unique private Player lb$actualPlayerNamed(String username){
        MobWolf wolf=lb$wolf();if(wolf.world==null||!lb$nonempty(username))return null;


        try{
            Player player=wolf.world.getPlayerEntityByName(username);
            if(player!=null&&player.uuid!=null&&username.equalsIgnoreCase(player.username))return player;
        }catch(ConcurrentModificationException ignored){}
        return null;
    }
    @Unique private boolean lb$resolvePending(){
        MobWolf wolf=lb$wolf();String pending=lb$pendingOwnerName;
        if(!lb$nonempty(pending)||wolf.getWolfOwner()!=null||wolf.world==null||wolf.world.isClientSide)return false;
        Player player=lb$actualPlayerNamed(pending);if(player==null)return false;
        wolf.setWolfOwner(player.uuid);lb$bindKnown(player.uuid,player.username);return true;
    }

    @Unique public String lb$getWolfOwnerName(){
        lb$ownerApiUsed=true;
        UUID uuid=lb$wolf().getWolfOwner();
        if(uuid==null){



            if(lb$nonempty(lb$pendingOwnerName)){
                String pending=lb$pendingOwnerName;
                lb$resolvePending();
                Map.Entry<UUID,String> binding=lb$ownerIdentity;
                return binding!=null?binding.getValue():pending;
            }
            lb$clearName();return "";
        }
        Player online=lb$actualOwner(uuid);
        if(online!=null){lb$bindKnown(uuid,online.username);return online.username;}
        Map.Entry<UUID,String> binding=lb$ownerIdentity;
        if(binding!=null&&uuid.equals(binding.getKey()))return binding.getValue();


        String pending=lb$pendingOwnerName;
        if(lb$nonempty(pending)&&uuid.equals(UUIDHelper.nameToUUIDMap.get(pending))){lb$bindKnown(uuid,pending);return pending;}
        lb$clearName();return "";
    }

    @Unique public void lb$setWolfOwnerName(String username){
        lb$ownerApiUsed=true;MobWolf wolf=lb$wolf();
        if(!lb$nonempty(username)){wolf.setWolfOwner(null);lb$clearName();return;}
        Player online=lb$actualPlayerNamed(username);
        if(online!=null){wolf.setWolfOwner(online.uuid);lb$bindKnown(online.uuid,online.username);return;}
        UUID current=wolf.getWolfOwner();
        Map.Entry<UUID,String> binding=lb$ownerIdentity;
        if(current!=null&&binding!=null&&current.equals(binding.getKey())&&username.equalsIgnoreCase(binding.getValue())){
            lb$pendingOwnerName=null;return;
        }


        wolf.setWolfOwner(null);lb$clearName();lb$pendingOwnerName=username;
    }

    @Inject(method="setWolfOwner",at=@At("TAIL"))
    private void lb$nativeOwnerChanged(UUID uuid,CallbackInfo ci){
        String pending=lb$pendingOwnerName;
        if(uuid==null){lb$clearName();return;}
        Map.Entry<UUID,String> binding=lb$ownerIdentity;
        if(binding==null||!uuid.equals(binding.getKey()))lb$ownerIdentity=null;
        lb$pendingOwnerName=null;
        if(!lb$ownerApiUsed&&!lb$legacyModsActive())return;
        lb$ownerApiUsed=true;
        if(lb$loadingOwner)return;
        Player player=lb$actualOwner(uuid);
        if(player!=null)lb$bindKnown(uuid,player.username);
        else if(lb$nonempty(pending)&&uuid.equals(UUIDHelper.nameToUUIDMap.get(pending)))lb$bindKnown(uuid,pending);
    }

    @Inject(method="tick",at=@At("TAIL"))
    private void lb$retryLegacyOwner(CallbackInfo ci){
        MobWolf wolf=lb$wolf();
        if(lb$pendingOwnerName!=null){if(wolf.tickCount%20==0)lb$resolvePending();return;}
        if(!lb$ownerApiUsed||wolf.tickCount%100!=0)return;
        UUID uuid=wolf.getWolfOwner();Player player=lb$actualOwner(uuid);
        if(player!=null)lb$bindKnown(uuid,player.username);
    }

    @Inject(method="addAdditionalSaveData",at=@At("TAIL"))
    private void lb$saveOwnerName(CompoundTag tag,CallbackInfo ci){
        Map.Entry<UUID,String> binding=lb$ownerIdentity;
        String pending=lb$pendingOwnerName;

        if(binding==null&&!lb$nonempty(pending)){
            if(tag.containsKey(LB_OWNER_KEY))tag.putCompound(LB_OWNER_KEY,new CompoundTag());
            return;
        }


        UUID uuid=UUIDHelper.readFromTag(tag,"OwnerUUID");
        CompoundTag extra=null;
        if(uuid!=null&&binding!=null&&uuid.equals(binding.getKey())){
            extra=new CompoundTag();extra.putString("Name",binding.getValue());UUIDHelper.writeToTag(extra,uuid,"UUID");
        }else if(uuid==null&&lb$nonempty(pending)){
            extra=new CompoundTag();extra.putString("PendingName",pending);extra.putBoolean("Tamed",lb$wolf().isWolfTamed());
        }
        if(extra!=null)tag.putCompound(LB_OWNER_KEY,extra);
        else if(tag.containsKey(LB_OWNER_KEY))tag.putCompound(LB_OWNER_KEY,new CompoundTag());
    }

    @Inject(method="readAdditionalSaveData",at=@At("HEAD"))
    private void lb$beginOwnerLoad(CompoundTag tag,CallbackInfo ci){lb$loadingOwner=true;}
        @Inject(method="readAdditionalSaveData",at=@At("TAIL"))
    private void lb$loadOwnerName(CompoundTag tag,CallbackInfo ci){
        try{
            MobWolf wolf=lb$wolf();UUID uuid=wolf.getWolfOwner();
            if(!tag.containsKey(LB_OWNER_KEY)){



                String old=tag.getStringOrDefault("Owner","");
                if(lb$legacyModsActive()&&lb$nonempty(old)){
                    lb$ownerApiUsed=true;
                    if(uuid==null)lb$pendingOwnerName=old;
                    else if(uuid.equals(UUIDHelper.nameToUUIDMap.get(old)))lb$bindKnown(uuid,old);
                }
                return;
            }
            CompoundTag extra=tag.getCompoundOrDefault(LB_OWNER_KEY,new CompoundTag());
            String name=extra.getStringOrDefault("Name","");UUID stored=UUIDHelper.readFromTag(extra,"UUID");
            if(uuid!=null&&uuid.equals(stored)&&lb$nonempty(name)){
                lb$ownerApiUsed=true;lb$bindKnown(uuid,name);
            }else if(uuid==null){
                String pending=extra.getStringOrDefault("PendingName","");
                if(lb$nonempty(pending)){
                    lb$ownerApiUsed=true;lb$clearName();lb$pendingOwnerName=pending;
                    wolf.setWolfTamed(extra.getBooleanOrDefault("Tamed",false));
                }
            }
        }finally{lb$loadingOwner=false;}
    }
}
