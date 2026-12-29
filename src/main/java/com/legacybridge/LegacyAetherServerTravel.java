package com.legacybridge;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.core.world.World;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.entity.player.PlayerServer;


public final class LegacyAetherServerTravel {
    private static MinecraftServer last;
    private static final Map<PlayerServer, State> states=new IdentityHashMap<>();
    private static final class State { World world; int dwell,cooldown; State(World w){world=w;} }
    private LegacyAetherServerTravel(){}
    public static void tick(MinecraftServer server){
        if(server!=last){states.clear();last=server;}
        if(!LegacyAetherDimension.active()||server.playerList==null){states.clear();return;}
        var players=new ArrayList<PlayerServer>(server.playerList.playerEntities);
        var present=Collections.newSetFromMap(new IdentityHashMap<PlayerServer,Boolean>());
        present.addAll(players);states.keySet().removeIf(p->{if(present.contains(p))return false;LegacyAetherCloudServer.discardMapped(p,false);return true;});
        for(PlayerServer p:players){
            if(p.world==null||p.world.isClientSide||p.isRemoved()||!p.isAlive()||p.playerNetServerHandler==null){LegacyAetherCloudServer.discardMapped(p,false);states.remove(p);continue;}
            State s=states.computeIfAbsent(p,k->new State(k.world));
            if(s.world!=p.world){LegacyAetherCloudServer.discardMapped(p,true);s.world=p.world;s.dwell=0;s.cooldown=10;}
            if(LegacyAetherDimension.isAether(p.world.getDimension())&&p.y< -2d&&p.passenger==null&&server.getDimensionWorld(0)!=null){


                double falling=p.yd;float yaw=p.yRot;
                var mount=LegacyAetherMountTransfer.prepare(p,server.getDimensionWorld(0));




                boolean priorCloud=LegacyAetherCloudServer.beforeVoid(p);
                s.dwell=0;s.cooldown=10;
                if(p.containerMenu!=p.inventoryMenu)p.usePersonalCraftingInventory();
                LegacyAetherDimension.beginVoidReturn();
                try{
                    if(p.vehicle!=null)p.startRiding(null);
                    p.moveTo(p.x,127d,p.z,yaw,0f);
                    server.playerList.sendPlayerToOtherDimension(p,0,null,true);
                    s.world=p.world;
                    if(p.dimension==0){
                        if(mount!=null)mount.arrive(p);
                        p.xd=0;p.yd=falling;p.zd=0;
                        if(p.world.getDifficulty()==net.minecraft.core.enums.Difficulty.PEACEFUL)p.fallDistance=-64f;
                        p.playerNetServerHandler.sendPacket(new net.minecraft.core.net.packet.PacketSetEntityMotion(p));
                        LegacyAetherCloudServer.afterVoid(p,priorCloud);
                    }
                }finally{LegacyAetherDimension.endVoidReturn();}
                continue;
            }
            boolean touch=LegacyAetherDimension.touchingPortal(p);
            if(s.cooldown>0){s.cooldown=touch?10:s.cooldown-1;s.dwell=0;continue;}
            if(!touch){s.dwell=Math.max(0,s.dwell-4);continue;}
            if(p.containerMenu!=p.inventoryMenu)p.usePersonalCraftingInventory();
            if(++s.dwell<80)continue;
            int target=p.dimension==LegacyAetherDimension.ID?0:LegacyAetherDimension.ID;
            if(server.getDimensionWorld(target)==null){s.dwell=0;continue;}
            s.dwell=0;s.cooldown=10;

            server.playerList.sendPlayerToOtherDimension(p,target,null,true);
            s.world=p.world;
        }
    }
}
