package net.minecraft.src;

import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.core.entity.EntityItem;
import net.minecraft.core.entity.player.Player;
import java.util.Random;

                                                                         
                                                                                        
public class LegacyChestBlock extends BlockContainer {
    private final Random chestRandom=new Random();
    public LegacyChestBlock(int id){super(id,26,Material.wood);}
    @Override public TileEntity createNewBlockEntity(){return lb$getBlockEntityShim();}
    @Override public TileEntity lb$getBlockEntityShim(){return new LegacyChestTile();}
    @Override public int getBlockTextureFromSide(int side){
        return side==0||side==1?blockIndexInTexture-1:side==3?blockIndexInTexture+1:blockIndexInTexture;
    }
    private static boolean opaque(int id){return id>=0&&id<opaqueCubeLookup.length&&opaqueCubeLookup[id];}
    @Override public int getBlockTexture(IBlockAccess a,int x,int y,int z,int side){
        int base=blockIndexInTexture;if(side==0||side==1)return base-1;
        int n=a.getBlockId(x,y,z-1),s=a.getBlockId(x,y,z+1),w=a.getBlockId(x-1,y,z),e=a.getBlockId(x+1,y,z);
        if(n==blockID||s==blockID){
            if(side==2||side==3)return base;
            int offset=n==blockID?-1:0,zz=n==blockID?z-1:z+1;
            int w2=a.getBlockId(x-1,y,zz),e2=a.getBlockId(x+1,y,zz);
            if(side==4)offset=-1-offset;
            int front=5;if((opaque(e)||opaque(e2))&&!opaque(w)&&!opaque(w2))front=4;
            return (side==front?base+16:base+32)+offset;
        }
        if(w==blockID||e==blockID){
            if(side==4||side==5)return base;
            int offset=w==blockID?-1:0,xx=w==blockID?x-1:x+1;
            int n2=a.getBlockId(xx,y,z-1),s2=a.getBlockId(xx,y,z+1);
            if(side==3)offset=-1-offset;
            int front=3;if((opaque(s)||opaque(s2))&&!opaque(n)&&!opaque(n2))front=2;
            return (side==front?base+16:base+32)+offset;
        }
        int front=3;if(opaque(n)&&!opaque(s))front=3;if(opaque(s)&&!opaque(n))front=2;
        if(opaque(w)&&!opaque(e))front=5;if(opaque(e)&&!opaque(w))front=4;
        return side==front?base+1:base;
    }
    @Override public void onBlockRemoval(World world,int x,int y,int z) {
        TilePos pos=new TilePos(x,y,z);
        if(world.getTileEntity(pos) instanceof IInventory inv){
            for(int i=0;i<inv.getSizeInventory();i++){
                ItemStack stack=inv.getStackInSlot(i);if(stack==null)continue;
                double dx=chestRandom.nextFloat()*.8+.1,dy=chestRandom.nextFloat()*.8+.1,dz=chestRandom.nextFloat()*.8+.1;
                while(stack.stackSize>0){
                    int n=Math.min(stack.stackSize,chestRandom.nextInt(21)+10);
                    ItemStack part=stack.splitStack(n);var nativePart=part.toCore();if(nativePart==null)continue;
                    EntityItem drop=new EntityItem(world,x+dx,y+dy,z+dz,nativePart);
                    drop.xd=chestRandom.nextGaussian()*.05;drop.yd=chestRandom.nextGaussian()*.05+.2;drop.zd=chestRandom.nextGaussian()*.05;
                    world.entityJoinedWorld(drop);
                }
            }
        }
        world.removeTileEntity(pos);super.onBlockRemoval(world,x,y,z);
    }
}
