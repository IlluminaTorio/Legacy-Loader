package useless.terrainapi.generation.overworld;
import com.legacybridge.bridge.LegacyEarlyTerrain;
import net.minecraft.core.block.Block;
import useless.terrainapi.config.OreConfig;

public final class OverworldOreFeatures {
    public final OreConfig config;
    public OverworldOreFeatures(OreConfig config){this.config=java.util.Objects.requireNonNull(config);}
    public void addManagedOreFeature(String owner,Block<?> b,int size,int attempts,float range,boolean variants){addManagedOreFeature(owner,b,size,attempts,0f,range,variants);}
    public void addManagedOreFeature(String owner,Block<?> b,int size,int attempts,float start,float end,boolean variants){
        config.setOreValues(owner,b,size,attempts,start,end);addManagedOreFeature(b,variants);
    }
    public void addManagedOreFeature(Block<?> b,boolean variants){
        config.load();String k=b.getKey();
        LegacyEarlyTerrain.registerManagedOre(b.namespaceId().namespace(),b,config.clusterSize.get(k),config.chancesPerChunk.get(k),config.verticalStartingRange.get(k),config.verticalEndingRange.get(k),variants);
    }
}
