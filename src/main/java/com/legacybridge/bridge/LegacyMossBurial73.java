package com.legacybridge.bridge;

                                                                             
public final class LegacyMossBurial73 {
    private LegacyMossBurial73() {}

                                                                                    
    public static boolean isBuried73(net.minecraft.core.world.World world, int x, int y, int z) {
        return buriedByNeighbors(world, x, y, z);
    }

                                                                                     
    public static boolean isBuried73(Object target, net.minecraft.core.world.World world, int x, int y, int z) {
        return isBuried73(world, x, y, z);
    }

    static boolean buriedByNeighbors(net.minecraft.core.world.WorldSource world, int x, int y, int z) {
        return world != null &&
                (blocksLight(world.getBlockId(x+1,y,z)) & blocksLight(world.getBlockId(x-1,y,z)) &
                 blocksLight(world.getBlockId(x,y,z+1)) & blocksLight(world.getBlockId(x,y,z-1)) &
                 blocksLight(world.getBlockId(x,y+1,z)) & blocksLight(world.getBlockId(x,y-1,z)));
    }

    private static boolean blocksLight(int id) {
        int[] lightBlock = net.minecraft.core.block.Blocks.lightBlock;
        return id >= 0 && id < lightBlock.length && lightBlock[id] > 2;
    }
}
