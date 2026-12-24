package com.legacybridge;

import com.legacybridge.bridge.LegacyEntityBridge;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.enums.HumanArmorShape;
import net.minecraft.core.item.ItemStack;
import java.util.IdentityHashMap;
import java.util.Map;

   
                                                                         
                                                                        
                                                                           
                                                                       
   
public final class LegacyAlchemyArmorCompat {
    private static final String ORIGINAL_BASE = "2777f11ab850d105d8df6bab237368172ffbbbe5b44d351fa251479dddd408e8";
    private static final String ORIGINAL_MOD = "072d591e192cf9ea54f514b584601323b7e67699d17c94ced84f03a367a186f0";
    private enum Effect {
        FIRE_CHEST("fireChestplate"), WIND_HELMET("windHelmet"),
        WATER_HELMET("waterHelmet"), WATER_LEGGINGS("waterLeggings"),
        EARTH_BOOTS("earthBoots"), WIND_LEGGINGS("windLeggings"), FIRE_BOOTS("fireBoots");
        final String field;
        Effect(String field) { this.field = field; }
    }
    private static final Map<Class<?>, Map<Object, Effect>> resolved = new IdentityHashMap<>();
    private LegacyAlchemyArmorCompat() {}

    private static synchronized Map<Object,Effect> resolve(Class<?> armorClass) {
        Map<Object, Effect> cached = resolved.get(armorClass);
        if (cached != null) return cached;
        Map<Object, Effect> items = new IdentityHashMap<>();
        for (var c : LegacyModManager.loaded()) {
            if (!c.active() || !c.entryClasses.contains("mod_Alchemy")) continue;
            for (var mod : c.baseMods) {
                if (!mod.getClass().getName().equals("mod_Alchemy")
                        || mod.getClass().getClassLoader() != armorClass.getClassLoader()) continue;
                try (var zip = LegacyArchiveLayout.open(c.jar)) {
                    String prefix = c.classRoot == null ? "" : c.classRoot;
                    if (!hasHash(zip, prefix + "gs.class", ORIGINAL_BASE)
                            || !hasHash(zip, prefix + "mod_Alchemy.class", ORIGINAL_MOD)) continue;
                    for (Effect e : Effect.values()) {
                        Object item = mod.getClass().getField(e.field).get(null);
                        if (item == null || item.getClass() != armorClass) {
                            throw new IllegalStateException("unexpected elemental armor " + e.field);
                        }
                        items.put(item, e);
                    }
                    Logger.info("[Alchemy] resolved original Player elemental armor hooks");
                } catch (Exception | LinkageError e) {
                    items.clear();
                    Logger.warn("[Alchemy] original armor identity check failed: " + e);
                }
            }
        }
        resolved.put(armorClass, items);
        return items;
    }

    private static boolean hasHash(java.util.zip.ZipFile zip, String path, String hash) throws java.io.IOException {
        var entry = zip.getEntry(path);
        if (entry == null) return false;
        byte[] bytes = LegacyArchiveLayout.readClass(zip, entry);
        return hash.equals(LegacyArchiveCache.hex(LegacyArchiveCache.newDigest().digest(bytes)));
    }

    private static ItemStack equipped(Player p, HumanArmorShape slot, Effect effect) {
        ItemStack stack = p.getItemInArmorSlot(slot);
        if (stack == null || stack.stackSize <= 0) return null;
                                                                       
                                                                        
                                                                  
        Object item = stack.getItem();
        if (item == null || !item.getClass().getName().equals("ItemElementalArmor")) return null;
        return resolve(item.getClass()).get(item) == effect ? stack : null;
    }

    private static boolean wears(Player p, HumanArmorShape slot, Effect effect) {
        return equipped(p, slot, effect) != null;
    }
                                                                        
                                                                        
                                                                           
                                                               
    public static boolean authoritative(Player p) {
        if (p.world == null) return false;
        for (Class<?> c = p.world.getClass(); c != null; c = c.getSuperclass()) {
            String name = c.getName();
            if (name.equals("net.minecraft.client.world.WorldClientMP")) return false;
            if (name.equals("net.minecraft.client.world.WorldClient")) return true;
        }
        return !p.world.isClientSide;
    }

    private static void wear(Player p, HumanArmorShape slot, ItemStack stack, int amount) {
        if (amount <= 0 || !authoritative(p)) return;
                                                                             
                                                                      
        stack.damageItem(amount, null);
        if (stack.stackSize <= 0 && p.getItemInArmorSlot(slot) == stack) p.setItemInArmorSlot(slot, null);
    }

                                                                             
                                                                          
                                                                           
    public static int tick(Player p, int injuredTicks) {
        if (!authoritative(p) || !p.isAlive()) return injuredTicks;
        ItemStack chest = equipped(p, HumanArmorShape.CHEST, Effect.FIRE_CHEST);
        if (chest != null && p.remainingFireTicks > 0) {
            wear(p, HumanArmorShape.CHEST, chest, 1);
            p.remainingFireTicks = 0;
        }
        ItemStack wind = equipped(p, HumanArmorShape.HEAD, Effect.WIND_HELMET);
        if (wind != null && p.airSupply < 200) {
            wear(p, HumanArmorShape.HEAD, wind, 1);
            p.airSupply = LegacyEntityBridge.legacyMaxAir(p);
        }
        ItemStack water = equipped(p, HumanArmorShape.HEAD, Effect.WATER_HELMET);
        if (water != null && p.getHealth() < 20 && ++injuredTicks == 50) {
            p.heal(1);
            wear(p, HumanArmorShape.HEAD, water, 1);
            injuredTicks = 0;
        }
        return injuredTicks;
    }

                                                                             
                                                                               
    static int fallWear(float distance) {
        int damage = (int)Math.ceil(distance - 3.0F);
        if (damage <= 0) return 0;
        return damage <= 3 ? 1 : 2 + (damage - 3) / 3;
    }
    public static boolean preventFall(Player p, float distance) {
        ItemStack leggings = equipped(p, HumanArmorShape.LEGS, Effect.WIND_LEGGINGS);
        if (leggings == null) return false;
        wear(p, HumanArmorShape.LEGS, leggings, fallWear(distance));
        return true;
    }

                                                                         
    public static boolean fireTrailBoots(Player p) {
        return wears(p, HumanArmorShape.BOOTS, Effect.FIRE_BOOTS);
    }

                                                                            
    public static double waterDrag(Player p, double stock) {
        return wears(p, HumanArmorShape.LEGS, Effect.WATER_LEGGINGS) ? (double)0.91F : stock;
    }

                                                                             
                                                                             
                                                                        
    public static boolean climb(Player p) {
        if (!p.horizontalCollision || p.hasNoPhysics() || p.vehicle != null
                || p.isInAcid() || p.isInLava()
                || (p.isInWater() && wears(p, HumanArmorShape.LEGS, Effect.WATER_LEGGINGS))
                || !wears(p, HumanArmorShape.BOOTS, Effect.EARTH_BOOTS)) return false;
        p.fallDistance = 0F;
        p.yd = Math.max(p.yd, -0.15D);
        if (p.isSneaking() && p.yd < 0D) p.yd = 0D;
        p.move(p.xd, p.yd, p.zd);
        p.yd = (0.2D - 0.08D) * (double)0.98F;
        p.xd *= (double)0.91F;
        p.zd *= (double)0.91F;
        p.walkAnimSpeedO = p.walkAnimSpeed;
        float speed = Math.min(1F, (float)Math.hypot(p.x - p.xo, p.z - p.zo) * 4F);
        p.walkAnimSpeed += (speed - p.walkAnimSpeed) * 0.4F;
        p.walkAnimPos += p.walkAnimSpeed;
        return true;
    }
}
