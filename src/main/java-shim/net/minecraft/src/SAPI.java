package net.minecraft.src;

   
                                                                     
                               
   
public final class SAPI {

    private SAPI() {
    }

                                                                                
    public static void drop(net.minecraft.core.world.World world, Loc loc, net.minecraft.src.ItemStack stack) {
        if (world == null || stack == null || loc == null) return;
        try {
            net.minecraft.core.item.ItemStack core = stack.toCore();
            if (core == null) return;
            net.minecraft.core.entity.EntityItem item = new net.minecraft.core.entity.EntityItem(
                            world, loc.x, loc.y, loc.z, core);
            world.entityJoinedWorld(item);
        } catch (Throwable ignore) {
        }
    }

                                                             
    public static void interceptAdd(Object interceptor) {
                                                                             
    }

                                             
    public static void reachAdd(Object reach) {
                                                                
    }
}
