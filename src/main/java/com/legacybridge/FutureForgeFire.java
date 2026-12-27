package com.legacybridge;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.BlockLogicFire;
import java.util.concurrent.ConcurrentHashMap;

public final class FutureForgeFire {
    private FutureForgeFire(){}
    private record Key(String owner,int legacyId){}
    private record Rates(int spread,int burn){}
    private static final ConcurrentHashMap<Key,Rates> pending=new ConcurrentHashMap<>();
    public static void set(int id,int spread,int burn){
        var owner=BridgeRuntime.owner(null);
        if(owner==null||owner.future==null||id<=0||spread<0||burn<0)return;
        var p=LegacyContentRegistry.blockByLegacyId(owner.id,id);
        if(p!=null&&owner.id.equals(p.modId)){
            if(p.registered&&p.btaBlock instanceof Block<?> b){BlockLogicFire.setFlammable(b,spread,burn);return;}
            pending.put(new Key(owner.id,id),new Rates(spread,burn));return;
        }


        var stock=id<=96?VanillaBlocks.byLegacyId(id):FutureContent.nativeBlock(id,0);
        if(stock instanceof Block<?> b)BlockLogicFire.setFlammable(b,spread,burn);
        else Logger.warn("[future/fire] unbound source burn property "+owner.id+":"+id);
    }
    static void registered(LegacyContentRegistry.PendingBlock p){
        if(p==null||pending.isEmpty())return;
        Rates r=pending.remove(new Key(p.modId,p.legacyId));
        if(r!=null&&p.btaBlock instanceof Block<?> b)BlockLogicFire.setFlammable(b,r.spread,r.burn);
    }
}
