package net.minecraft.src;

   
                                                                            
                                                                            
                                       
   
public class RenderManager {
                                   
        public static RenderManager instance = new RenderManager();
                                  
        public double renderPosX;
                                  
        public double renderPosY;
                                  
        public double renderPosZ;
                                                         
        public FontRenderer field_4240_b;

                                            
                                                                           
        public net.minecraft.client.render.font.FontRenderer fontRenderer;
        public net.minecraft.client.render.font.FontRenderer getFontRenderer() {
                return fontRenderer;
        }
        public void lb$bindClient(net.minecraft.client.Minecraft mc){
                if(mc==null)return;
                worldObj=mc.currentWorld;
                livingPlayer=mc.thePlayer;
                fontRenderer=mc.font;
                if(field_4240_b==null||field_4240_b.core!=mc.font)field_4240_b=new FontRenderer(mc.font);
                if(mc.worldRenderer!=null)itemRenderer=mc.worldRenderer.itemRenderer;
                if(renderEngine==null)renderEngine=com.legacybridge.LegacyGuiBridge.getRenderEngine(mc);
        }

                                                                        
        public Render getEntityClassRenderObject(Class<?> entityClass) {
                return com.legacybridge.bridge.LegacyEntityBridge.getRendererFor(entityClass);
        }

                                                      
        public Render getEntityRenderObject(net.minecraft.core.entity.Entity entity) {
                return entity == null ? null : getEntityClassRenderObject(entity.getClass());
        }

                                                         
        public void renderEntityWithPosYaw(net.minecraft.core.entity.Entity entity, double x, double y,
                                           double z, float yaw, float partialTick) {
                if(entity==null)return;
                Render r = getEntityRenderObject(entity);
                if(r==null)return;
                                                                            
                                                                             
                var mc=net.minecraft.client.Minecraft.getMinecraft();
                if(mc!=null){
                        lb$bindClient(mc);
                        if(options==null)options=com.legacybridge.bridge.MinecraftFieldBridge.gameSettings(mc);
                }
                if(r.renderManager==null)r.renderManager=this;
                int[] depth=com.legacybridge.gl.LegacyGL11.markDepth();
                try{r.doRender(entity,x,y,z,yaw,partialTick);}finally{com.legacybridge.gl.LegacyGL11.restoreDepth(depth);}
        }

                                           
        public void renderEntity(net.minecraft.core.entity.Entity entity, float partialTick) {
                if (entity == null) return;
                renderEntityWithPosYaw(entity,
                                entity.x - renderPosX,
                                entity.y - renderPosY,
                                entity.z - renderPosZ,
                                entity.yRot, partialTick);
        }

                                           

                                       
        public RenderEngine renderEngine;
                                                                                          
        public net.minecraft.core.world.World worldObj;
                                                                             
                                                                          
                                                                             
                                                                          
                                                                                               
        public net.minecraft.client.render.ItemRenderer itemRenderer;
                                       
        public net.minecraft.core.entity.Mob livingPlayer;
                                   
        public float playerViewY;
                                   
        public float playerViewX;
                                  
        public GameSettings options;

}
