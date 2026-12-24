package net.minecraft.src;

                                                 
public class ItemFood extends Item {
	protected final int healAmount;
	protected final boolean wolfMeat;

	public ItemFood(int legacyId, int heal, boolean wolfMeat) {
		super(legacyId);
		this.healAmount = heal;
		this.wolfMeat = wolfMeat;
		this.maxStackSize = 1;
		try { super.setMaxStackSize(1); } catch (Throwable ignored) {}
	}

	public ItemFood(int legacyId, int heal, boolean wolfMeat, int eatTicks) {
		this(legacyId, heal, wolfMeat);
	}

	                                                                
    @Override public ItemStack onItemRightClick(ItemStack stack, net.minecraft.core.world.World world, net.minecraft.core.entity.player.Player player) {
        if(stack!=null&&com.legacybridge.LegacyStackablesCompat.blockedFood(stack.toCore()))return stack;
        if (stack != null && stack.stackSize > 0) {
            --stack.stackSize;
            player.heal(this.healAmount);
            com.legacybridge.LegacyXieCompat.feed(this.healAmount,this);
        }
        return stack;
    }

    public boolean getIsWolfsFavoriteMeat() { return this.wolfMeat; }

    public int getHealAmount() {
		return this.healAmount;
	}
}
