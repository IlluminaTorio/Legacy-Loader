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


        default boolean isAirBlock(int x,int y,int z) { return getBlockId(x,y,z)==0; }
        default int getHeight() {
                return this instanceof net.minecraft.core.world.World world ? world.getHeightBlocks() : 128;
        }
        default int getLightBrightnessForSkyBlocks(int x,int y,int z,int minimum) {
                int level=Math.max(0,Math.min(15,Math.round(getLightBrightness(x,y,z)*15F)));
                return (level<<20) | (Math.max(level,Math.min(15,minimum))<<4);
        }

        default BiomeGenBase ll$biomeAt(int x,int z) {
                if(this instanceof net.minecraft.core.world.World world)
                        return com.legacybridge.LegacyBiomeResolver.shimFor(world.getBlockBiome(new net.minecraft.core.world.pos.TilePos(x,0,z)));
                return BiomeGenBase.plains;
        }
}
