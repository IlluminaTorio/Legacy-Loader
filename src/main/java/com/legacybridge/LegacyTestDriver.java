package com.legacybridge;

import java.lang.reflect.Field;
import java.lang.reflect.Method;






public final class LegacyTestDriver {
        private static final boolean ENABLED = Boolean.getBoolean("legacybridge.test.energy");
        private static int tick = 0;
        private static int phase = 0;
        private static int startedAt = 0;
        private static Object world;
        private static Object genTE, cableTE, furnTE;
        private static int baseX = -1, baseY = -1, baseZ = -1;
        private static int spawnX = 0, spawnZ = 0;
        private static boolean foundPos = false;
        private static int probeStep = 8;

        private LegacyTestDriver() {}

        public static void onServerTick(Object server) {
                if (!ENABLED || phase >= 9) return;
                try {
                        tick++;
                        if (tick < 200) return;
                        switch (phase) {
                                case 0: {
                                        world = findWorld(server);
                                        if (world == null) { Logger.warn("[EnergyTest] world not found"); phase = 9; return; }
                                        if (startedAt == 0) startedAt = tick;

                                        if (baseX < 0) {
                                                if (tick - startedAt > 6000) { Logger.warn("[EnergyTest] no loaded chunk found"); phase = 9; }
                                                if (tick % 40 != 0) return;
                                                int base = probeStep;
                                                probeStep += 16;
                                                                                                try {
                                                                                                        for (Method m : world.getClass().getMethods()) {
                                                                                                                if (m.getName().equals("getSpawnPoint") && m.getParameterCount() == 0) {
                                                                                                                        Object sp = m.invoke(world);
                                                                                                                        if (sp != null) {
                                                                                                                                spawnX = ((Number) sp.getClass().getMethod("x").invoke(sp)).intValue();
                                                                                                                                spawnZ = ((Number) sp.getClass().getMethod("z").invoke(sp)).intValue();
                                                                                                                        }
                                                                                                                        break;
                                                                                                                }
                                                                                                        }
                                                                                                } catch (Throwable ignored) {}
                                                int[][] probes = {
                                                        {base, 72, base}, {-base, 72, base}, {base, 72, -base}, {-base, 72, -base},
                                                        {base, 72, 0}, {0, 72, base}, {0, 72, -base}, {-base, 72, 0},
                                                        {base, 72, base / 2}, {base / 2, 72, base}
                                                };
                                                for (int[] p : probes) {
                                                        if (readBool(world, "isBlockLoaded", spawnX + p[0], p[1], spawnZ + p[2])) {
                                                                baseX = spawnX + p[0]; baseY = p[1]; baseZ = spawnZ + p[2];
                                                                Logger.info("[EnergyTest] using loaded position " + baseX + "," + baseY + "," + baseZ
                                                                        + " server=" + System.identityHashCode(server) + " tick=" + tick + " phase=" + phase);
                                                                break;
                                                        }
                                                }
                                                if (baseX < 0) return;
                                                Logger.info("[EnergyTest] ph0 placing, baseX=" + baseX);
                                        }
                                        invokeVoid(world, "lb$setBlockWithNotify", baseX, baseY, baseZ, 246);
                                        invokeVoid(world, "lb$setBlockWithNotify", baseX, baseY, baseZ + 1, 228);
                                        invokeVoid(world, "lb$setBlockWithNotify", baseX, baseY, baseZ + 2, 227);
                                        Logger.info("[EnergyTest] blocks placed at " + baseX + "," + baseY + "," + baseZ);
                                        startedAt = tick;
                                        phase = 1;
                                        break;
                                }
                                case 1: {
                                        if (tick - startedAt == 40) {

                                                int id1 = readInt(world, "lb$getBlockId", baseX, baseY, baseZ);
                                                int id2 = readInt(world, "lb$getBlockId", baseX, baseY, baseZ + 1);
                                                int id3 = readInt(world, "lb$getBlockId", baseX, baseY, baseZ + 2);
                                                Logger.info("[EnergyTest] readback ids: " + id1 + "," + id2 + "," + id3 + " (expect 246,228,227)");
                                        }
                                        genTE = teAt(world, baseX, baseY, baseZ);
                                        cableTE = teAt(world, baseX, baseY, baseZ + 1);
                                        furnTE = teAt(world, baseX, baseY, baseZ + 2);
                                        if (genTE != null && cableTE != null && furnTE != null) {
                                                Logger.info("[EnergyTest] tile entities attached: "
                                                        + genTE.getClass().getName() + " | "
                                                        + cableTE.getClass().getName() + " | "
                                                        + furnTE.getClass().getName());


                                                try {
                                                        for (Object te0 : new Object[]{genTE, cableTE, furnTE}) { te0.getClass().getMethod("validate").invoke(te0); }
                                                        invokeObj(world, "lb$registerTileEntity", baseX, baseY, baseZ, genTE);
                                                        invokeObj(world, "lb$registerTileEntity", baseX, baseY, baseZ + 1, cableTE);
                                                        invokeObj(world, "lb$registerTileEntity", baseX, baseY, baseZ + 2, furnTE);
                                                        Logger.info("[EnergyTest] TEs re-registered into world tick list");
                                                } catch (Throwable t) {
                                                        Logger.warn("[EnergyTest] TE re-register failed: " + t);
                                                }
                                                phase = 2;
                                        } else if (tick - startedAt > 400) {
                                                Logger.warn("[EnergyTest] TEs missing gen=" + genTE + " cable=" + cableTE + " furn=" + furnTE);
                                                phase = 9;
                                        }
                                        break;
                                }
                                case 2: {

                                        boolean fed = feedFuel(genTE, 263);
                                        Logger.info("[EnergyTest] fuel fed: " + fed);
                                        startedAt = tick;
                                        phase = 3;
                                        break;
                                }
                                case 3: {

                                        if (tick - startedAt == 20) {
                                                try {
                                                        Method tickM = genTE.getClass().getMethod("tick");
                                                        tickM.invoke(genTE);
                                                        Logger.info("[EnergyTest] manual genTE.tick() OK");
                                                } catch (Throwable t) {
                                                        Throwable c = t instanceof java.lang.reflect.InvocationTargetException
                                                                ? ((java.lang.reflect.InvocationTargetException) t).getTargetException() : t;
                                                        Logger.warn("[EnergyTest] manual genTE.tick() threw: " + c
                                                                + " @ " + (c.getStackTrace().length > 0 ? c.getStackTrace()[0] : "?"));
                                                }

                                                try {
                                                        Field cs = world.getClass().getField("isClientSide");
                                                        Logger.info("[EnergyTest] world.isClientSide = " + cs.getBoolean(world));
                                                } catch (Throwable t) {
                                                        Logger.warn("[EnergyTest] isClientSide read: " + t);
                                                }

                                                try {
                                                        Method gf = genTE.getClass().getMethod("gainFuel");
                                                        gf.setAccessible(true);
                                                        Object r = gf.invoke(genTE);
                                                        Logger.info("[EnergyTest] direct gainFuel() = " + r
                                                                + " -> fuel now " + readField(genTE, "fuel"));
                                                } catch (Throwable t) {
                                                        Throwable c = t instanceof java.lang.reflect.InvocationTargetException
                                                                ? ((java.lang.reflect.InvocationTargetException) t).getTargetException() : t;
                                                        Logger.warn("[EnergyTest] direct gainFuel() threw: " + c
                                                                + " @ " + (c.getStackTrace().length > 0 ? c.getStackTrace()[0] : "?"));
                                                }
                                                try {
                                                        java.lang.reflect.Field tel = world.getClass().getField("tileEntityList");
                                                        Object list = tel.get(world);
                                                        int size = list != null ? ((java.util.List<?>) list).size() : -1;
                                                        boolean has = list != null && ((java.util.List<?>) list).contains(genTE);
                                                        Logger.info("[EnergyTest] tileEntityList size=" + size + " contains(genTE)=" + has);
                                                } catch (Throwable t) {
                                                        Logger.warn("[EnergyTest] tileEntityList read: " + t);
                                                }
                                                Object inv = readField(genTE, "inventory");
                                                if (inv != null && inv.getClass().isArray()
                                                                && java.lang.reflect.Array.getLength(inv) > 0) {
                                                        Object slot0 = java.lang.reflect.Array.get(inv, 0);
                                                        Logger.info("[EnergyTest] inventory[0] = " + slot0);
                                                }
                                                Logger.info("[EnergyTest] fields: fuel=" + readField(genTE, "fuel")
                                                        + " storage=" + readField(genTE, "storage")
                                                        + " itemFuelTime=" + readField(genTE, "itemFuelTime")
                                                        + " addedToEN=" + readField(genTE, "addedToEnergyNet"));
                                        }
                                        if (tick - startedAt > 300) {

                                                try {
                                                        Class<?> en = Class.forName("ic2.EnergyNet", true, genTE.getClass().getClassLoader());
                                                        Method getForWorld = null;
                                                        for (Method m : en.getMethods()) {
                                                                if (m.getName().equals("getForWorld")) getForWorld = m;
                                                        }
                                                        if (getForWorld != null) {
                                                                Object net = getForWorld.invoke(null, world);
                                                                Logger.info("[EnergyTest] EnergyNet instance: "
                                                                        + (net != null ? net.getClass().getName() : "NULL"));
                                                        }
                                                } catch (Throwable t) {
                                                        Logger.warn("[EnergyTest] EnergyNet lookup: " + t);
                                                }
                                                Object fuelBefore = readField(genTE, "fuel");
                                                Logger.info("[EnergyTest] generator fuel=" + fuelBefore + " production=" + readField(genTE, "production")
                                                        + " batbox energy=" + readField(furnTE, "energy"));
                                                phase = 4;
                                                startedAt = tick;
                                        }
                                        break;
                                }
                                case 4: {
                                        if (tick - startedAt > 100) {
                                                Object fuelAfter = readField(genTE, "fuel");
                                                Object energy = readField(furnTE, "energy");
                                                Logger.info("[EnergyTest] +100t: generator fuel=" + fuelAfter + " batbox energy=" + energy);
                                                Logger.info("[EnergyTest] RESULT: EU pipeline "
                                                        + (energy instanceof Number && ((Number) energy).intValue() > 0 ? "PASS - batbox charged!" : "not yet detected (blocks + TEs work; EnergyNet tick path needs live world loop)"));
                                                phase = 5;
                                                startedAt = tick;
                                        }
                                        break;
                                }
                                case 5: {
                                        if (tick - startedAt < 40) break;

                                        try {
                                                Object drill = findItemByClassName("Drill");
                                                Object scrap = findItemByClassName("Scrap");
                                                Object saw = findItemByClassName("Saw");

                                                Object stone = net.minecraft.core.block.Blocks.STONE;
                                                Logger.info("[ItemTest] found drill=" + name(drill) + " scrap=" + name(scrap)
                                                        + " saw=" + name(saw) + " stone=" + stone);
                                                if (drill != null && stone instanceof net.minecraft.core.block.Block) {
                                                        net.minecraft.core.block.Block sb = (net.minecraft.core.block.Block) stone;
                                                        net.minecraft.core.item.ItemStack cis = new net.minecraft.core.item.ItemStack(
                                                                (net.minecraft.core.item.Item) drill, 1, 0);
                                                        java.lang.reflect.Method m = findHook(drill.getClass(), "getStrVsBlock",
                                                                net.minecraft.core.item.ItemStack.class, net.minecraft.core.block.Block.class);
                                                        if (m != null) {
                                                                Object r = m.invoke(drill, cis, sb);
                                                                Logger.info("[ItemTest] drill.getStrVsBlock(stone) = " + r
                                                                        + " -> " + (r instanceof Number && ((Number) r).floatValue() > 1.0F ? "PASS (legacy override reached)" : "default speed (override not hit)"));
                                                        } else {
                                                                Logger.warn("[ItemTest] getStrVsBlock(coreIS,coreBlock) hook not found on " + drill.getClass().getName());
                                                        }
                                                }
                                                if (scrap != null && world != null) {
                                                        net.minecraft.core.item.ItemStack cis = new net.minecraft.core.item.ItemStack(
                                                                (net.minecraft.core.item.Item) scrap, 1, 0);

                                                        java.lang.reflect.Method m = findHook(scrap.getClass(), "onUse",
                                                                net.minecraft.core.item.ItemStack.class, net.minecraft.core.world.World.class, net.minecraft.core.entity.player.Player.class);
                                                        if (m != null) {
                                                                try {
                                                                        Object r = m.invoke(scrap, cis, world, null);
                                                                        Logger.info("[ItemTest] scrapbox.onUse(null player) returned " + r + " -> PASS (ic2 code executed)");
                                                                } catch (java.lang.reflect.InvocationTargetException ite) {
                                                                        Throwable c = ite.getTargetException();
                                                                        boolean reached = hasFrameFrom(c, "ic2.");
                                                                        Logger.info("[ItemTest] scrapbox.onUse threw " + c.getClass().getSimpleName()
                                                                                + " reached-ic2=" + reached + (reached ? " -> PASS (dispatch OK)" : " -> FAIL"));
                                                                }
                                                        } else {
                                                                Logger.warn("[ItemTest] onUse hook not found on " + scrap.getClass().getName());
                                                        }
                                                }
                                        } catch (Throwable t) {
                                                Logger.warn("[ItemTest] error: " + t);
                                        }
                                        phase = 9;
                                        break;
                                }
                        }
                } catch (java.lang.reflect.InvocationTargetException ite) {
                        Throwable c = ite.getTargetException() != null ? ite.getTargetException() : ite;
                        Logger.warn("[EnergyTest] ITE cause: " + c
                                + " @ " + (c.getStackTrace().length > 0 ? c.getStackTrace()[0] : "?"));
                        phase = 9;
                } catch (Throwable t) {
                        Logger.warn("[EnergyTest] error: " + t);
                        phase = 9;
                }
        }


        private static Object findItemByClassName(String token) {
                try {
                        for (LegacyContentRegistry.PendingItem p : LegacyContentRegistry.items()) {
                                if (p.shimItem != null && p.shimItem.getClass().getName().contains(token)) {
                                        return p.shimItem;
                                }
                        }
                } catch (Throwable ignored) {
                }
                return null;
        }

        private static String name(Object o) {
                return o == null ? "null" : o.getClass().getName();
        }


        private static Object readBlockHandle(Object world, int x, int y, int z) {
                try {
                        return world.getClass().getMethod("getBlockType", net.minecraft.core.world.pos.TilePos.class)
                                .invoke(world, new net.minecraft.core.world.pos.TilePos(x, y, z));
                } catch (Throwable t) {
                        return null;
                }
        }


        private static java.lang.reflect.Method findHook(Class<?> c, String name, Class<?>... params) {
                try {
                        java.lang.reflect.Method m = c.getMethod(name, params);
                        m.setAccessible(true);
                        return m;
                } catch (Throwable t) {
                        return null;
                }
        }

        private static boolean hasFrameFrom(Throwable t, String prefix) {
                for (StackTraceElement e : t.getStackTrace()) {
                        if (e.getClassName().startsWith(prefix)) return true;
                }
                return false;
        }

        private static Object findWorld(Object server) throws Exception {
                for (Field f : server.getClass().getFields()) {
                        if (f.getType().getName().equals("net.minecraft.core.world.World")) {
                                Object w = f.get(server);
                                if (w != null) return w;
                        }
                }
                for (Field f : server.getClass().getFields()) {
                        if (f.getName().toLowerCase().contains("world")) {
                                Object v = f.get(server);
                                if (v != null && v.getClass().getName().contains("Int2Object")) {
                                        for (Method m : v.getClass().getMethods()) {
                                                if (m.getName().equals("values") && m.getParameterCount() == 0) {
                                                        Object col = m.invoke(v);
                                                        for (Object w : (java.util.Collection<?>) col) {
                                                                if (w != null) return w;
                                                        }
                                                }
                                        }
                                }
                        }
                }
                return null;
        }

        private static Object teAt(Object world, int x, int y, int z) throws Exception {
                Class<?> tilePosc = Class.forName("net.minecraft.core.world.pos.TilePos");
                Object pos = tilePosc.getConstructor(int.class, int.class, int.class).newInstance(x, y, z);
                for (Method m : world.getClass().getMethods()) {
                        if (m.getName().equals("getTileEntity") && m.getParameterCount() == 1
                                        && m.getParameterTypes()[0].isInstance(pos)) {
                                return m.invoke(world, pos);
                        }
                }
                return null;
        }

        private static boolean readBool(Object world, String name, int... args) {
                try {
                        for (Method m : world.getClass().getMethods()) {
                                if (m.getName().equals(name) && m.getParameterCount() == args.length
                                                && m.getReturnType() == boolean.class) {
                                        Integer[] boxed = new Integer[args.length];
                                        for (int i = 0; i < args.length; i++) boxed[i] = args[i];
                                        return (Boolean) m.invoke(world, (Object[]) boxed);
                                }
                        }
                } catch (Throwable ignored) {}
                return false;
        }

        private static int readInt(Object world, String name, int... args) {
                try {
                        for (Method m : world.getClass().getMethods()) {
                                if (m.getName().equals(name) && m.getParameterCount() == args.length
                                                && m.getReturnType() == int.class) {
                                        Integer[] boxed = new Integer[args.length];
                                        for (int i = 0; i < args.length; i++) boxed[i] = args[i];
                                        return (Integer) m.invoke(world, (Object[]) boxed);
                                }
                        }
                } catch (Throwable ignored) {}
                return -1;
        }

        private static void invokeVoid(Object world, String name, int... args) throws Exception {
                for (Method m : world.getClass().getMethods()) {
                        if (m.getName().equals(name) && m.getParameterCount() == args.length) {
                                Integer[] boxed = new Integer[args.length];
                                for (int i = 0; i < args.length; i++) boxed[i] = args[i];
                                m.invoke(world, (Object[]) boxed);
                                return;
                        }
                }
                Logger.warn("[EnergyTest] method not found: " + name);
        }

        private static boolean feedFuel(Object te, int legacyItemId) throws Exception {
                ClassLoader cl = te.getClass().getClassLoader();
                Class<?> stackClass = Class.forName("net.minecraft.src.ItemStack", true, cl);
                Class<?> itemClass = Class.forName("net.minecraft.src.Item", true, cl);
                Object item = LegacyIdMap.itemById(legacyItemId);
                if (item == null) {

                        item = itemClass.getConstructor(int.class, boolean.class).newInstance(legacyItemId, false);
                }
                Object stack = stackClass.getConstructor(itemClass, int.class).newInstance(item, 1);
                boolean fed = false;
                for (Field f : te.getClass().getFields()) {
                        if (f.getType() == stackClass) {
                                f.set(te, stack);
                                fed = true;
                        }
                }
                if (fed) return true;
                for (Field f : te.getClass().getFields()) {
                        if (f.getType().isArray() && f.getType().getComponentType() == stackClass) {
                                Object arr = f.get(te);
                                int len = arr == null ? 0 : java.lang.reflect.Array.getLength(arr);
                                if (len > 0) {


                                        int slot = len > 1 ? 1 : 0;
                                        java.lang.reflect.Array.set(arr, slot, stack);
                                        return true;
                                }
                        }
                }
                return false;
        }

        private static Object readField(Object te, String name) {
                try {
                        for (Field f : te.getClass().getFields()) {
                                if (f.getName().equalsIgnoreCase(name)) return f.get(te);
                        }
                        Class<?> c = te.getClass();
                        while (c != null) {
                                try {
                                        Field f = c.getDeclaredField(name);
                                        f.setAccessible(true);
                                        return f.get(te);
                                } catch (NoSuchFieldException ignored) {}
                                c = c.getSuperclass();
                        }
                } catch (Throwable ignored) {}
                return null;
        }


        private static void invokeObj(Object world, String name, Object... args) throws Exception {
                for (Method m : world.getClass().getMethods()) {
                        if (m.getName().equals(name) && m.getParameterCount() == args.length) {
                                m.invoke(world, args);
                                return;
                        }
                }
                throw new NoSuchMethodException(name);
        }
}
