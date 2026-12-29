package com.legacybridge.mixin;

import com.legacybridge.LegacyVisualState;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.player.Player;
import net.minecraft.server.entity.EntityTrackerEntryImpl;
import net.minecraft.server.entity.player.PlayerServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;



@Mixin(EntityTrackerEntryImpl.class)
public abstract class LegacyVisualTrackerMixin {
    @Shadow public Entity trackedEntity;
    @Shadow public Set<PlayerServer> trackedPlayers;
    @Unique private IdentityHashMap<PlayerServer,LegacyVisualState.Snapshot> lb$visual;
    @Unique private int lb$checkVisual;
    @Inject(method="updatePlayerEntity",at=@At("RETURN"),require=1)
    private void lb$viewer(Player player,CallbackInfo ci){
        if(!(player instanceof PlayerServer viewer)||!LegacyVisualState.supported(trackedEntity))return;
        if(!trackedPlayers.contains(viewer)){if(lb$visual!=null)lb$visual.remove(viewer);return;}
        if(lb$visual==null)lb$visual=new IdentityHashMap<>();
        if(!lb$visual.containsKey(viewer)){
            var initial=LegacyVisualState.capture(trackedEntity,true);
            if(initial!=null&&viewer.playerNetServerHandler!=null){



                var packet=LegacyVisualState.updatePacket(trackedEntity.id,initial);
                if(packet!=null){viewer.playerNetServerHandler.sendPacket(packet);lb$visual.put(viewer,initial);}
            }
        }
    }
    @Inject(method="tick",at=@At("TAIL"),require=1)
    private void lb$changed(List<?> players,CallbackInfo ci){
        if(lb$visual==null)return;
        lb$visual.keySet().removeIf(p->!trackedPlayers.contains(p));
        if(trackedPlayers.isEmpty()){lb$visual=null;return;}

        if(++lb$checkVisual%5!=0)return;
        var state=LegacyVisualState.capture(trackedEntity,false);if(state==null)return;
        net.minecraft.core.net.packet.PacketCustomPayload packet=null;
        for(PlayerServer p:trackedPlayers){
            if(state.same(lb$visual.get(p)))continue;
            if(packet==null)packet=LegacyVisualState.updatePacket(trackedEntity.id,state);
            if(packet!=null&&p.playerNetServerHandler!=null){p.playerNetServerHandler.sendPacket(packet);lb$visual.put(p,state);}
        }
    }
    @Inject(method={"removeFromTrackedPlayers","removeTrackedPlayerSymmetric"},at=@At("RETURN"),require=1)
    private void lb$remove(Player p,CallbackInfo ci){if(lb$visual!=null)lb$visual.remove(p);}
    @Inject(method="sendDestroyEntityPacketToTrackedPlayers",at=@At("TAIL"),require=1)
    private void lb$destroy(CallbackInfo ci){lb$visual=null;}
}
