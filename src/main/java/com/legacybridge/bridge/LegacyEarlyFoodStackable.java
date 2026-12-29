package com.legacybridge.bridge;
import net.minecraft.core.item.*;import net.minecraft.core.entity.player.Player;import net.minecraft.core.world.World;

public class LegacyEarlyFoodStackable extends ItemFood {
    private final int oldHeal;
    public LegacyEarlyFoodStackable(String name,int id,int heal,boolean wolfFood,int maxStack){super(LegacyEarlyItemConstruction.explicitName(name),LegacyEarlyItemConstruction.namespaceStringAndClear(),LegacyEarlyItemConstruction.id(id),heal,0,wolfFood,maxStack);oldHeal=heal;}
    @Override public ItemStack onUse(ItemStack stack,World world,Player player){if(player.getHealth()<player.getMaxHealth()&&stack.consumeItem(player))player.heal(oldHeal);return stack;}
}
