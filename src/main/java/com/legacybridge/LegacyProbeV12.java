package com.legacybridge;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;


























public final class LegacyProbeV12 {

        private LegacyProbeV12() {
        }

        static boolean enabled() {
                return Boolean.getBoolean("legacybridge.probe12");
        }

        private static int phase = 0;
        private static int ticks;
        private static int px, pz, gy;
        private static boolean worldRequested;
        private static boolean t1Net, t2Rail, t2Cross, t3Pause, t3GamePaused, t3Place, t3Pickup, t3InvRead, t3Closed;
        private static boolean t4Armor, t4Jetpack, t5Pam, t5Tint, t7Render, t7Boom;
        private static boolean t8Spawned, t8Seen, t8Survives, t9Setup, t9Charged, t5Bind;
        private static int t8Ticks, t9Ticks, t9DamageBefore, t9Retries;
        private static int t7Ticks;
        private static long renderCallsBefore;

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
                                                wn.set(cfg, "lb-probe12");
                                                mc.getClass().getMethod("createAndStartWorld",
                                                                Class.forName("net.minecraft.core.world.settings.WorldConfiguration"))
                                                                .invoke(mc, cfg);
                                                Logger.info("[probe12] world creation requested");
                                        } catch (Throwable t) {
                                                Logger.warn("[probe12] world creation failed: " + t);
                                        }
                                }
                                return;
                        }
                        Object world = worldOf(player);
                        if (world == null) return;
                        if (phase < 200) {
                                px = f(player, "x");
                                pz = f(player, "z");
                                gy = topSolidY(world, px, pz);
                                phase = 200;
                        }




                        if (phase < 215) {
                                try {
                                        mc.getClass().getMethod("displayScreen",
                                                        Class.forName("net.minecraft.client.gui.Screen")).invoke(mc, (Object) null);
                                } catch (Throwable ignored) {
                                }
                        }
                        step(mc, player, world);
                } catch (Throwable t) {
                        Logger.warn("[probe12] step failed: " + t);
                }
        }

        private static void step(Object mc, Object player, Object world) throws Exception {
                switch (phase) {
                        case 200: {

                                Object batbox = btaBlockOf(shimBlockByClass("BlockElectric"));
                                if (batbox != null) {
                                        setBlock(world, batbox, px, gy + 1, pz + 2, 0);
                                }
                                Object railShim = shimBlockByClass("BlockDetectorRailFreight");
                                if (railShim == null) railShim = shimBlockByClass("Rail");
                                if (railShim != null) {
                                        Object railBta = btaBlockOf(railShim);
                                        if (railBta != null) setBlock(world, railBta, px + 2, gy + 1, pz, 0);
                                        try {
                                                Logger.info("[probe12] rail shim=" + railShim.getClass().getName()
                                                                + " shapeTag=" + ((net.minecraft.src.Block) railShim).lb$shapeTag()
                                                                + " isRail=" + ((net.minecraft.src.Block) railShim).lb$isRailBlock());
                                        } catch (Throwable ignored) {
                                        }
                                }
                                Object saplingShim = shimBlockByClass("BlockRubSapling");
                                if (saplingShim != null) {
                                        Object sapBta = btaBlockOf(saplingShim);
                                        if (sapBta != null) setBlock(world, sapBta, px - 2, gy + 1, pz, 0);
                                        try {
                                                Logger.info("[probe12] sapling shim=" + saplingShim.getClass().getName()
                                                                + " shapeTag=" + ((net.minecraft.src.Block) saplingShim).lb$shapeTag()
                                                                + " isCross=" + ((net.minecraft.src.Block) saplingShim).lb$isCrossBlock());
                                        } catch (Throwable ignored) {
                                        }
                                }
                                Logger.info("[probe12] playground: player@(" + px + "," + gy + "," + pz
                                                + ") batbox@(z+2)=" + (batbox != null)
                                                + " rail=" + (railShim != null) + " sapling=" + (saplingShim != null));
                                phase = 205;
                                break;
                        }
                        case 205: {

                                t1Net = netEntryPresent("ic2.EntityDynamite", world)
                                                && netEntryPresent("ic2.EntityMiningLaser", world)
                                                && netEntryPresent("ic2.EntityIC2Explosive", world)
                                                && netEntryPresent("EntityMinecartBis", world);
                                Logger.info("[probe12] T1 net entries (dynamite+laser+explosive+loco): "
                                                + (t1Net ? "PASS" : "FAIL"));
                                phase = 210;
                                break;
                        }
                        case 210: {

                                t2Rail = modelIsRail(shimBlockByClass("BlockDetectorRailFreight"));
                                if (!t2Rail) t2Rail = modelIsRail(shimBlockByClass("Rail"));
                                t2Cross = modelIsCross(shimBlockByClass("BlockRubSapling"));
                                Logger.info("[probe12] T2 shapes: rail-model=" + (t2Rail ? "PASS" : "FAIL")
                                                + " cross-model=" + (t2Cross ? "PASS" : "FAIL"));
                                phase = 215;
                                break;
                        }
                        case 215: {


                                openMachineGuiDirect(mc, player, world);
                                ticks = 0;
                                phase = 220;
                                break;
                        }
                        case 220: {
                                ticks++;
                                Object screen = currentScreen(mc);
                                if (ticks == 5) {
                                        if (screen == null || !screen.getClass().getName().endsWith("LegacyGuiHost")) {
                                                Logger.info("[probe12] T3 FAIL: GUI did not open (" + screen + ")");
                                                phase = 230;
                                                break;
                                        }
                                        try {
                                                Object paused = screen.getClass().getMethod("isPauseScreen").invoke(screen);
                                                t3Pause = Boolean.FALSE.equals(paused);
                                        } catch (Throwable t) {
                                                t3Pause = false;
                                        }
                                        try {
                                                Object gp = mc.getClass().getField("isGamePaused").get(mc);
                                                t3GamePaused = !Boolean.TRUE.equals(gp);
                                        } catch (Throwable t) {
                                                t3GamePaused = false;
                                        }
                                        Logger.info("[probe12] T3 GUI open; isPauseScreen=false -> " + t3Pause
                                                        + " isGamePaused=false -> " + t3GamePaused);
                                        guiSlotTests(screen, player);
                                }
                                if (ticks == 12) {
                                        Logger.info("[probe12] T3 slot tests: place=" + t3Place
                                                        + " pickup=" + t3Pickup + " invRead=" + t3InvRead);
                                        pressKey(screen, '\u001b', 1);
                                }
                                if (ticks == 20) {
                                        t3Closed = currentScreen(mc) == null;
                                        Logger.info("[probe12] T3 ESC close: " + t3Closed);
                                        phase = 230;
                                }
                                break;
                        }
                        case 230: {

                                t4Armor = testArmorVisibility(player);
                                t4Jetpack = testJetpackLive(player);
                                Logger.info("[probe12] T4 armor visibility: " + (t4Armor ? "PASS" : "FAIL")
                                                + " | jetpack live (EU drain + lift): " + (t4Jetpack ? "PASS" : "FAIL"));
                                phase = 240;
                                break;
                        }
                        case 240: {

                                renderCallsBefore = com.legacybridge.client.LegacyEntityRendererAdapter.RENDER_CALLS.get();
                                boolean spawned = spawnDynamite(world, player);
                                Logger.info("[probe12] T7 EntityDynamite spawn: " + spawned);
                                t7Ticks = 0;
                                phase = 245;
                                break;
                        }
                        case 245: {
                                t7Ticks++;
                                long calls = com.legacybridge.client.LegacyEntityRendererAdapter.RENDER_CALLS.get();
                                String last = com.legacybridge.client.LegacyEntityRendererAdapter.lastRenderedEntity;
                                if (!t7Render && t7Ticks > 4 && calls > renderCallsBefore) {
                                        t7Render = true;
                                        Logger.info("[probe12] T7 adapter rendered an entity (last=" + last + ")");
                                }
                                int n = countEntities(world, "EntityDynamite");
                                if (n == 0 && t7Ticks > 20) {
                                        t7Boom = true;
                                        Logger.info("[probe12] T7 dynamite gone after fuse: rendered=" + t7Render);
                                        phase = 250;
                                } else if (t7Ticks > 200) {
                                        Logger.info("[probe12] T7 dynamite still present after 200 ticks (n=" + n + ")");
                                        phase = 250;
                                }
                                break;
                        }
                        case 250: {

                                int[] pam = analyzePamTextures();
                                t5Pam = pam != null && pam[0] >= 20 && pam[1] == 0;
                                t5Tint = modelHasTintindex("ic2");
                                Logger.info("[probe12] T5 pam icons: pamSheet=" + (pam == null ? -1 : pam[0])
                                                + " vanillaSheet=" + (pam == null ? -1 : pam[1])
                                                + " other=" + (pam == null ? -1 : pam[2]) + " -> " + (t5Pam ? "PASS" : "FAIL"));
                                Logger.info("[probe12] T5 tintindex in ic2 models: " + (t5Tint ? "PASS" : "FAIL"));



                                t8Spawned = placeTrain(mc, player, world);
                                t8Ticks = 0;
                                phase = 252;
                                break;
                        }
                        case 252: {
                                t8Ticks++;
                                int n = countEntities(world, "EntityMinecartBis");
                                if (n > 0) t8Seen = true;
                                if (t8Ticks == 60) {
                                        t8Survives = t8Seen;
                                        Logger.info("[probe12] T8 train on rail: spawned=" + t8Spawned
                                                        + " seen=" + t8Seen + " stillAlive@60t=" + (n > 0) + " -> "
                                                        + (t8Spawned && t8Seen && n > 0 ? "PASS" : "FAIL"));



                                        t9Setup = setupBatpackCharge(mc, player, world);
                                        t9Ticks = 0;
                                        phase = 255;
                                }
                                break;
                        }
                        case 255: {
                                t9Ticks++;
                                if (t9Ticks == 20) {
                                        t9Charged = checkBatpackCharge(world);
                                        if (!t9Charged && t9Retries < 1) {



                                                t9Retries++;
                                                Logger.info("[probe12] T9 retry: TE lost mid-test, re-placing batbox");
                                                t9Setup = setupBatpackCharge(mc, player, world);
                                                t9Ticks = 0;
                                                break;
                                        }
                                        Logger.info("[probe12] T9 batpack charge: setup=" + t9Setup
                                                        + " charged=" + t9Charged + " -> " + (t9Setup && t9Charged ? "PASS" : "FAIL"));
                                        phase = 260;
                                }
                                break;
                        }
                        case 260: {



                                int[] iconCheck = checkPamIconBinding();
                                Logger.info("[probe12] T5b pam icon atlas binding: ok=" + iconCheck[0]
                                                + " missing=" + iconCheck[1] + " -> " + (iconCheck[1] == 0 ? "PASS" : "FAIL"));
                                t5Bind = iconCheck[1] == 0;
                                Logger.info("[probe12] SUMMARY:"
                                                + " T1-net=" + (t1Net ? "PASS" : "FAIL")
                                                + " T2-rail=" + (t2Rail ? "PASS" : "FAIL")
                                                + " T2-cross=" + (t2Cross ? "PASS" : "FAIL")
                                                + " T3-pause=" + (t3Pause && t3GamePaused ? "PASS" : "FAIL")
                                                + " T3-slots=" + (t3Place && t3Pickup && t3InvRead ? "PASS" : "FAIL")
                                                + " T3-close=" + (t3Closed ? "PASS" : "FAIL")
                                                + " T4-armor=" + (t4Armor ? "PASS" : "FAIL")
                                                + " T4-jetpack=" + (t4Jetpack ? "PASS" : "FAIL")
                                                + " T5-pam=" + (t5Pam ? "PASS" : "FAIL")
                                                + " T5-tint=" + (t5Tint ? "PASS" : "FAIL")
                                                + " T5-bind=" + (t5Bind ? "PASS" : "FAIL")
                                                + " T7-render=" + (t7Render ? "PASS" : "FAIL")
                                                + " T7-boom=" + (t7Boom ? "PASS" : "FAIL")
                                                + " T8-train=" + (t8Spawned && t8Seen && t8Survives ? "PASS" : "FAIL")
                                                + " T9-batpack=" + (t9Setup && t9Charged ? "PASS" : "FAIL"));
                                phase = 999;
                                break;
                        }
                        default:
                                break;
                }
        }






        private static boolean placeTrain(Object mc, Object player, Object world) {
                try {
                        Object modTrain = modInstance("mod_Train");
                        if (modTrain == null) {
                                Logger.warn("[probe12] T8 mod_Train not loaded");
                                return false;
                        }
                        Object item = null;
                        for (String f : new String[]{"MinecartPowerItem", "MinecartChestItem", "MinecartBuilderItem"}) {
                                try {
                                        item = modTrain.getClass().getField(f).get(modTrain);
                                        if (item != null) break;
                                } catch (Throwable ignored) {
                                }
                        }
                        if (item == null) {
                                Logger.warn("[probe12] T8 no train item field on mod_Train");
                                return false;
                        }
                        net.minecraft.src.ItemStack stack = new net.minecraft.src.ItemStack(
                                        (net.minecraft.src.Item) item, 1);

                        Class<?> wCls = Class.forName("net.minecraft.core.world.World");
                        for (Method m : item.getClass().getMethods()) {
                            if (!m.getName().equals("onItemUse")) continue;
                            Class<?>[] pt = m.getParameterTypes();
                            if (pt.length != 7) continue;
                            Object r = m.invoke(item, stack, player, world,
                                            px + 2, gy + 1, pz, 1);
                            Logger.info("[probe12] T8 onItemUse(" + item.getClass().getSimpleName()
                                            + ") -> " + r + " entities=" + countEntities(world, "EntityMinecartBis"));
                            return Boolean.TRUE.equals(r);
                        }
                        Logger.warn("[probe12] T8 onItemUse not found on " + item.getClass().getName());
                        return false;
                } catch (Throwable t) {
                        Logger.warn("[probe12] T8 placeTrain failed: " + t);
                        return false;
                }
        }







        private static boolean setupBatpackCharge(Object mc, Object player, Object world) {
                try {
                        Object modIc2 = modInstance("mod_IC2");
                        if (modIc2 == null) return false;
                        Object batpack = modIc2.getClass().getField("itemArmorBatpack").get(modIc2);
                        if (!(batpack instanceof net.minecraft.src.Item)) {
                                Logger.warn("[probe12] T9 batpack item is " + (batpack == null ? "null" : batpack.getClass().getName()));
                                return false;
                        }
                        Object te = batboxTile(world);
                        if (te == null) {

                                Object batbox = btaBlockOf(shimBlockByClass("BlockElectric"));
                                if (batbox == null) {
                                        Logger.warn("[probe12] T9 no BlockElectric for re-place");
                                        return false;
                                }
                                setBlock(world, batbox, px, gy + 1, pz + 2, 0);
                                te = batboxTile(world);
                        }
                        if (te == null) {
                                Logger.warn("[probe12] T9 no batbox tile entity (even after re-place)");
                                return false;
                        }
                        int maxDmg = ((net.minecraft.src.Item) batpack).getMaxDamage();
                        net.minecraft.src.ItemStack pack = new net.minecraft.src.ItemStack(
                                        (net.minecraft.src.Item) batpack, 1, Math.max(1, maxDmg - 1));
                        te.getClass().getMethod("setInventorySlotContents", int.class,
                                        net.minecraft.src.ItemStack.class).invoke(te, 0, pack);
                        Field eF = te.getClass().getField("energy");
                        eF.setInt(te, 1000);
                        t9DamageBefore = pack.getItemDamage();
                        Logger.info("[probe12] T9 batpack inserted (damage=" + t9DamageBefore
                                        + " of " + maxDmg + "), batbox energy=1000");
                        return true;
                } catch (Throwable t) {
                        Logger.warn("[probe12] T9 setup failed: " + t);
                        return false;
                }
        }


        private static boolean checkBatpackCharge(Object world) {
                try {
                        Object te = batboxTile(world);
                        if (te == null) {
                                Object blockAt = blockAt(world, px, gy + 1, pz + 2);
                                Logger.warn("[probe12] T9 batbox TE gone at check; block="
                                                + (blockAt == null ? "null" : blockAt.getClass().getSimpleName()));
                                return false;
                        }
                        Object pack = te.getClass().getMethod("getStackInSlot", int.class).invoke(te, 0);
                        if (!(pack instanceof net.minecraft.src.ItemStack)) {
                                Logger.warn("[probe12] T9 charge slot empty after ticks");
                                return false;
                        }
                        int after = ((net.minecraft.src.ItemStack) pack).getItemDamage();
                        int energy = te.getClass().getField("energy").getInt(te);
                        Logger.info("[probe12] T9 damage " + t9DamageBefore + " -> " + after
                                        + ", batbox energy=" + energy);
                        return after < t9DamageBefore;
                } catch (Throwable t) {
                        Logger.warn("[probe12] T9 check failed: " + t);
                        return false;
                }
        }

        private static Object batboxTile(Object world) throws Exception {
                Object pos = Class.forName("net.minecraft.core.world.pos.TilePos")
                                .getConstructor(int.class, int.class, int.class)
                                .newInstance(px, gy + 1, pz + 2);
                return world.getClass().getMethod("getTileEntity",
                                Class.forName("net.minecraft.core.world.pos.TilePosc")).invoke(world, pos);
        }





        private static int[] checkPamIconBinding() {
                int ok = 0, missing = 0;
                try {
                        Class<?> texReg = Class.forName("net.minecraft.client.render.texture.stitcher.TextureRegistry");
                        java.lang.reflect.Method getTexture = null;
                        for (Method m : texReg.getMethods()) {
                                if (m.getName().equals("getTexture") && m.getParameterCount() == 1
                                                && m.getParameterTypes()[0] == String.class
                                                && java.lang.reflect.Modifier.isStatic(m.getModifiers())) {
                                        getTexture = m;
                                        break;
                                }
                        }
                        if (getTexture == null) {
                                Logger.warn("[probe12] T5b TextureRegistry.getTexture(String) not found");
                                return new int[]{0, 0};
                        }
                        boolean anyPam = false;
                        for (Object p : com.legacybridge.LegacyContentRegistry.items()) {
                                try {
                                        Object modIdF = p.getClass().getField("modId").get(p);
                                        Object slugF = p.getClass().getField("slug").get(p);
                                        Object btaItemF = p.getClass().getField("btaItem").get(p);
                                        if (modIdF == null || btaItemF == null) continue;
                                        String modId = String.valueOf(modIdF);
                                        if (!modId.toLowerCase().contains("pam")) continue;
                                        anyPam = true;
                                        String nsid = com.legacybridge.LegacyContentRegistry.namespaceIdOf(
                                                        btaItemF, modId + ":item/" + slugF);
                                        Object icon = getTexture.invoke(null, nsid);
                                        if (icon != null) ok++;
                                        else {
                                                missing++;
                                                if (missing <= 5) Logger.warn("[probe12] T5b missing atlas icon: " + nsid);
                                        }
                                } catch (Throwable ignored) {
                                }
                        }
                        if (!anyPam) Logger.warn("[probe12] T5b no pam items in registry");
                } catch (Throwable t) {
                        Logger.warn("[probe12] T5b failed: " + t);
                }
                return new int[]{ok, missing};
        }



        private static boolean modelIsRail(Object shimBlock) {
                try {
                        if (shimBlock == null) return false;
                        Object bta = btaBlockOf(shimBlock);
                        if (bta == null) return false;
                        Object dispatcher = Class.forName("net.minecraft.client.render.block.model.BlockModelDispatcher")
                                        .getMethod("getInstance").invoke(null);


                        Object model = dispatcher.getClass().getMethod("getDispatch", Object.class).invoke(dispatcher, bta);
                        Logger.info("[probe12] T2 rail model=" + (model == null ? "null" : model.getClass().getName()));
                        return model != null && model.getClass().getName().endsWith("LegacyBlockModelRail");
                } catch (Throwable t) {
                        Logger.warn("[probe12] T2 rail detail: " + t);
                        return false;
                }
        }

        private static boolean modelIsCross(Object shimBlock) {
                try {
                        if (shimBlock == null) return false;
                        Object bta = btaBlockOf(shimBlock);
                        if (bta == null) return false;
                        Object dispatcher = Class.forName("net.minecraft.client.render.block.model.BlockModelDispatcher")
                                        .getMethod("getInstance").invoke(null);
                        Object model = dispatcher.getClass().getMethod("getDispatch", Object.class).invoke(dispatcher, bta);
                        Logger.info("[probe12] T2 cross model=" + (model == null ? "null" : model.getClass().getName()));
                        return model != null && model.getClass().getName().contains("CrossedSquares");
                } catch (Throwable t) {
                        Logger.warn("[probe12] T2 cross detail: " + t);
                        return false;
                }
        }






        private static void openMachineGuiDirect(Object mc, Object player, Object world) {
                try {
                        Object pos = Class.forName("net.minecraft.core.world.pos.TilePos")
                                        .getConstructor(int.class, int.class, int.class)
                                        .newInstance(px, gy + 1, pz + 2);
                        Object te = world.getClass().getMethod("getTileEntity",
                                        Class.forName("net.minecraft.core.world.pos.TilePosc")).invoke(world, pos);
                        if (te == null) {
                                Logger.warn("[probe12] T3 no tile entity at batbox pos - fallback to engine click");
                                openMachineGuiClick(mc, player, world);
                                return;
                        }
                        net.minecraft.core.entity.player.Player p =
                                        (net.minecraft.core.entity.player.Player) player;
                        net.minecraft.src.InventoryPlayer invView =
                                        com.legacybridge.bridge.LegacyEngineBridge.getInventoryPlayer(p);
                        Class<?> guiCls = Class.forName("ic2.GuiElectricBlock", true, legacyLoader());
                        Class<?> teCls = Class.forName("ic2.TileEntityElectricBlock", true, legacyLoader());
                        Object gui = guiCls.getConstructor(
                                        net.minecraft.src.InventoryPlayer.class, teCls).newInstance(invView, te);
                        LegacyGuiBridge.openGui(p, te, (net.minecraft.src.GuiScreen) gui);
                        Logger.info("[probe12] T3 GuiElectricBlock opened directly (" + gui.getClass().getName() + ")"
                                        + " currentScreen-after=" + (currentScreen(mc) == null ? "null"
                                                        : currentScreen(mc).getClass().getSimpleName()));
                } catch (Throwable t) {
                        Logger.warn("[probe12] T3 direct open failed (" + t + ") - fallback to engine click");
                        openMachineGuiClick(mc, player, world);
                }
        }

        private static void openMachineGuiClick(Object mc, Object player, Object world) {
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
                                        Logger.info("[probe12] engine click on batbox -> " + r);
                                        break;
                                }
                        }
                } catch (Throwable t) {
                        Logger.warn("[probe12] openMachineGuiClick failed: " + t);
                }
        }

        private static void guiSlotTests(Object screen, Object player) {
                try {
                        Field dF = screen.getClass().getField("delegate");
                        Object delegate = dF.get(screen);
                        Field invF = null;
                        for (Class<?> c = delegate.getClass(); c != null && invF == null; c = c.getSuperclass()) {
                                try {
                                        invF = c.getField("inventorySlots");
                                } catch (NoSuchFieldException ignored) {
                                }
                        }
                        if (invF == null) {
                                Logger.warn("[probe12] T3 no inventorySlots on " + delegate.getClass().getName());
                                return;
                        }
                        Object cont = invF.get(delegate);
                        if (!(cont instanceof net.minecraft.src.Container)) {
                                Logger.warn("[probe12] T3 container is " + (cont == null ? "null" : cont.getClass().getName()));
                                return;
                        }
                        net.minecraft.src.Container c = (net.minecraft.src.Container) cont;
                        Object dirt = shimItemVanilla("STICK");
                        if (dirt == null) {
                                Logger.warn("[probe12] T3 no stick item");
                                return;
                        }
                        net.minecraft.src.InventoryPlayer view = c.containerPlayerView();
                        if (view == null) {
                                Logger.warn("[probe12] T3 container has no player view (slots dead?)");
                                return;
                        }

                        net.minecraft.src.ItemStack carried = new net.minecraft.src.ItemStack(
                                        (net.minecraft.src.Item) dirt, 3);
                        view.setCarried(carried);
                        c.slotClick(0, 0, false, (net.minecraft.core.entity.player.Player) player);
                        t3Place = c.getSlot(0) != null && c.getSlot(0).getHasStack();

                        c.slotClick(0, 0, false, (net.minecraft.core.entity.player.Player) player);
                        net.minecraft.src.ItemStack back = view.getCarried();
                        t3Pickup = back != null && c.getSlot(0) != null && !c.getSlot(0).getHasStack();

                        try {
                                net.minecraft.core.entity.player.Player owner = view.player != null ? view.player
                                                : (net.minecraft.core.entity.player.Player) player;
                                net.minecraft.core.player.inventory.container.ContainerInventory cinv =
                                                net.minecraft.src.InventoryPlayer.coreOf(owner);
                                Object cobble = shimItemVanilla("COAL");
                                if (cinv != null && cobble != null) {
                                        Object coreItem = ((net.minecraft.src.Item) cobble).toCore();
                                        if (coreItem instanceof net.minecraft.core.item.Item) {
                                                cinv.mainInventory[0] = new net.minecraft.core.item.ItemStack(
                                                                (net.minecraft.core.item.Item) coreItem, 7);
                                                for (int i = 0; i < c.slots.size(); i++) {
                                                        net.minecraft.src.Slot s = c.slots.get(i);
                                                        if (s.inventory instanceof net.minecraft.src.InventoryPlayer
                                                                        && s.slotIndex == 0) {
                                                                net.minecraft.src.ItemStack got = s.getStack();
                                                                t3InvRead = got != null && got.stackSize == 7;
                                                                break;
                                                        }
                                                }
                                                cinv.mainInventory[0] = null;
                                        }
                                }
                        } catch (Throwable t) {
                                Logger.warn("[probe12] T3 invRead detail: " + t);
                        }
                        if (back != null) {
                                view.setCarried(null);
                        }
                } catch (Throwable t) {
                        Logger.warn("[probe12] T3 guiSlotTests failed: " + t);
                }
        }

        private static Object shimItemVanilla(String constName) {
                try {
                        Object items = Class.forName("net.minecraft.core.item.Items").getField(constName).get(null);
                        int legacy = LegacyIdMap.legacyItemId((net.minecraft.core.item.Item) items);
                        return LegacyIdMap.itemById(legacy);
                } catch (Throwable t) {
                        return null;
                }
        }





        private static boolean testArmorVisibility(Object player) {
                try {
                        Object modIc2 = modInstance("mod_IC2");
                        if (modIc2 == null) return false;
                        Object jetpackShim = modIc2.getClass().getField("itemArmorJetpack").get(modIc2);
                        if (!(jetpackShim instanceof net.minecraft.src.Item)) return false;
                        Object btaItem = ((net.minecraft.src.Item) jetpackShim).toCore();
                        if (!(btaItem instanceof net.minecraft.core.item.Item)) return false;
                        net.minecraft.core.entity.player.Player p =
                                        (net.minecraft.core.entity.player.Player) player;
                        net.minecraft.core.player.inventory.container.ContainerInventory cinv =
                                        (net.minecraft.core.player.inventory.container.ContainerInventory) p.inventory;
                        net.minecraft.core.item.ItemStack[] armor = cinv.armorInventory;
                        net.minecraft.core.item.ItemStack prev = armor[1];
                        try {
                                armor[1] = new net.minecraft.core.item.ItemStack(
                                                (net.minecraft.core.item.Item) btaItem, 1);
                                net.minecraft.src.InventoryPlayer view =
                                                com.legacybridge.bridge.LegacyEngineBridge.getInventoryPlayer(p);
                                view.syncFromCore();

                                net.minecraft.src.ItemStack[] arr =
                                                com.legacybridge.bridge.LegacyEngineBridge.getArmorInventory(view);
                                boolean viaArray = arr != null && arr.length > 2 && arr[2] != null
                                                && arr[2].getItem() == jetpackShim;
                                net.minecraft.src.ItemStack viaSlot = view.armorItemInSlot(2);
                                boolean viaMethod = viaSlot != null && viaSlot.getItem() == jetpackShim;
                                Logger.info("[probe12] T4 detail: array[2]=" + viaArray
                                                + " armorItemInSlot(2)=" + viaMethod);
                                return viaArray && viaMethod;
                        } finally {
                                armor[1] = prev;
                        }
                } catch (Throwable t) {
                        Logger.warn("[probe12] T4 armor failed: " + t);
                        return false;
                }
        }



        private static boolean testJetpackLive(Object player) {
                try {
                        Object modIc2 = modInstance("mod_IC2");
                        if (modIc2 == null) return false;
                        Object jetpackShim = modIc2.getClass().getField("itemArmorJetpack").get(modIc2);
                        Object btaItem = ((net.minecraft.src.Item) jetpackShim).toCore();
                        net.minecraft.core.entity.player.Player p =
                                        (net.minecraft.core.entity.player.Player) player;
                        net.minecraft.core.player.inventory.container.ContainerInventory cinv =
                                        (net.minecraft.core.player.inventory.container.ContainerInventory) p.inventory;
                        net.minecraft.core.item.ItemStack[] armor = cinv.armorInventory;
                        net.minecraft.core.item.ItemStack prev = armor[1];
                        try {
                                armor[1] = new net.minecraft.core.item.ItemStack(
                                                (net.minecraft.core.item.Item) btaItem, 1);



                                try {
                                        p.getClass().getField("y").setDouble(p, 64.0);
                                } catch (Throwable ignored) {
                                }
                                int dmgBefore = armor[1].getMetadata();
                                double yBefore = (Double) p.getClass().getField("y").get(p);
                                double myBefore = (Double) p.getClass().getField("yd").get(p);
                                Class<?> jp = Class.forName("ic2.ItemArmorJetpack", true, legacyLoader());
                                Method use = jp.getMethod("useJetpack",
                                                Class.forName("net.minecraft.core.entity.player.Player"));
                                use.setAccessible(true);
                                use.invoke(null, p);
                                int dmgAfter = armor[1].getMetadata();
                                double myAfter = (Double) p.getClass().getField("yd").get(p);
                                Logger.info("[probe12] T4 jetpack detail: damage " + dmgBefore + "->" + dmgAfter
                                                + " motionY " + String.format("%.3f", myBefore) + "->"
                                                + String.format("%.3f", myAfter)
                                                + " y=" + String.format("%.1f", yBefore));
                                return dmgAfter != dmgBefore && myAfter > myBefore;
                        } finally {
                                armor[1] = prev;
                        }
                } catch (Throwable t) {
                        Logger.warn("[probe12] T4 jetpack failed: " + t);
                        return false;
                }
        }



        private static boolean spawnDynamite(Object world, Object player) {
                try {
                        Class<?> cls = Class.forName("ic2.EntityDynamite", true, legacyLoader());
                        Object dyn = cls.getConstructor(
                                        Class.forName("net.minecraft.core.world.World"),
                                        double.class, double.class, double.class, boolean.class)
                                        .newInstance(world,
                                                        (double) px + 0.5, (double) gy + 2.5, (double) pz + 0.5,
                                                        Boolean.FALSE);
                        Object out = world.getClass().getMethod("entityJoinedWorld",
                                        Class.forName("net.minecraft.core.entity.Entity")).invoke(world, dyn);
                        return Boolean.TRUE.equals(out);
                } catch (Throwable t) {
                        Logger.warn("[probe12] T7 spawn failed: " + t);
                        return false;
                }
        }




        private static int[] analyzePamTextures() {
                try {
                        java.io.File dir = com.legacybridge.FabricPaths.gameDir()
                                        .resolve("legacybridge/assets/pamfood/textures/item").toFile();
                        java.io.File[] pngs = dir.listFiles();
                        if (pngs == null || pngs.length == 0) return null;
                        java.awt.image.BufferedImage pam = loadImage("pam/pamitems.png");
                        java.awt.image.BufferedImage vanilla = loadImage("gui/items.png");
                        if (pam == null) {
                                Logger.warn("[probe12] T5 /pam/pamitems.png not loadable");
                                return null;
                        }
                        int pamHits = 0, vanillaHits = 0, other = 0;
                        java.util.List<int[]> pamCells = cellsOf(pam);
                        java.util.List<int[]> vanillaCells = vanilla != null ? cellsOf(vanilla) : java.util.Collections.<int[]>emptyList();
                        for (java.io.File png : pngs) {
                                if (!png.getName().endsWith(".png")) continue;


                                if (png.getName().startsWith("block_")) continue;
                                try {
                                        java.awt.image.BufferedImage img = javax.imageio.ImageIO.read(png);
                                        if (img == null || img.getWidth() != 16) continue;
                                        int[] pix = img.getRGB(0, 0, 16, 16, null, 0, 16);
                                        if (contains(pamCells, pix)) pamHits++;
                                        else if (contains(vanillaCells, pix)) vanillaHits++;
                                        else other++;
                                } catch (Throwable ignored) {
                                }
                        }
                        return new int[]{pamHits, vanillaHits, other};
                } catch (Throwable t) {
                        Logger.warn("[probe12] T5 pam analysis failed: " + t);
                        return null;
                }
        }

        private static java.awt.image.BufferedImage loadImage(String path) {
                try {
                        Object cl = Class.forName("com.legacybridge.LegacyClassLoader")
                                        .getMethod("sharedOrNull").invoke(null);
                        java.io.InputStream in = cl instanceof ClassLoader
                                        ? ((ClassLoader) cl).getResourceAsStream(path) : null;
                        if (in == null) in = LegacyProbeV12.class.getClassLoader().getResourceAsStream(path);
                        if (in == null) return null;
                        try {
                                return javax.imageio.ImageIO.read(in);
                        } finally {
                                in.close();
                        }
                } catch (Throwable t) {
                        return null;
                }
        }

        private static java.util.List<int[]> cellsOf(java.awt.image.BufferedImage sheet) {
                java.util.List<int[]> out = new java.util.ArrayList<int[]>(256);
                int cols = sheet.getWidth() / 16, rows = sheet.getHeight() / 16;
                for (int r = 0; r < rows; r++) {
                        for (int c = 0; c < cols; c++) {
                                out.add(sheet.getRGB(c * 16, r * 16, 16, 16, null, 0, 16));
                        }
                }
                return out;
        }

        private static boolean contains(java.util.List<int[]> cells, int[] pix) {
                for (int[] cell : cells) {
                        if (java.util.Arrays.equals(cell, pix)) return true;
                }
                return false;
        }

        private static boolean modelHasTintindex(String ns) {
                java.io.File dir = com.legacybridge.FabricPaths.gameDir()
                                .resolve("legacybridge/assets/" + ns + "/models/block").toFile();
                return scanModels(dir, "tintindex", null);
        }


        private static boolean scanModels(java.io.File dir, String needle, String exclude) {
                try {
                        java.io.File[] files = dir.listFiles();
                        if (files == null) return false;
                        for (java.io.File f : files) {
                                if (!f.getName().endsWith(".json")) continue;
                                try {
                                        String s = new String(java.nio.file.Files.readAllBytes(f.toPath()), "UTF-8");
                                        if (s.contains(needle)) {
                                                if (exclude != null && s.contains(exclude)) continue;
                                                return true;
                                        }
                                } catch (Throwable ignored) {
                                }
                        }
                } catch (Throwable ignored) {
                }
                return false;
        }



        private static boolean netEntryPresent(String entityClass, Object world) {
                try {
                        Class<?> cls = Class.forName(entityClass, true, legacyLoader());
                        Class<?> handler = Class.forName("net.minecraft.core.net.entity.NetEntityHandler");
                        Object entity = cls.getDeclaredConstructor(
                                        Class.forName("net.minecraft.core.world.World")).newInstance(world);
                        Method getTracked = null;
                        for (Method m : handler.getMethods()) {
                                if (m.getName().equals("getTrackedEntry") && m.getParameterCount() == 1) {
                                        getTracked = m;
                                        break;
                                }
                        }
                        if (getTracked == null) return false;
                        getTracked.setAccessible(true);
                        Object entry = getTracked.invoke(null, entity);
                        return entry != null;
                } catch (Throwable t) {
                        Logger.warn("[probe12] T1 detail (" + entityClass + "): " + t);
                        return false;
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

        private static void pressKey(Object screen, char c, int key) {
                try {
                        Method m = screen.getClass().getMethod("keyPressed",
                                        char.class, int.class, int.class, int.class);
                        m.invoke(screen, c, key, 0, 0);
                } catch (Throwable t) {
                        Logger.warn("[probe12] pressKey failed: " + t);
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

        private static Object currentScreen(Object mc) {
                try {
                        return mc.getClass().getField("currentScreen").get(mc);
                } catch (Throwable t) {
                        return null;
                }
        }

        private static ClassLoader legacyLoader() {
                try {
                        Object cl = Class.forName("com.legacybridge.LegacyClassLoader")
                                        .getMethod("sharedOrNull").invoke(null);
                        return cl instanceof ClassLoader ? (ClassLoader) cl : LegacyProbeV12.class.getClassLoader();
                } catch (Throwable t) {
                        return LegacyProbeV12.class.getClassLoader();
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
                        return shimBlock.getClass().getField("block").get(shimBlock);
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

        private static int countEntities(Object world, String frag) {
                try {
                        Object list = world.getClass().getMethod("getLoadedEntityList").invoke(world);
                        int n = 0;
                        for (Object e : (List<?>) list) {
                                if (e.getClass().getSimpleName().contains(frag)) n++;
                        }
                        return n;
                } catch (Throwable t) {
                        return 0;
                }
        }
}
