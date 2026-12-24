package com.legacybridge;

                                                                         
                                                                      
                                                                              
public final class LegacyTextureProbe {
    private static final class State {String path;}
    private static final ThreadLocal<State> ACTIVE=new ThreadLocal<>();
    private LegacyTextureProbe(){}
    public static boolean active(){return ACTIVE.get()!=null;}
    public static boolean captureBind(int id){
        State state=ACTIVE.get();if(state==null)return false;
        state.path=LegacyGuiBridge.pathOfTexture(id);return true;
    }
    public static String identify(net.minecraft.src.TextureFX fx){
        if(fx==null||active())return null;
        int[] mark=com.legacybridge.gl.LegacyGL11.markDepth();
        com.legacybridge.gl.LegacyGL11.glPushAttrib(0x000fffff);
        State state=new State();ACTIVE.set(state);
        try{
            fx.bindImage(new net.minecraft.src.RenderEngine());
            String path=LegacyResources.normalize(LegacyGuiBridge.textureResourcePath(state.path));
            return path==null?null:"/"+path;
        }finally{
            ACTIVE.remove();
            com.legacybridge.gl.LegacyGL11.glPopAttrib();
            com.legacybridge.gl.LegacyGL11.restoreDepth(mark);
        }
    }
}
