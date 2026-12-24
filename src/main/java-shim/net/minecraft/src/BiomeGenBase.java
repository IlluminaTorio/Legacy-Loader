package net.minecraft.src;

   
                                                                           
                                                                   
                                                                          
                                                                        
                                                           
   
public class BiomeGenBase {

    public static BiomeGenBase ocean;
    public static BiomeGenBase plains;
    public static BiomeGenBase desert;
    public static BiomeGenBase extremeHills;
    public static BiomeGenBase forest;
    public static BiomeGenBase taiga;
    public static BiomeGenBase swamp;
    public static BiomeGenBase river;
    public static BiomeGenBase frozenOcean;
    public static BiomeGenBase frozenRiver;
    public static BiomeGenBase icePlains;
    public static BiomeGenBase iceMountains;
    public static BiomeGenBase mushroomIsland;
    public static BiomeGenBase mushroomIslandShore;
    public static BiomeGenBase beach;
    public static BiomeGenBase desertHills;
    public static BiomeGenBase forestHills;
    public static BiomeGenBase taigaHills;
    public static BiomeGenBase extremeHillsEdge;
    public static BiomeGenBase jungle;
    public static BiomeGenBase jungleHills;
    public static BiomeGenBase hell;
    public static BiomeGenBase sky;
    public static BiomeGenBase namek, ice;
    public byte top1Block, filler1Block;

                                                                
    public static BiomeGenBase rainforest;
    public static BiomeGenBase swampland;
    public static BiomeGenBase seasonalForest;
    public static BiomeGenBase savanna;
    public static BiomeGenBase shrubland;
    public static BiomeGenBase iceDesert;
    public static BiomeGenBase tundra;

    public String biomeName;
    public final Object btaBiome;                                                      

    BiomeGenBase(String name) {
        this(name, null);
    }

                                                                           
    public BiomeGenBase() {
        this("legacy-biome", null);
    }

    public BiomeGenBase(String name, Object btaBiome) {
        this.biomeName = name;
        this.btaBiome = btaBiome;
    }

                                                                                      
    public static BiomeGenBase getBiomeFromLookup(double t,double h){
        return getBiome((float)((int)(Math.max(0,Math.min(1,t))*63))/63f,(float)((int)(Math.max(0,Math.min(1,h))*63))/63f);
    }
    public static BiomeGenBase getBiome(float t,float h){
        h*=t;
        if(t<.1f)return tundra;
        if(h<.2f){if(t<.5f)return tundra;if(t<.95f)return savanna;return desert;}
        if(h>.5f&&t<.7f)return swampland;
        if(t<.5f)return taiga;
        if(t<.97f)return h<.35f?shrubland:forest;
        if(h<.45f)return plains;if(h<.9f)return seasonalForest;return rainforest;
    }
    public String toString() {
        return biomeName;
    }

                                     

                                                           
        public net.minecraft.src.BiomeGenBase setBiomeName(String name) {
                this.biomeName = name;
                return this;
        }

                                                  
        public byte topBlock = 2;
                                                     
        public byte fillerBlock = 3;

                                                                              
                                                                             
                                                                           
        public java.util.List spawnableMonsterList = new java.util.ArrayList();
        public java.util.List spawnableCreatureList = new java.util.ArrayList();
        public java.util.List spawnableWaterCreatureList = new java.util.ArrayList();

                                                                       
        public boolean getEnableSnow() {
                return false;
        }

                                               
        public boolean canSpawnLightningBolt() {
                return true;
        }

                                                                        
        public net.minecraft.src.WorldGenerator getRandomWorldGenForTrees(java.util.Random random) {
                return null;
        }

}
