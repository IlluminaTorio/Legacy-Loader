package net.minecraft.src;

   
                                                                       
                                                                        
                                                                             
                                                                          
                                          
   
public class TextureFX {
                                                                      
        public byte[] imageData = new byte[1024];
                                                                       
        public int iconIndex;
                                       
        public boolean anaglyphEnabled;
                                          
        public int textureId;
                                                
        public int tileSize = 1;
                                                                      
        public int tileImage;

                                                   
        public TextureFX(int iconIndex) {
                this.iconIndex = iconIndex;
        }

                                                                         
        public void onTick() {
        }

                                                                       
        public void bindImage(RenderEngine engine) {
                if(engine==null||tileImage<0||tileImage>1)return;
                String path=tileImage==0?"/terrain.png":"/gui/items.png";
                com.legacybridge.gl.LegacyGL11.glBindTexture(3553,engine.getTexture(path));
        }
}
