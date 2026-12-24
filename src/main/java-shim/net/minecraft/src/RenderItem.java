package net.minecraft.src;

   
                                                           
                                                                              
                                                                            
                                                                             
                                                                 
   
public class RenderItem extends Render {
                                                                          
        public Object renderBlocks;
                                               
        public java.util.Random random = new java.util.Random();
                                                               
        public boolean field_27004_a = true;

        public RenderItem() {
        }

                                                                                   

                                                                         
                                                                                                                                
        public void renderItemIntoGUI(net.minecraft.client.render.font.FontRenderer font, RenderEngine engine, ItemStack stack, int x, int y) {
                if (stack != null && stack.toCore() != null) {
                        com.legacybridge.LegacyGuiBridge.drawItemStack(stack.toCore(), x, y);
                }
        }

                                                                                      
        public void renderItemOverlayIntoGUI(net.minecraft.client.render.font.FontRenderer font, RenderEngine engine, ItemStack stack, int x, int y) {
                                                                 
        }

                                                                           
        public void drawItemIntoGui(net.minecraft.client.render.font.FontRenderer font, RenderEngine engine, int iconIndex, int x, int y,
                        int brightness, int u, int v) {
                                                                              
        }

                                                                                   

                                                                               
                                                                  
        public void doRenderItem(net.minecraft.core.entity.EntityItem entity, double x, double y, double z,
                        float yaw, float partialTick) {
        }

                                             
        public void renderQuad(Tessellator tessellator, int x, int y, int z, int width, int height) {
        }

                                                  
        public void renderTexturedQuad(int x, int y, int u, int v, int width, int height) {
        }
}
