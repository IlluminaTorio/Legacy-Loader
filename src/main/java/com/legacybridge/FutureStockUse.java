package com.legacybridge;

import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.Item;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.item.tag.ItemTags;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePosc;
import java.util.*;




public final class FutureStockUse {
    private FutureStockUse(){}
    private record Claim(LegacyModContainer owner,net.minecraft.src.Item source,int legacy){}
    private static final Map<Integer,Claim> claims=new HashMap<>();
    private static final Set<Integer> conflicts=new HashSet<>();
    private static volatile Set<Object> authored=Collections.emptySet();
    private static volatile Map<Item,Claim> routes=Map.of();
    private static volatile Map<Object,Item> aliases=Map.of();
    private static volatile Set<Item> hidden=Set.of();
    private static volatile boolean dirty;
    public static synchronized void declare(int slot,net.minecraft.src.Item source){
        var owner=BridgeRuntime.owner(null);
        int id=slot+256;
        var p=LegacyContentRegistry.itemOf(source);
        if(owner==null||owner.future==null||owner.future.generation()!=com.legacybridge.experimental.FutureLegacyNormalization.Generation.B181
                ||slot<0||slot>=256||source==null||p==null||p.shimItem!=source||source.legacyId!=id
                ||!owner.id.equals(p.modId)||source.getClass().getClassLoader()!=owner.classLoader
                ||!VanillaItems.isVanillaItem(id))return;
        var copy=Collections.newSetFromMap(new IdentityHashMap<Object,Boolean>());
        copy.addAll(authored);copy.add(source);authored=Collections.unmodifiableSet(copy);dirty=true;
        net.minecraft.src.Item.ll$restoreBetaStock(id,source);
        var old=claims.putIfAbsent(id,new Claim(owner,source,id));
        if(old!=null&&old.source()!=source){
            conflicts.add(id);Logger.warn("[future-stock-use] conflicting owned source replacements for stock ID "+id);
        }
    }
    static boolean declared(Object source){return authored.contains(source);}
    public static void prepare(){
        if(!dirty||!VanillaItems.ready())return;
        synchronized(FutureStockUse.class){
            if(!dirty)return;
            for(Object original:authored)if(original instanceof net.minecraft.src.Item item)
                net.minecraft.src.Item.ll$restoreBetaStock(item.legacyId,item);
            var rr=new IdentityHashMap<Item,Claim>();var aa=new IdentityHashMap<Object,Item>();
            var hh=Collections.newSetFromMap(new IdentityHashMap<Item,Boolean>());
            boolean pending=false;
            for(var c:claims.values()){
                if(conflicts.contains(c.legacy())||!c.owner().active())continue;
                var p=LegacyContentRegistry.itemOf(c.source());
                if(p==null||!p.registered){pending=true;continue;}
                if(!(VanillaItems.byLegacyId(c.legacy()) instanceof Item stock)||!(p.btaItem instanceof Item old)
                        ||old==stock||Item.itemsList[stock.id]!=stock||Item.itemsList[old.id]!=old)continue;
                rr.put(stock,c);aa.put(c.source(),stock);hh.add(old);
                old.withTags(ItemTags.NOT_IN_CREATIVE_MENU);
                Logger.info("[future-stock-use] native "+stock.namespaceID+" -> original block-use "+c.source().getClass().getName());
            }
            routes=Collections.unmodifiableMap(rr);aliases=Collections.unmodifiableMap(aa);hidden=Collections.unmodifiableSet(hh);
            dirty=pending;
        }
    }
    static boolean hidden(Object nativeItem){return hidden.contains(nativeItem);}
    static Item nativeAlias(Object original){return aliases.get(original);}
    public static boolean onUseOnBlock(Item receiver,ItemStack stack,World world,Player player,
            TilePosc pos,Side side,double x,double y){
        Claim c=routes.get(receiver);
        if(c==null||stack==null||stack.getItem()!=receiver||world==null||player==null)
            return receiver.onUseOnBlock(stack,world,player,pos,side,x,y);


        if(world.isClientSide)return false;
        BridgeRuntime.pushOwner(c.owner());
        try{return c.source().onUseOnBlock(stack,world,player,pos,side,x,y);}
        finally{BridgeRuntime.popOwner();}
    }
}
