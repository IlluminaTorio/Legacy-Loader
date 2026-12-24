package com.legacybridge.bridge;

   
                                                                       
  
                                                                               
                                                                              
                                                                           
                                                                           
                                                                            
                                                                           
                                                                        
  
                                                                           
                                          
   
public final class LegacyServerCompat {

    private LegacyServerCompat() {}

    private static Object serverField(Object server, String name) {
        try {
            for (Class<?> c = server.getClass(); c != null; c = c.getSuperclass()) {
                try {
                    java.lang.reflect.Field f = c.getDeclaredField(name);
                    f.setAccessible(true);
                    return f.get(server);
                } catch (NoSuchFieldException ignore) {
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

                                                               
    public static net.minecraft.core.net.entity.EntityTracker getTracker(
                    net.minecraft.server.MinecraftServer server, int dimension) {
        try {
            Object playerList = serverField(server, "playerList");
            if (playerList == null) return null;
            Object mgr = playerList.getClass().getMethod("getPlayerManager", int.class)
                            .invoke(playerList, Integer.valueOf(dimension));
            if (mgr == null) return null;
            for (java.lang.reflect.Field f : mgr.getClass().getDeclaredFields()) {
                if (net.minecraft.core.net.entity.EntityTracker.class.isAssignableFrom(f.getType())) {
                    f.setAccessible(true);
                    Object r = f.get(mgr);
                    return r instanceof net.minecraft.core.net.entity.EntityTracker
                                    ? (net.minecraft.core.net.entity.EntityTracker) r : null;
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

                                                                    
    public static void teleport(net.minecraft.server.entity.player.PlayerServer handler,
                    org.bukkit.Location where) {
                                                                     
    }

                                                                                 
    public static net.minecraft.core.entity.player.Player getPlayerByName(
                    net.minecraft.server.net.PlayerList playerList, String name) {
        try {
            Object p = playerList.getClass().getMethod("getPlayerEntity", String.class)
                            .invoke(playerList, name);
            return p instanceof net.minecraft.core.entity.player.Player
                            ? (net.minecraft.core.entity.player.Player) p : null;
        } catch (Throwable t) {
            return null;
        }
    }

                                                                              
    public static org.bukkit.craftbukkit.CraftServer craftServerNull(
                    net.minecraft.server.world.WorldServer worldServer) {
        return null;
    }

                                                                            
    public static org.bukkit.craftbukkit.CraftWorld craftWorldNull(
                    net.minecraft.server.world.WorldServer worldServer) {
        return null;
    }

                                                                       
                                                                         
                                                                             
                                                                       
                                                                       
    public static net.minecraft.server.MinecraftServer shimMinecraftServer2(
                    net.minecraft.src.ModLoader loader) {
        return null;
    }
}
