package com.legacybridge;

import com.legacybridge.bridge.LegacyEngineBridge;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.entity.player.Player;
import net.minecraft.src.BlockLogicLegacy;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.ChunkTilePos;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.core.world.pos.TilePosc;
import net.minecraft.src.Block;
import net.minecraft.src.BlockContainer;
import net.minecraft.src.ItemStack;

import java.util.ArrayList;


public final class FutureGameplay {
    private FutureGameplay(){}
    public interface Machine {}
    public interface CustomDrops {}
    public interface BreakTool {boolean onBlockStartBreak(ItemStack stack,int x,int y,int z,Player player);}
    public interface PlayerRemoval {boolean removeBlockByPlayer(World world,Player player,int x,int y,int z);}
    private static final ThreadLocal<Placement> PLACEMENT = new ThreadLocal<>();
    private static final class Placement {
        final World world;
        final TilePos pos;
        final net.minecraft.core.block.Block<?> block;
        final int meta;
        boolean supplierClaimed;
        Placement(World world,TilePos pos,net.minecraft.core.block.Block<?> block,int meta) {
            this.world=world;this.pos=pos;this.block=block;this.meta=meta;
        }
    }

    public static boolean handledBreak(World world,Player player,TilePosc pos) {
        if(player==null||world==null||player.world!=world||pos==null)return false;
        var held=player.getCurrentEquippedItem();
        if(held==null||!((Object)held.getItem() instanceof BreakTool tool)||LegacyEngineBridge.spIsRemote(world))return false;
        var owner=BridgeRuntime.ownerOfClass(tool.getClass().getName());
        if(owner==null||owner.future==null||!owner.active())return false;
        var view=LegacyCompat.stackOf(held);
        if(view==null)return false;
        var before=world.getBlockType(pos);
        BridgeRuntime.pushOwner(owner);
        try {
            boolean handled=tool.onBlockStartBreak(view,pos.x(),pos.y(),pos.z(),player);
            if(player.getCurrentEquippedItem()==held){
                LegacyCompat.syncBack(view);
                if(held.stackSize<=0)player.destroyCurrentEquippedItem();
            }
            return handled||world.getBlockType(pos)!=before;
        }catch(RuntimeException|LinkageError failure){
            Logger.warn("[future] onBlockStartBreak "+tool.getClass().getName()+" "+failure);
            return true;
        }finally{BridgeRuntime.popOwner();}
    }

    public static boolean remove(World world,TilePosc pos,net.minecraft.core.block.Block<?> replacement,Player player) {
        if(replacement!=Blocks.AIR||player==null||player.world!=world||LegacyEngineBridge.spIsRemote(world))return world.setBlockTypeNotify(pos,replacement);
        var block=world.getBlockType(pos);
        Object logic=block.getLogic();
        if(logic instanceof BlockLogicLegacy wrapped)logic=wrapped.legacyBlock;
        if(!(logic instanceof PlayerRemoval))logic=LegacyContentRegistry.shimOf(block);
        if(!(logic instanceof PlayerRemoval removal))return world.setBlockTypeNotify(pos,replacement);
        var owner=BridgeRuntime.ownerOfClass(logic.getClass().getName());
        if(owner==null||owner.future==null||!owner.active())return false;
        BridgeRuntime.pushOwner(owner);
        try{return removal.removeBlockByPlayer(world,player,pos.x(),pos.y(),pos.z());}
        catch(RuntimeException|LinkageError failure){Logger.warn("[future] removeBlockByPlayer "+logic.getClass().getName()+" "+failure);return false;}
        finally{BridgeRuntime.popOwner();}
    }


    public static boolean place(World world, TilePos pos,net.minecraft.core.block.Block<?> block,int meta,boolean notify) {
        Placement previous=PLACEMENT.get();
        PLACEMENT.set(new Placement(world,pos,block,meta));
        try {
            boolean placed=notify?world.setBlockTypeDataNotify(pos,block,meta):world.setBlockTypeData(pos,block,meta);
            if(placed&&!notify)world.markBlockNeedsUpdate(pos);
            return placed;
        } finally {
            if(previous==null)PLACEMENT.remove();else PLACEMENT.set(previous);
        }
    }

    public static int placementMeta(World world,TilePosc pos,Object block) {
        Placement p=PLACEMENT.get();
        if(p!=null && p.world==world && p.block==block && p.pos.x()==pos.x()
            && p.pos.y()==pos.y() && p.pos.z()==pos.z())return p.meta;
        return world.getBlockData(pos);
    }

    public static int supplierMetadata(Object block) {
        Placement p=PLACEMENT.get();
        if(p==null || p.block!=block || p.supplierClaimed ||
           p.world.getBlockType(p.pos)!=p.block || alreadyPlaced(p.world,p.pos))return 0;
        p.supplierClaimed=true;
        return p.meta;
    }



    public static boolean alreadyPlaced(World world,TilePosc pos) {
        var chunk=world.getChunk(pos);
        if(chunk==null)return false;
        TileEntity current=chunk.tileEntityMap.get(new ChunkTilePos(pos));
        return current!=null && !current.isInvalid();
    }

    public static void ensureTile(BlockContainer block,World world,TilePosc pos) {
        if(alreadyPlaced(world,pos))return;
        var handle=block.handle();
        int meta=placementMeta(world,pos,handle);
        TileEntity tile=null;
        if(handle!=null && LegacyContentRegistry.hasLegacyTileFactory(handle)) {
            if(LegacyContentRegistry.createTileEntity(handle,meta) instanceof TileEntity created)tile=created;
        } else {
            tile=block.getBlockEntity(meta);
            if(tile==null)tile=block.lb$getBlockEntityShim();
        }
        if(tile==null)return;
        TilePos location=new TilePos(pos.x(),pos.y(),pos.z());
        tile.worldObj=world;
        tile.tilePos=location;
        world.setTileEntity(location,tile);
        world.markBlockNeedsUpdate(location);
    }

    public static net.minecraft.core.item.ItemStack[] drops(Block block,World world,TilePosc pos,int meta) {
        var owner=BridgeRuntime.ownerOfClass(block.getClass().getName());
        if(owner!=null)BridgeRuntime.pushOwner(owner);
        try {
            var result=new ArrayList<net.minecraft.core.item.ItemStack>();
            var stacks=block.getBlockDropped(world,pos.x(),pos.y(),pos.z(),meta,0);
            if(stacks!=null)for(ItemStack stack:stacks){
                if(stack==null || stack.stackSize<=0)continue;
                var nativeStack=stack.toCore();
                if(nativeStack!=null)result.add(nativeStack);
            }
            return result.toArray(net.minecraft.core.item.ItemStack[]::new);
        } catch(RuntimeException|LinkageError failure){
            Logger.warn("[future] getBlockDropped failed for "+block.getClass().getName()+": "+failure);
            return null;
        } finally {
            if(owner!=null)BridgeRuntime.popOwner();
        }
    }
}
