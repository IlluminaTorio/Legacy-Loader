package net.minecraft.src.hook;

import net.minecraft.src.Material;

                                                                             
public class BlockHook extends net.minecraft.src.Block {
	public BlockHook(int legacyId, Material material) {
		super(legacyId, material);
	}

	public static class Containerless extends BlockHook {
		public Containerless(int legacyId, Material material) {
			super(legacyId, material);
		}
	}
}
