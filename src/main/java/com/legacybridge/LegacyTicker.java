package com.legacybridge;

import java.lang.reflect.Method;
import java.util.HashSet;
import java.util.Set;

   
                                                                               
                                            
  
                                                                              
                                                                              
                                                                           
                                                                        
                                                                             
                   
  
                                                                            
                                                                                 
  
                                                                            
                                                                             
                                            
   
public final class LegacyTicker {

                                                                                         
        private static final Set<String> blacklisted = new HashSet<String>();
                                                                        
        private static final Set<String> activeHooks = new HashSet<String>();
        private static final java.util.Map<String,java.lang.invoke.MethodHandle> exactStaticHooks=new java.util.HashMap<>();
                                                       
        private static boolean hooksLogged = false;
                                                                                      
        private static final java.util.List<Object[]> trackedTEs = new java.util.ArrayList<Object[]>();
        private static int trackedLogged = 0;

        private LegacyTicker() {}

                                                                                  
                                                                               
        public static void track(Object world, Object te) {
                for (Object[] p : trackedTEs) {
                        if (p[1] == te) return;
                }
                boolean invalid = te instanceof net.minecraft.core.block.entity.TileEntity
                                && ((net.minecraft.core.block.entity.TileEntity) te).isInvalid();
                Logger.info("[Tick] tracking TE " + te.getClass().getName() + " invalid=" + invalid);
                trackedTEs.add(new Object[]{world, te});
                if (trackedLogged++ % 50 == 0) {
                        Logger.info("[Tick] tracking " + trackedTEs.size() + " legacy tile entities");
                }
        }

        public static void onServerTick() {
                if (BridgeRuntime.REGISTERED_MODS.isEmpty()) return;
                LegacyClayCompat.serverTick();
                                                                                 
                                                                              
                                                                                      
                try {
                        com.legacybridge.bridge.LegacyEngineBridge.syncAllInventories();
                } catch (Throwable ignored) {
                }
                gameTick();
        }

                                                                            
                                                                                   
                                                                                  
                                                                                  
                                                                             
        private static int clientTickCount;

        public static void onClientTick() {
                LegacyWatchdog.beat();
                if ((++clientTickCount % 200) == 0) {
                        Logger.info("[heartbeat] onClientTick alive, count=" + clientTickCount
                                        + ", mods=" + BridgeRuntime.REGISTERED_MODS.size());
                }
                                                                            
                                                                          
                                                                            
                                                                    
                if ((clientTickCount % 1200) == 1) {
                        memoryWatchdog();
                }
                                                                              
                                                                       
                                                                            
                                                                 
                                                                          
                com.legacybridge.bridge.LegacyBTA73Bridge.firstTickConductorPass();

                if (BridgeRuntime.REGISTERED_MODS.isEmpty()) return;
                                                                                   
                                                                         
                try { com.legacybridge.bridge.LegacyInputBridge.tick(); }
                catch (Throwable t) { Logger.warn("[input] client bridge tick failed: " + t); }
                                                                             
                                                                                 
                                                                  
                try {
                        com.legacybridge.bridge.LegacyEngineBridge.syncAllInventories();
                } catch (Throwable ignored) {
                }
                if (LegacyInventoryWatchCompat.enabled()) {
                    ClientAccess.inventoryWatchTick();
                }
                gameTick();

                dispatchInGameHooks();











        }

                                                                              
                                                                            
                                         
                                                                       
                                                             
                                                                             
                                                                            
                                                                             
        private static final java.util.Map<String, Method> hookCache = new java.util.HashMap<String, Method>();
        private static final java.util.Map<String, int[]> hookFails = new java.util.HashMap<String, int[]>();
        private static boolean noHooksLogged;

                                                                                     
        private static java.lang.reflect.Field findField(Class<?> c, String name) {
                for (Class<?> k = c; k != null && k != Object.class; k = k.getSuperclass()) {
                        try {
                                return k.getDeclaredField(name);
                        } catch (NoSuchFieldException ignored) {
                        }
                }
                return null;
        }

        private static void dispatchInGameHooks() {
                if (BridgeRuntime.IN_GAME_HOOKS.isEmpty()) return;
                                                                                 
                                                                                
                                                                              
                                                                     
                if (Boolean.getBoolean("legacybridge.notickhooks")) {
                        if (!noHooksLogged) {
                                Logger.warn("[Tick] legacybridge.notickhooks=true - in-game tick hooks DISABLED by request");
                                noHooksLogged = true;
                        }
                        return;
                }
                Object mc = BridgeRuntime.findMinecraftInstance();
                if (mc == null) return;
                Object player = null;
                try {
                        player = mc.getClass().getField("thePlayer").get(mc);
                } catch (Throwable ignored) {
                }
                                                                                  
                                                                              
                                                                
                if (player == null) return;
                                                                             
                                                                                
                                                                  
                                                                               
                                                                                
                                                                           
                                                          
                try {
                        Object input = player.getClass().getField("input").get(player);
                        if (input != null) {
                                boolean jump = input.getClass().getField("jump").getBoolean(input);
                                                                                       
                                                                                       
                                                                                    
                                                                                   
                                if (!jump) {
                                        try {
                                                jump = input.getClass().getField("pressedJump").getBoolean(input);
                                        } catch (Throwable ignored2) {
                                        }
                                }
                                java.lang.reflect.Field jf = findField(player.getClass(), "isJumping");
                                if (jf != null) {
                                        jf.setAccessible(true);
                                        jf.setBoolean(player, jump);
                                }
                        }
                } catch (Throwable ignored) {
                }
                Object gui = null;
                try {
                        gui = mc.getClass().getField("currentScreen").get(mc);
                } catch (Throwable ignored) {
                }
                if (JET_LIVE) jetLiveTick(mc, player, gui != null);
                Object[] hooks = BridgeRuntime.IN_GAME_HOOKS.toArray();
                for (Object mod : hooks) {
                        if (mod == null) continue;
                        Class<?> c = mod.getClass();
                        String key = c.getName();
                        if("mod_ReiMinimap".equals(key)&&com.legacybridge.client.LegacyReiMinimapClient.owns(mod))continue;
                        int[] fails = hookFails.get(key);
                        if (fails != null && fails[0] >= 3) continue;                        
                        try {
                                boolean handled = false;
                                if (gui != null) {
                                        Method m = resolveHook(c, "OnTickInGUI", 2);
                                                                                              
                                                                                            
                                                                                        
                                                                                             
                                        Object callbackGui=gui;
                                        if(m!=null&&!m.getParameterTypes()[1].isInstance(callbackGui)&&
                                           gui instanceof net.minecraft.client.gui.container.ScreenContainerAbstract)
                                                callbackGui=com.legacybridge.client.LegacyInvTweaksViews.screen((net.minecraft.client.Minecraft)mc);
                                        if (m != null && m.getParameterTypes()[1].isInstance(callbackGui)) {
                                                m.invoke(mod, mc, callbackGui);
                                                handled = true;
                                        }
                                }
                                if (!handled) {
                                        Method m = resolveHook(c, "OnTickInGame", 1);
                                        if (m != null) m.invoke(mod, mc);
                                }
                                if("mod_seasons".equals(key))ClientAccess.calendarTick(mc,mod);
                                if("mod_dynamiclights".equals(key)||"mod_MinerHelmet".equals(key))
                                    ClientAccess.dynamicLightTick(mc,mod,key);
                                if (fails != null) fails[0] = 0;
                        } catch (Throwable t) {
                                Throwable cause = (t instanceof java.lang.reflect.InvocationTargetException && t.getCause() != null)
                                                ? t.getCause() : t;
                                int f = (fails == null ? 1 : ++fails[0]);
                                if (fails == null) hookFails.put(key, new int[]{f});
                                if (f <= 3) {
                                        Logger.warn("[Tick] " + key + " tick hook failed (" + f + "): " + cause);
                                } else {
                                        Logger.warn("[Tick] " + key + " tick hook DISABLED after " + f + " failures: " + cause);
                                }
                        }
                }
        }

                                                                                
                                                                                 
                                                                                   
                                           
        private static final class ClientAccess {
                static void inventoryWatchTick() {
                        var mc=net.minecraft.client.Minecraft.getMinecraft();
                        if(mc!=null && mc.thePlayer!=null && mc.currentWorld!=null) {
                                var inv=com.legacybridge.bridge.LegacyEngineBridge.getInventoryPlayer(mc.thePlayer);
                                inv.syncFromCore();
                                LegacyInventoryWatchCompat.tick(mc.thePlayer,inv);
                        }
                }
                static void calendarTick(Object instance,Object mod) {
                        if(instance instanceof net.minecraft.client.Minecraft client)LegacyCalendarBridge.publishOriginal(mod,client.currentWorld);
                }
                static void dynamicLightTick(Object instance,Object mod,String key) {
                        if(instance instanceof net.minecraft.client.Minecraft client) {
                                if("mod_dynamiclights".equals(key))
                                        com.legacybridge.bridge.LegacyDynamicLightCompat.publish(client.currentWorld,mod);
                                else if("mod_MinerHelmet".equals(key))
                                        com.legacybridge.bridge.LegacyDynamicLightCompat.publishMinerHelmet(client.currentWorld,mod);
                        }
                }
        }

                                                                                   
                                                                                
                                                                            
                                                                              
                                                                             
                                                                               
                                                

        private static final boolean JET_LIVE = Boolean.getBoolean("legacybridge.jetlive");
        private static boolean jetEquipped;
        private static double jetLiveY0 = Double.NaN;
        private static double jetLiveMaxY = Double.NEGATIVE_INFINITY;
        private static int jetLiveTicks;

        private static void jetLiveTick(Object mc, Object player, boolean guiOpen) {
                try {
                        if (player == null) return;
                                                                                
                                                             
                        boolean needEquip = !jetEquipped || (jetLiveTicks % 200 == 0);
                        if (needEquip) {
                                Object invP = player.getClass().getField("inventory").get(player);
                                Object[] armorP = (Object[]) invP.getClass().getField("armorInventory").get(invP);
                                boolean worn = armorP[1] != null
                                                && String.valueOf(armorP[1]).contains("jetpack");
                                if (worn) {
                                        jetEquipped = true;                  
                                } else {
                                        Object jetItem = null;
                                        try {
                                                for (Object mod : BridgeRuntime.IN_GAME_HOOKS.toArray()) {
                                                        if (mod == null || !mod.getClass().getName().equals("mod_IC2")) continue;
                                                        for (java.lang.reflect.Field f : mod.getClass().getFields()) {
                                                                if (f.getName().equals("itemArmorJetpack")) {
                                                                        jetItem = f.get(mod);
                                                                        break;
                                                                }
                                                        }
                                                }
                                        } catch (Throwable ignored) {
                                        }
                                        if (jetItem == null) {
                                                if (!jetEquipped) Logger.warn("[jetlive] mod_IC2.itemArmorJetpack not found");
                                                jetEquipped = true;                    
                                        } else {
                                                Object stack = jetItem.getClass().getMethod("getDefaultStack").invoke(jetItem);
                                                armorP[1] = stack;
                                                try {
                                                        invP.getClass().getMethod("inventoryChanged").invoke(invP);
                                                } catch (Throwable ignored) {
                                                }
                                                jetLiveY0 = (Double) player.getClass().getField("y").get(player);
                                                Logger.info("[jetlive] jetpack equipped engine-side (chest), y0=" + jetLiveY0
                                                                + " - now HOLD the jump input; state logs every 20 ticks");
                                        }
                                }
                        }
                        jetLiveTicks++;
                        if (jetLiveTicks % 20 == 0) {
                                Object input = player.getClass().getField("input").get(player);
                                boolean jumpKey = input.getClass().getField("jump").getBoolean(input);
                                boolean isJumping = false;
                                try {
                                        java.lang.reflect.Field jf = findField(player.getClass(), "isJumping");
                                        if (jf != null) isJumping = jf.getBoolean(player);
                                } catch (Throwable ignored) {
                                }
                                boolean inWater = false;
                                double y = 0, yd = 0;
                                String chest = "-";
                                try {
                                        inWater = (Boolean) player.getClass().getMethod("isInWater").invoke(player);
                                        y = (Double) player.getClass().getField("y").get(player);
                                        yd = (Double) player.getClass().getField("yd").get(player);
                                        Object inv = player.getClass().getField("inventory").get(player);
                                        Object[] armor = (Object[]) inv.getClass().getField("armorInventory").get(inv);
                                        chest = String.valueOf(armor[1]);
                                        if (y > jetLiveMaxY) jetLiveMaxY = y;
                                } catch (Throwable ignored) {
                                }
                                boolean hover = false;
                                try {
                                    Class<?> jcls = Class.forName("ic2.ItemArmorJetpack");
                                    hover = jcls.getField("hoverMode").getBoolean(null);
                                } catch (Throwable ignored) {
                                }
                                Logger.info("[jetlive] t=" + jetLiveTicks + " jumpKey=" + jumpKey
                                                + " isJumping=" + isJumping + " inWater=" + inWater
                                                + " hover=" + hover + " gui=" + guiOpen
                                                + " y=" + String.format("%.2f", y) + " yd=" + String.format("%.3f", yd)
                                                + " dy=" + String.format("%.2f", y - jetLiveY0)
                                                + " maxY=" + String.format("%.2f", jetLiveMaxY)
                                                + " chest=" + chest);
                        }
                } catch (Throwable t) {
                        Logger.warn("[jetlive] failed: " + t);
                }
        }

                                                                                
                                                                                
                                                                          
        private static Method resolveHook(Class<?> c, String name, int params) {
                String key = c.getName() + '#' + name + params;
                Method cached = hookCache.get(key);
                if (cached != null) return cached;
                if (hookCache.containsKey(key)) return null;
                for (Method m : c.getMethods()) {
                        if (!m.getName().equals(name) || m.getParameterTypes().length != params) continue;
                        Class<?>[] pt = m.getParameterTypes();
                        if (!pt[0].isAssignableFrom(net.minecraft.client.Minecraft.class)) continue;
                        if (params == 2 && pt[1].isPrimitive()) continue;                       
                        m.setAccessible(true);
                        hookCache.put(key, m);
                        Logger.info("[Tick] tick hook resolved: " + key + " " + m);
                        return m;
                }
                hookCache.put(key, null);
                return null;
        }

        private static void gameTick() {
                if (BridgeRuntime.REGISTERED_MODS.isEmpty()) return;

                                                                                       
                for (int i = trackedTEs.size() - 1; i >= 0; i--) {
                        Object[] pair = trackedTEs.get(i);
                        net.minecraft.core.block.entity.TileEntity te =
                                        (net.minecraft.core.block.entity.TileEntity) pair[1];
                        if (te.isInvalid()) {
                                Logger.info("[Tick] dropping invalid TE " + te.getClass().getName());
                                trackedTEs.remove(i);
                                continue;
                        }
                        try {
                                te.tick();
                        } catch (Throwable t) {
                                Logger.warn("[Tick] legacy TE tick failed (" + te.getClass().getName() + "): " + t);
                                trackedTEs.remove(i);
                        }
                }

                                                                                  
                                                                               
                                                                               
                                                                               
                                                                             
                                                                           
                try {
                        tileRepairSweep();
                } catch (Throwable t) {
                        Logger.warn("[Tick] TE repair sweep failed: " + t);
                }

                                                                                 
                LegacyContentRegistry.refreshTranslations();

                                                                                  
                LegacyRecipeBridge.flush();

                                                                                             
                invokeStatic("ic2.EnergyNet", "onTick");
                invokeStaticDeclared("mod_IC2", "updateWind");

                                                                                             
                for (Object mod : BridgeRuntime.REGISTERED_MODS) {
                        if (mod == null) continue;
                        Class<?> c = mod.getClass();
                        for (String name : new String[]{"tick", "tickServer"}) {
                                String key = c.getName() + "#" + name;
                                if (blacklisted.contains(key) || activeHooks.contains(key)) continue;
                                try {
                                        Method m = c.getMethod(name);
                                        if (m.getReturnType() != void.class
                                                        || java.lang.reflect.Modifier.isStatic(m.getModifiers()) == false) {
                                                blacklisted.add(key);
                                                continue;
                                        }
                                        activeHooks.add(key);
                                        if (!hooksLogged) {
                                                Logger.info("[Tick] static tick hook active: " + key);
                                        }
                                } catch (NoSuchMethodException e) {
                                        blacklisted.add(key);                                        
                                } catch (LinkageError optional) {
                                        try {
                                            var handle=LegacyExactHook.findPublicStaticVoid(c,name,optional);
                                            if(handle==null)blacklisted.add(key);
                                            else { exactStaticHooks.put(key,handle);activeHooks.add(key); }
                                        }catch(LinkageError actual){blacklisted.add(key);Logger.warn("[Tick] hook discovery failed for "+key+": "+actual);}
                                } catch (Throwable t) {
                                        blacklisted.add(key);
                                        Logger.warn("[Tick] hook discovery failed for " + key + ": " + t);
                                }
                        }
                }
                for (String hook : activeHooks) {
                        int hash = hook.indexOf('#');
                        try {
                                Class<?> c = Class.forName(hook.substring(0, hash), true,
                                                hookClassLoader(hook.substring(0, hash)));
                                var exact=exactStaticHooks.get(hook);
                                if(exact!=null)exact.invoke();else c.getMethod(hook.substring(hash + 1)).invoke(null);
                        } catch (Throwable t) {
                                if (blacklisted.add(hook)) {
                                        Logger.warn("[Tick] hook " + hook + " disabled after failure: " + t);
                                }
                        }
                }
                if (!hooksLogged && !activeHooks.isEmpty()) hooksLogged = true;
        }

        private static ClassLoader hookClassLoader(String className) {
                                                                                              
                for (Object mod : BridgeRuntime.REGISTERED_MODS) {
                        if (mod != null) return mod.getClass().getClassLoader();
                }
                return LegacyTicker.class.getClassLoader();
        }

                                                                                         
        private static void invokeStatic(String className, String methodName) {
                String key = className + "#" + methodName;
                if (blacklisted.contains(key)) return;
                try {
                        Class<?> c = Class.forName(className, true, hookClassLoader(className));
                        c.getMethod(methodName).invoke(null);
                        if (activeHooks.add(key)) {
                                Logger.info("[Tick] driving " + key + " every server tick");
                        }
                } catch (java.lang.NoSuchMethodException | java.lang.ClassNotFoundException e) {
                        blacklisted.add(key);                                  
                } catch (Throwable t) {
                        if (blacklisted.add(key)) {
                                Logger.warn("[Tick] " + key + " disabled after failure: " + t);
                        }
                }
        }

                                                                 
        private static void invokeStaticDeclared(String className, String methodName) {
                String key = className + "#" + methodName;
                if (blacklisted.contains(key)) return;
                try {
                        Class<?> c = Class.forName(className, true, hookClassLoader(className));
                        Method m = c.getDeclaredMethod(methodName);
                        m.setAccessible(true);
                        m.invoke(null);
                        if (activeHooks.add(key)) {
                                Logger.info("[Tick] driving " + key + " every server tick");
                        }
                } catch (java.lang.NoSuchMethodException | java.lang.ClassNotFoundException e) {
                        blacklisted.add(key);
                } catch (Throwable t) {
                        if (blacklisted.add(key)) {
                                Logger.warn("[Tick] " + key + " disabled after failure: " + t);
                        }
                }
        }

                                                                                   
                                                                              
                                                                             
                                                                                
        private static void memoryWatchdog() {
                try {
                        java.lang.management.MemoryMXBean mem =
                                        java.lang.management.ManagementFactory.getMemoryMXBean();
                        java.lang.management.MemoryUsage h = mem.getHeapMemoryUsage();
                        StringBuilder sb = new StringBuilder();
                        sb.append("[mem] heap used=").append(h.getUsed() / 1048576).append("M")
                                        .append("/").append(h.getCommitted() / 1048576).append("M")
                                        .append(" max=").append(h.getMax() / 1048576).append("M");
                        long gcCount = 0, gcTimeMs = 0;
                        for (java.lang.management.GarbageCollectorMXBean g
                                        : java.lang.management.ManagementFactory.getGarbageCollectorMXBeans()) {
                                if (g.getCollectionCount() >= 0) gcCount += g.getCollectionCount();
                                if (g.getCollectionTime() >= 0) gcTimeMs += g.getCollectionTime();
                        }
                        sb.append(" gc=").append(gcCount).append(" runs ").append(gcTimeMs).append("ms");
                        sb.append(" thr=").append(java.lang.management.ManagementFactory
                                        .getThreadMXBean().getThreadCount());
                                                                       
                        sb.append(" | bridge caches:");
                        try {
                                sb.append(" texPending=").append(BridgeRuntime.textures().getPending().size());
                        } catch (Throwable ignored) {
                        }
                        sb.append(" entityTex=").append(cacheSize("TEXTURE_CACHE"));
                        sb.append(" guiTex=").append(cacheSize("TEXTURE_IDS"));
                        sb.append(" displayLists=").append(cacheSize("listNames"));
                        sb.append(" regLog=").append(BridgeRuntime.REGISTRY_LOG.size());
                        sb.append(" vertexTotal=").append(com.legacybridge.gl.LegacyGL11.vertexCount() / 1000000)
                                        .append("M");
                        Logger.info(sb.toString());
                } catch (Throwable t) {
                        Logger.debug("[mem] watchdog failed: " + t);
                }
        }

                                                                           
                                                   
        private static long cacheSize(String fieldName) {
                try {
                    java.lang.reflect.Field f = null;
                    for (Class<?> c : new Class<?>[]{com.legacybridge.LegacyTextureBridge.class,
                                    com.legacybridge.bridge.LegacyEntityBridge.class,
                                    com.legacybridge.LegacyGuiBridge.class,
                                    com.legacybridge.gl.LegacyGL11.class,
                                    com.legacybridge.BridgeRuntime.class}) {
                        try {
                            f = c.getDeclaredField(fieldName);
                            break;
                        } catch (NoSuchFieldException ignored) {
                        }
                    }
                    if (f == null) return -1;
                    f.setAccessible(true);
                    Object v = f.get(null);
                    if (v instanceof java.util.Map) return ((java.util.Map<?, ?>) v).size();
                    if (v instanceof java.util.List) return ((java.util.List<?>) v).size();
                    if (v instanceof Number) return ((Number) v).longValue();
                    return -1;
                } catch (Throwable t) {
                        return -1;
                }
        }


                                                                            
                                                                             
                                                                             
                                                                            
                                                                               
    private static int sweepTickCount;

    private static void tileRepairSweep() {
            if (++sweepTickCount % 200 != 0) return;
            int repaired = 0;
            java.util.List<Object[]> snapshot = new java.util.ArrayList<Object[]>(trackedTEs);
            for (Object[] pair : snapshot) {
                    if (repaired >= 16) break;
                    Object te = pair[1];
                    if (!(te instanceof net.minecraft.core.block.entity.TileEntity)) continue;
                    net.minecraft.core.block.entity.TileEntity coreTe =
                                    (net.minecraft.core.block.entity.TileEntity) te;
                    if (coreTe.isInvalid()) continue;
                    try {
                            Object worldObj = null;
                            Object posObj = null;
                            try {
                                    worldObj = coreTe.getClass().getMethod("getWorld").invoke(coreTe);
                            } catch (Throwable ignored) {
                            }
                            if (worldObj == null) {
                                    try { worldObj = coreTe.getClass().getField("worldObj").get(coreTe); } catch (Throwable ignored) {}
                            }
                            try {
                                    posObj = coreTe.getClass().getMethod("getPos").invoke(coreTe);
                            } catch (Throwable ignored) {
                            }
                            if (posObj == null) {
                                    try { posObj = coreTe.getClass().getField("tilePos").get(coreTe); } catch (Throwable ignored) {}
                            }
                            if (worldObj == null || posObj == null) continue;
                            net.minecraft.core.world.World w = null;
                            if (worldObj instanceof net.minecraft.core.world.World) {
                                    w = (net.minecraft.core.world.World) worldObj;
                            }
                            if (w == null) continue;
                            int x, y, z;
                            try {
                                    x = (Integer) posObj.getClass().getMethod("x").invoke(posObj);
                                    y = (Integer) posObj.getClass().getMethod("y").invoke(posObj);
                                    z = (Integer) posObj.getClass().getMethod("z").invoke(posObj);
                            } catch (Throwable t) {
                                    continue;
                            }
                            Object btaBlock;
                            try {
                                    btaBlock = w.getBlock(x, y, z);
                            } catch (Throwable t) {
                                    continue;
                            }
                            if (btaBlock == null) continue;
                            Object shim = LegacyContentRegistry.shimOf(btaBlock);
                            if (!(shim instanceof net.minecraft.src.BlockContainer)) continue;
                            net.minecraft.src.BlockContainer bc = (net.minecraft.src.BlockContainer) shim;
                            java.lang.reflect.Method f;
                            try {
                                    f = bc.getClass().getMethod("getBlockEntity", int.class);
                                    Class<?> d = f.getDeclaringClass();
                                    if (d.getName().startsWith("net.minecraft.")
                                                    || d == net.minecraft.src.BlockContainer.class) {
                                            f = null;
                                    }
                            } catch (NoSuchMethodException e) {
                                    f = null;
                            }
                            if (f == null) continue;
                            int meta;
                            try {
                                    meta = w.getBlockData(new net.minecraft.core.world.pos.TilePos(x, y, z));
                            } catch (Throwable t) {
                                    continue;
                            }
                            Object expected;
                            try {
                                    f.setAccessible(true);
                                    expected = f.invoke(bc, meta);
                            } catch (Throwable t) {
                                    continue;
                            }
                            if (!(expected instanceof net.minecraft.core.block.entity.TileEntity)) continue;
                            Class<?> want = expected.getClass();
                            if (want.isAssignableFrom(te.getClass())) continue;                 
                            net.minecraft.core.block.entity.TileEntity fresh =
                                            (net.minecraft.core.block.entity.TileEntity) expected;
                            try {
                                    w.setTileEntity(new net.minecraft.core.world.pos.TilePos(x, y, z), fresh);
                                    Logger.info("[Tick] sweep repaired TE at " + x + "," + y + "," + z
                                                    + " meta=" + meta + " "
                                                    + te.getClass().getSimpleName() + " -> " + want.getSimpleName());
                                                                                     
                                    pair[1] = fresh;
                                    repaired++;
                            } catch (Throwable t) {
                                    Logger.warn("[Tick] sweep setTileEntity failed: " + t);
                            }
                    } catch (Throwable t) {
                                                                     
                    }
            }
            if (repaired > 0) {
                    Logger.info("[Tick] TE repair sweep: " + repaired + " machine(s) fixed");
            }
    }
}
