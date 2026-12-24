package com.legacybridge;

import net.minecraft.core.block.tag.BlockTags;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.tool.ItemToolShears;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePosc;

   
                                                                                
                                                                                
                                                                            
                                                                              
   
public final class LegacyHarvestCallbacks {
    private LegacyHarvestCallbacks(){}
    private static final ClassValue<Boolean> OVERRIDE=new ClassValue<>() {
        @Override protected Boolean computeValue(Class<?> type){
            for(Class<?> c=type;c!=null&&c.getClassLoader() instanceof LegacyClassLoader;c=c.getSuperclass()){
                try {
                    c.getDeclaredMethod("harvestBlock",World.class,Player.class,int.class,int.class,int.class,int.class);
                    return true;
                }catch(NoSuchMethodException absent){}catch(LinkageError unsupported){return false;}
            }
            return false;
        }
    };
    private static final class Scope {
        final net.minecraft.src.Block block;
        final World world;
        final int x,y,z;
        final Runnable nativeHarvest;
        boolean baseCalled;
        Scope(net.minecraft.src.Block block,World world,TilePosc pos,Runnable nativeHarvest){
            this.block=block;this.world=world;this.x=pos.x();this.y=pos.y();this.z=pos.z();this.nativeHarvest=nativeHarvest;
        }
    }
    private static final ThreadLocal<Scope> CURRENT=new ThreadLocal<>();
    public static boolean route(net.minecraft.src.Block legacy, net.minecraft.core.block.Block<?> handle,
                                World world,Player player,TilePosc pos,int meta,Runnable nativeHarvest){
        if(legacy==null||handle==null||world.isClientSide||player==null||!player.getGamemode().hasItemDrops()
                ||!player.canHarvestBlock(handle)||!OVERRIDE.get(legacy.getClass())
                ||LegacyAetherHarvest.hasCustom(legacy.getClass().getName())
                ||legacy.lb$legacyDestroyOverridden())return false;
        var stack=player.inventory.getCurrentItem();
        var held=stack==null?null:stack.getItem();
        if(held!=null&&(held.isSilkTouch()||held instanceof ItemToolShears
                &&(handle.hasTag(BlockTags.SHEARS_DO_SILK_TOUCH)||handle.hasTag(BlockTags.MINEABLE_BY_SHEARS))))return false;
        Scope previous=CURRENT.get(), scope=new Scope(legacy,world,pos,nativeHarvest);
        if(previous!=null&&previous.block==legacy&&previous.world==world&&previous.x==pos.x()&&previous.y==pos.y()&&previous.z==pos.z())return false;
        CURRENT.set(scope);
        var owner=BridgeRuntime.ownerOfClass(legacy.getClass().getName());
        if(owner!=null)BridgeRuntime.pushOwner(owner);
        try{
            legacy.harvestBlock(world,player,pos.x(),pos.y(),pos.z(),meta);
        }catch(RuntimeException|LinkageError failure){
                                                                                  
            Logger.warn("[harvest] "+legacy.getClass().getName()+": "+failure);
        }finally{
            if(owner!=null)BridgeRuntime.popOwner();
            if(previous==null)CURRENT.remove();else CURRENT.set(previous);
            if(!scope.baseCalled)player.addStat(handle.getStat("stat_mined"),1);
        }
        return true;
    }
    public static boolean base(net.minecraft.src.Block legacy,World world,int x,int y,int z){
        Scope scope=CURRENT.get();
        if(scope==null||scope.block!=legacy||scope.world!=world||scope.x!=x||scope.y!=y||scope.z!=z)return false;
        if(!scope.baseCalled){scope.baseCalled=true;scope.nativeHarvest.run();}
        return true;
    }
}
