

package com.legacybridge.compat.catalyst1.energy.api;


import net.minecraft.core.item.ItemStack;
import com.legacybridge.compat.catalyst1.core.util.Direction;

public interface IEnergySource extends IEnergy {
    int provide(Direction dir, int amount, boolean test);
    int provide(ItemStack stack, int amount, boolean test);
    int getMaxProvide();
    int getMaxProvide(Direction dir);
    void setMaxProvide(int amount);
}
