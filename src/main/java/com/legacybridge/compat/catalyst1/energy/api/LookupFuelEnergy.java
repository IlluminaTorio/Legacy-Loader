

package com.legacybridge.compat.catalyst1.energy.api;


import net.minecraft.core.block.Block;
import net.minecraft.core.item.Item;

import java.util.HashMap;
import java.util.Map;

public class LookupFuelEnergy {
    private static final LookupFuelEnergy fuelBase = new LookupFuelEnergy();
    protected Map<Integer, Integer> fuelList = new HashMap<>();

    public static LookupFuelEnergy fuelEnergy() {
        return fuelBase;
    }

    protected LookupFuelEnergy() {
        this.addFuelEntry(net.minecraft.core.block.Blocks.PLANKS_OAK.id(), 3);
        this.addFuelEntry(net.minecraft.core.block.Blocks.PLANKS_OAK_PAINTED.id(), 3);
        this.addFuelEntry(net.minecraft.core.block.Blocks.STAIRS_PLANKS_OAK.id(), 3);
        this.addFuelEntry(net.minecraft.core.block.Blocks.SLAB_PLANKS_OAK.id(), 1);
        this.addFuelEntry(net.minecraft.core.block.Blocks.SLAB_PLANKS_PAINTED.id(), 1);
        this.addFuelEntry(net.minecraft.core.block.Blocks.FENCE_PLANKS_OAK.id(), 3);
        this.addFuelEntry(net.minecraft.core.block.Blocks.FENCE_PLANKS_OAK_PAINTED.id(), 3);
        this.addFuelEntry(net.minecraft.core.block.Blocks.FENCE_GATE_PLANKS_OAK.id(), 3);
        this.addFuelEntry(net.minecraft.core.block.Blocks.FENCE_GATE_PLANKS_OAK_PAINTED.id(), 3);
        this.addFuelEntry(net.minecraft.core.block.Blocks.LOG_OAK.id(), 3);
        this.addFuelEntry(net.minecraft.core.block.Blocks.LOG_BIRCH.id(), 3);
        this.addFuelEntry(net.minecraft.core.block.Blocks.LOG_PINE.id(), 3);
        this.addFuelEntry(net.minecraft.core.block.Blocks.LOG_CHERRY.id(), 3);
        this.addFuelEntry(net.minecraft.core.block.Blocks.LOG_OAK_MOSSY.id(), 3);
        this.addFuelEntry(net.minecraft.core.block.Blocks.LOG_EUCALYPTUS.id(), 3);
        this.addFuelEntry(net.minecraft.core.block.Blocks.SAPLING_OAK.id(), 1);
        this.addFuelEntry(net.minecraft.core.block.Blocks.SAPLING_PINE.id(), 1);
        this.addFuelEntry(net.minecraft.core.block.Blocks.SAPLING_BIRCH.id(), 1);
        this.addFuelEntry(net.minecraft.core.block.Blocks.SAPLING_CHERRY.id(), 1);
        this.addFuelEntry(net.minecraft.core.block.Blocks.SAPLING_EUCALYPTUS.id(), 1);
        this.addFuelEntry(net.minecraft.core.block.Blocks.SAPLING_SHRUB.id(), 1);
        this.addFuelEntry(net.minecraft.core.block.Blocks.SAPLING_OAK_RETRO.id(), 1);
        this.addFuelEntry(net.minecraft.core.block.Blocks.DEADBUSH.id(), 1);
        this.addFuelEntry(net.minecraft.core.block.Blocks.SPINIFEX.id(), 1);
        this.addFuelEntry(net.minecraft.core.block.Blocks.BLOCK_COAL.id(), 64);
        this.addFuelEntry(net.minecraft.core.block.Blocks.BLOCK_CHARCOAL.id(), 64);
        this.addFuelEntry(net.minecraft.core.block.Blocks.BLOCK_NETHER_COAL.id(), 128);
        this.addFuelEntry(net.minecraft.core.item.Items.STICK.id, 1);
        this.addFuelEntry(net.minecraft.core.item.Items.TOOL_PICKAXE_WOOD.id, 5);
        this.addFuelEntry(net.minecraft.core.item.Items.TOOL_SWORD_WOOD.id, 5);
        this.addFuelEntry(net.minecraft.core.item.Items.TOOL_AXE_WOOD.id, 5);
        this.addFuelEntry(net.minecraft.core.item.Items.TOOL_SHOVEL_WOOD.id, 5);
        this.addFuelEntry(net.minecraft.core.item.Items.TOOL_HOE_WOOD.id, 5);
        this.addFuelEntry(net.minecraft.core.item.Items.TOOL_BOW.id, 3);
        this.addFuelEntry(net.minecraft.core.item.Items.TOOL_FISHINGROD.id, 3);
        this.addFuelEntry(net.minecraft.core.item.Items.BOAT.id, 3);
        this.addFuelEntry(net.minecraft.core.item.Items.DOOR_OAK.id, 3);
        this.addFuelEntry(net.minecraft.core.item.Items.SIGN.id, 3);
        this.addFuelEntry(net.minecraft.core.item.Items.BOWL.id, 3);
        this.addFuelEntry(net.minecraft.core.item.Items.COAL.id, 8);
        this.addFuelEntry(net.minecraft.core.item.Items.NETHERCOAL.id, 16);
    }

    public void addFuelEntry(int id, int energyYield) {
        this.fuelList.put(id, energyYield);
    }

    public int getEnergyYield(int id) {
        return this.fuelList.get(id) == null ? 0 : this.fuelList.get(id);
    }

    public Map<Integer, Integer> getFuelList() {
        return this.fuelList;
    }

}
