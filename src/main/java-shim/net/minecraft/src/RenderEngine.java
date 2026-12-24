package net.minecraft.src;

                                                                         
public class RenderEngine {
        public int getTexture(String path) {
                return com.legacybridge.LegacyGuiBridge.registerTexture(path);
        }

                              
        public int getTextureFor(String path) {
                return getTexture(path);
        }

                                                                              
                                                                    
                                                      
        public int a(String path) {
                return getTexture(path);
        }

                                                                              
                                                                               
        public void b(int id) {
                com.legacybridge.LegacyGuiBridge.bindTextureId(id);
        }

                                                                          
        public void bindTexture(int id) {
                b(id);
        }

                                                                        
        private final java.util.Map<String,int[]> legacyPixels=new java.util.HashMap<>();
        public synchronized int[] func_28149_a(String request){
                if(request==null)return null;
                var owner=com.legacybridge.BridgeRuntime.owner(null);
                String key=(owner==null?"stock":owner.id)+"\0"+request;
                int[] cached=legacyPixels.get(key);if(cached!=null)return cached;
                boolean columns=request.startsWith("##");
                String path=columns?request.substring(2):request.startsWith("%clamp%")?request.substring(7):request.startsWith("%blur%")?request.substring(6):request;
                java.awt.image.BufferedImage image=com.legacybridge.LegacyTextureBridge.legacyPixelImage(owner,path);
                if(image==null){
                        com.legacybridge.Logger.warn("[tex] Original pixel texture missing: "+path);
                        image=new java.awt.image.BufferedImage(64,64,java.awt.image.BufferedImage.TYPE_INT_ARGB);
                        var g=image.createGraphics();g.setColor(java.awt.Color.WHITE);g.fillRect(0,0,64,64);g.setColor(java.awt.Color.BLACK);g.drawString("missingtex",1,10);g.dispose();
                }else if(columns&&image.getWidth()>=16&&image.getWidth()/16*image.getHeight()<=1048576){
                        int n=image.getWidth()/16,h=image.getHeight();var tall=new java.awt.image.BufferedImage(16,h*n,java.awt.image.BufferedImage.TYPE_INT_ARGB);
                        var g=tall.createGraphics();for(int i=0;i<n;i++)g.drawImage(image,-i*16,i*h,null);g.dispose();image=tall;
                }
                int w=image.getWidth(),h=image.getHeight();int[] data=image.getRGB(0,0,w,h,null,0,w);legacyPixels.put(key,data);return data;
        }
        public synchronized void refreshTextures(){legacyPixels.clear();}

                                     

                                                                            
                                                                               
                                                                             
        public java.util.List textureList = new java.util.ArrayList();

                                                                            
        public void registerTextureFX(TextureFX fx) {
                if (fx == null) return;
                if(textureList.contains(fx))return;
                textureList.add(fx);
                var owner=com.legacybridge.BridgeRuntime.owner(fx.getClass().getClassLoader());
                if(owner!=null)com.legacybridge.BridgeRuntime.registry().noteAnimation(fx,owner);
                try {
                        fx.onTick();
                } catch (Throwable t) {
                        com.legacybridge.Logger.warn("[tex] TextureFX onTick failed for "
                                        + fx.getClass().getName() + ": " + t);
                }
        }

                                                                      
        public void updateDynamicTextures() {
                for (int i = 0; i < textureList.size(); i++) {
                        Object fx = textureList.get(i);
                        try {
                                fx.getClass().getMethod("onTick").invoke(fx);
                        } catch (Throwable ignored) {
                        }
                }
        }

                                                                               
        public int allocateAndSetupTexture(java.awt.image.BufferedImage image) {
                return com.legacybridge.client.LegacyDynamicTextures.allocate(image);
        }

                                                                  
        public ImageBuffer obtainImageData(String path, ImageBuffer buffer) {
                return buffer;
        }

}
