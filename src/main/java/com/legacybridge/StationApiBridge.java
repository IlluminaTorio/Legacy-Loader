package com.legacybridge;

   
                                                                              
                                         
  
                                                                              
                                                                        
                                                                     
                                                        
   
public final class StationApiBridge {

    private static boolean stationPresent;
    private static boolean initialized;

    private StationApiBridge() {
    }

    public static void init() {
        if (initialized) return;
        initialized = true;

        Class<?> api = ReflectionHelper.classForName(
                "net.modificationstation.stationapi.api.StationAPI",
                "net.modificationstation.stationapi.api.ModStation",
                "net.fabricmc.loader.lib.babric");
        stationPresent = api != null;

        if (stationPresent) {
            Logger.info("StationAPI detected (" + api.getName() + ") - built-in bridge is ACTIVE");
            tryHookStation(api);
        } else {
            Logger.info("StationAPI not present - built-in bridge runs in standalone mode");
        }
    }

    private static void tryHookStation(Class<?> api) {
                                                                                    
        try {
            Class<?> bus = ReflectionHelper.classForName(
                    "net.modificationstation.stationapi.api.event.registry.RegistryEvent",
                    "net.modificationstation.stationapi.api.util.Bus");
            Logger.info("StationAPI event hook: " + (bus != null ? bus.getName() : "event classes not found - passive mode"));
        } catch (Throwable t) {
            Logger.warn("StationAPI passive mode: " + t);
        }
    }

    public static boolean isStationPresent() {
        return stationPresent;
    }
}
