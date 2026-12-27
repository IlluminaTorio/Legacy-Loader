package com.legacybridge;

import net.minecraft.core.block.entity.TileEntity;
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
