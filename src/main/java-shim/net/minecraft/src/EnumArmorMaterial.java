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

        public int getDurability(int slot) {
            return durability * switch (slot) { case 0 -> 11; case 1 -> 16; case 2 -> 15; case 3 -> 13; default -> 0; };
        }
        private static final java.util.Map<String,EnumArmorMaterial> EXTRA=new java.util.LinkedHashMap<>();
        public static synchronized EnumArmorMaterial ll$add(String name,int durability,int[] reduce,int enchantability){
            if(name==null || reduce==null || reduce.length!=4) throw new IllegalArgumentException("Invalid armor material");
            return EXTRA.computeIfAbsent(name,k->new EnumArmorMaterial(durability,reduce.clone(),enchantability));
        }
        public static synchronized EnumArmorMaterial[] values() {
            var out=new java.util.ArrayList<>(java.util.List.of(CLOTH,CHAIN,IRON,GOLD,DIAMOND));
            out.addAll(EXTRA.values());return out.toArray(EnumArmorMaterial[]::new);
        }
        public int ordinal() { return java.util.Arrays.asList(values()).indexOf(this); }
        public String name() {
            int id=ordinal();
            return id<5?java.util.List.of("CLOTH","CHAIN","IRON","GOLD","DIAMOND").get(id):new java.util.ArrayList<>(EXTRA.keySet()).get(id-5);
        }
        public static EnumArmorMaterial valueOf(String name) {
            return switch(name) {
                case "CLOTH" -> CLOTH;
                case "CHAIN" -> CHAIN;
                case "IRON" -> IRON;
                case "GOLD" -> GOLD;
                case "DIAMOND" -> DIAMOND;
                default -> { if(EXTRA.containsKey(name))yield EXTRA.get(name);throw new IllegalArgumentException(name); }
            };
        }
}
