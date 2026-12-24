package net.minecraft.src.hook;

import com.legacybridge.BridgeRuntime;

import net.minecraft.src.TileEntity;

   
                                                                         
                                                                       
                                                                 
   
public class TileEntityHook extends TileEntity {

	public TileEntityHook() {
		BridgeRuntime.shimTrackTileEntity(this);
	}

	@Override
	public void readAdditionalData(com.mojang.nbt.tags.CompoundTag tag) {
	}

	@Override
	public void writeAdditionalData(com.mojang.nbt.tags.CompoundTag tag) {
	}

	public void updateEntity() {
		super.tick();
	}

	@Override
	public void tick() {
		updateEntity();
	}
}
