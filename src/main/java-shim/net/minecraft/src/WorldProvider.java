package net.minecraft.src;

   
                                                                    
   
public class WorldProvider {
        public net.minecraft.core.world.World worldObj;
        public WorldChunkManager worldChunkMgr;
        public boolean hasNoSky;
        public float[] colorsSunriseSunset = new float[4];

                                
        public boolean isNether;
                                   
        public boolean isHellWorld;
                                             
        public float[] lightBrightnessTable = new float[16];
                                 
        public int worldType;

        public WorldProvider() {
                for (int i = 0; i < 16; i++) {
                        float f = 1.0F - (float) i / 15.0F;
                        lightBrightnessTable[i] = (1.0F - f) / (f * 3.0F + 1.0F) * (1.0F - f) * 10.0F + 0.5F;
                }
        }

                                                     
        public static WorldProvider getProviderForDimension(int dimension) {
                WorldProvider p = new WorldProvider();
                p.worldType = dimension;
                if (dimension == -1) {
                        p.hasNoSky = true;
                        p.isNether = true;
                        p.isHellWorld = true;
                }
                return p;
        }

                                                                               
        public IChunkProvider getChunkProvider() {
                return worldObj == null ? new ChunkProviderLoadOrGenerate()
                        : com.legacybridge.bridge.LegacyWorldBridge.getChunkProvider(worldObj);
        }

        public boolean canRespawnHere() {
                return worldObj != null ? com.legacybridge.bridge.LegacyWorldBridge.canRespawnHere(worldObj.getDimension())
                                : !isHellWorld;
        }
}
