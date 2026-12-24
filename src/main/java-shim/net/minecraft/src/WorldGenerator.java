package net.minecraft.src;

import com.legacybridge.LegacyIdMap;

import java.util.Random;

public abstract class WorldGenerator {
	public WorldGenerator() {}
	public WorldGenerator(boolean notify) {}

	public abstract boolean generate(net.minecraft.core.world.World world, Random random, int x, int y, int z);

	protected void setBlock(net.minecraft.core.world.World world, int x, int y, int z, int legacyId) {
		world.setBlockWithNotify(x, y, z, LegacyIdMap.blockBta(legacyId));
	}

	protected void setBlockAndMetadata(net.minecraft.core.world.World world, int x, int y, int z, int legacyId, int meta) {
		world.setBlockAndMetadataWithNotify(x, y, z, LegacyIdMap.blockBta(legacyId), meta);
	}

	protected int getBlockId(net.minecraft.core.world.World world, int x, int y, int z) {
		net.minecraft.core.block.Block b = world.getBlockType(new net.minecraft.core.world.pos.TilePos(x, y, z));
		return b == null ? 0 : LegacyIdMap.blockLegacy(b.id());
	}

                                                               
        public void func_517_a(double x, double y, double z) {
        }
}
