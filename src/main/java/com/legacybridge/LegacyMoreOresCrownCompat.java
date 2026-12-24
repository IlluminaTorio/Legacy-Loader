package com.legacybridge;

import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.enums.HumanArmorShape;

                                                               
public final class LegacyMoreOresCrownCompat {
    private static final String ORIGINAL="5509c958072ca54fcac839ef29fef2f5131c4652736f234fb7abbc1e1afdef2b";
    private enum Crown { AQUAMARINE, NETHER_EMERALD, SCARLET_EMERALD, ONYX }
    private static final Map<Object,ScarletState> scarlet=new java.util.HashMap<>();
    private static final class ScarletState {int uses=3; boolean wearing;}
    private static volatile Map<Object,Crown> crowns=Map.of();
    private LegacyMoreOresCrownCompat(){}
    static void prepare(){
        var found=new IdentityHashMap<Object,Crown>();
        for(var container:LegacyModManager.loaded()){
            if(!container.active()||!container.entryClasses.contains("mod_MoreOres"))continue;
            try(var archive=LegacyArchiveLayout.open(container.jar)){
                String root=container.classRoot==null?"":container.classRoot;
                var entry=archive.getEntry(root+"mod_MoreOres.class");
                if(entry==null||!ORIGINAL.equals(LegacyArchiveCache.hex(LegacyArchiveCache.newDigest().digest(LegacyArchiveLayout.readClass(archive,entry)))))continue;
                var owner=Class.forName("mod_MoreOres",false,container.classLoader);
                                                                           
                                                                             
                                                                       
                String[] entityNames={"EntityVolPrimed","EntityVolChanger"};
                String[] hashes={"764a5795cd1562051df4edd4d04f22594aa4e0628d39bdc82bdd9bf703a14de3","c762cd92a0d58b11a5f026debe9f1907e568f48ef0db56dbf6cfb2c135cf2c19"};
                String[] stable={"VolatilePrimed","VolatileChanger"};
                for(int i=0;i<entityNames.length;i++){
                    var entityEntry=archive.getEntry(root+entityNames[i]+".class");
                    if(entityEntry==null||!hashes[i].equals(LegacyArchiveCache.hex(LegacyArchiveCache.newDigest().digest(LegacyArchiveLayout.readClass(archive,entityEntry)))))continue;
                    var entity=Class.forName(entityNames[i],false,container.classLoader).asSubclass(net.minecraft.core.entity.Entity.class);
                    if(net.minecraft.core.entity.EntityDispatcher.getInstance().entryForClass(entity)==null)
                        LegacyEntityRegistry.registerEntity(container.id,entity,stable[i],-1);
                }
                var other=archive.getEntry(root+"OtherOres.class");
                if(other!=null&&"e2968fd824d0f4751fdc6c3712b411cebf73659e35ad6d62e02b6611ec032d79".equals(
                    LegacyArchiveCache.hex(LegacyArchiveCache.newDigest().digest(LegacyArchiveLayout.readClass(archive,other)))))
                    LegacyMoreOresLavaCompat.prepare(owner,container.id);
                for(var field:Map.of("aquc",Crown.AQUAMARINE,"nemc",Crown.NETHER_EMERALD,"semc",Crown.SCARLET_EMERALD,"onyc",Crown.ONYX).entrySet()){
                    Object item=owner.getField(field.getKey()).get(null);
                    var p=LegacyContentRegistry.itemOf(item);
                    if(p!=null&&p.registered&&container.id.equals(p.modId)&&p.btaItem!=null)found.put(p.btaItem,field.getValue());
                }
            }catch(Exception|LinkageError failure){Logger.warn("[MoreOres crown] "+failure);}
        }
        crowns=found;
        synchronized(scarlet){scarlet.clear();}
    }
    private static boolean wears(Player p,Crown crown){
        var stack=p.getItemInArmorSlot(HumanArmorShape.HEAD);
        return stack!=null&&stack.stackSize>0&&crowns.get(stack.getItem())==crown;
    }
    public static boolean fireImmune(Player p){return wears(p,Crown.NETHER_EMERALD);}
    public static boolean blastImmune(Player p){return wears(p,Crown.ONYX);}
    private static void scarletTick(Player p){
        if(!crowns.containsValue(Crown.SCARLET_EMERALD))return;
        Object key=p.uuid==null?p:p.uuid;
        synchronized(scarlet){
            var state=scarlet.get(key);
            boolean equipped=wears(p,Crown.SCARLET_EMERALD);
            if(state==null&&!equipped)return;
            if(state==null){state=new ScarletState();scarlet.put(key,state);}
                                                                            
                                                                           
                                                                                
            if(equipped&&!state.wearing&&state.uses>0){
                if(p.getHealth()<40)p.setHealthRaw(40);
                state.uses--;
            }
            state.wearing=equipped;
        }
    }
    public static void tick(Player p){
        if(!LegacyAlchemyArmorCompat.authoritative(p)||!p.isAlive())return;
        if(wears(p,Crown.AQUAMARINE))p.airSupply=300;
        if(fireImmune(p)&&p.isInLava())p.fallDistance=0;
        scarletTick(p);
    }
}
