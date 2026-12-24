package forge;

public class MinecraftForgeClient {
        public static void registerHighlightHandler(IHighlightHandler callback) {
                ForgeHooksClient.registerHighlightHandler(callback);
        }

                                                                           
                                                                            
                                                                         
                               
        public static int getRenderPass() { return 0; }

        public static void preloadTexture(String texture) {
        }

        public static void bindTexture(String texture) {
                if(net.minecraft.src.Tessellator.bindLegacyTerrainTexture(texture)) return;
                if ("/net/minecraft/src/buildcraft/core/gui/block_textures.png".equals(texture)) {
                        com.legacybridge.bridge.LegacyEntityBridge.bindModTexture(texture);
                }
        }

                                                                             
                                                                            
                                                                 
        public static void unbindTexture() {
                net.minecraft.src.Tessellator.bindLegacyTerrainTexture(null);
        }
}
