package net.minecraft.src;

public interface IBlockAccess {
        int getBlockId(int x, int y, int z);
                                                                               
                                                                                
                                                                                
        net.minecraft.src.TileEntity getBlockTileEntity(int x, int y, int z);
        Material getBlockMaterial(int x, int y, int z);
        boolean isBlockNormalCube(int x, int y, int z);

                                     

                                                 
        net.minecraft.src.WorldChunkManager getWorldChunkManager();

                                               
        float getLightBrightness(int x, int y, int z);

                                             
        int getBlockMetadata(int x, int y, int z);

                                              
        boolean isBlockOpaqueCube(int x, int y, int z);

}
