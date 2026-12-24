package net.minecraft.src;

   
                                                                                                            
                                                               
  
                                                                             
                                                                            
                                                                          
                                                                         
                                                 
   
public class BlockLeaves extends Block {

        public BlockLeaves(int id, int texture) {
                super(id, texture);
        }

        public BlockLeaves(int id, int texture, Material material) {
                super(id, texture, material);
        }

        public BlockLeaves(int id, int texture, Material material, boolean fancyGraphics) {
                super(id, texture, material, fancyGraphics);
        }

        public BlockLeaves(int id, Material material) {
                super(id, material);
        }

                                                                         
                                                                            
                                                                  
        @Override
        public int colorMultiplier(net.minecraft.src.IBlockAccess world, int x, int y, int z) {
                try {
                        if (world instanceof net.minecraft.core.world.World) {
                                net.minecraft.core.world.World w = (net.minecraft.core.world.World) world;
                                int meta = com.legacybridge.bridge.LegacyEngineBridge
                                                .getBlockMetadata(w, x, y, z);
                                if ((meta & 1) == 1) return ColorizerFoliage.getFoliageColorPine();
                                if ((meta & 2) == 2) return ColorizerFoliage.getFoliageColorBirch();
                                WorldChunkManager wcm = com.legacybridge.bridge.LegacyEngineBridge
                                                .getWorldChunkManager(w);
                                if (wcm != null) {
                                        double temp = wcm.getTemperature(x, z);
                                        double hum = wcm.getHumidity(x, z);
                                        return ColorizerFoliage.getFoliageColor(temp, hum);
                                }
                        }
                } catch (Throwable ignored) {
                }
                return ColorizerFoliage.getFoliageColorDefault();
        }

                                                                             
        @Override
        public int getRenderColor(int meta) {
                if ((meta & 1) == 1) return ColorizerFoliage.getFoliageColorPine();
                if ((meta & 2) == 2) return ColorizerFoliage.getFoliageColorBirch();
                return ColorizerFoliage.getFoliageColorDefault();
        }
}
