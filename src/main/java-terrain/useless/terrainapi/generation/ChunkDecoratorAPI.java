package useless.terrainapi.generation;
import net.minecraft.core.world.World;


public final class ChunkDecoratorAPI {
    public final World world;
    public final int minY,maxY,rangeY;
    public final float oreHeightModifier;
    public final long chunkSeed;
    public ChunkDecoratorAPI(World world,long chunkSeed) {
        this.world=java.util.Objects.requireNonNull(world);
        minY=world.getWorldType().getMinY(world);
        maxY=world.getWorldType().getMaxY(world);
        rangeY=maxY+1-minY;
        oreHeightModifier=rangeY/128.0f;
        this.chunkSeed=chunkSeed;
    }
}
