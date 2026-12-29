package useless.terrainapi.generation.overworld.api;
import useless.terrainapi.config.OreConfig;
import useless.terrainapi.generation.overworld.*;

public final class ChunkDecoratorOverworldAPI {
    private ChunkDecoratorOverworldAPI(){}
    public static final OverworldRandomFeatures randomFeatures=new OverworldRandomFeatures();
    public static final OverworldBiomeFeatures biomeFeatures=new OverworldBiomeFeatures();
    public static final OverworldOreFeatures oreFeatures=new OverworldOreFeatures(new OreConfig());
}
