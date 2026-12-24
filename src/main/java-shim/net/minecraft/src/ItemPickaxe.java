package net.minecraft.src;

                                                                             
public class ItemPickaxe extends ItemTool {
        public ItemPickaxe(int legacyId, EnumToolMaterial material) {
                super(legacyId, 2, material, new Block[0]);
        }

        @Override
        public boolean canHarvestBlock(Block block) {
                if(block!=null){
                        net.minecraft.core.block.Block<?> handle=block.vanillaStatic?(net.minecraft.core.block.Block<?>)com.legacybridge.VanillaBlocks.byLegacyId(block.legacyId):block.handle();
                        if(handle!=null){
                                int level=net.minecraft.core.item.tool.ItemToolPickaxe.miningLevels.getOrDefault(handle,-1);
                                if(level>=0)return material!=null&&material.getHarvestLevel()>=level;
                        }
                }
                if (hasMineableTag(block, "MINEABLE_BY_PICKAXE")) return true;
                                                                                         
                                                                                            
                try {
                        Material m = block == null ? null : block.blockMaterial;
                        if (m == Material.rock || m == Material.iron) {
                                return material != null && material.getHarvestLevel() >= 1;
                        }
                } catch (Throwable ignored) {
                }
                return false;
        }

                                                                               
                                                                               
                                                                               
                                                                  
        @Override
        public float getStrVsBlock(ItemStack stack, Block block) {
                if (isFastFor(block, "MINEABLE_BY_PICKAXE")) {
                        return this.efficiencyOnProperMaterialField;
                }
                return super.getStrVsBlock(stack, block);
        }

        static boolean hasMineableTag(Block block, String tagName) {
                try {
                        Object handle = com.legacybridge.LegacyIdMap.blockHandleById(block == null ? 0 : block.legacyId);
                        if (!(handle instanceof net.minecraft.core.block.Block)) {
                                                                                  
                                                                                 
                                                                              
                                                                             
                                handle = com.legacybridge.VanillaBlocks.byLegacyId(
                                                block == null ? 0 : block.legacyId);
                        }
                        if (handle instanceof net.minecraft.core.block.Block) {
                                java.lang.reflect.Field f = net.minecraft.core.block.tag.BlockTags.class.getField(tagName);
                                Object tag = f.get(null);
                                if (tag instanceof net.minecraft.core.data.tag.Tag) {
                                        return ((net.minecraft.core.block.Block) handle).hasTag((net.minecraft.core.data.tag.Tag) tag);
                                }
                        }
                } catch (Throwable ignored) {
                }
                return false;
        }

                                                                           
                                                                                
                                                                                
                                               
        static boolean isFastFor(Block block, String tagName) {
                if (block == null) return false;
                                
                if (hasMineableTag(block, tagName)) return true;
                                                                                   
                try {
                        Material m = block.blockMaterial;
                        if (m != null) {
                                if ("MINEABLE_BY_PICKAXE".equals(tagName)) {
                                        return m == Material.rock || m == Material.iron;
                                }
                                if ("MINEABLE_BY_AXE".equals(tagName)) {
                                        return m == Material.wood;
                                }
                                if ("MINEABLE_BY_SHOVEL".equals(tagName)) {
                                        return m == Material.grass || m == Material.ground || m == Material.sand
                                                        || m == Material.snowLayer || m == Material.builtSnow
                                                        || m == Material.clay;
                                }
                        }
                } catch (Throwable ignored) {
                }
                return false;
        }
}
