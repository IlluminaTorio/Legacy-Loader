package net.minecraft.src;

                                                
public class ItemAxe extends ItemTool {

                                                                               
                                                                                
                                                                              
                                                                 
        public static Block[] blocksEffectiveAgainst = new Block[]{
                        Block.planks, Block.bookShelf, Block.wood, Block.chest,
                        Block.stairDouble, Block.stairSingle, Block.pumpkin,
                        Block.pumpkinLantern, Block.fence, Block.ladder,
                        Block.doorWood, Block.jukebox
        };

        public ItemAxe(int legacyId, EnumToolMaterial material) {
                super(legacyId, 3, material, blocksEffectiveAgainst);
        }

        @Override
        public boolean canHarvestBlock(Block block) {
                if (ItemPickaxe.hasMineableTag(block, "MINEABLE_BY_AXE")) return true;
                                                                                   
                try {
                        Material m = block == null ? null : block.blockMaterial;
                        if (m == Material.wood) return true;
                } catch (Throwable ignored) {
                }
                return false;
        }

                                                                            
        @Override
        public float getStrVsBlock(ItemStack stack, Block block) {
                if (ItemPickaxe.isFastFor(block, "MINEABLE_BY_AXE")) {
                        return this.efficiencyOnProperMaterialField;
                }
                return super.getStrVsBlock(stack, block);
        }
}
