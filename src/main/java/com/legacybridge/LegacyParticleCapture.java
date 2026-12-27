package com.legacybridge;


public final class LegacyParticleCapture {
    private static final class State {String path;}
    private static final ThreadLocal<State> ACTIVE=new ThreadLocal<>();
    private LegacyParticleCapture(){}
    public static void begin(){if(active())throw new IllegalStateException("nested particle capture");ACTIVE.set(new State());}
    public static boolean active(){return ACTIVE.get()!=null;}
    public static String path(){var s=ACTIVE.get();return s==null?null:s.path;}
    public static boolean bind(String path){var s=ACTIVE.get();if(s==null)return false;s.path=LegacyGuiBridge.textureResourcePath(path);return true;}
    public static boolean bindId(int id){return active()&&bind(LegacyGuiBridge.pathOfTexture(id));}
    public static void end(){ACTIVE.remove();}
}
