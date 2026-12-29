package com.legacybridge;

import java.lang.reflect.Field;
import java.lang.reflect.Method;






























public final class LegacyProbeV13 {

        private LegacyProbeV13() {
        }

        static boolean enabled() {
                return Boolean.getBoolean("legacybridge.probe13");
        }

        private static int phase = 0;
        private static int wait;
        private static boolean worldRequested;


        private static Boolean tJet, tTnt, tPam, tCable, tDlist, tBiome, tGui;
        private static String tJetDetail = "-", tTntDetail = "-", tPamDetail = "-",
                        tCableDetail = "-", tDlistDetail = "-", tGuiDetail = "-";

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
                                                wn.set(cfg, "lb-probe13");
                                                mc.getClass().getMethod("createAndStartWorld",
                                                                Class.forName("net.minecraft.core.world.settings.WorldConfiguration"))
                                                                .invoke(mc, cfg);
                                                Logger.info("[probe13] world creation requested");
                                        } catch (Throwable t) {
                                                Logger.warn("[probe13] world creation failed: " + t);
                                        }
                                }
                                return;
                        }
                        Object world = worldOf(player);
                        if (world == null) return;
                        if (phase < 200) {
                                try {
                                        mc.getClass().getMethod("displayScreen",
                                                        Class.forName("net.minecraft.client.gui.Screen")).invoke(mc, (Object) null);
                                } catch (Throwable ignored) {
                                }
                                phase = 200;
                        }
                        step(mc, player, world);
                } catch (Throwable t) {
                        Logger.warn("[probe13] step failed: " + t);
                }
        }

        private static void step(Object mc, Object player, Object world) throws Exception {
                switch (phase) {
                        case 200: {

                                try {
                                        tBiome = testBiomeFamily();
                                } catch (Throwable t) {
                                        tBiome = false;
                                        Logger.warn("[probe13] TBIOME failed: " + t);
                                }
                                phase = 210;
                                break;
                        }
                        case 210: {

                                try {
                                        tPam = testPamDistinct();
                                } catch (Throwable t) {
                                        tPam = false;
                                        Logger.warn("[probe13] TPAM failed: " + t);
                                }
                                phase = 220;
                                break;
                        }
                        case 220: {

                                try {
                                        tCable = testCableMeta0();
                                } catch (Throwable t) {
                                        tCable = false;
                                        Logger.warn("[probe13] TCABLE failed: " + t);
                                }
                                phase = 230;
                                break;
                        }
                        case 230: {

                                try {
                                        tJet = testJetpackChain(mc, player);
                                } catch (Throwable t) {
                                        tJet = false;
                                        Logger.warn("[probe13] TJET failed: " + t);
                                }
                                phase = 240;
                                break;
                        }
                        case 240: {

                                try {
                                        tTnt = testTntIgnite(world, player);
                                } catch (Throwable t) {
                                        tTnt = false;
                                        Logger.warn("[probe13] TTNT failed: " + t);
                                }
                                phase = 250;
                                break;
                        }
                        case 250: {






                                try {
                                        long recBefore = com.legacybridge.gl.LegacyGL11.LB_LISTS_RECORDED.get();
                                        long repBefore = com.legacybridge.gl.LegacyGL11.LB_BATCHES_REPLAYED.get();
                                        int list = com.legacybridge.gl.LegacyGL11.glGenLists(1);
                                        com.legacybridge.gl.LegacyGL11.glNewList(list, 4864  );
                                        com.legacybridge.gl.LegacyGL11.glBegin(7  );
                                        com.legacybridge.gl.LegacyGL11.glColor4f(1, 1, 1, 1);
                                        com.legacybridge.gl.LegacyGL11.glTexCoord2f(0, 0);
                                        com.legacybridge.gl.LegacyGL11.glVertex3f(0, 0, 0);
                                        com.legacybridge.gl.LegacyGL11.glVertex3f(1, 0, 0);
                                        com.legacybridge.gl.LegacyGL11.glVertex3f(1, 1, 0);
                                        com.legacybridge.gl.LegacyGL11.glVertex3f(0, 1, 0);
                                        com.legacybridge.gl.LegacyGL11.glEnd();
                                        com.legacybridge.gl.LegacyGL11.glEndList();
                                        long recAfter = com.legacybridge.gl.LegacyGL11.LB_LISTS_RECORDED.get();

                                        com.legacybridge.gl.LegacyGL11.glCallList(list);
                                        com.legacybridge.gl.LegacyGL11.glCallList(list);
                                        long repAfter = com.legacybridge.gl.LegacyGL11.LB_BATCHES_REPLAYED.get();

                                        boolean spawned = false;
                                        try {
                                                spawned = spawnTrainOnRail(world, player);
                                        } catch (Throwable ignored) {
                                        }
                                        long adapterCalls = 0;
                                        try {
                                                adapterCalls = com.legacybridge.client.LegacyEntityRendererAdapter
                                                                .RENDER_CALLS.get();
                                        } catch (Throwable ignored) {
                                        }
                                        tDlistDetail = "record +" + (recAfter - recBefore)
                                                        + " replay +" + (repAfter - repBefore)
                                                        + " train=" + spawned
                                                        + " adapterCalls=" + adapterCalls;
                                        tDlist = recAfter > recBefore && repAfter - repBefore >= 2;
                                } catch (Throwable t) {
                                        tDlist = false;
                                        Logger.warn("[probe13] TDLIST failed: " + t);
                                }
                                phase = 260;
                                break;
                        }
                        case 260: {


                                try {
                                        boolean opened = testGuiItems(mc, player);
                                        if (opened) {
                                                wait = 0;
                                                phase = 265;
                                                break;
                                        }
                                        tGui = false;
                                        tGuiDetail = "open failed";
                                } catch (Throwable t) {
                                        tGui = false;
                                        Logger.warn("[probe13] TGUI failed: " + t);
                                }
                                phase = 270;
                                break;
                        }
                        case 265: {
                                if (wait < 40) {
                                        wait++;
                                        break;
                                }
                                long errs = com.legacybridge.client.LegacyGuiHost.LB_ITEM_DRAW_ERRORS.get();
                                Object cur = currentScreen(mc);
                                boolean hostShown = cur != null && cur.getClass().getName()
                                                .contains("LegacyGuiHost");
                                tGuiDetail = "errors=" + errs + " host=" + hostShown;
                                tGui = errs == 0 && hostShown;
                                Logger.info("[probe13] TGUI " + tGuiDetail);
                                try {
                                        mc.getClass().getMethod("displayScreen",
                                                        Class.forName("net.minecraft.client.gui.Screen")).invoke(mc, (Object) null);
                                } catch (Throwable ignored) {
                                }
                                phase = 270;
                                break;
                        }
                        case 270: {
                                Logger.info("[probe13] SUMMARY:"
                                                + " TBIOME=" + pass(tBiome)
                                                + " TPAM=" + pass(tPam) + " (" + tPamDetail + ")"
                                                + " TCABLE=" + pass(tCable) + " (" + tCableDetail + ")"
                                                + " TJET=" + pass(tJet) + " (" + tJetDetail + ")"
                                                + " TTNT=" + pass(tTnt) + " (" + tTntDetail + ")"
                                                + " TDLIST=" + pass(tDlist) + " (" + tDlistDetail + ")"
                                                + " TGUI=" + pass(tGui) + " (" + tGuiDetail + ")");
                                phase = 280;
                                break;
                        }
                        default:
                                break;
                }
        }

        private static String pass(Boolean b) {
                if (b == null) return "SKIP";
                return b ? "PASS" : "FAIL";
        }




        private static boolean testBiomeFamily() throws Exception {
                Class<?> biomesCls = Class.forName("net.minecraft.core.world.biome.Biomes");
                Class<?> shimCls = Class.forName("net.minecraft.src.BiomeGenBase");
                Object forestStatic = shimCls.getField("forest").get(null);
                Object swampStatic = shimCls.getField("swampland").get(null);
                Object rainStatic = shimCls.getField("rainforest").get(null);
                if (forestStatic == null || swampStatic == null || rainStatic == null) {
                        Logger.warn("[probe13] biome statics unresolved (forest=" + forestStatic
                                        + " swamp=" + swampStatic + " rain=" + rainStatic + ")");
                        return false;
                }
                int forestHits = 0, swampHits = 0, rainHits = 0;
                for (Field f : biomesCls.getDeclaredFields()) {
                        if (!java.lang.reflect.Modifier.isStatic(f.getModifiers())) continue;
                        Object biome = f.get(null);
                        if (biome == null) continue;
                        Object shim = com.legacybridge.LegacyBiomeResolver.shimFor(biome);
                        if (shim == forestStatic) forestHits++;
                        if (shim == swampStatic) swampHits++;
                        if (shim == rainStatic) rainHits++;
                }
                Logger.info("[probe13] TBIOME family sizes: forest=" + forestHits
                                + " swamp=" + swampHits + " rainforest=" + rainHits);
                return forestHits >= 2 && swampHits >= 2 && rainHits >= 1;
        }


        private static boolean testPamDistinct() throws Exception {
                java.io.File dir = FabricPaths.gameDir().resolve(
                                "legacybridge/assets/pamfood/textures/item").toFile();
                java.io.File[] files = dir.listFiles();
                if (files == null || files.length == 0) {
                        return false;
                }
                java.security.MessageDigest md = java.security.MessageDigest.getInstance("MD5");
                java.util.Set<String> hashes = new java.util.HashSet<String>();
                int total = 0;
                for (java.io.File f : files) {
                        if (!f.getName().endsWith(".png")) continue;
                        byte[] data = java.nio.file.Files.readAllBytes(f.toPath());
                        hashes.add(new String(md.digest(data), java.nio.charset.StandardCharsets.ISO_8859_1));
                        total++;
                }
                tPamDetail = hashes.size() + "/" + total + " distinct";
                Logger.info("[probe13] TPAM " + tPamDetail);
                return total > 50 && hashes.size() * 10 >= total * 9;
        }


        private static boolean testCableMeta0() throws Exception {
                java.io.File base = FabricPaths.gameDir().resolve(
                                "legacybridge/assets/ic2/textures/block").toFile();
                boolean m0File = new java.io.File(base, "cable_228_m0_north.png").isFile();
                boolean anyM = new java.io.File(base, "cable_228_m1_north.png").isFile();
                boolean atlasOk = false;
                try {
                        Class<?> texReg = Class.forName("net.minecraft.client.render.texture.stitcher.TextureRegistry");
                        for (Method m : texReg.getMethods()) {
                                if (m.getName().equals("getTexture") && m.getParameterCount() == 1
                                                && m.getParameterTypes()[0] == String.class
                                                && java.lang.reflect.Modifier.isStatic(m.getModifiers())) {
                                        Object icon = m.invoke(null, "ic2:block/cable_228_m0_north");
                                        atlasOk = icon != null;
                                        break;
                                }
                        }
                } catch (Throwable ignored) {
                }
                tCableDetail = "m0File=" + m0File + " m1File=" + anyM + " atlasM0=" + atlasOk;
                Logger.info("[probe13] TCABLE " + tCableDetail);
                return m0File && atlasOk;
        }


        private static boolean testJetpackChain(Object mc, Object player) throws Exception {
                Object modIc2 = modInstance("mod_IC2");
                if (modIc2 == null) return false;
                Object jetpackShim = modIc2.getClass().getField("itemArmorJetpack").get(modIc2);
                Object btaItem = jetpackShim.getClass().getMethod("toCore").invoke(jetpackShim);
                net.minecraft.core.entity.player.Player p = (net.minecraft.core.entity.player.Player) player;
                net.minecraft.core.player.inventory.container.ContainerInventory cinv =
                                (net.minecraft.core.player.inventory.container.ContainerInventory) p.inventory;
                net.minecraft.core.item.ItemStack[] armor = cinv.armorInventory;
                Object prev = armor[1];
                try {
                        armor[1] = new net.minecraft.core.item.ItemStack(
                                        (net.minecraft.core.item.Item) btaItem, 1);

                        try {
                                p.getClass().getField("y").setDouble(p, 64.0);
                        } catch (Throwable ignored) {
                        }

                        com.legacybridge.bridge.LegacyEngineBridge.syncAllInventories();
                        Object view = com.legacybridge.bridge.LegacyEngineBridge.getInventoryPlayer(p);
                        view.getClass().getMethod("syncFromCore").invoke(view);

                        Field jf = null;
                        for (Class<?> c = p.getClass(); c != null && jf == null; c = c.getSuperclass()) {
                                try {
                                        jf = c.getDeclaredField("isJumping");
                                        jf.setAccessible(true);
                                } catch (NoSuchFieldException ignored) {
                                }
                        }
                        if (jf != null) jf.setBoolean(p, true);
                        double ydBefore = p.getClass().getField("yd").getDouble(p);
                        int dmgBefore = armor[1].getMetadata();

                        Method hook = null;
                        for (Method m : modIc2.getClass().getMethods()) {
                                if (m.getName().equals("OnTickInGame") && m.getParameterCount() == 1) {
                                        hook = m;
                                        hook.setAccessible(true);
                                        break;
                                }
                        }
                        if (hook == null) return false;
                        hook.invoke(modIc2, mc);
                        double ydAfter = p.getClass().getField("yd").getDouble(p);
                        int dmgAfter = armor[1].getMetadata();
                        tJetDetail = "dmg " + dmgBefore + "->" + dmgAfter
                                        + " yd " + String.format("%.3f", ydBefore) + "->"
                                        + String.format("%.3f", ydAfter);
                        Logger.info("[probe13] TJET " + tJetDetail);
                        return dmgAfter != dmgBefore && ydAfter > ydBefore;
                } finally {
                        armor[1] = (net.minecraft.core.item.ItemStack) prev;
                }
        }


        private static boolean testTntIgnite(Object world, Object player) throws Exception {
                Object modIc2 = modInstance("mod_IC2");
                if (modIc2 == null) return false;
                Object itntShim = modIc2.getClass().getField("blockITNT").get(modIc2);
                if (!(itntShim instanceof net.minecraft.src.Block)) return false;
                net.minecraft.src.Block itnt = (net.minecraft.src.Block) itntShim;
                boolean clickHook = itnt.lb$legacyClickOverridden();
                boolean destroyHook = itnt.lb$legacyDestroyOverridden();
                net.minecraft.core.world.World w = (net.minecraft.core.world.World) world;
                net.minecraft.core.entity.player.Player pl = (net.minecraft.core.entity.player.Player) player;
                int px = (int) Math.floor(pl.x);
                int py = (int) Math.floor(pl.y);
                int pz = (int) Math.floor(pl.z);
                net.minecraft.core.world.pos.TilePosc pos = new net.minecraft.core.world.pos.TilePos(px, py, pz);
                Object handle = itnt.getClass().getMethod("handle").invoke(itnt);
                boolean placed = false;
                try {
                        placed = (Boolean) w.getClass().getMethod("setBlockTypeNotify",
                                        net.minecraft.core.world.pos.TilePosc.class,
                                        net.minecraft.core.block.Block.class)
                                        .invoke(w, pos, handle);
                } catch (Throwable t) {

                        try {
                                w.getClass().getMethod("setBlockType",
                                                net.minecraft.core.world.pos.TilePosc.class,
                                                net.minecraft.core.block.Block.class)
                                                .invoke(w, pos, handle);
                                placed = true;
                        } catch (Throwable ignored) {
                        }
                }
                int before = w.getLoadedEntityList() == null ? 0 : w.getLoadedEntityList().size();
                if (placed) {

                        try {
                                itnt.getClass().getMethod("onDestroyedByPlayer",
                                                net.minecraft.core.world.World.class,
                                                net.minecraft.core.world.pos.TilePosc.class,
                                                net.minecraft.core.util.helper.Side.class,
                                                int.class,
                                                net.minecraft.core.entity.player.Player.class,
                                                net.minecraft.core.item.Item.class)
                                .invoke(itnt, w, pos, net.minecraft.core.util.helper.Side.BOTTOM,
                                                0, player, null);
                        } catch (Throwable t) {
                                Logger.warn("[probe13] TTNT destroy hook: " + t);
                        }
                        try {
                                w.getClass().getMethod("setBlockTypeNotify",
                                                net.minecraft.core.world.pos.TilePosc.class,
                                                net.minecraft.core.block.Block.class)
                                                .invoke(w, pos, net.minecraft.core.block.Blocks.AIR);
                        } catch (Throwable ignored) {
                        }
                }
                int after = w.getLoadedEntityList() == null ? 0 : w.getLoadedEntityList().size();
                boolean spawned = after > before;
                tTntDetail = "placed=" + placed + " clickHook=" + clickHook
                                + " destroyHook=" + destroyHook + " ents " + before + "->" + after;
                Logger.info("[probe13] TTNT " + tTntDetail);
                return placed && spawned && destroyHook;
        }


        private static boolean spawnTrainOnRail(Object world, Object player) throws Exception {
                Object modTrain = modInstance("mod_Train");
                if (modTrain == null) return false;
                net.minecraft.core.world.World w = (net.minecraft.core.world.World) world;
                net.minecraft.core.entity.player.Player p = (net.minecraft.core.entity.player.Player) player;
                Object railShim = firstFieldInstanceOf(modTrain, "BlockDetectorRailFreight");
                if (railShim == null) return false;

                int px = (int) Math.floor(p.x);
                int pz = (int) Math.floor(p.z);
                int gy = 64;
                try {
                        for (int y = 120; y > 1; y--) {
                                Object b = w.getBlockType(new net.minecraft.core.world.pos.TilePos(px, y, pz));
                                if (b != null && b != net.minecraft.core.block.Blocks.AIR) {
                                        gy = y + 1;
                                        break;
                                }
                        }
                } catch (Throwable ignored) {
                }
                trainPos = new net.minecraft.core.world.pos.TilePos(px, gy, pz);
                Object handle = railShim.getClass().getMethod("handle").invoke(railShim);
                try {
                        w.getClass().getMethod("setBlockTypeNotify",
                                        net.minecraft.core.world.pos.TilePosc.class,
                                        net.minecraft.core.block.Block.class).invoke(w, trainPos, handle);
                } catch (Throwable ignored) {
                }

                Class<?> cartCls = Class.forName("EntityMinecartBis", true, railShim.getClass().getClassLoader());
                Object cart = cartCls.getConstructor(
                                net.minecraft.core.world.World.class,
                                double.class, double.class, double.class, int.class)
                                .newInstance(w, px + 0.5, gy + 0.5, pz + 0.5, 5);
                w.entityJoinedWorld((net.minecraft.core.entity.Entity) cart);
                Logger.info("[probe13] TDLIST train spawned at " + px + "/" + gy + "/" + pz);
                return true;
        }

        private static net.minecraft.core.world.pos.TilePosc trainPos;

        private static boolean trainCartAlive(Object world) {
                try {
                        net.minecraft.core.world.World w = (net.minecraft.core.world.World) world;
                        for (Object e : w.getLoadedEntityList()) {
                                if (e != null && e.getClass().getSimpleName().equals("EntityMinecartBis")) return true;
                        }
                } catch (Throwable ignored) {
                }
                return false;
        }


        private static boolean testGuiItems(Object mc, Object player) throws Exception {
                Object modIc2 = modInstance("mod_IC2");
                if (modIc2 == null) return false;

                net.minecraft.core.entity.player.Player p = (net.minecraft.core.entity.player.Player) player;
                Object itemShim = modIc2.getClass().getField("itemDynamite").get(modIc2);
                Object core = itemShim.getClass().getMethod("toCore").invoke(itemShim);
                net.minecraft.core.player.inventory.container.ContainerInventory cinv =
                                (net.minecraft.core.player.inventory.container.ContainerInventory) p.inventory;
                net.minecraft.core.item.ItemStack[] main = cinv.mainInventory;
                Object prev = main[0];
                main[0] = new net.minecraft.core.item.ItemStack((net.minecraft.core.item.Item) core, 3);
                try {
                        com.legacybridge.bridge.LegacyEngineBridge.syncAllInventories();


                        Object batboxShim = modIc2.getClass().getField("blockElectric").get(modIc2);
                        net.minecraft.core.world.World w = (net.minecraft.core.world.World) worldOf(player);
                        net.minecraft.core.entity.player.Player pl = (net.minecraft.core.entity.player.Player) player;
                        int bx = (int) Math.floor(pl.x), by = (int) Math.floor(pl.y), bz = (int) Math.floor(pl.z) + 2;
                        net.minecraft.core.world.pos.TilePosc pos = new net.minecraft.core.world.pos.TilePos(bx, by, bz);
                        Object handle = batboxShim.getClass().getMethod("handle").invoke(batboxShim);
                try {
                        w.getClass().getMethod("setBlockTypeNotify",
                                        net.minecraft.core.world.pos.TilePosc.class,
                                        net.minecraft.core.block.Block.class).invoke(w, pos, handle);
                } catch (Throwable ignored) {
                }
                Object te = w.getTileEntity(pos);
                if (te == null) {
                        tGuiDetail = "no TE at batbox";
                        return false;
                }
                Object gui = null;
                try {
                        Class<?> guiCls = Class.forName("ic2.GuiElectricBlock", true, legacyLoader());
                        Class<?> teCls = Class.forName("ic2.TileEntityElectricBlock", true, legacyLoader());
                        gui = guiCls.getConstructor(
                                        net.minecraft.src.InventoryPlayer.class, teCls).newInstance(
                                        com.legacybridge.bridge.LegacyEngineBridge.getInventoryPlayer(pl), te);
                        LegacyGuiBridge.openGui(pl, te, (net.minecraft.src.GuiScreen) gui);
                } catch (Throwable t) {
                        tGuiDetail = "ctor-miss(" + t + ")";
                        return false;
                }
                wait = 0;
                return true;
                } finally {
                        main[0] = (net.minecraft.core.item.ItemStack) prev;
                }
        }



        private static Object modInstance(String simpleName) {
                for (Object mod : BridgeRuntime.REGISTERED_MODS) {
                        if (mod != null && mod.getClass().getSimpleName().equals(simpleName)) return mod;
                }
                return null;
        }

        private static Object firstFieldInstanceOf(Object mod, String className) throws Exception {
                for (Field f : mod.getClass().getFields()) {
                        Object v = f.get(mod);
                        if (v != null && v.getClass().getSimpleName().equals(className)) return v;
                }
                return null;
        }

        private static ClassLoader legacyLoader() {
                ClassLoader cl = LegacyProbeV13.class.getClassLoader();
                for (Object mod : BridgeRuntime.REGISTERED_MODS) {
                        if (mod != null && mod.getClass().getName().equals("mod_IC2")) {
                                return mod.getClass().getClassLoader();
                        }
                }
                return cl;
        }

        private static Object currentScreen(Object mc) {
                try {
                        return mc.getClass().getField("currentScreen").get(mc);
                } catch (Throwable t) {
                        return null;
                }
        }

        private static Object clientMinecraft() {
                try {
                        return Class.forName("net.minecraft.client.Minecraft").getMethod("getMinecraft").invoke(null);
                } catch (Throwable t) {
                        return null;
                }
        }

        private static Object worldOf(Object player) {
                try {
                        return player.getClass().getField("world").get(player);
                } catch (Throwable t) {
                        return null;
                }
        }
}
