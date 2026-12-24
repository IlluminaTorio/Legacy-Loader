package forge;

public interface ISpecialArmor {
	ArmorProperties getProperties(net.minecraft.core.entity.player.Player player,
		net.minecraft.src.ItemStack armor, Object source, double damage, int slot);

	int getArmorDisplay(net.minecraft.core.entity.player.Player player,
		net.minecraft.src.ItemStack armor, int slot);

	void damageArmor(net.minecraft.core.entity.player.Player player,
		net.minecraft.src.ItemStack armor, Object source, int damage, int slot);
}
