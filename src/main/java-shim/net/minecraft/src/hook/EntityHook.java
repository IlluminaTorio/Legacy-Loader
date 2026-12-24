package net.minecraft.src.hook;

import net.minecraft.core.entity.Entity;
import net.minecraft.core.util.helper.DamageType;
import net.minecraft.core.world.World;

   
                                                                          
                                                                
   
public class EntityHook extends Entity {

        public EntityHook(World world) {
                super(world);
        }

        @Override
        protected void defineSynchedData() {
                entityInit();
        }

                                                                             
        public void entityInit() {
        }

        @Override
        public void readAdditionalSaveData(com.mojang.nbt.tags.CompoundTag tag) {
        }

        @Override
        public void addAdditionalSaveData(com.mojang.nbt.tags.CompoundTag tag) {
        }

        public void onUpdate() {
                super.tick();
        }

        @Override
        public void tick() {
                onUpdate();
        }

        public boolean attackEntityFrom(Entity source, int damage) {
                return super.hurt(source, damage, DamageType.GENERIC);
        }

        @Override
        public boolean hurt(Entity attacker, int damage, DamageType type) {
                return attackEntityFrom(attacker, damage);
        }

                                                                                 
                                                                          
                                                                               
                                                                              
                                                                              
                                                                             
                                                                           
                                                          

        @Override
        public net.minecraft.core.entity.EntityItem dropItem(int itemId, int stackSize) {
                return dropItem(itemId, stackSize, 0.0f);
        }

        @Override
        public net.minecraft.core.entity.EntityItem dropItem(int itemId, int stackSize, float verticalOffset) {
                try {
                                                                                  
                                                                                
                                                                                   
                                                                              
                                                                                
                        net.minecraft.core.item.ItemStack scoped = resolveOwnedDrop(itemId, stackSize);
                        if (scoped != null) {
                                return super.dropItem(scoped, verticalOffset);
                        }
                        net.minecraft.core.item.ItemStack core = resolveLegacyDrop(itemId, stackSize);
                        if (core != null) {
                                return super.dropItem(core, verticalOffset);
                        }
                        Class<?> eh = getClass();
                        java.lang.reflect.Method m = null;
                        for (Class<?> c = eh; c != null && c != Object.class; c = c.getSuperclass()) {
                            if (c == EntityHook.class) break;                           
                            try { m = c.getDeclaredMethod("dropItem", int.class, int.class, float.class); break; }
                            catch (NoSuchMethodException ignored) { }
                        }
                        if (m != null) {
                                                                                               
                                m.setAccessible(true);
                                Object r = m.invoke(this, itemId, stackSize, verticalOffset);
                                return r instanceof net.minecraft.core.entity.EntityItem
                                                ? (net.minecraft.core.entity.EntityItem) r : null;
                        }
                        com.legacybridge.Logger.warn("[entity] dropItem: unresolvable legacy id "
                                        + itemId + " from " + eh.getName() + " - dropping nothing");
                        return null;
                } catch (Throwable t) {
                        com.legacybridge.Logger.warn("[entity] dropItem(" + itemId + ") failed: " + t);
                        return null;
                }
        }

                                                                           
                                                                            
                                                                            
        private net.minecraft.core.item.ItemStack resolveOwnedDrop(int itemId, int count) {
                if (itemId <= 0 || count <= 0) return null;
                try {
                                                                                
                                                                             
                        com.legacybridge.LegacyModContainer c = com.legacybridge.BridgeRuntime
                                        .ownerOfClass(getClass().getName());
                        if (c == null) return null;
                        Object h = com.legacybridge.LegacyIdMap.itemById(c.id, itemId);
                        if (h instanceof net.minecraft.core.item.Item) {
                                return new net.minecraft.core.item.ItemStack(
                                                (net.minecraft.core.item.Item) h, count, 0);
                        }
                } catch (Throwable t) {
                        com.legacybridge.Logger.warn("[entity] owned-drop failed: " + t);
                }
                return null;
        }

                                                               
                                                                  
        private static net.minecraft.core.item.ItemStack resolveLegacyDrop(int itemId, int count) {
                if (itemId <= 0 || count <= 0) return null;
                try {
                    Object h = com.legacybridge.VanillaItems.isVanillaItem(itemId)
                                    ? com.legacybridge.VanillaItems.resolve(itemId)
                                    : com.legacybridge.LegacyIdMap.itemById(itemId);
                    if (h instanceof net.minecraft.core.item.Item) {
                            return new net.minecraft.core.item.ItemStack(
                                            (net.minecraft.core.item.Item) h, count, 0);
                    }
                } catch (Throwable ignored) {
                }
                try {
                    net.minecraft.src.ItemStack probe = new net.minecraft.src.ItemStack(itemId, count, 0);
                    net.minecraft.core.item.ItemStack core = probe.toCore();
                    if (core != null) {
                            return new net.minecraft.core.item.ItemStack(core.getItem(), count, 0);
                    }
                } catch (Throwable ignored) {
                }
                return null;
        }
}
