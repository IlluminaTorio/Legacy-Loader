package useless.terrainapi.generation.overworld;
import java.util.function.Function;
import com.legacybridge.bridge.LegacyEarlyTerrain;
import net.minecraft.core.world.biome.Biome;
import net.minecraft.core.world.generate.feature.WorldFeature;
import net.minecraft.core.world.generate.feature.WorldFeatureInterface;
import useless.terrainapi.generation.Parameters;


public final class OverworldRandomFeatures {
    private final OverworldBiomeFeatures source=new OverworldBiomeFeatures();
    public void addFeatureSurface(WorldFeature feature,int inverse){addFeature(feature,inverse,-1.0f);}
    public void addFeature(WorldFeature feature,int inverse,float range){addFeature(feature,inverse,range,1,null);}
    public void addFeature(WorldFeature feature,int inverse,float range,int count,Biome[] biomes){
        addFeature((WorldFeatureInterface)feature,inverse,range,count,biomes);
    }
    public void addFeature(WorldFeatureInterface feature,int inverse,float range,int count,Biome[] biomes){
        if(inverse<1||count<0)throw new IllegalArgumentException("Invalid TerrainAPI feature distribution");
        if(range==-1.0f&&biomes!=null){LegacyEarlyTerrain.register(this,feature,inverse,range,count,biomes);return;}
        addFeature(p->feature,null,OverworldFunctions::getStandardBiomesDensity,new Object[]{count,biomes},inverse,range);
    }
    public void addFeature(Function<Parameters,? extends WorldFeatureInterface> factory,Object[] featureArgs,Function<Parameters,Integer> density,Object[] densityArgs,int inverse,float range){
        addFeature(factory,featureArgs,density,densityArgs,inverse,range==-1f?-1f:0f,range);
    }
    public void addFeature(Function<Parameters,? extends WorldFeatureInterface> factory,Object[] featureArgs,Function<Parameters,Integer> density,Object[] densityArgs,int inverse,float start,float end){
        if(inverse<1)throw new IllegalArgumentException("Invalid inverse probability");
        source.addFeature(factory,featureArgs,p->p.random.nextInt(inverse)==0?density.apply(p):0,densityArgs,start,end);
    }
}
