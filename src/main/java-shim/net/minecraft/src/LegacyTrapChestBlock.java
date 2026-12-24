package net.minecraft.src;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.block.entity.TileEntityChest;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.core.player.inventory.container.Container;
                                                                        
                                                                             
public class LegacyTrapChestBlock extends LegacyChestBlock{
 public LegacyTrapChestBlock(int id){super(id);}
 @Override public TileEntity createNewBlockEntity(){return new TileEntityChest();}
 @Override public TileEntity lb$getBlockEntityShim(){return createNewBlockEntity();}
 @Override public boolean blockActivated(World w,int x,int y,int z,Player p){
  if(w.getBlockType(new TilePos(x,y+1,z)).isSolidRender())return true;
  if(w.getTileEntity(new TilePos(x,y,z)) instanceof Container c){p.displayChestScreen(c,x+.5,y+.5,z+.5);return true;}
  return false;
 }
}
