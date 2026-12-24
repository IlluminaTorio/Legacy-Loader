package net.minecraft.src;

import com.legacybridge.LegacyCompat;

   
                                                                         
                                                                         
                                                                           
                                                                        
                                                       
  
                                                                             
                                                                              
                                                             
  
                                                                         
                                                                             
   
public class ItemBlock extends Item {
        public final int blockLegacyId;

                                                                   
        public ItemBlock(int blockIdMinus256) {
                super(blockIdMinus256);
                this.blockLegacyId = blockIdMinus256 + 256;
                                                                                   
                try {
                        Block b = blockLegacyId >= 0 && blockLegacyId < Block.blocksList.length
                                        ? Block.blocksList[blockLegacyId] : null;
                        if (b != null) {
                                this.iconIndex = b.getBlockTextureFromSide(2);
                                this.textureFile = b.textureFile;
                        }
                } catch (Throwable ignored) {
                }
                try {
                        super.setMaxStackSize(64);
                } catch (Throwable ignored) {
                }
        }

                                                           
        public ItemBlock(int legacyId, int blockId) {
                this(legacyId - 256);
        }

        public ItemBlock(int legacyId, Block block) {
                this(block == null ? legacyId - 256 : block.legacyId - 256);
        }

        public int getBlockID() {
                return this.blockLegacyId;
        }

        @Override
        public String getLanguageKey(net.minecraft.core.item.ItemStack stack) {
                String key = com.legacybridge.LegacyContentRegistry.blockItemNameKey(this, stack == null ? 0 : stack.getMetadata());
                return key == null ? super.getLanguageKey(stack) : key;
        }

                                                                                   
        public int getMetadata(int damage) {
                return damage;
        }

                                                                            
                                                                             
                                                                           
                                                                      
        public boolean onItemUse(ItemStack stack, net.minecraft.core.entity.player.Player player,
                                 net.minecraft.core.world.World world, int x, int y, int z, int side) {
                return placeLegacy(stack, player, world, x, y, z, side);
        }

                                                                                    
        public boolean onItemUse(ItemStack stack, net.minecraft.core.entity.player.Player player,
                                 net.minecraft.core.world.World world, int x, int y, int z, int side,
                                 float hx, float hy) {
                return onItemUse(stack, player, world, x, y, z, side);
        }

                                                                      
                                                                             
                                                                  
                                                                          
                                                                          
                                                                         
                                                                      
        protected boolean placeLegacy(ItemStack stack, net.minecraft.core.entity.player.Player player,
                                      net.minecraft.core.world.World world, int x, int y, int z, int side) {
                if (this.blockLegacyId <= 0 || stack == null || stack.stackSize <= 0) return false;
                                                                            
                                                                            
                Object originalHandle = com.legacybridge.LegacyContentRegistry.nativeBlockForOriginalItem(this);
                Object handle = originalHandle != null ? originalHandle
                                : com.legacybridge.LegacyIdMap.blockHandleById(this.blockLegacyId);
                if (!(handle instanceof net.minecraft.core.block.Block)) return false;
                try {
                        int px = x, py = y, pz = z;
                        net.minecraft.core.util.helper.Side s = net.minecraft.core.util.helper.Side.fromId(side);
                        if (s == net.minecraft.core.util.helper.Side.TOP) py += 1;
                        else if (s == net.minecraft.core.util.helper.Side.BOTTOM) py -= 1;
                        else if (s == net.minecraft.core.util.helper.Side.NORTH) pz -= 1;
                        else if (s == net.minecraft.core.util.helper.Side.SOUTH) pz += 1;
                        else if (s == net.minecraft.core.util.helper.Side.WEST) px -= 1;
                        else if (s == net.minecraft.core.util.helper.Side.EAST) px += 1;
                        int meta = stack.getItemDamage();
                                                                                   
                                                                             
                                                                                    
                        if (originalHandle != null) meta = getPlacedBlockMetadata(meta);
                        if (meta < 0 || meta > 15) return false;
                        net.minecraft.core.world.pos.TilePos pos =
                                        new net.minecraft.core.world.pos.TilePos(px, py, pz);
                        net.minecraft.core.block.Block selfBlock = (net.minecraft.core.block.Block) handle;
                                                                                                   
                        if (!net.minecraft.core.item.IPlaceable.canPlaceBlockDirectlyAtPosition(selfBlock, world, pos, s)) return false;
                                                                    
                        net.minecraft.core.block.Block pbloc = world.getBlockType(pos);
                        int pdata = world.getBlockData(pos);
                                                                               
                        if (!world.setBlockTypeDataRaw(pos, selfBlock, meta)) {
                                return false;
                        }
                        if (pbloc != selfBlock || pdata != meta) {
                                try {
                                        pbloc.onRemoved(world, pos, pdata);
                                } catch (Throwable ignored) {
                                }
                        }
                        com.legacybridge.bridge.LegacyBuildCraftCompat.realizePlacedEngine(world,pos,selfBlock);
                                                                 
                                                                      
                                                                                 
                                                                            
                                                                             
                                                                        
                                                                           
                                                                             
                        if (player == null) {
                                selfBlock.onPlacedOnSide(world, pos, s, 0.5, 0.5);
                                selfBlock.onPlacedByWorld(world, pos);
                        } else if (player instanceof net.minecraft.core.entity.Mob) {
                                if (Boolean.getBoolean("legacybridge.debug")) {
                                        com.legacybridge.Logger.info("[itemblock] hook onPlacedByMob: wrapper="
                                                        + selfBlock.getClass().getName()
                                                        + " logic=" + selfBlock.getClass().getMethod("getLogic")
                                                        .invoke(selfBlock).getClass().getName());
                                }
                                selfBlock.onPlacedByMob(world, pos, s,
                                                (net.minecraft.core.entity.Mob) player, 0.5, 0.5);
                        } else {
                                selfBlock.onPlacedByWorld(world, pos);
                        }
                        world.notifyBlockChange(pos, selfBlock);
                        if (Boolean.getBoolean("legacybridge.debug")) {
                                try {
                                        Object te = world.getTileEntity(pos);
                                        String fc = "?";
                                        if (te != null) {
                                                try {
                                                        fc = String.valueOf(te.getClass()
                                                                        .getMethod("getFacing").invoke(te));
                                                } catch (Throwable t) {
                                                        try {
                                                                fc = String.valueOf(te.getClass()
                                                                                .getField("facing").get(te));
                                                        } catch (Throwable ignored) {
                                                        }
                                                }
                                        }
                                        com.legacybridge.Logger.info("[itemblock] placeLegacy done " + pos
                                                        + " meta=" + meta + " te=" + (te == null ? "null"
                                                                        : te.getClass().getSimpleName())
                                                        + " facing=" + fc);
                                } catch (Throwable ignored) {
                                }
                        }
                        try {
                                world.playBlockSoundEffect(
                                                (net.minecraft.core.entity.Entity) (player instanceof net.minecraft.core.entity.Entity ? player : null),
                                                px + 0.5, py + 0.5, pz + 0.5, selfBlock,
                                                net.minecraft.core.enums.EnumBlockSoundEffectType.PLACE);
                        } catch (Throwable ignored) {
                        }
                                                                                              
                                                                                          
                        stack.stackSize--;
                        return true;
                } catch (Throwable t) {
                        com.legacybridge.Logger.warn("[itemblock] placeLegacy failed: " + t);
                        return false;
                }
        }
}
