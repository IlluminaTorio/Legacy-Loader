package useless.terrainapi.generation;
import java.util.Random;
import net.minecraft.core.world.biome.Biome;
import net.minecraft.core.world.chunk.Chunk;


public final class Parameters {
    public Biome biome;
    public Random random;
    public Chunk chunk;
    public ChunkDecoratorAPI decorator;
    public Object[] customParameters;
    public Parameters(Biome biome,Random random,Chunk chunk,ChunkDecoratorAPI decorator,Object[] customParameters){
        this.biome=biome;this.random=random;this.chunk=chunk;this.decorator=decorator;this.customParameters=customParameters;
    }
    public Parameters(Biome biome,Random random,Chunk chunk,ChunkDecoratorAPI decorator){this(biome,random,chunk,decorator,null);}
    public Parameters(Parameters source,Object[] customParameters){this(source.biome,source.random,source.chunk,source.decorator,customParameters);}
}
