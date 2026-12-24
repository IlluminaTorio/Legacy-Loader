package net.minecraft.src;

import com.legacybridge.LegacyCompat;
import com.legacybridge.LegacyIdMap;
import com.legacybridge.bridge.LegacyContentRegistryBridge;

import net.minecraft.core.block.material.Materials;
import net.minecraft.core.block.tag.BlockTags;
import net.minecraft.core.data.tag.Tag;
import net.minecraft.core.util.helper.Side;

   
                                                                            
                                                                          
                                                                        
                                                                            
                                                                              
                 
   
public class ItemTool extends Item {
                                                                            
                                                                                
                                                                               
                                                                      
        public Block[] blocksEffective;
        protected final EnumToolMaterial material;
        protected int maxUses;
        public int damageVsEntity;
        protected float efficiencyOnProperMaterialField = 1.0F;

                                                                                       
        protected net.minecraft.core.item.ItemStack lastBtaStack;
        protected net.minecraft.core.block.Block lastBtaBlock;

                                                                             
                                                                            
                                                                             
                                                                              
                                                                           
                                                               
        private static final int CAT_PICKAXE = 1;
        private static final int CAT_AXE = 2;
        private static final int CAT_SHOVEL = 4;
        private int toolCategories = -1;

        public ItemTool(int legacyId, int baseDamage, EnumToolMaterial material, Block[] blocksEffective) {
                super(legacyId);
                this.material = material;
                this.blocksEffective = blocksEffective == null ? new Block[0] : blocksEffective;
                                                                          
                                                                     
                this.maxUses = material == null ? 0 : material.getMaxUses();
                this.damageVsEntity = baseDamage + (material == null ? 0 : material.getDamageVsEntity());
                super.setMaxStackSize(1);
                if (material != null) this.efficiencyOnProperMaterialField = material.efficiencyOnProperMaterial;
                super.setMaxDamage(maxUses);
        }

        private static String keyUnused(int legacyId) {
                return LegacyContentRegistryBridge.genItemKey(legacyId, LegacyContentRegistryBridge.allocItemSlot(legacyId));
        }

                                                                                    

        public EnumToolMaterial getToolMaterial() {
                return this.material;
        }

                                                                                    

                                                                                   
        private int inferCategories() {
                if (this.toolCategories >= 0) return this.toolCategories;
                int cats = 0;
                if (this.blocksEffective != null) {
                        for (Block b : this.blocksEffective) {
                                if (b == null || b.blockMaterial == null) continue;
                                Material mat = b.blockMaterial;
                                if (mat instanceof Material) {
                                        net.minecraft.core.block.material.Material core = mat.coreMaterial();
                                        if (core == Materials.STONE || core == Materials.METAL) {
                                                cats |= CAT_PICKAXE;
                                        } else if (core == Materials.WOOD) {
                                                cats |= CAT_AXE;
                                        } else if (core == Materials.DIRT || core == Materials.SAND
                                                        || core == Materials.GRASS || core == Materials.SNOW
                                                        || core == Materials.CLAY) {
                                                cats |= CAT_SHOVEL;
                                        }
                                }
                                if (mat == Material.rock || mat == Material.iron) cats |= CAT_PICKAXE;
                                if (mat == Material.wood) cats |= CAT_AXE;
                                if (mat == Material.grass || mat == Material.ground || mat == Material.sand
                                                || mat == Material.snowLayer || mat == Material.clay) {
                                        cats |= CAT_SHOVEL;
                                }
                        }
                }
                this.toolCategories = cats;
                return cats;
        }

                                                                                 
        private static boolean coreBlockHasTag(net.minecraft.core.block.Block block, String tagField) {
                try {
                        java.lang.reflect.Field f = BlockTags.class.getField(tagField);
                        Object tag = f.get(null);
                        if (tag instanceof Tag) {
                                return block.hasTag((Tag) tag);
                        }
                } catch (Throwable ignored) {
                }
                return false;
        }

                                                                        
                                                                             
                                             
        private boolean isCategoryFast(net.minecraft.core.block.Block block) {
                if (block == null) return false;
                int cats = inferCategories();
                if (cats == 0) return false;
                if ((cats & CAT_PICKAXE) != 0 && coreBlockHasTag(block, "MINEABLE_BY_PICKAXE")) return true;
                if ((cats & CAT_AXE) != 0 && coreBlockHasTag(block, "MINEABLE_BY_AXE")) return true;
                if ((cats & CAT_SHOVEL) != 0 && coreBlockHasTag(block, "MINEABLE_BY_SHOVEL")) return true;
                try {
                        net.minecraft.core.block.material.Material core = block.getMaterial();
                        if (core != null) {
                                if ((cats & CAT_PICKAXE) != 0
                                                && (core == Materials.STONE || core == Materials.METAL)) return true;
                                if ((cats & CAT_AXE) != 0 && core == Materials.WOOD) return true;
                                if ((cats & CAT_SHOVEL) != 0
                                                && (core == Materials.DIRT || core == Materials.SAND
                                                                || core == Materials.GRASS
                                                                || core == Materials.SNOW
                                                                || core == Materials.CLAY)) return true;
                        }
                } catch (Throwable ignored) {
                }
                return false;
        }

        public Item setMaxDamage(int damage) {
                super.setMaxDamage(damage);
                return this;
        }

        public Item setEfficiencyOnProperMaterial(float efficiency) {
                this.efficiencyOnProperMaterialField = efficiency;
                return this;
        }

                                                                                    

        @Override
        public float getStrVsBlock(net.minecraft.core.item.ItemStack stack, net.minecraft.core.block.Block block) {
                this.lastBtaStack = stack;
                this.lastBtaBlock = block;
                float legacy = getStrVsBlock(LegacyCompat.stackOf(stack), Block.shimOf(block));
                if (legacy >= 0.0F && legacy != 1.0F) return legacy;
                                                                               
                if (this.blocksEffective != null) {
                        for (Block b : this.blocksEffective) {
                                if (b != null && block != null && b.legacyId == com.legacybridge.LegacyIdMap.legacyBlockId(block)) {
                                        return this.efficiencyOnProperMaterialField;
                                }
                        }
                }
                                                                                
                                                                                 
                if (block != null && isCategoryFast(block)) {
                        return this.efficiencyOnProperMaterialField;
                }
                return 1.0F;
        }

                                                                      
        public float getStrVsBlock(ItemStack stack, Block block) {
                                                                          
                                                                           
                                                                            
                if(block!=null&&blocksEffective!=null)for(Block effective:blocksEffective)
                        if(effective!=null&&(effective==block||effective.handle()==block.handle()))return efficiencyOnProperMaterialField;
                return 1f;
        }

                                                                           
                                                                           
                                                                              
                                                                      
                                                                              
                                             
        public boolean onBlockDestroyed(ItemStack stack, int x, int y, int z, int side,
                        net.minecraft.core.entity.Mob mob) {
                stack.damageItem(1, mob);
                return true;
        }

           
                                                                               
                                                                            
                                                                             
                                                                              
                                                           
           
        @Override
        public boolean onBlockDestroyed(net.minecraft.core.item.ItemStack stack,
                        net.minecraft.core.world.World world, net.minecraft.core.entity.Mob mob,
                        net.minecraft.core.block.Block block, net.minecraft.core.world.pos.TilePosc pos,
                        net.minecraft.core.util.helper.Side side) {
                try {
                        net.minecraft.src.ItemStack view = LegacyCompat.stackOf(stack);
                        boolean r = onBlockDestroyed(view, pos.x(), pos.y(), pos.z(), legacySide(side), mob);
                                                                        
                                                                                
                                                                                
                        LegacyCompat.syncBack(view);
                        return r;
                } catch (Throwable t) {
                                                                                  
                        return true;
                }
        }

                                                                                       
        private static int legacySide(net.minecraft.core.util.helper.Side side) {
                if (side == null) return 0;
                String n = side.name();
                if ("BOTTOM".equals(n)) return 0;
                if ("TOP".equals(n)) return 1;
                if ("NORTH".equals(n)) return 2;
                if ("SOUTH".equals(n)) return 3;
                if ("WEST".equals(n)) return 4;
                if ("EAST".equals(n)) return 5;
                return side.ordinal();
        }

                                                                                
                                                                            
        public boolean hitEntity(ItemStack stack, net.minecraft.core.entity.Mob target,
                        net.minecraft.core.entity.Mob attacker) {
                stack.damageItem(2, attacker);
                return true;
        }

        @Override
        public boolean canHarvestBlock(net.minecraft.core.item.ItemStack stack, net.minecraft.core.entity.Mob mob,
                                       net.minecraft.core.block.Block block) {
                Block legacy=Block.shimOf(block);
                if (canHarvestBlock(legacy)) return true;
                                                                              
                                                                       
                                                                          
                                                                            
                                                                            
                if(legacy!=null&&"ItemSkyrootPickaxe".equals(getClass().getName())
                    &&"BlockIcestone".equals(legacy.getClass().getName())
                    &&com.legacybridge.BridgeRuntime.ownerOfClass("mod_Aether")!=null
                    &&LegacySapiToolBridge.canHarvest(this,legacy))return true;
                return super.canHarvestBlock(stack, mob, block);
        }

                                             
        public boolean canHarvestBlock(Block block) {
                return false;
        }

        @Override
        public int getDamageVsEntity(net.minecraft.core.item.ItemStack stack, net.minecraft.core.entity.Entity entity) {
                int legacy = getDamageVsEntity(entity);
                if (legacy > 0) return legacy;
                return super.getDamageVsEntity(stack, entity);
        }

                                                                           
        public int getDamageVsEntity(net.minecraft.core.entity.Entity entity) {
                return this.damageVsEntity;
        }

                                                                           
        public int getDamageVsEntity(ItemStack stack, net.minecraft.core.entity.Entity entity) {
                return getDamageVsEntity(entity);
        }
}
