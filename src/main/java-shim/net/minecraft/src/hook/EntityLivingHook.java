package net.minecraft.src.hook;

import net.minecraft.core.entity.Entity;
import net.minecraft.core.util.helper.DamageType;
import net.minecraft.core.world.World;

   
                                                                             
                                                                        
                                                     
   
public class EntityLivingHook extends net.minecraft.core.entity.Mob {

                                                                                
                                                                                
                                                                               
                                                                          
                                                                           
                                                                               
                                                                                   
        private static final java.util.Set<Entity> HURT_IN_FLIGHT =
                        java.util.Collections.newSetFromMap(new java.util.concurrent.ConcurrentHashMap<Entity, Boolean>());

        public EntityLivingHook(World world) {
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

           
                                                                  
                                                                       
                                                                    
          
                                                                         
                                                                       
                                                                              
                                                                            
                                                                   
           
        @Override
        public void tick() {
                try {
                        super.tick();
                } catch (Throwable t) {
                        tickFailures++;
                        if (tickFailures <= 3 || (tickFailures & 0xFF) == 0) {
                                com.legacybridge.Logger.warn("[entity] tick failed for "
                                                + getClass().getName() + " (" + t + ") - removing entity; fails=" + tickFailures);
                        }
                        try {
                                remove();
                        } catch (Throwable ignored) {
                        }
                }
        }

        private int tickFailures;

           
                                                                          
                                                                    
                                                                               
                                                                                
                                                                            
           
        @Override
        public void onLivingUpdate() {
                super.onLivingUpdate();
        }

                                                           
        public void dropFewItems() {
                com.legacybridge.LegacyMobDrops.drop(this);
        }

        @Override
        public void dropDeathItems() {
                dropFewItems();
        }

                                                         
        public void onEntityDeath() {
        }

        @Override
        public void onDeath(Entity killer) {
                super.onDeath(killer);
                onEntityDeath();
        }

                                                      
        public boolean attackEntityFrom(Entity source, int damage) {
                return super.hurt(source, damage, DamageType.GENERIC);
        }

        @Override
        public boolean hurt(Entity attacker, int damage, DamageType type) {
                if (HURT_IN_FLIGHT.contains(this)) {
                                                                            
                                                                            
                        return super.hurt(attacker, damage, type);
                }
                HURT_IN_FLIGHT.add(this);
                try {
                        return attackEntityFrom(attacker, damage);
                } finally {
                        HURT_IN_FLIGHT.remove(this);
                }
        }
}
