package com.legacybridge.mixin;
import com.legacybridge.bridge.Legacy73WatchSync;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.player.Player;
import net.minecraft.server.entity.EntityTrackerEntryImpl;
import net.minecraft.server.entity.player.PlayerServer;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import java.util.*;
@Mixin(EntityTrackerEntryImpl.class)
public abstract class Legacy73WatchTrackerMixin {
    @Shadow public Entity trackedEntity;
    @Shadow public Set<PlayerServer> trackedPlayers;
    @Unique private IdentityHashMap<PlayerServer,Map<String,Integer>> lb$watchRecipients;
    @Unique private Map<String,Integer> lb$selfWatch;
    @Unique private boolean lb$send(PlayerServer p,Map<String,Integer> snapshot){
        if(p==null||p.playerNetServerHandler==null)return false;
        var packet=Legacy73WatchSync.packet(trackedEntity.id,snapshot);
        if(packet==null)return false;
        p.playerNetServerHandler.sendPacket(packet);return true;
    }
    @Inject(method="updatePlayerEntity",at=@At("RETURN"),require=1)
    private void lb$watchViewer(Player player,CallbackInfo ci){
        if(!(player instanceof PlayerServer viewer))return;
        if(!trackedPlayers.contains(viewer)){if(lb$watchRecipients!=null)lb$watchRecipients.remove(viewer);return;}
        if(lb$watchRecipients!=null&&lb$watchRecipients.containsKey(viewer))return;
        var snapshot=Legacy73WatchSync.snapshot(trackedEntity);
        if(snapshot.isEmpty()||!lb$send(viewer,snapshot))return;
        if(lb$watchRecipients==null)lb$watchRecipients=new IdentityHashMap<>();
        lb$watchRecipients.put(viewer,snapshot);
    }
    @Inject(method="tick",at=@At("TAIL"),require=1)
    private void lb$watchTick(List<?> players,CallbackInfo ci){
        var snapshot=Legacy73WatchSync.snapshot(trackedEntity);
        if(snapshot.isEmpty())return;
        if(lb$watchRecipients!=null)lb$watchRecipients.keySet().removeIf(p->!trackedPlayers.contains(p));
        if(!trackedPlayers.isEmpty()){
            if(lb$watchRecipients==null)lb$watchRecipients=new IdentityHashMap<>();
            for(PlayerServer p:trackedPlayers)
                if(!snapshot.equals(lb$watchRecipients.get(p))&&lb$send(p,snapshot))lb$watchRecipients.put(p,snapshot);
        }else lb$watchRecipients=null;
        if(trackedEntity instanceof PlayerServer player&&!snapshot.equals(lb$selfWatch)&&lb$send(player,snapshot))lb$selfWatch=snapshot;
    }
    @Inject(method={"removeFromTrackedPlayers","removeTrackedPlayerSymmetric"},at=@At("RETURN"),require=1)
    private void lb$watchRemove(Player p,CallbackInfo ci){if(lb$watchRecipients!=null)lb$watchRecipients.remove(p);}
    @Inject(method="sendDestroyEntityPacketToTrackedPlayers",at=@At("TAIL"),require=1)
    private void lb$watchDestroy(CallbackInfo ci){lb$watchRecipients=null;lb$selfWatch=null;}
}
