package useless.terrainapi.generation.overworld;
import useless.terrainapi.generation.Parameters;
import net.minecraft.core.world.biome.Biome;


public final class OverworldFunctions {
    private OverworldFunctions(){}
    public static int getStandardBiomesDensity(Parameters p){
        int count=(Integer)p.customParameters[0];Biome[] filter=(Biome[])p.customParameters[1];
        if(filter==null)return count;
        for(Biome b:filter)if(p.biome.equals(b))return count;
        return 0;
    }
    public static int getStandardOreBiomesDensity(Parameters p){
        int count=(Integer)p.customParameters[0];Biome[] filter=(Biome[])p.customParameters[1];
        if(filter==null)return count;
        for(Biome b:filter)if(p.biome.equals(b))return (int)(count*p.decorator.oreHeightModifier);
        return 0;
    }
}
