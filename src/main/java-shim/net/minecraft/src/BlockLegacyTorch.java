package net.minecraft.src;

import com.legacybridge.bridge.LegacyEngineBridge;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.core.world.pos.TilePosc;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.util.helper.Side;
import java.util.Random;

                                                                            
                                                                         
public class BlockLegacyTorch extends Block implements com.legacybridge.LegacyTorchShape {
    public BlockLegacyTorch(int id,int texture){super(id,texture,Material.circuits);setTickOnLoad(true);}
    @Override public int getRenderType(){return 2;}
    @Override public boolean isOpaqueCube(){return false;}
    @Override public boolean renderAsNormalBlock(){return false;}
    private boolean solid(World w,int x,int y,int z){return LegacyEngineBridge.isBlockNormalCube(w,x,y,z);}
    private boolean floor(World w,int x,int y,int z){return solid(w,x,y,z)||LegacyEngineBridge.getBlockId(w,x,y,z)==85;}
    private boolean supported(World w,int x,int y,int z,int meta){
        return switch(meta){case 1->solid(w,x-1,y,z);case 2->solid(w,x+1,y,z);
            case 3->solid(w,x,y,z-1);case 4->solid(w,x,y,z+1);case 5->floor(w,x,y-1,z);default->false;};
    }
    private int first(World w,int x,int y,int z){for(int i=1;i<=5;i++)if(supported(w,x,y,z,i))return i;return 0;}
    @Override public boolean canPlaceAt(World w,TilePosc p){ return super.canPlaceAt(w,p)&&first(w,p.x(),p.y(),p.z())!=0; }
    @Override public boolean canPlaceBlockAt(World w,int x,int y,int z){return first(w,x,y,z)!=0;}
    @Override public int getPlacedData(Player p,net.minecraft.core.item.ItemStack stack,World w,TilePosc pos,Side side,double xOff,double yOff){
        int meta=switch(side){case TOP->5;case NORTH->4;case SOUTH->3;case WEST->2;case EAST->1;default->0;};
        return supported(w,pos.x(),pos.y(),pos.z(),meta)?meta:first(w,pos.x(),pos.y(),pos.z());
    }
    @Override public void onBlockAddedLegacy(World w,int x,int y,int z){var p=new TilePos(x,y,z);int m=w.getBlockData(p);if(m==0)w.setBlockData(p,first(w,x,y,z));check(w,x,y,z);}
    @Override public void onNeighborBlockChange(World w,int x,int y,int z,int id){check(w,x,y,z);}
    @Override public void updateTick(World w,int x,int y,int z,Random r){if(w.getBlockData(new TilePos(x,y,z))==0)onBlockAddedLegacy(w,x,y,z);}
    private void check(World w,int x,int y,int z){var p=new TilePos(x,y,z);int m=w.getBlockData(p);if(!supported(w,x,y,z,m)){dropBlockAsItem(w,x,y,z,m);w.setBlockTypeNotify(p,Blocks.AIR);}}
    @Override public void randomDisplayTick(World w,int x,int y,int z,Random r){
        int m=w.getBlockData(new TilePos(x,y,z));double dx=x+.5,dy=y+.7,dz=z+.5;
        if(m>=1&&m<=4){dy+=.22;if(m==1)dx-=.27;if(m==2)dx+=.27;if(m==3)dz-=.27;if(m==4)dz+=.27;}
        LegacyEngineBridge.spawnParticle(w,"smoke",dx,dy,dz,0,0,0);
        LegacyEngineBridge.spawnParticle(w,"flame",dx,dy,dz,0,0,0);
    }
}
