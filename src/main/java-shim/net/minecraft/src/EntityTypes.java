package net.minecraft.src;

import net.minecraft.core.entity.Entity;

   
                                                                       
   
public final class EntityTypes {

    private EntityTypes() {
    }

                                                                                    
    public static String b(Entity entity) {
        return entity != null ? String.valueOf(entity.getDispatcherId()) : null;
    }

                                                                                  
    public static Entity createEntityByName(String name, net.minecraft.core.world.World world) {
        try {
            return (Entity) Class.forName(name).getConstructor(net.minecraft.core.world.World.class)
                    .newInstance(world);
        } catch (Throwable t) {
            return null;
        }
    }
}
