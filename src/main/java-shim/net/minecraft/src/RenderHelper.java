package net.minecraft.src;

   
                                                                 
                                                               
   
public class RenderHelper {
                                                   
        public static void enableStandardItemLighting() {
                com.legacybridge.gl.LegacyGL11.enableStandardItemLighting(true);
        }

                                                    
        public static void disableStandardItemLighting() {
                com.legacybridge.gl.LegacyGL11.enableStandardItemLighting(false);
        }

                                                      
        public static void enableGUIStandardItemLighting() {
                com.legacybridge.gl.LegacyGL11.enableStandardItemLighting(true);
        }
}
