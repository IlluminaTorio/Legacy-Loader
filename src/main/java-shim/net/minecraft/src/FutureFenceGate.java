package net.minecraft.src;

import net.minecraft.core.entity.Mob;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import org.joml.primitives.AABBd;




public class FutureFenceGate extends Block {
    public FutureFenceGate(int id,int texture){super(id,texture,Material.wood);}
    @Override public boolean isOpaqueCube(){return false;}
    @Override public boolean renderAsNormalBlock(){return false;}
    @Override public boolean isCubeShaped(){return false;}
    @Override public int getRenderType(){return 21;}
    public static boolean isOpen(int meta){return (meta&4)!=0;}
    public static int getDirection(int meta){return meta&3;}
    @Override public boolean canPlaceBlockAt(World world,int x,int y,int z){
        return y>0&&world.getBlockType(new TilePos(x,y-1,z)).getMaterial().isSolid()
            &&super.canPlaceBlockAt(world,x,y,z);
    }
    @Override public AABBd getCollisionBoundingBoxFromPool(World world,int x,int y,int z){
        if(isOpen(world.getBlockData(new TilePos(x,y,z))))return null;
        return new AABBd(x,y,z,x+1,y+1.5,z+1);
    }
    private static int direction(Mob mob){return (int)Math.floor(mob.yRot*4.0/360.0+0.5)&3;}
    @Override public void onBlockPlacedBy(World world,int x,int y,int z,Mob placer){
        if(placer!=null)world.setBlockDataNotify(new TilePos(x,y,z),direction(placer));
    }
    @Override public boolean blockActivated(World world,int x,int y,int z,Player p){
        TilePos pos=new TilePos(x,y,z);int meta=world.getBlockData(pos);
        if(isOpen(meta))meta&=~4;
        else{int facing=direction(p);if(getDirection(meta)==((facing+2)&3))meta=facing;meta|=4;}
        world.setBlockDataNotify(pos,meta);world.playBlockEvent(pos,1003,0);
        return true;
    }
}
