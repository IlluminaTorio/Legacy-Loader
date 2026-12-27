package net.minecraft.src;





public class TexturePackBase {
        private final net.minecraft.client.render.texturepack.TexturePackList packs;
        public TexturePackBase(){this(null);}
        TexturePackBase(net.minecraft.client.render.texturepack.TexturePackList packs){this.packs=packs;}

        public String texturePackFileName = "Default";


        public java.io.InputStream getResourceAsStream(String path) {
                if (path==null || path.isEmpty()) return null;
                String key=path.startsWith("/")?path.substring(1):path;
                if (packs!=null) {
                        try {
                                var stream=packs.getResourceAsStream("/"+key);
                                if(stream!=null)return stream;
                        } catch (RuntimeException ignored) {}
                }
                var owner=com.legacybridge.BridgeRuntime.owner(null);
                ClassLoader cl=owner!=null && owner.classLoader!=null ? owner.classLoader : Thread.currentThread().getContextClassLoader();
                java.io.InputStream result=cl==null?null:cl.getResourceAsStream(key);
                return result==null?getClass().getClassLoader().getResourceAsStream(key):result;
        }


        public void bindTextureByName(String path) {
        }
}
