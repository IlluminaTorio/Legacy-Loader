package net.minecraft.src;

import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.block.entity.TileEntityChest;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.player.inventory.container.Container;
import net.minecraft.core.player.inventory.container.ContainerCompound;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;





public class LegacyStationChestBlock extends LegacyChestBlock {
    private static final int[][] NEIGHBORS={{-1,0},{1,0},{0,-1},{0,1}};
    public LegacyStationChestBlock(int id){super(id);}
    @Override public TileEntity createNewBlockEntity(){return new TileEntityChest();}
    @Override public TileEntity lb$getBlockEntityShim(){return createNewBlockEntity();}
    private static TilePos at(TilePos p,int dx,int dy,int dz){return new TilePos(p.x()+dx,p.y()+dy,p.z()+dz);}
    private boolean own(World w,TilePos p){return w.getBlockType(p)==handle();}
    private boolean nearChest(World w,TilePos p){for(int[] d:NEIGHBORS)if(own(w,at(p,d[0],0,d[1])))return true;return false;}


    @Override public boolean canPlaceBlockAt(World w,int x,int y,int z){
        if(!super.canPlaceBlockAt(w,x,y,z))return false;
        var pos=new TilePos(x,y,z);int count=0;
        for(int[] d:NEIGHBORS){var other=at(pos,d[0],0,d[1]);if(!own(w,other))continue;if(++count>1||nearChest(w,other))return false;}
        return true;
    }
    private static boolean blocked(World w,TilePos p){return w.isBlockNormalCube(at(p,0,1,0));}


    public Container ll$stationChestInventory(World w,TilePos p){
        if(w==null||!own(w,p)||blocked(w,p)||!(w.getTileEntity(p) instanceof TileEntityChest center)||center.getClass()!=TileEntityChest.class)return null;
        Container first=center,second=null;
        for(int i=0;i<NEIGHBORS.length;i++){
            int[] d=NEIGHBORS[i];var q=at(p,d[0],0,d[1]);if(!own(w,q))continue;
            if(second!=null||blocked(w,q)||!(w.getTileEntity(q) instanceof TileEntityChest other)||other.getClass()!=TileEntityChest.class)return null;
            if(i%2==0){first=other;second=center;}else second=other;
        }
        return second==null?center:new ContainerCompound("container.chest.name",new Container[]{first,second});
    }
    @Override public boolean blockActivated(World w,int x,int y,int z,Player p){
        if(w==null||p==null)return false;if(w.isClientSide)return true;
        var pos=new TilePos(x,y,z);if(!own(w,pos))return false;
        if(blocked(w,pos))return true;
        for(int[] d:NEIGHBORS){var q=at(pos,d[0],0,d[1]);if(own(w,q)&&blocked(w,q))return true;}
        Container inventory=ll$stationChestInventory(w,pos);if(inventory==null||!inventory.stillValid(p))return false;
        p.displayChestScreen(inventory,x+.5,y+.5,z+.5);return true;
    }
    @Override public void onBlockRemoval(World w,int x,int y,int z){
        if(w==null)return;var pos=new TilePos(x,y,z);
        if(!w.isClientSide&&w.getTileEntity(pos) instanceof TileEntityChest tile&&tile.getClass()==TileEntityChest.class){



            tile.dropContents(w,x,y,z);
            for(int i=0;i<tile.getContainerSize();i++)tile.setItem(i,null);
            tile.setChanged();
        }


        super.onBlockRemoval(w,x,y,z);
    }
}
