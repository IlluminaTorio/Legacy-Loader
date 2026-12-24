package net.minecraft.src;

import java.util.Random;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.block.BlockLogicFallingBlock;
import net.minecraft.core.entity.EntityFallingBlock;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.core.world.pos.TilePosc;
import net.minecraft.core.block.material.Materials;

                                                                                           
public class BlockLegacyFalling extends Block {
    public BlockLegacyFalling(int id,int texture){super(id,texture,Material.sand);}
    @Override public int tickRate(){return 3;}
    @Override public void onBlockAddedLegacy(World w,int x,int y,int z){schedule(w,x,y,z);}
    @Override public void onNeighborBlockChange(World w,int x,int y,int z,int id){schedule(w,x,y,z);}
    private void schedule(World w,int x,int y,int z){if(!w.isClientSide)w.scheduleBlockUpdate(new TilePos(x,y,z),handle(),tickRate());}
    public static boolean canFallBelow(World w,int x,int y,int z){return canFallBelow(w,new TilePos(x,y,z));}
    private static boolean canFallBelow(World w,TilePosc p){
        var b=w.getBlockType(p); var mat=w.getBlockMaterial(p);
        return b==Blocks.AIR||mat==Materials.FIRE||mat==Materials.WATER||mat==Materials.LAVA;
    }
    @Override public void updateTick(World w,int x,int y,int z,Random r){tryToFall(w,x,y,z);}
    public void tryToFall(World w,int x,int y,int z){
        var p=new TilePos(x,y,z);
        if(w.isClientSide||y<0||w.getBlockType(p)!=handle()||!canFallBelow(w,x,y-1,z))return;
        int meta=w.getBlockData(p);
        if(BlockLogicFallingBlock.fallInstantly||!w.areBlocksLoaded(x-32,y-32,z-32,x+32,y+32,z+32)){
            w.setBlockTypeNotify(p,Blocks.AIR);
            while(y>0&&canFallBelow(w,x,y-1,z))y--;
            if(y>0)w.setBlockTypeDataNotify(new TilePos(x,y,z),handle(),meta);
        }else{
            EntityFallingBlock e=new EntityFallingBlock(w,x+.5,y+.5,z+.5,handle().id(),meta,null);
            e.fallChecker=(world,carried,dest)->canFallBelow(world,dest);
                                                                                         
                                                                                 
            if(w.entityJoinedWorld(e)) {w.setBlockTypeNotify(p,Blocks.AIR);e.hasRemovedBlock=true;}
        }
    }
}
