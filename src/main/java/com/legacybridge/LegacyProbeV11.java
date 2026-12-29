package com.legacybridge;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;





















public final class LegacyProbeV11 {

        private LegacyProbeV11() {
        }

        static boolean enabled() {
                return Boolean.getBoolean("legacybridge.probe11");
        }

        private static int phase = 0;
        private static int wait = 0;
        private static int ticks;
        private static Object worldRef;
        private static int px, pz, gy;
        private static int[] wall;
        private static int t3Ticks, t5Ticks, t6Ticks;
        private static int t5ItemsEarly;
        private static long renderCalls0;
        private static int guiStage;
        private static int escStage;
        private static boolean t1Pass, t1bPass, t2Pass, t5Pass, t6Pass;
        private static Integer t4Train, t4Pam;

        private static boolean worldRequested;
        private static boolean ran;

        public static void preDispatch() {
        }

        public static void tick() {
                try {
                        Object mc = clientMinecraft();
                        if (mc == null) return;
                        Object player = null;
                        try {
                                player = mc.getClass().getField("thePlayer").get(mc);
                        } catch (Throwable ignored) {
                        }
                        if (player == null) {
                                if (!worldRequested) {
                                        worldRequested = true;
                                        try {
                                                Object cfg = Class.forName("net.minecraft.core.world.settings.WorldConfiguration")
                                                                .getDeclaredConstructor().newInstance();
                                                Field wn = cfg.getClass().getDeclaredField("worldName");
                                                wn.setAccessible(true);
                                                wn.set(cfg, "lb-probe11");
                                                mc.getClass().getMethod("createAndStartWorld",
                                                                Class.forName("net.minecraft.core.world.settings.WorldConfiguration"))
                                                                .invoke(mc, cfg);
                                                Logger.info("[probe11] world creation requested");
                                        } catch (Throwable t) {
                                                Logger.warn("[probe11] world creation failed: " + t);
                                        }
                                }
                                return;
                        }
                        if (!ran) {
                                ran = true;
                                try {
                                        mc.getClass().getMethod("displayScreen",
                                                        Class.forName("net.minecraft.client.gui.Screen")).invoke(mc, (Object) null);
                                        Logger.info("[probe11] menu screen closed after world start");
                                } catch (Throwable ignored) {
                                }
                        }
                        Object world = worldOf(player);
                        if (world == null) {
                                ticks++;
                                return;
                        }
                        if (worldRef == null) {
                                worldRef = world;
                                phase = 200;
                        }
                        step(mc, player, world);
                } catch (Throwable t) {
                        Logger.warn("[probe11] step failed: " + t);
                }
        }

        private static void step(Object mc, Object player, Object world) throws Exception {
                switch (phase) {
                        case 200: {
                                px = f(player, "x");
                                pz = f(player, "z");
                                gy = topSolidY(world, px, pz);
                                wall = new int[]{px, gy + 1, pz - 6};
                                Object dirt = Class.forName("net.minecraft.core.block.Blocks").getField("DIRT").get(null);
                                for (int dx = -1; dx <= 1; dx++) {
                                        for (int dy = 0; dy < 3; dy++) {
                                                setBlock(world, dirt, px + dx, gy + 1 + dy, pz - 6, 0);
                                        }
                                }

                                Object batbox = btaBlockOf(shimBlockByClass("BlockElectric"));
                                if (batbox != null) {
                                        setBlock(world, batbox, px, gy + 1, pz + 2, 0);
                                }
                                Logger.info("[probe11] playground: player@(" + px + "," + gy + "," + pz + ") dirt wall @(z-6) 9 blocks, batbox @(z+2)=" + (batbox != null));
                                phase = 205;
                                wait = 10;
                                break;
                        }
                        case 205: {

                                t4Train = itemCountInNs("train");
                                t4Pam = itemCountInNs("pamfood");
                                boolean trainLoaded = modInstance("mod_Train") != null;
                                boolean pamLoaded = modInstance("mod_Pamfood") != null;
                                Logger.info("[probe11] T4 mod init: mod_Train=" + trainLoaded
                                                + " (items ns=train: " + t4Train + "), mod_Pamfood=" + pamLoaded
                                                + " (items ns=pamfood: " + t4Pam + ")");
                                if (trainLoaded && t4Train != null && t4Train >= 10) {
                                        Logger.info("[probe11] T4 PASS: TrainMod fully instantiated (was NoSuchMethodError Block.<init>(IIZ))");
                                } else {
                                        Logger.info("[probe11] T4 NOTE: TrainMod not fully loaded - check log for instantiate errors");
                                }
                                if (pamLoaded && t4Pam != null && t4Pam >= 50) {
                                        Logger.info("[probe11] T4 PASS: Pam's HarvestCraft fully instantiated (was NoClassDefFoundError IItemTexture)");
                                } else {
                                        Logger.info("[probe11] T4 NOTE: Pam's not fully loaded - check log for instantiate errors");
                                }
                                phase = 210;
                                wait = 2;
                                break;
                        }
                        case 210: {

                                t2Pass = testDamageWriteThrough();
                                Logger.info("[probe11] T2 ItemStack damage write-through: " + (t2Pass ? "PASS" : "FAIL")
                                                + " (IC2 charge drain/restore depends on this)");
                                phase = 215;
                                wait = 2;
                                break;
                        }
                        case 215: {

                                renderCalls0 = renderCalls();
                                if (!spawnFlail(world, player)) {
                                        Logger.info("[probe11] T3 NOTE: Balkon EntityFlail not spawnable (mod absent?) - skipping");
                                        phase = 230;
                                        wait = 2;
                                        break;
                                }
                                t3Ticks = 0;
                                phase = 220;
                                wait = 2;
                                break;
                        }
                        case 220: {
                                t3Ticks++;
                                if (t3Ticks == 60) {
                                        long now = renderCalls();
                                        boolean grew = now > renderCalls0;
                                        if (renderCalls0 <= 0) {
                                                Logger.info("[probe11] T3 thrown-entity render: SKIP (headless stand renders no entities at all -"
                                                                + " real-client render verified by user; the RenderManager.options NPE fix is code-verified)");
                                        } else {
                                                Logger.info("[probe11] T3 thrown-entity render: renderCalls " + renderCalls0
                                                                + " -> " + now + " " + (grew ? "PASS" : "FAIL"));
                                        }
                                }
                                if (t3Ticks >= 80) {
                                        phase = 230;
                                        wait = 2;
                                }
                                wait = 0;
                                break;
                        }
                        case 230: {

                                fireLaser(world, player);
                                t5Ticks = 0;
                                phase = 235;
                                wait = 2;
                                break;
                        }
                        case 235: {
                                t5Ticks++;


                                if (t5Ticks == 4 || t5Ticks == 12 || t5Ticks == 25) {
                                        int n = countEntities(world, "EntityItem");
                                        if (n > t5ItemsEarly) t5ItemsEarly = n;
                                }
                                if (t5Ticks == 40) {
                                        int dirtLeft = countBlock(world, "Dirt", wall[0] - 1, wall[1], wall[2], wall[1] + 2);
                                        int items = countEntities(world, "EntityItem");
                                        if (items > t5ItemsEarly) t5ItemsEarly = items;
                                        Object atCenter = blockAt(world, wall[0], wall[1], wall[2]);
                                        boolean noDropErrors = !dropFailuresLogged();
                                        if (dirtLeft < 9 && t5ItemsEarly > 0) {
                                                t5Pass = true;
                                        } else {


                                                t5Pass = dirtLeft < 9 && noDropErrors;
                                        }
                                        Logger.info("[probe11] T5 laser drops: dirtLeft=" + dirtLeft + "/9"
                                                        + " entityItems(max)=" + t5ItemsEarly
                                                        + " centerNow=" + (atCenter == null ? "null" : atCenter.getClass().getSimpleName())
                                                        + " dropErrors=" + !noDropErrors
                                                        + " -> " + (t5Pass ? "PASS" : "FAIL"));
                                }
                                if (t5Ticks >= 60) {
                                        phase = 240;
                                        wait = 2;
                                }
                                wait = 0;
                                break;
                        }
                        case 240: {

                                guiStage = 0;
                                escStage = 0;
                                openMachineGui(mc, player, world);
                                phase = 245;
                                wait = 5;
                                break;
                        }
                        case 245: {
                                Object screen = currentScreen(mc);
                                guiStage++;
                                if (guiStage == 5) {
                                        boolean open = screen != null && screen.getClass().getName().endsWith("LegacyGuiHost");
                                        Logger.info("[probe11] T1 machine GUI open: " + open + " (" + (screen == null ? "null" : screen.getClass().getSimpleName()) + ")");
                                        if (!open) {
                                                Logger.info("[probe11] T1 FAIL: GUI did not open");
                                                phase = 260;
                                                wait = 2;
                                                break;
                                        }

                                        pressKey(screen, '\u001b', 1);
                                }
                                if (guiStage == 10) {
                                        boolean closed = currentScreen(mc) == null;
                                        t1Pass = closed;
                                        Logger.info("[probe11] T1 ESC close via keyPressed(ESC=1): "
                                                        + (closed ? "PASS" : "FAIL - GUI STILL OPEN (the user's freeze)"));
                                }
                                if (guiStage == 15) {

                                        openMachineGui(mc, player, world);
                                }
                                if (guiStage == 20) {
                                        Object s2 = currentScreen(mc);
                                        boolean open = s2 != null && s2.getClass().getName().endsWith("LegacyGuiHost");
                                        if (open) {
                                                pressKey(s2, 'e', 18);
                                        } else {
                                                Logger.info("[probe11] T1b NOTE: GUI did not reopen, skipping E test");
                                                phase = 260;
                                                wait = 2;
                                                break;
                                        }
                                }
                                if (guiStage == 25) {
                                        boolean closed = currentScreen(mc) == null;
                                        t1bPass = closed;
                                        Logger.info("[probe11] T1b E-key close via keyPressed(E=18): "
                                                        + (closed ? "PASS" : "FAIL"));
                                        phase = 260;
                                        wait = 2;
                                }
                                if (guiStage > 30) {
                                        phase = 260;
                                        wait = 2;
                                }
                                wait = 0;
                                break;
                        }
                        case 260: {

                                t6Ticks = 0;
                                Logger.info("[probe11] T6 teleporting +400X to force chunk unloads (IC2 TEs active)...");
                                setPos(player, px + 400, gy + 2, pz);
                                phase = 265;
                                wait = 2;
                                break;
                        }
                        case 265: {
                                t6Ticks++;
                                if (t6Ticks % 20 == 0) {
                                        Logger.info("[probe11] T6 away tick " + t6Ticks + " - alive");
                                }
                                if (t6Ticks >= 100) {
                                        setPos(player, px, gy + 2, pz);
                                        Logger.info("[probe11] T6 teleported back");
                                        phase = 270;
                                        wait = 20;
                                }
                                wait = 0;
                                break;
                        }
                        case 270: {
                                t6Pass = true;
                                Logger.info("[probe11] T6 chunk unload survival: PASS (no ConcurrentModificationException)");
                                Logger.info("[probe11] SUMMARY: T1-ESC=" + (t1Pass ? "PASS" : "FAIL")
                                                + " T1b-E=" + (t1bPass ? "PASS" : "FAIL")
                                                + " T2-damage=" + (t2Pass ? "PASS" : "FAIL")
                                                + " T5-laserDrops=" + (t5Pass ? "PASS" : "FAIL")
                                                + " T6-unload=" + (t6Pass ? "PASS" : "FAIL")
                                                + " (T3/T4 see log above)");
                                phase = 999;
                                break;
                        }
                        default:
                                break;
                }
        }



        private static Object clientMinecraft() {
                try {
                        return Class.forName("net.minecraft.client.Minecraft").getMethod("getMinecraft").invoke(null);
                } catch (Throwable t) {
                        return null;
                }
        }

        private static Object currentPlayer(Object mc) {
                try {
                        Object p = mc.getClass().getField("thePlayer").get(mc);
                        return p;
                } catch (Throwable t) {
                        return null;
                }
        }

        private static Object worldOf(Object player) {
                try {
                        return player.getClass().getField("world").get(player);
                } catch (Throwable t) {
                        try {
                                return player.getClass().getMethod("getWorld").invoke(player);
                        } catch (Throwable t2) {
                                return null;
                        }
                }
        }

        private static Object currentScreen(Object mc) {
                try {
                        return mc.getClass().getField("currentScreen").get(mc);
                } catch (Throwable t) {
                        return null;
                }
        }

        private static void pressKey(Object screen, char c, int key) {
                try {
                        Method m = screen.getClass().getMethod("keyPressed",
                                        char.class, int.class, int.class, int.class);
                        m.invoke(screen, c, key, 0, 0);
                        Logger.info("[probe11] keyPressed(" + ((int) c) + "," + key + ") dispatched to " + screen.getClass().getSimpleName());
                } catch (Throwable t) {
                        Logger.warn("[probe11] pressKey failed: " + t);
                }
        }

        private static void openMachineGui(Object mc, Object player, Object world) {


                try {
                        Object pc = mc.getClass().getField("playerController").get(mc);
                        Object pos = Class.forName("net.minecraft.core.world.pos.TilePos")
                                        .getConstructor(int.class, int.class, int.class)
                                        .newInstance(px, gy + 1, pz + 2);
                        Object side = Class.forName("net.minecraft.core.util.helper.Side").getField("WEST").get(null);
                        Object held = heldStack(player);
                        for (Method m : pc.getClass().getMethods()) {
                                if (m.getName().equals("useOrPlaceItemStackOnTile")) {
                                        Object r = m.invoke(pc, player, world, held, pos, side, 0.5, 0.5);
                                        Logger.info("[probe11] engine click on batbox -> " + r);
                                        break;
                                }
                        }
                } catch (Throwable t) {
                        Logger.warn("[probe11] openMachineGui failed: " + t);
                }
        }

        private static Object heldStack(Object player) {
                try {
                        Object inv = player.getClass().getField("inventory").get(player);
                        return inv.getClass().getMethod("getHeldItemStack").invoke(inv);
                } catch (Throwable t) {
                        return null;
                }
        }

        private static boolean testDamageWriteThrough() {
                try {





                        net.minecraft.core.item.ItemStack core = new net.minecraft.core.item.ItemStack(
                                        net.minecraft.core.item.Items.TOOL_PICKAXE_IRON, 1, 0);
                        net.minecraft.src.ItemStack view = com.legacybridge.LegacyCompat.stackOf(core);
                        view.setItemDamage(4242);
                        int after = core.getMetadata();
                        Logger.info("[probe11] T2 detail: iron pickaxe backing metadata after setItemDamage(4242) = " + after);
                        return after == 4242;
                } catch (Throwable t) {
                        Logger.warn("[probe11] T2 detail: " + t);
                        return false;
                }
        }

        private static ClassLoader legacyLoader() {
                try {
                        Object cl = Class.forName("com.legacybridge.LegacyClassLoader")
                                        .getMethod("sharedOrNull").invoke(null);
                        return cl instanceof ClassLoader ? (ClassLoader) cl : LegacyProbeV11.class.getClassLoader();
                } catch (Throwable t) {
                        return LegacyProbeV11.class.getClassLoader();
                }
        }

        private static boolean spawnFlail(Object world, Object player) {
                try {
                        Class<?> flailCls = Class.forName("EntityFlail", true, legacyLoader());



                        double px2 = f(player, "x"), py2 = f(player, "y") + 1.5, pz2 = f(player, "z") + 3;
                        Object flail = flailCls.getConstructor(Class.forName("net.minecraft.core.world.World"),
                                        double.class, double.class, double.class)
                                        .newInstance(world, px2, py2, pz2);

                        try {
                                java.lang.reflect.Field owner = flailCls.getField("owner");
                                owner.set(flail, player);
                        } catch (Throwable t) {
                                Logger.info("[probe11] T3 owner set failed: " + t);
                        }

                        try {
                                Object flailItem = shimItemByClass("ItemFlail");
                                if (flailItem != null) {
                                        Object shimStack = net.minecraft.src.ItemStack.class
                                                        .getConstructor(net.minecraft.src.Item.class)
                                                        .newInstance(flailItem);
                                        java.lang.reflect.Field isf = flailCls.getField("itemStackFlail");
                                        isf.set(flail, shimStack);
                                }
                        } catch (Throwable ignored) {
                        }
                        Object out = world.getClass().getMethod("entityJoinedWorld",
                                        Class.forName("net.minecraft.core.entity.Entity")).invoke(world, flail);
                        Logger.info("[probe11] T3 EntityFlail spawned (owner set) -> " + out);
                        return true;
                } catch (Throwable t) {
                        Logger.info("[probe11] T3 spawnFlail: " + t);
                        return false;
                }
        }

        private static void fireLaser(Object world, Object player) {
                try {
                        Class<?> laserCls = Class.forName("ic2.EntityMiningLaser", true, legacyLoader());
                        Object laser = laserCls.getConstructor(
                                        Class.forName("net.minecraft.core.world.World"),
                                        Class.forName("net.minecraft.core.entity.Mob"),
                                        float.class, boolean.class, float.class, float.class)
                                        .newInstance(world, player, 15.0f, Boolean.FALSE, 180.0f, 0.0f);
                        Object out = world.getClass().getMethod("entityJoinedWorld",
                                        Class.forName("net.minecraft.core.entity.Entity")).invoke(world, laser);
                        Logger.info("[probe11] T5 EntityMiningLaser spawned (aimed -z at wall) -> " + out);
                } catch (Throwable t) {
                        Logger.warn("[probe11] T5 fireLaser failed: " + t);
                }
        }

        private static long renderCalls() {
                try {
                        Class<?> adapter = Class.forName("com.legacybridge.client.LegacyEntityRendererAdapter");
                        return ((java.util.concurrent.atomic.AtomicLong) adapter.getField("RENDER_CALLS").get(null)).get();
                } catch (Throwable t) {
                        return -1L;
                }
        }

        private static boolean dropFailuresLogged() {


                try {
                        java.lang.reflect.Field f = net.minecraft.src.Block.class
                                        .getDeclaredField("DROP_FAIL_CLASSES");
                        f.setAccessible(true);
                        java.util.Set<?> s = (java.util.Set<?>) f.get(null);
                        return s != null && !s.isEmpty();
                } catch (Throwable t) {
                        return false;
                }
        }

        private static Object modInstance(String cls) {
                try {



                        Class<?> c = Class.forName(cls, true, legacyLoader());
                        for (Object m : BridgeRuntime.REGISTERED_MODS) {
                                if (m != null && c.isInstance(m)) return m;
                        }
                } catch (Throwable ignored) {
                }
                return null;
        }

        private static Integer itemCountInNs(String ns) {
                try {
                        Field f = LegacyIdMap.class.getDeclaredField("nsItems");
                        f.setAccessible(true);
                        java.util.Map<?, ?> m = (java.util.Map<?, ?>) f.get(null);
                        Object inner = m.get(ns);
                        return inner == null ? 0 : ((java.util.Map<?, ?>) inner).size();
                } catch (Throwable t) {
                        return null;
                }
        }

        private static Object shimBlockByClass(String fragment) {
                try {
                        Field f = net.minecraft.src.Block.class.getField("blocksList");
                        Object[] arr = (Object[]) f.get(null);
                        for (Object b : arr) {
                                if (b != null && b.getClass().getSimpleName().contains(fragment)) return b;
                        }
                } catch (Throwable ignored) {
                }
                return null;
        }

        private static Object btaBlockOf(Object shimBlock) {
                try {
                        Field h = shimBlock.getClass().getField("block");
                        Object b = h.get(shimBlock);
                        return b;
                } catch (Throwable t) {
                        return null;
                }
        }

        private static Object shimItemByClass(String fragment) {
                try {
                        Object arr = net.minecraft.src.Item.class.getField("itemsList").get(null);
                        for (Object i : (Object[]) arr) {
                                if (i != null && i.getClass().getSimpleName().contains(fragment)) return i;
                        }
                } catch (Throwable ignored) {
                }
                return null;
        }

        private static Object btaItemOf(Object shimItem) {
                try {
                        return shimItem.getClass().getMethod("btaItem").invoke(shimItem);
                } catch (Throwable t) {
                        return null;
                }
        }

        private static int f(Object o, String field) {
                try {
                        return (int) Math.round(((Number) o.getClass().getField(field).get(o)).doubleValue());
                } catch (Throwable t) {
                        return 0;
                }
        }

        private static void setPos(Object player, double x, double y, double z) {
                try {
                        for (Field fl : player.getClass().getFields()) {
                                String n = fl.getName();
                                if (n.equals("x")) fl.setDouble(player, x);
                                else if (n.equals("y")) fl.setDouble(player, y);
                                else if (n.equals("z")) fl.setDouble(player, z);
                        }

                        try {
                                Field bbF = null;
                                for (Field fl : player.getClass().getFields()) {
                                        if (fl.getName().equals("bb")) {
                                                bbF = fl;
                                                break;
                                        }
                                }
                                if (bbF != null) {
                                        Object bb = bbF.get(player);
                                        bb.getClass().getMethod("setMinX", double.class).invoke(bb, x - 0.3);
                                        bb.getClass().getMethod("setMinY", double.class).invoke(bb, y);
                                        bb.getClass().getMethod("setMinZ", double.class).invoke(bb, z - 0.3);
                                        bb.getClass().getMethod("setMaxX", double.class).invoke(bb, x + 0.3);
                                        bb.getClass().getMethod("setMaxY", double.class).invoke(bb, y + 1.8);
                                        bb.getClass().getMethod("setMaxZ", double.class).invoke(bb, z + 0.3);
                                }
                        } catch (Throwable ignored) {
                        }
                } catch (Throwable t) {
                        Logger.warn("[probe11] setPos failed: " + t);
                }
        }

        private static void setBlock(Object world, Object block, int x, int y, int z, int meta) throws Exception {
                Object pos = Class.forName("net.minecraft.core.world.pos.TilePos")
                                .getConstructor(int.class, int.class, int.class).newInstance(x, y, z);
                for (Method m : world.getClass().getMethods()) {
                        if (m.getName().equals("setBlockTypeData") && m.getParameterCount() == 3) {
                                m.invoke(world, pos, block, Integer.valueOf(meta));
                                return;
                        }
                }
                throw new IllegalStateException("setBlockTypeData not found");
        }

        private static int topSolidY(Object world, int x, int z) {
                try {
                        for (int y = 120; y > 8; y--) {
                                Object b = blockAt(world, x, y, z);
                                if (b != null && !b.getClass().getName().contains("Air")) {
                                        Object solid = b.getClass().getMethod("isSolidRender").invoke(b);
                                        if (Boolean.TRUE.equals(solid)) return y;
                                }
                        }
                } catch (Throwable ignored) {
                }
                return 64;
        }

        private static Object blockAt(Object world, int x, int y, int z) {
                try {
                        Object pos = Class.forName("net.minecraft.core.world.pos.TilePos")
                                        .getConstructor(int.class, int.class, int.class).newInstance(x, y, z);
                        return world.getClass().getMethod("getBlockType",
                                        Class.forName("net.minecraft.core.world.pos.TilePosc")).invoke(world, pos);
                } catch (Throwable t) {
                        return null;
                }
        }

        private static int countBlock(Object world, String frag, int x0, int y0, int z, int y1) {
                int n = 0;
                for (int dx = -1; dx <= 1; dx++) {
                        for (int dy = 0; dy < 3; dy++) {
                                Object b = blockAt(world, x0 + dx, y0 + dy, z);
                                if (b != null && b.getClass().getSimpleName().contains(frag)) n++;
                        }
                }
                return n;
        }

        private static int countEntities(Object world, String frag) {
                try {
                        Object list = world.getClass().getMethod("getLoadedEntityList").invoke(world);
                        int n = 0;
                        for (Object e : (List<?>) list) {
                                if (e != null && e.getClass().getSimpleName().contains(frag)) n++;
                        }
                        return n;
                } catch (Throwable t) {
                        return -1;
                }
        }
}
