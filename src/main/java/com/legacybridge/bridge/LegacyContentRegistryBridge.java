package com.legacybridge.bridge;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.core.block.Block;
import net.minecraft.core.block.BlockLogic;
import net.minecraft.core.block.BlockLogicSupplier;
import net.minecraft.core.block.Blocks;

   
                                                                        
                                                                           
                                                                            
  
                                                                           
                                                                           
                                                                           
                                                                             
                                                                       
                                                                        
                                                                      
   
public final class LegacyContentRegistryBridge {

        private static String key(String ownerId, int legacyId) {
                return (ownerId == null ? "?" : ownerId) + "#" + legacyId;
        }

                                                                           
        private static String ownerId() {
                try {
                    com.legacybridge.LegacyModContainer c = com.legacybridge.BridgeRuntime.owner(null);
                    return c == null ? null : c.id;
                } catch (Throwable t) {
                    return null;
                }
        }

        private static final Map<String, Integer> ITEM_SLOTS = new HashMap<String, Integer>();
        private static final Map<String, Integer> BLOCK_IDS = new HashMap<String, Integer>();
        private static final Map<Integer, Block> BLOCK_WRAPPERS = new HashMap<Integer, Block>();
        private static final Map<Integer, BlockLogic> PENDING_LOGIC = new HashMap<Integer, BlockLogic>();

        private LegacyContentRegistryBridge() {}

                                                  
        public static synchronized int allocItemSlot(int legacyId) {
                                                                          
                int normalized = legacyId < 0 ? legacyId + 256 : legacyId;
                String owner = ownerId();
                String k = key(owner, normalized);
                Integer s = ITEM_SLOTS.get(k);
                if (s == null) {
                        s = com.legacybridge.LegacyIdMap.allocItem(owner, normalized);
                        ITEM_SLOTS.put(k, s);
                }
                                                                              
                                                                               
                                                                             
                                                                             
                                                                              
                                                                  
                int verified = com.legacybridge.LegacyIdMap.verifyItemSlotFree(s.intValue());
                if (verified != s.intValue()) {
                        ITEM_SLOTS.put(k, Integer.valueOf(verified));
                }
                return verified;
        }


                                                                              
        private static int nextVanillaSlot = 30000;

                                                                       
        public static synchronized int nextVanillaItemSlot() {
                return nextVanillaSlot++;
        }

        public static String genItemKey(int legacyId, int slot) {
                if (legacyId < 0) legacyId += 256;                              
                String owner = ownerId();
                return "legacybridge.hook.item." + (owner == null ? "" : owner + ".") + legacyId + "." + slot;
        }

        public static String genItemNsid(int legacyId, int slot) {
                if (legacyId < 0) legacyId += 256;                              
                String owner = ownerId();
                return "legacybridge:item/hook/" + (owner == null ? "" : owner + "/") + legacyId + "/" + slot;
        }

                                                   
        public static synchronized int allocBlockId(int legacyId) {
                String owner = ownerId();
                String k = key(owner, legacyId);
                Integer id = BLOCK_IDS.get(k);
                if (id == null) {
                        id = com.legacybridge.LegacyIdMap.allocBlock(owner, legacyId);
                        BLOCK_IDS.put(k, id);
                }
                return id;
        }

        public static String genBlockKey(int legacyId) {
                String owner = ownerId();
                return "legacybridge.hook.block." + (owner == null ? "" : owner + ".") + legacyId;
        }

        public static String genBlockNsid(int legacyId) {
                String owner = ownerId();
                return "legacybridge:block/hook/" + (owner == null ? "" : owner + "/") + legacyId;
        }

                                                                                                 
        public static Block createBlockWrapper(final int legacyId) {
                final int id = allocBlockId(legacyId);
                Block existing = BLOCK_WRAPPERS.get(id);
                if (existing != null) return existing;
                Block wrapper = Blocks.register(genBlockKey(legacyId), genBlockNsid(legacyId), id, new BlockLogicSupplier() {
                        @Override
                        public BlockLogic get(net.minecraft.core.block.Block block) {
                                return PENDING_LOGIC.remove(id);
                        }
                });
                BLOCK_WRAPPERS.put(id, wrapper);
                return wrapper;
        }

        public static void setPendingLogic(int legacyId, BlockLogic logic) {
                PENDING_LOGIC.put(allocBlockId(legacyId), logic);
        }

        public static Block blockWrapperOf(int legacyId) {
                return BLOCK_WRAPPERS.get(allocBlockId(legacyId));
        }
}
