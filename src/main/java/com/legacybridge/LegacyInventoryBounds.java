package com.legacybridge;



public final class LegacyInventoryBounds {
    private static final ThreadLocal<Boolean> ACTIVE=new ThreadLocal<>();
    private LegacyInventoryBounds(){}
    public static void begin(){ACTIVE.set(Boolean.TRUE);}
    public static void end(){ACTIVE.remove();}
    public static boolean active(){return Boolean.TRUE.equals(ACTIVE.get());}
}
