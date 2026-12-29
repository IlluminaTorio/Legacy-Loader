package com.legacybridge;

import com.mojang.nbt.tags.CompoundTag;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.world.World;
import net.minecraft.server.entity.player.PlayerServer;




final class LegacyAetherMountTransfer {
    private final Entity old, next;
    private LegacyAetherMountTransfer(Entity old, Entity next){this.old=old;this.next=next;}
    static LegacyAetherMountTransfer prepare(PlayerServer p, World destination){
        if(!(p.vehicle instanceof Entity old)||old.world!=p.world||old.isRemoved()||old.passenger!=p||destination==null)return null;
        try{
            var tag=new CompoundTag();old.saveWithoutId(tag);
            var ctor=old.getClass().getDeclaredConstructor(World.class);
            ctor.setAccessible(true);
            Entity next=ctor.newInstance(destination);
            next.load(tag);
            return new LegacyAetherMountTransfer(old,next);
        }catch(ReflectiveOperationException|RuntimeException|LinkageError bad){

            Logger.warn("[aether] mounted void preflight " +bad);return null;
        }
    }
    void arrive(PlayerServer p){
        if(p.world!=next.world||p.dimension!=0)return;
        next.moveTo(p.x,p.y,p.z,p.yRot,0f);
        if(!p.world.entityJoinedWorld(next)){
            Logger.warn("[aether] mount destination refused entity; old source retained");return;
        }
        old.remove();
        p.startRiding(next);
    }
}
