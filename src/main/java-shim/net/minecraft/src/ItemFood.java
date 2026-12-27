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
        if(com.legacybridge.FutureItemUse.isFutureItem(this)){
            if(!player.getGamemode().hasInvulnerablePlayer()&&(alwaysEdible||player.getHealth()<player.getMaxHealth()))
                com.legacybridge.FutureItemUse.start(player,stack,getMaxItemUseDuration(stack));
            return stack;
        }
        return onFoodEaten(stack,world,player);
    }

    @Override public int getMaxItemUseDuration(ItemStack stack) { return 32; }
    @Override public ItemStack onFoodEaten(ItemStack stack, net.minecraft.core.world.World world, net.minecraft.core.entity.player.Player player) {
        if(stack!=null&&com.legacybridge.LegacyStackablesCompat.blockedFood(stack.toCore()))return stack;
        if (stack != null && stack.stackSize > 0) {
            --stack.stackSize;
            player.heal(this.healAmount);
            com.legacybridge.LegacyXieCompat.feed(this.healAmount,this);
            if(!world.isClientSide && ll$foodPotionId>0 && world.rand.nextFloat()<ll$foodPotionChance)
                com.legacybridge.FuturePotions.add(player,new PotionEffect(ll$foodPotionId,ll$foodPotionSeconds*20,ll$foodPotionAmplifier));
        }
        return stack;
    }

    public boolean getIsWolfsFavoriteMeat() { return this.wolfMeat; }

    public int getHealAmount() {
		return this.healAmount;
	}

    private float saturation = 0.6F;
    private boolean alwaysEdible;
    public ItemFood(int id, int heal, float saturation, boolean meat) {
        this(id,heal,meat);
        this.saturation=saturation;
        setMaxStackSize(64);
    }
    public float getSaturationModifier() { return saturation; }
    public ItemFood setAlwaysEdible() { alwaysEdible=true; return this; }
    public boolean isAlwaysEdible() { return alwaysEdible; }
    private int ll$foodPotionId,ll$foodPotionSeconds,ll$foodPotionAmplifier;
    private float ll$foodPotionChance;
    public ItemFood setPotionEffect(int id,int seconds,int amplifier,float chance) {
        ll$foodPotionId=id;ll$foodPotionSeconds=seconds;ll$foodPotionAmplifier=amplifier;ll$foodPotionChance=chance;
        return this;
    }
}
