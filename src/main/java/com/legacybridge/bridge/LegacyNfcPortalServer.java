package com.legacybridge.bridge;
import net.minecraft.core.world.World;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.entity.player.PlayerServer;
import java.util.*;
public final class LegacyNfcPortalServer {
    private static MinecraftServer last;
    private static final Map<PlayerServer,State> states=new IdentityHashMap<>();
    private static final class State {World world;int dwell,cooldown;State(World w){world=w;}}
    private LegacyNfcPortalServer(){}
    public static void tick(MinecraftServer server){
        if(last!=server){last=server;states.clear();}
        if(!LegacyNfcCheeseland.active()||server.playerList==null){states.clear();return;}
        var players=new ArrayList<PlayerServer>(server.playerList.playerEntities);
        Set<PlayerServer> present=Collections.newSetFromMap(new IdentityHashMap<>());present.addAll(players);
        states.keySet().removeIf(p->!present.contains(p));
        for(PlayerServer p:players){
            if(p.world==null||p.world.isClientSide||!p.isAlive()||p.isRemoved()||p.playerNetServerHandler==null){states.remove(p);continue;}
            State state=states.computeIfAbsent(p,k->new State(k.world));
            if(state.world!=p.world){state.world=p.world;state.dwell=0;state.cooldown=10;}
            boolean touch=LegacyNfcCheeseland.touchingPortal(p);
            if(state.cooldown>0){state.cooldown=touch?10:state.cooldown-1;state.dwell=0;continue;}
            if(!touch){state.dwell=Math.max(0,state.dwell-4);continue;}
            if(++state.dwell<80)continue;
            int target=LegacyNfcCheeseland.target(p);
            if(server.getDimensionWorld(target)==null){state.dwell=0;continue;}
            if(p.containerMenu!=p.inventoryMenu)p.usePersonalCraftingInventory();
            state.dwell=0;state.cooldown=10;server.playerList.sendPlayerToOtherDimension(p,target,null,true);
            state.world=p.world;
        }
    }
}
