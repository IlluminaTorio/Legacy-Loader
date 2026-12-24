package net.minecraft.src;

                                     
public final class EnumArmorMaterial {
        public static final EnumArmorMaterial CLOTH = new EnumArmorMaterial(5, new int[]{1, 3, 2, 1}, 15);
        public static final EnumArmorMaterial CHAIN = new EnumArmorMaterial(15, new int[]{2, 5, 4, 2}, 0);
        public static final EnumArmorMaterial IRON = new EnumArmorMaterial(15, new int[]{2, 6, 5, 2}, 9);
        public static final EnumArmorMaterial DIAMOND = new EnumArmorMaterial(33, new int[]{3, 8, 6, 3}, 10);
        public static final EnumArmorMaterial GOLD = new EnumArmorMaterial(7, new int[]{2, 5, 3, 1}, 22);

        public final int durability;
        public final int[] damageReduceAmountArray;
        public final int enchantability;

        private EnumArmorMaterial(int durability, int[] reduce, int enchantability) {
                this.durability = durability;
                this.damageReduceAmountArray = reduce;
                this.enchantability = enchantability;
        }

        public int getDurability() { return durability; }

        public int getDamageReduceAmount(int slot) {
                return slot >= 0 && slot < damageReduceAmountArray.length ? damageReduceAmountArray[slot] : 0;
        }

        public int getEnchantability() { return enchantability; }

                                                                                     
        public net.minecraft.core.item.material.ArmorMaterial bta() {
                if (this.durability >= 33) return net.minecraft.core.item.material.ArmorMaterial.DIAMOND;
                if (this.durability >= 15) return net.minecraft.core.item.material.ArmorMaterial.IRON;
                if (this.durability >= 7) return net.minecraft.core.item.material.ArmorMaterial.GOLD != null
                        ? net.minecraft.core.item.material.ArmorMaterial.GOLD
                        : net.minecraft.core.item.material.ArmorMaterial.LEATHER;
                return net.minecraft.core.item.material.ArmorMaterial.LEATHER;
        }
}
