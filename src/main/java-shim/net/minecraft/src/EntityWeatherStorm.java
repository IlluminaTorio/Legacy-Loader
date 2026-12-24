package net.minecraft.src;

import net.minecraft.core.entity.EntityLightning;
import net.minecraft.core.world.World;

   
                                                                              
   
public class EntityWeatherStorm extends EntityLightning {

    public EntityWeatherStorm(World world) {
        super(world);
    }

    public EntityWeatherStorm(World world, double x, double y, double z) {
        super(world, x, y, z);
    }

                                                             
    public void m_() {
        this.tick();
    }

                                                           
    public void setLocation(double x, double y, double z, float yaw, float pitch) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.yRot = yaw;
        this.xRot = pitch;
    }
}
