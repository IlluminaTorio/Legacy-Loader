package com.legacybridge.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

                                                     
@Mixin(net.minecraft.core.block.entity.TileEntity.class)
public class TileEntityMixin {

	@Unique
	public int getLegacyX() {
		return ((net.minecraft.core.block.entity.TileEntity) (Object) this).tilePos.x();
	}

	@Unique
	public int getLegacyY() {
		return ((net.minecraft.core.block.entity.TileEntity) (Object) this).tilePos.y();
	}

	@Unique
	public int getLegacyZ() {
		return ((net.minecraft.core.block.entity.TileEntity) (Object) this).tilePos.z();
	}
}
