package net.minecraft.src;

import net.minecraft.core.entity.Entity;

   
                                                                           
                                                                              
                                               
   
public class Render {
                                  
        public float shadowSize = 0.5F;
                                                            
        public float field_194_c = 1.0F;
                                                                          
                                                                      
                                                                 
        public RenderManager renderManager = RenderManager.instance;
                                           
        protected ModelBase modelBase;
                                              
        protected Object renderBlocks;

                                           
        public void doRender(Entity entity, double x, double y, double z, float yaw, float partialTick) {
        }

                                                        
        public void doRenderShadowAndFire(Entity entity, double x, double y, double z,
                                           float yaw, float partialTick) {
        }

                                                       
        protected void loadTexture(String path) {
                com.legacybridge.bridge.LegacyEntityBridge.bindModTexture(path);
        }

                                                                                          
        protected boolean loadDownloadableImageTexture(String url, String fallback) {
                if (fallback != null && fallback.length() > 0) {
                        loadTexture(fallback);
                        return true;
                }
                return false;
        }

                                                    
        public void renderEntityOnFire(Entity entity, double x, double y, double z) {
        }

                                               
        public void renderShadow(Entity entity, double x, double y, double z, float yaw, float partialTick) {
        }

                                                                                
        public void renderOffsetAABB(org.joml.primitives.AABBd bb, double x, double y, double z) {
        }

                                                                       
        public void renderAABB(org.joml.primitives.AABBd bb) {
        }

                                              
        public void setRenderManager(RenderManager renderManager) {
                this.renderManager = renderManager;
        }

                                                                                         
        public net.minecraft.client.render.font.FontRenderer getFontRendererFromRenderManager() {
                return null;
        }

                                                      
        public net.minecraft.core.world.World getWorldFromRenderManager() {
                return com.legacybridge.bridge.LegacyEntityBridge.renderWorld();
        }

                                                                                      
        protected static void bind(String path) {
                com.legacybridge.bridge.LegacyEntityBridge.bindModTexture(path);
        }

}
