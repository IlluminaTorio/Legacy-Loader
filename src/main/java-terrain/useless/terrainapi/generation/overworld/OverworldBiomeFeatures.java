package useless.terrainapi.generation.overworld;
import java.util.Objects;
import java.util.function.Function;
import com.legacybridge.bridge.LegacyEarlyTerrain;
import net.minecraft.core.world.biome.Biome;
import net.minecraft.core.world.generate.feature.WorldFeature;
import net.minecraft.core.world.generate.feature.WorldFeatureInterface;
import useless.terrainapi.generation.Parameters;
import useless.terrainapi.generation.ChunkDecoratorAPI;
public final class OverworldBiomeFeatures {
    private static Parameters params(LegacyEarlyTerrain.TerrainContext c,Object[] args){
        var chunk=c.chunk();
        return new Parameters(c.biome(),c.random(),chunk,new ChunkDecoratorAPI(chunk.world,c.chunkSeed()),args);
    }
    public void addFeature(Function<Parameters,? extends WorldFeatureInterface> factory,Object[] featureArgs,
                           Function<Parameters,Integer> density,Object[] densityArgs,float range){
        addFeature(factory,featureArgs,density,densityArgs,range==-1.0f?-1.0f:0.0f,range);
    }
    public void addFeature(Function<Parameters,? extends WorldFeatureInterface> factory,Object[] featureArgs,
                           Function<Parameters,Integer> density,Object[] densityArgs,float start,float end){
        Objects.requireNonNull(factory);Objects.requireNonNull(density);
        Object[] f=featureArgs==null?null:featureArgs.clone(),d=densityArgs==null?null:densityArgs.clone();
        if(start==0f&&end==-1f)start=-1f;
        LegacyEarlyTerrain.registerSourceBiomeFeature(c->factory.apply(params(c,f)),c->density.apply(params(c,d)),start,end);
    }
    public void addFeatureSurface(WorldFeature feature,int count,Biome[] biomes){addFeature(feature,-1.0f,count,biomes);}
    public void addFeature(WorldFeature feature,float range,int count,Biome[] biomes){addFeature(p->feature,null,OverworldFunctions::getStandardBiomesDensity,new Object[]{count,biomes},range);}
}
