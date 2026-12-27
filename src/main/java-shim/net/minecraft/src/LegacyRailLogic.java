package net.minecraft.src;

import java.util.Random;
import net.minecraft.core.block.BlockLogicRail;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.Mob;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.enums.EnumDropCause;
import net.minecraft.core.item.Item;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.World;
import net.minecraft.core.world.WorldSource;
import net.minecraft.core.world.pos.TilePosc;
import org.joml.primitives.AABBdc;






public final class LegacyRailLogic extends BlockLogicRail {
    private final Block shim;
    public LegacyRailLogic(net.minecraft.core.block.Block<?> handle, Block shim){
        super(handle,shim.lb$railGeometryMeta(8)==0);
        this.shim=shim;
    }
    public Block legacyBlock(){return shim;}
    @Override public AABBdc getBoundsFromState(WorldSource source,TilePosc pos){return shim.getBoundsFromState(source,pos);}
    @Override public boolean canPlaceAt(World world,TilePosc pos){return super.canPlaceAt(world,pos)&&shim.canPlaceBlockAt(world,pos.x(),pos.y(),pos.z());}
    @Override public int getPlacedData(Player p,ItemStack st,World w,TilePosc pos,Side side,double x,double y){return shim.getPlacedData(p,st,w,pos,side,x,y);}
    @Override public void onPlacedByWorld(World w,TilePosc pos){super.onPlacedByWorld(w,pos);if(w.getBlockType(pos)==shim.handle())shim.onPlacedByWorld(w,pos);}
    @Override public void onPlacedByMob(World w,TilePosc pos,Side side,Mob mob,double x,double y){shim.onPlacedByMob(w,pos,side,mob,x,y);}
    @Override public void onPlacedOnSide(World w,TilePosc pos,Side side,double x,double y){shim.onPlacedOnSide(w,pos,side,x,y);}
    @Override public void onNeighborChanged(World w,TilePosc pos,net.minecraft.core.block.Block<?> neighbor){
        shim.onNeighborChanged(w,pos,neighbor);if(w.getBlockType(pos)==shim.handle())super.onNeighborChanged(w,pos,neighbor);
    }
    @Override public void onRemoved(World w,TilePosc pos,int d){shim.onRemoved(w,pos,d);}
    @Override public void onEntityCollision(World w,TilePosc pos,Entity e){shim.onEntityCollision(w,pos,e);}
    @Override public void updateTick(World w,TilePosc pos,Random r,boolean scheduled){shim.updateTick(w,pos,r,scheduled);}
    @Override public void animationTick(World w,TilePosc pos,Random r){shim.animationTick(w,pos,r);}
    @Override public int tickDelay(){return shim.tickRate();}
    @Override public boolean isSignalSource(){return shim.isSignalSource();}
    @Override public boolean isEmittingSignal(WorldSource w,TilePosc pos,Side side){return shim.isEmittingSignal(w,pos,side);}
    @Override public boolean isEmittingDirectSignal(World w,TilePosc pos,Side side){return shim.isEmittingDirectSignal(w,pos,side);}
    @Override public boolean blocksLight(){return false;}
    @Override public boolean renderAsNormalBlockOnCondition(WorldSource w,TilePosc pos){return false;}
    @Override public ItemStack[] getBreakResult(World w,EnumDropCause cause,TilePosc pos,int meta,TileEntity te){return shim.getBreakResult(w,cause,pos,meta,te);}
    @Override public boolean onInteracted(World w,TilePosc pos,Player p,Side side,double x,double y){return shim.onInteracted(w,pos,p,side,x,y);}
    @Override public void onAttacked(World w,TilePosc pos,Player p,Side side,double x,double y){shim.onAttacked(w,pos,p,side,x,y);}
    @Override public void onHarvest(World w,Player p,TilePosc pos,int d,TileEntity te){shim.onHarvest(w,p,pos,d,te);}
    @Override public void onDestroyedByPlayer(World w,TilePosc pos,Side side,int d,Player p,Item held){shim.onDestroyedByPlayer(w,pos,side,d,p,held);}
}
