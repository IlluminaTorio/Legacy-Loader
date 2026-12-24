package net.minecraft.src;

import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.Mob;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.world.World;

   
                                                                     
                                                                        
                                                                     
                                                            
                                                
   
public abstract class EntityCreature extends Mob {
                                                                        
                                                                          
    protected PathEntity pathToEntity;


    protected EntityCreature(World world) {
        super(world);
    }

                                                                     
    public Entity getPlayerToAttack() {
        return com.legacybridge.bridge.LegacyEntityBridge.getTarget(this);
    }

    public void setPlayerToAttack(Entity target) {
        com.legacybridge.bridge.LegacyEntityBridge.setTarget(this, target);
    }

                                    
    public Entity getTarget() {
        return com.legacybridge.bridge.LegacyEntityBridge.getTarget(this);
    }

                                              
    public Entity findPlayerToAttack() {
        return com.legacybridge.bridge.LegacyEntityBridge.findPlayerToAttack(this);
    }

                                        
    public boolean attackEntity(Entity target, float power) {
        com.legacybridge.bridge.LegacyEntityBridge.attackEntity(this, target, power);
        return false;
    }
}
