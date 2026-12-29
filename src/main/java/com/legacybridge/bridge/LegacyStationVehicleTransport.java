package com.legacybridge.bridge;

import com.legacybridge.BridgeRuntime;
import com.legacybridge.LegacyEntityFactory;
import com.legacybridge.Logger;
import com.mojang.nbt.tags.CompoundTag;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.vehicle.EntityBoat;
import net.minecraft.core.net.entity.*;
import net.minecraft.core.net.packet.PacketAddEntity;
import net.minecraft.core.world.World;
import java.util.*;





public final class LegacyStationVehicleTransport {
    private static final int TYPE=30000;
    private static final String NAME="LLStationVehicle";
    private static final Map<String,Class<? extends Entity>> TYPES=new LinkedHashMap<>();
    private LegacyStationVehicleTransport(){}
    public static synchronized void register(Class<? extends Entity> type,String name){
        var owner=BridgeRuntime.ownerOfClass(type.getName());


        if(owner==null||!owner.active()||!EntityBoat.class.isAssignableFrom(type)||
            !type.getName().equals("paulevs.bnb.entity.ObsidianBoatEntity")||
            !name.equals("bnb:obsidian_boat")||!LegacyBnbTerrain.verified(owner.jar))return;
        if(TYPES.containsKey(name))return;
        if(NetEntityHandler.hasType(TYPE)&&!(NetEntityHandler.getTypeEntry(TYPE) instanceof NamedEntry)){
            Logger.warn("[stationapi] Reserved named vehicle transport type "+TYPE+" already occupied; no registration");return;
        }
        NetEntityHandler.registerNetworkEntry(new NamedEntry(type,name),TYPE);TYPES.put(name,type);
        Logger.info("[stationapi] Named original vehicle transport "+name+" registered type "+TYPE);
    }
    private static synchronized Class<? extends Entity> resolve(String name){return TYPES.get(name);}
    public static synchronized PacketAddEntity packet(EntityTrackerEntry tracker){
        if(tracker==null||!(NetEntityHandler.getTypeEntry(TYPE) instanceof NamedEntry))return null;
        Entity entity=tracker.getTrackedEntity();if(entity==null)return null;
        for(var e:TYPES.entrySet())if(e.getValue()==entity.getClass()){


            PacketAddEntity packet=new NamedEntry(e.getValue(),e.getKey()).getSpawnPacket(tracker,entity).setType(TYPE);
            Logger.info("[stationapi] Named source vehicle packet "+e.getKey()+" type "+TYPE);
            return packet;
        }
        return null;
    }
    private static final class NamedEntry implements IVehicleEntry<Entity>,ITrackedEntry<Entity>{
        private final Class<? extends Entity> entityClass;private final String id;
        NamedEntry(Class<? extends Entity> entityClass,String id){this.entityClass=entityClass;this.id=id;}
        @SuppressWarnings("unchecked") public Class<Entity> getAppliedClass(){return (Class<Entity>)entityClass;}


        public int getTrackingDistance(){return 50;}
        public int getMovementPacketDelay(){return 1;}
        public boolean sendMotionUpdates(){return true;}
        public void onEntityTracked(EntityTracker tracker,EntityTrackerEntry entry,Entity entity){}
        public PacketAddEntity getSpawnPacket(EntityTrackerEntry tracker,Entity entity){
            if(entity==null||entity.getClass()!=entityClass)throw new IllegalArgumentException("Invalid Station vehicle source");
            CompoundTag tag=new CompoundTag();tag.putString(NAME,id);
            return new PacketAddEntity(entity,-1,-1,entity.xd,entity.yd,entity.zd,tag);
        }
        public Entity getEntity(World world,double x,double y,double z,int metadata,boolean hasVelocity,double xd,double yd,double zd,Entity owner,CompoundTag tag){
            if(world==null||tag==null)return null;
            String name=tag.getString(NAME);if(name==null||name.isBlank()||name.length()>192)return null;
            Class<? extends Entity> source=resolve(name);if(source==null)return null;
            Entity entity=LegacyEntityFactory.constructRegistered(source,world,false,name);
            if(entity==null||entity.getClass()!=source)return null;
            entity.setPos(x,y,z);Logger.info("[stationapi] Named source vehicle received "+name);
            if(hasVelocity){entity.xd=xd;entity.yd=yd;entity.zd=zd;}
            return entity;
        }
    }
}
