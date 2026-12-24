package forge;

                                                 
public interface IBucketHandler {
    default net.minecraft.src.ItemStack fillCustomBucket(net.minecraft.core.world.World world,
                                                         int x, int y, int z) {
        return null;
    }

    default net.minecraft.src.ItemStack fillCustomBucket(net.minecraft.client.Minecraft mc,
                                                         net.minecraft.src.MovingObjectPosition pos) {
        return null;
    }
}
