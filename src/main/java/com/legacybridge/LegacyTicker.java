package com.legacybridge;

import java.lang.reflect.Method;
import java.util.HashSet;
import java.util.Set;



















public final class LegacyTicker {


        private static final Set<String> blacklisted = new HashSet<String>();

        private static final Set<String> activeHooks = new java.util.LinkedHashSet<String>();
        private static final java.util.Map<String,java.lang.invoke.MethodHandle> exactStaticHooks=new java.util.HashMap<>();
        private static final Set<Class<?>> staticHookOwners = new HashSet<>();
        private static final String ENERGY_TICK = "ic2.EnergyNet#onTick";
        private static final String WIND_TICK = "mod_IC2#updateWind";
        private static long serverHookTicks, clientFallbackTicks;
        private static boolean clientIc2GameHandled, clientIc2GuiHandled;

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

        static void releaseClosedWorld(net.minecraft.core.world.World world) {
                trackedTEs.removeIf(pair -> pair[0] == world);
        }

        public static void onServerTick() {
                if (BridgeRuntime.REGISTERED_MODS.isEmpty()) return;
                LegacyClayCompat.serverTick();



                try {
                        com.legacybridge.bridge.LegacyEngineBridge.syncAllInventories();
                } catch (Throwable ignored) {
                }
                gameTick(true);
        }






        private static int clientTickCount;

        public static void onClientTick() {
                LegacyWatchdog.beat();
                if ((++clientTickCount % 200) == 0 && Logger.debugEnabled()) {
                        Logger.debug("[heartbeat] onClientTick alive, count=" + clientTickCount
                                        + ", mods=" + BridgeRuntime.REGISTERED_MODS.size());
                }




                if ((clientTickCount % 1200) == 1 && Logger.debugEnabled()) {
                        memoryWatchdog();
                }





                com.legacybridge.bridge.LegacyBTA73Bridge.firstTickConductorPass();



                if (LegacyProbeV15.enabled()) {
                        try {
                                LegacyProbeV15.tick();
                        } catch (Throwable t) {
                                Logger.warn("[probe15] dispatch failed: " + t);
                        }
                }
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
                clientIc2GameHandled = false;
                clientIc2GuiHandled = false;
                gameTick(false);






                try {
                        LegacyProbeV9.preDispatch();
                        LegacyProbeV10.preDispatch();
                        LegacyProbeV14.preDispatch();
                } catch (Throwable t) {
                        Logger.warn("[probe9] preDispatch failed: " + t);
                }
                dispatchInGameHooks();
                dispatchClientFallbackHooks();
                try {
                        LegacyProbe.tick();
                } catch (Throwable t) {
                        Logger.warn("[probe] dispatch failed: " + t);
                }
                try {
                        LegacyProbeV9.tick();
                } catch (Throwable t) {
                        Logger.warn("[probe9] dispatch failed: " + t);
                }
                try {
                        LegacyProbeV10.tick();
                } catch (Throwable t) {
                        Logger.warn("[probe10] dispatch failed: " + t);
                }
                if (LegacyProbeV11.enabled()) {
                        try {
                                LegacyProbeV11.tick();
                        } catch (Throwable t) {
                                Logger.warn("[probe11] dispatch failed: " + t);
                        }
                }
                if (LegacyProbeV12.enabled()) {
                        try {
                                LegacyProbeV12.tick();
                        } catch (Throwable t) {
                                Logger.warn("[probe12] dispatch failed: " + t);
                        }
                }
                if (LegacyProbeV13.enabled()) {
                        try {
                                LegacyProbeV13.tick();
                        } catch (Throwable t) {
                                Logger.warn("[probe13] dispatch failed: " + t);
                        }
                }
                if (LegacyProbeV14.enabled()) {
                        try {
                                LegacyProbeV14.tick();
                        } catch (Throwable t) {
                                Logger.warn("[probe14] dispatch failed: " + t);
                        }
                }
                if (LegacyProbeV16.enabled()) {
                        try {
                                LegacyProbeV16.tick();
                        } catch (Throwable t) {
                                Logger.warn("[probe16] dispatch failed: " + t);
                        }
                }
                if (LegacyProbeV17.enabled()) {
                        try {
                                LegacyProbeV17.tick();
                        } catch (Throwable t) {
                                Logger.warn("[probe17] dispatch failed: " + t);
                        }
                }
                if (LegacyProbeV18.enabled()) {
                        try {
                                LegacyProbeV18.tick();
                        } catch (Throwable t) {
                                Logger.warn("[probe18] dispatch failed: " + t);
                        }
                }
                if (com.legacybridge.client.LegacyAutoTest.enabled()) {
                        try {
                                com.legacybridge.client.LegacyAutoTest.tick();
                        } catch (Throwable t) {
                                Logger.warn("[autotest] dispatch failed: " + t);
                        }
                }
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
                boolean future=com.legacybridge.client.FutureClientTicks.hasClockHooks();
                if (BridgeRuntime.IN_GAME_HOOKS.isEmpty() && !future) return;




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



                if (player == null) {
                        if(future)com.legacybridge.client.FutureClientTicks.clock((net.minecraft.client.Minecraft)mc);
                        return;
                }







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
                if(future)com.legacybridge.client.FutureClientTicks.clock((net.minecraft.client.Minecraft)mc);
                if (JET_LIVE) jetLiveTick(mc, player, gui != null);
                Object[] hooks = BridgeRuntime.IN_GAME_HOOKS.toArray();
                for (Object mod : hooks) {
                        if (mod == null) continue;
                        Class<?> c = mod.getClass();
                        String key = c.getName();
                        if("mod_ReiMinimap".equals(key)&&com.legacybridge.client.LegacyReiMinimapClient.owns(mod))continue;
                        boolean handled = false;
                        if (gui != null) {
                                Method method = resolveHook(c, "OnTickInGUI", 2);
                                if (method != null) {
                                        String guiKey = key + "#OnTickInGUI:" + gui.getClass().getName();
                                        if (hookBlocked(guiKey)) {
                                                handled = true;
                                        } else try {
                                                Object callbackGui = gui;
                                                if (!method.getParameterTypes()[1].isInstance(callbackGui))
                                                        callbackGui = com.legacybridge.client.LegacyInvTweaksViews.screen((net.minecraft.client.Minecraft) mc);
                                                if (method.getParameterTypes()[1].isInstance(callbackGui)) {
                                                        handled = true;
                                                        method.invoke(mod, mc, callbackGui);
                                                        if ("mod_IC2".equals(key)) clientIc2GuiHandled = true;
                                                        hookFails.remove(guiKey);
                                                }
                                        } catch (Throwable failure) {
                                                handled = true;
                                                hookFailure(guiKey, failure);
                                        }
                                }
                        }
                        if (!handled) {
                                String gameKey = key + "#OnTickInGame";
                                if (!hookBlocked(gameKey)) {
                                        Method method = resolveHook(c, "OnTickInGame", 1);
                                        if (method != null) try {
                                                method.invoke(mod, mc);
                                                if ("mod_IC2".equals(key)) clientIc2GameHandled = true;
                                                hookFails.remove(gameKey);
                                        } catch (Throwable failure) {
                                                hookFailure(gameKey, failure);
                                        }
                                }
                        }
                        String auxiliaryKey = key + "#AuxiliaryClientTick";
                        if (!hookBlocked(auxiliaryKey)) try {
                                if ("mod_seasons".equals(key)) ClientAccess.calendarTick(mc, mod);
                                if ("mod_dynamiclights".equals(key) || "mod_MinerHelmet".equals(key))
                                        ClientAccess.dynamicLightTick(mc, mod, key);
                                hookFails.remove(auxiliaryKey);
                        } catch (Throwable failure) {
                                hookFailure(auxiliaryKey, failure);
                        }
                }
        }

        private static boolean hookBlocked(String key) {
                int[] failures = hookFails.get(key);
                return failures != null && failures[0] >= 3;
        }

        private static void hookFailure(String key, Throwable failure) {
                Throwable cause = failure instanceof java.lang.reflect.InvocationTargetException && failure.getCause() != null
                                ? failure.getCause() : failure;
                int count = ++hookFails.computeIfAbsent(key, k -> new int[1])[0];
                Logger.warn("[Tick] " + key + " tick hook failed (" + count + "): " + cause);
                if (count == 3) Logger.warn("[Tick] " + key + " disabled; other callbacks remain active");
        }





        private static final class ClientAccess {
                static boolean hasWorld() {
                        var mc = net.minecraft.client.Minecraft.getMinecraft();
                        return mc != null && mc.currentWorld != null;
                }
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

        private static void gameTick(boolean dedicated) {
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

                if (!dedicated && !ClientAccess.hasWorld()) return;

                resolveNamedStatic("ic2.EnergyNet", "onTick", false);
                resolveNamedStatic("mod_IC2", "updateWind", true);
                for (Object mod : BridgeRuntime.REGISTERED_MODS) {
                        if (mod == null) continue;
                        Class<?> c = mod.getClass();
                        if (!staticHookOwners.add(c)) continue;
                        resolveStatic(c.getName() + "#tick", c, "tick", false);
                        resolveStatic(c.getName() + "#tickServer", c, "tickServer", false);
                }
                long tick = dedicated ? serverHookTicks++ : 0L;
                for (String hook : activeHooks) {
                        if (WIND_TICK.equals(hook)) {
                                if (!dedicated || (tick & 127L) != 0L) continue;
                        } else if (ENERGY_TICK.equals(hook) && !dedicated) continue;
                        invokeResolved(hook);
                }
                if (!hooksLogged && !activeHooks.isEmpty()) hooksLogged = true;
        }

        private static void invokeResolved(String hook) {
                if (blacklisted.contains(hook)) return;
                java.lang.invoke.MethodHandle handle = exactStaticHooks.get(hook);
                if (handle == null) return;
                try {
                        handle.invokeExact();
                } catch (Throwable t) {
                        if (blacklisted.add(hook))
                                Logger.warn("[Tick] hook " + hook + " disabled after failure: " + t);
                }
        }


        public static void completedClientCallback(Object mod,boolean gui) {
                if (!"mod_IC2".equals(mod.getClass().getName()))return;
                if(gui)clientIc2GuiHandled=true;
                else clientIc2GameHandled=true;
        }

        private static void dispatchClientFallbackHooks() {
                if (!activeHooks.contains(ENERGY_TICK) && !activeHooks.contains(WIND_TICK)) return;
                if (clientIc2GameHandled) { ++clientFallbackTicks; return; }
                Object mc = BridgeRuntime.findMinecraftInstance();
                if (mc == null) return;
                try {
                        if (mc.getClass().getField("thePlayer").get(mc) == null
                                || mc.getClass().getField("currentWorld").get(mc) == null) return;
                } catch (ReflectiveOperationException absent) { return; }
                long tick = clientFallbackTicks++;



                if (!clientIc2GameHandled) invokeResolved(ENERGY_TICK);
                if (!clientIc2GameHandled && !clientIc2GuiHandled && (tick & 127L) == 0L)
                        invokeResolved(WIND_TICK);
        }

        private static void resolveNamedStatic(String className, String methodName, boolean declared) {
                String key = className + "#" + methodName;
                if (blacklisted.contains(key) || activeHooks.contains(key)) return;
                try {
                        Class<?> type = null;
                        java.util.LinkedHashSet<ClassLoader> loaders = new java.util.LinkedHashSet<>();
                        ClassLoader shared = LegacyClassLoader.sharedOrNull();
                        if (shared != null) loaders.add(shared);
                        for (Object mod : BridgeRuntime.REGISTERED_MODS)
                                if (mod != null) loaders.add(mod.getClass().getClassLoader());
                        loaders.add(LegacyTicker.class.getClassLoader());
                        for (ClassLoader loader : loaders) {
                                try { type = Class.forName(className, false, loader); break; }
                                catch (ClassNotFoundException absent) { }
                        }
                        if (type == null) throw new ClassNotFoundException(className);
                        resolveStatic(key, type, methodName, declared);
                } catch (ClassNotFoundException e) {
                        blacklisted.add(key);
                } catch (Throwable t) {
                        blacklisted.add(key);
                        Logger.warn("[Tick] hook discovery failed for " + key + ": " + t);
                }
        }

        private static void resolveStatic(String key, Class<?> c, String name, boolean declared) {
                if (blacklisted.contains(key) || activeHooks.contains(key)) return;
                try {
                        java.lang.invoke.MethodHandle handle;
                        try {
                                Method m = declared ? c.getDeclaredMethod(name) : c.getMethod(name);
                                if (m.getReturnType() != void.class || !java.lang.reflect.Modifier.isStatic(m.getModifiers())) {
                                        blacklisted.add(key);
                                        return;
                                }
                                m.setAccessible(true);
                                handle = java.lang.invoke.MethodHandles.lookup().unreflect(m);
                        } catch (LinkageError optional) {
                                if (declared) throw optional;
                                handle = LegacyExactHook.findPublicStaticVoid(c, name, optional);
                        }
                        if (handle == null) {
                                blacklisted.add(key);
                                return;
                        }
                        exactStaticHooks.put(key, handle.asType(java.lang.invoke.MethodType.methodType(void.class)));
                        activeHooks.add(key);
                        Logger.info("[Tick] static tick hook active: " + key);
                } catch (NoSuchMethodException absent) {
                        blacklisted.add(key);
                } catch (Throwable t) {
                        blacklisted.add(key);
                        Logger.warn("[Tick] hook discovery failed for " + key + ": " + t);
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
                        Logger.debug(sb.toString());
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
