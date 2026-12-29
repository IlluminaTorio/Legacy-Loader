package net.minecraft.src;
import java.util.Random;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.entity.player.Player;
import org.joml.primitives.AABBd;

public class BlockCake extends Block {
    public BlockCake(int id,int texture){super(id,texture,Material.cake);setTickOnLoad(true);}
    private static float slice(int meta){return (1+meta*2)/16f;}
    @Override public void setBlockBoundsBasedOnState(IBlockAccess world,int x,int y,int z){setBlockBounds(slice(world.getBlockMetadata(x,y,z)),0,.0625f,.9375f,.5f,.9375f);}
    @Override public void setBlockBoundsForItemRender(){setBlockBounds(.0625f,0,.0625f,.9375f,.5f,.9375f);}
    @Override public AABBd getCollisionBoundingBoxFromPool(World world,int x,int y,int z){return bounds(world,x,y,z,.4375);}
    @Override public AABBd getSelectedBoundingBoxFromPool(World world,int x,int y,int z){return bounds(world,x,y,z,.5);}
    private AABBd bounds(World world,int x,int y,int z,double height){int meta=world.getBlockData(new TilePos(x,y,z));return new AABBd(x+slice(meta),y,z+.0625,x+.9375,y+height,z+.9375);}
    @Override public int getBlockTextureFromSideAndMetadata(int side,int meta){return side==1?blockIndexInTexture:side==0?blockIndexInTexture+3:meta>0&&side==4?blockIndexInTexture+2:blockIndexInTexture+1;}
    @Override public int getBlockTextureFromSide(int side){return side==1?blockIndexInTexture:side==0?blockIndexInTexture+3:blockIndexInTexture+1;}
    @Override public boolean isOpaqueCube(){return false;}
    @Override public boolean renderAsNormalBlock(){return false;}
    @Override public boolean isCubeShaped(){return false;}
    @Override public boolean blockActivated(World world,int x,int y,int z,Player player){eat(world,x,y,z,player);return true;}
    @Override public void onBlockClicked(World world,int x,int y,int z,Player player){eat(world,x,y,z,player);}
    private void eat(World world,int x,int y,int z,Player player){if(player.getHealth()>=20)return;player.heal(3);var pos=new TilePos(x,y,z);int meta=world.getBlockData(pos)+1;if(meta>=6)world.setBlockTypeDataNotify(pos,Blocks.AIR,0);else world.setBlockTypeDataNotify(pos,handle(),meta);}
    @Override public boolean canPlaceBlockAt(World world,int x,int y,int z){return super.canPlaceBlockAt(world,x,y,z)&&canBlockStay(world,x,y,z);}
    @Override public boolean canBlockStay(World world,int x,int y,int z){var support=world.getBlockType(new TilePos(x,y-1,z));return support!=null&&support.getMaterial().isSolid();}
    @Override public void onNeighborBlockChange(World world,int x,int y,int z,int id){if(!canBlockStay(world,x,y,z))world.setBlockTypeDataNotify(new TilePos(x,y,z),Blocks.AIR,0);}
    @Override public int idDropped(int meta,Random random,int fortune){return 0;}
    @Override public int quantityDropped(Random random){return 0;}
}
