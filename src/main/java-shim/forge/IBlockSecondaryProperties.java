package forge;

import net.minecraft.core.world.World;

                                                                          
public interface IBlockSecondaryProperties {
    boolean isBlockNormalCube(World world,int x,int y,int z);
    boolean isBlockReplaceable(World world,int x,int y,int z);
    boolean isBlockBurning(World world,int x,int y,int z);
    boolean isAirBlock(World world,int x,int y,int z);
}
