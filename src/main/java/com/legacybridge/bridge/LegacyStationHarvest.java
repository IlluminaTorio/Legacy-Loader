package com.legacybridge.bridge;

import net.minecraft.src.Block;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePosc;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.tool.ItemToolShears;
import net.minecraft.core.block.tag.BlockTags;
import java.lang.ref.WeakReference;
import java.lang.reflect.*;
import java.util.*;





public final class LegacyStationHarvest {
    private static final String STATE="net.modificationstation.stationapi.api.block.BlockState";
    private record Hook(Method after){}
    private static final ClassValue<Hook> hooks=new ClassValue<>(){
        @Override protected Hook computeValue(Class<?> type){
            try{
                Class<?> state=Class.forName(STATE,false,type.getClassLoader());
                Method m=type.getMethod("afterBreak",World.class,Player.class,int.class,int.class,int.class,state,int.class);
                if(m.getDeclaringClass().getName().startsWith("net.modificationstation.stationapi."))return new Hook(null);
                return new Hook(m);
            }catch(ReflectiveOperationException|LinkageError absent){return new Hook(null);}
        }
    };
    private record Removed(WeakReference<World> world,int x,int y,int z,int id,int ordinal,long tick){}
    private static final ThreadLocal<ArrayDeque<Removed>> removed=new ThreadLocal<>();
    private static final class Scope{
        final Block block;final World world;final Player player;final int x,y,z,meta;final Object state;boolean baseCalled;
        Scope(Block b,World w,Player p,TilePosc pos,int meta,Object state){this.block=b;this.world=w;this.player=p;this.x=pos.x();this.y=pos.y();this.z=pos.z();this.meta=meta;this.state=state;}
        boolean matches(Block b,World w,int x,int y,int z){return block==b&&world==w&&this.x==x&&this.y==y&&this.z==z;}
    }
    private static final ThreadLocal<Scope> current=new ThreadLocal<>();
    private LegacyStationHarvest(){}


    static void removed(World world,int x,int y,int z,int nativeId,int ordinal){
        if(world==null||world.isClientSide||ordinal<=0)return;var q=removed.get();if(q==null){q=new ArrayDeque<>();removed.set(q);}long t=world.getWorldTime();
        q.removeIf(e->e.world.get()==null||e.tick!=t||e.world.get()==world&&e.x==x&&e.y==y&&e.z==z);
        while(q.size()>=32)q.removeLast();q.addFirst(new Removed(new WeakReference<>(world),x,y,z,nativeId,ordinal,t));
    }
    static void replaced(World world,net.minecraft.core.world.chunk.Chunk chunk,net.minecraft.core.world.pos.ChunkTilePosc local,int nativeId){
        var q=removed.get();if(q==null||q.isEmpty())return;
        if(world==null)return;var absolute=new net.minecraft.core.world.pos.TilePos(chunk.pos,local);
        q.removeIf(e->e.world.get()==null||e.world.get()==world&&e.x==absolute.x()&&e.y==absolute.y()&&e.z==absolute.z()&&e.id==nativeId);
        if(q.isEmpty())removed.remove();
    }
    private static Object sourceState(Block b,World w,TilePosc p,int raw){
        if(!LegacyStationState.wideBlock(b))return LegacyStationState.stateForData(b,raw);
        if(w.getBlockType(p)==b.handle())return LegacyStationState.stateAt(b,w,p,raw);
        var q=removed.get();if(q==null)return LegacyStationState.stateAtOrdinal(b,0);long tick=w.getWorldTime();Object result=null;
        for(var it=q.iterator();it.hasNext();){var e=it.next();World prior=e.world.get();if(prior==null||e.tick!=tick){it.remove();continue;}
            if(prior==w&&e.id==b.handle().id()&&e.x==p.x()&&e.y==p.y()&&e.z==p.z()){result=LegacyStationState.stateAtOrdinal(b,e.ordinal);it.remove();break;}}
        if(q.isEmpty())removed.remove();
        return result==null?LegacyStationState.stateAtOrdinal(b,0):result;
    }
    public static Object activeState(Block b,World w,int x,int y,int z){Scope s=current.get();return s!=null&&s.matches(b,w,x,y,z)?s.state:null;}
    public static boolean route(Block block,World world,Player player,TilePosc pos,int raw){
        if(!LegacyStationContent.namedBlock(block)||world==null||world.isClientSide||player==null||!player.getGamemode().hasItemDrops()||!player.canHarvestBlock(block.handle()))return false;
        var held=player.getCurrentEquippedItem();var item=held==null?null:held.getItem();
        if(item!=null&&(item.isSilkTouch()||item instanceof ItemToolShears&&(block.handle().hasTag(BlockTags.SHEARS_DO_SILK_TOUCH)||block.handle().hasTag(BlockTags.MINEABLE_BY_SHEARS))))return false;
        Method method=hooks.get(block.getClass()).after;if(method==null)return false;
        var old=current.get();if(old!=null&&old.matches(block,world,pos.x(),pos.y(),pos.z()))return true;
        Object state;
        try{state=sourceState(block,world,pos,raw);}catch(RuntimeException failure){com.legacybridge.Logger.warn("[stationapi] Original pre-break state unavailable "+block+": "+failure);return false;}
        var s=new Scope(block,world,player,pos,LegacyStationState.legacyData(block.handle(),raw),state);current.set(s);
        var owner=com.legacybridge.BridgeRuntime.ownerOfClass(block.getClass().getName());if(owner!=null)com.legacybridge.BridgeRuntime.pushOwner(owner);
        try{method.invoke(block,world,player,s.x,s.y,s.z,s.state,s.meta);}
        catch(ReflectiveOperationException|RuntimeException|LinkageError failure){com.legacybridge.Logger.warn("[stationapi] Original afterBreak failed "+block+": "+(failure.getCause()==null?failure:failure.getCause()));}
        finally{if(owner!=null)com.legacybridge.BridgeRuntime.popOwner();if(old==null)current.remove();else current.set(old);player.addStat(block.handle().getStat("stat_mined"),1);}
        return true;
    }



    public static void base(Block block,World world,Player player,int x,int y,int z,Object sourceState,int legacyMeta){
        Scope s=current.get();
        if(s==null||!s.matches(block,world,x,y,z)||s.player!=player||s.state!=sourceState||s.meta!=legacyMeta)throw new IllegalStateException("Station afterBreak base outside original native harvest scope");
        if(s.baseCalled)return;s.baseCalled=true;block.harvestBlock(world,player,x,y,z,legacyMeta);
    }
}
