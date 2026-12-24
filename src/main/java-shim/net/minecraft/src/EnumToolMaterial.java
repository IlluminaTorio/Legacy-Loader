package net.minecraft.src;

public final class EnumToolMaterial {
                                                         
                                                                                              
        public static final EnumToolMaterial WOOD = new EnumToolMaterial("WOOD", 0, 0, 59, 2.0F, 0, 15);
        public static final EnumToolMaterial STONE = new EnumToolMaterial("STONE", 1, 1, 131, 4.0F, 1, 5);
        public static final EnumToolMaterial IRON = new EnumToolMaterial("IRON", 2, 2, 250, 6.0F, 2, 14);
        public static final EnumToolMaterial EMERALD = new EnumToolMaterial("EMERALD", 3, 3, 1561, 8.0F, 3, 10);
        public static final EnumToolMaterial GOLD = new EnumToolMaterial("GOLD", 4, 0, 32, 12.0F, 0, 22);
        public int harvestLevel;
        public int maxUses;
        public float efficiencyOnProperMaterial;
        public int damageVsEntity;
        public int enchantability;

        private final String name;
        private final int ordinal;
        private static final java.util.concurrent.ConcurrentMap<String, EnumToolMaterial> CUSTOM =
                new java.util.concurrent.ConcurrentHashMap<>();

        public EnumToolMaterial(String name, int ordinal, int level, int uses, float speed, int damage) {
                this(name, ordinal, level, uses, speed, damage, 0);
        }

        private EnumToolMaterial(String name, int ordinal, int level, int maxUses, float efficiency, int damage, int enchantability) {
                this.name = name;
                this.ordinal = ordinal;
                this.harvestLevel = level;
                this.maxUses = maxUses;
                this.efficiencyOnProperMaterial = efficiency;
                this.damageVsEntity = damage;
                this.enchantability = enchantability;
        }

        public String name() { return name; }
        public int ordinal() { return ordinal; }
        @Override public String toString() { return name; }

        public static EnumToolMaterial fromLegacyDefinition(String spec) {
                return CUSTOM.computeIfAbsent(spec, key -> {
                        String[] p = key.split(":", -1);
                        int ordinal=Integer.parseInt(p[1]),level=Integer.parseInt(p[2]),uses=Integer.parseInt(p[3]),damage=Integer.parseInt(p[5]);float speed=Float.parseFloat(p[4]);
                        EnumToolMaterial stock=stockNamed(p[0]);
                        if(stock!=null&&stock.ordinal==ordinal&&stock.harvestLevel==level&&stock.maxUses==uses
                                &&Float.compare(stock.efficiencyOnProperMaterial,speed)==0&&stock.damageVsEntity==damage)return stock;
                        return new EnumToolMaterial(p[0],ordinal,level,uses,speed,damage);
                });
        }

        private static EnumToolMaterial stockNamed(String name){
                return switch(name){case "WOOD"->WOOD;case "STONE"->STONE;case "IRON"->IRON;case "EMERALD","DIAMOND"->EMERALD;case "GOLD"->GOLD;default->null;};
        }

        public static EnumToolMaterial[] values() {
                return new EnumToolMaterial[]{WOOD, STONE, IRON, EMERALD, GOLD};
        }

        public static EnumToolMaterial[] values(String table) {
                EnumToolMaterial[] values = values();
                if (table.isEmpty()) return values;
                String[] rows = table.split(";");
                for (String row : rows) {
                        EnumToolMaterial material = fromLegacyDefinition(row);
                        EnumToolMaterial stock=stockNamed(material.name);
                        int index=stock==null?material.ordinal:stock.ordinal;
                        if (stock==null&&index<5) continue;
                        if (index >= values.length) values = java.util.Arrays.copyOf(values, index + 1);
                        values[index] = material;
                }
                return values;
        }

        public static EnumToolMaterial valueOf(String name) { return valueOf(name, ""); }

        public static EnumToolMaterial valueOf(String name, String table) {
                if(!table.isEmpty())for(String row:table.split(";")){
                        EnumToolMaterial material=fromLegacyDefinition(row);
                        if(material.name.equals(name)||stockNamed(material.name)!=null&&stockNamed(material.name)==stockNamed(name))return material;
                }
                for (EnumToolMaterial material : values(table))
                        if (material != null && material.name.equals(name)) return material;
                throw new IllegalArgumentException("Unknown tool material " + name);
        }

                                                                      
        public net.minecraft.core.item.material.ToolMaterial bta() {
                switch (this.harvestLevel) {
                        case 1: return net.minecraft.core.item.material.ToolMaterial.stone;
                        case 2: return net.minecraft.core.item.material.ToolMaterial.iron;
                        case 3: return net.minecraft.core.item.material.ToolMaterial.diamond;
                        default: return net.minecraft.core.item.material.ToolMaterial.wood;
                }
        }

                                                                    
        public int getHarvestLevel() { return harvestLevel; }
        public int getMaxUses() { return maxUses; }
        public float getEfficiencyOnProperMaterial() { return efficiencyOnProperMaterial; }
        public int getDamageVsEntity() { return damageVsEntity; }
        public int getEnchantability() { return enchantability; }

                                                                 
    public static final EnumToolMaterial DIAMOND = EMERALD;
}
