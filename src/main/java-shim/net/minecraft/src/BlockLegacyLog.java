package net.minecraft.src;

import java.util.Random;
import com.legacybridge.LegacyDropProvenance;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;

   
                                                                         
                                                                          
                                                                 
   
public class BlockLegacyLog extends Block {
    public BlockLegacyLog(int id) { super(id,20,Material.wood); }
    @Override public int quantityDropped(Random random) { return 1; }
    @Override public int idDropped(int meta,Random random) { return LegacyDropProvenance.blockId(Block.wood); }
    @Override public int damageDropped(int meta) { return meta; }
    @Override public int getBlockTextureFromSideAndMetadata(int side,int species) {
        if(side==0||side==1)return 21;
        if(species==1)return 116;
        if(species==2)return 117;
        return 20;
    }
    @Override public int getBlockTexture(IBlockAccess access,int x,int y,int z,int side) {
        return getBlockTextureFromSideAndMetadata(side,access==null?0:access.getBlockMetadata(x,y,z));
    }
    @Override public void onBlockRemoval(World world,int x,int y,int z) {
                                                                           
                                                                          
        if(world!=null)Blocks.LOG_OAK.getLogic().onRemoved(world,new TilePos(x,y,z),0);
    }
}
