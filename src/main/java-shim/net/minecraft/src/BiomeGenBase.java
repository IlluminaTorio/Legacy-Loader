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
                if(this==taiga) return (random.nextInt(3)==0?TreeGen.TAIGA_ONE:TreeGen.TAIGA_TWO).create();
                if(this==forest){
                        if(random.nextInt(5)==0) return TreeGen.BIRCH.create();
                        return (random.nextInt(3)==0?TreeGen.BIG:TreeGen.SMALL).create();
                }
                int bound=this==rainforest?3:10;
                return (random.nextInt(bound)==0?TreeGen.BIG:TreeGen.SMALL).create();
        }

        private enum TreeGen {
                SMALL("WorldGenTrees"), BIG("WorldGenBigTree"), BIRCH("WorldGenForest"),
                TAIGA_ONE("WorldGenTaiga1"), TAIGA_TWO("WorldGenTaiga2");
                private final String name;
                private volatile java.lang.reflect.Constructor<? extends WorldGenerator> constructor;

                TreeGen(String name){this.name=name;}

                WorldGenerator create(){
                        try{
                                var ctor=constructor;
                                if(ctor==null){
                                        synchronized(this){
                                                ctor=constructor;
                                                if(ctor==null){
                                                        ctor=Class.forName("net.minecraft.src."+name,false,WorldGenerator.class.getClassLoader())
                                                                        .asSubclass(WorldGenerator.class).getConstructor();
                                                        constructor=ctor;
                                                }
                                        }
                                }
                                return ctor.newInstance();
                        }catch(ReflectiveOperationException e){
                                throw new IllegalStateException("Original Beta tree generator unavailable: "+name,e);
                        }
                }
        }


    public static final BiomeGenBase[] biomeList=new BiomeGenBase[256];
    public int biomeID;
    public float temperature=0.5F,rainfall=0.5F;
    public BiomeGenBase(int id){this("biome."+id);biomeID=id;if(id>=0&&id<256)biomeList[id]=this;}
    public BiomeGenBase setTemperatureRainfall(float temperature,float rainfall){this.temperature=temperature;this.rainfall=rainfall;return this;}
    public static synchronized void ll$populateFuture() {
        String[] fields={"ocean","plains","desert","extremeHills","forest","taiga","swampland","river","hell","sky","frozenOcean","frozenRiver","icePlains","iceMountains","mushroomIsland","mushroomIslandShore","beach","desertHills","forestHills","taigaHills","extremeHillsEdge","jungle","jungleHills"};
        float[] heat={0.5f,0.8f,2f,0.2f,0.7f,0.05f,0.8f,0.5f,2f,0.5f,0f,0f,0f,0f,0.9f,0.9f,0.8f,2f,0.7f,0.05f,0.2f,1.2f,1.2f};
        float[] wet={0.5f,0.4f,0f,0.3f,0.8f,0.8f,0.9f,0.5f,0f,0.5f,0.5f,0.5f,0.5f,0.5f,1f,1f,0.4f,0f,0.8f,0.8f,0.3f,0.9f,0.9f};
        for(int i=0;i<fields.length;i++)try{
            var field=BiomeGenBase.class.getField(fields[i]);
            BiomeGenBase value=(BiomeGenBase)field.get(null);
            if(value==null || java.util.Arrays.asList(biomeList).subList(0,i).contains(value)){
                value=new BiomeGenBase(fields[i],value==null?null:value.btaBiome);
                field.set(null,value);
            }
            value.biomeID=i;value.setTemperatureRainfall(heat[i],wet[i]);biomeList[i]=value;
        }catch(ReflectiveOperationException e){throw new IllegalStateException(e);}
    }
}
