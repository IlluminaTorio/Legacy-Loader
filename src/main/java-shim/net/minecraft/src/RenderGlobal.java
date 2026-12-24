package net.minecraft.src;

   
                                                                             
                                                                              
                                                                  
   
public class RenderGlobal {
                                      
        public RenderEngine renderEngine;
                                        
        public float damagePartialTime;
                                        
        public double prevSortX, prevSortY, prevSortZ;

                                                                
        public RenderGlobal(net.minecraft.client.Minecraft mc, RenderEngine renderEngine) {
                this.renderEngine = renderEngine;
        }

                                      
        public void loadRenderers() {
        }

                                        
        public void changeWorld(net.minecraft.core.world.World world) {
        }

                                                               
        public boolean updateRenderers(net.minecraft.core.entity.Mob camera, boolean force) {
                return true;
        }

                                            
        public int sortAndRender(net.minecraft.core.entity.Mob camera, int renderPass, double partialTick) {
                return 0;
        }

                                               
        public void renderAllRenderLists(int renderPass, double partialTick) {
        }

                                                                                 
        public void renderEntities(Vec3D cameraPos, net.minecraft.client.render.camera.ICamera camera, float partialTick) {
        }

                                   
        public void renderSky(float partialTick) {
        }

                                      
        public void renderClouds(float partialTick) {
        }

                                                                   
        public void clipRenderersByFrustrum(net.minecraft.client.render.camera.ICamera camera, float partialTick) {
        }

                                                                                   
        public void drawBlockBreaking(net.minecraft.core.entity.player.Player player,
                        MovingObjectPosition mop, int renderPass, ItemStack stack, float partialTick) {
        }

                                                       
        public void drawSelectionBox(net.minecraft.core.entity.player.Player player,
                        MovingObjectPosition mop, int renderPass, ItemStack stack, float partialTick) {
        }

                                                                  
    public int renderAllSortedRenderers(int pass, double partialTick) {
        return 0;
    }
}
