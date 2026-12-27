package forge;

public class MinecraftForgeClient {


        private static final java.util.Map<net.minecraft.src.Item,IItemRenderer> ITEM_RENDERERS=new java.util.IdentityHashMap<>();
        public static synchronized void registerItemRenderer(int id,IItemRenderer renderer){
                var owner=com.legacybridge.BridgeRuntime.owner(null);
                var pending=owner==null?null:com.legacybridge.LegacyContentRegistry.itemByLegacyId(owner.id,id);
                var item=pending!=null&&pending.shimItem instanceof net.minecraft.src.Item source?source:null;
                if(item==null){com.legacybridge.Logger.warn("[forge] custom renderer item not owned: "+id);return;}
                if(renderer==null)ITEM_RENDERERS.remove(item);else ITEM_RENDERERS.put(item,renderer);
        }
        public static synchronized IItemRenderer getItemRenderer(net.minecraft.src.ItemStack stack,IItemRenderer.ItemRenderType type){
                if(stack==null||type==null)return null;
                var renderer=ITEM_RENDERERS.get(stack.getItem());
                return renderer!=null&&renderer.handleRenderType(stack,type)?renderer:null;
        }

        public static void registerHighlightHandler(IHighlightHandler callback) {
                ForgeHooksClient.registerHighlightHandler(callback);
        }





        public static int getRenderPass() { return 0; }

        public static void preloadTexture(String texture) {
        }

        public static void bindTexture(String texture) {
                if(com.legacybridge.LegacyParticleCapture.bind(texture))return;
                if(com.legacybridge.client.LegacyBuildCraftEngineArt.activeOwned()){com.legacybridge.client.LegacyBuildCraftEngineArt.bindTexture(texture);return;}

                if(net.minecraft.src.Tessellator.bindLegacyTerrainTexture(texture)) return;
                if(net.minecraft.src.Tessellator.isLegacyTerrainCapture()||!com.legacybridge.gl.LegacyGL11.glReady())return;
                var owner=com.legacybridge.BridgeRuntime.owner(null);
                if(owner!=null&&owner.future!=null&&com.legacybridge.LegacyOwnedModelTextures.iconId(owner.id,texture)!=null){
                        com.legacybridge.bridge.LegacyEntityBridge.bindModTexture(texture);
                        return;
                }
                if(com.legacybridge.LegacyTextureBridge.itemSheet(texture)){
                        com.legacybridge.bridge.LegacyEntityBridge.bindLegacyItemAtlas();
                        return;
                }
                if (com.legacybridge.LegacyTextureBridge.terrainSheet(texture)||"/net/minecraft/src/buildcraft/core/gui/block_textures.png".equals(texture)) {
                        com.legacybridge.bridge.LegacyEntityBridge.bindModTexture(texture);
                }
        }




        public static void unbindTexture() {
                if(com.legacybridge.LegacyParticleCapture.bind(null))return;
                net.minecraft.src.Tessellator.bindLegacyTerrainTexture(null);
        }
}
