package net.minecraft.src;

   
                                                                              
                                                                             
   
public class TexturePackBase {
                                                           
        public String texturePackFileName = "Default";

                                                                                  
        public java.io.InputStream getResourceAsStream(String path) {
                return getClass().getClassLoader().getResourceAsStream(path.startsWith("/") ? path.substring(1) : path);
        }

                                                                     
        public void bindTextureByName(String path) {
        }
}
