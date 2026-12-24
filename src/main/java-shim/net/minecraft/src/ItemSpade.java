package net.minecraft.src;

                                                  
public class ItemSpade extends ItemTool {
        public ItemSpade(int legacyId, EnumToolMaterial material) {
                super(legacyId, 1, material, new Block[0]);
        }

        @Override
        public boolean canHarvestBlock(Block block) {
                if (ItemPickaxe.hasMineableTag(block, "MINEABLE_BY_SHOVEL")) return true;
                                                                                       
                try {
                        Material m = block == null ? null : block.blockMaterial;
                        if (m == Material.grass || m == Material.ground || m == Material.sand
                                        || m == Material.snowLayer || m == Material.builtSnow
                                        || m == Material.clay) {
                                        return true;
                        }
                } catch (Throwable ignored) {
                }
                return false;
        }

                                                                   
        @Override
        public float getStrVsBlock(ItemStack stack, Block block) {
                if (ItemPickaxe.isFastFor(block, "MINEABLE_BY_SHOVEL")) {
                        return this.efficiencyOnProperMaterialField;
                }
                return super.getStrVsBlock(stack, block);
        }
}
