package net.minecraft.src;

   
                                                                      
                                                      
   
public class SaveHandler {
                                                       
        public java.io.File getSaveDirectory() {
                return com.legacybridge.FabricPaths.gameDir().resolve("saves").toFile();
        }

                                                                
        public String getWorldDirectoryName() {
                return "World";
        }
}
