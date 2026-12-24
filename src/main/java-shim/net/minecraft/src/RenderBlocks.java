package net.minecraft.src;

   
                                                                    
                                                                          
                                                                              
                                                                              
                                                  
  
                                                                                
   
public class RenderBlocks {
                                      
        public IBlockAccess blockAccess;
                                                        
        public int overrideBlockTexture = -1;
                                                                            
        public boolean enableAO;
                                                                                 
        public boolean flipTexture;
        public boolean renderAllFaces;
                                     
        public boolean field_31088_b;
                                                 
        public float field_22371_s, field_22370_t, field_22369_u, field_22368_v, field_22367_w;

                                                     
        public RenderBlocks(IBlockAccess access) {
                this.blockAccess = access;
        }

        public RenderBlocks() {
        }

                                                                                 
                                                                             
                                                                       
                                                                      
                                                                            
                                                                               
        public static net.minecraft.client.render.tessellator.TessellatorGeneral terrainTess;
        public static net.minecraft.core.world.WorldSource terrainSource;
        public static net.minecraft.core.world.pos.TilePosc terrainPos;
        public int terrainBoxes;
        public static Object terrainModel;                                            

                                                                                 
        private boolean renderTerrainBox(Block block) {
                try {
                        org.joml.primitives.AABBdc b = new org.joml.primitives.AABBd(
                                        block.minX, block.minY, block.minZ,
                                        block.maxX, block.maxY, block.maxZ);
                        net.minecraft.client.render.block.model.BlockModelStandard<?> m =
                                        (net.minecraft.client.render.block.model.BlockModelStandard<?>) terrainModel;
                        java.lang.reflect.Field rb = net.minecraft.client.render.block.model.BlockModelStandard.class
                                        .getDeclaredField("renderBlocks");
                        rb.setAccessible(true);
                        Object rbi = rb.get(null);
                        java.lang.reflect.Method rm = rbi.getClass().getMethod("renderStandardBlock",
                                        net.minecraft.client.render.tessellator.TessellatorGeneral.class,
                                        net.minecraft.core.world.WorldSource.class,
                                        net.minecraft.client.render.block.model.BlockModelStandard.class,
                                        org.joml.primitives.AABBdc.class,
                                        net.minecraft.core.world.pos.TilePosc.class);
                        Object r = rm.invoke(rbi, terrainTess, terrainSource, m, b, terrainPos);
                        if(Boolean.TRUE.equals(r)){terrainBoxes++;return true;}return false;
                } catch (Throwable t) {
                        com.legacybridge.Logger.warn("[renderblocks] terrain box failed: " + t);
                        return false;
                }
        }

                                                                                  

        private static void bindTerrainAtlas() {
                try {
                        com.legacybridge.bridge.LegacyEntityBridge.bindModTexture("/terrain.png");
                } catch (Throwable ignored) {
                }
        }

        private int iconFor(Block block) {
                return overrideBlockTexture >= 0 ? overrideBlockTexture : block.blockIndexInTexture;
        }

                                                                                  

                                                                                
        public boolean renderBlockByRenderType(Block block, int x, int y, int z) {
                if (block == null) return true;
                renderStandardBlock(block, x, y, z);
                return true;
        }

                                                    
        public boolean renderStandardBlock(Block block, int x, int y, int z) {
                if (block == null) return true;
                if (terrainTess != null && terrainModel != null) {
                        return renderTerrainBox(block);
                }
                bindTerrainAtlas();
                int icon = iconFor(block);
                Tessellator t = Tessellator.instance;
                t.startDrawingQuads();
                renderTopFace(block, x, y, z, icon);
                renderBottomFace(block, x, y, z, icon);
                renderEastFace(block, x, y, z, icon);
                renderWestFace(block, x, y, z, icon);
                renderNorthFace(block, x, y, z, icon);
                renderSouthFace(block, x, y, z, icon);
                t.draw();
                return true;
        }

                                                  
        public boolean renderBlockFluids(Block block, int x, int y, int z) {
                return true;
        }

                                                           
        public void renderBlockFallingSand(Block block, net.minecraft.core.world.World world, int x, int y, int z) {
                renderStandardBlock(block, x, y, z);
        }

                                                                            
        public void renderBlockOnInventory(Block block, int metadata, float brightness) {
                if (block == null) return;
                if(overrideBlockTexture<0&&!Tessellator.isLegacyTerrainCapture()
                        &&com.legacybridge.gl.LegacyGL11.renderNativeStandaloneBlock(block,metadata))return;
                bindTerrainAtlas();
                Tessellator t = Tessellator.instance;
                t.setTranslationF(0.5F, 0.5F, 0.5F);
                t.startDrawingQuads();
                int icon = iconFor(block);
                renderTopFace(block, -0.5, -0.5, -0.5, icon);
                renderBottomFace(block, -0.5, -0.5, -0.5, icon);
                renderEastFace(block, -0.5, -0.5, -0.5, icon);
                renderWestFace(block, -0.5, -0.5, -0.5, icon);
                renderNorthFace(block, -0.5, -0.5, -0.5, icon);
                renderSouthFace(block, -0.5, -0.5, -0.5, icon);
                t.draw();
                t.setTranslationD(0, 0, 0);
        }

                                                                                  

        private void uv(int icon, double[] uvs) {
                double u0 = (double) (icon & 15) * 0.0625D;
                double v0 = (double) (icon >> 4) * 0.0625D;
                double m = 0.0625D * 0.998D;                           
                uvs[0] = u0; uvs[1] = v0; uvs[2] = u0 + m; uvs[3] = v0 + m;
        }

                                                    
        public void renderTopFace(Block block, double x, double y, double z, int texture) {
                Tessellator t = Tessellator.instance;
                double[] u = new double[4];
                uv(Tessellator.isLegacyTerrainCapture()?texture:iconFor(block), u);
                double x0 = x + block.minX, x1 = x + block.maxX;
                double y1 = y + block.maxY;
                double z0 = z + block.minZ, z1 = z + block.maxZ;
                t.addVertexWithUV(x0, y1, z1, u[0], u[3]);
                t.addVertexWithUV(x1, y1, z1, u[2], u[3]);
                t.addVertexWithUV(x1, y1, z0, u[2], u[1]);
                t.addVertexWithUV(x0, y1, z0, u[0], u[1]);
        }

                                                       
        public void renderBottomFace(Block block, double x, double y, double z, int texture) {
                Tessellator t = Tessellator.instance;
                double[] u = new double[4];
                uv(Tessellator.isLegacyTerrainCapture()?texture:iconFor(block), u);
                double x0 = x + block.minX, x1 = x + block.maxX;
                double y0 = y + block.minY;
                double z0 = z + block.minZ, z1 = z + block.maxZ;
                t.addVertexWithUV(x0, y0, z0, u[0], u[1]);
                t.addVertexWithUV(x1, y0, z0, u[2], u[1]);
                t.addVertexWithUV(x1, y0, z1, u[2], u[3]);
                t.addVertexWithUV(x0, y0, z1, u[0], u[3]);
        }

                                                                       
        private void flipSideU(double[] uv) {
                if (flipTexture) { double first = uv[0]; uv[0] = uv[2]; uv[2] = first; }
        }

                                                     
        public void renderEastFace(Block block, double x, double y, double z, int texture) {
                Tessellator t = Tessellator.instance;
                double[] u = new double[4];
                uv(Tessellator.isLegacyTerrainCapture()?texture:iconFor(block), u);
                flipSideU(u);
                double x1 = x + block.maxX;
                double y0 = y + block.minY, y1 = y + block.maxY;
                double z0 = z + block.minZ, z1 = z + block.maxZ;
                t.addVertexWithUV(x1, y0, z1, u[0], u[3]);
                t.addVertexWithUV(x1, y0, z0, u[2], u[3]);
                t.addVertexWithUV(x1, y1, z0, u[2], u[1]);
                t.addVertexWithUV(x1, y1, z1, u[0], u[1]);
        }

                                                     
        public void renderWestFace(Block block, double x, double y, double z, int texture) {
                Tessellator t = Tessellator.instance;
                double[] u = new double[4];
                uv(Tessellator.isLegacyTerrainCapture()?texture:iconFor(block), u);
                flipSideU(u);
                double x0 = x + block.minX;
                double y0 = y + block.minY, y1 = y + block.maxY;
                double z0 = z + block.minZ, z1 = z + block.maxZ;
                t.addVertexWithUV(x0, y0, z0, u[0], u[3]);
                t.addVertexWithUV(x0, y0, z1, u[2], u[3]);
                t.addVertexWithUV(x0, y1, z1, u[2], u[1]);
                t.addVertexWithUV(x0, y1, z0, u[0], u[1]);
        }

                                                      
        public void renderNorthFace(Block block, double x, double y, double z, int texture) {
                Tessellator t = Tessellator.instance;
                double[] u = new double[4];
                uv(Tessellator.isLegacyTerrainCapture()?texture:iconFor(block), u);
                flipSideU(u);
                double x0 = x + block.minX, x1 = x + block.maxX;
                double y0 = y + block.minY, y1 = y + block.maxY;
                double z0 = z + block.minZ;
                t.addVertexWithUV(x0, y0, z0, u[0], u[3]);
                t.addVertexWithUV(x1, y0, z0, u[2], u[3]);
                t.addVertexWithUV(x1, y1, z0, u[2], u[1]);
                t.addVertexWithUV(x0, y1, z0, u[0], u[1]);
        }

                                                      
        public void renderSouthFace(Block block, double x, double y, double z, int texture) {
                Tessellator t = Tessellator.instance;
                double[] u = new double[4];
                uv(Tessellator.isLegacyTerrainCapture()?texture:iconFor(block), u);
                flipSideU(u);
                double x0 = x + block.minX, x1 = x + block.maxX;
                double y0 = y + block.minY, y1 = y + block.maxY;
                double z1 = z + block.maxZ;
                t.addVertexWithUV(x1, y0, z1, u[0], u[3]);
                t.addVertexWithUV(x0, y0, z1, u[2], u[3]);
                t.addVertexWithUV(x0, y1, z1, u[2], u[1]);
                t.addVertexWithUV(x1, y1, z1, u[0], u[1]);
        }

                                                                                  

                                                                                  
        public static boolean renderItemIn3d(int renderType) {
                return renderType == 0 || renderType == 1 || renderType == 19
                                || renderType == 31 || renderType == 35 || renderType == 38 || renderType == 42;
        }

                                                                  
    public boolean cfgGrassFix;
}
