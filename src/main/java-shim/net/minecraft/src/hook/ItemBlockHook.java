package net.minecraft.src.hook;

import net.minecraft.core.item.ItemStack;

                                                                                 
public class ItemBlockHook extends net.minecraft.src.ItemBlock {
	public final int blockLegacyId;

	public ItemBlockHook(int legacyId) {
		super(legacyId, null);
		this.blockLegacyId = -1;
	}

	public ItemBlockHook(int legacyId, int blockId) {
		super(legacyId, blockId);
		this.blockLegacyId = blockId;
	}

	public int getBlockID(ItemStack stack) {
		return this.blockLegacyId;
	}
}
