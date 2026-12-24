package net.minecraft.src.hook;

import net.minecraft.src.Block;
import net.minecraft.src.EnumToolMaterial;

                                                                                
public class ItemToolHook extends net.minecraft.src.ItemTool {
	public ItemToolHook(int legacyId, EnumToolMaterial material) {
		super(legacyId, material == null ? 0 : material.maxUses, material, new Block[0]);
	}
}
