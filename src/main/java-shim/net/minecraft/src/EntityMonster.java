package net.minecraft.src;

import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.monster.MobMonster;
import net.minecraft.core.entity.Mob;

   
                                                                           
                                                                            
                            
   
public abstract class EntityMonster extends MobMonster {

    protected EntityMonster(net.minecraft.core.world.World world) {
        super(world);
    }

                                                                  
    public void m_() {
        this.tick();                                                       
    }

                                                   
    public void v() {
        this.jump();
    }

                                                                            
    public void setTarget(Entity target) {
        com.legacybridge.bridge.LegacyEntityBridge.setTarget(this, target);
    }

                                                                                 
    public boolean damageEntity(Entity attacker, int damage) {
        return com.legacybridge.bridge.LegacyEntityBridge.attackEntityFrom(this, attacker, damage);
    }

                                                            
    public void attackEntityAtTarget(Mob mob, Entity target, float power) {
        com.legacybridge.bridge.LegacyEntityBridge.attackEntity(mob, target, power);
    }
}
