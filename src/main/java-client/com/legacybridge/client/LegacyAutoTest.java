package com.legacybridge.client;

import java.awt.AWTException;
import java.awt.Rectangle;
import java.awt.Robot;
import java.awt.Toolkit;
import java.awt.image.BufferedImage;
import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import javax.imageio.ImageIO;

import net.minecraft.core.block.Block;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;

import com.legacybridge.LegacyContentRegistry;
import com.legacybridge.Logger;



















public final class LegacyAutoTest {

    private static int phase = 0;
    private static int wait = 0;
    private static int shot = 0;
    private static int worldMisses = 0;
    private static int totalWait = 0;
    private static final List<String> placed = new ArrayList<String>();
    private static final List<int[]> placedPositions = new ArrayList<int[]>();
    private static final List<String> placedTags = new ArrayList<String>();
    private static int guiIndex = 0;
    private static boolean entityRepositioned;
    private static boolean entityShotLit;
    private static int litPolls;
    private static int arenaStandY = Integer.MIN_VALUE;





    private static double[] arenaCenter;



    private static double[] wallCenter;

    private static boolean recenteredFar;
    private static final List<Object> spawnedEntities = new ArrayList<Object>();
    private static final List<double[]> entitySpots = new ArrayList<double[]>();
    private static Robot robot;
    private static boolean failed;

    private static Object blastEntity;

    private static Object mc;
    private static Method mCreateWorld, mDisplayScreen, mShutdown;

    private LegacyAutoTest() {}

    public static boolean enabled() {
        return Boolean.getBoolean("legacybridge.autotest");
    }

    public static void start() {
        if (phase != 0) return;
        try {
            Class<?> mcl = Class.forName("net.minecraft.client.Minecraft");
            mc = mcl.getMethod("getMinecraft").invoke(null);
            for (Method m : mcl.getMethods()) {
                if (m.getName().equals("createAndStartWorld") && m.getParameterCount() == 1) mCreateWorld = m;
                if (m.getName().equals("displayScreen") && m.getParameterCount() == 1) mDisplayScreen = m;
                if (m.getName().equals("shutdown") && m.getParameterCount() == 0) mShutdown = m;
            }
            robot = null;
        } catch (Throwable t) {
            Logger.error("[autotest] cannot access client: " + t, null);
            failed = true;
            return;
        }
        phase = 1;
        wait = 80;
        Logger.info("[autotest] visual verification driver armed");
    }

    private static Object mcField(String name) {
        try {
            Field f = mc.getClass().getField(name);
            f.setAccessible(true);
            return f.get(mc);
        } catch (Throwable t) {
            return null;
        }
    }

    private static Object mcWorld() {
        Object w = mcField("currentWorld");
        return w != null ? w : mcField("theWorld");
    }






    private static String pendingShotLabel = null;
    private static int pendingShotTicks = 0;



    private static void shotDelayed(String label) {
        pendingShotLabel = label;
        pendingShotTicks = 10;
    }


    public static void tick() {
        if (phase == 0) return;
        if (pendingShotLabel != null) {
            if (--pendingShotTicks <= 0) {
                String lbl = pendingShotLabel;
                pendingShotLabel = null;
                shot(lbl);
            } else {
                return;
            }
        }
        if (wait > 0) {


            if (!spawnedEntities.isEmpty() && (phase == 8 || phase == 9) && (wait % 5) == 0) {
                Object e0 = spawnedEntities.get(0);
                Object pl = mcField("thePlayer");
                boolean rm = false;
                try {
                    rm = (Boolean) e0.getClass().getMethod("isRemoved").invoke(e0);
                } catch (Throwable ignored) {
                }
                Logger.info("[probe] wait=" + wait + " " + e0.getClass().getSimpleName()
                        + " pos=" + (int) doubleOf(e0, "x") + "/" + (int) doubleOf(e0, "y") + "/"
                        + (int) doubleOf(e0, "z") + " removed=" + rm
                        + (pl != null ? " | player " + (int) doubleOf(pl, "x") + "/" + (int) doubleOf(pl, "y")
                                + "/" + (int) doubleOf(pl, "z") : ""));
            }
            wait--;
            return;
        }
        try {
            Object world = mcWorld();
            Object player = mcField("thePlayer");






            boolean probeOwnsSession = Boolean.getBoolean("legacybridge.probe15")
                            || Boolean.getBoolean("legacybridge.probe14");
            if (phase >= 4 && phase < 14 && (world == null || player == null)) {
                if (probeOwnsSession) {
                    totalWait = 0;
                    if (wait == 0) wait = 5;
                    return;
                }
                if (totalWait < 600) {
                    if (wait == 0) {
                        totalWait += 5;
                        wait = 5;
                        Logger.warn("[autotest] world/player briefly null (phase " + phase + ") - waiting");
                    }
                } else {
                    mDisplayScreen.invoke(mc, (Object) null);
                    fail("world/player lost for " + totalWait + " ticks (phase " + phase + ")");
                }
                return;
            }
            if (Boolean.getBoolean("legacybridge.probe19") && phase >= 3) {
                probe19Tick(world, player);
                return;
            }
            if (Boolean.getBoolean("legacybridge.probe20") && phase >= 3) {
                probe20Tick(world, player);
                return;
            }
            if (Boolean.getBoolean("legacybridge.probe21") && phase >= 3) {
                probe21Tick(world, player);
                return;
            }
            if (Boolean.getBoolean("legacybridge.probe22") && phase >= 3) {
                probe22Tick(world, player);
                drainShotRenames();
                return;
            }
            if (Boolean.getBoolean("legacybridge.probe23") && phase >= 3
                            && (!Boolean.getBoolean("legacybridge.probe24") || p24stage >= 99)) {



                probe23Tick(world, player);
                drainShotRenames();
                return;
            }
            if (Boolean.getBoolean("legacybridge.probe24") && phase >= 3) {
                probe24Tick(world, player);
                drainShotRenames();
                return;
            }
            switch (phase) {
                case 1: {
                    Object cfg = Class.forName("net.minecraft.core.world.settings.WorldConfiguration")
                            .getDeclaredConstructor().newInstance();
                    try {
                        Field wn = cfg.getClass().getDeclaredField("worldName");
                        wn.setAccessible(true);
                        wn.set(cfg, "lb-auto");
                    } catch (Throwable ignored) {
                    }
                    try {



                        String seedProp = System.getProperty("legacybridge.autotest.seed");
                        if (seedProp != null && !seedProp.trim().isEmpty()) {
                            long seed = Long.parseLong(seedProp.trim());
                            cfg.getClass().getMethod("setNumericSeed", long.class).invoke(cfg, seed);
                            Logger.info("[autotest] world seed forced to " + seed);
                        }
                    } catch (Throwable t) {
                        Logger.warn("[autotest] seed override failed: " + t);
                    }
                    try {





                        boolean survival = Boolean.getBoolean("legacybridge.autotest.survival");
                        String want = survival ? "survival" : "creative";
                        Object gamemode = null;
                        for (Field f : Class.forName("net.minecraft.core.player.gamemode.Gamemodes")
                                .getFields()) {
                            String n = f.getName().toLowerCase();
                            if (n.contains(want)) {
                                gamemode = f.get(null);
                                break;
                            }
                        }
                        if (gamemode == null) {
                            for (Field f : Class.forName("net.minecraft.core.player.gamemode.Gamemodes")
                                    .getFields()) {
                                String n = f.getName().toLowerCase();
                                if (n.contains("creative")) {
                                    gamemode = f.get(null);
                                    break;
                                }
                            }
                        }
                        if (gamemode != null) {
                            cfg.getClass().getMethod("setGamemode",
                                    Class.forName("net.minecraft.core.player.gamemode.Gamemode"))
                                    .invoke(cfg, gamemode);
                            Logger.info("[autotest] world gamemode: " + want);
                        }
                    } catch (Throwable ignored) {
                    }
                    mCreateWorld.invoke(mc, cfg);
                    Logger.info("[autotest] world creation requested");
                    phase = 2;
                    wait = 100;
                    break;
                }
                case 2: {
                    if (world == null || player == null) {






                        if (Boolean.getBoolean("legacybridge.probe15")
                                        || Boolean.getBoolean("legacybridge.probe14")) {
                            worldMisses = 0;
                            return;
                        }
                        if (++worldMisses > 600) {
                            fail("world never loaded");
                            return;
                        }
                        return;
                    }

                    int put = 0;
                    for (LegacyContentRegistry.PendingItem p : LegacyContentRegistry.items()) {
                        if (p.btaItem == null || put >= 9) continue;
                        try {
                            Object st = p.btaItem.getClass().getMethod("getDefaultStack").invoke(p.btaItem);
                            Object inv = player.getClass().getField("inventory").get(player);
                            inv.getClass().getMethod("insertItem",
                                    Class.forName("net.minecraft.core.item.ItemStack"), boolean.class)
                                    .invoke(inv, st, Boolean.TRUE);
                            put++;
                        } catch (Throwable ignored) {
                        }
                    }
                    Logger.info("[autotest] hotbar loaded with " + put + " legacy item stack(s)");


                    try {
                        mDisplayScreen.invoke(mc, (Object) null);
                    } catch (Throwable ignored) {
                    }
                    try {
                        Object inv = player.getClass().getField("inventory").get(player);
                        inv.getClass().getMethod("setCurrentSlot", int.class, boolean.class)
                                .invoke(inv, 0, Boolean.TRUE);
                    } catch (Throwable ignored) {
                    }
                    phase = 3;
                    wait = 40;
                    break;
                }
                case 3: {


                    relocatePlayerToSurface((World) world, player);
                    shotDelayed("held_item");
                    phase = 4;
                    wait = 20;
                    break;
                }
                case 4: {
                    try {
                        Class<?> scr = Class.forName(
                                "net.minecraft.client.gui.container.ScreenInventoryCreative");
                        for (java.lang.reflect.Constructor<?> c : scr.getDeclaredConstructors()) {
                            Class<?>[] pt = c.getParameterTypes();
                            if (pt.length == 1 && pt[0].isInstance(player)) {
                                c.setAccessible(true);
                                mDisplayScreen.invoke(mc, c.newInstance(player));
                                break;
                            }
                        }
                    } catch (Throwable t) {
                        Throwable cause = t;
                        while (cause.getCause() != null) cause = cause.getCause();
                        Logger.warn("[autotest] creative screen open failed: " + cause
                                + " (survival gamemode may deny the creative inventory - OK)");
                    }
                    phase = 5;
                    wait = 60;
                    break;
                }
                case 5: {
                    shot("creative_inventory");
                    mDisplayScreen.invoke(mc, (Object) null);





                    forceClearWeather((World) world);
                    forceDay((World) world);



                    relocatePlayerToSurface((World) world, player);





                    buildEntityArena((World) world, player);
                    buildShowcaseWall((World) world, player);
                    buildBbShowcase((World) world, player);
                    dumpCreativeDoorItems();




                    phase = 6;



                    wait = 300;
                    break;
                }
                case 6: {


                    snapPlayerToCameraColumn(player);




                    if (wallCenter != null) {
                        aimCameraAt(player, wallCenter[0], wallCenter[1], wallCenter[2]);
                    }
                    forceDay((World) world);
                    shotDelayed("legacy_blocks_wall");
                    if (bbWallCenter != null) {
                        aimCameraAt(player, bbWallCenter[0], bbWallCenter[1], bbWallCenter[2]);
                        shotDelayed("bb_showcase");
                    }

                    World w = (World) world;
                    double pxv = doubleOf(player, "x"), pzv = doubleOf(player, "z");
                    int px = (int) Math.floor(pxv), pz = (int) Math.floor(pzv);
                    double pyv = doubleOf(player, "y");
                    int gy = groundY(w, px, pz, (int) Math.floor(pyv));
                    int i = 0;
                    for (LegacyContentRegistry.PendingBlock p : LegacyContentRegistry.blocks()) {
                        if (p.btaBlock == null || !(p.btaBlock instanceof Block)) continue;
                        if (placed.size() >= 10) break;
                        String n = p.slug;
                        if (!isMachine(n)) continue;
                        if (placed.contains(n)) continue;
                        int bx = px + 4 + (i * 3), bz = pz;
                        try {
                            Block<?> b = (Block<?>) p.btaBlock;
                            TilePos tp = new TilePos(bx, gy + 1, bz);









                            int meta = isMachine(n) ? 1 : 0;
                            boolean placedOk = false;
                            try {
                                Class<?> stackCls = Class.forName("net.minecraft.core.item.ItemStack");
                                Object blockItem = b.asItem();
                                Object stack = blockItem != null
                                        ? stackCls.getConstructor(Class.forName("net.minecraft.core.item.Item"), int.class, int.class)
                                                .newInstance(blockItem, 1, meta)
                                        : null;
                                if (stack != null) {
                                    Object controller = mcField("playerController");
                                    Object out = controller.getClass().getMethod("useOrPlaceItemStackOnTile",
                                            Class.forName("net.minecraft.core.entity.player.Player"),
                                            Class.forName("net.minecraft.core.world.World"), stackCls,
                                            Class.forName("net.minecraft.core.world.pos.TilePosc"),
                                            Class.forName("net.minecraft.core.util.helper.Side"), double.class, double.class)
                                            .invoke(controller, player, w, stack, tp,
                                                    Class.forName("net.minecraft.core.util.helper.Side").getField("SOUTH").get(null),
                                                    0.5, 0.5);
                                    placedOk = Boolean.TRUE.equals(out);
                                }
                            } catch (Throwable t) {
                                Logger.warn("[autotest] controller place failed for " + n + ": " + t);
                            }
                            if (!placedOk) {

                                w.setBlockTypeData(tp, b, meta);
                                try {
                                    b.getLogic().onPlacedByWorld(w, tp);
                                } catch (Throwable t) {
                                    Logger.warn("[autotest] onPlacedByWorld threw for " + n + ": " + t);
                                }
                            }
                            Object teCheck = w.getTileEntity(tp);
                            Logger.info("[autotest] TE at " + tp + " = "
                                    + (teCheck == null ? "NULL" : teCheck.getClass().getName())
                                    + " blockData=" + w.getBlockData(tp) + " viaController=" + placedOk);
                            placed.add(n);
                            placedPositions.add(new int[]{bx, gy + 1, bz, meta});
                            placedTags.add(n);
                            Logger.info("[autotest] placed " + n + " at " + bx + "," + (gy + 1) + "," + bz + " meta=" + meta);
                            i++;
                        } catch (Throwable t) {
                            Logger.warn("[autotest] place " + n + " failed: " + t);
                        }
                    }
                    phase = 7;
                    wait = 200;
                    break;
                }
                case 7: {

                    snapPlayerToCameraColumn(player);

                    try {
                        double mx = 0, my = 0, mz = 0;
                        int mn = 0;
                        for (int[] mp : placedPositions) {
                            mx += mp[0] + 0.5; my += mp[1] + 0.5; mz += mp[2] + 0.5; mn++;
                        }
                        if (mn > 0) {
                            aimCameraAt(player, mx / mn, my / mn, mz / mn);
                        }
                    } catch (Throwable ignored) {
                    }
                    forceDay((World) world);
                    shotDelayed("machines_placed");
                    guiIndex = 0;
                    phase = 8;
                    wait = 100;
                    break;
                }
                case 8: {



                    writeVerificationReport();


                    recenteredFar = false;


                    forceClearWeather((World) world);
                    forceDay((World) world);
                    spawnTestEntities(world, player);
                    phase = 9;



                    wait = 200;
                    break;
                }
                case 9: {
                    if (!entityRepositioned) {




                        entityRepositioned = true;
                        repositionSpawnedEntities();


                        snapPlayerToCameraColumn(player);
                        aimCameraAtEntities(player);


                        wait = 300;
                        break;
                    }
                    if (!entityShotLit) {


                        snapPlayerToCameraColumn(player);
                        aimCameraAtEntities(player);
                        forceClearWeather((World) world);
                        forceDay((World) world);



                        entityShotLit = centerIsLit();
                        if (!entityShotLit) {
                            if (++litPolls > 400) {
                                Logger.warn("[autotest] entity view still unlit after 20s - shooting anyway");
                                entityShotLit = true;
                            } else {
                                wait = 1;
                                break;
                            }
                        }
                    }

                    try {
                        StringBuilder sb = new StringBuilder("[autotest] at-shot layout: player "
                                + (int) doubleOf(player, "x") + "/" + (int) doubleOf(player, "y") + "/"
                                + (int) doubleOf(player, "z") + " yaw=" + player.getClass().getField("yRot").getFloat(player)
                                + " pitch=" + player.getClass().getField("xRot").getFloat(player) + ";");
                        for (int i = 0; i < spawnedEntities.size(); i++) {
                            Object e = spawnedEntities.get(i);
                            boolean rm = false;
                            try {
                                rm = (Boolean) e.getClass().getMethod("isRemoved").invoke(e);
                            } catch (Throwable ignored) {
                            }
                            sb.append(" ").append(e.getClass().getSimpleName()).append("@")
                                    .append((int) doubleOf(e, "x")).append(",")
                                    .append((int) doubleOf(e, "y")).append(",")
                                    .append((int) doubleOf(e, "z")).append(rm ? "RM" : "");
                        }
                        Logger.info(sb.toString());
                        Logger.info("[autotest] adapter render calls so far: "
                                + com.legacybridge.client.LegacyEntityRendererAdapter.RENDER_CALLS.get()
                                + ", last=" + com.legacybridge.client.LegacyEntityRendererAdapter.lastRenderedEntity
                                + ", glFlushes=" + com.legacybridge.gl.LegacyGL11.ENT_FLUSHES);
                    try {

                        try {
                            Object rg = mcField("renderGlobal");
                            if (rg != null) {
                                java.lang.reflect.Field fe = null;
                                for (Class<?> c = rg.getClass(); c != null && fe == null; c = c.getSuperclass()) {
                                    try { fe = c.getDeclaredField("renderedEntities"); fe.setAccessible(true); } catch (Throwable ignored) {}
                                }
                                java.lang.reflect.Field ft = null;
                                for (Class<?> c = rg.getClass(); c != null && ft == null; c = c.getSuperclass()) {
                                    try { ft = c.getDeclaredField("totalEntities"); ft.setAccessible(true); } catch (Throwable ignored) {}
                                }
                                java.lang.reflect.Field fn = null;
                                for (Class<?> c = rg.getClass(); c != null && fn == null; c = c.getSuperclass()) {
                                    try { fn = c.getDeclaredField("noEntityRenderFrames"); fn.setAccessible(true); } catch (Throwable ignored) {}
                                }
                                Object dirty = null;
                                try {
                                    java.lang.reflect.Field fd2 = null;
                                    for (Class<?> c = rg.getClass(); c != null && fd2 == null; c = c.getSuperclass()) {
                                        try { fd2 = c.getDeclaredField("dirtyChunks"); fd2.setAccessible(true); } catch (Throwable ignored) {}
                                    }
                                    if (fd2 != null) dirty = fd2.get(rg);
                                } catch (Throwable ignored) {
                                }
                                Logger.info("[autotest] renderGlobal counters: rendered=" + (fe == null ? "?" : fe.get(rg))
                                                + " total=" + (ft == null ? "?" : ft.get(rg))
                                                + " noEntityRenderFrames=" + (fn == null ? "?" : fn.get(rg))
                                                + " dirtyChunks=" + (dirty == null ? "?" : (dirty instanceof java.util.Collection ? ((java.util.Collection<?>) dirty).size() : String.valueOf(dirty))));
                            }
                        } catch (Throwable t) {
                            Logger.warn("[autotest] renderGlobal probe failed: " + t);
                        }

                        try {
                            Object cam = mcField("activeCamera");
                            Object frustum = cam.getClass().getMethod("getFrustum").invoke(cam);
                            Object camPos = cam.getClass().getMethod("getPosition", float.class).invoke(cam, 0.5f);
                            float renderDist = 1.0f;
                            try {
                                Class<?> optCls = Class.forName("net.minecraft.client.option.GameSettings");
                                Object opt = optCls.getField("ENTITY_RENDER_DISTANCE").get(null);
                                renderDist = ((Float) optCls.getField("value").get(opt)).floatValue();
                            } catch (Throwable ignored) {
                            }
                            int frustumOk = 0, shouldOk = 0;
                            for (Object e : spawnedEntities) {
                                java.lang.reflect.Method isVisible = frustum.getClass().getMethod("isVisible",
                                        Class.forName("org.joml.primitives.AABBdc"), float.class);
                                boolean fok = (Boolean) isVisible.invoke(frustum,
                                                e.getClass().getField("bb").get(e), 0.5f);
                                if (fok) frustumOk++;
                                boolean sok;
                                try {
                                    sok = (Boolean) e.getClass().getMethod("shouldRender",
                                                    Class.forName("org.joml.Vector3dc"), double.class)
                                                    .invoke(e, camPos, (double) renderDist);
                                } catch (Throwable t2) {
                                    sok = true;
                                }
                                if (sok) shouldOk++;
                            }
                            Logger.info("[autotest] gate probes over " + spawnedEntities.size()
                                            + " entities: frustumOK=" + frustumOk + " shouldRenderOK=" + shouldOk
                                            + " renderDist=" + renderDist);
                            try {
                                double cyaw = (Double) cam.getClass().getMethod("getYRot", float.class).invoke(cam, 1.0f);
                                double cpitch = (Double) cam.getClass().getMethod("getXRot", float.class).invoke(cam, 1.0f);
                                double cx = (Double) cam.getClass().getMethod("getX", float.class).invoke(cam, 1.0f);
                                double cy = (Double) cam.getClass().getMethod("getY", float.class).invoke(cam, 1.0f);
                                double cz = (Double) cam.getClass().getMethod("getZ", float.class).invoke(cam, 1.0f);
                                java.lang.reflect.Method isVisible = frustum.getClass().getMethod("isVisible",
                                        Class.forName("org.joml.primitives.AABBdc"), float.class);
                                Object bigBox = org.joml.primitives.AABBd.class
                                                .getConstructor(double.class, double.class, double.class,
                                                                double.class, double.class, double.class)
                                                .newInstance(cx - 60, cy - 60, cz - 60, cx + 60, cy + 60, cz + 60);
                                boolean bigOk = (Boolean) isVisible.invoke(frustum, bigBox, 0.5f);

                                StringBuilder ladder = new StringBuilder();
                                try {
                                    java.lang.reflect.Constructor<?> aac = org.joml.primitives.AABBd.class
                                                    .getConstructor(double.class, double.class, double.class,
                                                                    double.class, double.class, double.class);
                                    String[] dirs = {"+Z", "-Z", "+X", "-X"};
                                    for (int d = 0; d < 4; d++) {
                                        ladder.append(dirs[d]).append('[');
                                        for (int dist : new int[]{2, 8, 16}) {
                                            double ox = d == 2 ? dist : 0, oz = d == 0 ? dist : (d == 1 ? -dist : 0);
                                            Object box = aac.newInstance(cx + ox - 1, cy - 1, cz + oz - 1,
                                                            cx + ox + 1, cy + 1, cz + oz + 1);
                                            boolean ok = (Boolean) isVisible.invoke(frustum, box, 0.5f);
                                            ladder.append(dist).append(":").append(ok ? "Y" : "n").append(' ');
                                        }
                                        ladder.append("] ");
                                    }
                                } catch (Throwable ignored) {
                                }
                                Object e0 = spawnedEntities.get(0);
                                try {
                                    Object glr = Class.forName("net.minecraft.client.render.renderer.GLRenderer")
                                                    .getDeclaredField("instance").get(null);

                                    java.lang.reflect.Field fi = Class.forName("net.minecraft.client.render.renderer.GLRenderer")
                                                    .getDeclaredField("instance");
                                    fi.setAccessible(true);
                                    glr = fi.get(null);
                                    Object m4 = glr.getClass().getMethod("modelM4f").invoke(glr);
                                    Object v4 = glr.getClass().getMethod("viewM4f").invoke(glr);
                                    Logger.info("[autotest] GL matrices: model=" + m4 + " view=" + v4);
                                } catch (Throwable t) {
                                    Logger.warn("[autotest] matrix probe failed: " + t);
                                }
                                Logger.info("[autotest] cam yaw=" + cyaw + " pitch=" + cpitch + " pos=" + cx + "/"
                                                + cy + "/" + cz + " bigBoxVisible=" + bigOk
                                                + " distLadder=[" + ladder + "] e0bb=" + e0.getClass().getField("bb").get(e0));
                            } catch (Throwable t) {
                                Logger.warn("[autotest] cam probe failed: " + t);
                            }
                        } catch (Throwable t) {
                            Logger.warn("[autotest] gate probe failed: " + t);
                        }
                        Object disp = Class.forName("net.minecraft.client.render.EntityRendererDispatcher")
                                        .getField("instance").get(null);
                        java.lang.reflect.Field rf = null;
                        for (Class<?> dc = disp.getClass(); dc != null && rf == null; dc = dc.getSuperclass()) {
                            try { rf = dc.getDeclaredField("renderers"); rf.setAccessible(true); } catch (Throwable ignored) {}
                        }
                        java.util.Map<?, ?> rmap = (java.util.Map<?, ?>) rf.get(disp);
                        Logger.info("[autotest] dispatcher " + System.identityHashCode(disp) + " renderers map size=" + rmap.size());
                        if (!spawnedEntities.isEmpty()) {
                            Logger.info("[autotest] renderer for " + spawnedEntities.get(0).getClass().getName()
                                            + " = " + rmap.get(spawnedEntities.get(0).getClass()));
                            Object e0 = spawnedEntities.get(0);
                            for (String fn : new String[]{"viewScale", "bbWidth", "bbHeight", "x", "y", "z"}) {
                                try {
                                    java.lang.reflect.Field f = e0.getClass().getField(fn);
                                    Logger.info("[autotest] probe " + e0.getClass().getSimpleName() + "." + fn + " = " + f.get(e0));
                                } catch (Throwable t) {
                                    Logger.warn("[autotest] probe field " + fn + ": " + t);
                                }
                            }
                        }
                    } catch (Throwable t) {
                        Logger.warn("[autotest] dispatcher probe failed: " + t);
                    }
                    } catch (Throwable t) {
                        Logger.warn("[autotest] at-shot layout log failed: " + t);
                    }
                    shot("entities_spawned");





                    if (Boolean.getBoolean("legacybridge.nightprobe")) {
                        try {
                            Object w2 = mcField("currentWorld");
                            w2.getClass().getMethod("setWorldTime", long.class).invoke(w2, Long.valueOf(18000L));
                            Logger.info("[autotest] night probe: world time -> 18000 (midnight)");
                            for (int i = 0; i < 40; i++) { try { Thread.sleep(50L); } catch (InterruptedException ignored) {} }
                            shot("night_arena");
                            Logger.info("[autotest] night probe brightness: " + analyzeRegion("night", "entities"));
                            w2.getClass().getMethod("setWorldTime", long.class).invoke(w2, Long.valueOf(6000L));
                            for (int i = 0; i < 20; i++) { try { Thread.sleep(50L); } catch (InterruptedException ignored) {} }
                            Logger.info("[autotest] night probe done (time restored to noon)");
                        } catch (Throwable t) {
                            Logger.warn("[autotest] night probe failed: " + t);
                        }
                    }

                    try {
                        Class<?> scr = Class.forName("net.minecraft.client.gui.container.ScreenInventory");
                        boolean openedInv = false;
                        for (java.lang.reflect.Constructor<?> c : scr.getDeclaredConstructors()) {
                            Class<?>[] pt = c.getParameterTypes();
                            if (pt.length == 1 && pt[0].isInstance(player)) {
                                c.setAccessible(true);
                                mDisplayScreen.invoke(mc, c.newInstance(player));
                                openedInv = true;
                                break;
                            }
                        }
                        Logger.info("[autotest] inventory open: " + openedInv
                                + " (screen=" + mcField("currentScreen") + ")");
                    } catch (Throwable t) {
                        Logger.warn("[autotest] inventory open failed: " + t);
                    }
                    guiIndex = 0;
                    phase = 10;
                    wait = 30;
                    break;
                }
                case 10: {


                    if (guiIndex >= 3) {
                        try {
                            mDisplayScreen.invoke(mc, (Object) null);
                        } catch (Throwable ignored) {
                        }
                        guiIndex = 0;
                        phase = 12;
                        wait = 10;
                        break;
                    }
                    if (!hoverLegacySlot(guiIndex)) {
                        guiIndex++;
                        wait = 5;
                        break;
                    }
                    phase = 11;
                    wait = 10;
                    break;
                }
                case 11: {
                    shot("item_tooltip_" + guiIndex);
                    guiIndex++;
                    phase = 10;
                    wait = 10;
                    break;
                }
                case 12: {


                    if (guiIndex >= placedPositions.size()) {
                        phase = 16;
                        wait = 10;
                        break;
                    }
                    int[] p = placedPositions.get(guiIndex);
                    boolean opened = openMachineGuiAt(world, player, p[0], p[1], p[2]);
                    if (opened) {
                        phase = 13;
                        wait = 40;
                    } else {
                        Logger.info("[autotest] machine " + guiIndex + " GUI did not open - next");
                        guiIndex++;
                        wait = 5;
                    }
                    break;
                }
                case 13: {
                    if (guiIndex < placedPositions.size()) {
                        String tag = guiIndex < placedTags.size() ? placedTags.get(guiIndex) : "machine";
                        shot("machine_gui_" + guiIndex + "_" + tag);
                        try {
                            mDisplayScreen.invoke(mc, (Object) null);
                        } catch (Throwable ignored) {
                        }
                    }
                    guiIndex++;
                    phase = 12;
                    wait = 15;
                    break;
                }
                case 14: {
                    Logger.info("[autotest] visual tour complete - screenshots in "
                            + new File("screenshots").getAbsolutePath()
                            + (failed ? " (with FAILURES)" : " (all steps OK)"));
                    phase = 15;
                    wait = 40;
                    break;
                }
                case 16: {



                    runFunctionalChecks((World) world, player);
                    phase = 17;
                    wait = 10;
                    break;
                }
                case 17: {





                    ic2SimChecks((World) world, player);


                    round15Checks((World) world, player);
                    phase = 18;
                    wait = 10;
                    break;
                }
                case 18: {



                    try {
                        double px = doubleOf(player, "x"), pz = doubleOf(player, "z");
                        double py = doubleOf(player, "y");
                        Class<?> dynCls = Class.forName("EntityDynamiteSim");
                        Object dyn = dynCls.getConstructor(World.class, double.class, double.class, double.class)
                                        .newInstance((World) world, px + 6, py + 1, pz + 6);
                        ((World) world).entityJoinedWorld((net.minecraft.core.entity.Entity) dyn);
                        blastEntity = dyn;
                        Logger.info("[autotest] dynamite spawned at +6/+6 - fuse 60 ticks");
                        phase = 19;
                        wait = 120;
                    } catch (ClassNotFoundException noSim) {
                        Logger.info("[autotest] lbic2sim not installed - dynamite test skipped");
                        phase = 14;
                        wait = 10;
                    }
                    break;
                }
                case 19: {
                    boolean removed = false;
                    if (blastEntity != null) {
                        try {
                            removed = (Boolean) blastEntity.getClass().getMethod("isRemoved").invoke(blastEntity);
                        } catch (Throwable ignored) {
                        }
                    }
                    Logger.info("[autotest] dynamite blast phase done: entity removed=" + removed
                            + ", client alive - getBlockDensity linkage "
                            + (removed ? "OK (no NoSuchMethodError crash)" : "UNCLEAR (entity still live?)"));
                    shot("dynamite_blast");
                    phase = 14;
                    wait = 10;
                    break;
                }
                default: {
                    if (Boolean.getBoolean("legacybridge.autotest.keepalive")) {

                        break;
                    }
                    mShutdown.invoke(mc);
                    if (failed) {





                        final Thread reaper = new Thread(new Runnable() {
                            public void run() {
                                try { Thread.sleep(10000L); } catch (InterruptedException ignored) {}
                                Runtime.getRuntime().halt(1);
                            }
                        }, "autotest-exit-reaper");
                        reaper.setDaemon(true);
                        reaper.start();
                    }
                    break;
                }
            }
        } catch (Throwable t) {


            StringBuilder chain = new StringBuilder(String.valueOf(t));
            Throwable c = t.getCause();
            int depth = 0;
            while (c != null && depth++ < 8) {
                chain.append("\n[autotest]   caused by: ").append(c);
                StackTraceElement[] st = c.getStackTrace();
                for (int i = 0; i < Math.min(6, st.length); i++) {
                    chain.append("\n[autotest]     at ").append(st[i]);
                }
                c = c.getCause();
            }
            Logger.error("[autotest] phase " + phase + " failed: " + chain, null);
            fail("exception: " + t);
        }
    }









    public static void dayNow(World w) {
        forceDay(w);
    }


    public static void clearWeatherNow(World w) {
        forceClearWeather(w);
    }


    public static void requestScreenshot(String label) {
        if (mc == null) {
            try {
                mc = Class.forName("net.minecraft.client.Minecraft")
                        .getMethod("getMinecraft").invoke(null);
            } catch (Throwable t) {
                Logger.warn("[autotest] probe shot: no mc: " + t);
                return;
            }
        }
        shot(label);
    }

    private static int domKey(java.util.Map<Integer, Integer> map, int count) {
        for (java.util.Map.Entry<Integer, Integer> e : map.entrySet()) {
            if (e.getValue().intValue() != count) continue;
            return e.getKey().intValue();
        }
        return 0;
    }





    public static String analyzeRegion(String tag, String hint) {
        try {
            java.io.File dir = new java.io.File("screenshots/screenshots");
            if (!dir.isDirectory()) dir = new java.io.File("screenshots");
            java.io.File[] files = dir.listFiles(new java.io.FilenameFilter() {
                public boolean accept(java.io.File f, String name) {
                    return name.toLowerCase(java.util.Locale.ROOT).endsWith(".png");
                }
            });
            if (files == null || files.length == 0) return "EMPTY(no files)";
            java.io.File latest = files[0];
            for (java.io.File f : files) {
                if (f.lastModified() > latest.lastModified()) latest = f;
            }
            java.awt.image.BufferedImage img = javax.imageio.ImageIO.read(latest);
            if (img == null) return "EMPTY(unreadable)";
            int w = img.getWidth(), h = img.getHeight();
            int x0 = (int) (w * 0.3), x1 = (int) (w * 0.7);
            int y0 = (int) (h * 0.3), y1 = (int) (h * 0.7);
            java.util.Map<Integer, Integer> colors = new java.util.HashMap<Integer, Integer>();
            int total = 0;
            for (int y = y0; y < y1; y += 2) {
                for (int x = x0; x < x1; x += 2) {
                    int rgb = img.getRGB(x, y) & 0xFFFFFF;
                    Integer c = colors.get(Integer.valueOf(rgb));
                    colors.put(Integer.valueOf(rgb), c == null ? Integer.valueOf(1) : Integer.valueOf(c + 1));
                    total++;
                }
            }
            if (total == 0) return "EMPTY(zero region)";
            int dom = 0;
            for (Integer n : colors.values()) {
                if (n.intValue() > dom) dom = n.intValue();
            }
            double dominance = (double) dom / (double) total;
            if (dominance >= 0.97) {
                return "EMPTY(uniform " + String.format("#%06X", domKey(colors, dom))
                                + " " + String.format("%.0f%%", dominance * 100.0) + ")";
            }
            return "BUSY dom=" + String.format("%.0f%%", dominance * 100.0)
                            + " colors=" + colors.size() + " px=" + total
                            + " file=" + latest.getName();
        } catch (Throwable t) {
            return "EMPTY(failed: " + t + ")";
        }
    }

    private static void forceClearWeather(World w) {
        try {
            Object wm = w.getClass().getMethod("getWeatherManager").invoke(w);
            Object clear = Class.forName("net.minecraft.core.world.weather.Weathers")
                    .getField("OVERWORLD_CLEAR").get(null);
            boolean direct = false;
            for (String[] fn : new String[][]{{"lastWeather", "weather"}, {"currentWeather", "weather"},
                    {"nextWeather", "weather"}, {"weatherDuration", "long"}, {"weatherIntensity", "float"},
                    {"weatherPower", "float"}}) {
                try {
                    Field f = findField(wm.getClass(), fn[0]);
                    if (f == null) break;
                    if ("weather".equals(fn[1])) f.set(wm, clear);
                    else if ("long".equals(fn[1])) f.setLong(wm, 24000L * 10L);
                    else if ("float".equals(fn[1])) f.setFloat(wm, 0.0f);
                    direct = true;
                } catch (Throwable t) {
                    break;
                }
            }
            if (direct) {
                Logger.info("[autotest] weather forced clear (all slots, no blend)");
                return;
            }


            for (Method m : wm.getClass().getMethods()) {
                if (m.getName().equals("overrideWeather") && m.getParameterCount() == 5) {
                    m.invoke(wm, clear, clear, Long.valueOf(24000L * 10L), Float.valueOf(0.0f), Float.valueOf(0.0f));
                    m.invoke(wm, clear, clear, Long.valueOf(24000L * 10L), Float.valueOf(0.0f), Float.valueOf(0.0f));
                    Logger.info("[autotest] weather forced clear (double override)");
                    return;
                }
            }
            Logger.warn("[autotest] no weather override path on " + wm.getClass().getName());
        } catch (Throwable t) {
            Logger.warn("[autotest] weather override failed: " + t);
        }
    }





    private static long lastDayForce;
    private static void forceDay(World w) {
        try {
            long now = System.currentTimeMillis();
            if (now - lastDayForce < 5000) return;
            lastDayForce = now;
            w.getClass().getMethod("setWorldTime", long.class).invoke(w, Long.valueOf(6000L));
        } catch (Throwable t) {
            Logger.warn("[autotest] setWorldTime failed: " + t);
        }
    }
















    private static void relocatePlayerToSurface(World w, Object player) {
            try {
                    int px0 = (int) Math.floor(doubleOf(player, "x"));
                    int pz0 = (int) Math.floor(doubleOf(player, "z"));
                    int feetY = (int) Math.floor(doubleOf(player, "y"));
                    int surfaceY = groundY(w, px0, pz0, 120);
                    if (surfaceY <= feetY + 4) return;
                    int tx = px0, tz = pz0;
                    if (columnIsWet(w, px0, pz0, surfaceY)) {



                            boolean found = false;
                            outer:
                            for (int r = 4; r <= 96; r += (r <= 32 ? 4 : 8)) {
                                    int st = (r <= 32 ? 4 : 8);
                                    for (int dx = -r; dx <= r; dx += st) {
                                            for (int dz = -r; dz <= r; dz += st) {
                                                    if (Math.max(Math.abs(dx), Math.abs(dz)) != r) continue;
                                                    int sy = groundY(w, px0 + dx, pz0 + dz, 120);


                                                    if (sy > 8 && sy < 119 && !columnIsWet(w, px0 + dx, pz0 + dz, sy)) {
                                                            surfaceY = sy;
                                                            tx = px0 + dx;
                                                            tz = pz0 + dz;
                                                            found = true;
                                                            break outer;
                                                    }
                                            }
                                    }
                            }
                            if (!found) {






                                    int topWet = surfaceY;
                                    for (int y = surfaceY + 1; y <= 138; y++) {
                                            String bid = blockNamespaceId(w, px0, y, pz0);
                                            if (bid == null) break;
                                            if (bid.contains("water") || bid.contains("ice")) topWet = y; else break;
                                    }
                                    if (topWet > surfaceY) {
                                            int platformY = topWet + 1;
                                            java.lang.reflect.Method markUpdate = null;
                                            try {
                                                    markUpdate = w.getClass().getMethod("markBlockNeedsUpdate",
                                                                    int.class, int.class, int.class);
                                            } catch (Throwable ignored) {
                                            }
                                            for (int bx = px0 - 10; bx <= px0 + 10; bx++) {
                                                    for (int bz = pz0 - 10; bz <= pz0 + 10; bz++) {
                                                            try {
                                                                    w.setBlockTypeData(new TilePos(bx, platformY, bz), Blocks.GRASS, 0);
                                                                    if (markUpdate != null) markUpdate.invoke(w, bx, platformY, bz);
                                                                    for (int ay = 1; ay <= 10; ay++) {
                                                                            w.setBlockTypeData(new TilePos(bx, platformY + ay, bz), Blocks.AIR, 0);
                                                                            if (markUpdate != null) markUpdate.invoke(w, bx, platformY + ay, bz);
                                                                    }
                                                            } catch (Throwable ignored) {
                                                            }
                                                    }
                                            }
                                            surfaceY = platformY;
                                            tx = px0;
                                            tz = pz0;
                                            Logger.info("[autotest] ocean spawn - built dry 21x21 platform at y=" + platformY);
                                    } else {
                                            Logger.info("[autotest] no dry surface column near spawn - building on wet column");
                                    }
                            } else {
                                    Logger.info("[autotest] dry surface column found at " + tx + "/" + tz);
                            }
                    }
                    setEntityPos(player, tx + 0.5, (double) (surfaceY + 1), tz + 0.5);
                    for (String mf : new String[]{"xd", "yd", "zd"}) {
                            java.lang.reflect.Field f = findField(player.getClass(), mf);
                            if (f != null) try { f.setDouble(player, 0.0); } catch (Throwable ignored) {}
                    }
                    java.lang.reflect.Field fd = findField(player.getClass(), "fallDistance");
                    if (fd != null) try { fd.setFloat(player, 0.0f); } catch (Throwable ignored) {}
                    Logger.info("[autotest] player lifted out of cave: y=" + feetY
                                    + " -> surface y=" + (surfaceY + 1) + " at " + tx + "/" + tz);
            } catch (Throwable t) {
                    Logger.warn("[autotest] surface relocation failed: " + t);
            }
    }


    private static String blockNamespaceId(World w, int x, int y, int z) {
            try {
                    Object b = w.getBlockType(new TilePos(x, y, z));
                    if (b == null) return "minecraft:block/air";
                    Object nsid = b.getClass().getMethod("namespaceId").invoke(b);
                    return String.valueOf(nsid);
            } catch (Throwable t) {
                    return null;
            }
    }


    private static boolean columnIsWet(World w, int x, int z, int surfaceY) {
            for (int y = surfaceY; y <= surfaceY + 3; y++) {
                    try {
                            Object b = w.getBlockType(new TilePos(x, y, z));
                            if (b == null) continue;
                            Object nsid;
                            try {
                                    nsid = b.getClass().getMethod("namespaceId").invoke(b);
                            } catch (Throwable t) {
                                    nsid = null;
                            }
                            String id = String.valueOf(nsid);
                            if (id.contains("water") || id.contains("ice")) return true;
                    } catch (Throwable ignored) {
                    }
            }
            return false;
    }

    private static void buildEntityArena(World w, Object player) {


            relocatePlayerToSurface(w, player);
        try {
            double px = doubleOf(player, "x"), pz = doubleOf(player, "z");
            double py = doubleOf(player, "y");
            int ipx = (int) Math.floor(px), ipz = (int) Math.floor(pz);




            int standY = (int) Math.floor(py);
            for (int sx = ipx - 9; sx <= ipx + 9; sx += 2) {
                for (int sz = ipz; sz <= ipz + 18; sz += 2) {
                    standY = Math.max(standY, groundY(w, sx, sz, (int) Math.floor(py)));
                }
            }


            java.lang.reflect.Method markUpdate = null;
            try {
                markUpdate = w.getClass().getMethod("markBlockNeedsUpdate",
                        int.class, int.class, int.class);
            } catch (Throwable ignored) {
            }
            for (int bx = ipx - 10; bx <= ipx + 10; bx++) {
                for (int bz = ipz - 1; bz <= ipz + 18; bz++) {
                    w.setBlockTypeData(new TilePos(bx, standY, bz), Blocks.GRASS, 0);
                    if (markUpdate != null) markUpdate.invoke(w, bx, standY, bz);
                    for (int ay = 1; ay <= 8; ay++) {
                        w.setBlockTypeData(new TilePos(bx, standY + ay, bz), Blocks.AIR, 0);
                        if (markUpdate != null) markUpdate.invoke(w, bx, standY + ay, bz);
                    }
                }
            }








            int feetY = (int) Math.floor(py);
            if (standY > feetY) {
                setEntityPos(player, px + 0.5, (double) (standY + 1), pz + 0.5);
                try {
                    java.lang.reflect.Field fd = findField(player.getClass(), "fallDistance");
                    if (fd != null) fd.setFloat(player, 0.0f);
                } catch (Throwable ignored) {
                }
                Logger.info("[autotest] player lifted onto arena sheet: " + feetY + " -> " + (standY + 1));
            }
            arenaStandY = standY;
            arenaCenter = new double[]{ipx, ipz};
            Logger.info("[autotest] entity arena built EARLY at y=" + standY + " ("
                    + (ipx - 10) + ".." + (ipx + 10) + ", " + (ipz - 1) + ".." + (ipz + 18)
                    + "), player now at " + (int) doubleOf(player, "x") + "/"
                    + (int) doubleOf(player, "y") + "/" + (int) doubleOf(player, "z"));


            try {
                int[][] samples = {{ipx, standY, ipz + 11}, {ipx, standY + 1, ipz + 11},
                        {ipx, standY + 2, ipz + 11}, {ipx, standY + 3, ipz + 5},
                        {ipx + 8, standY + 2, ipz + 9}, {ipx, standY + 1, ipz + 1}};
                StringBuilder sb = new StringBuilder("[autotest] arena blocks:");
                for (int[] s : samples) {
                    Object b = w.getBlockType(new TilePos(s[0], s[1], s[2]));
                    String what;
                    if (b == null) what = "null";
                    else try {
                        Object nsid = b.getClass().getMethod("namespaceId").invoke(b);
                        what = String.valueOf(nsid);
                    } catch (Throwable t2) {
                        what = b.getClass().getSimpleName();
                    }
                    sb.append(" (").append(s[0]).append(",").append(s[1]).append(",").append(s[2])
                            .append(")=").append(what);
                }
                Logger.info(sb.toString());
            } catch (Throwable t) {
                Logger.warn("[autotest] arena block probe failed: " + t);
            }
        } catch (Throwable t) {
            Logger.warn("[autotest] entity arena build failed: " + t);
        }
    }

    private static void buildShowcaseWall(World w, Object player) {
        try {
            double pxv = doubleOf(player, "x"), pyv = doubleOf(player, "y"), pzv = doubleOf(player, "z");
            int px = (int) Math.floor(pxv), pz = (int) Math.floor(pzv);
            int gy = groundY(w, px, pz, (int) Math.floor(pyv));
            int i = 0;
            double sumx = 0, sumy = 0, sumz = 0;
            for (LegacyContentRegistry.PendingBlock p : LegacyContentRegistry.blocks()) {
                if (p.btaBlock == null || !(p.btaBlock instanceof Block)) continue;
                if (i >= 27) break;
                int col = i % 9, row = i / 9;
                int bx = px - 4 + col;
                int by = gy + 1 + (2 - row);
                int bz = pz - 4;
                try {
                    Block<?> b = (Block<?>) p.btaBlock;
                    TilePos tp = new TilePos(bx, by, bz);
                    w.setBlockTypeData(tp, b, 0);
                    try {
                        b.getLogic().onPlacedByWorld(w, tp);
                    } catch (Throwable ignored) {
                    }
                    sumx += bx + 0.5; sumy += by + 0.5; sumz += bz + 0.5;
                    i++;
                } catch (Throwable ignored) {
                }
            }
            Logger.info("[autotest] showcase wall built with " + i + " legacy block(s) at "
                    + (px - 4) + ".." + (px + 4) + "," + (gy + 1) + ".." + (gy + 3) + "," + (pz - 4));




            wallCenter = i > 0
                    ? new double[]{sumx / i, sumy / i, sumz / i}
                    : new double[]{px + 0.5, gy + 2, pz - 4 + 0.5};



            try {
                Field yr = player.getClass().getField("yRot");
                yr.setFloat(player, 180.0f);
                player.getClass().getField("yRotO").setFloat(player, 180.0f);
                player.getClass().getField("xRot").setFloat(player, 18.0f);
                player.getClass().getField("xRotO").setFloat(player, 18.0f);
            } catch (Throwable ignored) {
            }
        } catch (Throwable t) {
            Logger.warn("[autotest] showcase wall failed: " + t);
        }
    }




    private static double[] bbWallCenter;
    private static void buildBbShowcase(World w, Object player) {
        try {
            double pxv = doubleOf(player, "x"), pyv = doubleOf(player, "y"), pzv = doubleOf(player, "z");
            int px = (int) Math.floor(pxv), pz = (int) Math.floor(pzv);
            int gy = groundY(w, px, pz, (int) Math.floor(pyv));
            java.util.List<Object> bb = new java.util.ArrayList<Object>();
            try {
                Object[] list = (Object[]) Class.forName("net.minecraft.core.block.Blocks")
                                .getField("blocksList").get(null);
                for (Object b : list) {
                    if (b == null) continue;
                    String nsid;
                    try {
                        nsid = String.valueOf(b.getClass().getMethod("namespaceId").invoke(b));
                    } catch (Throwable t) {
                        nsid = "";
                    }
                    if (nsid.startsWith("bonusblocks:")) bb.add(b);
                }
            } catch (Throwable t) {
                Logger.warn("[autotest] bb showcase registry scan failed: " + t);
            }
            Logger.info("[autotest] bonusblocks engine blocks found: " + bb.size());
            int i = 0;
            double sumx = 0, sumy = 0, sumz = 0;
            int placedCnt = 0;
            for (Object ob : bb) {
                if (i >= 63) break;
                Block<?> b = (Block<?>) ob;
                String nsid;
                try {
                    nsid = String.valueOf(b.getClass().getMethod("namespaceId").invoke(b));
                } catch (Throwable t) { nsid = ""; }


                if (nsid.contains(".top")) continue;
                int col = i % 21, row = i / 21;
                int bx = px - 10 + col;
                int by = gy + 1 + (2 - row);
                int bz = pz - 8;
                try {
                    TilePos tp = new TilePos(bx, by, bz);
                    w.setBlockTypeData(tp, b, 0);
                    try { b.getLogic().onPlacedByWorld(w, tp); } catch (Throwable ignored) { }
                    sumx += bx + 0.5; sumy += by + 0.5; sumz += bz + 0.5;
                    placedCnt++;
                } catch (Throwable ignored) {
                }
                i++;
            }
            Logger.info("[autotest] bb showcase wall: " + placedCnt + " block(s) placed at z=" + (pz - 8));
            bbWallCenter = placedCnt > 0
                            ? new double[]{sumx / placedCnt, sumy / placedCnt, sumz / placedCnt}
                            : null;
        } catch (Throwable t) {
            Logger.warn("[autotest] bb showcase failed: " + t);
        }
    }



    private static void dumpCreativeDoorItems() {
        try {
            Class<?> menu = Class.forName("net.minecraft.core.player.inventory.menu.MenuInventoryCreative");
            Object contents = menu.getField("creativeContents").get(null);
            java.util.List<Object> arr = new java.util.ArrayList<Object>();
            if (contents instanceof Object[]) {
                for (Object o : (Object[]) contents) arr.add(o);
            } else if (contents instanceof Iterable) {
                for (Object o : (Iterable<?>) contents) arr.add(o);
            }
            int n = 0;
            StringBuilder sb = new StringBuilder("[autotest] creative door entries: ");
            for (Object st : arr) {
                if (st == null) continue;
                try {
                    Object item = st.getClass().getMethod("getItem").invoke(st);
                    String nsid = String.valueOf(item.getClass().getMethod("namespaceId").invoke(item));
                    if (nsid.toLowerCase().contains("door")) {
                        sb.append(nsid).append(" | ");
                        n++;
                    }
                } catch (Throwable ignored) {
                }
            }
            Logger.info(sb + " (total " + n + ", creative size " + arr.size() + ")");
        } catch (Throwable t) {
            Logger.warn("[autotest] creative door dump failed: " + t);
        }
    }

    private static boolean isMachine(String slug) {
        String n = slug == null ? "" : slug;
        return n.contains("machine") || n.contains("macerator") || n.contains("generator")
                || n.contains("furnace") || n.contains("extractor") || n.contains("recycler")
                || n.contains("electro") || n.contains("compressor") || n.contains("canning")
                || n.contains("quarry") || n.contains("pump") || n.contains("engine")
                || n.contains("refinery") || n.contains("tank") || n.contains("workbench_")
                || n.contains("bench") || n.contains("sawmill") || n.contains("turbine")
                || n.contains("assembly") || n.contains("builder") || n.contains("architect")


                || n.contains("harvester") || n.contains("planter") || n.contains("conveyor")
                || n.contains("fertilizer");
    }



    private static boolean openMachineGuiAt(Object world, Object player, int x, int y, int z) {
        World w = (World) world;
        TilePos pos = new TilePos(x, y, z);
        try {
            Block<?> b = w.getBlockType(pos);
            if (b != null && b.id() != 0) {
                boolean opened = b.onInteracted(w, pos,
                        (net.minecraft.core.entity.player.Player) player, Side.EAST, 0.5, 0.5);
                Object screen = mcField("currentScreen");
                Logger.info("[autotest] GUI open " + b.namespaceId() + " at " + pos + " -> " + opened
                        + (screen != null ? " (screen=" + screen.getClass().getName() + ")" : ""));
                return screen != null;
            }
        } catch (Throwable t) {
            Logger.warn("[autotest] interact failed at " + pos + ": " + t);
        }
        return false;
    }



    private static boolean openPlacedMachineGui(Object world, Object player) {
        World w = (World) world;
        if (!placedPositions.isEmpty()) {
            int[] p0 = placedPositions.get(0);
            TilePos pos = new TilePos(p0[0], p0[1], p0[2]);
            try {
                Block<?> b = w.getBlockType(pos);
                if (b != null && b.id() != 0) {

                    try {
                        Object shim = p0.length > 3 ? p0 : p0;
                        java.lang.reflect.Method gg = null;
                        for (Class<?> k = b.getLogic().getClass(); k != null && gg == null; k = k.getSuperclass()) {
                            try {
                                gg = k.getDeclaredMethod("getGui", net.minecraft.core.world.World.class,
                                        int.class, int.class, int.class,
                                        net.minecraft.core.entity.player.Player.class);
                            } catch (NoSuchMethodException ignored) {
                            }
                        }
                        if (gg != null) {
                            gg.setAccessible(true);
                            Object gui = gg.invoke(b.getLogic(), w, pos.x, pos.y, pos.z,
                                    (net.minecraft.core.entity.player.Player) player);
                            Logger.info("[autotest] direct getGui -> "
                                    + (gui == null ? "NULL" : gui.getClass().getName()));
                        } else {
                            Logger.info("[autotest] no getGui method on " + b.getLogic().getClass().getName());
                        }
                    } catch (Throwable t) {
                        Logger.warn("[autotest] direct getGui failed: " + t);
                    }
                    boolean opened = b.onInteracted(w, pos,
                            (net.minecraft.core.entity.player.Player) player, Side.EAST, 0.5, 0.5);
                    Object screen = mcField("currentScreen");
                    Logger.info("[autotest] GUI open " + b.namespaceId() + " at " + pos + " -> " + opened
                            + (screen != null ? " (screen=" + screen.getClass().getName() + ")" : ""));
                    return screen != null;
                }
            } catch (Throwable t) {
                Logger.warn("[autotest] interact failed at " + pos + ": " + t);
            }
        }
        return openFirstMachineGui(world, player);
    }

    private static boolean openFirstMachineGui(Object world, Object player) {
        World w = (World) world;
        double pxv = doubleOf(player, "x"), pyv = doubleOf(player, "y"), pzv = doubleOf(player, "z");
        int px = (int) Math.floor(pxv), pz = (int) Math.floor(pzv);
        boolean any = false;
        for (int dx = -6; dx <= 8; dx++) {
            for (int dy = -2; dy <= 3; dy++) {
                for (int dz = -4; dz <= 4; dz++) {
                    TilePos pos = new TilePos(px + dx, (int) Math.floor(pyv) + dy, pz + dz);
                    try {
                        Block<?> b = w.getBlockType(pos);
                        if (b == null || b.id() == 0) continue;
                        String sn = String.valueOf(b.namespaceId());
                        if (!isMachine(sn)) continue;
                        any = true;
                        boolean opened = b.onInteracted(w, pos,
                                (net.minecraft.core.entity.player.Player) player, Side.EAST, 0.5, 0.5);
                        Object screen = mcField("currentScreen");
                        Logger.info("[autotest] GUI open " + sn + " at " + pos + " -> " + opened
                                + (screen != null ? " (screen=" + screen.getClass().getName() + ")" : ""));
                        if (screen != null) return true;
                    } catch (Throwable t) {
                        Logger.warn("[autotest] interact failed at " + pos + ": " + t);
                    }
                }
            }
        }
        if (!any) Logger.warn("[autotest] no machine block found to open");
        return false;
    }

    private static double doubleOf(Object o, String field) {
        try {
            Field f = o.getClass().getField(field);
            return f.getDouble(o);
        } catch (Throwable t) {
            return 0.0;
        }
    }

    private static int groundY(World w, int x, int z, int around) {
        for (int y = around + 8; y > 4; y--) {
            try {
                Block<?> b = w.getBlockType(new TilePos(x, y, z));
                if (b != null && b.id() != 0 && b.isSolidRender()) return y;
            } catch (Throwable ignored) {
            }
        }
        return around > 4 ? around : 64;
    }














    private static boolean centerIsLit() {
        try {
            Class<?> gl = Class.forName("org.lwjgl.opengl.GL11");
            java.nio.ByteBuffer buf = java.nio.ByteBuffer.allocateDirect(4);
            Object win = mcField("gameWindow");
            int w = 854, h = 480;
            try {
                w = ((Integer) win.getClass().getMethod("getWidthPixels").invoke(win)).intValue();
                h = ((Integer) win.getClass().getMethod("getHeightPixels").invoke(win)).intValue();
            } catch (Throwable ignored) {
            }

            int lit = 0;
            int varied = 0;
            for (int[] xy : new int[][]{{w / 2, h / 2}, {w / 3, h / 2}, {2 * w / 3, h / 2},
                    {w / 2, 2 * h / 5}, {w / 2, 3 * h / 5}}) {
                buf.clear();
                gl.getMethod("glReadPixels", int.class, int.class, int.class, int.class, int.class,
                        java.nio.Buffer.class).invoke(null, xy[0], xy[1], 1, 1, 0x1907  , 0x1401  , buf);
                int r = buf.get(0) & 255, g = buf.get(1) & 255, b = buf.get(2) & 255;
                if (r + g + b > 45) lit++;


                if (r < 235 || g < 235 || b < 235) varied++;
            }
            if (litPolls % 50 == 0) {
                Logger.info("[autotest] entity view lit samples: " + lit + "/5, varied " + varied
                                + "/5 (poll " + litPolls + ")");
            }
            return lit >= 4 && varied >= 3;
        } catch (Throwable t) {
            Logger.warn("[autotest] centerIsLit failed: " + t + " - assuming lit");
            return true;
        }
    }


    private static void runFunctionalChecks(World w, Object player) {
        StringBuilder rep = new StringBuilder("\n[autotest] ===== functional checks =====\n");

        int hooksOk = 0, hooksTotal = 0;
        for (Object mod : com.legacybridge.BridgeRuntime.REGISTERED_MODS) {
            if (mod == null) continue;
            for (java.lang.reflect.Field f : mod.getClass().getDeclaredFields()) {
                if (!java.lang.reflect.Modifier.isStatic(f.getModifiers())) continue;
                if (!f.getName().equals("player")) continue;
                hooksTotal++;
                try {
                    f.setAccessible(true);
                    Object v = f.get(null);
                    rep.append("  tickhook ").append(mod.getClass().getSimpleName())
                            .append(".player = ").append(v == null ? "NULL (BUG)" : v.getClass().getSimpleName()).append('\n');
                    if (v != null) hooksOk++;
                } catch (Throwable ignored) {
                }
            }
        }
                Logger.info("[autotest] tick hooks: " + hooksOk + "/" + hooksTotal + " player fields set");
        rep.append("  tickhooks ").append(hooksOk).append('/').append(hooksTotal).append(" ok\n");



        try {
            Object cm = Class.forName("net.minecraft.src.CraftingManager")
                    .getMethod("getInstance").invoke(null);
            java.util.List<?> recipes = (java.util.List<?>) cm.getClass()
                    .getMethod("getRecipeList").invoke(cm);
            int n = recipes == null ? 0 : recipes.size();
            int shaped = 0, shapeless = 0;
            if (recipes != null) {
                for (Object r : recipes) {
                    if (r instanceof net.minecraft.src.ShapedRecipes) shaped++;
                    else if (r instanceof net.minecraft.src.ShapelessRecipes) shapeless++;
                }
            }
            Logger.info("[autotest] TMI recipe view: " + n + " recipes (" + shaped + " shaped, " + shapeless + " shapeless)");
            rep.append("  tmi-recipes ").append(n).append(" (").append(shaped).append(" shaped, ")
                    .append(shapeless).append(" shapeless)\n");
        } catch (Throwable t) {
            Logger.warn("[autotest] TMI recipe view failed: " + t);
            rep.append("  tmi-recipes FAILED: ").append(t).append('\n');
        }


        try {
            Class<?> blocksCls = Class.forName("net.minecraft.core.block.Blocks");
            Object stone = blocksCls.getField("STONE").get(null);
            Object log = blocksCls.getField("LOG_OAK").get(null);
            java.util.List<Object> probed = new ArrayList<Object>();
            for (com.legacybridge.LegacyContentRegistry.PendingItem p : com.legacybridge.LegacyContentRegistry.items()) {
                if (p.btaItem == null || p.shimItem == null) continue;
                String n = p.shimItem.getClass().getName().toLowerCase();
                if (n.contains("tool") || n.contains("drill") || n.contains("paxel") || n.contains("pickaxe") || n.contains("axe")) {
                    probed.add(p.btaItem);
                }
                if (probed.size() >= 4) break;
            }
            for (Object item : probed) {
                Object stack = Class.forName("net.minecraft.core.item.ItemStack")
                        .getConstructor(Class.forName("net.minecraft.core.item.Item"), int.class)
                        .newInstance(item, 1);
                float vsStone = (Float) stack.getClass().getMethod("getStrVsBlock",
                        Class.forName("net.minecraft.core.block.Block")).invoke(stack, stone);
                float vsLog = (Float) stack.getClass().getMethod("getStrVsBlock",
                        Class.forName("net.minecraft.core.block.Block")).invoke(stack, log);
                rep.append("  tool ").append(item.getClass().getSimpleName())
                        .append(" strVsStone=").append(vsStone).append(" strVsLog=").append(vsLog).append('\n');
                Logger.info("[autotest] tool speed " + item.getClass().getSimpleName()
                        + ": stone=" + vsStone + " log=" + vsLog);
            }
        } catch (Throwable t) {
            rep.append("  tool check failed: ").append(t).append('\n');
            Logger.warn("[autotest] tool check failed: " + t);
        }


        try {
            Class<?> armorIface = Class.forName("net.minecraft.core.item.IArmorItem");
            Class<?> stackCls = Class.forName("net.minecraft.core.item.ItemStack");
            Class<?> shapeIface = Class.forName("net.minecraft.core.enums.IArmorShape");
            int checked = 0;
            for (com.legacybridge.LegacyContentRegistry.PendingItem p : com.legacybridge.LegacyContentRegistry.items()) {
                if (p.btaItem == null || !armorIface.isInstance(p.btaItem)) continue;
                if (checked++ >= 3) break;
                Object stack = stackCls.getConstructor(Class.forName("net.minecraft.core.item.Item"), int.class)
                        .newInstance(p.btaItem, 1);
                Object shape = armorIface.getMethod("getArmorShape").invoke(p.btaItem);
                boolean fits = (Boolean) player.getClass().getMethod("canItemGoInArmorSlot",
                        shapeIface, Class.forName("net.minecraft.core.item.IItemConvertible"))
                        .invoke(player, shape, p.btaItem);


                int protPts = (Integer) armorIface.getMethod("armorPieceProtection").invoke(p.btaItem);
                float protPct = (Float) armorIface.getMethod("getArmorPieceProtectionPercentage").invoke(p.btaItem);
                Object material = armorIface.getMethod("getArmorMaterial").invoke(p.btaItem);
                rep.append("  armor ").append(p.btaItem.getClass().getSimpleName())
                        .append(" shape=").append(shape).append(" fitsSlot=").append(fits)
                        .append(" protPts=").append(protPts).append(" (" + (protPct * 100f) + "%)")
                        .append(" material=").append(material).append('\n');
                Logger.info("[autotest] armor " + p.btaItem.getClass().getSimpleName()
                        + " fits=" + fits + " shape=" + shape + " prot=" + protPts + "pts/" + (protPct * 100f) + "%");
            }
        } catch (Throwable t) {
            rep.append("  armor check failed: ").append(t).append('\n');
            Logger.warn("[autotest] armor check failed: " + t);
        }


        if (!placedPositions.isEmpty()) {
            int[] p = placedPositions.get(0);
            try {
                java.lang.reflect.Method pb = player.getClass().getMethod("pickBlock", int.class, int.class, int.class, boolean.class);
                pb.setAccessible(true);
                pb.invoke(player, p[0], p[1], p[2], Boolean.TRUE);
                rep.append("  pickBlock OK at ").append(p[0]).append('/').append(p[1]).append('/').append(p[2]).append('\n');
                Logger.info("[autotest] pickBlock OK");
            } catch (Throwable t) {
                Throwable c = t.getCause() != null ? t.getCause() : t;
                rep.append("  pickBlock THREW: ").append(c).append('\n');
                Logger.warn("[autotest] pickBlock failed: " + c);
            }
        }


        try {
            Class<?> causeCls = Class.forName("net.minecraft.core.enums.EnumDropCause");
            Object proper = java.lang.Enum.valueOf((Class<? extends Enum>) causeCls.asSubclass(Enum.class), "PROPER_TOOL");
            Object pick = java.lang.Enum.valueOf((Class<? extends Enum>) causeCls.asSubclass(Enum.class), "PICK_BLOCK");
            int i = 0;
            for (int[] p : placedPositions) {
                if (i++ >= 6) break;
                Object block = w.getBlockType(new TilePos(p[0], p[1], p[2]));
                if (block == null) continue;
                StringBuilder line = new StringBuilder("  drops ").append(block.getClass().getSimpleName());
                for (Object cause : new Object[]{proper, pick}) {




                    Object res = null;
                    Throwable err = null;
                    try {
                        java.lang.reflect.Method gbrI = block.getClass().getMethod("getBreakResult",
                                        Class.forName("net.minecraft.core.world.World"), causeCls,
                                        int.class, int.class, int.class, int.class,
                                        Class.forName("net.minecraft.core.block.entity.TileEntity"));
                        gbrI.setAccessible(true);
                        res = gbrI.invoke(block, w, cause, p[0], p[1], p[2], 0, null);
                    } catch (Throwable t) {
                        err = t.getCause() != null ? t.getCause() : t;
                    }
                    try {
                        java.lang.reflect.Method gbrT = block.getClass().getMethod("getBreakResult",
                                        Class.forName("net.minecraft.core.world.World"), causeCls,
                                        Class.forName("net.minecraft.core.world.pos.TilePosc"), int.class,
                                        Class.forName("net.minecraft.core.block.entity.TileEntity"));
                        gbrT.setAccessible(true);
                        Object resT = gbrT.invoke(block, w, cause,
                                        Class.forName("net.minecraft.core.world.pos.TilePos")
                                                .getConstructor(int.class, int.class, int.class)
                                                .newInstance(p[0], p[1], p[2]), 0, null);
                        if (res == null || (res instanceof Object[] && ((Object[]) res).length == 0)) {
                            res = resT;
                        } else if (resT != null && !java.util.Arrays.equals((Object[]) res, (Object[]) resT)) {
                            line.append(' ').append(cause).append("DIVERGE(i-vs-pos)");
                        }
                    } catch (Throwable t) {
                        err = err != null ? err : (t.getCause() != null ? t.getCause() : t);
                    }
                    if (err != null && res == null) {
                        line.append(' ').append(cause).append("=THREW:").append(err);
                        continue;
                    }
                    int n = res == null ? -1 : ((Object[]) res).length;
                    line.append(' ').append(cause).append("=");
                    if (n <= 0) {
                        line.append(n < 0 ? "null" : "empty");
                    } else {
                        Object s0 = ((Object[]) res)[0];
                        line.append(s0 == null ? "?" : s0.getClass().getMethod("getItem").invoke(s0).toString());
                    }
                }
                rep.append(line).append('\n');
                Logger.info("[autotest] " + line);
            }
        } catch (Throwable t) {
            rep.append("  drop catalog failed: ").append(t).append('\n');
            Logger.warn("[autotest] drop catalog failed: " + t);
        }


        try {
            Object doorBlock = null;
            for (com.legacybridge.LegacyContentRegistry.PendingBlock p : com.legacybridge.LegacyContentRegistry.blocks()) {
                if (p.btaBlock == null) continue;
                String n = p.shimBlock.getClass().getSimpleName().toLowerCase();
                if (n.contains("door")) { doorBlock = p.btaBlock; break; }
            }
            if (doorBlock != null) {
                int dx = (int) doubleOf(player, "x") + 3, dz = (int) doubleOf(player, "z") + 3;
                int dy = (int) doubleOf(player, "y") + 4;
                w.setBlockTypeData(new TilePos(dx, dy, dz), (Block<?>) doorBlock, 0);
                w.setBlockTypeData(new TilePos(dx, dy + 1, dz), (Block<?>) doorBlock, 8);
                Object lower = w.getBlockType(new TilePos(dx, dy, dz));
                Object upper = w.getBlockType(new TilePos(dx, dy + 1, dz));
                rep.append("  door place lower=").append(lower).append(" upper=").append(upper).append('\n');
                Logger.info("[autotest] door place: lower=" + lower + " upper=" + upper);
            } else {
                rep.append("  door place: no legacy door block in registry\n");
            }
        } catch (Throwable t) {
            rep.append("  door place failed: ").append(t).append('\n');
            Logger.warn("[autotest] door place failed: " + t);
        }


        try {
            java.util.List<String[]> recipes = com.legacybridge.LegacyRecipeBridge.registeredRecipeLog();
            rep.append("  recipes bridged: ").append(recipes.size()).append('\n');
            int bad = 0;
            for (String[] r : recipes) {

                if (r[1] == null) continue;
                if (r[1].contains("null")) bad++;
            }
            rep.append("  recipes with null ingredients: ").append(bad).append('\n');
            Logger.info("[autotest] recipe audit: " + recipes.size() + " bridged, " + bad + " with null ingredients");
        } catch (Throwable t) {
            rep.append("  recipe audit failed: ").append(t).append('\n');
        }




        try {
            Object controller = null;
            for (java.lang.reflect.Field f : mc.getClass().getDeclaredFields()) {
                if (!f.getType().getName().endsWith("PlayerController")) continue;
                f.setAccessible(true);
                controller = f.get(mc);
                break;
            }
            if (controller == null) {
                for (java.lang.reflect.Method g : mc.getClass().getMethods()) {
                    if (g.getReturnType().getName().endsWith("PlayerController") && g.getParameterCount() == 0) {
                        controller = g.invoke(mc);
                        break;
                    }
                }
            }
            Class<?> stackCls = Class.forName("net.minecraft.core.item.ItemStack");
            Class<?> itemCls = Class.forName("net.minecraft.core.item.Item");
            Class<?> tilePosc = Class.forName("net.minecraft.core.world.pos.TilePosc");
            Class<?> sideCls = Class.forName("net.minecraft.core.util.helper.Side");
            java.lang.reflect.Method useAir = controller.getClass().getMethod("useItemStackOnNothing",
                    Class.forName("net.minecraft.core.entity.player.Player"),
                    Class.forName("net.minecraft.core.world.World"), stackCls);
            java.lang.reflect.Method useTile = controller.getClass().getMethod("useOrPlaceItemStackOnTile",
                    Class.forName("net.minecraft.core.entity.player.Player"),
                    Class.forName("net.minecraft.core.world.World"), stackCls, tilePosc, sideCls, double.class, double.class);

            java.util.List<Object> useItems = new ArrayList<Object>();
            String[] prefs = {"dynamite", "tnt", "food", "pork", "bread", "apple", "bucket", "bow", "wrench", "cell", "battery"};
            for (String pref : prefs) {
                for (com.legacybridge.LegacyContentRegistry.PendingItem p : com.legacybridge.LegacyContentRegistry.items()) {
                    if (p.btaItem == null || p.shimItem == null) continue;
                    String n = p.shimItem.getClass().getSimpleName().toLowerCase();
                    if (n.contains(pref) && !useItems.contains(p.btaItem)) {
                        useItems.add(p.btaItem);
                        break;
                    }
                }
            }
            if (useItems.isEmpty()) {
                for (com.legacybridge.LegacyContentRegistry.PendingItem p : com.legacybridge.LegacyContentRegistry.items()) {
                    if (p.btaItem == null || p.shimItem == null) continue;
                    if (useItems.size() >= 3) break;
                    useItems.add(p.btaItem);
                }
            }
            int useOk = 0, useCrash = 0;
            for (Object item : useItems) {
                Object stack = stackCls.getConstructor(itemCls, int.class).newInstance(item, 2);
                String simple = item.getClass().getSimpleName();
                try {
                    Object out = useAir.invoke(controller, player, w, stack);
                    rep.append("  use-air ").append(simple).append(" -> ").append(out).append('\n');
                    Logger.info("[autotest] use-air " + simple + " -> " + out);
                    useOk++;
                } catch (Throwable t) {
                    Throwable c = t.getCause() != null ? t.getCause() : t;
                    StringBuilder tr = new StringBuilder(String.valueOf(c));
                    StackTraceElement[] st = c.getStackTrace();
                    for (int i = 0; i < Math.min(8, st.length); i++) tr.append("\n      at ").append(st[i]);
                    rep.append("  use-air ").append(simple).append(" CRASHED: ").append(tr).append('\n');
                    Logger.error("[autotest] use-air " + simple + " CRASHED: " + tr, null);
                    useCrash++;
                }

                if (!placedPositions.isEmpty()) {
                    int[] ppos = placedPositions.get(0);
                    try {
                        Object pos = Class.forName("net.minecraft.core.world.pos.TilePos")
                                .getConstructor(int.class, int.class, int.class)
                                .newInstance(ppos[0], ppos[1], ppos[2]);
                        Object out2 = useTile.invoke(controller, player, w, stack, pos,
                                sideCls.getField("TOP").get(null), 0.5, 0.5);
                        rep.append("  use-tile ").append(simple).append(" -> ").append(out2).append('\n');
                        Logger.info("[autotest] use-tile " + simple + " -> " + out2);
                        useOk++;
                    } catch (Throwable t) {
                        Throwable c = t.getCause() != null ? t.getCause() : t;
                        StringBuilder tr = new StringBuilder(String.valueOf(c));
                        StackTraceElement[] st = c.getStackTrace();
                        for (int i = 0; i < Math.min(8, st.length); i++) tr.append("\n      at ").append(st[i]);
                        rep.append("  use-tile ").append(simple).append(" CRASHED: ").append(tr).append('\n');
                        Logger.error("[autotest] use-tile " + simple + " CRASHED: " + tr, null);
                        useCrash++;
                    }
                }
            }
            rep.append("  item-use: ").append(useOk).append(" ok, ").append(useCrash).append(" crashed\n");
            Logger.info("[autotest] item-use: " + useOk + " ok, " + useCrash + " crashed");
        } catch (Throwable t) {
            rep.append("  item-use harness failed: ").append(t).append('\n');
            Logger.warn("[autotest] item-use harness failed: " + t);
        }



        try {
            Object toolItem = null;
            for (com.legacybridge.LegacyContentRegistry.PendingItem p : com.legacybridge.LegacyContentRegistry.items()) {
                if (p.btaItem == null || p.shimItem == null) continue;
                String n = p.shimItem.getClass().getSimpleName().toLowerCase();



                boolean electric = n.contains("electric");
                if (!electric && (n.contains("paxel") || n.contains("pickaxe"))) { toolItem = p.btaItem; break; }
                if (toolItem == null && !electric && n.contains("drill")) toolItem = p.btaItem;
            }
            if (toolItem != null && !placedPositions.isEmpty()) {
                Class<?> stackCls = Class.forName("net.minecraft.core.item.ItemStack");
                Class<?> itemCls = Class.forName("net.minecraft.core.item.Item");
                Object stack = stackCls.getConstructor(itemCls, int.class).newInstance(toolItem, 1);
                int before = (Integer) stackCls.getMethod("getMetadata").invoke(stack);
                int maxDmg = (Integer) stackCls.getMethod("getMaxDamage").invoke(stack);


                Object block = w.getBlockType(new TilePos(placedPositions.get(0)[0],
                        placedPositions.get(0)[1], placedPositions.get(0)[2]));
                if (block == null) {
                    Class<?> blocksCls = Class.forName("net.minecraft.core.block.Blocks");
                    block = blocksCls.getField("STONE").get(null);
                }
                Object side = Class.forName("net.minecraft.core.util.helper.Side").getField("TOP").get(null);
                stackCls.getMethod("onBlockDestroyed",
                        Class.forName("net.minecraft.core.world.World"),
                        Class.forName("net.minecraft.core.entity.player.Player"),
                        Class.forName("net.minecraft.core.block.Block"),
                        Class.forName("net.minecraft.core.world.pos.TilePosc"),
                        Class.forName("net.minecraft.core.util.helper.Side"))
                        .invoke(stack, w, player, block,
                                new TilePos(placedPositions.get(0)[0], placedPositions.get(0)[1], placedPositions.get(0)[2]),
                                side);
                int after = (Integer) stackCls.getMethod("getMetadata").invoke(stack);
                rep.append("  durability ").append(toolItem.getClass().getSimpleName())
                        .append(" max=").append(maxDmg).append(" before=").append(before)
                        .append(" after=").append(after).append(before != after ? " (OK)" : " (NO DAMAGE - BUG)").append('\n');
                Logger.info("[autotest] durability: " + toolItem.getClass().getSimpleName()
                        + " before=" + before + " after=" + after + " (max " + maxDmg + ")");
            } else {
                rep.append("  durability: no tool/block to test\n");
            }
        } catch (Throwable t) {
            rep.append("  durability check failed: ").append(t).append('\n');
            Logger.warn("[autotest] durability check failed: " + t);
        }

        Logger.info(rep.toString());
        try {
            java.io.PrintWriter pw = new java.io.PrintWriter(new java.io.FileWriter(
                    new File("legacybridge", "functional-report.txt")));
            pw.println(rep);
            pw.close();
        } catch (Throwable ignored) {
        }
    }





    private static void ic2SimChecks(World w, Object player) {
        StringBuilder rep = new StringBuilder("\n[autotest] ===== ic2sim checks =====\n");
        boolean simPresent;
        try {
            Class.forName("mod_LBIC2Sim");
            simPresent = true;
        } catch (Throwable t) {
            simPresent = false;
        }
        rep.append("  sim-present ").append(simPresent).append('\n');


        try {
            java.lang.reflect.Method m = World.class.getMethod("getBlockDensity",
                    Class.forName("net.minecraft.src.Vec3D"),
                    Class.forName("org.joml.primitives.AABBd"));
            Object vec = Class.forName("net.minecraft.src.Vec3D")
                    .getConstructor(double.class, double.class, double.class)
                    .newInstance(0.5, 0.5, 0.5);
            Object box = Class.forName("org.joml.primitives.AABBd")
                    .getConstructor(double.class, double.class, double.class,
                            double.class, double.class, double.class)
                    .newInstance(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
            Float density = (Float) m.invoke(w, vec, box);
            rep.append("  getBlockDensity open-air=").append(density).append('\n');
            Logger.info("[autotest] getBlockDensity(Vec3D,AABBd) -> " + density
                    + " (user crash was NoSuchMethodError here)");
        } catch (NoSuchMethodException missing) {
            rep.append("  getBlockDensity MISSING: ").append(missing).append('\n');
            Logger.error("[autotest] getBlockDensity(Vec3D,AABBd) MISSING - bug 14 still open", null);
        } catch (Throwable t) {
            rep.append("  getBlockDensity failed: ").append(t).append('\n');
        }


        try {
            int n = 0;
            for (String[] r : com.legacybridge.LegacyRecipeBridge.registeredRecipeLog()) {
                String out = r[0] == null ? "?" : r[0];
                if (out.contains("x9") || out.toLowerCase().contains("ingot")
                                || out.toLowerCase().contains("dye")) {
                    rep.append("  recipe out=").append(out).append(" in=").append(r[1]).append('\n');
                    n++;
                }
            }
            rep.append("  recipe-audit-lines ").append(n).append('\n');


            Object copper = com.legacybridge.LegacyIdMap.itemById("lbic2sim", 5001);
            Object uranium = com.legacybridge.LegacyIdMap.itemById("lbic2sim", 5004);
            String cNs = copper == null ? "null" : LegacyContentRegistry.namespaceIdOf(copper, "?");
            String uNs = uranium == null ? "null" : LegacyContentRegistry.namespaceIdOf(uranium, "?");
            boolean distinct = copper != null && uranium != null && copper != uranium;
            rep.append("  ingot-5001 ").append(cNs).append('\n');
            rep.append("  ingot-5004 ").append(uNs).append('\n');
            rep.append("  ingots-distinct ").append(distinct).append(distinct ? " OK" : " (BUG: same item!)")
                            .append('\n');
            Logger.info("[autotest] ingot resolution distinct=" + distinct + " (" + cNs + " vs " + uNs + ")");
        } catch (Throwable t) {
            rep.append("  recipe audit failed: ").append(t).append('\n');
        }


        try {
            Object dye = com.legacybridge.VanillaItems.resolve(351);
            String dyeCls = dye == null ? "NULL" : dye.getClass().getName();
            boolean isDye = dye != null && dyeCls.contains("ItemDye");
            rep.append("  vanilla-dye-351 ").append(dyeCls).append(isDye ? " OK" : " (BUG: not the dye item!)")
                            .append('\n');
            Logger.info("[autotest] vanilla dye 351 resolves to " + dyeCls);
        } catch (Throwable t) {
            rep.append("  dye resolve failed: ").append(t).append('\n');
        }


        try {
            Object drill = com.legacybridge.LegacyIdMap.itemById("lbic2sim", 5006);
            if (drill != null) {
                Object stone = Class.forName("net.minecraft.core.block.Blocks").getField("STONE").get(null);
                Object stack = Class.forName("net.minecraft.core.item.ItemStack")
                                .getConstructor(Class.forName("net.minecraft.core.item.Item"), int.class)
                                .newInstance(drill, 1);
                Float speed = (Float) stack.getClass()
                                .getMethod("getStrVsBlock", Class.forName("net.minecraft.core.block.Block"))
                                .invoke(stack, stone);
                boolean fast = speed != null && speed >= 10.0F;
                rep.append("  drill-strVsStone ").append(speed).append(fast ? " OK" : " (BUG: hand speed!)")
                                .append('\n');
                Logger.info("[autotest] sim drill strVsStone=" + speed + " (expect 12.0)");
            }
        } catch (Throwable t) {
            rep.append("  drill speed check failed: ").append(t).append('\n');
        }


        try {
            Object nukeBlock = com.legacybridge.LegacyIdMap.blockHandleById("lbic2sim", 205);
            if (nukeBlock instanceof net.minecraft.src.Block) {
                net.minecraft.src.Block nuke = (net.minecraft.src.Block) nukeBlock;

                int px = (int) Math.floor(doubleOf(player, "x"));
                int py = (int) Math.floor(doubleOf(player, "y"));
                int pz = (int) Math.floor(doubleOf(player, "z"));
                int nx = px + 2, ny = py + 1, nz = pz + 3;
                w.setBlockType(new TilePos(nx, ny, nz), (Block<?>) nuke.block);

                Object striker = Class.forName("net.minecraft.core.item.Items")
                                .getField("TOOL_FIRESTRIKER_IRON").get(null);
                Object strikerStack = Class.forName("net.minecraft.core.item.ItemStack")
                                .getConstructor(Class.forName("net.minecraft.core.item.IItemConvertible"), int.class)
                                .newInstance(striker, 1);
                Object inv = player.getClass().getField("inventory").get(player);
                inv.getClass().getMethod("setItem", int.class,
                                Class.forName("net.minecraft.core.item.ItemStack"))
                                .invoke(inv, Integer.valueOf(0), strikerStack);

                Object held = com.legacybridge.bridge.LegacyEngineBridge.getCurrentEquippedItemView(
                                (net.minecraft.core.entity.player.Player) player);
                boolean instanceOfFlint = false;
                try {
                    Class<?> flintCls = Class.forName("net.minecraft.src.ItemFlintAndSteel");
                    instanceOfFlint = held instanceof net.minecraft.src.ItemStack
                                    && flintCls.isInstance(((net.minecraft.src.ItemStack) held).getItem());
                } catch (ClassNotFoundException noGen) {
                    rep.append("  ItemFlintAndSteel shim class MISSING: ").append(noGen).append('\n');
                }
                rep.append("  flint-instanceof ").append(instanceOfFlint)
                                .append(instanceOfFlint ? " OK" : " (BUG: nuke cannot ignite!)").append('\n');
                boolean activated = false;
                try {
                    activated = nuke.blockActivated(w, nx, ny, nz,
                                    (net.minecraft.core.entity.player.Player) player);
                } catch (Throwable t) {
                    rep.append("  nuke activation threw: ").append(t).append('\n');
                }
                rep.append("  nuke-activated ").append(activated).append('\n');
                Logger.info("[autotest] nuke ignition: instanceof=" + instanceOfFlint
                                + " activated=" + activated);

                try {
                    inv.getClass().getMethod("setItem", int.class,
                                    Class.forName("net.minecraft.core.item.ItemStack"))
                                    .invoke(inv, Integer.valueOf(0), (Object) null);
                } catch (Throwable ignored) {
                }
            } else {
                rep.append("  nuke-block NULL (registration failed?)\n");
            }
        } catch (Throwable t) {
            rep.append("  nuke check failed: ").append(t).append('\n');
        }


        try {

            try {
                Object t0 = Class.forName("mod_LBIC2Sim").getField("tickCount").get(null);
                rep.append("  sim-tickCount-at-check ").append(t0)
                                .append(((Number) t0).intValue() > 0 ? " OK" : " (BUG: hook not dispatched!)")
                                .append('\n');
            } catch (Throwable t) {
                rep.append("  tickCount read failed: ").append(t).append('\n');
            }
            Object jetpack = com.legacybridge.LegacyIdMap.itemById("lbic2sim", 5007);
            if (jetpack != null) {
                Object stack = Class.forName("net.minecraft.core.item.ItemStack")
                                .getConstructor(Class.forName("net.minecraft.core.item.Item"), int.class)
                                .newInstance(jetpack, 1);
                Object inv = player.getClass().getField("inventory").get(player);

                try {
                    java.lang.reflect.Method setArmor = null;
                    for (java.lang.reflect.Method m : inv.getClass().getMethods()) {
                        if (m.getName().contains("setArmor") && m.getParameterCount() == 2) {
                            setArmor = m;
                            break;
                        }
                    }
                    Object shape = Class.forName("net.minecraft.core.enums.HumanArmorShape")
                                    .getField("CHEST").get(null);
                    if (setArmor != null) {
                        setArmor.invoke(inv, shape, stack);
                    }
                } catch (Throwable t) {
                    rep.append("  armor-equip method probe failed: ").append(t).append('\n');
                }

                try {
                    java.lang.reflect.Field jump = findField(player.getClass(), "jumping");
                    if (jump == null) {
                        jump = findField(player.getClass(), "isJumping");
                    }
                    Object old = null;
                    if (jump != null) {
                        old = jump.get(player);
                        jump.set(player, Boolean.TRUE);
                    }
                    double ydBefore = doubleOf(player, "yd");
                    Class.forName("ItemJetpackSim").getMethod("tick",
                                    Class.forName("net.minecraft.client.Minecraft"))
                                    .invoke(null, mc);
                    double ydAfter = doubleOf(player, "yd");
                    boolean lifted = ydAfter > ydBefore;
                    rep.append("  jetpack-yd ").append(String.format("%.3f -> %.3f", ydBefore, ydAfter))
                                    .append(lifted ? " OK" : " (BUG: jetpack dead!)").append('\n');
                    Logger.info("[autotest] jetpack tick: yd " + ydBefore + " -> " + ydAfter);
                    if (jump != null && old != null) {
                        jump.set(player, old);
                    }
                } catch (Throwable t) {
                    rep.append("  jetpack tick failed: ").append(t).append('\n');
                }
            }
        } catch (Throwable t) {
            rep.append("  jetpack check failed: ").append(t).append('\n');
        }

        Logger.info(rep.toString());
    }

    private static void writeVerificationReport() {
        StringBuilder rep = new StringBuilder();
        int nameOk = 0, nameBad = 0, texItems = 0, texBlocks = 0;
        File texRoot = new File("legacybridge/assets");
        rep.append("=== LegacyBridge verification report ===\n");
        rep.append(new java.util.Date()).append("\n\n");
        rep.append("--- ITEMS (display name via ItemStack.getDisplayName) ---\n");
        for (LegacyContentRegistry.PendingItem p : LegacyContentRegistry.items()) {
            if (!p.registered || p.btaItem == null) continue;
            String shown = null;
            try {
                Object st = p.btaItem.getClass().getMethod("getDefaultStack").invoke(p.btaItem);
                shown = (String) st.getClass().getMethod("getDisplayName").invoke(st);
            } catch (Throwable t) {
                shown = "<error: " + t + ">";
            }
            boolean ok = shown != null && !shown.endsWith(".name")
                    && !shown.contains("legacybridge.hook") && !shown.contains(".name.name");
            if (ok) nameOk++; else nameBad++;
            if (!ok) {
                rep.append(String.format("[BAD ] %-40s -> \"%s\"%n", p.modId + ":" + p.slug, shown));
            }
        }
        rep.append("items with proper names: ").append(nameOk)
                .append(", suspicious: ").append(nameBad).append("\n\n");
        rep.append("--- BLOCKS (display name via Block.getDefaultStack) ---\n");
        int bOk = 0, bBad = 0;
        for (LegacyContentRegistry.PendingBlock p : LegacyContentRegistry.blocks()) {
            if (!p.registered || p.btaBlock == null) continue;
            String shown = null;
            try {
                Object st = p.btaBlock.getClass().getMethod("getDefaultStack").invoke(p.btaBlock);
                shown = (String) st.getClass().getMethod("getDisplayName").invoke(st);
            } catch (Throwable t) {
                shown = "<error: " + t + ">";
            }
            boolean ok = shown != null && !shown.endsWith(".name")
                    && !shown.contains("legacybridge.hook") && !shown.contains(".name.name");
            if (ok) bOk++; else bBad++;
            if (!ok) {
                rep.append(String.format("[BAD ] %-40s -> \"%s\"%n", p.modId + ":" + p.slug, shown));
            }
        }
        rep.append("blocks with proper names: ").append(bOk)
                .append(", suspicious: ").append(bBad).append("\n\n");

        if (texRoot.isDirectory()) {
            List<File> pngs = new ArrayList<File>();
            collectPngs(texRoot, pngs);
            for (File f : pngs) {
                if (f.getPath().contains("/item/")) texItems++;
                else if (f.getPath().contains("/block/")) texBlocks++;
            }
        }
        rep.append("textures written: ").append(texItems).append(" item, ")
                .append(texBlocks).append(" block\n\n");

        rep.append("--- RECIPES (registry ownership) ---\n");
        try {
            Object registry = Class.forName("net.minecraft.core.data.registry.Registries")
                    .getField("RECIPES").get(null);
            java.util.Map<String, Integer> nsCounts = new java.util.TreeMap<String, Integer>();
            int total = 0;
            for (String grp : new String[]{"WORKBENCH", "FURNACE"}) {
                Object group = Class.forName("net.minecraft.core.data.registry.recipe.RecipeRegistry")
                        .getField(grp).get(registry);


                for (Object entry : (java.lang.Iterable<?>) group) {
                    total++;
                    String key = null;
                    try {
                        key = String.valueOf(group.getClass().getMethod("getKey", Object.class)
                                .invoke(group, entry));
                    } catch (Throwable ignored) {
                    }
                    if (key != null) {
                        String owner = key.contains(":") ? key.substring(0, key.indexOf(':')) : "?";
                        Integer c = nsCounts.get(owner);
                        nsCounts.put(owner, c == null ? 1 : c + 1);
                    }
                }
            }
            rep.append("total recipes: ").append(total).append("\n");
            for (java.util.Map.Entry<String, Integer> e : nsCounts.entrySet()) {
                rep.append("  namespace ").append(e.getKey()).append(": ").append(e.getValue()).append("\n");
            }
        } catch (Throwable t) {
            rep.append("recipe audit failed: ").append(t).append("\n");
        }
        rep.append("\n--- ENTITIES ---\n");
        try {
            for (Object e : com.legacybridge.LegacyEntityRegistry.entities()) {
                rep.append("  ").append(classNameOf(e)).append("\n");
            }
            rep.append("entity registrations: ").append(com.legacybridge.LegacyEntityRegistry.entityCount())
                    .append(", legacy renderers: ").append(com.legacybridge.LegacyEntityRegistry.rendererCount())
                    .append("\n");
        } catch (Throwable t) {
            rep.append("entity audit failed: ").append(t).append("\n");
        }
        try {
            File out = new File("legacybridge/verification-report.txt");
            out.getParentFile().mkdirs();
            java.io.PrintWriter w = new java.io.PrintWriter(out, "UTF-8");
            w.print(rep);
            w.close();
            Logger.info("[autotest] verification report written: " + out.getAbsolutePath()
                    + " (names OK " + nameOk + "/" + (nameOk + nameBad) + ", blocks " + bOk + "/" + (bOk + bBad) + ")");
        } catch (Throwable t) {
            Logger.warn("[autotest] report write failed: " + t);
        }
    }

    private static String classNameOf(Object entry) {
        try {
            Object cls = entry.getClass().getField("entityClass").get(entry);
            Object name = entry.getClass().getField("name").get(entry);
            Object ok = entry.getClass().getField("registered").get(entry);
            return cls + " (\"" + name + "\", registered=" + ok + ")";
        } catch (Throwable t) {
            return String.valueOf(entry);
        }
    }

    private static void collectPngs(File dir, List<File> out) {
        File[] kids = dir.listFiles();
        if (kids == null) return;
        for (File k : kids) {
            if (k.isDirectory()) collectPngs(k, out);
            else if (k.getName().endsWith(".png")) out.add(k);
        }
    }




    private static void spawnTestEntities(Object world, Object player) {
        List<?> entries = com.legacybridge.LegacyEntityRegistry.entities();
        if (entries.isEmpty()) {
            Logger.info("[autotest] no legacy entities registered - skipping entity phase");
            return;
        }
        try {


            double px, pz;
            if (arenaCenter != null) {
                px = arenaCenter[0];
                pz = arenaCenter[1];
            } else {
                px = doubleOf(player, "x");
                pz = doubleOf(player, "z");
            }
            double curX = doubleOf(player, "x"), curZ = doubleOf(player, "z");
            recenteredFar = Math.abs(curX - px) > 32.0 || Math.abs(curZ - pz) > 32.0;
            if (recenteredFar) {
                Logger.info("[autotest] player drifted from arena (" + (int) curX + "/" + (int) curZ
                                + ") - recentering to arena " + (int) px + "/" + (int) pz);
            }
            double py = doubleOf(player, "y");
            World w = (World) world;




            if (arenaStandY == Integer.MIN_VALUE) {
                buildEntityArena(w, player);
            }


            setEntityPos(player, px + 0.5, (double) (arenaStandY + 1), pz + 0.5);
            try {
                java.lang.reflect.Field fd = findField(player.getClass(), "fallDistance");
                if (fd != null) fd.setFloat(player, 0.0f);
            } catch (Throwable ignored) {
            }
            int ipx = (int) Math.floor(px), ipz = (int) Math.floor(pz);
            int standY = arenaStandY;
            Class<?> entityBase = Class.forName("net.minecraft.core.entity.Entity");
            int spawned = 0;
            outer:
            for (Object e : entries) {
                Class<?> entityClass = (Class<?>) e.getClass().getField("entityClass").get(e);
                if (entityClass == null || entityBase.isAssignableFrom(entityClass) == false) continue;



                String simple = entityClass.getSimpleName().toLowerCase();
                if (simple.contains("dynamite") || simple.contains("nuke")
                                || simple.contains("primed") || simple.contains("explosive")) {
                    Logger.info("[autotest] showcase skips explosive entity " + entityClass.getSimpleName());
                    continue;
                }





                if (entityClass.getSimpleName().startsWith("FCEntity")) {
                    Logger.info("[autotest] showcase skips BTW mechanical entity " + entityClass.getSimpleName());
                    continue;
                }
                try {
                    java.lang.reflect.Constructor<?> ctor = null;
                    for (java.lang.reflect.Constructor<?> c : entityClass.getDeclaredConstructors()) {
                        Class<?>[] pt = c.getParameterTypes();
                        if (pt.length == 1 && pt[0].isInstance(world)) {
                            ctor = c;
                            break;
                        }
                    }
                    if (ctor == null) continue;
                    ctor.setAccessible(true);
                    Object entity = ctor.newInstance(world);









                    double ang = Math.toRadians(-22.0 + spawned * (44.0 / 13.0));
                    double ex = px + 11.0 * Math.sin(ang);
                    double ey = standY + 1.0;
                    double ez = pz + 11.0 * Math.cos(ang);
                    setEntityPos(entity, ex, ey, ez);

                    java.lang.reflect.Method spawn = null;
                    for (String mn : new String[]{"entityJoinedWorld", "spawnEntityInWorld"}) {
                        try {
                            spawn = world.getClass().getMethod(mn, entityBase);
                            break;
                        } catch (NoSuchMethodException ignored) {
                        }
                    }
                    if (spawn == null) throw new IllegalStateException("no spawn method on " + world.getClass());
                    Object okRaw = spawn.invoke(world, entity);
                    spawnedEntities.add(entity);
                    entitySpots.add(new double[]{ex, ey, ez});
                    String state;
                    try {
                        Method ir = entity.getClass().getMethod("isRemoved");
                        state = "removed=" + ir.invoke(entity);
                    } catch (Throwable t2) {
                        state = "removed=?";
                    }
                    Logger.info("[autotest] spawned " + entityClass.getName() + " (join=" + okRaw
                            + ", " + state + ", pos=" + (int) ex + "/" + (int) ey + "/" + (int) ez + ")");
                    spawned++;
                    if (spawned >= 14) break outer;
                } catch (Throwable t) {
                    StringBuilder cause = new StringBuilder(entityClass.getName() + ": " + t);
                    Throwable c = t.getCause();
                    int depth = 0;
                    while (c != null && depth++ < 6) {
                        cause.append("\n[autotest]     caused by: ").append(c);
                        StackTraceElement[] st = c.getStackTrace();
                        if (st.length > 0) cause.append(" at ").append(st[0]);
                        c = c.getCause();
                    }
                    Logger.warn("[autotest] spawn " + cause);
                }
            }
            Logger.info("[autotest] entity spawn phase: " + spawned + " spawned");




            try {




                float yaw = 0.0f;
                double eyeY = standY + 1.0 + 1.62;
                double targetY = standY + 1.0;
                double pitchDeg = Math.toDegrees(Math.atan2(eyeY - targetY, 11.0));
                if (pitchDeg < -45.0f) pitchDeg = -45.0f;
                if (pitchDeg > 45.0f) pitchDeg = 45.0f;





                float pitch = (float) pitchDeg;
                for (String rotField : new String[]{"yRot", "yRotO"}) {
                    try {
                        player.getClass().getField(rotField).setFloat(player, yaw);
                    } catch (Throwable ignored) {
                    }
                }
                for (String rotField : new String[]{"xRot", "xRotO"}) {
                    try {
                        player.getClass().getField(rotField).setFloat(player, pitch);
                    } catch (Throwable ignored) {
                    }
                }
                Logger.info("[autotest] camera rotated to face entity stand (yaw 0, pitch "
                        + String.format("%.1f", pitchDeg) + ")");

                try {
                    Class<?> optCls = Class.forName("net.minecraft.client.option.GameSettings");
                    Object opt = optCls.getField("FRUSTUM_CULLING").get(null);
                    optCls.getField("value").set(opt, Boolean.FALSE);
                    Logger.info("[autotest] FRUSTUM_CULLING disabled for the entity phase");
                } catch (Throwable t) {
                    Logger.warn("[autotest] frustum culling toggle failed: " + t);
                }
            } catch (Throwable t) {
                Logger.warn("[autotest] camera rotation failed: " + t);
            }
            shot("ent_step3_spawned");
        } catch (Throwable t) {
            Logger.warn("[autotest] entity spawn phase failed: " + t);
        }
    }




    private static void repositionSpawnedEntities() {
        int moved = 0;
        for (int i = 0; i < spawnedEntities.size(); i++) {
            Object e = spawnedEntities.get(i);
            double[] spot = entitySpots.get(i);
            try {

                boolean removed = false;
                try {
                    Method isRemoved = e.getClass().getMethod("isRemoved");
                    removed = (Boolean) isRemoved.invoke(e);
                } catch (Throwable ignored) {
                }
                if (removed) {
                    Logger.info("[autotest] entity gone: " + e.getClass().getSimpleName()
                            + " pos=" + (int) doubleOf(e, "x") + "/" + (int) doubleOf(e, "y") + "/" + (int) doubleOf(e, "z"));
                    continue;
                }
                setEntityPos(e, spot[0], spot[1], spot[2]);

                for (String mf : new String[]{"xd", "yd", "zd"}) {
                    Field f = findField(e.getClass(), mf);
                    if (f != null) try {
                        f.setDouble(e, 0.0);
                    } catch (Throwable ignored) {
                    }
                }
                moved++;
            } catch (Throwable t) {
                Logger.warn("[autotest] reposition " + e.getClass().getName() + " failed: " + t);
            }
        }
        Logger.info("[autotest] repositioned " + moved + "/" + spawnedEntities.size()
                + " entities onto the stand");
    }







    private static int playerSnaps;
    private static void snapPlayerToCameraColumn(Object player) {
        if (arenaCenter == null || arenaStandY <= 0) return;
        try {
            setEntityPos(player, arenaCenter[0] + 0.5, (double) (arenaStandY + 1), arenaCenter[1] + 0.5);
            for (String mf : new String[]{"xd", "yd", "zd"}) {
                Field f = findField(player.getClass(), mf);
                if (f != null) try { f.setDouble(player, 0.0); } catch (Throwable ignored) {}
            }
            Field fd = findField(player.getClass(), "fallDistance");
            if (fd != null) try { fd.setFloat(player, 0.0f); } catch (Throwable ignored) {}
            playerSnaps++;
        } catch (Throwable t) {
            Logger.warn("[autotest] player snap failed: " + t);
        }
    }



    private static void aimCameraAt(Object player, double tx, double ty, double tz) {
        try {
            double px = doubleOf(player, "x"), py = doubleOf(player, "y"), pz = doubleOf(player, "z");
            double dx = tx - px, dz = tz - pz, dy = ty - (py + 1.62);
            double horiz = Math.sqrt(dx * dx + dz * dz);
            if (horiz < 0.5) return;
            float yaw = (float) Math.toDegrees(Math.atan2(-dx, dz));





            float pitch = (float) -Math.toDegrees(Math.atan2(dy, horiz));
            if (pitch > 60.0f) pitch = 60.0f;
            if (pitch < -60.0f) pitch = -60.0f;
            for (String rotField : new String[]{"yRot", "yRotO"}) {
                try { player.getClass().getField(rotField).setFloat(player, yaw); } catch (Throwable ignored) {}
            }
            for (String rotField : new String[]{"xRot", "xRotO"}) {
                try { player.getClass().getField(rotField).setFloat(player, pitch); } catch (Throwable ignored) {}
            }
        } catch (Throwable t) {
            Logger.warn("[autotest] aimCameraAt failed: " + t);
        }
    }





    private static void aimCameraAtEntities(Object player) {
        try {
            double cx = 0, cy = 0, cz = 0; int n = 0;
            for (int i = 0; i < spawnedEntities.size(); i++) {
                Object e = spawnedEntities.get(i);
                try {
                    if ((Boolean) e.getClass().getMethod("isRemoved").invoke(e)) continue;
                } catch (Throwable ignored) {}
                cx += doubleOf(e, "x"); cy += doubleOf(e, "y"); cz += doubleOf(e, "z"); n++;
            }
            if (n == 0) return;
            cx /= n; cy /= n; cz /= n;
            double px = doubleOf(player, "x"), py = doubleOf(player, "y"), pz = doubleOf(player, "z");
            double dx = cx - px, dz = cz - pz, dy = (cy + 0.8) - (py + 1.62);
            double horiz = Math.sqrt(dx * dx + dz * dz);
            if (horiz < 1.0) return;



            float yaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
            float pitch = (float) -Math.toDegrees(Math.atan2(dy, horiz));
            if (pitch > 45.0f) pitch = 45.0f;
            if (pitch < -45.0f) pitch = -45.0f;
            for (String rotField : new String[]{"yRot", "yRotO"}) {
                try { player.getClass().getField(rotField).setFloat(player, yaw); } catch (Throwable ignored) {}
            }
            for (String rotField : new String[]{"xRot", "xRotO"}) {
                try { player.getClass().getField(rotField).setFloat(player, pitch); } catch (Throwable ignored) {}
            }
            if (playerSnaps < 3 || aimLog++ < 3)
                Logger.info("[autotest] camera aimed at " + n + " entities: yaw="
                        + String.format("%.1f", yaw) + " pitch=" + String.format("%.1f", pitch)
                        + " (player " + (int) px + "/" + (int) py + "/" + (int) pz + ")");
        } catch (Throwable t) {
            Logger.warn("[autotest] camera aim failed: " + t);
        }
    }
    private static int aimLog;





    private static boolean hoverLegacySlot(int hotbarIndex) {
        try {
            Object screen = mcField("currentScreen");
            if (screen == null) {
                Logger.warn("[autotest] no screen open - cannot hover (slot " + hotbarIndex + ")");
                return false;
            }

            Object menu = screen.getClass().getField("inventorySlots").get(screen);
            Object slots = menu.getClass().getField("slots").get(menu);
            int width = screen.getClass().getField("width").getInt(screen);
            int height = screen.getClass().getField("height").getInt(screen);

            int xSize = intFieldOf(screen, "xSize", 176);
            int ySize = intFieldOf(screen, "ySize", 166);
            int centerX = (width - xSize) / 2;
            int centerY = (height - ySize) / 2;
            Object target = null;
            int targetX = -1, targetY = -1;
            java.util.Iterator<?> it = ((java.util.List<?>) slots).iterator();
            int idx = 0;
            while (it.hasNext()) {
                Object slot = it.next();
                Object stack = slot.getClass().getMethod("getItemStack").invoke(slot);
                if (stack == null) continue;
                if (idx == hotbarIndex) {
                    target = slot;
                    targetX = centerX + slot.getClass().getField("x").getInt(slot) + 8;
                    targetY = centerY + slot.getClass().getField("y").getInt(slot) + 8;
                    break;
                }
                idx++;
            }
            if (target == null) {
                Logger.warn("[autotest] no stack in slot " + hotbarIndex + " (screen=" + screen.getClass().getName() + ")");
                return false;
            }
            setMousePos(targetX, targetY, width, height);
            Logger.info("[autotest] hovering hotbar slot " + hotbarIndex
                    + " at gui(" + targetX + "," + targetY + ")");
            return true;
        } catch (Throwable t) {
            Logger.warn("[autotest] hover setup failed: " + t);
            return false;
        }
    }


    private static int intFieldOf(Object o, String name, int dflt) {
        try {
            for (Class<?> c = o.getClass(); c != null; c = c.getSuperclass()) {
                try {
                    Field f = c.getDeclaredField(name);
                    f.setAccessible(true);
                    return f.getInt(o);
                } catch (NoSuchFieldException ignored) {
                }
            }
        } catch (Throwable ignored) {
        }
        return dflt;
    }


    private static Field findField(Class<?> cls, String name) {
        for (Class<?> c = cls; c != null; c = c.getSuperclass()) {
            try {
                Field f = c.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException ignored) {
            }
        }
        return null;
    }






    private static void setEntityPos(Object o, double x, double y, double z) {





        syncPrevPos(o, x, y, z);
        try {
            Method sp = o.getClass().getMethod("setPos", double.class, double.class, double.class);
            sp.invoke(o, x, y, z);
            return;
        } catch (Throwable t) {
            Logger.warn("[autotest] setPos(" + o.getClass().getSimpleName() + ") failed, raw fields: " + t);
        }

        try {
            double[] v = {x, y, z};
            for (int a = 0; a < 3; a++) {
                String axis = a == 0 ? "x" : a == 1 ? "y" : "z";
                Class<?> c = o.getClass();
                while (c != null) {
                    try {
                        Field f = c.getField(axis);
                        f.setDouble(o, v[a]);
                        break;
                    } catch (NoSuchFieldException nf) {
                        c = c.getSuperclass();
                    }
                }
            }
        } catch (Throwable ignored) {
        }
    }



    private static void syncPrevPos(Object o, double x, double y, double z) {
        String[] axes = {"xo", "yo", "zo"};
        double[] v = {x, y, z};
        for (int a = 0; a < 3; a++) {
            Class<?> c = o.getClass();
            while (c != null) {
                try {
                    Field f = c.getField(axes[a]);
                    f.setDouble(o, v[a]);
                    break;
                } catch (NoSuchFieldException nf) {
                    c = c.getSuperclass();
                } catch (Throwable ignored) {
                    break;
                }
            }
        }
    }







    private static void setMousePos(int guiX, int guiY, int guiW, int guiH) throws Exception {
        Object win = mcField("gameWindow");
        int dispW = ((Integer) win.getClass().getMethod("getWidthPixels").invoke(win)).intValue();
        int dispH = ((Integer) win.getClass().getMethod("getHeightPixels").invoke(win)).intValue();
        if (guiW <= 0) guiW = 1;
        if (guiH <= 0) guiH = 1;
        int lwjglX = guiX * dispW / guiW;
        int lwjglY = dispH - 1 - (guiY * dispH / guiH);
        try {
            org.lwjgl.input.Mouse.setCursorPosition(lwjglX, lwjglY);
        } catch (Throwable t) {
            Logger.warn("[autotest] setCursorPosition failed: " + t);
        }


        try {
            Class<?> mouseCls = Class.forName("org.lwjgl.input.Mouse");
            java.lang.reflect.Field implF = null;
            for (Class<?> c = mouseCls; c != null && implF == null; c = c.getSuperclass()) {
                try {
                    implF = c.getDeclaredField("implementation");
                    implF.setAccessible(true);
                } catch (NoSuchFieldException ignored) {
                }
            }
            if (implF != null) {
                Object impl = implF.get(null);
                if (impl != null) {
                    for (String[] f : new String[][]{{"last_x", String.valueOf(lwjglX)},
                            {"last_y", String.valueOf(lwjglY)}}) {
                        try {
                            java.lang.reflect.Field fl = null;
                            for (Class<?> c = impl.getClass(); c != null && fl == null; c = c.getSuperclass()) {
                                try {
                                    fl = c.getDeclaredField(f[0]);
                                    fl.setAccessible(true);
                                } catch (NoSuchFieldException ignored) {
                                }
                            }
                            if (fl != null) fl.setInt(impl, Integer.parseInt(f[1]));
                        } catch (Throwable ignored) {
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }
    }






    private static final java.util.ArrayDeque<String> SHOT_LABELS = new java.util.ArrayDeque<String>();
    private static final java.util.Set<String> SHOT_CLAIMED = new java.util.HashSet<String>();
    private static final java.util.regex.Pattern SHOT_NAME = java.util.regex.Pattern.compile(
                    "\\d{4}-\\d{2}-\\d{2}_\\d{2}\\.\\d{2}\\.\\d{2}(_\\d+)?\\.png");

    private static void shot(String label) {
        try {
            Class<?> shotCls = Class.forName("net.minecraft.client.util.helper.ScreenShot");
            Class<?> mcl = mc.getClass();
            Object win = mcField("gameWindow");
            int w = 854, h = 480;
            try {
                w = ((Integer) win.getClass().getMethod("getWidthPixels").invoke(win)).intValue();
                h = ((Integer) win.getClass().getMethod("getHeightPixels").invoke(win)).intValue();
            } catch (Throwable ignored) {
            }
            File dir = new File("screenshots");
            dir.mkdirs();
            shotCls.getMethod("saveScreenshot", mcl, File.class, int.class, int.class)
                    .invoke(null, mc, dir, w, h);
            SHOT_LABELS.addLast(label);
            Logger.info("[autotest] screenshot requested: " + label + " (" + w + "x" + h + ")");
        } catch (Throwable t) {
            Logger.warn("[autotest] screenshot " + label + " failed: " + t);
        }
    }




    private static void drainShotRenames() {
        try {
            if (SHOT_LABELS.isEmpty()) return;
            File dir = new File("screenshots", "screenshots");
            File[] files = dir.listFiles();
            if (files == null || files.length == 0) return;
            java.util.Arrays.sort(files, new java.util.Comparator<File>() {
                public int compare(File a, File b) {
                    long d = a.lastModified() - b.lastModified();
                    return d == 0 ? a.getName().compareTo(b.getName()) : (d < 0 ? -1 : 1);
                }
            });
            for (File f : files) {
                if (SHOT_LABELS.isEmpty()) break;
                String n = f.getName();
                if (!SHOT_NAME.matcher(n).matches()) continue;
                if (SHOT_CLAIMED.contains(n)) continue;
                String label = SHOT_LABELS.pollFirst();
                SHOT_CLAIMED.add(n);
                File to = new File(f.getParentFile(), "autotest-" + label + ".png");
                if (f.renameTo(to)) {
                    Logger.info("[autotest] screenshot saved: " + to.getName());
                } else {
                    Logger.warn("[autotest] rename failed: " + n + " -> " + to.getName());
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static void fail(String msg) {
        failed = true;
        Logger.error("[autotest] FAILED: " + msg, null);
        phase = 15;
        wait = 20;
    }








    private static int p19stage = 0;
    private static int p19tick = 0;
    private static final List<Object[]> p19ents = new ArrayList<Object[]>();



    private static void probe19Tick(Object world, Object player) {
        try {
            if (p19stage == 0) {
                World w = (World) world;
                relocatePlayerToSurface(w, player);
                forceClearWeather(w);
                forceDay(w);
                double px = doubleOf(player, "x"), pz = doubleOf(player, "z");
                double py = doubleOf(player, "y");
                int standY = (int) Math.floor(py) - 1;
                Logger.info("[probe19] platform @ " + (int) px + "/" + standY + "/" + (int) pz
                        + " - building water pool + spawning traced mobs");

                int poolX = (int) px - 3, poolZ = (int) pz + 10;
                for (int dx = 0; dx < 7; dx++) {
                    for (int dz = 0; dz < 7; dz++) {
                        w.setBlockTypeData(new TilePos(poolX + dx, standY, poolZ + dz),
                                Blocks.FLUID_WATER_STILL, 0);
                    }
                }


                String[] traced = {"EntityDeer", "EntityDuck", "EntityWraith",
                        "EntityWerewolf", "EntityBunny", "EntityMouse"};
                String[] plain = {"EntityHorse", "EntityBigCat"};
                int i = 0;
                for (String tag : traced) {
                    double ang = Math.toRadians(-40.0 + i * (80.0 / 7.0));
                    double ex = px + 7.0 * Math.sin(ang);
                    double ez = pz + 5.0 * Math.cos(ang) - 3.0;
                    spawnP19(w, player, tag, ex, standY + 1.0, ez, true);
                    i++;
                }
                for (String tag : plain) {
                    double ang = Math.toRadians(-40.0 + i * (80.0 / 7.0));
                    double ex = px + 7.0 * Math.sin(ang);
                    double ez = pz + 5.0 * Math.cos(ang) - 3.0;
                    spawnP19(w, player, tag, ex, standY + 1.0, ez, false);
                    i++;
                }

                spawnP19(w, player, "EntityShark", poolX + 3.5, standY + 0.5, poolZ + 3.5, true);
                spawnP19(w, player, "EntityDolphin", poolX + 1.5, standY + 0.5, poolZ + 1.5, true);
                p19stage = 1;
                p19tick = 0;
                return;
            }
            if (p19stage == 1) {
                p19tick++;
                boolean every10 = p19tick % 10 == 0;
                StringBuilder compact = every10 ? new StringBuilder("[probe19] t=" + p19tick) : null;
                for (Object[] e : p19ents) {
                    String tag = (String) e[0];
                    Object ent = e[1];
                    int hp = p19Health(ent);
                    boolean dead = p19Flag(ent, "dead");
                    boolean rm = p19Removed(ent);
                    boolean prevDead = (Boolean) e[3];
                    boolean prevRm = (Boolean) e[4];
                    if (hp != (Integer) e[2] && !dead && !rm) {
                        Logger.warn("[probe19] t=" + p19tick + " HP " + tag + ": " + e[2] + " -> " + hp
                                + " pos=" + p19Pos(ent));
                    }
                    if (!prevDead && dead) {
                        Logger.warn("[probe19] t=" + p19tick + " DEAD-FLAG " + tag
                                + " (health=" + hp + ", pos=" + p19Pos(ent) + ")");
                        e[5] = p19tick;
                    }
                    if (!prevRm && rm) {
                        Logger.warn("[probe19] t=" + p19tick + " REMOVED " + tag
                                + " (health=" + hp + ", pos=" + p19Pos(ent) + ")");
                        if ((Integer) e[5] < 0) e[5] = p19tick;
                    }
                    e[2] = hp;
                    e[3] = dead;
                    e[4] = rm;
                    if (every10) {
                        compact.append(" ").append(tag).append(dead || rm ? ":DEAD" : ":hp" + hp)
                                .append("@").append(p19Pos(ent));
                    }
                }
                if (every10) Logger.info(compact.toString());
                if (p19tick >= 700) p19stage = 2;
                return;
            }
            if (p19stage == 2) {
                int alive = 0, dead = 0;
                StringBuilder report = new StringBuilder("[probe19] FINAL: ");
                for (Object[] e : p19ents) {
                    boolean rm = p19Removed(e[1]);
                    boolean dd = p19Flag(e[1], "dead");
                    boolean ok = !rm && !dd;
                    if (ok) alive++; else dead++;
                    report.append(e[0]).append(ok ? "=ALIVE" : "=LOST@t" + e[5]).append(" ");
                }
                Logger.warn(report.toString());
                Logger.warn("[probe19] survivors " + alive + "/" + p19ents.size());
                shot("probe19_final");
                Logger.info("[probe19] probe19 complete - " + alive + "/" + p19ents.size() + " alive");
                phase = 14;
                wait = 40;
                p19stage = 3;
                return;
            }
        } catch (Throwable t) {
            Logger.error("[probe19] fatal: " + t, t);
            fail("probe19 crashed: " + t);
        }
    }









    private static int p20stage = 0;
    private static int p20tick = 0;
    private static TilePos p20candlePos;
    private static int p20standY;
    private static Object p20candleLitBlock;
    private static final List<Object[]> p20yaw = new ArrayList<Object[]>();

    private static void probe20Tick(Object worldObj, Object player) {
        try {
            World w = (World) worldObj;
            if (p20stage == 0) {
                relocatePlayerToSurface(w, player);
                forceClearWeather(w);
                forceDay(w);
                double px = doubleOf(player, "x"), pz = doubleOf(player, "z");
                double py = doubleOf(player, "y");
                int standY = (int) Math.floor(py);
                p20standY = standY;
                Logger.info("[probe20] platform @ " + (int) px + "/" + standY + "/" + (int) pz);


                ClassLoader knot = LegacyAutoTest.class.getClassLoader();
                String[] mobs = {"luke.cavecliff.entity.goat.MobGoat",
                        "luke.cavecliff.entity.axolotl.MobAxolotl",
                        "luke.cavecliff.entity.glowsquid.MobGlowSquid"};
                int i = 0;
                for (String cn : mobs) {
                    try {
                        Class<?> c = Class.forName(cn, true, knot);
                        java.lang.reflect.Constructor<?> ctor = null;
                        for (java.lang.reflect.Constructor<?> cc : c.getDeclaredConstructors()) {
                            if (cc.getParameterTypes().length == 1
                                            && cc.getParameterTypes()[0].isInstance(w)) { ctor = cc; break; }
                        }
                        ctor.setAccessible(true);
                        Object ent = ctor.newInstance(w);
                        double ang = Math.toRadians(-30.0 + i * 30.0);
                        setEntityPos(ent, px + 5.0 * Math.sin(ang), standY + 1.0, pz + 5.0 * Math.cos(ang));
                        w.getClass().getMethod("entityJoinedWorld",
                                        Class.forName("net.minecraft.core.entity.Entity")).invoke(w, ent);
                        Logger.info("[probe20] spawned " + cn);
                        i++;
                    } catch (Throwable t) {
                        Logger.warn("[probe20] spawn " + cn + " failed: " + t);
                    }
                }



                try {
                    Class<?> blocks = Class.forName("luke.cavecliff.block.CaveCliffBlocks", true, knot);
                    Object roots = blocks.getField("ROOTS").get(null);
                    Object spore = blocks.getField("FLOWER_SPORE").get(null);
                    int rootsId = (Integer) roots.getClass().getMethod("id").invoke(roots);
                    int sporeId = (Integer) spore.getClass().getMethod("id").invoke(spore);
                    int fx = (int) px + 12, fz = (int) pz + 12, fy = standY + 6;
                    java.util.Random rnd = new java.util.Random(4242);
                    Object ff = Class.forName("net.minecraft.core.world.generate.feature.WorldFeatureFlowers")
                                    .getConstructor(int.class, int.class, boolean.class)
                                    .newInstance(rootsId, 16, false);
                    boolean placed = (Boolean) ff.getClass().getMethod("place", World.class,
                                    java.util.Random.class, int.class, int.class, int.class)
                                    .invoke(ff, w, rnd, fx, fy, fz);
                    int inAir = 0;
                    for (int dx = -4; dx <= 4; dx++) {
                        for (int dy = -2; dy <= 8; dy++) {
                            for (int dz = -4; dz <= 4; dz++) {
                                int id = w.getBlockId(fx + dx, fy + dy, fz + dz);
                                if (id == rootsId || id == sporeId) {
                                    int above = w.getBlockId(fx + dx, fy + dy + 1, fz + dz);
                                    boolean solidAbove = above != 0
                                            && !((net.minecraft.core.block.Block) net.minecraft.core.block.Blocks.blocksList[above])
                                                            .getLogic().getClass().getSimpleName().contains("Fluid");
                                    if (!solidAbove) inAir++;
                                }
                            }
                        }
                    }
                    Logger.warn("[probe20] roots feature @ no-ceiling spot: placed=" + placed
                                    + " blocksInAir=" + inAir + " (expect 0/0 after fix; was many/many)");
                } catch (Throwable t) {
                    Logger.warn("[probe20] roots audit failed: " + t);
                }



                try {
                    ClassLoader cl = LegacyAutoTest.class.getClassLoader();
                    Class<?> blocks = Class.forName("luke.cavecliff.block.CaveCliffBlocks", true, cl);
                    Object candle = blocks.getField("CANDLE").get(null);
                    Object lit = blocks.getField("CANDLE_LIT").get(null);
                    p20candleLitBlock = lit;
                    int cx = (int) px - 4, cz = (int) pz + 4, cy = standY + 1;
                    w.setBlockTypeData(new TilePos(cx, cy, cz), (Block<?>) candle, 0);
                    w.setBlockTypeData(new TilePos(cx, cy + 1, cz), (Block<?>) candle, 0);
                    p20candlePos = new TilePos(cx, cy, cz);

                    Object striker = null;
                    for (java.lang.reflect.Field f : Class.forName("net.minecraft.core.item.Items").getFields()) {
                        if (f.getName().toLowerCase().contains("striker")) { striker = f.get(null); break; }
                    }
                    if (striker != null) {
                        Object stack = Class.forName("net.minecraft.core.item.ItemStack")
                                        .getConstructor(Class.forName("net.minecraft.core.item.Item"), int.class)
                                        .newInstance(striker, 1);
                        player.getClass().getMethod("setHeldItem",
                                        Class.forName("net.minecraft.core.item.ItemStack")).invoke(player, stack);
                    }
                    Logger.info("[probe20] candle placed @ " + cx + "/" + cy + "/" + cz
                                    + " striker=" + (striker != null));
                } catch (Throwable t) {
                    Logger.warn("[probe20] candle setup failed: " + t);
                }


                try {
                    org.joml.primitives.AABBd box = new org.joml.primitives.AABBd(
                                    px - 24, standY - 8, pz - 24, px + 24, standY + 24, pz + 24);
                    for (Object e : w.getEntitiesWithinAABB(
                                    (Class) Class.forName("net.minecraft.core.entity.Mob"), box)) {
                        net.minecraft.core.entity.Mob m = (net.minecraft.core.entity.Mob) e;
                        p20yaw.add(new Object[]{m, (float) doubleOf(m, "rotationYaw"), 0, 0});
                        Logger.info("[probe20] yaw-watch: " + m.getClass().getSimpleName() + " tex="
                                        + com.legacybridge.bridge.LegacyEntityBridge.getEntityTexture(m));
                    }
                } catch (Throwable t) {
                    Logger.warn("[probe20] yaw-watch setup failed: " + t);
                }



                try {
                    int wx = (int) px - 8, wz = (int) pz - 8;
                    for (int dx = 0; dx < 3; dx++) for (int dz = 0; dz < 3; dz++)
                        for (int dy = 0; dy < 2; dy++)
                            w.setBlockTypeData(new TilePos(wx + dx, standY - 1 + dy, wz + dz),
                                            Blocks.FLUID_WATER_STILL, 0);
                    Object sample = null;
                    for (com.legacybridge.LegacyContentRegistry.PendingBlock pb : com.legacybridge.LegacyContentRegistry.blocks()) {
                        if (pb.btaBlock == null) continue;
                        String n = pb.shimBlock.getClass().getSimpleName().toLowerCase();
                        if (n.contains("glass") || n.contains("machine") || n.contains("brick")) {
                            sample = pb.btaBlock;
                            Logger.info("[probe20] water-adjacency sample block: " + n);
                            break;
                        }
                    }
                    if (sample != null) {

                        w.setBlockTypeData(new TilePos(wx + 1, standY, wz + 3), (Block<?>) sample, 0);
                        w.setBlockTypeData(new TilePos(wx + 0, standY, wz + 2), (Block<?>) sample, 0);
                    }
                } catch (Throwable t) {
                    Logger.warn("[probe20] water-adjacency setup failed: " + t);
                }



                try {
                    spawnP19(w, player, "EntityDeer", px + 3.0, standY + 1.0, pz + 6.0, false);
                    spawnP19(w, player, "EntityBunny", px - 3.0, standY + 1.0, pz + 6.0, false);
                } catch (Throwable t) {
                    Logger.warn("[probe20] MoC spawn failed: " + t);
                }


                p20Aim(player, px + 3.5, standY + 1.0, pz + 5.0);
                shot("p20_mobs");
                p20stage = 1;
                p20tick = 0;
                return;
            }
            if (p20stage == 1) {
                p20tick++;

                if (p20tick % 5 == 0) {
                    for (Object[] y : p20yaw) {
                        Object e = y[0];
                        float yaw = (float) doubleOf(e, "rotationYaw");
                        float last = (Float) y[1];
                        float d = Math.abs(yaw - last);
                        if (d > 360 - d) d = 360 - d;
                        if (d > 45) y[3] = (Integer) y[3] + 1;
                        y[1] = yaw;
                        y[2] = (Integer) y[2] + 1;
                    }
                }
                if (p20tick == 20) {

                    double cx0 = doubleOf(player, "x"), cz0 = doubleOf(player, "z");
                    p20Aim(player, cx0 - 4.0, p20standY + 1.5, cz0 + 4.0);
                }
                if (p20tick == 30) {
                    shot("p20_scene");
                    Logger.info("[probe20] scene shot taken");
                }
                if (p20tick == 40) {


                    try {
                        Object controller = null;
                        for (java.lang.reflect.Field f : mc.getClass().getDeclaredFields()) {
                            if (!f.getType().getName().endsWith("PlayerController")) continue;
                            f.setAccessible(true);
                            controller = f.get(mc);
                            break;
                        }
                        Object heldStack = player.getClass().getMethod("getHeldItem").invoke(player);
                        Class<?> stackCls = Class.forName("net.minecraft.core.item.ItemStack");
                        java.lang.reflect.Method useTile = controller.getClass().getMethod(
                                        "useOrPlaceItemStackOnTile",
                                        Class.forName("net.minecraft.core.entity.player.Player"),
                                        World.class, stackCls,
                                        Class.forName("net.minecraft.core.world.pos.TilePosc"),
                                        Class.forName("net.minecraft.core.util.helper.Side"),
                                        double.class, double.class);
                        Object out = useTile.invoke(controller, player, w, heldStack, p20candlePos,
                                        Side.BOTTOM, 0.0, 0.0);
                        Object now = w.getBlockType(p20candlePos);
                        Logger.warn("[probe20] candle after fire-striker click: use=" + out
                                        + " block=" + now + " (want CANDLE_LIT=" + p20candleLitBlock + ")");
                    } catch (Throwable t) {
                        Throwable c = t;
                        while (c instanceof java.lang.reflect.InvocationTargetException && c.getCause() != null) c = c.getCause();
                        StringBuilder tr = new StringBuilder(String.valueOf(c));
                        StackTraceElement[] st = c.getStackTrace();
                        for (int i = 0; i < Math.min(6, st.length); i++) tr.append("\n      at ").append(st[i]);
                        Logger.warn("[probe20] candle click failed: " + tr);
                    }
                }
                if (p20tick == 60) {
                    p20Aim(player, doubleOf(player, "x") - 4.0, p20standY + 1.5, doubleOf(player, "z") + 4.0);
                    shot("p20_lit");
                }
                if (p20tick == 75) {

                    p20Aim(player, doubleOf(player, "x") - 7.0, p20standY + 0.5, doubleOf(player, "z") - 7.0);
                    shot("p20_water");
                }
                if (p20tick == 85) {



                    try {
                        int wx = (int) doubleOf(player, "x") - 8, wz = (int) doubleOf(player, "z") - 8;
                        int by = p20standY;
                        int[][] nb = {{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}};
                        String[] names = {"E(+X)", "W(-X)", "UP", "DOWN", "S(+Z)", "N(-Z)"};
                        StringBuilder sb = new StringBuilder("[probe20] water-face brightness @ sample block:");
                        sb.append(" self=").append(w.getLightBrightness(new TilePos(wx, by, wz)));
                        for (int i = 0; i < 6; i++) {
                            TilePos p = new TilePos(wx + nb[i][0], by + nb[i][1], wz + nb[i][2]);
                            sb.append(' ').append(names[i]).append('=')
                                            .append(w.getLightBrightness(p))
                                            .append("(id=").append(w.getBlockId(p.x(), p.y(), p.z())).append(')');
                        }
                        Logger.warn(sb.toString());
                    } catch (Throwable t) {
                        Logger.warn("[probe20] brightness table failed: " + t);
                    }
                }
                if (p20tick >= 100) {
                    StringBuilder rep = new StringBuilder("[probe20] FINAL:");
                    for (Object[] y : p20yaw) {
                        Object e = y[0];
                        rep.append(' ').append(e.getClass().getSimpleName()).append(":jumps>45deg=")
                                        .append(y[3]).append('/').append(y[2]).append("ticks tex=")
                                        .append(com.legacybridge.bridge.LegacyEntityBridge.getEntityTexture(
                                                        (net.minecraft.core.entity.Mob) e));
                    }
                    Logger.warn(rep.toString());
                    shot("p20_final");
                    Logger.warn("[probe20] probe20 complete");
                    p20stage = 2;
                }
                return;
            }
        } catch (Throwable t) {
            Logger.error("[probe20] fatal: " + t, t);
            fail("probe20 crashed: " + t);
        }
    }
















    private static int p21stage = 0;
    private static int p21tick = 0;
    private static int p21standY;
    private static final List<Object[]> p21watch = new ArrayList<Object[]>();
    private static Object p21goat;
    private static Object p21loco;

    private static void probe21Tick(Object worldObj, Object player) {
        try {
            World w = (World) worldObj;
            if (p21stage == 0) {
                relocatePlayerToSurface(w, player);
                forceClearWeather(w);
                forceDay(w);
                double px = doubleOf(player, "x"), pz = doubleOf(player, "z");
                int standY = (int) Math.floor(doubleOf(player, "y"));
                p21standY = standY;
                Logger.info("[probe21] platform @ " + (int) px + "/" + standY + "/" + (int) pz);


                try {
                    Object gs = null;
                    for (java.lang.reflect.Field f : mc.getClass().getFields()) {
                        if (f.getType().getName().endsWith("GameSettings")) { gs = f.get(mc); break; }
                    }
                    if (gs == null) {
                        for (java.lang.reflect.Field f : mc.getClass().getDeclaredFields()) {
                            if (f.getType().getName().endsWith("GameSettings")) {
                                f.setAccessible(true); gs = f.get(mc); break;
                            }
                        }
                    }
                    Object opt = Class.forName("net.minecraft.client.option.GameSettings")
                                    .getField("MOB_VARIANTS").get(null);
                    java.lang.reflect.Field vf = opt.getClass().getField("value");
                    vf.setAccessible(true);
                    Logger.warn("[probe21] MOB_VARIANTS was " + vf.get(opt) + " -> forcing TRUE");
                    vf.set(opt, Boolean.TRUE);
                } catch (Throwable t) {
                    Logger.warn("[probe21] MOB_VARIANTS force failed: " + t);
                }






                ClassLoader knot = LegacyAutoTest.class.getClassLoader();
                for (double[] off : new double[][]{{4.0, 3.0}, {-4.0, 3.0}}) {
                    int bx = (int) (px + off[0]), bz = (int) (pz + off[1]);
                    for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) {
                        w.setBlockTypeData(new TilePos(bx + dx, standY - 1, bz + dz),
                                        Blocks.STONE, 0);
                        for (int dy = 0; dy <= 3; dy++)
                            w.setBlockTypeData(new TilePos(bx + dx, standY + dy, bz + dz), Blocks.AIR, 0);
                    }



                    for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++) {
                        if (Math.abs(dx) != 3 && Math.abs(dz) != 3) continue;
                        for (int dy = 0; dy < 3; dy++)
                            w.setBlockTypeData(new TilePos(bx + dx, standY + dy, bz + dz),
                                            Blocks.GLASS, 0);
                    }
                }
                try {
                    Class<?> gc = Class.forName("luke.cavecliff.entity.goat.MobGoat", true, knot);
                    java.lang.reflect.Constructor<?> ctor = null;
                    for (java.lang.reflect.Constructor<?> c : gc.getDeclaredConstructors()) {
                        if (c.getParameterTypes().length == 1 && c.getParameterTypes()[0].isInstance(w)) ctor = c;
                    }
                    ctor.setAccessible(true);
                    Object goat = ctor.newInstance(w);
                    setEntityPos(goat, px + 4.0, standY + 1.0, pz + 3.0);
                    w.getClass().getMethod("entityJoinedWorld",
                                    Class.forName("net.minecraft.core.entity.Entity")).invoke(w, goat);
                    p21goat = goat;






                    com.legacybridge.bridge.LegacyBTA73Bridge.applyEntityTex73ForProbe(
                                    (net.minecraft.core.entity.Mob) goat);
                    Object tex = goat.getClass().getMethod("getEntityTexture").invoke(goat);
                    boolean texOk = String.valueOf(tex).contains("goat_mountain/");
                    boolean texBytes = false;
                    try {
                        texBytes = goat.getClass().getClassLoader()
                                        .getResource(String.valueOf(tex).substring(1)) != null;
                    } catch (Throwable ignored) {
                    }
                    boolean anyHas = false, servesFile = false;
                    try {
                        Object tpl = mc.getClass().getField("texturePackList").get(mc);
                        anyHas = (Boolean) tpl.getClass().getMethod("anyHasFile", String.class)
                                        .invoke(tpl, tex);
                        Object tm = null;
                        for (java.lang.reflect.Field f : mc.getClass().getFields()) {
                            if (f.getType().getName().endsWith("TextureManager")) { tm = f.get(mc); break; }
                        }
                        if (tm != null) {
                            Object t = tm.getClass().getMethod("loadTexture", String.class).invoke(tm, tex);
                            servesFile = t != null && t.getClass().getSimpleName().equals("TextureFile");
                        }
                    } catch (Throwable tt) {
                        Logger.warn("[probe21] chain diag failed: " + tt);
                    }
                    Logger.warn("[probe21] goat tex chain (manual basePath): " + tex
                                    + " slashForm=" + texOk + " resourceBytes=" + texBytes
                                    + " anyHasFile=" + anyHas + " servesTextureFile=" + servesFile
                                    + " (want slash/bytes/anyHas/serves = true)");
                    p21watch.add(new Object[]{goat, 0f, 0f, 0, 0, 0.0, px + 4.0, 0.0, pz + 3.0});
                } catch (Throwable t) {
                    Logger.warn("[probe21] goat spawn failed: " + t);
                }
                try {
                    Class<?> cc = Class.forName("net.minecraft.core.entity.animal.MobCow", true, knot);
                    java.lang.reflect.Constructor<?> ctor = null;
                    for (java.lang.reflect.Constructor<?> c : cc.getDeclaredConstructors()) {
                        if (c.getParameterTypes().length == 1 && c.getParameterTypes()[0].isInstance(w)) ctor = c;
                    }
                    ctor.setAccessible(true);
                    Object cow = ctor.newInstance(w);
                    setEntityPos(cow, px - 4.0, standY + 1.0, pz + 3.0);
                    w.getClass().getMethod("entityJoinedWorld",
                                    Class.forName("net.minecraft.core.entity.Entity")).invoke(w, cow);
                    p21watch.add(new Object[]{cow, 0f, 0f, 0, 0, 0.0, px - 4.0, 0.0, pz + 3.0});
                } catch (Throwable t) {
                    Logger.warn("[probe21] cow control spawn failed: " + t);
                }


                try {
                    ClassLoader cl = LegacyAutoTest.class.getClassLoader();
                    Class<?> blocks = Class.forName("luke.cavecliff.block.CaveCliffBlocks", true, cl);
                    Object ds = blocks.getField("DRIPLEAF_SMALL").get(null);
                    Object moss = blocks.getField("BLOCK_MOSS").get(null);
                    int dsId = (Integer) ds.getClass().getMethod("id").invoke(ds);
                    Object logic = ((net.minecraft.core.block.Block<?>) ds).getLogic();
                    Class<?> ffC = Class.forName("net.minecraft.core.world.generate.feature.WorldFeatureFlowers");



                    int sx = (int) px + 10, sz = (int) pz + 10;
                    for (int dx = -4; dx <= 4; dx++) for (int dz = -4; dz <= 4; dz++) {
                        w.setBlockTypeData(new TilePos(sx + dx, standY - 1, sz + dz),
                                        net.minecraft.core.block.Blocks.GRASS, 0);
                        for (int dy = 0; dy <= 2; dy++)
                            w.setBlockTypeData(new TilePos(sx + dx, standY + dy, sz + dz), Blocks.AIR, 0);
                    }

                    boolean mayGrassDirect = (Boolean) logic.getClass()
                                    .getMethod("mayPlaceOn", net.minecraft.core.block.Block.class)
                                    .invoke(logic, w.getBlockType(new TilePos(sx, standY - 1, sz)));
                    boolean mayMossDirect = (Boolean) logic.getClass()
                                    .getMethod("mayPlaceOn", net.minecraft.core.block.Block.class)
                                    .invoke(logic, moss);
                    Logger.warn("[probe21] dripleaf mayPlaceOn: grass=" + mayGrassDirect
                                    + " moss=" + mayMossDirect + " (want true/true - migrated override live)");
                    java.util.Random rnd = new java.util.Random(777);
                    Object ffSurf = ffC.getConstructor(int.class, int.class, boolean.class)
                                    .newInstance(dsId, 64, false);
                    boolean placedSurf = (Boolean) ffC.getMethod("place", World.class,
                                    java.util.Random.class, int.class, int.class, int.class)
                                    .invoke(ffSurf, w, rnd, sx, standY, sz);
                    int surfCount = countBlocks(w, dsId, sx, standY, sz, 10, 3, 10);
                    Logger.warn("[probe21] dripleaf feature @ grass surface (sky): placed=" + placedSurf
                                    + " count=" + surfCount + " (want 0/0)");


                    int uy = Math.max(4, standY - 14);
                    for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++) {
                        for (int dy = 0; dy <= 3; dy++) {
                            w.setBlockTypeData(new TilePos((int) px + 16 + dx, uy + dy, (int) pz - 16 + dz),
                                            Blocks.AIR, 0);
                        }
                        w.setBlockTypeData(new TilePos((int) px + 16 + dx, uy - 1, (int) pz - 16 + dz),
                                        (Block<?>) moss, 0);
                    }
                    rnd = new java.util.Random(888);
                    Object ffCave = ffC.getConstructor(int.class, int.class, boolean.class)
                                    .newInstance(dsId, 64, false);
                    boolean placedCave = (Boolean) ffC.getMethod("place", World.class,
                                    java.util.Random.class, int.class, int.class, int.class)
                                    .invoke(ffCave, w, rnd, (int) px + 16, uy, (int) pz - 16);
                    int caveCount = countBlocks(w, dsId, (int) px + 16, uy, (int) pz - 16, 8, 3, 8);
                    Logger.warn("[probe21] dripleaf feature @ moss chamber (no sky): placed=" + placedCave
                                    + " count=" + caveCount + " (want true/>=1)");



                    int gx = (int) px + 6, gz = (int) pz - 4;
                    w.setBlockTypeData(new TilePos(gx, standY - 1, gz),
                                    net.minecraft.core.block.Blocks.GRASS, 0);
                    w.setBlockTypeData(new TilePos(gx, standY, gz), Blocks.AIR, 0);
                    Object grassSpot = w.getBlockType(new TilePos(gx, standY - 1, gz));
                    boolean mayGrass = (Boolean) logic.getClass().getMethod("canPlaceAt",
                                    World.class, Class.forName("net.minecraft.core.world.pos.TilePosc"))
                                    .invoke(logic, w, new TilePos(gx, standY, gz));
                    Logger.warn("[probe21] dripleaf canPlaceAt on grass: " + mayGrass
                                    + " (want true - mod allows player placement; ground under="
                                    + grassSpot + ")");


                    w.setBlockTypeData(new TilePos(gx, standY, gz), (Block<?>) ds, 0);
                } catch (Throwable t) {
                    Logger.warn("[probe21] dripleaf audit failed: " + t);
                }


                try {
                    spawnP19(w, player, "EntityMinecartBis", px + 2.0, standY + 1.5, pz + 7.0, false);
                    for (Object e : com.legacybridge.LegacyEntityRegistry.entities()) {
                        Class<?> c = (Class<?>) e.getClass().getField("entityClass").get(e);
                        if (c != null && c.getSimpleName().equals("EntityMinecartBis")) {
                            p21loco = c;
                            break;
                        }
                    }
                    if (p21loco != null) {


                        org.joml.primitives.AABBd box = new org.joml.primitives.AABBd(
                                        px - 12, standY - 6, pz - 12, px + 12, standY + 12, pz + 12);
                        for (Object e : w.getEntitiesWithinAABB(
                                        (Class) Class.forName("net.minecraft.core.entity.Entity"), box)) {
                            if (e.getClass().getSimpleName().equals("EntityMinecartBis")) {
                                boolean legacy = com.legacybridge.bridge.LegacyEntityBridge.isLegacyEntity(e);
                                Logger.warn("[probe21] train " + e.getClass().getName()
                                                + " isLegacyEntity=" + legacy + " (want true -> R consumed, train GUI owns it)");
                                break;
                            }
                        }
                        Logger.warn("[probe21] train class loader: "
                                        + ((Class<?>) p21loco).getClassLoader()
                                        + " (LegacyClassLoader = b1.7.3 path)");
                    } else {
                        Logger.warn("[probe21] EntityMinecartBis not registered - train check skipped");
                    }
                } catch (Throwable t) {
                    Logger.warn("[probe21] train check failed: " + t);
                }

                p20Aim(player, px + 4.0, standY + 1.0, pz + 3.0);
                shot("p21_goat_1");
                p21stage = 1;
                p21tick = 0;
                return;
            }
            if (p21stage == 1) {
                p21tick++;

                if (p21tick % 5 == 0) {
                    for (Object[] y : p21watch) {
                        Object e = y[0];
                        float yaw = (float) doubleOf(e, "yRot");
                        float body = (float) doubleOf(e, "yBodyRot");
                        double ex = doubleOf(e, "x"), ez = doubleOf(e, "z");
                        Logger.info("[probe21] sample t" + p21tick + " " + e.getClass().getSimpleName()
                                        + " x=" + String.format("%.2f", ex) + " z=" + String.format("%.2f", ez)
                                        + " yaw=" + String.format("%.0f", yaw)
                                        + " body=" + String.format("%.0f", body));
                        float dy = Math.abs(yaw - (Float) y[1]);
                        if (dy > 360 - dy) dy = 360 - dy;
                        float db = Math.abs(body - (Float) y[2]);
                        if (db > 360 - db) db = 360 - db;
                        if ((Integer) y[3] >= 0 && dy > 45) y[3] = (Integer) y[3] + 1;
                        if ((Integer) y[4] >= 0 && db > 45) y[4] = (Integer) y[4] + 1;
                        y[5] = (Double) y[5] + Math.abs(ex - (Double) y[6]);
                        y[7] = (Double) y[7] + Math.abs(ez - (Double) y[8]);
                        y[1] = yaw;
                        y[2] = body;
                        y[6] = ex;
                        y[8] = ez;
                    }
                }
                if (p21tick == 30) {
                    shot("p21_goat_2");


                    try {
                        Object goat = p21goat;
                        if (goat != null) {
                            Object tex = goat.getClass().getMethod("getEntityTexture").invoke(goat);
                            boolean texOk = String.valueOf(tex).contains("goat_mountain/");
                            boolean texBytes = goat.getClass().getClassLoader()
                                            .getResource(String.valueOf(tex).substring(1)) != null;
                            Logger.warn("[probe21] goat tex AFTER RENDER: " + tex
                                            + " slashForm=" + texOk + " resourceBytes=" + texBytes);
                        }
                    } catch (Throwable t) {
                        Logger.warn("[probe21] late tex check failed: " + t);
                    }
                }
                if (p21tick == 45) {

                    double px = doubleOf(player, "x"), pz = doubleOf(player, "z");
                    p20Aim(player, px + 6.0, p21standY + 0.6, pz - 4.0);
                }
                if (p21tick == 58) {
                    shot("p21_dripleaf");
                }
                if (p21tick == 60) {



                    try {
                        Object goat = p21goat;
                        if (goat != null) {
                            Object tex = goat.getClass().getMethod("getEntityTexture").invoke(goat);
                            Logger.warn("[probe21] goat tex @t60: " + tex);
                            Object tpl = mc.getClass().getField("texturePackList").get(mc);
                            boolean anyHas = (Boolean) tpl.getClass().getMethod("anyHasFile", String.class).invoke(tpl, tex);
                            boolean clRes = goat.getClass().getClassLoader()
                                            .getResource(String.valueOf(tex).substring(1)) != null;
                            Object tm = null;
                            for (java.lang.reflect.Field f : mc.getClass().getFields()) {
                                if (f.getType().getName().endsWith("TextureManager")) { tm = f.get(mc); break; }
                            }
                            String served = "?";
                            if (tm != null) {
                                Object t = tm.getClass().getMethod("loadTexture", String.class).invoke(tm, tex);
                                served = t == null ? "null" : t.getClass().getSimpleName();
                            }
                            Logger.warn("[probe21] tex chain: anyHasFile=" + anyHas
                                            + " classloaderResource=" + clRes
                                            + " textureManagerServes=" + served
                                            + " (want true/true/TextureFile)");
                        }
                    } catch (Throwable t) {
                        Logger.warn("[probe21] t60 tex chain failed: " + t);
                    }
                    shot("p21_goat_3");
                }
                if (p21tick >= 100) {
                    StringBuilder rep = new StringBuilder("[probe21] FINAL:");
                    for (Object[] y : p21watch) {
                        Object e = y[0];
                        rep.append(' ').append(e.getClass().getSimpleName())
                                        .append(":yawJumps>45=").append(y[3])
                                        .append(" bodyJumps>45=").append(y[4])
                                        .append(" travel=").append(String.format("%.1f", (Double) y[5] + (Double) y[7]))
                                        .append(" pos=").append(String.format("%.1f/%.1f", doubleOf(e, "x"), doubleOf(e, "z")))
                                        .append(" blocks/100t");
                    }
                    Logger.warn(rep.toString());
                    shot("p21_final");
                    Logger.warn("[probe21] probe21 complete");
                    p21stage = 2;
                    p21tick = 0;
                    return;
                }
                return;
            }
            if (p21stage == 2) {




                p21tick++;
                if (p21tick == 600) {
                    double px = doubleOf(player, "x"), pz = doubleOf(player, "z");
                    p20Aim(player, px + 4.0, p21standY + 1.0, pz + 3.0);
                }
                if (p21tick == 620 || p21tick == 1200 || p21tick == 1800) {
                    shot("p21_late_" + p21tick);
                    Object tex = null;
                    try {
                        if (p21goat != null) {
                            tex = p21goat.getClass().getMethod("getEntityTexture").invoke(p21goat);
                        }
                    } catch (Throwable ignored) {
                    }
                    Logger.warn("[probe21] late t" + p21tick + " probe-goat tex=" + tex);
                }
                if (p21tick > 1900) {
                    p21stage = 3;
                }
                return;
            }
        } catch (Throwable t) {
            Logger.error("[probe21] fatal: " + t, t);
            fail("probe21 crashed: " + t);
        }
    }

    private static int countBlocks(World w, int id, int cx, int cy, int cz, int rx, int ry, int rz) {
        int n = 0;
        for (int dx = -rx; dx <= rx; dx++) for (int dy = -ry; dy <= ry; dy++) for (int dz = -rz; dz <= rz; dz++) {
            if (w.getBlockId(cx + dx, cy + dy, cz + dz) == id) n++;
        }
        return n;
    }


    private static void p20Aim(Object player, double tx, double ty, double tz) {
        try {
            double ex = doubleOf(player, "x"), ey = doubleOf(player, "y") + 1.62, ez = doubleOf(player, "z");
            double dx = tx - ex, dz = tz - ez;
            float yaw = (float) (Math.toDegrees(Math.atan2(dx, dz)));
            double dh = Math.sqrt(dx * dx + dz * dz);
            float pitch = (float) Math.toDegrees(Math.atan2(ey - ty, dh));
            for (String f : new String[]{"yRot", "yRotO"}) {
                try { player.getClass().getField(f).setFloat(player, yaw); } catch (Throwable ignored) { }
            }
            for (String f : new String[]{"xRot", "xRotO"}) {
                try { player.getClass().getField(f).setFloat(player, pitch); } catch (Throwable ignored) { }
            }
            Logger.info("[probe20] camera aimed at " + (int) tx + "/" + (int) ty + "/" + (int) tz
                            + " (yaw=" + String.format("%.0f", yaw) + " pitch=" + String.format("%.0f", pitch) + ")");
        } catch (Throwable t) {
            Logger.warn("[probe20] aim failed: " + t);
        }
    }

    private static void spawnP19(World w, Object player, String clsName, double x, double y, double z,
            boolean traced) {
        try {
            Class<?> entityClass = null;
            for (Object e : com.legacybridge.LegacyEntityRegistry.entities()) {
                Class<?> c = (Class<?>) e.getClass().getField("entityClass").get(e);
                if (c != null && c.getSimpleName().equals(clsName)) {
                    entityClass = c;
                    break;
                }
            }
            if (entityClass == null) {
                Logger.warn("[probe19] " + clsName + " not registered - skipped");
                return;
            }
            Class<?> spawnCls = entityClass;
            if (traced) {
                spawnCls = genTraced(w, entityClass, clsName);
                if (spawnCls == null) spawnCls = entityClass;
            }
            java.lang.reflect.Constructor<?> ctor = null;
            for (java.lang.reflect.Constructor<?> c : spawnCls.getDeclaredConstructors()) {
                Class<?>[] pt = c.getParameterTypes();
                if (pt.length == 1 && pt[0].isInstance(w)) {
                    ctor = c;
                    break;
                }
            }
            if (ctor == null) throw new IllegalStateException("no world ctor on " + spawnCls);
            ctor.setAccessible(true);
            Object ent = ctor.newInstance(w);
            setEntityPos(ent, x, y, z);
            java.lang.reflect.Method spawn = w.getClass().getMethod("entityJoinedWorld",
                    Class.forName("net.minecraft.core.entity.Entity"));
            Object ok = spawn.invoke(w, ent);
            p19ents.add(new Object[]{clsName, ent, p19Health(ent), Boolean.FALSE, Boolean.FALSE, -1});
            Logger.info("[probe19] spawned " + (traced ? "TRACED " : "plain ") + clsName
                    + " (" + spawnCls.getName() + ", join=" + ok + ") @ "
                    + (int) x + "/" + (int) y + "/" + (int) z);
        } catch (Throwable t) {
            Throwable c = t.getCause();
            StringBuilder sb = new StringBuilder("[probe19] spawn " + clsName + " FAILED: " + t);
            int d = 0;
            while (c != null && d++ < 5) {
                sb.append(" / caused by ").append(c);
                c = c.getCause();
            }
            Logger.error(sb.toString(), t);
        }
    }



    private static Class<?> genTraced(World w, Class<?> modClass, String tag) {
        try {
            if (!(modClass.getClassLoader() instanceof com.legacybridge.LegacyClassLoader)) {
                Logger.warn("[probe19] " + tag + " not on LegacyClassLoader - plain spawn");
                return null;
            }
            Class<?> entCls = Class.forName("net.minecraft.core.entity.Entity");
            Class<?> dmgCls = Class.forName("net.minecraft.core.util.helper.DamageType");
            boolean hasDeath, hasHurt, hasDamage, hasRemove;
            try {
                modClass.getMethod("onDeath", entCls);
                hasDeath = true;
            } catch (Throwable t) {
                hasDeath = false;
            }
            try {
                modClass.getMethod("hurt", entCls, int.class, dmgCls);
                hasHurt = true;
            } catch (Throwable t) {
                hasHurt = false;
            }
            try {
                modClass.getMethod("damageEntity", int.class, dmgCls);
                hasDamage = true;
            } catch (Throwable t) {
                hasDamage = false;
            }
            try {
                modClass.getMethod("remove");
                hasRemove = true;
            } catch (Throwable t) {
                hasRemove = false;
            }
            String name = tag + "P19";
            String superI = modClass.getName().replace('.', '/');
            org.objectweb.asm.ClassWriter cw = new org.objectweb.asm.ClassWriter(0);
            cw.visit(49, org.objectweb.asm.Opcodes.ACC_PUBLIC, name, null, superI, null);

            org.objectweb.asm.MethodVisitor mv = cw.visitMethod(org.objectweb.asm.Opcodes.ACC_PUBLIC,
                    "<init>", "(Lnet/minecraft/core/world/World;)V", null, null);
            mv.visitCode();
            mv.visitVarInsn(org.objectweb.asm.Opcodes.ALOAD, 0);
            mv.visitVarInsn(org.objectweb.asm.Opcodes.ALOAD, 1);
            mv.visitMethodInsn(org.objectweb.asm.Opcodes.INVOKESPECIAL, superI, "<init>",
                    "(Lnet/minecraft/core/world/World;)V", false);
            mv.visitInsn(org.objectweb.asm.Opcodes.RETURN);
            mv.visitMaxs(2, 2);
            mv.visitEnd();
            if (hasDeath) {
                mv = cw.visitMethod(org.objectweb.asm.Opcodes.ACC_PUBLIC, "onDeath",
                        "(Lnet/minecraft/core/entity/Entity;)V", null, null);
                mv.visitCode();
                mv.visitLdcInsn(tag);
                mv.visitVarInsn(org.objectweb.asm.Opcodes.ALOAD, 0);
                mv.visitVarInsn(org.objectweb.asm.Opcodes.ALOAD, 1);
                mv.visitMethodInsn(org.objectweb.asm.Opcodes.INVOKESTATIC,
                        "com/legacybridge/client/LegacyProbeLog", "onDeath",
                        "(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V", false);
                mv.visitVarInsn(org.objectweb.asm.Opcodes.ALOAD, 0);
                mv.visitVarInsn(org.objectweb.asm.Opcodes.ALOAD, 1);
                mv.visitMethodInsn(org.objectweb.asm.Opcodes.INVOKESPECIAL, superI, "onDeath",
                        "(Lnet/minecraft/core/entity/Entity;)V", false);
                mv.visitInsn(org.objectweb.asm.Opcodes.RETURN);
                mv.visitMaxs(3, 2);
                mv.visitEnd();
            }
            if (hasHurt) {
                mv = cw.visitMethod(org.objectweb.asm.Opcodes.ACC_PUBLIC, "hurt",
                        "(Lnet/minecraft/core/entity/Entity;ILnet/minecraft/core/util/helper/DamageType;)Z",
                        null, null);
                mv.visitCode();
                mv.visitLdcInsn(tag);
                mv.visitVarInsn(org.objectweb.asm.Opcodes.ALOAD, 0);
                mv.visitVarInsn(org.objectweb.asm.Opcodes.ALOAD, 1);
                mv.visitVarInsn(org.objectweb.asm.Opcodes.ILOAD, 2);
                mv.visitVarInsn(org.objectweb.asm.Opcodes.ALOAD, 3);
                mv.visitMethodInsn(org.objectweb.asm.Opcodes.INVOKESTATIC,
                        "com/legacybridge/client/LegacyProbeLog", "onHurt",
                        "(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;ILjava/lang/Object;)V", false);
                mv.visitVarInsn(org.objectweb.asm.Opcodes.ALOAD, 0);
                mv.visitVarInsn(org.objectweb.asm.Opcodes.ALOAD, 1);
                mv.visitVarInsn(org.objectweb.asm.Opcodes.ILOAD, 2);
                mv.visitVarInsn(org.objectweb.asm.Opcodes.ALOAD, 3);
                mv.visitMethodInsn(org.objectweb.asm.Opcodes.INVOKESPECIAL, superI, "hurt",
                        "(Lnet/minecraft/core/entity/Entity;ILnet/minecraft/core/util/helper/DamageType;)Z", false);
                mv.visitInsn(org.objectweb.asm.Opcodes.IRETURN);
                mv.visitMaxs(5, 4);
                mv.visitEnd();
            }
            if (hasDamage) {
                mv = cw.visitMethod(org.objectweb.asm.Opcodes.ACC_PUBLIC, "damageEntity",
                        "(ILnet/minecraft/core/util/helper/DamageType;)V", null, null);
                mv.visitCode();
                mv.visitLdcInsn(tag);
                mv.visitVarInsn(org.objectweb.asm.Opcodes.ALOAD, 0);
                mv.visitVarInsn(org.objectweb.asm.Opcodes.ILOAD, 1);
                mv.visitVarInsn(org.objectweb.asm.Opcodes.ALOAD, 2);
                mv.visitMethodInsn(org.objectweb.asm.Opcodes.INVOKESTATIC,
                        "com/legacybridge/client/LegacyProbeLog", "onDamage",
                        "(Ljava/lang/String;Ljava/lang/Object;ILjava/lang/Object;)V", false);
                mv.visitVarInsn(org.objectweb.asm.Opcodes.ALOAD, 0);
                mv.visitVarInsn(org.objectweb.asm.Opcodes.ILOAD, 1);
                mv.visitVarInsn(org.objectweb.asm.Opcodes.ALOAD, 2);
                mv.visitMethodInsn(org.objectweb.asm.Opcodes.INVOKESPECIAL, superI, "damageEntity",
                        "(ILnet/minecraft/core/util/helper/DamageType;)V", false);
                mv.visitInsn(org.objectweb.asm.Opcodes.RETURN);
                mv.visitMaxs(4, 3);
                mv.visitEnd();
            }
            if (hasRemove) {
                mv = cw.visitMethod(org.objectweb.asm.Opcodes.ACC_PUBLIC, "remove", "()V", null, null);
                mv.visitCode();
                mv.visitLdcInsn(tag);
                mv.visitVarInsn(org.objectweb.asm.Opcodes.ALOAD, 0);
                mv.visitMethodInsn(org.objectweb.asm.Opcodes.INVOKESTATIC,
                        "com/legacybridge/client/LegacyProbeLog", "onRemove",
                        "(Ljava/lang/String;Ljava/lang/Object;)V", false);
                mv.visitVarInsn(org.objectweb.asm.Opcodes.ALOAD, 0);
                mv.visitMethodInsn(org.objectweb.asm.Opcodes.INVOKESPECIAL, superI, "remove", "()V", false);
                mv.visitInsn(org.objectweb.asm.Opcodes.RETURN);
                mv.visitMaxs(2, 1);
                mv.visitEnd();
            }
            cw.visitEnd();
            byte[] bytes = cw.toByteArray();
            return ((com.legacybridge.LegacyClassLoader) modClass.getClassLoader())
                    .defineProbeClass(name, bytes);
        } catch (Throwable t) {
            Logger.warn("[probe19] traced generation failed for " + tag + ": " + t
                    + " - falling back to plain spawn");
            return null;
        }
    }

    private static int p19Health(Object e) {
        try {
            Object h = e.getClass().getMethod("getHealth").invoke(e);
            return h instanceof Number ? ((Number) h).intValue() : -1;
        } catch (Throwable t) {
            return -1;
        }
    }

    private static boolean p19Flag(Object e, String f) {
        try {
            return e.getClass().getField(f).getBoolean(e);
        } catch (Throwable t) {
            return false;
        }
    }

    private static boolean p19Removed(Object e) {
        try {
            return (Boolean) e.getClass().getMethod("isRemoved").invoke(e);
        } catch (Throwable t) {
            return false;
        }
    }

    private static String p19Pos(Object e) {
        try {
            return (int) doubleOf(e, "x") + "/" + (int) doubleOf(e, "y") + "/" + (int) doubleOf(e, "z");
        } catch (Throwable t) {
            return "?";
        }
    }





















    private static int p22stage = 0;
    private static int p22tick = 0;
    private static int p22standY;
    private static double p22px, p22pz;
    private static final List<Object[]> p22watch = new ArrayList<Object[]>();
    private static Object p22train;
    private static int p22flameSeen;


    private static int p22baseTicks = -1;


    private static final double[][] p22Aims = new double[4][];

    private static void p22RenderDiag(Object worldObj, Object player, String when) {
        try {
            Object disp = null;
            try {
                Class<?> dcls = Class.forName("net.minecraft.client.render.EntityRendererDispatcher");
                disp = dcls.getField("instance").get(null);
            } catch (Throwable t) {
                for (java.lang.reflect.Field f : mc.getClass().getDeclaredFields()) {
                    if (f.getType().getName().endsWith("EntityRendererDispatcher")) {
                        f.setAccessible(true); disp = f.get(mc); break;
                    }
                }
            }
            StringBuilder sb = new StringBuilder("[probe22] renderDiag(" + when + "):");
            for (Object[] y : p22watch) {
                Object e = y[0];
                String rcls = "?";
                try {
                    Object r = disp.getClass().getMethod("getRenderer",
                                    Class.forName("net.minecraft.core.entity.Entity"))
                                    .invoke(disp, e);
                    rcls = r == null ? "null" : r.getClass().getSimpleName();
                } catch (Throwable t) {
                    rcls = "err:" + t.getClass().getSimpleName();
                }
                int tc = ((Integer) e.getClass().getField("tickCount").get(e)).intValue();
                sb.append(' ').append(e.getClass().getSimpleName())
                        .append("[").append(rcls)
                        .append("]@(").append(String.format("%.1f", doubleOf(e, "x")))
                        .append(',').append(String.format("%.1f", doubleOf(e, "y")))
                        .append(',').append(String.format("%.1f", doubleOf(e, "z")))
                        .append(") tick=").append(tc);
            }
            Logger.warn(sb.toString());
            try {
                Class<?> adp = Class.forName("com.legacybridge.bridge.LegacyBTA73Bridge$Legacy73ModelAdapter",
                                true, LegacyAutoTest.class.getClassLoader());
                Logger.warn("[probe22] adapter stats(" + when + "): renderCalls="
                                + adp.getField("RENDER_CALLS").get(null)
                                + " lastGlVertices=" + adp.getField("LAST_GL_VERTICES").get(null));
            } catch (Throwable ignored) {
            }
        } catch (Throwable t) {
            Logger.warn("[probe22] renderDiag failed: " + t);
        }
    }










    private static int p23stage = 0;
    private static int p23tick = 0;
    private static int p23standY;
    private static double p23px, p23pz;
    private static final List<Object[]> p23watch = new ArrayList<Object[]>();







    private static int p24stage = 0;
    private static int p24tick = 0;
    private static int p24standY;
    private static double p24px, p24pz;
    private static Object p24pig;
    private static Object p24zep;
    private static double p24zepY0;

    private static void probe24Tick(Object worldObj, Object player) {
        try {
            World w = (World) worldObj;
            ClassLoader knot = LegacyAutoTest.class.getClassLoader();
            ClassLoader ccCl = null;
            try {
                ccCl = Class.forName("luke.cavecliff.CaveCliffMod", true, knot).getClassLoader();
            } catch (Throwable ignored) {
            }
            if (p24stage == 0) {
                relocatePlayerToSurface(w, player);
                forceClearWeather(w);
                forceDay(w);
                p24px = doubleOf(player, "x");
                p24pz = doubleOf(player, "z");
                p24standY = (int) Math.floor(doubleOf(player, "y"));
                Logger.warn("[probe24] platform @ " + (int) p24px + "/" + p24standY + "/" + (int) p24pz);
                for (int dx = -8; dx <= 12; dx++) for (int dz = -8; dz <= 8; dz++) {
                    w.setBlockTypeData(new TilePos((int) p24px + dx, p24standY - 1, (int) p24pz + dz), Blocks.STONE, 0);
                    for (int dy = 0; dy <= 6; dy++)
                        w.setBlockTypeData(new TilePos((int) p24px + dx, p24standY + dy, (int) p24pz + dz), Blocks.AIR, 0);
                }
                p24stage = 1;
                p24tick = 0;
                return;
            }

            if (p24stage == 1) {
                p24tick++;
                try {
                    Class<?> blocks = Class.forName("luke.cavecliff.block.CaveCliffBlocks", true, ccCl);
                    Object snow = blocks.getField("BLOCK_SNOW_POWDER").get(null);
                    int sx = (int) p24px - 4, sz = (int) p24pz - 4;

                    for (int dy = 0; dy < 3; dy++)
                        w.setBlockTypeData(new TilePos(sx, p24standY + dy, sz), (Block<?>) snow, 0);

                    Object logic = ((net.minecraft.core.block.Block<?>) snow).getLogic();
                    Object aabb = logic.getClass()
                                    .getMethod("getCollisionAABB",
                                                    net.minecraft.core.world.WorldSource.class,
                                                    net.minecraft.core.world.pos.TilePosc.class)
                                    .invoke(logic, w, new TilePos(sx, p24standY + 2, sz));
                    Logger.warn("[probe24] powder snow getCollisionAABB(8.0.1 path) = " + aabb
                                    + (aabb == null ? " (NULL = sinkable, CORRECT)" : " (NON-NULL = solid, WRONG)"));

                    p24pig = net.minecraft.core.entity.animal.MobPig.class.getConstructor(World.class).newInstance(w);
                    setEntityPos(p24pig, sx + 0.5, p24standY + 4.5, sz + 0.5);
                    w.getClass().getMethod("entityJoinedWorld",
                                    Class.forName("net.minecraft.core.entity.Entity")).invoke(w, p24pig);
                    Logger.warn("[probe24] pig dropped on powder snow @ y=" + p24standY + 4.5);
                } catch (Throwable t) {
                    Logger.warn("[probe24] powder snow setup failed: " + t);
                }
                p24stage = 2;
                p24tick = 0;
                return;
            }
            if (p24stage == 2) {
                p24tick++;
                if (p24tick == 100) {
                    double py = doubleOf(p24pig, "y");




                    boolean inside = py < p24standY + 3.5;
                    Logger.warn("[probe24] pig after 100t: y=" + String.format("%.2f", py)
                                    + " (start " + (p24standY + 4.5) + ") -> "
                                    + (inside ? "SUNK INTO SNOW (CORRECT)" : "standing on top (WRONG - no sinking)"));
                    p24stage = 3;
                    p24tick = 0;
                }
                return;
            }

            if (p24stage == 3) {
                try {
                    Class<?> blocks = Class.forName("luke.cavecliff.block.CaveCliffBlocks", true, ccCl);
                    Object leaf = blocks.getField("DRIPLEAF_BIG").get(null);
                    int gx = (int) p24px + 2, gz = (int) p24pz - 4;

                    w.setBlockTypeData(new TilePos(gx, p24standY - 1, gz), Blocks.GRASS, 0);
                    w.setBlockTypeData(new TilePos(gx, p24standY, gz), Blocks.AIR, 0);
                    Object logic = ((net.minecraft.core.block.Block<?>) leaf).getLogic();

                    StringBuilder mm = new StringBuilder("[probe24] dripleaf logic methods:");
                    for (java.lang.reflect.Method m : logic.getClass().getDeclaredMethods()) {
                        if (m.getName().contains("ollision") || m.getName().contains("lace")) {
                            mm.append(' ').append(m.getName()).append(m.getParameterTypes().length);
                        }
                    }
                    Logger.warn(mm.toString());

                    try {
                        Object direct = logic.getClass()
                                        .getMethod("getCollisionBoundingBoxFromPool",
                                                        net.minecraft.core.world.WorldSource.class,
                                                        int.class, int.class, int.class)
                                        .invoke(logic, w, gx, p24standY, gz);
                        Logger.warn("[probe24] dripleaf direct getCollisionBoundingBoxFromPool = " + direct);
                    } catch (Throwable t) {
                        Logger.warn("[probe24] dripleaf direct collision call failed: " + t);
                    }
                    boolean canGrass;
                    try {
                        Object r = logic.getClass()
                                        .getMethod("canPlaceAt", net.minecraft.core.world.World.class,
                                                        net.minecraft.core.world.pos.TilePosc.class)
                                        .invoke(logic, w, new TilePos(gx, p24standY, gz));
                        canGrass = r instanceof Boolean && (Boolean) r;
                    } catch (NoSuchMethodException e) {
                        canGrass = false;
                    }

                    int wx = (int) p24px + 4, wz = (int) p24pz - 4;
                    w.setBlockTypeData(new TilePos(wx, p24standY - 1, wz),
                                    net.minecraft.core.block.Blocks.FLUID_WATER_STILL, 0);
                    w.setBlockTypeData(new TilePos(wx, p24standY, wz), Blocks.AIR, 0);
                    boolean canWater;
                    try {
                        Object r = logic.getClass()
                                        .getMethod("canPlaceAt", net.minecraft.core.world.World.class,
                                                        net.minecraft.core.world.pos.TilePosc.class)
                                        .invoke(logic, w, new TilePos(wx, p24standY, wz));
                        canWater = r instanceof Boolean && (Boolean) r;
                    } catch (NoSuchMethodException e) {
                        canWater = false;
                    }

                    boolean placed = w.setBlockTypeData(new TilePos(gx, p24standY, gz), (Block<?>) leaf, 0);
                    Object coll = null;
                    try {
                        coll = logic.getClass()
                                        .getMethod("getCollisionAABB",
                                                        net.minecraft.core.world.WorldSource.class,
                                                        net.minecraft.core.world.pos.TilePosc.class)
                                        .invoke(logic, w, new TilePos(gx, p24standY, gz));
                    } catch (Throwable ignored) {
                    }
                    Logger.warn("[probe24] dripleaf: canPlaceAt(grass)=" + canGrass
                                    + " canPlaceAt(water)=" + canWater
                                    + " placedOnGrass=" + placed
                                    + " collisionAABB=" + coll
                                    + " (grass=true expected per user; collision NON-null expected)");

                    try {
                        Object own = logic.getClass()
                                        .getMethod("canPlaceBlockAt", net.minecraft.core.world.World.class,
                                                        int.class, int.class, int.class)
                                        .invoke(logic, w, gx, p24standY, gz);
                        Logger.warn("[probe24] dripleaf mod-own canPlaceBlockAt(grass) = " + own);
                    } catch (Throwable t) {
                        Logger.warn("[probe24] dripleaf mod-own canPlaceBlockAt failed: " + t);
                    }
                } catch (Throwable t) {
                    Logger.warn("[probe24] dripleaf test failed: " + t);
                }
                p24stage = 4;
                p24tick = 0;
                return;
            }

            if (p24stage == 4) {
                try {
                    Class<?> genCls = Class.forName("luke.cavecliff.world.WorldGenTreeShapeSwamp", true, ccCl);
                    int tx = (int) p24px + 6, tz = (int) p24pz + 2;

                    for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++)
                        w.setBlockTypeData(new TilePos(tx + dx, p24standY - 1, tz + dz), Blocks.DIRT, 0);

                    Object tree = genCls.getConstructor(int.class, int.class, int.class)
                                    .newInstance(net.minecraft.core.block.Blocks.LEAVES_OAK.id(),
                                                    net.minecraft.core.block.Blocks.LOG_OAK.id(), 0);



                    final java.util.List<String> rolls = java.util.Collections.synchronizedList(
                                    new java.util.ArrayList<String>());
                    try {
                        genCls.getField("treeRand").set(tree, new java.util.Random(42) {
                            @Override
                            public float nextFloat() {
                                float v = super.nextFloat();
                                if (rolls.size() < 24) rolls.add(String.format("%.3f%s", v, v < 0.3f ? "<VINE" : ""));
                                return v;
                            }
                        });
                        Logger.warn("[probe24] treeRand seeded (42, logging wrapper) - vine rolls now deterministic");
                    } catch (Throwable t) {
                        Logger.warn("[probe24] treeRand seed failed (not public?): " + t);
                    }









                    for (int att = 0; att < 3; att++) {
                        int ax = tx + att * 8, az = tz;


                        for (int dx = -4; dx <= 4; dx++) for (int dz = -4; dz <= 4; dz++) {
                            for (int dy = 126; dy <= 129; dy++)
                                w.setBlockTypeData(new TilePos(ax + dx, dy, az + dz), Blocks.AIR, 0);
                        }
                        w.setBlockTypeData(new TilePos(ax, 129, az), Blocks.DIRT, 0);
                        try {
                            Object r = genCls.getMethod("place", World.class, java.util.Random.class, int.class, int.class, int.class)
                                            .invoke(tree, w, new java.util.Random(1000 + att * 7), ax, p24standY, az);
                            Logger.warn("[probe24] swamp tree place()#" + att + " = " + r + " @ " + ax + "/" + az);
                        } catch (Throwable t) {
                            Logger.warn("[probe24] tree place#" + att + " failed: " + t);
                        }
                    }

                    int vines = 0, crownVines = 0, hangVines = 0, leaves = 0, logs = 0;
                    Class<?> blocksCls = Class.forName("luke.cavecliff.block.CaveCliffBlocks", true, ccCl);
                    Object vineBlock = blocksCls.getField("VINES").get(null);
                    int vid = ((net.minecraft.core.block.Block<?>) vineBlock).id();
                    int leavesId = net.minecraft.core.block.Blocks.LEAVES_OAK.id();
                    int logId = net.minecraft.core.block.Blocks.LOG_OAK.id();
                    int lowestVineY = 999;
                    int scanX0 = tx - 3, scanX1 = tx + 3 + 16;
                    java.util.Map<Integer, Integer> idHisto = new java.util.TreeMap<Integer, Integer>();


                    for (int dy = -4; dy <= 8; dy++) for (int dx = -4; dx <= 20; dx++) for (int dz = -4; dz <= 4; dz++) {
                        int y = p24standY + dy;
                        if (y < 1) continue;
                        int id = w.getBlockId(tx + dx, y, tz + dz);
                        Integer n = idHisto.get(id); idHisto.put(id, n == null ? 1 : n + 1);
                        if (id == vid) {
                            vines++;
                            if (dy >= 4) crownVines++;
                            else hangVines++;
                            if (dy < lowestVineY) lowestVineY = dy;
                        } else if (id == leavesId) leaves++;
                        else if (id == logId) logs++;
                    }
                    StringBuilder hs = new StringBuilder("[probe24] volume id histogram:");
                    for (java.util.Map.Entry<Integer, Integer> e2 : idHisto.entrySet())
                            hs.append(' ').append(e2.getKey()).append('x').append(e2.getValue());
                    Logger.warn(hs.toString());
                    Logger.warn("[probe24] tree scan: leaves=" + leaves + " logs=" + logs
                                    + " vines: total=" + vines + " crown(>=+4)=" + crownVines
                                    + " hanging(<+4)=" + hangVines + " lowestY=+" + lowestVineY
                                    + " (vines WITHIN the leaf layer = original mod behaviour; a vine at +0..+3 without one above = hanging chain)");


                    Logger.warn("[probe24] treeRand rolls (first 24): " + rolls
                                    + " nextFloat=" + String.format("%.3f", new java.util.Random(42).nextFloat()));
                    try {
                        Logger.warn("[probe24] setBlock73 bridge: calls="
                                        + com.legacybridge.bridge.Legacy73Compat.SETBLOCK73_CALLS
                                        + " lastId=" + com.legacybridge.bridge.Legacy73Compat.LAST_SETBLOCK73_ID
                                        + " lastX=" + com.legacybridge.bridge.Legacy73Compat.LAST_SETBLOCK73_X);
                    } catch (Throwable t) {
                        Logger.warn("[probe24] setBlock73 telemetry unreadable: " + t);
                    }
                    try {
                        StringBuilder nb = new StringBuilder("[probe24] histogram block names:");
                        for (java.util.Map.Entry<Integer, Integer> e2 : idHisto.entrySet()) {
                            if (e2.getKey() == 0) continue;
                            try {
                                Object blk = net.minecraft.core.block.Blocks.blocksList[e2.getKey()];
                                nb.append(' ').append(e2.getKey()).append('=').append(e2.getValue()).append('x')
                                                .append(blk == null ? "?" : blk.getClass().getMethod("getKey").invoke(blk));
                            } catch (Throwable ignored) {
                            }
                        }
                        Logger.warn(nb.toString());
                        Logger.warn("[probe24] VINES engine id=" + vid
                                        + " (engineHasBlock=" + (vid < net.minecraft.core.block.Blocks.blocksList.length
                                        && net.minecraft.core.block.Blocks.blocksList[vid] != null) + ")");
                    } catch (Throwable t) {
                        Logger.warn("[probe24] histogram names failed: " + t);
                    }

                    boolean grewDown = false;
                    outer:
                    for (int dy = 8; dy >= 1; dy--) for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++) {
                        if (w.getBlockId(tx + dx, p24standY + dy, tz + dz) == vid
                                        && w.getBlockId(tx + dx, p24standY + dy - 1, tz + dz) == 0) {
                            Object vlogic = ((net.minecraft.core.block.Block<?>) vineBlock).getLogic();
                            for (int i = 0; i < 200; i++) {
                                try {
                                    vlogic.getClass().getMethod("updateTick", World.class, int.class, int.class, int.class,
                                                    java.util.Random.class)
                                                    .invoke(vlogic, w, tx + dx, p24standY + dy, tz + dz, new java.util.Random());
                                } catch (Throwable ignored) {
                                }
                                if (w.getBlockId(tx + dx, p24standY + dy - 1, tz + dz) == vid) {
                                    grewDown = true;
                                    break outer;
                                }
                            }
                            break outer;
                        }
                    }
                    Logger.warn("[probe24] vine updateTick x200 grew down: " + grewDown);
                } catch (Throwable t) {
                    Logger.warn("[probe24] vines test failed: " + t);
                }
                p24stage = 5;
                p24tick = 0;
                return;
            }

            if (p24stage == 5) {
                try {


                    Class<?> zcls = null;
                    try {
                        for (Object reg : com.legacybridge.LegacyEntityRegistry.entities()) {
                            Class<?> c = (Class<?>) reg.getClass().getField("entityClass").get(reg);
                            if ("EntityZepplin".equals(c.getSimpleName())) { zcls = c; break; }
                        }
                    } catch (Throwable ignored) {
                    }
                    if (zcls == null) {

                        for (Object reg : com.legacybridge.LegacyEntityRegistry.entities()) {
                            Class<?> c = (Class<?>) reg.getClass().getField("entityClass").get(reg);
                            if (c.getSimpleName().startsWith("Entity")) {
                                try {
                                    zcls = Class.forName("EntityZepplin", true, c.getClassLoader());
                                    break;
                                } catch (Throwable ignored) {
                                }
                            }
                        }
                    }
                    if (zcls == null) throw new IllegalStateException("EntityZepplin class not found");
                    Object zep = zcls.getConstructor(net.minecraft.core.world.World.class).newInstance(w);
                    setEntityPos(zep, p24px, p24standY + 1.0, p24pz + 3);
                    w.getClass().getMethod("entityJoinedWorld",
                                    Class.forName("net.minecraft.core.entity.Entity")).invoke(w, zep);

                    try {
                        zcls.getField("fuel").setInt(zep, 1000);
                    } catch (Throwable ignored) {
                    }



                    boolean riding = false;
                    for (String vc : new String[]{"net.minecraft.core.world.IVehicle",
                                    "net.minecraft.core.entity.vehicle.IVehicle"}) {
                        try {
                            player.getClass().getMethod("startRiding", Class.forName(vc))
                                            .invoke(player, zep);
                            riding = true;
                            Logger.warn("[probe24] startRiding OK via " + vc);
                            break;
                        } catch (Throwable t) {
                            Logger.warn("[probe24] startRiding via " + vc + " failed: " + t);
                        }
                    }





                    int zx0 = (int) p24px - 10, zz0 = (int) p24pz + 8;
                    for (int dx = 0; dx < 7; dx++) for (int dz = 0; dz < 7; dz++) {
                        w.setBlockTypeData(new TilePos(zx0 + dx, 70, zz0 + dz), Blocks.STONE, 0);
                        for (int dy = 71; dy <= 79; dy++)
                            w.setBlockTypeData(new TilePos(zx0 + dx, dy, zz0 + dz), Blocks.AIR, 0);
                    }
                    setEntityPos(zep, zx0 + 3.5, 71.0, zz0 + 3.5);
                    setEntityPos(player, zx0 + 3.5, 71.0, zz0 + 5.5);
                    p24zep = zep;
                    p24zepY0 = doubleOf(zep, "y");
                    try {
                        boolean isClient = w.getClass().getField("isClientSide").getBoolean(w);
                        Logger.warn("[probe24] zepplin world.isClientSide=" + isClient
                                        + " (mod reads it via field_getters -> isRemote()=false, SP semantics)"
                                        + " riding=" + riding
                                        + " cl=" + zcls.getClassLoader());
                    } catch (Throwable t) {
                        Logger.warn("[probe24] isClientSide read failed: " + t);
                    }


                    try {
                        java.lang.reflect.Method tickM = null;
                        for (String nm : new String[]{"tick", "onUpdate", "w_"}) {
                            try { tickM = zcls.getMethod(nm); break; } catch (NoSuchMethodException ignored) { }
                        }
                        if (tickM != null) {
                            tickM.invoke(zep);
                            Logger.warn("[probe24] manual " + tickM.getName() + "(): yd="
                                            + String.format("%.4f", doubleOf(zep, "yd"))
                                            + " y=" + String.format("%.3f", doubleOf(zep, "y")));
                        } else {
                            Logger.warn("[probe24] NO tick/onUpdate/w_ method on " + zcls.getName());
                        }
                    } catch (Throwable t) {
                        Logger.warn("[probe24] manual tick failed: " + t);
                    }
                    Logger.warn("[probe24] zepplin relocated to y=71 pad for ascend test, fuel=" + safeFuel(zcls, zep));

                    zcls.getMethod("pressKey", int.class).invoke(zep, 0);
                    boolean altitude = zcls.getField("altitude").getBoolean(zep);
                    Logger.warn("[probe24] pressKey(0): altitude=" + altitude);
                    double yd = doubleOf(zep, "yd");
                    Logger.warn("[probe24] zepplin motionY right after pressKey = " + yd);
                } catch (Throwable t) {
                    Logger.warn("[probe24] zepplin setup failed: " + t);
                }
                p24stage = 6;
                p24tick = 0;
                return;
            }
            if (p24stage == 6) {
                p24tick++;
                if (p24tick % 20 == 0 && p24zep != null) {
                    try {


                        p24zep.getClass().getMethod("pressKey", int.class).invoke(p24zep, 0);
                        Logger.warn("[probe24] t=" + p24tick + " zepplin y=" + String.format("%.2f", doubleOf(p24zep, "y"))
                                        + " yd=" + String.format("%.4f", doubleOf(p24zep, "yd"))
                                        + " altitude=" + p24zep.getClass().getField("altitude").getBoolean(p24zep));
                    } catch (Throwable t) {
                        Logger.warn("[probe24] zepplin poll failed: " + t);
                    }
                }
                if (p24tick == 100) {
                    double dy = doubleOf(p24zep, "y") - p24zepY0;
                    Logger.warn("[probe24] ZEPPLIN RESULT: rose " + String.format("%.2f", dy)
                                    + " blocks in 100 ticks (want > 2 for a working ascend)");

                    if (dy < 0.5 && p24zep != null) {
                        try {
                            Class<?> zc = p24zep.getClass();
                            boolean alt = zc.getField("altitude").getBoolean(p24zep);
                            double yd = doubleOf(p24zep, "yd");
                            double posY = doubleOf(p24zep, "y");
                            Logger.warn("[probe24] zepplin postmortem: altitude=" + alt
                                            + " fuel=" + safeFuel(zc, p24zep)
                                            + " y=" + String.format("%.2f", posY) + " (cap aN<125: " + (posY < 125.0) + ")"
                                            + " yd=" + String.format("%.4f", yd)
                                            + " onGround=" + zc.getField("onGround").getBoolean(p24zep)
                                            + " -> engine never dispatched tick() OR the aI.B branch returned early");
                        } catch (Throwable t) {
                            Logger.warn("[probe24] postmortem failed: " + t);
                        }
                    }
                    p24stage = 7;
                    p24tick = 0;
                }
                return;
            }

            if (p24stage == 7) {
                try {

                    int bx0 = (int) p24px - 6, bz = (int) p24pz + 4;
                    int n = 0;
                    StringBuilder which = new StringBuilder();
                    java.util.List<com.legacybridge.LegacyContentRegistry.PendingBlock> placed =
                                    new java.util.ArrayList<com.legacybridge.LegacyContentRegistry.PendingBlock>();
                    for (com.legacybridge.LegacyContentRegistry.PendingBlock pb : com.legacybridge.LegacyContentRegistry.blocks()) {
                        if (pb.btaBlock == null || !pb.registered) continue;
                        String mid = pb.modId == null ? "" : pb.modId.toLowerCase();
                        if (!mid.contains("btw") && !mid.contains("betterthanwolves") && !mid.contains("fc")) continue;
                        int bxp = bx0 + n, byp = p24standY;
                        w.setBlockTypeData(new TilePos(bxp, byp - 1, bz), Blocks.STONE, 0);
                        w.setBlockTypeData(new TilePos(bxp, byp, bz),
                                        (Block<?>) pb.btaBlock, 0);
                        which.append(' ').append(pb.modId).append(':').append(pb.slug);
                        placed.add(pb);
                        n++;
                        if (n >= 12) break;
                    }
                    Logger.warn("[probe24] BTW blocks placed:" + which);




                    for (com.legacybridge.LegacyContentRegistry.PendingBlock pb : placed) {
                        try {
                            Object shim = pb.shimBlock;
                            if (shim == null) { Logger.warn("[probe24] BTW " + pb.slug + ": no shim block"); continue; }
                            java.lang.reflect.Method gtm = shim.getClass()
                                            .getMethod("getBlockTextureFromSideAndMetadata", int.class, int.class);
                            StringBuilder isb = new StringBuilder("[probe24] BTW " + pb.slug + " texIdx:");
                            for (int side = 0; side < 6; side++) {
                                isb.append(" s").append(side).append('=').append(gtm.invoke(shim, side, 0));
                            }

                            try {
                                Object rt = shim.getClass().getMethod("getRenderType").invoke(shim);
                                isb.append(" renderType=").append(rt);
                            } catch (Throwable ignored) {
                            }
                            Logger.warn(isb.toString());
                        } catch (Throwable t) {
                            Logger.warn("[probe24] BTW " + pb.slug + " texIdx dump failed: " + t);
                        }
                    }
                    setEntityPos(player, p24px, p24standY + 1.0, p24pz);
                    p20Aim(player, bx0 + 5.5, p24standY + 0.8, bz);
                    shot("p24_btw_blocks");




                    p24stage = 8;
                    p24tick = 0;
                } catch (Throwable t) {
                    Logger.warn("[probe24] BTW stage failed: " + t);
                    p24stage = 99;
                }
                return;
            }

            if (p24stage == 8) {
                p24tick++;
                if (p24tick == 60) {
                    try {
                        int cbx0 = (int) p24px - 6;
                        int cbz = (int) p24pz + 4;
                        setEntityPos(player, cbx0 + 5.5, p24standY + 2.2, cbz + 3.0);
                        p20Aim(player, cbx0 + 5.5, p24standY + 0.5, cbz);
                    } catch (Throwable t) {
                        Logger.warn("[probe24] closeup aim failed: " + t);
                    }
                }
                if (p24tick == 100) {
                    shot("p24_btw_closeup");
                    Logger.warn("[probe24] done");
                    p24stage = 99;
                }
                return;
            }
        } catch (Throwable t) {
            Logger.warn("[probe24] failed: " + t);
        }
    }

    private static int safeFuel(Class<?> zcls, Object zep) {
        try {
            return zcls.getField("fuel").getInt(zep);
        } catch (Throwable t) {
            return -1;
        }
    }

    private static void probe23Tick(Object worldObj, Object player) {
        try {
            World w = (World) worldObj;
            ClassLoader knot = LegacyAutoTest.class.getClassLoader();
            if (p23stage == 0) {
                relocatePlayerToSurface(w, player);
                forceClearWeather(w);
                forceDay(w);
                p23px = doubleOf(player, "x");
                p23pz = doubleOf(player, "z");
                p23standY = (int) Math.floor(doubleOf(player, "y"));
                Logger.warn("[probe23] platform @ " + (int) p23px + "/" + p23standY + "/" + (int) p23pz);

                for (int dx = -6; dx <= 20; dx++) for (int dz = -6; dz <= 8; dz++) {
                    w.setBlockTypeData(new TilePos((int) p23px + dx, p23standY - 1, (int) p23pz + dz), Blocks.STONE, 0);
                    for (int dy = 0; dy <= 3; dy++)
                        w.setBlockTypeData(new TilePos((int) p23px + dx, p23standY + dy, (int) p23pz + dz), Blocks.AIR, 0);
                }

                ClassLoader ccCl = null;
                try {
                    ccCl = Class.forName("luke.cavecliff.CaveCliffMod", true, knot).getClassLoader();
                } catch (Throwable ignored) {
                }
                String[][] defs = {
                        {"luke.cavecliff.entity.goat.MobGoat", null},
                        {"luke.cavecliff.entity.axolotl.MobAxolotl", null},
                        {"luke.cavecliff.entity.glowsquid.MobGlowSquid", null},
                        {"net.minecraft.core.entity.animal.MobPig", "PIG-CONTROL"},
                };
                int i = 0;
                for (String[] def : defs) {
                    int bx = (int) p23px + 2 + i * 5, bz = (int) p23pz + 3;
                    try {
                        Class<?> use = Class.forName(def[0], true,
                                        def[0].startsWith("luke.") && ccCl != null ? ccCl : knot);
                        java.lang.reflect.Constructor<?> ctor = null;
                        for (java.lang.reflect.Constructor<?> c : use.getDeclaredConstructors()) {
                            if (c.getParameterTypes().length == 1 && c.getParameterTypes()[0].isInstance(w)) ctor = c;
                        }
                        ctor.setAccessible(true);
                        Object mob = ctor.newInstance(w);
                        setEntityPos(mob, bx + 0.5, p23standY + 1.0, bz + 0.5);
                        w.getClass().getMethod("entityJoinedWorld",
                                        Class.forName("net.minecraft.core.entity.Entity")).invoke(w, mob);


                        p23watch.add(new Object[]{mob, 0f, 0f, 0, 0, 0, 0f, 0f});
                        Logger.warn("[probe23] spawned " + use.getSimpleName() + " cl=" + use.getClassLoader());
                    } catch (Throwable t) {
                        Logger.warn("[probe23] spawn " + def[0] + " failed: " + t);
                    }
                    i++;
                }
                p23stage = 1;
                p23tick = 0;
                return;
            }
            if (p23stage == 1) {
                p23tick++;

                if (p23tick % 2 == 0) {
                    for (Object[] y : p23watch) {
                        Object e = y[0];
                        try {
                            float yr = (float) doubleOf(e, "yRot");
                            float yro = (float) doubleOf(e, "yRotO");
                            float br = (float) doubleOf(e, "yBodyRot");
                            float bro = (float) doubleOf(e, "yBodyRotO");
                            float gh = Math.abs(yr - yro);
                            float gb = Math.abs(br - bro);
                            if (gh > (Float) y[1]) y[1] = gh;
                            if (gb > (Float) y[2]) y[2] = gb;
                            y[3] = (Integer) y[3] + 1;
                            if (gh > 180.0f) y[4] = (Integer) y[4] + 1;

                            float dh = yr - yro;
                            while (dh > 180.0f) dh -= 360.0f;
                            while (dh < -180.0f) dh += 360.0f;
                            float db = br - bro;
                            while (db > 180.0f) db -= 360.0f;
                            while (db < -180.0f) db += 360.0f;
                            if (Math.abs(dh) > (Float) y[6]) y[6] = Math.abs(dh);
                            if (Math.abs(db) > (Float) y[7]) y[7] = Math.abs(db);
                        } catch (Throwable ignored) {
                        }
                    }

                    if (p23tick <= 80) {
                        StringBuilder tr = new StringBuilder("[probe23] t=" + p23tick);
                        for (Object[] y : p23watch) {
                            Object e = y[0];
                            tr.append(' ').append(e.getClass().getSimpleName())
                                    .append(String.format(" yRot=%.1f yRotO=%.1f bRot=%.1f bRotO=%.1f",
                                                    doubleOf(e, "yRot"), doubleOf(e, "yRotO"),
                                                    doubleOf(e, "yBodyRot"), doubleOf(e, "yBodyRotO")));
                        }
                        Logger.warn(tr.toString());
                    }
                }
                if (p23tick < 300) return;

                StringBuilder rep = new StringBuilder("[probe23] SPIN REPORT:");
                for (Object[] y : p23watch) {
                    rep.append(' ').append(y[0].getClass().getSimpleName())
                            .append(String.format(": samples=%d maxHeadGap=%.1f maxBodyGap=%.1f headGap>180=%d wrappedHeadMax=%.1f wrappedBodyMax=%.1f",
                                            (Integer) y[3], (Float) y[1], (Float) y[2], (Integer) y[4],
                                            (Float) y[6], (Float) y[7]));
                }
                Logger.warn(rep.toString());

                setEntityPos(player, p23px + 2.5, p23standY + 1.0, p23pz - 1.5);
                p20Aim(player, p23px + 2.5, p23standY + 1.4, p23pz + 3.0);
                p23stage = 2;
                p23tick = 0;
                return;
            }
            if (p23stage == 2) {




                p23tick++;
                int per = 6 * 80;
                int idx = (p23tick - 1) / per;
                int step = ((p23tick - 1) % per) / 80;
                if (idx < p23watch.size()) {
                    Object e = p23watch.get(idx)[0];
                    double px2 = p23px, pz2 = p23pz - 4;

                    if ((p23tick - 1) % per == 0) {
                        for (int dy = 0; dy < 3; dy++)
                            w.setBlockTypeData(new TilePos((int) px2, p23standY + dy, (int) pz2 - 3),
                                            Blocks.WOOL, 14);
                        Logger.warn("[probe23] marker up @ " + (int) px2 + "/" + p23standY + "/" + ((int) pz2 - 3));
                    }

                    setEntityPos(e, px2, p23standY + 1.0, pz2);
                    try {
                        e.getClass().getField("xd").setDouble(e, 0.0);
                        e.getClass().getField("yd").setDouble(e, 0.0);
                        e.getClass().getField("zd").setDouble(e, 0.0);
                    } catch (Throwable ignored) {
                    }
                    float yaw, body;
                    if (step == 0) { yaw = 0f; body = 0f; }
                    else if (step == 1) { yaw = 90f; body = 90f; }
                    else if (step == 2) { yaw = 180f; body = 180f; }
                    else if (step == 3) { yaw = -90f; body = -90f; }
                    else if (step == 4) { yaw = 45f; body = 0f; }
                    else { yaw = -45f; body = 0f; }
                    try {
                        e.getClass().getField("yRot").setFloat(e, yaw);
                        e.getClass().getField("yRotO").setFloat(e, yaw);
                        e.getClass().getField("yBodyRot").setFloat(e, body);
                        e.getClass().getField("yBodyRotO").setFloat(e, body);
                        e.getClass().getField("xRot").setFloat(e, 0f);
                        e.getClass().getField("xRotO").setFloat(e, 0f);
                    } catch (Throwable ignored) {
                    }
                    if ((p23tick - 1) % per == 0) {
                        setEntityPos(player, px2, p23standY + 1.0, pz2 + 3.5);
                        p20Aim(player, px2, p23standY + 1.6, pz2);
                    }
                    Logger.warn("[probe23] orient " + e.getClass().getSimpleName()
                                    + " step=" + step + " yaw=" + yaw + " body=" + body
                                    + " t=" + p23tick);
                    if ((p23tick - 1) % 80 == 60) {
                        String nm = e.getClass().getSimpleName();
                        shot("p23_or_" + nm + "_s" + step);
                    }
                } else {
                    Logger.warn("[probe23] done");
                    p23stage = 99;
                }
                return;
            }
        } catch (Throwable t) {
            Logger.warn("[probe23] failed: " + t);
        }
    }

    private static void probe22Tick(Object worldObj, Object player) {
        try {
            World w = (World) worldObj;
            ClassLoader knot = LegacyAutoTest.class.getClassLoader();
            if (p22stage == 0) {
                relocatePlayerToSurface(w, player);
                forceClearWeather(w);
                forceDay(w);
                p22px = doubleOf(player, "x");
                p22pz = doubleOf(player, "z");
                p22standY = (int) Math.floor(doubleOf(player, "y"));
                Logger.warn("[probe22] platform @ " + (int) p22px + "/" + p22standY + "/" + (int) p22pz);


                String[] mobs = {"MobGoat", "MobAxolotl", "MobGlowSquid"};
                String[] pkgs = {"goat", "axolotl", "glowsquid"};
                ClassLoader ccCl = null;
                try {
                    ccCl = Class.forName("luke.cavecliff.CaveCliffMod", true, knot).getClassLoader();
                } catch (Throwable ignored) {
                }
                for (int i = 0; i < mobs.length; i++) {
                    int bx = (int) p22px + 4 + i * 6, bz = (int) p22pz + 5;
                    for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) {
                        w.setBlockTypeData(new TilePos(bx + dx, p22standY - 1, bz + dz), Blocks.STONE, 0);
                        for (int dy = 0; dy <= 3; dy++)
                            w.setBlockTypeData(new TilePos(bx + dx, p22standY + dy, bz + dz), Blocks.AIR, 0);
                    }
                    for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++) {
                        if (Math.abs(dx) != 3 && Math.abs(dz) != 3) continue;
                        for (int dy = 0; dy < 3; dy++)
                            w.setBlockTypeData(new TilePos(bx + dx, p22standY + dy, bz + dz), Blocks.GLASS, 0);
                    }


                    try {
                        Class<?> pc = Class.forName("luke.cavecliff.entity." + pkgs[i] + "." + mobs[i], true,
                                        ccCl != null ? ccCl : knot);
                        boolean waterMob = false;
                        for (Class<?> k = pc; k != null; k = k.getSuperclass()) {
                            if (k.getSimpleName().equals("MobWaterAnimal")) { waterMob = true; break; }
                        }
                        if (waterMob) {
                            for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++)
                                w.setBlockTypeData(new TilePos(bx + dx, p22standY, bz + dz),
                                                net.minecraft.core.block.Blocks.FLUID_WATER_STILL, 0);
                        }
                    } catch (Throwable ignored) {
                    }
                    try {
                        Class<?> use = Class.forName("luke.cavecliff.entity." + pkgs[i] + "." + mobs[i], true,
                                        ccCl != null ? ccCl : knot);
                        java.lang.reflect.Constructor<?> ctor = null;
                        for (java.lang.reflect.Constructor<?> c : use.getDeclaredConstructors()) {
                            if (c.getParameterTypes().length == 1 && c.getParameterTypes()[0].isInstance(w)) ctor = c;
                        }
                        ctor.setAccessible(true);
                        Object mob = ctor.newInstance(w);
                        setEntityPos(mob, bx + 0.5, p22standY + 1.0, bz + 0.5);
                        w.getClass().getMethod("entityJoinedWorld",
                                        Class.forName("net.minecraft.core.entity.Entity")).invoke(w, mob);
                        p22watch.add(new Object[]{mob, 0f, 0f, 0, 0, 0.0, (double) bx, 0.0, (double) bz});
                        Logger.warn("[probe22] spawned " + mobs[i] + " cl=" + use.getClassLoader());
                    } catch (Throwable t) {
                        Logger.warn("[probe22] spawn " + mobs[i] + " failed: " + t);
                    }
                }




                for (Object[] y : p22watch) p22CallCanSpawn(w, y[0], "day");
                try {
                    w.getClass().getMethod("setWorldTime", long.class).invoke(w, Long.valueOf(18000L));
                    for (Object[] y : p22watch) p22CallCanSpawn(w, y[0], "night");
                    w.getClass().getMethod("setWorldTime", long.class).invoke(w, Long.valueOf(6000L));
                } catch (Throwable t) {
                    Logger.warn("[probe22] night-form canSpawnHere failed: " + t);
                }
                p22baseTicks = -1;
                try {
                    Object e0 = p22watch.get(0)[0];
                    p22baseTicks = ((Integer) e0.getClass().getField("tickCount").get(e0)).intValue();
                } catch (Throwable ignored) {
                }
                p22RenderDiag(worldObj, player, "spawn");
                p22stage = 1;
                p22tick = 0;
                return;
            }
            if (p22stage == 1) {






                p22tick++;
                if (p22tick % 5 == 0) {
                    for (Object[] y : p22watch) {
                        Object e = y[0];
                        float yaw = (float) doubleOf(e, "yRot");
                        float body = (float) doubleOf(e, "yBodyRot");
                        double ex = doubleOf(e, "x"), ez = doubleOf(e, "z");
                        float dy = Math.abs(yaw - (Float) y[1]);
                        if (dy > 360 - dy) dy = 360 - dy;
                        float db = Math.abs(body - (Float) y[2]);
                        if (db > 360 - db) db = 360 - db;
                        if (dy > 45) y[3] = (Integer) y[3] + 1;
                        if (db > 45) y[4] = (Integer) y[4] + 1;
                        y[5] = (Double) y[5] + Math.abs(ex - (Double) y[6]) + Math.abs(ez - (Double) y[8]);
                        y[1] = yaw;
                        y[2] = body;
                        y[6] = ex;
                        y[8] = ez;
                    }
                }
                if (p22tick < 300) return;
                if (p22tick == 300) {
                    Logger.warn("[probe22] render warm-up done (300t) - starting pens shots");
                    p20Aim(player, p22px + 4, p22standY + 1.2, p22pz + 5);
                    return;
                }
                int t = p22tick - 300;
                if (t == 20) p20Aim(player, p22px + 4, p22standY + 1.2, p22pz + 5);
                if (t == 40) {
                    shot("p22_mobs_goat");
                    p20Aim(player, p22px + 10, p22standY + 1.0, p22pz + 5);
                }
                if (t == 60) {
                    shot("p22_mobs_axolotl");
                    p20Aim(player, p22px + 16, p22standY + 1.0, p22pz + 5);
                }
                if (t == 80) {
                    shot("p22_mobs_glowsquid");
                    StringBuilder rep = new StringBuilder("[probe22] mob telemetry:");
                    for (Object[] y : p22watch) {
                        rep.append(' ').append(y[0].getClass().getSimpleName())
                                .append(":yawJumps>45=").append(y[3])
                                .append(" bodyJumps>45=").append(y[4])
                                .append(" travel=").append(String.format("%.1f", (Double) y[5]));
                    }
                    Logger.warn(rep.toString());
                    p22stage = 15;
                    p22tick = 0;
                }
                return;
            }
            if (p22stage == 15) {





                p22tick++;
                int idx = (p22tick - 1) / 40;
                if (idx < p22watch.size()) {
                    Object e = p22watch.get(idx)[0];
                    double px2 = p22px, pz2 = p22pz - 4;



                    if ((p22tick - 1) % 40 == 0) {
                        try {
                            boolean waterMob = false;
                            for (Class<?> k = e.getClass(); k != null; k = k.getSuperclass()) {
                                if (k.getSimpleName().equals("MobWaterAnimal")) { waterMob = true; break; }
                            }
                            if (waterMob) {
                                w.setBlockTypeData(new TilePos((int) px2, p22standY, (int) pz2),
                                                net.minecraft.core.block.Blocks.FLUID_WATER_STILL, 0);
                            }
                        } catch (Throwable ignored) {
                        }
                    }

                    setEntityPos(e, px2, p22standY + 1.0, pz2);
                    try {
                        e.getClass().getField("xd").setDouble(e, 0.0);
                        e.getClass().getField("yd").setDouble(e, 0.0);
                        e.getClass().getField("zd").setDouble(e, 0.0);
                    } catch (Throwable ignored) {
                    }
                    if ((p22tick - 1) % 40 == 0) {

                        setEntityPos(player, px2, p22standY + 1.0, pz2 + 3.5);
                        p20Aim(player, px2, p22standY + 1.6, pz2);
                    }
                    if ((p22tick - 1) % 40 == 25) {
                        shot("p22_close_" + e.getClass().getSimpleName());
                    }
                } else {
                    p22RenderDiag(worldObj, player, "afterCloseup");
                    try {
                        Object e0 = p22watch.get(0)[0];
                        int now = ((Integer) e0.getClass().getField("tickCount").get(e0)).intValue();
                        Logger.warn("[probe22] entity tick advance: " + (now - p22baseTicks)
                                        + " probe ticks (want ~" + (300 + 80 + 40 * p22watch.size())
                                        + "; > = multi-tick = crazy AI)");
                    } catch (Throwable ignored) {
                    }

                    setEntityPos(player, p22px, p22standY + 1.0, p22pz);
                    p22stage = 2;
                    p22tick = 0;
                }
                return;
            }
            if (p22stage == 2) {


                try {
                    ClassLoader ccl = Class.forName("luke.cavecliff.CaveCliffMod", true, knot).getClassLoader();
                    Class<?> blocks = Class.forName("luke.cavecliff.block.CaveCliffBlocks", true, ccl);
                    Object candle = blocks.getField("CANDLE").get(null);
                    Object candleLit = blocks.getField("CANDLE_LIT").get(null);
                    int cx = (int) p22px - 3, cz = (int) p22pz + 4, cy = p22standY;
                    w.setBlockTypeData(new TilePos(cx, cy - 1, cz), Blocks.STONE, 0);
                    w.setBlockTypeData(new TilePos(cx, cy, cz), Blocks.AIR, 0);
                    w.setBlockTypeData(new TilePos(cx, cy, cz), (Block<?>) candle, 0);
                    Object gotUnlit = w.getBlockType(new TilePos(cx, cy, cz));
                    Object p22candlePos = new TilePos(cx, cy, cz);

                    Object striker = null;
                    for (java.lang.reflect.Field f : Class.forName("net.minecraft.core.item.Items").getFields()) {
                        if (f.getName().toLowerCase().contains("striker")) { striker = f.get(null); break; }
                    }
                    boolean lit = false;
                    if (striker != null) {
                        Object stack = Class.forName("net.minecraft.core.item.ItemStack")
                                        .getConstructor(Class.forName("net.minecraft.core.item.Item"), int.class)
                                        .newInstance(striker, 1);
                        player.getClass().getMethod("setHeldItem",
                                        Class.forName("net.minecraft.core.item.ItemStack")).invoke(player, stack);
                        Object controller = null;
                        for (java.lang.reflect.Field f : mc.getClass().getDeclaredFields()) {
                            if (!f.getType().getName().endsWith("PlayerController")) continue;
                            f.setAccessible(true);
                            controller = f.get(mc);
                            break;
                        }
                        if (controller != null) {
                            Object out = controller.getClass().getMethod("useOrPlaceItemStackOnTile",
                                            Class.forName("net.minecraft.core.entity.player.Player"),
                                            World.class,
                                            Class.forName("net.minecraft.core.item.ItemStack"),
                                            Class.forName("net.minecraft.core.world.pos.TilePosc"),
                                            Class.forName("net.minecraft.core.util.helper.Side"),
                                            double.class, double.class)
                                            .invoke(controller, player, w, stack, p22candlePos,
                                                            Side.BOTTOM, 0.0, 0.0);
                            lit = Boolean.TRUE.equals(out);
                        }
                    }
                    Object gotLit = w.getBlockType(new TilePos(cx, cy, cz));
                    Logger.warn("[probe22] candle: placed=" + (gotUnlit == candle)
                                    + " igniteViaController=" + lit
                                    + " blockNow=" + (gotLit == candleLit ? "CANDLE_LIT" : String.valueOf(gotLit)));
                    int before = p22CountParticles(w, cx, cy, cz);




                    Object litLogic = ((Block<?>) candleLit).getLogic();
                    java.util.Random rnd2 = new java.util.Random(4242);
                    for (int i = 0; i < 5; i++) {
                        litLogic.getClass().getMethod("animationTick", World.class,
                                        Class.forName("net.minecraft.core.world.pos.TilePosc"),
                                        java.util.Random.class)
                                        .invoke(litLogic, w, new TilePos(cx, cy, cz), rnd2);
                    }
                    int afterDirect = p22CountParticles(w, cx, cy, cz);


                    for (int i = 0; i < 400; i++) {
                        w.getClass().getMethod("randomDisplayUpdates",
                                        Class.forName("net.minecraft.core.world.pos.TilePos"))
                                        .invoke(w, new TilePos(cx, 1, cz));
                    }
                    int afterMany = p22CountParticles(w, cx, cy, cz);
                    Logger.warn("[probe22] candle particles: before=" + before + " afterDirect=" + afterDirect
                                    + " after400displayUpdates=" + afterMany
                                    + " (want afterDirect > 0 = flame+smoke live)");
                    p20Aim(player, cx + 0.5, cy + 0.7, cz + 0.5);
                } catch (Throwable t) {
                    Logger.warn("[probe22] candle audit failed: " + t);
                }
                p22stage = 25;
                p22tick = 0;
                return;
            }
            if (p22stage == 25) {
                p22tick++;
                if (p22tick == 20) {
                    shot("p22_candle");
                } else if (p22tick > 25) {
                    p22stage = 3;
                    p22tick = 0;
                }
                return;
            }
            if (p22stage == 3) {

                try {
                    ClassLoader ccl = Class.forName("luke.cavecliff.CaveCliffMod", true, knot).getClassLoader();
                    Class<?> blocks = Class.forName("luke.cavecliff.block.CaveCliffBlocks", true, ccl);
                    Object big = blocks.getField("DRIPLEAF_BIG").get(null);
                    Object logic = ((net.minecraft.core.block.Block<?>) big).getLogic();
                    int bx = (int) p22px - 8, bz = (int) p22pz + 4;

                    for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) {
                        w.setBlockTypeData(new TilePos(bx + dx, p22standY - 1, bz + dz), Blocks.STONE, 0);
                        w.setBlockTypeData(new TilePos(bx + dx, p22standY, bz + dz),
                                        net.minecraft.core.block.Blocks.FLUID_WATER_STILL, 0);
                        for (int dy = 1; dy <= 2; dy++)
                            w.setBlockTypeData(new TilePos(bx + dx, p22standY + dy, bz + dz), Blocks.AIR, 0);
                    }
                    boolean mayWater = (Boolean) logic.getClass().getMethod("canPlaceAt", World.class,
                                    Class.forName("net.minecraft.core.world.pos.TilePosc"))
                                    .invoke(logic, w, new TilePos(bx, p22standY + 1, bz));
                    boolean mayLand = (Boolean) logic.getClass().getMethod("canPlaceAt", World.class,
                                    Class.forName("net.minecraft.core.world.pos.TilePosc"))
                                    .invoke(logic, w, new TilePos((int) p22px + 2, p22standY + 1, (int) p22pz - 4));

                    w.getClass().getMethod("setBlockTypeData", Class.forName("net.minecraft.core.world.pos.TilePosc"),
                                    Class.forName("net.minecraft.core.block.Block"), int.class)
                                    .invoke(w, new TilePos(bx, p22standY + 1, bz), big, Integer.valueOf(0));
                    Object placedBig = w.getBlockType(new TilePos(bx, p22standY + 1, bz));


                    boolean mayStack = (Boolean) logic.getClass().getMethod("canPlaceAt", World.class,
                                    Class.forName("net.minecraft.core.world.pos.TilePosc"))
                                    .invoke(logic, w, new TilePos(bx, p22standY + 2, bz));
                    Logger.warn("[probe22] big dripleaf: mayPlaceAt(water)=" + mayWater
                                    + " (want true) mayPlaceAt(land)=" + mayLand + " (want false)"
                                    + " placed=" + (placedBig == big)
                                    + " mayStackOnDripleaf=" + mayStack + " (want false - 7.3 rule: water only)");
                } catch (Throwable t) {
                    Logger.warn("[probe22] dripleaf audit failed: " + t);
                }

                try {
                    ClassLoader ccl = Class.forName("luke.cavecliff.CaveCliffMod", true, knot).getClassLoader();
                    Class<?> blocks = Class.forName("luke.cavecliff.block.CaveCliffBlocks", true, ccl);
                    Object rod = blocks.getField("LIGHTNING_ROD").get(null);
                    int rx = (int) p22px - 14, rz = (int) p22pz + 4;
                    for (int dy = 0; dy < 4; dy++) for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++)
                        w.setBlockTypeData(new TilePos(rx + dx, p22standY + dy, rz + dz), Blocks.AIR, 0);
                    for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++)
                        w.setBlockTypeData(new TilePos(rx + dx, p22standY - 1, rz + dz), Blocks.STONE, 0);
                    w.getClass().getMethod("setBlockTypeData", Class.forName("net.minecraft.core.world.pos.TilePosc"),
                                    Class.forName("net.minecraft.core.block.Block"), int.class)
                                    .invoke(w, new TilePos(rx, p22standY, rz), rod, Integer.valueOf(0));

                    Object wm = w.getClass().getMethod("getWeatherManager").invoke(w);
                    Object storm = Class.forName("net.minecraft.core.world.weather.Weathers")
                                    .getField("OVERWORLD_STORM").get(null);
                    boolean ok = false;
                    for (java.lang.reflect.Method m : wm.getClass().getMethods()) {
                        if (m.getName().equals("overrideWeather") && m.getParameterCount() == 5) {
                            m.invoke(wm, storm, storm, Long.valueOf(24000L * 10L), Float.valueOf(1.0f), Float.valueOf(1.0f));
                            ok = true;
                            break;
                        }
                    }
                    Logger.warn("[probe22] storm forced=" + ok);


                    java.util.Random rigged = new java.util.Random() {
                        @Override
                        public int nextInt(int bound) {
                            return bound == 10 ? 5 : 0;
                        }
                    };
                    Class<?> stormCls = Class.forName("net.minecraft.core.world.weather.WeatherStorm");
                    Object stormObj = null;
                    try {
                        stormObj = Class.forName("net.minecraft.core.world.weather.Weathers")
                                        .getField("OVERWORLD_STORM").get(null);
                    } catch (Throwable t2) {
                        for (java.lang.reflect.Field f : Class.forName("net.minecraft.core.world.weather.Weathers").getFields()) {
                            Object v = f.get(null);
                            if (v != null && stormCls.isInstance(v)) { stormObj = v; break; }
                        }
                    }
                    if (stormObj != null) {

                        int rodId = (Integer) rod.getClass().getMethod("id").invoke(rod);
                        int[] lightBlock = (int[]) Class.forName("net.minecraft.core.block.Blocks")
                                        .getField("lightBlock").get(null);
                        int hAtRod = w.getHeightValue(rx, rz);
                        Object topAtRod = w.getBlockType(new TilePos(rx, hAtRod - 1, rz));
                        java.lang.reflect.Method getConductivity = Class.forName("net.minecraft.core.block.material.Material")
                                        .getMethod("getConductivity");
                        Object condTop = null;
                        try {
                            Object mat = topAtRod.getClass().getMethod("getMaterial").invoke(topAtRod);
                            condTop = getConductivity.invoke(mat);
                        } catch (Throwable ignored) {
                        }
                        Logger.warn("[probe22] rod diag: lightBlock[rod]=" + lightBlock[rodId]
                                        + " heightAtRod=" + hAtRod + " topBlock=" + topAtRod
                                        + " topConductivity=" + condTop);
                        int bolts = p22CountLightning(w);
                        stormCls.getMethod("doEnvironmentUpdate", World.class, java.util.Random.class, int.class, int.class)
                                        .invoke(stormObj, w, rigged, rx, rz);
                        int boltsAfter = p22CountLightning(w);
                        String where = p22LightningPos(w);
                        Logger.warn("[probe22] lightning pass1: bolts " + bolts + "->" + boltsAfter
                                        + " struckAt=" + where);




                        try {
                            int rx2 = rx + 4;
                            for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) {
                                w.setBlockTypeData(new TilePos(rx2 + dx, p22standY - 1, rz + dz), Blocks.STONE, 0);
                                for (int dy = 0; dy < 3; dy++)
                                    w.setBlockTypeData(new TilePos(rx2 + dx, p22standY + dy, rz + dz), Blocks.AIR, 0);
                            }
                            lightBlock[rodId] = 255;
                            w.setBlockTypeData(new TilePos(rx2, p22standY, rz), (Block<?>) rod, 0);
                            int hAtRod2 = w.getHeightValue(rx2, rz);
                            java.util.Random rigged2 = new java.util.Random() {
                                @Override
                                public int nextInt(int bound) {
                                    return bound == 10 ? 5 : 0;
                                }
                            };
                            int b2 = p22CountLightning(w);
                            stormCls.getMethod("doEnvironmentUpdate", World.class, java.util.Random.class, int.class, int.class)
                                            .invoke(stormObj, w, rigged2, rx2, rz);
                            String where2 = p22LightningPos(w);
                            Logger.warn("[probe22] rod visible-to-heightmap: heightAtRod2=" + hAtRod2
                                            + " bolts " + b2 + "->" + p22CountLightning(w)
                                            + " struckNear=" + where2 + " (rod2 col " + rx2 + "/" + rz
                                            + " - want the bolt AT rod2 = copper 99999999 wins)");


                        } catch (Throwable t2) {
                            Logger.warn("[probe22] rod2 test failed: " + t2);
                        }
                        p20Aim(player, rx + 0.5, p22standY + 2.0, rz + 0.5);
                        p22Aims[0] = new double[]{rx + 0.5, p22standY + 2.0, rz + 0.5};
                    } else {
                        Logger.warn("[probe22] OVERWORLD_STORM instance not found - rod test skipped");
                    }
                    forceClearWeather(w);
                } catch (Throwable t) {
                    Logger.warn("[probe22] lightning rod audit failed: " + t);
                }



                try {
                    int placed = 0;
                    int rowX = (int) p22px + 6, rowZ = (int) p22pz - 6;
                    java.util.List<Object> pamBlocks = new ArrayList<Object>();
                    java.util.List<String> pamNames = new ArrayList<String>();
                    java.util.Set<String> usedFamilies = new java.util.HashSet<String>();
                    java.util.List<com.legacybridge.LegacyContentRegistry.PendingBlock> all =
                                    new ArrayList<com.legacybridge.LegacyContentRegistry.PendingBlock>();
                    for (com.legacybridge.LegacyContentRegistry.PendingBlock pb : com.legacybridge.LegacyContentRegistry.blocks()) {
                        if ("pamfood".equals(pb.modId) && pb.btaBlock instanceof net.minecraft.core.block.Block) {
                            all.add(pb);
                        }
                    }

                    for (com.legacybridge.LegacyContentRegistry.PendingBlock pb : all) {
                        if (pamBlocks.size() >= 12) break;
                        String fam = pb.slug == null ? String.valueOf(pb.legacyId)
                                        : pb.slug.replaceAll("_?\\d+$", "");
                        if (!usedFamilies.add(fam)) continue;
                        pamBlocks.add(pb.btaBlock);
                        pamNames.add(String.valueOf(pb.btaBlock));
                    }

                    for (com.legacybridge.LegacyContentRegistry.PendingBlock pb : all) {
                        if (pamBlocks.size() >= 12) break;
                        if (pamBlocks.contains(pb.btaBlock)) continue;
                        pamBlocks.add(pb.btaBlock);
                        pamNames.add(String.valueOf(pb.btaBlock));
                    }
                    Logger.warn("[probe22] pam diverse blocks: " + pamBlocks.size() + " of " + all.size()
                                    + " pending: " + pamNames);
                    for (Object b : pamBlocks) {
                        int px2 = rowX + (placed % 6) * 2, pz2 = rowZ + (placed / 6) * 2;
                        w.setBlockTypeData(new TilePos(px2, p22standY - 1, pz2), Blocks.STONE, 0);
                        w.setBlockTypeData(new TilePos(px2, p22standY, pz2), Blocks.AIR, 0);
                        w.setBlockTypeData(new TilePos(px2, p22standY, pz2), (Block<?>) b, 0);
                        placed++;
                    }
                    Logger.warn("[probe22] pam blocks placed=" + placed + " (row for texture check)");
                    if (placed > 0) {
                        p20Aim(player, rowX + 2.5, p22standY + 0.8, rowZ + 1.0);
                        p22Aims[1] = new double[]{rowX + 2.5, p22standY + 0.8, rowZ + 1.0};
                    }




                    try {
                        Object cropBlock = null;
                        for (com.legacybridge.LegacyContentRegistry.PendingBlock pb : com.legacybridge.LegacyContentRegistry.blocks()) {
                            if ("pamfood".equals(pb.modId) && pb.btaBlock != null
                                            && String.valueOf(pb.btaBlock).contains("tomato")) {
                                cropBlock = pb.btaBlock;
                                break;
                            }
                        }
                        if (cropBlock == null) {
                            for (com.legacybridge.LegacyContentRegistry.PendingBlock pb : com.legacybridge.LegacyContentRegistry.blocks()) {
                                if ("pamfood".equals(pb.modId) && pb.btaBlock instanceof net.minecraft.core.block.Block) {
                                    cropBlock = pb.btaBlock;
                                    break;
                                }
                            }
                        }
                        if (cropBlock instanceof net.minecraft.core.block.Block) {
                            int sx = (int) p22px - 4, sz = (int) p22pz - 6;
                            int[] metas = {0, 4, 7};
                            for (int i = 0; i < metas.length; i++) {
                                w.setBlockTypeData(new TilePos(sx + i * 2, p22standY - 1, sz), Blocks.STONE, 0);
                                w.setBlockTypeData(new TilePos(sx + i * 2, p22standY, sz), Blocks.AIR, 0);
                                w.setBlockTypeData(new TilePos(sx + i * 2, p22standY, sz), (Block<?>) cropBlock, metas[i]);
                            }
                            Logger.warn("[probe22] pam growth stages placed (meta 0/4/7 of "
                                            + cropBlock + ") - 3 DIFFERENT textures expected");
                            p20Aim(player, sx + 2.0, p22standY + 0.6, sz + 0.5);
                            p22Aims[2] = new double[]{sx + 2.0, p22standY + 0.6, sz + 0.5};
                        }
                    } catch (Throwable t) {
                        Logger.warn("[probe22] pam stages failed: " + t);
                    }
                } catch (Throwable t) {
                    Logger.warn("[probe22] pam row failed: " + t);
                }

                try {
                    Class<?> bm = null;
                    try {
                        bm = Class.forName("babricprobe.BabricProbeMod", false, knot);
                    } catch (Throwable ignored) {
                    }
                    if (bm == null) {

                        for (Object c2 : com.legacybridge.LegacyModManager.loaded()) {
                            ClassLoader cl2 = ((com.legacybridge.LegacyModContainer) c2).classLoader;
                            if (cl2 == null) continue;
                            try {
                                bm = Class.forName("babricprobe.BabricProbeMod", false, cl2);
                                break;
                            } catch (Throwable ignored) {
                            }
                        }
                    }
                    if (bm == null) throw new ClassNotFoundException("babricprobe.BabricProbeMod not on any loader");
                    Object entryRan = bm.getField("INIT_RAN").get(null);
                    Object testBlock = null;
                    try {
                        testBlock = bm.getField("TEST_BLOCK").get(null);
                    } catch (Throwable ignored) {
                    }



                    Object engineBlock = null;
                    int pendingBabric = 0;
                    for (com.legacybridge.LegacyContentRegistry.PendingBlock pb : com.legacybridge.LegacyContentRegistry.blocks()) {
                        if (!"babricprobe".equals(pb.modId)) continue;
                        pendingBabric++;
                        if (pb.btaBlock instanceof net.minecraft.core.block.Block && engineBlock == null) {
                            engineBlock = pb.btaBlock;
                        }
                    }
                    Logger.warn("[probe22] babric mod: entrypointRan=" + entryRan
                                    + " testBlock=" + (testBlock == null ? "null" : testBlock.getClass().getName())
                                    + " pendingBlocks=" + pendingBabric
                                    + " engineBlock=" + (engineBlock == null ? "null" : String.valueOf(engineBlock)));
                    if (engineBlock instanceof net.minecraft.core.block.Block) {
                        int tx = (int) p22px, tz = (int) p22pz - 8;
                        w.setBlockTypeData(new TilePos(tx, p22standY - 1, tz), Blocks.STONE, 0);
                        w.setBlockTypeData(new TilePos(tx, p22standY, tz), Blocks.AIR, 0);
                        w.setBlockTypeData(new TilePos(tx, p22standY, tz), (Block<?>) engineBlock, 0);
                        Object got = w.getBlockType(new TilePos(tx, p22standY, tz));
                        Logger.warn("[probe22] babric block placeable=" + (got == engineBlock)
                                        + " (placed " + got + ")");
                        p20Aim(player, tx + 0.5, p22standY + 0.8, tz + 0.5);
                        p22Aims[3] = new double[]{tx + 0.5, p22standY + 0.8, tz + 0.5};
                    }
                } catch (Throwable t) {
                    Logger.warn("[probe22] babric check failed (loader or mod missing): " + t);
                }
                p22stage = 35;
                p22tick = 0;
                return;
            }
            if (p22stage == 35) {





                p22tick++;
                int at = (p22tick - 1) / 60;
                double[][] seq = {p22Aims[0], p22Aims[1], p22Aims[2], p22Aims[3]};
                if (at < seq.length && seq[at] != null && p22tick % 60 == 1) {
                    p20Aim(player, seq[at][0], seq[at][1], seq[at][2]);
                }
                if (p22tick == 55) {
                    shot("p22_lightning_rod");
                } else if (p22tick == 115) {
                    shot("p22_pam_row");
                } else if (p22tick == 175) {
                    shot("p22_pam_stages");
                } else if (p22tick == 235) {
                    shot("p22_babric_block");
                } else if (p22tick > 240) {
                    p22stage = 4;
                    p22tick = 0;
                }
                return;
            }
            if (p22stage == 4) {

                p22tick++;
                try {
                    if (p22tick == 5) {

                        p22train = spawnP22Train(w, player, p22px + 2.0, p22standY + 1.2, p22pz - 2.0);
                        if (p22train == null) {
                            Logger.warn("[probe22] train spawn failed - R test aborted");
                            p22stage = 5;
                            return;
                        }

                        int cx = (int) (p22px + 2), cz = (int) (p22pz - 2);
                        for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) {
                            for (int dy = 0; dy < 3; dy++)
                                w.setBlockTypeData(new TilePos(cx + dx, p22standY + dy, cz + dz), Blocks.AIR, 0);
                            w.setBlockTypeData(new TilePos(cx + dx, p22standY - 1, cz + dz),
                                            net.minecraft.core.block.Blocks.STONE, 0);
                        }


                    }
                    if (p22tick == 15 && p22train != null) {


                        setEntityPos(player, p22px + 2.0, p22standY + 1.5, p22pz - 2.0);
                        boolean inter = (Boolean) p22train.getClass()
                                        .getMethod("interact", Class.forName("net.minecraft.core.entity.player.Player"))
                                        .invoke(p22train, player);
                        Object vehicle = player.getClass().getField("vehicle").get(player);
                        Logger.warn("[probe22] train interact=" + inter + " player.vehicle="
                                        + (vehicle == null ? "null" : vehicle.getClass().getSimpleName())
                                        + " (want non-null == cart) cartAlive=" + p22IsAlive(p22train));
                        shot("p22_train_mounted");
                    }
                    if (p22tick == 25 && p22train != null) {



                        Logger.warn("[probe22] train @t25: cartAlive=" + p22IsAlive(p22train)
                                        + " player.vehicle=" + player.getClass().getField("vehicle").get(player));
                    }
                    if (p22tick == 35 && p22train != null) {

                        Object screenBefore = mcField("currentScreen");
                        boolean consumed = p22SynthKeyR();
                        Object screenAfter = mcField("currentScreen");
                        String afterName = screenAfter == null ? "null" : screenAfter.getClass().getSimpleName();
                        Logger.warn("[probe22] R press: checkBoundInputs=" + consumed
                                        + " (want true = guidebook consumed) screenAfter=" + afterName
                                        + " (want null or GuiLoco2, NOT Guidebook)");
                        shot("p22_train_r_pressed");
                    }
                    if (p22tick == 36 && p22train != null) {



                        try {
                            Class<?> modTrain = Class.forName("mod_Train", true, p22train.getClass().getClassLoader());
                            Object keyInvCfg = modTrain.getField("Key_Invent").get(null);
                            Class<?> kbCls = Class.forName("org.lwjgl.input.Keyboard");
                            int keyIdx = kbCls.getMethod("getKeyIndex", String.class)
                                            .invoke(null, String.valueOf(keyInvCfg)) instanceof Integer
                                            ? (Integer) kbCls.getMethod("getKeyIndex", String.class)
                                                            .invoke(null, String.valueOf(keyInvCfg)) : -1;
                            p22HoldKeyR();
                            boolean down19 = (Boolean) kbCls.getMethod("isKeyDown", int.class).invoke(null, 19);
                            boolean downInv = keyIdx >= 0
                                            ? (Boolean) kbCls.getMethod("isKeyDown", int.class).invoke(null, keyIdx) : false;
                            boolean guiOpen = (Boolean) Class.forName("net.minecraft.src.ModLoader", true,
                                            p22train.getClass().getClassLoader())
                                            .getMethod("isGUIOpen", Class.class).invoke(null, (Object) null);
                            Object veh = player.getClass().getField("vehicle").get(player);
                            Object mt = null;
                            try { mt = p22train.getClass().getField("minecartType").get(p22train); } catch (Throwable ignored) { }
                            Logger.warn("[probe22] poll diag: Key_Invent=" + keyInvCfg + " keyIndex=" + keyIdx
                                            + " isKeyDown(19)=" + down19 + " isKeyDown(inv)=" + downInv
                                            + " isGUIOpen(null)=" + guiOpen
                                            + " vehicle==" + (veh == p22train) + " minecartType=" + mt);
                        } catch (Throwable t) {
                            Logger.warn("[probe22] poll diag failed: " + t);
                        }


                        p22HoldKeyR();
                        p22train.getClass().getMethod("onUpdate").invoke(p22train);
                        Object screen = mcField("currentScreen");
                        String name = screen == null ? "null" : screen.getClass().getSimpleName();
                        Logger.warn("[probe22] after cart onUpdate with R held: screen=" + name
                                        + " (want GuiLoco2 = the train GUI, NOT guidebook)");
                        if (screen != null) {
                            shot("p22_train_gui");
                        }
                    }
                    if (p22tick == 45) {

                        p22ReleaseKeyR();
                        Object screen = mcField("currentScreen");
                        String name = screen == null ? "null" : screen.getClass().getSimpleName();
                        Logger.warn("[probe22] screen @t45: " + name + " vehicle="
                                        + player.getClass().getField("vehicle").get(player)
                                        + " cartAlive=" + (p22train != null && p22IsAlive(p22train)));
                        if (screen != null) {
                            shot("p22_train_gui");
                        }
                    }
                    if (p22tick >= 50) {

                        try {
                            mDisplayScreen.invoke(mc, (Object) null);
                        } catch (Throwable ignored) {
                        }
                        try {
                            player.getClass().getMethod("startRiding",
                                            Class.forName("net.minecraft.core.world.IVehicle"))
                                            .invoke(player, new Object[]{null});
                        } catch (Throwable ignored) {
                        }
                        p22stage = 5;
                    }
                } catch (Throwable t) {
                    Logger.warn("[probe22] train test failed: " + t);
                    p22stage = 5;
                }
                return;
            }
            if (p22stage == 5) {
                p22tick++;
                if (p22tick == 30) {
                    Logger.warn("[probe22] probe22 complete");
                    forceDay(w);
                }
                return;
            }
        } catch (Throwable t) {
            Logger.error("[probe22] fatal: " + t, t);
            fail("probe22 crashed: " + t);
        }
    }

    private static void p22CallCanSpawn(World w, Object mob, String form) {
        try {
            Object r = mob.getClass().getMethod("canSpawnHere").invoke(mob);
            Logger.warn("[probe22] canSpawnHere(" + form + ") " + mob.getClass().getSimpleName()
                            + " = " + r + " - NO THROW (fixed)");
        } catch (Throwable t) {
            Throwable c = t.getCause() != null ? t.getCause() : t;
            Logger.warn("[probe22] canSpawnHere(" + form + ") " + mob.getClass().getSimpleName()
                            + " THREW " + c + " (BROKEN - this crashes natural spawning)");
        }
    }

    private static int p22CountParticles(World w, int cx, int cy, int cz) {
        int n = 0;
        try {
            Object engine = mc.getClass().getField("particleEngine").get(mc);
            java.lang.reflect.Field f = engine.getClass().getDeclaredField("particles");
            f.setAccessible(true);
            Object[] layers = (Object[]) f.get(engine);
            if (layers == null) return 0;
            for (Object layer : layers) {
                if (!(layer instanceof java.util.List)) continue;
                for (Object p : (java.util.List<?>) layer) {
                    try {
                        double dx = doubleOf(p, "x") - cx, dy = doubleOf(p, "y") - cy, dz = doubleOf(p, "z") - cz;
                        if (dx * dx + dy * dy + dz * dz < 9.0) n++;
                    } catch (Throwable ignored) {
                        n++;
                    }
                }
            }
        } catch (Throwable t) {
            Logger.warn("[probe22] particle count failed: " + t);
            return -1;
        }
        return n;
    }

    private static int p22CountLightning(World w) {
        int n = 0;
        try {
            java.lang.reflect.Field f = World.class.getDeclaredField("weatherEffects");
            f.setAccessible(true);
            java.util.List<?> l = (java.util.List<?>) f.get(w);
            n = l == null ? 0 : l.size();
        } catch (Throwable ignored) {
        }
        return n;
    }

    private static String p22LightningPos(World w) {
        try {
            java.lang.reflect.Field f = World.class.getDeclaredField("weatherEffects");
            f.setAccessible(true);
            java.util.List<?> l = (java.util.List<?>) f.get(w);
            if (l == null || l.isEmpty()) return "none";
            StringBuilder sb = new StringBuilder();
            for (Object e : l) {
                sb.append('(').append((int) doubleOf(e, "x")).append(',')
                                .append((int) doubleOf(e, "y")).append(',')
                                .append((int) doubleOf(e, "z")).append(')');
            }
            return sb.toString();
        } catch (Throwable t) {
            return "?";
        }
    }

    private static Object spawnP22Train(World w, Object player, double x, double y, double z) {
        try {
            Class<?> c = null;
            for (Object e : com.legacybridge.LegacyEntityRegistry.entities()) {
                Class<?> ec = (Class<?>) e.getClass().getField("entityClass").get(e);
                if (ec.getSimpleName().equals("EntityMinecartBis")) { c = ec; break; }
            }
            if (c == null) return null;
            java.lang.reflect.Constructor<?> ctor = null;
            for (java.lang.reflect.Constructor<?> cc : c.getDeclaredConstructors()) {
                if (cc.getParameterTypes().length == 1 && cc.getParameterTypes()[0].isInstance(w)) ctor = cc;
            }
            ctor.setAccessible(true);
            Object cart = ctor.newInstance(w);

            try {
                java.lang.reflect.Field mt = c.getField("minecartType");
                mt.setInt(cart, 2);
            } catch (Throwable ignored) {
            }
            setEntityPos(cart, x, y, z);
            w.getClass().getMethod("entityJoinedWorld", Class.forName("net.minecraft.core.entity.Entity"))
                            .invoke(w, cart);
            return cart;
        } catch (Throwable t) {
            Logger.warn("[probe22] train spawn error: " + t);
            return null;
        }
    }

    private static boolean p22IsAlive(Object e) {
        try {
            Object r = e.getClass().getMethod("isRemoved").invoke(e);
            return !Boolean.TRUE.equals(r);
        } catch (Throwable t) {
            return false;
        }
    }







    private static boolean p22SynthKeyR() {
        try {
            Class<?> kb = Class.forName("org.lwjgl.input.Keyboard");

            java.lang.reflect.Field kdb = kb.getDeclaredField("keyDownBuffer");
            kdb.setAccessible(true);
            java.nio.ByteBuffer buf = (java.nio.ByteBuffer) kdb.get(null);
            buf.put(19, (byte) 1);

            java.lang.reflect.Field ceF = kb.getDeclaredField("current_event");
            ceF.setAccessible(true);
            Object ev = ceF.get(null);
            java.lang.reflect.Field keyF = ev.getClass().getDeclaredField("key");
            keyF.setAccessible(true);
            keyF.setInt(ev, 19);
            java.lang.reflect.Field stF = ev.getClass().getDeclaredField("state");
            stF.setAccessible(true);
            stF.setBoolean(ev, true);
            java.lang.reflect.Field chF = ev.getClass().getDeclaredField("character");
            chF.setAccessible(true);
            chF.setInt(ev, 'r');
            java.lang.reflect.Field rpF = ev.getClass().getDeclaredField("repeat");
            rpF.setAccessible(true);
            rpF.setBoolean(ev, false);

            java.lang.reflect.Method cbi = mc.getClass().getDeclaredMethod("checkBoundInputs",
                            Class.forName("net.minecraft.client.input.InputDevice"));
            cbi.setAccessible(true);
            Object dev = Class.forName("net.minecraft.client.input.InputDevice")
                            .getField("keyboard").get(null);
            Object res = cbi.invoke(mc, dev);
            Logger.warn("[probe22] synth R: keyDown=1 event=press checkBoundInputs=" + res);
            return Boolean.TRUE.equals(res);
        } catch (Throwable t) {
            Logger.warn("[probe22] synth R failed: " + t);
            return false;
        }
    }



    private static void p22HoldKeyR() {
        try {
            Class<?> kb = Class.forName("org.lwjgl.input.Keyboard");
            java.lang.reflect.Field kdb = kb.getDeclaredField("keyDownBuffer");
            kdb.setAccessible(true);
            java.nio.ByteBuffer buf = (java.nio.ByteBuffer) kdb.get(null);
            buf.put(19, (byte) 1);
        } catch (Throwable t) {
            Logger.warn("[probe22] hold R failed: " + t);
        }
    }

    private static void p22ReleaseKeyR() {
        try {
            Class<?> kb = Class.forName("org.lwjgl.input.Keyboard");
            java.lang.reflect.Field kdb = kb.getDeclaredField("keyDownBuffer");
            kdb.setAccessible(true);
            java.nio.ByteBuffer buf = (java.nio.ByteBuffer) kdb.get(null);
            buf.put(19, (byte) 0);
            java.lang.reflect.Field ceF = kb.getDeclaredField("current_event");
            ceF.setAccessible(true);
            Object ev = ceF.get(null);
            java.lang.reflect.Field stF = ev.getClass().getDeclaredField("state");
            stF.setAccessible(true);
            stF.setBoolean(ev, false);
        } catch (Throwable ignored) {
        }
    }









    private static void runTreetapTest(StringBuilder rep, net.minecraft.core.world.World w, Object player) {
        try {
            Object tap = null, rubWood = null;
            for (com.legacybridge.LegacyContentRegistry.PendingItem p : com.legacybridge.LegacyContentRegistry.items()) {
                if (p.btaItem == null || p.shimItem == null) continue;
                String n = p.shimItem.getClass().getSimpleName();
                if (n.equals("ItemTreetap")) tap = p.btaItem;
            }
            for (com.legacybridge.LegacyContentRegistry.PendingBlock p : com.legacybridge.LegacyContentRegistry.blocks()) {
                if (p.btaBlock == null || p.shimBlock == null) continue;
                if (p.shimBlock.getClass().getSimpleName().equals("BlockRubWood")) rubWood = p.btaBlock;
            }
            if (tap == null || rubWood == null) {
                rep.append("  treetap: SKIPPED (ic2 classes not found)\n");
                Logger.info("[autotest] treetap: skipped (no ItemTreetap/BlockRubWood)");
                return;
            }
            int px = (int) Math.floor(doubleOf(player, "x"));
            int py = groundY(w, px, (int) Math.floor(doubleOf(player, "z")), (int) Math.floor(doubleOf(player, "y")));
            int pz = (int) Math.floor(doubleOf(player, "z"));
            int bx = px + 2, by = py + 2, bz = pz;
            Class<?> posCls = Class.forName("net.minecraft.core.world.pos.TilePos");
            Object tp = posCls.getConstructor(int.class, int.class, int.class).newInstance(bx, by, bz);
            net.minecraft.core.block.Block<?> rb = (net.minecraft.core.block.Block<?>) rubWood;
            w.setBlockTypeData((net.minecraft.core.world.pos.TilePos) tp, rb, 3);
            int metaBefore = w.getBlockMetadata(bx, by, bz);

            Object controller = mcField("playerController");
            Class<?> stackCls = Class.forName("net.minecraft.core.item.ItemStack");
            Class<?> itemCls = Class.forName("net.minecraft.core.item.Item");
            Object stack = stackCls.getConstructor(itemCls, int.class).newInstance(tap, 1);
            Class<?> sideCls = Class.forName("net.minecraft.core.util.helper.Side");
            Object out = controller.getClass().getMethod("useOrPlaceItemStackOnTile",
                            Class.forName("net.minecraft.core.entity.player.Player"),
                            Class.forName("net.minecraft.core.world.World"), stackCls,
                            Class.forName("net.minecraft.core.world.pos.TilePosc"),
                            sideCls, double.class, double.class)
                            .invoke(controller, player, w, stack,
                            tp,
                            sideCls.getField("SOUTH").get(null), 0.5, 0.5);
            int metaAfter = w.getBlockMetadata(bx, by, bz);

            {
                StringBuilder ed = new StringBuilder();
                for (Object e : w.entities.toArray()) {
                    if (e == null) continue;
                    double ex = doubleOf(e, "x"), ey = doubleOf(e, "y"), ez = doubleOf(e, "z");
                    if (Math.abs(ex - bx) > 5 || Math.abs(ey - by) > 5 || Math.abs(ez - bz) > 5) continue;
                    ed.append(e.getClass().getSimpleName()).append('@')
                                    .append((int) ex).append('/').append((int) ey).append('/').append((int) ez).append(' ');
                }
                Logger.info("[autotest] treetap entities near tree: [" + ed + "]");
            }

            boolean resinDropped = false;
            String resinName = "";
            try {
                for (Object e : w.entities.toArray()) {
                    if (e == null) continue;
                    String cn = e.getClass().getSimpleName();
                    if (!cn.contains("Item") && !cn.contains("hl")) continue;
                    double ex = doubleOf(e, "x"), ey = doubleOf(e, "y"), ez = doubleOf(e, "z");
                    if (Math.abs(ex - bx) > 4 || Math.abs(ey - by) > 4 || Math.abs(ez - bz) > 4) continue;
                    Object st = null;
                    try {
                        st = e.getClass().getMethod("getItemStack").invoke(e);
                    } catch (Throwable noSuch) {
                        try {
                            st = e.getClass().getField("item").get(e);
                        } catch (Throwable ignored) {
                        }
                    }
                    if (st != null) {
                        Object it = st.getClass().getMethod("getItem").invoke(st);



                        try {
                            resinName = String.valueOf(it.getClass().getMethod("namespaceId").invoke(it));
                        } catch (Throwable noNs) {
                            resinName = String.valueOf(it);
                        }
                        String sn = it.getClass().getSimpleName();
                        if (resinName.toLowerCase().contains("resin") || resinName.toLowerCase().contains("harz")
                                        || sn.toLowerCase().contains("resin") || sn.toLowerCase().contains("harz")
                                        || sn.toLowerCase().contains("sticky")) {
                            resinDropped = true;
                        }
                        break;
                    }
                }
            } catch (Throwable ignored) {
            }
            rep.append("  treetap: click=").append(out).append(" meta ").append(metaBefore).append("->")
                            .append(metaAfter).append(" resinDropped=").append(resinDropped)
                            .append(" (").append(resinName).append(")\n");
            Logger.info("[autotest] treetap: click=" + out + " meta " + metaBefore + "->" + metaAfter
                            + " resinDropped=" + resinDropped + " (" + resinName + ")");
        } catch (Throwable t) {
            rep.append("  treetap: FAILED ").append(t).append('\n');
            Logger.warn("[autotest] treetap: " + t);
        }
    }












    private static void runExtractorTest(StringBuilder rep, net.minecraft.core.world.World w, Object player) {
        try {
            Object machineBlockItem = null;
            String blkCls = "";
            try {
                java.util.List<com.legacybridge.LegacyContentRegistry.PendingBlock> bl =
                                com.legacybridge.LegacyContentRegistry.blocks();
                for (com.legacybridge.LegacyContentRegistry.PendingBlock pb : bl) {
                    if (pb.shimBlock == null) continue;
                    if (pb.shimBlock.getClass().getSimpleName().equals("BlockMachine")) {
                        machineBlockItem = ((net.minecraft.core.block.Block<?>) pb.btaBlock).asItem();
                        blkCls = pb.shimBlock.getClass().getName();
                        break;
                    }
                }
            } catch (Throwable ignored) {
            }
            if (machineBlockItem == null) {
                rep.append("  extractor: SKIPPED (ic2 BlockMachine not found)\n");
                return;
            }
            int px = (int) Math.floor(doubleOf(player, "x"));
            int pz = (int) Math.floor(doubleOf(player, "z"));
            int py = groundY(w, px, pz, (int) Math.floor(doubleOf(player, "y")));
            int bx = px + 2, by = py + 1, bz = pz + 4;
            Class<?> stackCls = Class.forName("net.minecraft.core.item.ItemStack");
            Object stack = stackCls.getConstructor(Class.forName("net.minecraft.core.item.Item"), int.class, int.class)
                            .newInstance(machineBlockItem, 1, 4);
            Object controller = mcField("playerController");
            Object tp = Class.forName("net.minecraft.core.world.pos.TilePos")
                            .getConstructor(int.class, int.class, int.class).newInstance(bx, by, bz);
            Object out = controller.getClass().getMethod("useOrPlaceItemStackOnTile",
                            Class.forName("net.minecraft.core.entity.player.Player"),
                            Class.forName("net.minecraft.core.world.World"), stackCls,
                            Class.forName("net.minecraft.core.world.pos.TilePosc"),
                            Class.forName("net.minecraft.core.util.helper.Side"), double.class, double.class)
                            .invoke(controller, player, w, stack, tp,
                            Class.forName("net.minecraft.core.util.helper.Side").getField("SOUTH").get(null), 0.5, 0.5);


            int data = w.getBlockMetadata(bx, by, bz + 1);
            Object te = w.getTileEntity(new net.minecraft.core.world.pos.TilePos(bx, by, bz + 1));
            String teCls = te == null ? "null" : te.getClass().getName();
            boolean teOk = te != null && teCls.endsWith("TileEntityExtractor");
            Logger.info("[autotest] extractor place: click=" + out + " blockData=" + data + " TE=" + teCls);
            rep.append("  extractor place: TE=").append(teCls).append(teOk ? " (CORRECT)" : " (WRONG/MISSING)").append('\n');
            if (te != null) {


                try {
                    Object stack2 = stackCls.getConstructor(Class.forName("net.minecraft.core.item.Item"), int.class)
                                    .newInstance(machineBlockItem, 1);
                    Object rtp = Class.forName("net.minecraft.core.world.pos.TilePos")
                            .getConstructor(int.class, int.class, int.class).newInstance(bx, by, bz + 1);
                    Object out2 = controller.getClass().getMethod("useOrPlaceItemStackOnTile",
                                    Class.forName("net.minecraft.core.entity.player.Player"),
                                    Class.forName("net.minecraft.core.world.World"), stackCls,
                                    Class.forName("net.minecraft.core.world.pos.TilePosc"),
                                    Class.forName("net.minecraft.core.util.helper.Side"), double.class, double.class)
                                    .invoke(controller, player, w, stack2, rtp,
                                    Class.forName("net.minecraft.core.util.helper.Side").getField("SOUTH").get(null), 0.5, 0.5);
                    Object screen = mcField("currentScreen");
                    Logger.info("[autotest] extractor GUI: click=" + out2 + " screen="
                            + (screen == null ? "null" : screen.getClass().getName()));
                    rep.append("  extractor GUI: screen=")
                            .append(screen == null ? "null" : screen.getClass().getSimpleName()).append('\n');
                    shot("extractor_gui");
                    mDisplayScreen.invoke(mc, (Object) null);
                } catch (Throwable t) {
                    rep.append("  extractor GUI: CRASH ").append(t).append('\n');
                    Logger.warn("[autotest] extractor GUI failed: " + t);
                }
            }
        } catch (Throwable t) {
            rep.append("  extractor: FAILED ").append(t).append('\n');
        }
    }




    private static void runDescriptionCheck(StringBuilder rep) {
        try {
            java.util.Map<String, int[]> byMod = new java.util.TreeMap<String, int[]>();
            java.util.List<String> missing = new java.util.ArrayList<String>();
            for (com.legacybridge.LegacyContentRegistry.PendingItem p : com.legacybridge.LegacyContentRegistry.items()) {
                if (p.btaItem == null) continue;
                int[] c = byMod.get(p.modId);
                if (c == null) { c = new int[2]; byMod.put(p.modId, c); }
                c[0]++;
                String key = itemKeyOf(p);
                String desc = translateOrNull(key + ".desc");
                if (desc == null || desc.trim().isEmpty()) {
                    c[1]++;
                    if (missing.size() < 12) missing.add(p.modId + ":" + p.display);
                }
            }
            for (com.legacybridge.LegacyContentRegistry.PendingBlock p : com.legacybridge.LegacyContentRegistry.blocks()) {
                if (p.btaBlock == null) continue;
                int[] c = byMod.get(p.modId);
                if (c == null) { c = new int[2]; byMod.put(p.modId, c); }
                c[0]++;
                String desc = translateOrNull("tile." + p.modId + "." + p.slug + ".desc");
                if (desc == null || desc.trim().isEmpty()) {
                    c[1]++;
                    if (missing.size() < 12) missing.add(p.modId + ":" + p.display);
                }
            }
            StringBuilder sb = new StringBuilder();
            for (java.util.Map.Entry<String, int[]> e : byMod.entrySet()) {
                sb.append("  ").append(e.getKey()).append(": ")
                        .append(e.getValue()[1]).append("/").append(e.getValue()[0])
                        .append(" missing descriptions\n");
            }
            rep.append("  description audit:\n").append(sb);
            if (!missing.isEmpty()) {
                rep.append("  first missing: ").append(missing).append('\n');
            }
            Logger.info("[autotest] description audit:\n" + sb + (missing.isEmpty() ? "" : " missing: " + missing));
        } catch (Throwable t) {
            rep.append("  descriptions: FAILED ").append(t).append('\n');
        }
    }





    private static void runPerTypeArmorCheck(StringBuilder rep, Object player) {
        try {

            Object piece = null;
            String pieceName = null;




            for (com.legacybridge.LegacyContentRegistry.PendingItem p : com.legacybridge.LegacyContentRegistry.items()) {
                if (p.shimItem instanceof net.minecraft.src.ItemArmor && p.btaItem != null) {
                    if (com.legacybridge.LegacyArmorBridge.patchedStatsFor(p.modId, p.btaItem) != null) {
                        piece = p.btaItem;
                        pieceName = p.display;
                        break;
                    }
                }
            }
            if (piece == null) {
                for (com.legacybridge.LegacyContentRegistry.PendingItem p : com.legacybridge.LegacyContentRegistry.items()) {
                    if (p.shimItem instanceof net.minecraft.src.ItemArmor && p.btaItem != null) {
                        piece = p.btaItem;
                        pieceName = p.display;
                        break;
                    }
                }
            }
            if (piece == null) {
                rep.append("  perTypeArmor: SKIPPED (no legacy armor)\n");
                return;
            }



            Class<?> stackCls = Class.forName("net.minecraft.core.item.ItemStack");
            Object stack = stackCls.getConstructor(Class.forName("net.minecraft.core.item.Item"), int.class)
                            .newInstance(piece, 1);
            Object pieceShape = null;
            try {
                pieceShape = piece.getClass().getMethod("getArmorShape").invoke(piece);
            } catch (Throwable t) {
                rep.append("  perTypeArmor: SKIPPED (no shape)\n");
                return;
            }
            try {
                player.getClass().getMethod("setItemInArmorSlot",
                                Class.forName("net.minecraft.core.enums.IArmorShape"), stackCls)
                                .invoke(player, pieceShape, stack);
            } catch (Throwable t) {
                rep.append("  perTypeArmor: SKIPPED (cannot equip: ").append(t).append(")\n");
                return;
            }
            java.util.List<Object> types = new java.util.ArrayList<Object>();
            Object[] valsArr = null;
            try {
                Object lv = Class.forName("net.minecraft.core.util.helper.DamageType")
                        .getMethod("values").invoke(null);
                if (lv instanceof java.util.List) types.addAll((java.util.List<?>) lv);
            } catch (Throwable ignored) {
            }
            if (types.isEmpty() && Class.forName("net.minecraft.core.util.helper.DamageType").isEnum()) {
                types.addAll(java.util.Arrays.asList(
                        (Object[]) Class.forName("net.minecraft.core.util.helper.DamageType").getEnumConstants()));
            }
            StringBuilder line = new StringBuilder();
            java.util.List<Float> vals = new java.util.ArrayList<Float>();
            for (Object dt : types) {
                try {
                    Float v = (Float) player.getClass()
                            .getMethod("getTotalProtectionAmount", Class.forName("net.minecraft.core.util.helper.DamageType"))
                            .invoke(player, dt);
                    line.append(dt).append("=").append(Math.round(v * 100)).append("% ");
                    vals.add(v);
                } catch (Throwable t) {
                    line.append(dt).append("=ERR ");
                }
            }



            java.util.Map<String, Float> byName = new java.util.LinkedHashMap<String, Float>();
            try {
                java.util.List<Object> ordered = new java.util.ArrayList<Object>();
                Object lv = Class.forName("net.minecraft.core.util.helper.DamageType").getMethod("values").invoke(null);
                if (lv instanceof java.util.List) ordered.addAll((java.util.List<?>) lv);
                for (Object dt : ordered) byName.put(String.valueOf(dt).toUpperCase(), valOf(dt, player));
            } catch (Throwable ignored) {
            }
            Float c = byName.get("COMBAT"), b = byName.get("BLAST"), f = byName.get("FIRE");
            boolean distinct = c != null && b != null && f != null
                    && (!(Math.abs(c - b) < 0.001f) || !(Math.abs(c - f) < 0.001f));
            Logger.info("[autotest] perTypeArmor " + pieceName + ": " + line
                    + (distinct ? " (4 independent values)" : " (combat/blast/fire identical - patch not applied)"));
            rep.append("  perTypeArmor ").append(pieceName).append(": ").append(line)
                    .append(distinct ? " [INDEPENDENT]" : " [3-IDENTICAL - PATCH NOT APPLIED]").append('\n');

            try {
                player.getClass().getMethod("setItemInArmorSlot",
                                Class.forName("net.minecraft.core.enums.IArmorShape"), stackCls)
                                .invoke(player, pieceShape, (Object) null);
            } catch (Throwable ignored) {
            }
        } catch (Throwable t) {
            rep.append("  perTypeArmor: FAILED ").append(t).append('\n');
        }
    }



    private static void runTrainIconCheck(StringBuilder rep) {
        try {
            for (com.legacybridge.LegacyModContainer c : com.legacybridge.LegacyBridge.get()
                            .getModManager().getLoaded()) {
                if (!"train".equals(c.id)) continue;
                com.legacybridge.LegacyConfigManager.PatchData pd =
                                com.legacybridge.LegacyConfigManager.patchFor(c.id, c.jar, c.parentJar);
                String icon = pd != null ? pd.meta.icon : null;
                if (icon == null) {
                    rep.append("  trainIcon: NO PATCH ICON (patch not found for train)\n");
                    Logger.warn("[autotest] trainIcon: patch not found for train content");
                    continue;
                }
                java.util.List<java.io.File> js = new java.util.ArrayList<java.io.File>();
                if (c.jar != null) js.add(c.jar);
                if (c.parentJar != null && !c.parentJar.equals(c.jar)) js.add(c.parentJar);
                String found = null;
                for (java.io.File j : js) {
                    try {
                        java.util.zip.ZipFile zf = new java.util.zip.ZipFile(j);
                        if (zf.getEntry(icon) != null) found = j.getName() + "!" + icon;
                        zf.close();
                    } catch (Throwable ignored) {
                    }
                    if (found != null) break;
                }
                Logger.info("[autotest] trainIcon: " + icon + " -> " + found);
                rep.append("  trainIcon: ").append(found == null ? "MISSING (" + icon + ")" : found).append('\n');
            }
        } catch (Throwable t) {
            rep.append("  trainIcon: FAILED ").append(t).append('\n');
        }
    }

    private static float valOf(Object damageType, Object player) {
        try {
            Float v = (Float) player.getClass()
                    .getMethod("getTotalProtectionAmount", Class.forName("net.minecraft.core.util.helper.DamageType"))
                    .invoke(player, damageType);
            return v == null ? 0f : v;
        } catch (Throwable t) {
            return 0f;
        }
    }

    private static void runArmorMatchDiag(StringBuilder rep) {


        try {
            java.util.List<com.legacybridge.LegacyContentRegistry.PendingItem> pil =
                            com.legacybridge.LegacyContentRegistry.items();
            for (com.legacybridge.LegacyContentRegistry.PendingItem pi : pil) {
                if (!(pi.shimItem instanceof net.minecraft.src.ItemArmor)) continue;
                String desc = com.legacybridge.LegacyConfigManager.descriptionFor(
                                pi.modId, "item", pi.slug, pi.shimItem.getClass().getName(), pi.display);
                Object st = com.legacybridge.LegacyArmorBridge.patchedStatsFor(pi.modId, pi.btaItem);
                Logger.info("[autotest] armorDiag " + pi.display
                        + " mod=" + pi.modId + " slug=" + pi.slug
                        + " cls=" + pi.shimItem.getClass().getName()
                        + " desc=" + (desc == null ? "null" : ("[" + desc + "]"))
                        + " stats=" + st);
                rep.append("  armorDiag ").append(pi.display).append(": desc=")
                        .append(desc == null ? "null" : "ok").append(" stats=")
                        .append(st == null ? "null" : "ok").append('\n');
                if (rep.length() > 4000) break;
            }
        } catch (Throwable t) {
            rep.append("  armorDiag FAILED ").append(t).append('\n');
        }
    }

    private static String itemKeyOf(com.legacybridge.LegacyContentRegistry.PendingItem p) {
        try {
            Object k = p.btaItem.getClass().getMethod("getKey").invoke(p.btaItem);
            String s = String.valueOf(k);
            if (s != null && s.startsWith("item.")) return s;
            return "item." + s;
        } catch (Throwable t) {
            return "item." + p.modId + "." + p.slug;
        }
    }

    private static String translateOrNull(String key) {
        try {
            Object i18n = Class.forName("net.minecraft.core.lang.I18n").getMethod("getInstance").invoke(null);
            Object v = i18n.getClass().getMethod("translateKey", String.class).invoke(i18n, key);
            String s = v == null ? null : String.valueOf(v);
            return (s == null || s.equals(key)) ? null : s;
        } catch (Throwable t) {
            return null;
        }
    }

    private static void runCouplingTest(StringBuilder rep, net.minecraft.core.world.World w, Object player) {
        try {



            Class<?> mcBis = null;
            for (Object e : com.legacybridge.LegacyEntityRegistry.entities()) {
                Class<?> ec = (Class<?>) e.getClass().getField("entityClass").get(e);
                if (ec.getSimpleName().equals("EntityMinecartBis")) { mcBis = ec; break; }
            }
            if (mcBis == null) {
                rep.append("  coupling: SKIPPED (train mod not loaded)\n");
                return;
            }
            int px = (int) Math.floor(doubleOf(player, "x"));
            int py = groundY(w, px, (int) Math.floor(doubleOf(player, "z")), (int) Math.floor(doubleOf(player, "y")));
            int pz = (int) Math.floor(doubleOf(player, "z"));



            java.lang.reflect.Constructor<?> cc = mcBis.getConstructor(
                            net.minecraft.core.world.World.class, double.class, double.class, double.class, int.class);



            Object rail = null;
            try {
                rail = Class.forName("net.minecraft.core.block.Blocks").getField("RAIL").get(null);
            } catch (Throwable t) {
                for (java.lang.reflect.Field f : Class.forName("net.minecraft.core.block.Blocks").getFields()) {
                    if (f.getName().toLowerCase().contains("rail")
                                    && !java.lang.reflect.Modifier.isStatic(f.getModifiers())) {
                        rail = f.get(null); break;
                    }
                }
            }
            if (rail == null) {
                rep.append("  coupling: SKIPPED (no vanilla rail)\n");
                return;
            }



            for (int z = pz + 2; z <= pz + 10; z++) {
                w.setBlockTypeData(new net.minecraft.core.world.pos.TilePos(px, py + 1, z),
                                (net.minecraft.core.block.Block<?>) rail, 0);
            }





            Object cartItem = null;
            String cartName = "?";
            try {
                java.util.List<com.legacybridge.LegacyContentRegistry.PendingItem> pil =
                                com.legacybridge.LegacyContentRegistry.items();
                for (com.legacybridge.LegacyContentRegistry.PendingItem pi : pil) {
                    if (pi.shimItem != null && pi.shimItem.getClass().getSimpleName().equals("ItemMinecartBis")
                                    && pi.btaItem != null) {
                        cartItem = pi.btaItem;
                        cartName = pi.display;
                        break;
                    }
                }
            } catch (Throwable ignored) {
            }
            if (cartItem == null) {
                rep.append("  coupling: SKIPPED (no ItemMinecartBis item)\n");
                return;
            }
            Class<?> stackCls = Class.forName("net.minecraft.core.item.ItemStack");
            Object controller = mcField("playerController");
            java.lang.reflect.Method placeM = controller.getClass().getMethod("useOrPlaceItemStackOnTile",
                            Class.forName("net.minecraft.core.entity.player.Player"),
                            Class.forName("net.minecraft.core.world.World"), stackCls,
                            Class.forName("net.minecraft.core.world.pos.TilePosc"),
                            Class.forName("net.minecraft.core.util.helper.Side"), double.class, double.class);
            Object iSA = stackCls.getConstructor(Class.forName("net.minecraft.core.item.Item"), int.class)
                            .newInstance(cartItem, 1);
            Object iSB = stackCls.getConstructor(Class.forName("net.minecraft.core.item.Item"), int.class)
                            .newInstance(cartItem, 1);
            Object tpA = Class.forName("net.minecraft.core.world.pos.TilePos")
                            .getConstructor(int.class, int.class, int.class).newInstance(px, py + 1, pz + 4);
            Object tpB = Class.forName("net.minecraft.core.world.pos.TilePos")
                            .getConstructor(int.class, int.class, int.class).newInstance(px, py + 1, pz + 6);
            Object rA = placeM.invoke(controller, player, w, iSA, tpA,
                            Class.forName("net.minecraft.core.util.helper.Side").getField("SOUTH").get(null), 0.5, 0.5);
            Object rB = placeM.invoke(controller, player, w, iSB, tpB,
                            Class.forName("net.minecraft.core.util.helper.Side").getField("SOUTH").get(null), 0.5, 0.5);
            Logger.info("[autotest] coupling item place A=" + rA + " B=" + rB
                    + " at " + px + "/" + (py + 1) + "/" + (pz + 4) + " and z+6");

            java.util.List<Object> carts = new java.util.ArrayList<Object>();
            try {


                java.util.Collection<Object> ents =
                                (java.util.Collection<Object>) w.getClass().getField("entities").get(w);
                for (Object e : ents.toArray()) {
                    if (e == null) continue;
                    if (e.getClass().getSimpleName().equals("EntityMinecartBis")
                                    && Math.abs(doubleOf(e, "x") - (px + 0.5)) < 6
                                    && Math.abs(doubleOf(e, "z") - (pz + 4.0)) < 12) {
                        carts.add(e);
                    }
                }
            } catch (Throwable t) {
                Logger.warn("[autotest] coupling entity scan failed: " + t);
            }
            Logger.info("[autotest] coupling spawned " + carts.size() + " cart(s) via item placement ("
                            + cartName + " item)");
            if (carts.size() < 2) {
                rep.append("  coupling: SPAWN FAILED (").append(carts.size()).append(" carts)\n");
                return;
            }


            Object a = carts.get(0), b = carts.get(1);
            double best = Double.MAX_VALUE;
            for (int ci = 0; ci < carts.size(); ci++) {
                for (int cj = ci + 1; cj < carts.size(); cj++) {
                    double d = Math.hypot(doubleOf(carts.get(ci), "x") - doubleOf(carts.get(cj), "x"),
                            doubleOf(carts.get(ci), "z") - doubleOf(carts.get(cj), "z"));
                    if (d < best) { best = d; a = carts.get(ci); b = carts.get(cj); }
                }
            }
            if (doubleOf(a, "z") > doubleOf(b, "z")) { Object t = a; a = b; b = t; }
            Logger.info("[autotest] coupling pair distance=" + String.format("%.2f", best));



            java.lang.reflect.Field mxf = mcBis.getField("xd");
            mxf.setDouble(a, 0.0);
            java.lang.reflect.Field mzf = mcBis.getField("zd");
            mzf.setDouble(a, 0.25);
            double ax0 = doubleOf(a, "x"), az0 = doubleOf(a, "z");
            double bx0 = doubleOf(b, "x"), bz0 = doubleOf(b, "z");


            Logger.info("[autotest] coupling: A at " + doubleOf(a, "x") + "/" + doubleOf(a, "y") + "/" + doubleOf(a, "z")
                            + " B at " + doubleOf(b, "x") + "/" + doubleOf(b, "y") + "/" + doubleOf(b, "z"));



            try {
                java.lang.reflect.Method pushM = null;
                for (java.lang.reflect.Method m : mcBis.getMethods()) {
                    if (!m.getName().equals("push")) continue;
                    Class<?>[] pt = m.getParameterTypes();
                    if (pt.length == 1 && pt[0].getName().endsWith("Entity")) { pushM = m; break; }
                }
                if (pushM != null) {
                    double bz0m = doubleOf(b, "z");
                    java.lang.reflect.Field zdF = mcBis.getField("zd");
                    double aZd = zdF.getDouble(a);
                    pushM.invoke(b, a);
                    double bzAfter = doubleOf(b, "z");
                    double bZd = zdF.getDouble(b);
                    Logger.info("[autotest] coupling direct push: B z " + bz0m + "->" + bzAfter
                            + " B.zd " + aZd + " motion->" + bZd);
                    rep.append("  coupling direct: B.zd=").append(bZd).append('\n');
                } else {
                    Logger.warn("[autotest] coupling: no push(Entity) method on EntityMinecartBis");
                }
            } catch (Throwable t) {
                Logger.warn("[autotest] coupling direct push failed: " + t);
            }



            {
                StringBuilder di = new StringBuilder();
                for (Object c : new Object[]{a, b}) {
                    int ctype = 0;
                    try { ctype = c.getClass().getField("minecartType").getInt(c); } catch (Throwable ignored) { }
                    double cx = doubleOf(c, "x"), cy = doubleOf(c, "y"), cz = doubleOf(c, "z");
                    double mxd = 0, mzd = 0;
                    try {
                        mxd = c.getClass().getField("xd").getDouble(c);
                        mzd = c.getClass().getField("zd").getDouble(c);
                    } catch (Throwable ignored) { }
                    int below = 0;
                    String belowCls = "?";
                    try {
                        Object bw = c.getClass().getField("worldObj").get(c);
                        below = (Integer) bw.getClass().getMethod("getBlockId", int.class, int.class, int.class)
                                        .invoke(bw, (int) Math.floor(cx), (int) Math.floor(cy) - 1, (int) Math.floor(cz));
                        Object bb = bw.getClass().getMethod("getBlock", int.class, int.class, int.class)
                                        .invoke(bw, (int) Math.floor(cx), (int) Math.floor(cy) - 1, (int) Math.floor(cz));
                        belowCls = bb == null ? "null" : bb.getClass().getSimpleName() + "#" + ((net.minecraft.core.block.Block<?>) bb).id();
                    } catch (Throwable t) {
                        belowCls = "err:" + t;
                    }
                    boolean og = false;
                    try { og = c.getClass().getField("onGround").getBoolean(c); } catch (Throwable ignored) { }
                    di.append("cart type=").append(ctype)
                            .append(" pos=").append(String.format("%.2f/%.2f/%.2f", cx, cy, cz))
                            .append(" motion=").append(String.format("%.3f/%.3f", mxd, mzd))
                            .append(" onGround=").append(og)
                            .append(" below=").append(below).append(" (").append(belowCls).append(")\n");
                }
                Logger.info("[autotest] coupling cart state:\n" + di);
                rep.append("  coupling carts: type/pos/motion/below logged\n");
            }

            for (int i = 0; i < 60; i++) {
                try {
                    mcBis.getMethod("onUpdate").invoke(a);
                    mcBis.getMethod("onUpdate").invoke(b);
                } catch (Throwable t) {
                    if (i == 0) Logger.warn("[autotest] coupling tick failed: " + t);
                    break;
                }
            }
            double ad = Math.hypot(doubleOf(a, "x") - ax0, doubleOf(a, "z") - az0);
            double bd = Math.hypot(doubleOf(b, "x") - bx0, doubleOf(b, "z") - bz0);
            rep.append("  coupling: aMoved=").append(String.format("%.2f", ad))
                            .append(" bMoved=").append(String.format("%.2f", bd)).append('\n');
            Logger.info("[autotest] coupling: aMoved=" + String.format("%.2f", ad)
                            + " bMoved=" + String.format("%.2f", bd)
                            + (bd > 0.05 ? " (coupled: B reacted to A)" : " (NOT coupled - check entity collision)"));
        } catch (Throwable t) {
            rep.append("  coupling: FAILED ").append(t).append('\n');
            Logger.warn("[autotest] coupling: " + t);
        }
    }





    private static void round15Checks(World w, Object player) {
        StringBuilder rep = new StringBuilder("\n[autotest] ===== round15 checks =====\n");
        try { runTreetapTest(rep, w, player); } catch (Throwable t) { rep.append("  treetap: EX ").append(t).append('\n'); }
        try { runCouplingTest(rep, w, player); } catch (Throwable t) { rep.append("  coupling: EX ").append(t).append('\n'); }
        try { runReactorTest(rep, w, player); } catch (Throwable t) { rep.append("  reactor: EX ").append(t).append('\n'); }

        try { runExtractorTest(rep, w, player); } catch (Throwable t) { rep.append("  extractor: EX ").append(t).append('\n'); }
        try { runDescriptionCheck(rep); } catch (Throwable t) { rep.append("  descriptions: EX ").append(t).append('\n'); }
        try { runPerTypeArmorCheck(rep, player); } catch (Throwable t) { rep.append("  perTypeArmor: EX ").append(t).append('\n'); }
        try { runArmorMatchDiag(rep); } catch (Throwable t) { rep.append("  armorDiag: EX ").append(t).append('\n'); }
        try { runTrainIconCheck(rep); } catch (Throwable t) { rep.append("  trainIcon: EX ").append(t).append('\n'); }
        try { runWearTest(rep, player); } catch (Throwable t) { rep.append("  wear: EX ").append(t).append('\n'); }
        try { runBlockRenderTest(rep, player); } catch (Throwable t) { rep.append("  blockrender: EX ").append(t).append('\n'); }
        try { runEntity73Test(rep, w, player); } catch (Throwable t) { rep.append("  entities73: EX ").append(t).append('\n'); }
        Logger.info(rep.toString());
        try {
            java.io.PrintWriter pw = new java.io.PrintWriter(new java.io.FileWriter(
                    new File("legacybridge", "round15-report.txt")));
            pw.println(rep);
            pw.close();
        } catch (Throwable ignored) {
        }
    }





    private static void runReactorTest(StringBuilder rep, World w, Object player) {
        try {
            Object genItem = null;





            try {
                java.lang.reflect.Field il = Class.forName("net.minecraft.core.item.Item")
                                .getField("itemsList");
                Object[] itemsList = (Object[]) il.get(null);
                for (Object o : itemsList) {
                    if (o == null) continue;
                    if ("ItemGenerator".equals(o.getClass().getSimpleName())) { genItem = o; break; }
                }
            } catch (Throwable ignored) {
            }
            if (genItem == null) {
                for (com.legacybridge.LegacyContentRegistry.PendingItem p : com.legacybridge.LegacyContentRegistry.items()) {
                    if (p.shimItem == null) continue;
                    if (p.shimItem.getClass().getSimpleName().equals("ItemGenerator")) { genItem = p.btaItem; break; }
                }
            }
            if (genItem == null) {
                rep.append("  reactor: SKIPPED (ic2 ItemGenerator not found)\n");
                return;
            }
            int px = (int) Math.floor(doubleOf(player, "x"));
            int pz = (int) Math.floor(doubleOf(player, "z"));
            int py = groundY(w, px, pz, (int) Math.floor(doubleOf(player, "y")));





            int bx = px + 2, by = py + 1, bz = pz + 2;
            Class<?> stackCls = Class.forName("net.minecraft.core.item.ItemStack");


            Object stack = stackCls.getConstructor(Class.forName("net.minecraft.core.item.Item"), int.class, int.class)
                            .newInstance(genItem, 1, 5);
            Object controller = mcField("playerController");
            Class<?> posCls = Class.forName("net.minecraft.core.world.pos.TilePos");
            Class<?> poscCls = Class.forName("net.minecraft.core.world.pos.TilePosc");
            Object tp = posCls.getConstructor(int.class, int.class, int.class).newInstance(bx, by, bz);

            Object rtp = posCls.getConstructor(int.class, int.class, int.class).newInstance(bx, by, bz + 1);
            Object out = controller.getClass().getMethod("useOrPlaceItemStackOnTile",
                            Class.forName("net.minecraft.core.entity.player.Player"),
                            Class.forName("net.minecraft.core.world.World"), stackCls,
                            poscCls, Class.forName("net.minecraft.core.util.helper.Side"), double.class, double.class)
                            .invoke(controller, player, w, stack,
                            tp,
                            Class.forName("net.minecraft.core.util.helper.Side").getField("SOUTH").get(null), 0.5, 0.5);
            int data = w.getBlockMetadata(bx, by, bz + 1);
            Object te = w.getTileEntity(new net.minecraft.core.world.pos.TilePos(bx, by, bz + 1));
            String teCls = te == null ? "null" : te.getClass().getName();
            rep.append("  reactor place: click=").append(out).append(" blockData=").append(data)
                            .append(" TE=").append(teCls).append('\n');
            Logger.info("[autotest] reactor place: click=" + out + " blockData=" + data + " TE=" + teCls);


            if (te != null) {
                Object stack2 = stackCls.getConstructor(Class.forName("net.minecraft.core.item.Item"), int.class)
                                .newInstance(genItem, 1);
                Object out2 = controller.getClass().getMethod("useOrPlaceItemStackOnTile",
                                Class.forName("net.minecraft.core.entity.player.Player"),
                                Class.forName("net.minecraft.core.world.World"), stackCls,
                                poscCls, Class.forName("net.minecraft.core.util.helper.Side"), double.class, double.class)
                                .invoke(controller, player, w, stack2,
                                rtp,
                                Class.forName("net.minecraft.core.util.helper.Side").getField("SOUTH").get(null), 0.5, 0.5);
                Object screen = mcField("currentScreen");
                rep.append("  reactor GUI: click=").append(out2).append(" screen=")
                                .append(screen == null ? "null" : screen.getClass().getName()).append('\n');
                Logger.info("[autotest] reactor GUI: click=" + out2 + " screen="
                                + (screen == null ? "null" : screen.getClass().getName()));

                int okTicks = 0;
                for (int i = 0; i < 20; i++) {
                    try {
                        te.getClass().getMethod("updateEntity").invoke(te);
                        okTicks++;
                    } catch (NoSuchMethodException nm) {
                        break;
                    } catch (Throwable t) {
                        rep.append("  reactor tick ").append(i).append(" threw ").append(t).append('\n');
                        break;
                    }
                }
                rep.append("  reactor ticks: ").append(okTicks).append("/20 ok\n");
                requestScreenshot("reactor_gui");

                mc.getClass().getMethod("displayScreen", Class.forName("net.minecraft.client.gui.Screen"))
                                .invoke(mc, (Object) null);
            }
        } catch (Throwable t) {
            rep.append("  reactor: FAILED ").append(t).append('\n');
            Logger.warn("[autotest] reactor: " + t);
        }
    }




    private static void runWearTest(StringBuilder rep, Object player) {
        try {
            Object piece = null;
            String modId = null;
            for (com.legacybridge.LegacyContentRegistry.PendingItem p : com.legacybridge.LegacyContentRegistry.items()) {
                if (p.btaItem == null || p.shimItem == null) continue;
                if (!(p.shimItem instanceof net.minecraft.src.ItemArmor)) continue;
                if (p.shimItem.getClass().getName().startsWith("ic2.")) { piece = p.btaItem; modId = p.modId; break; }
            }
            if (piece == null) {
                rep.append("  wear: SKIPPED (no legacy armor found)\n");
                return;
            }
            Class<?> stackCls = Class.forName("net.minecraft.core.item.ItemStack");
            Class<?> shapeIface = Class.forName("net.minecraft.core.enums.IArmorShape");
            Object shape = Class.forName("net.minecraft.core.item.IArmorItem")
                            .getMethod("getArmorShape").invoke(piece);
            Class<?> dtEnum = Class.forName("net.minecraft.core.util.helper.DamageType");
            Object combat = dtEnum.getField("COMBAT").get(null);
            java.lang.reflect.Method prot = player.getClass().getMethod(
                            "getTotalProtectionAmount", dtEnum);
            Object slotShape = shape;

            Object full = stackCls.getConstructor(Class.forName("net.minecraft.core.item.Item"), int.class, int.class)
                            .newInstance(piece, 1, 0);
            player.getClass().getMethod("setItemInArmorSlot", shapeIface, stackCls)
                            .invoke(player, slotShape, full);



            Class<?> decl = prot.getDeclaringClass();
            rep.append("  wear: method declared by ").append(decl.getName()).append('\n');
            Logger.info("[autotest] wear: method declared by " + decl.getName());
            float pFull = (Float) prot.invoke(player, combat);

            int maxDmg = (Integer) piece.getClass().getMethod("getMaxDamage").invoke(piece);
            Object half = stackCls.getConstructor(Class.forName("net.minecraft.core.item.Item"), int.class, int.class)
                            .newInstance(piece, 1, maxDmg / 2);
            player.getClass().getMethod("setItemInArmorSlot", shapeIface, stackCls)
                            .invoke(player, slotShape, half);
            float pHalf = (Float) prot.invoke(player, combat);

            Object broken = stackCls.getConstructor(Class.forName("net.minecraft.core.item.Item"), int.class, int.class)
                            .newInstance(piece, 1, (int) (maxDmg * 0.95));
            player.getClass().getMethod("setItemInArmorSlot", shapeIface, stackCls)
                            .invoke(player, slotShape, broken);
            float pBroken = (Float) prot.invoke(player, combat);
            player.getClass().getMethod("setItemInArmorSlot", shapeIface, stackCls)
                            .invoke(player, slotShape, null);

            try {
                Object cur = player.getClass().getMethod("getItemInArmorSlot", shapeIface).invoke(player, slotShape);
                Logger.info("[autotest] wear diag: slot stack=" + (cur == null ? "null"
                        : cur.getClass().getMethod("getItemDamageForDisplay").invoke(cur) + "/" + cur.getClass().getMethod("getMaxDamage").invoke(cur)
                        + " item=" + cur.getClass().getMethod("getItem").invoke(cur).getClass().getSimpleName()));
            } catch (Throwable t) {
                Logger.warn("[autotest] wear diag failed: " + t);
            }
            rep.append("  wear: piece=").append(piece.getClass().getSimpleName())
                            .append(" mod=").append(modId)
                            .append(" full=").append(pFull)
                            .append(" 50%=").append(pHalf)
                            .append(" 95%=").append(pBroken).append('\n');
            Logger.info("[autotest] wear: full=" + pFull + " 50%=" + pHalf + " 95%=" + pBroken
                            + " (custom-stats rule: constant is EXPECTED while the patch carries armor stats)");




            try {
                Object pd = com.legacybridge.LegacyConfigManager.patchFor(modId, null);
                Object meta = pd.getClass().getField("meta").get(pd);
                java.lang.reflect.Field wf = meta.getClass().getField("wearProtection");
                wf.set(meta, null);
                Object entries = pd.getClass().getField("entries").get(pd);
                java.util.Collection<?> entryValues = entries instanceof java.util.Map
                                ? ((java.util.Map<?, ?>) entries).values() : (java.util.Collection<?>) entries;
                for (Object e : entryValues) {
                    try { e.getClass().getField("armorCustom").set(e, null); } catch (Throwable ignored) {}
                }
                Object fullS = stackCls.getConstructor(Class.forName("net.minecraft.core.item.Item"), int.class, int.class)
                                .newInstance(piece, 1, 0);
                player.getClass().getMethod("setItemInArmorSlot", shapeIface, stackCls)
                                .invoke(player, slotShape, fullS);
                float dFull = (Float) prot.invoke(player, combat);
                Object halfS = stackCls.getConstructor(Class.forName("net.minecraft.core.item.Item"), int.class, int.class)
                                .newInstance(piece, 1, maxDmg / 2);
                player.getClass().getMethod("setItemInArmorSlot", shapeIface, stackCls)
                                .invoke(player, slotShape, halfS);
                float dHalf = (Float) prot.invoke(player, combat);
                Object brokenS = stackCls.getConstructor(Class.forName("net.minecraft.core.item.Item"), int.class, int.class)
                                .newInstance(piece, 1, (int) (maxDmg * 0.95));
                player.getClass().getMethod("setItemInArmorSlot", shapeIface, stackCls)
                                .invoke(player, slotShape, brokenS);
                float dBroken = (Float) prot.invoke(player, combat);
                player.getClass().getMethod("setItemInArmorSlot", shapeIface, stackCls)
                                .invoke(player, slotShape, null);
                rep.append("  wear-degraded: full=").append(dFull)
                                .append(" 50%=").append(dHalf)
                                .append(" 95%=").append(dBroken).append('\n');
                Logger.info("[autotest] wear-degraded: full=" + dFull + " 50%=" + dHalf
                                + " 95%=" + dBroken + " (expect full > 50% > 95%)");
                try {
                    java.lang.reflect.Field cf = com.legacybridge.LegacyConfigManager.class
                                    .getDeclaredField("PATCH_INDEX");
                    cf.setAccessible(true);
                    ((java.util.Map<?, ?>) cf.get(null)).clear();
                } catch (Throwable cacheMiss) {
                }
            } catch (Throwable t) {
                rep.append("  wear-degraded: FAILED ").append(t).append('\n');
            }
        } catch (Throwable t) {
            rep.append("  wear: FAILED ").append(t).append('\n');
            Logger.warn("[autotest] wear: " + t);
        }
    }



    private static void runBlockRenderTest(StringBuilder rep, Object player) {
        try {
            Object blockItem = null;
            for (com.legacybridge.LegacyContentRegistry.PendingItem p : com.legacybridge.LegacyContentRegistry.items()) {
                if (p.shimItem instanceof net.minecraft.src.ItemBlock) { blockItem = p.btaItem; break; }
            }
            if (blockItem == null) {
                rep.append("  blockrender: SKIPPED (no legacy block item)\n");
                return;
            }
            Class<?> stackCls = Class.forName("net.minecraft.core.item.ItemStack");
            Object stack = stackCls.getConstructor(Class.forName("net.minecraft.core.item.Item"), int.class)
                            .newInstance(blockItem, 1);
            java.lang.reflect.Field inv = player.getClass().getField("inventory");
            Object invObj = inv.get(player);





            try {
                java.lang.reflect.Field mi = invObj.getClass().getField("mainInventory");
                Object[] main = (Object[]) mi.get(invObj);
                main[0] = stack;
            } catch (Throwable ignored) {
            }
            try {
                invObj.getClass().getMethod("setCurrentItemIndex", int.class).invoke(invObj, 0);
            } catch (Throwable ignored) {
            }
            try {
                invObj.getClass().getMethod("setCurrentSlot", int.class, boolean.class).invoke(invObj, 0, true);
            } catch (Throwable ignored) {
            }
            try {
                invObj.getClass().getMethod("setHeldItemStack", stackCls).invoke(invObj, stack);
            } catch (Throwable ignored) {
            }
            boolean handled = com.legacybridge.client.BlockRenderCommand.tryHandle("/blockrender", player);
            File dir = new File(com.legacybridge.FabricPaths.gameDir().toFile(), "block_render");
            String[] files = dir.exists() ? dir.list() : new String[0];
            rep.append("  blockrender: handled=").append(handled).append(" dir=").append(dir.exists())
                            .append(" files=").append(java.util.Arrays.toString(files)).append('\n');
            Logger.info("[autotest] blockrender: handled=" + handled + " dir=" + dir.exists()
                            + " files=" + java.util.Arrays.toString(files));
        } catch (Throwable t) {
            rep.append("  blockrender: FAILED ").append(t).append('\n');
            Logger.warn("[autotest] blockrender: " + t);
        }
    }




    private static void runEntity73Test(StringBuilder rep, World w, Object player) {
        try {
            ClassLoader cl = Thread.currentThread().getContextClassLoader();
            Class<?> goatCls = null, squidCls = null;
            try { goatCls = Class.forName("luke.cavecliff.entity.goat.MobGoat", false, cl); } catch (Throwable ignored) { }
            try { squidCls = Class.forName("luke.cavecliff.entity.glowsquid.MobGlowSquid", false, cl); } catch (Throwable ignored) { }
            if (goatCls == null && squidCls == null) {
                rep.append("  entities73: SKIPPED (cavecliff classes not found)\n");
                return;
            }
            int px = (int) Math.floor(doubleOf(player, "x"));
            int pz = (int) Math.floor(doubleOf(player, "z"));
            int py = groundY(w, px, pz, (int) Math.floor(doubleOf(player, "y")));
            java.util.List<Object> spawned = new ArrayList<Object>();



            Class<?> pigCls = null;
            try { pigCls = Class.forName("net.minecraft.core.entity.animal.MobPig", false, cl); } catch (Throwable ignored) { }
            java.util.List<Class<?>> spawnList = new ArrayList<Class<?>>();
            if (pigCls != null) spawnList.add(pigCls);
            if (goatCls != null) spawnList.add(goatCls);
            if (squidCls != null) spawnList.add(squidCls);
            for (Class<?> c : spawnList) {
                if (c == null) continue;
                try {
                    Object e = c.getConstructor(World.class).newInstance(w);
                    e.getClass().getMethod("setPos", double.class, double.class, double.class)
                                    .invoke(e, px - 6 + spawned.size() * 3, py + 2, pz + 5);
                    java.lang.reflect.Method spawnM = null;
                    for (String mn : new String[]{"entityJoinedWorld", "spawnEntityInWorld"}) {
                        try { spawnM = w.getClass().getMethod(mn, net.minecraft.core.entity.Entity.class); break; }
                        catch (NoSuchMethodException ignored) { }
                    }
                    if (spawnM != null) spawnM.invoke(w, e);
                    spawned.add(e);
                    Logger.info("[autotest] 73-mob spawned " + c.getSimpleName());
                } catch (Throwable t) {
                    rep.append("  entities73 spawn ").append(c.getSimpleName()).append(" EX ").append(t).append('\n');


                    Throwable cause = t.getCause() != null ? t.getCause() : t;
                    rep.append("    cause: ").append(cause).append(" @ ")
                                    .append(cause.getStackTrace().length > 0 ? cause.getStackTrace()[0] : "?").append('\n');
                    Logger.warn("[autotest] 73-mob spawn " + c.getSimpleName() + " failed: " + cause);
                }
            }


            float worst = 0f; String worstCls = "-";
            for (Object e : spawned) {
                float prev = 0f;
                try {
                    prev = (Float) e.getClass().getMethod("getYRot").invoke(e);
                } catch (Throwable t) {
                    try { prev = e.getClass().getField("yRot").getFloat(e); } catch (Throwable ignored) { }
                }
                for (int i = 0; i < 60; i++) {
                    try {
                        e.getClass().getMethod("tick").invoke(e);
                    } catch (Throwable t) {
                        try { e.getClass().getMethod("onUpdate").invoke(e); } catch (Throwable ignored) { }
                    }
                    float cur = 0f;
                    try {
                        cur = (Float) e.getClass().getMethod("getYRot").invoke(e);
                    } catch (Throwable t) {
                        try { cur = e.getClass().getField("yRot").getFloat(e); } catch (Throwable ignored) { }
                    }
                    float d = Math.abs(cur - prev);
                    if (d > 180f) d = 360f - d;
                    if (d > worst) { worst = d; worstCls = e.getClass().getSimpleName(); }
                    prev = cur;
                }
            }
            rep.append("  entities73: spawned=").append(spawned.size())
                            .append(" worstYawJump=").append(worst).append("deg (").append(worstCls).append(")\n");
            Logger.info("[autotest] 73-mobs: spawned=" + spawned.size()
                            + " worstYawJump=" + worst + "deg (<90 smooth; ~180+ = the 360-jitter)");
            requestScreenshot("mob73_goat_squid");
        } catch (Throwable t) {
            rep.append("  entities73: FAILED ").append(t).append('\n');
            Logger.warn("[autotest] entities73: " + t);
        }
    }
}
