package com.legacybridge.bridge;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.minecraft.core.block.Block;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.item.Item;
import net.minecraft.core.item.ItemStack;

   
                                                 
  
                                                                            
                                                                         
                                                                            
                                                           
  
                                                                            
                                                                            
                                                                     
                                                                         
                                                                          
                                                                            
                                                                              
                                       
  
                                                                            
                                                                          
                                      
                                                                       
                                                                 
                                                                     
                                                                            
                           
                                                                          
                                                                         
   
public final class Legacy73ContentSync {

    private Legacy73ContentSync() {
    }

                                                          
    private static final Set<String> registeredNs = new HashSet<String>();
                                                                             
    private static final Set<String> appendedCreative = new HashSet<String>();
                                                 
    private static boolean tmbReloaded = false;

                                                                     
    public static synchronized void syncAll() {
        try {
            registerNamespaces();
            appendCreative();
            reloadTmb();
            sweepGhostItems();
        } catch (Throwable t) {
            com.legacybridge.Logger.warn("[bta73] content sync failed: " + t);
        }
    }

                                                                          
                                                                   
                                                                     
                                                                         
                                                          
                                                                 
                                                                
                                                                         
                                                                          
                       
    public static synchronized void sweepGhostItems() {
        try {
            java.lang.reflect.Field mapF = Item.class.getField("itemsMap");
            java.util.Map<?, ?> map = (java.util.Map<?, ?>) mapF.get(null);
            int swept = 0;
            java.util.Iterator<?> it = map.entrySet().iterator();
            while (it.hasNext()) {
                java.util.Map.Entry<?, ?> e = (java.util.Map.Entry<?, ?>) it.next();
                String key = String.valueOf(e.getKey());
                if (!key.startsWith("legacybridge:vanilla/") && !key.startsWith("legacybridge:item/hook/")) continue;
                it.remove();
                swept++;
            }
                                                              
            java.lang.reflect.Field listF = Item.class.getField("itemsList");
            Item[] list = (Item[]) listF.get(null);
            for (int i = 0; i < list.length; i++) {
                Item item = list[i];
                if (item == null) continue;
                String nsid = String.valueOf(item.namespaceID);
                if (!nsid.startsWith("legacybridge:vanilla/") && !nsid.startsWith("legacybridge:item/hook/")) continue;
                list[i] = null;
                swept++;
            }
            if (swept > 0) {
                com.legacybridge.Logger.info("[bta73] swept " + swept + " ghost item entr"
                                + (swept == 1 ? "y" : "ies") + " from the engine registry (/give, TMB)");
            }
        } catch (Throwable t) {
            com.legacybridge.Logger.warn("[bta73] ghost item sweep failed: " + t);
        }
    }

                                                                            
                                                                            
    public static synchronized void registerNamespaces() {
        try {
            Set<String> want = LegacyBTA73Bridge.active73Namespaces();
            if (want.isEmpty()) return;
            Class<?> regCls = Class.forName("net.minecraft.core.data.registry.Registries");
            Object reg = regCls.getField("NAMESPACES").get(null);
            Method isRegistered = null;
            try {
                isRegistered = reg.getClass().getMethod("isRegistered", String.class);
            } catch (Throwable ignored) {
            }
            for (String ns : want) {
                if (registeredNs.contains(ns)) continue;
                boolean has = false;
                if (isRegistered != null) {
                    try {
                        has = (Boolean) isRegistered.invoke(reg, ns);
                    } catch (Throwable ignored) {
                    }
                } else {
                    for (Object o : (Iterable<?>) reg) {
                        if (String.valueOf(o).equals(ns)) { has = true; break; }
                    }
                }
                if (!has) {
                    try {
                        reg.getClass().getMethod("register", String.class, Object.class)
                                        .invoke(reg, ns, ns);
                        com.legacybridge.Logger.info("[bta73] namespace '" + ns
                                        + "' registered (lang/sound/texture load armed)");
                    } catch (Throwable t) {
                        com.legacybridge.Logger.warn("[bta73] namespace register failed for '"
                                        + ns + "': " + t);
                        continue;
                    }
                }
                registeredNs.add(ns);
            }
        } catch (Throwable t) {
            com.legacybridge.Logger.warn("[bta73] namespace registration pass failed: " + t);
        }
    }

                                                                             
    @SuppressWarnings("unchecked")
    private static void appendCreative() {
        try {
            Set<String> want = LegacyBTA73Bridge.active73Namespaces();
            if (want.isEmpty()) return;
            Class<?> mic = Class.forName("net.minecraft.core.player.inventory.menu.MenuInventoryCreative");
            List<ItemStack> cc = (List<ItemStack>) mic.getField("creativeContents").get(null);
            Object notInCreativeTag = null;
            try {
                notInCreativeTag = Class.forName("net.minecraft.core.item.tag.ItemTags")
                                .getField("NOT_IN_CREATIVE_MENU").get(null);
            } catch (Throwable ignored) {
            }
            int addedBlocks = 0, addedItems = 0;
            for (int id = 0; id < Blocks.blocksList.length; id++) {
                Block b = Blocks.blocksList[id];
                if (b == null) continue;
                String ns;
                try {
                    ns = b.namespaceId().namespace();
                } catch (Throwable t) {
                    continue;
                }
                if (!want.contains(ns)) continue;
                if (hasBlockTag(b, "NOT_IN_CREATIVE_MENU")) continue;
                String key = id + "|0";
                if (appendedCreative.add(key)) {
                    try {
                        cc.add(new ItemStack(b));
                        addedBlocks++;
                    } catch (Throwable t) {
                        com.legacybridge.Logger.warn("[bta73] creative append block " + id + " failed: " + t);
                    }
                }
            }
            Item[] items;
            try {
                Field f = Item.class.getField("itemsList");
                items = (Item[]) f.get(null);
            } catch (Throwable t) {
                items = null;
            }
            if (items != null) {
                for (int id = 0; id < items.length; id++) {
                    Item it = items[id];
                    if (it == null) continue;
                    String ns;
                    try {
                        ns = ((net.minecraft.core.util.collection.NamespaceID)
                                        it.getClass().getField("namespaceID").get(it)).namespace();
                    } catch (Throwable t) {
                        continue;
                    }
                    if (!want.contains(ns)) continue;
                    if (notInCreativeTag != null) {
                        try {
                            Method hasTag = it.getClass().getMethod("hasTag",
                                            Class.forName("net.minecraft.core.data.tag.Tag"));
                            if ((Boolean) hasTag.invoke(it, notInCreativeTag)) continue;
                        } catch (Throwable ignored) {
                        }
                    }
                    String key = id + "|0";
                    if (appendedCreative.add(key)) {
                        try {
                            cc.add(new ItemStack(it));
                            addedItems++;
                        } catch (Throwable t) {
                            com.legacybridge.Logger.warn("[bta73] creative append item " + id + " failed: " + t);
                        }
                    }
                }
            }
            if (addedBlocks + addedItems > 0) {
                com.legacybridge.Logger.info("[bta73] creative menu: appended " + addedBlocks
                                + " block(s) + " + addedItems + " item(s) from 7.3x mods (total "
                                + cc.size() + ")");
            }
        } catch (Throwable t) {
            com.legacybridge.Logger.warn("[bta73] creative append failed: " + t);
        }
    }

    private static boolean hasBlockTag(Block b, String tag) {
        try {
            Object tagObj = Class.forName("net.minecraft.core.block.tag.BlockTags")
                            .getField(tag).get(null);
            Method m = b.getClass().getMethod("hasTag", Class.forName("net.minecraft.core.data.tag.Tag"));
            return (Boolean) m.invoke(b, tagObj);
        } catch (Throwable t) {
            return false;
        }
    }

                                                                           
                                                        
    private static void reloadTmb() {
        if (tmbReloaded) return;
        tmbReloaded = true;
        try {
            Class<?> tmb = Class.forName("turing.tmb.TMB", false,
                            Thread.currentThread().getContextClassLoader());
            Method reload = tmb.getMethod("reloadTMB");
            reload.invoke(null);
            com.legacybridge.Logger.info("[bta73] TMB ingredient index reloaded with 7.3x content");
        } catch (ClassNotFoundException ignored) {
                                
        } catch (Throwable t) {
            com.legacybridge.Logger.warn("[bta73] TMB reload failed: " + t);
        }
    }
}
