package net.minecraft.src;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.block.BlockLogicJukebox;
import net.minecraft.core.block.entity.TileEntityJukebox;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
                                                                               
public class ItemRecord extends Item {
    public final String recordName;
    public ItemRecord(int id,String name) {
        super(id); recordName=name; setMaxStackSize(1);
    }
    @Override public boolean onItemUse(ItemStack stack,Player player,World world,int x,int y,int z,int side) {
        return insertNativeRecord(stack,player,world,x,y,z,side);
    }
    public final boolean insertNativeRecord(ItemStack stack,Player player,World world,int x,int y,int z,int side) {
        TilePos pos = new TilePos(x,y,z);
        if(world.getBlockType(pos)!=Blocks.JUKEBOX || world.getBlockData(pos)!=0 || stack==null || stack.stackSize<=0) return false;
        if(world.isClientSide)return true;
        if(!(world.getTileEntity(pos) instanceof TileEntityJukebox jukebox) || jukebox.record!=0) return false;
        int nativeId=toCore().id;
        ((BlockLogicJukebox)Blocks.JUKEBOX.getLogic()).playRecord(world,pos,nativeId);
        if(jukebox.record!=nativeId)return false;
        world.playBlockEvent(null,pos,1005,nativeId);
        stack.stackSize--;
        return true;
    }
}
