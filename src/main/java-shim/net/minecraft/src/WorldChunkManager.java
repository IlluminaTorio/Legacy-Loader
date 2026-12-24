package net.minecraft.src;

import com.legacybridge.LegacyBiomeResolver;

   
                                                                   
                                                                           
                                                                          
                                                                      
                                            
   
public class WorldChunkManager {
        public double[] temperature = new double[0];
        public double[] humidity = new double[0];

        private final net.minecraft.core.world.biome.provider.BiomeProvider provider;

        public WorldChunkManager() { this((net.minecraft.core.world.biome.provider.BiomeProvider) null); }

        public WorldChunkManager(net.minecraft.core.world.World world) {
                this(world == null ? null : world.getBiomeProvider());
        }

        public WorldChunkManager(net.minecraft.core.world.biome.provider.BiomeProvider provider) {
                this.provider = provider;
        }

        public BiomeGenBase getBiomeGenAt(int x, int z) {
                                                                               
                                                                           
                if(getClass().getName().equals("BiosphereWeather")){
                        return loadBlockGeneratorData(null,x,z,1,1)[0];
                }
                try {
                        net.minecraft.core.world.biome.Biome b = provider.getBiome(x, 0, z);
                        return LegacyBiomeResolver.shimFor(b);
                } catch (Throwable t) {
                        return null;
                }
        }

        public BiomeGenBase getBiomeGenAtChunkCoord(net.minecraft.core.world.chunk.ChunkCoordinates c) {
                if (c == null) return null;
                return getBiomeGenAt(c.x, c.z);
        }

        public double getTemperature(int x, int z) {
                try {
                        return provider.getTemperature(x, z);
                } catch (Throwable t) {
                        return 0.5D;
                }
        }

        public double getHumidity(int x, int z) {
                try {
                        return provider.getHumidity(x, z);
                } catch (Throwable t) {
                        return 0.5D;
                }
        }

        public double[] getTemperatures(double[] dest, int x, int z, int width, int depth) {
                if (dest == null || dest.length < width * depth) {
                        dest = new double[width * depth];
                }
                for (int dz = 0; dz < depth; dz++) {
                        for (int dx = 0; dx < width; dx++) {
                                dest[dz * width + dx] = getTemperature(x + dx, z + dz);
                        }
                }
                return dest;
        }

                                                                                 
                                                                                
                                                                                  
                                                                              
                                                                                 
                                                                         
                                                        
        public BiomeGenBase[] getBiomesForCoords(int x, int z, int width, int depth) {
                BiomeGenBase[] out = new BiomeGenBase[width * depth];
                for (int dz = 0; dz < depth; dz++) {
                        for (int dx = 0; dx < width; dx++) {
                                out[dz * width + dx] = getBiomeGenAt(x + dx, z + dz);
                        }
                }
                temperature = getTemperatures(temperature, x, z, width, depth);
                humidity = getHumidityArray(humidity, x, z, width, depth);
                return out;
        }

                                                                                  
        public BiomeGenBase[] getBiomeGenBaseAt(int x,int z,int width,int depth){return getBiomesForCoords(x,z,width,depth);}

                                                              
        public double[] getHumidityArray(double[] dest, int x, int z, int width, int depth) {
                if (dest == null || dest.length < width * depth) {
                        dest = new double[width * depth];
                }
                for (int dz = 0; dz < depth; dz++) {
                        for (int dx = 0; dx < width; dx++) {
                                dest[dz * width + dx] = getHumidity(x + dx, z + dz);
                        }
                }
                return dest;
        }

        public BiomeGenBase[] loadBlockGeneratorData(BiomeGenBase[] dest, int x, int z, int width, int depth) {
                if (dest == null || dest.length < width * depth) {
                        dest = new BiomeGenBase[width * depth];
                }
                for (int dz = 0; dz < depth; dz++) {
                        for (int dx = 0; dx < width; dx++) {
                                dest[dz * width + dx] = getBiomeGenAt(x + dx, z + dz);
                        }
                }
                return dest;
        }

                                                        
    public double[] rain = new double[256];
}
