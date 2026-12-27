package net.minecraft.src;

import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.block.entity.TileEntityMobSpawner;
import java.util.Random;




public class BlockMobSpawner extends BlockContainer {
    public BlockMobSpawner(int id,int texture){super(id,texture,Material.rock);}
    @Override public TileEntity createNewBlockEntity(){return new TileEntityMobSpawner();}
    @Override public int idDropped(int metadata,Random random){return 0;}
    @Override public int quantityDropped(Random random){return 0;}
    @Override public boolean isOpaqueCube(){return false;}
}
