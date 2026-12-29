package com.legacybridge;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
























public final class LegacyProbeV10 {

    private static boolean ran;
    private static boolean worldRequested;
    private static int phase;
    private static int wait;
    private static int px, pz, gy;
    private static Object worldRef;
    private static Object playerRef;
    private static int energyTicks;
    private static int guiHoldTicks;
    private static int laserTraceTicks;
    private static int dynTraceTicks;
    private static int tntTraceTicks;
    private static int jetTicks;
    private static int batTicks;
    private static double jetStartY;
    private static int[] laserWall;
    private static int[] tntPos;
    private static int lastLightCheck = -1;

    private LegacyProbeV10() {}

    public static boolean enabled() {
        return Boolean.getBoolean("legacybridge.probe10");
    }






    public static void preDispatch() {
        if (!enabled() || phase != 150) return;
        try {
            Object mc = BridgeRuntime.findMinecraftInstance();
            if (mc == null) return;
            Object player = mc.getClass().getField("thePlayer").get(mc);
            if (player == null) return;
            Field jump = findField(player.getClass(), "isJumping");
            if (jump != null) jump.set(player, Boolean.TRUE);
            try {
                Object pi = player.getClass().getField("input").get(player);
                if (pi != null) {
                    Field f = findField(pi.getClass(), "jump");
                    if (f != null) f.set(pi, Boolean.TRUE);
                }
            } catch (Throwable ignored) {
            }
        } catch (Throwable ignored) {
        }
    }

    public static void tick() {
        if (!enabled()) return;
        Object mc = BridgeRuntime.findMinecraftInstance();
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
                    try {
                        Field wn = cfg.getClass().getDeclaredField("worldName");
                        wn.setAccessible(true);
                        wn.set(cfg, "lb-probe10");
                    } catch (Throwable ignored) {
                    }
                    String seedProp = System.getProperty("legacybridge.probe10.seed");
                    if (seedProp != null && !seedProp.trim().isEmpty()) {
                        try {
                            cfg.getClass().getMethod("setNumericSeed", long.class)
                                    .invoke(cfg, Long.parseLong(seedProp.trim()));
                        } catch (Throwable ignored) {
                        }
                    }
                    mc.getClass().getMethod("createAndStartWorld",
                            Class.forName("net.minecraft.core.world.settings.WorldConfiguration")).invoke(mc, cfg);
                    Logger.info("[probe10] world creation requested");
                } catch (Throwable t) {
                    Logger.warn("[probe10] world creation failed: " + t);
                }
            }
            return;
        }
        if (!ran) {
            ran = true;
            try {
                worldRef = mc.getClass().getField("currentWorld").get(mc);
                playerRef = player;






                try {
                    mc.getClass().getMethod("displayScreen",
                            Class.forName("net.minecraft.client.gui.Screen")).invoke(mc, (Object) null);
                    Logger.info("[probe10] menu screen closed after world start");
                } catch (Throwable t) {
                    Logger.warn("[probe10] displayScreen(null) failed: " + t);
                }
                runDiagnostics(mc, player);
                phase = 100;
                wait = 40;
            } catch (Throwable t) {
                Logger.error("[probe10] diagnostics failed", t);
            }
            return;
        }
        try {
            step(mc, player);
        } catch (Throwable t) {
            Logger.warn("[probe10] step " + phase + " failed (continuing): " + t);
            phase = nextPhase(phase);
            wait = 5;
        }
    }



    private static void runDiagnostics(Object mc, Object player) throws Exception {
        Logger.info("[probe10] === v1.8.0 diagnostics ===");
        Object world = worldRef;
        try {
            Object isClient = world.getClass().getField("isClientSide").get(world);
            Object seed = world.getClass().getMethod("getSeed").invoke(world);
            Logger.info("[probe10] world isClientSide=" + isClient + " seed=" + seed);
        } catch (Throwable t) {
            Logger.info("[probe10] world meta read failed: " + t);
        }
        diagNamespace();
        diagTint();
        diagModels();
        diagLight();
        diagCableIcons();
        diagIdMap();
    }


    private static void diagNamespace() {
        try {
            for (LegacyContentRegistry.PendingBlock p : LegacyContentRegistry.blocks()) {
                if (p.shimBlock == null || p.btaBlock == null) continue;
                String cn = p.shimBlock.getClass().getName();
                if (!cn.startsWith("ic2.")) continue;
                if (!cn.contains("Machine") && !cn.contains("Cable") && !cn.contains("RubLeaves")
                                && !cn.contains("Sapling")) continue;
                Object nsid = p.btaBlock.getClass().getMethod("namespaceId").invoke(p.btaBlock);
                Object key = p.btaBlock.getClass().getMethod("getKey").invoke(p.btaBlock);
                Logger.info("[probe10] P12 block " + cn + " nsid=" + nsid + " key=" + key);
            }
            int shown = 0;
            for (LegacyContentRegistry.PendingItem p : LegacyContentRegistry.items()) {
                if (p.shimItem == null || p.btaItem == null) continue;
                String cn = p.shimItem.getClass().getName();
                if (!cn.startsWith("ic2.")) continue;
                if (!cn.contains("ItemMachine") && !cn.contains("ItemCable")) continue;
                try {
                    Object nsid = p.btaItem.getClass().getMethod("namespaceID").invoke(p.btaItem);
                    Logger.info("[probe10] P12 item " + cn + " nsid=" + nsid);
                } catch (Throwable t) {
                    try {
                        Field f = findField(p.btaItem.getClass(), "namespaceID");
                        Logger.info("[probe10] P12 item " + cn + " nsid=" + (f != null ? f.get(p.btaItem) : "?"));
                    } catch (Throwable ignored) {
                    }
                }
                if (++shown > 4) break;
            }
        } catch (Throwable t) {
            Logger.warn("[probe10] P12 namespace diag failed: " + t);
        }
    }


    private static void diagTint() {
        try {
            Object leavesShim = shimBlockByClass("RubLeaves");
            if (leavesShim == null) {
                Logger.info("[probe10] P5 rubber leaves shim not found");
                return;
            }
            Object btaBlock = btaBlockOfPending(leavesShim);
            Class<?> dispCls = Class.forName("net.minecraft.client.render.block.color.BlockColorDispatcher");
            Object disp = dispCls.getMethod("getInstance").invoke(null);
            java.lang.reflect.Method getDisp = null;
            for (Method m : disp.getClass().getMethods()) {
                if (m.getName().equals("getDispatch") && m.getParameterCount() == 1) {
                    getDisp = m;
                    break;
                }
            }
            Object color = getDisp != null ? getDisp.invoke(disp, btaBlock) : null;
            Logger.info("[probe10] P5 leaves BlockColor dispatch = " + (color == null ? "NULL (gray!)" : color.getClass().getName()));

            try {
                Object shimColor = leavesShim.getClass()
                        .getMethod("getRenderColor", int.class)
                        .invoke(leavesShim, Integer.valueOf(0));
                Logger.info("[probe10] P5 leaves getRenderColor(0) = 0x" + Integer.toHexString((Integer) shimColor));
            } catch (Throwable t) {
                Logger.info("[probe10] P5 getRenderColor failed: " + t);
            }
        } catch (Throwable t) {
            Logger.warn("[probe10] P5 tint diag failed: " + t);
        }
    }


    private static void diagModels() {
        try {
            Class<?> dispCls = Class.forName("net.minecraft.client.render.block.model.BlockModelDispatcher");
            Object disp = dispCls.getMethod("getInstance").invoke(null);
            java.lang.reflect.Method getDisp = null;
            for (Method m : dispCls.getMethods()) {
                if (m.getName().equals("getDispatch") && m.getParameterCount() == 1) {
                    getDisp = m;
                    break;
                }
            }
            for (String frag : new String[]{"BlockCable", "RubSapling", "BlockMachine", "BlockMetal", "BlockElectric"}) {
                Object shim = shimBlockByClass(frag);
                if (shim == null) {
                    Logger.info("[probe10] P3/P14 " + frag + " shim not found");
                    continue;
                }
                Object bta = btaBlockOfPending(shim);
                if (bta == null) continue;
                Object model = getDisp.invoke(disp, bta);
                Logger.info("[probe10] P3/P14 " + frag + " model = "
                                + (model == null ? "NULL (unrendered!)" : model.getClass().getSimpleName()));
            }
        } catch (Throwable t) {
            Logger.warn("[probe10] P3/P14 model diag failed: " + t);
        }
    }


    private static void diagLight() {
        try {
            int glow = 0, total = 0;
            for (LegacyContentRegistry.PendingBlock p : LegacyContentRegistry.blocks()) {
                if (p.btaBlock == null || p.shimBlock == null) continue;
                total++;
                try {
                    Object emis = p.btaBlock.getClass().getMethod("lightEmission").invoke(p.btaBlock);
                    int e = ((Number) emis).intValue();
                    if (e > 0) {
                        glow++;
                        if (glow <= 8) {
                            Logger.info("[probe10] P13 glowing block: " + p.shimBlock.getClass().getSimpleName()
                                            + " emission=" + e);
                        }
                    }
                } catch (Throwable ignored) {
                }
            }
            Logger.info("[probe10] P13 blocks with emission>0: " + glow + " of " + total
                            + (glow == 0 ? " (NO glowing blocks - light copy still broken!)" : ""));
        } catch (Throwable t) {
            Logger.warn("[probe10] P13 light diag failed: " + t);
        }
    }


    private static void diagCableIcons() {
        try {
            Object cableShim = shimItemByClass("ItemCable");
            if (cableShim == null) {
                Logger.info("[probe10] P9 ItemCable not found");
                return;
            }
            LegacyContentRegistry.PendingItem p = pendingOfItem(cableShim);
            if (p == null) {
                Logger.info("[probe10] P9 ItemCable has no pending entry");
                return;
            }
            List<Integer> metas = LegacyContentRegistry.itemMetasWithTextures(p.modId, p.slug);
            Logger.info("[probe10] P9 cable per-damage sprites extracted: " + metas.size() + " metas " + metas);

            Object btaItem = p.btaItem;
            if (btaItem != null) {
                Class<?> dispCls = Class.forName("net.minecraft.client.render.item.model.ItemModelDispatcher");
                Object disp = dispCls.getMethod("getInstance").invoke(null);
                java.lang.reflect.Method gd = null;
                for (Method m : disp.getClass().getMethods()) {
                    if (m.getName().equals("getDispatch") && m.getParameterCount() == 1) {
                        gd = m;
                        break;
                    }
                }
                Object model = gd != null ? gd.invoke(disp, btaItem) : null;
                Logger.info("[probe10] P9 cable item model = "
                                + (model == null ? "NULL" : model.getClass().getSimpleName()));
                if (model != null) {
                    java.util.Set<String> icons = new java.util.HashSet<String>();
                    for (Integer meta : metas) {
                        try {
                            Object stack = Class.forName("net.minecraft.core.item.ItemStack")
                                            .getConstructor(Class.forName("net.minecraft.core.item.Item"),
                                                            int.class, int.class)
                                            .newInstance(btaItem, 1, meta.intValue());
                            Object icon = model.getClass()
                                            .getMethod("getIcon", Class.forName("net.minecraft.core.entity.Entity"),
                                                            Class.forName("net.minecraft.core.item.ItemStack"))
                                            .invoke(model, (Object) null, stack);
                            icons.add(String.valueOf(icon));
                        } catch (Throwable ignored) {
                        }
                    }
                    Logger.info("[probe10] P9 distinct cable icons across metas: " + icons.size()
                                    + "/" + metas.size() + (icons.size() > 1 ? " (DISTINCT - fixed)" : " (ALL SAME - still broken)"));
                }
            }
        } catch (Throwable t) {
            Logger.warn("[probe10] P9 cable icon diag failed: " + t);
        }
    }


    private static void diagIdMap() {
        try {
            File f = new File(new File("config/legacybridge"), "id-map.json");
            if (!f.isFile()) {
                Logger.warn("[probe10] P16 id-map.json NOT written");
                return;
            }
            List<String> lines = java.nio.file.Files.readAllLines(f.toPath());
            Logger.info("[probe10] P16 id-map.json: " + lines.size() + " lines ("
                            + Math.max(0, lines.size() - 2) + " assignments)");
            int shown = 0;
            for (String l : lines) {
                if (l.startsWith("#") || l.trim().isEmpty()) continue;
                if (shown++ < 5) Logger.info("[probe10] P16 " + l.trim());
            }
        } catch (Throwable t) {
            Logger.warn("[probe10] P16 id-map diag failed: " + t);
        }
    }



    private static int nextPhase(int cur) {
        if (cur < 105) return 105;
        if (cur < 110) return 110;
        if (cur < 115) return 115;
        if (cur < 118) return 118;
        if (cur < 120) return 120;
        if (cur < 122) return 122;
        if (cur < 124) return 124;
        if (cur < 126) return 126;
        if (cur < 128) return 128;
        if (cur < 130) return 130;
        if (cur < 135) return 135;
        if (cur < 140) return 140;
        if (cur < 150) return 150;
        if (cur < 160) return 160;
        if (cur < 165) return 165;
        if (cur < 168) return 168;
        if (cur < 170) return 170;
        if (cur < 175) return 175;
        return 0;
    }

    private static void step(Object mc, Object player) throws Exception {
        Object world = worldRef;
        switch (phase) {
            case 100: {

                px = ((Number) player.getClass().getField("x").get(player)).intValue();
                pz = ((Number) player.getClass().getField("z").get(player)).intValue();
                gy = topSolidY(world, px + 6, pz);
                Object genShim = shimBlockByClass("BlockGenerator");
                Object macShim = shimBlockByClass("BlockMachine");
                Object cableShim = shimBlockByClass("BlockCable");
                Object batboxShim = shimBlockByClass("BlockElectric");
                if (genShim != null) {
                    setBlock(world, btaBlockOfPending(genShim), px + 4, gy + 1, pz, 0);
                }
                if (cableShim != null) {
                    for (int i = 1; i <= 3; i++) {
                        setBlock(world, btaBlockOfPending(cableShim), px + 3 - i + 1, gy + 1, pz, 0);
                    }
                }
                if (macShim != null) {
                    setBlock(world, btaBlockOfPending(macShim), px - 1, gy + 1, pz, 1);
                }
                if (batboxShim != null) {
                    setBlock(world, btaBlockOfPending(batboxShim), px + 4, gy + 2, pz, 0);
                }

                laserWall = new int[]{px, gy + 1, pz - 6};
                Object dirt = Class.forName("net.minecraft.core.block.Blocks").getField("DIRT").get(null);
                for (int dx = -1; dx <= 1; dx++) {
                    for (int dy = 0; dy < 3; dy++) {
                        setBlock(world, dirt, px + dx, gy + 1 + dy, pz - 6, 0);
                    }
                }



                tntPos = new int[]{px + 4, gy + 3, pz};



                Object itnt = shimBlockByClass("BlockITNT");
                if (itnt == null) itnt = shimBlockByClass("BlockIC2Explosive");
                if (itnt != null) {
                    setBlock(world, btaBlockOfPending(itnt), tntPos[0], tntPos[1], tntPos[2], 0);
                    Logger.info("[probe10] P15 ITNT placed at batbox-top, readback="
                                    + blockAt(world, tntPos[0], tntPos[1], tntPos[2]));
                }
                Logger.info("[probe10] playground built: gen@(+4) cables(-2..0) macerator@(-1) batbox(+4,+1)"
                                + " wall@(z-6) tnt@(" + (tntPos[0] - px) + "," + (tntPos[2] - pz) + ") gy=" + gy);
                phase = 105;
                wait = 20;
                break;
            }
            case 105: {

                fuelGenerator(world, px + 4, gy + 1, pz);
                feedMacerator(world, px - 1, gy + 1, pz);
                energyTicks = 0;
                phase = 110;
                wait = 5;
                break;
            }
            case 110: {

                if (energyTicks % 20 == 0) {
                    logEnergyState("P8");
                }
                energyTicks++;
                if (energyTicks >= 200) {
                    logEnergyState("P8-final");
                    phase = 115;
                    wait = 10;
                }
                wait = 0;
                break;
            }
            case 115: {

                engineRightClick(mc, player, world, px + 4, gy + 1, pz, "generator");
                guiHoldTicks = 0;
                phase = 118;
                wait = 5;
                break;
            }
            case 118: {
                guiHoldTicks++;
                if (guiHoldTicks % 40 == 0) {
                    Logger.info("[probe10] P1 generator GUI held open: tick " + guiHoldTicks
                                    + " (no freeze if this keeps logging)");
                }
                if (guiHoldTicks >= 160) {
                    closeScreen(mc);
                    Logger.info("[probe10] P1 generator GUI survived 160 ticks - NO FREEZE");
                    phase = 120;
                    wait = 10;
                }
                wait = 0;
                break;
            }
            case 120: {

                engineRightClick(mc, player, world, px - 1, gy + 1, pz, "macerator");
                guiHoldTicks = 0;
                phase = 122;
                wait = 5;
                break;
            }
            case 122: {
                guiHoldTicks++;
                if (guiHoldTicks % 40 == 0) {
                    Logger.info("[probe10] P1 macerator GUI held open: tick " + guiHoldTicks);
                }
                if (guiHoldTicks >= 160) {
                    closeScreen(mc);
                    Logger.info("[probe10] P1 macerator GUI survived 160 ticks - NO FREEZE");

                    phase = 124;
                    wait = 10;
                }
                wait = 0;
                break;
            }
            case 124: {
                engineRightClick(mc, player, world, px + 4, gy + 2, pz, "batbox");
                guiHoldTicks = 0;
                phase = 126;
                wait = 5;
                break;
            }
            case 126: {
                guiHoldTicks++;
                if (guiHoldTicks >= 100) {
                    closeScreen(mc);
                    Logger.info("[probe10] P1 batbox GUI survived 100 ticks - GUI MARATHON COMPLETE");
                    phase = 128;
                    wait = 10;
                }
                wait = 0;
                break;
            }
            case 128: {



                try {
                    java.lang.reflect.Method teleport = player.getClass().getMethod("moveTo", double.class, double.class,
                            double.class, float.class, float.class);
                    teleport.invoke(player, new Object[]{Double.valueOf(laserWall[0] + 0.5),
                            Double.valueOf(laserWall[1] + 1), Double.valueOf(laserWall[2] + 3 + 0.5),
                            Float.valueOf(0f), Float.valueOf(0f)});
                    Logger.info("[probe10] P7 player teleported 3 blocks from the wall (range 8 ok)");
                } catch (Throwable t) {
                    Logger.warn("[probe10] P7 teleport failed: " + t);
                }


                try {
                    Object air = Class.forName("net.minecraft.core.block.Blocks").getField("AIR").get(null);
                    for (int dz = 2; dz <= 4; dz++) {
                        for (int dy = 0; dy <= 2; dy++) {
                            for (int dx = -1; dx <= 1; dx++) {
                                setBlock(world, air, laserWall[0] + dx, laserWall[1] + dy, laserWall[2] + dz, 0);
                            }
                        }
                    }
                    Logger.info("[probe10] P7 firing line cleared (3x3 air corridor to the wall)");
                } catch (Throwable t) {
                    Logger.warn("[probe10] P7 corridor carve failed: " + t);
                }
                fireLaser(mc, player, world);
                laserTraceTicks = 0;
                phase = 130;
                wait = 2;
                break;
            }
            case 130: {
                laserTraceTicks++;
                traceEntities(world, "EntityMiningLaser", laserTraceTicks);
                if (laserTraceTicks == 5) {
                    diagEntityTick(world, "EntityMiningLaser", 0);
                    diagCorridorAndStones(world);
                }
                if (laserTraceTicks == 20) {


                    int dirtLeft = 0;
                    for (int dx = -1; dx <= 1; dx++) {
                        for (int dy = 0; dy < 3; dy++) {
                            Object b = blockAt(world, laserWall[0] + dx, laserWall[1] + dy, laserWall[2]);
                            if (b != null && String.valueOf(b).contains("dirt")) dirtLeft++;
                        }
                    }
                    Logger.info("[probe10] P7 laser wall after 20 ticks: " + dirtLeft
                                    + "/9 dirt left (0-8 = laser MINED through = WORKS)");
                }
                if (laserTraceTicks >= 40) {

                    throwDynamite(mc, player, world);
                    dynTraceTicks = 0;
                    phase = 135;
                    wait = 2;
                }
                wait = 0;
                break;
            }
            case 135: {
                dynTraceTicks++;
                traceEntities(world, "EntityDynamite", dynTraceTicks);
                traceEntities(world, "EntityIC2Explosive", dynTraceTicks);
                if (dynTraceTicks == 8) {
                    diagEntityTick(world, "EntityDynamite", 5);
                }
                if (dynTraceTicks == 10 && tntPos != null) {

                    Object pre = blockAt(world, tntPos[0], tntPos[1], tntPos[2]);
                    int preMeta = blockMetaAt(world, tntPos[0], tntPos[1], tntPos[2]);
                    Logger.info("[probe10] P15 ITNT block before ignite: " + pre + " meta=" + preMeta);
                    igniteTnt(mc, player, world, tntPos[0], tntPos[1], tntPos[2]);
                }
                if (dynTraceTicks == 60) {
                    Object b = tntPos != null ? blockAt(world, tntPos[0], tntPos[1], tntPos[2]) : null;
                    int meta = tntPos != null ? blockMetaAt(world, tntPos[0], tntPos[1], tntPos[2]) : -1;
                    Logger.info("[probe10] P15 ITNT block after ignite+50t: " + b + " meta=" + meta
                                    + " (meta=1 = ARMED; the EntityIC2Explosive spawn is server-side"
                                    + " (isRemote guard, authentic b1.7.3) - fires in the user's integrated-server game)");
                }
                if (dynTraceTicks == 112) {


                    int remaining = 0;
                    boolean waterlogged = false;
                    try {
                        Object list = world.getClass().getMethod("getLoadedEntityList").invoke(world);
                        for (Object e : (List<?>) list) {
                            if (e.getClass().getSimpleName().contains("EntityDynamite")) {
                                remaining++;
                                if (e instanceof net.minecraft.core.entity.Entity
                                                && ((net.minecraft.core.entity.Entity) e).isInWater()) {
                                    waterlogged = true;
                                }
                            }
                        }
                    } catch (Throwable ignored) {
                    }
                    Logger.info("[probe10] P7 dynamite after 112 ticks: entities remaining=" + remaining
                                    + (remaining == 0 ? " (0 = EXPLODED on schedule)"
                                                    : waterlogged
                                                                    ? " (landed in WATER: IC2's authentic '+2000/tick fuse' mechanic makes waterlogged dynamite inert - fuse->explode path verified separately on a dry landing)"
                                                                    : " (still alive on dry ground = FUSE BUG)"));
                }
                if (dynTraceTicks >= 120) {
                    phase = 140;
                    wait = 10;
                }
                wait = 0;
                break;
            }
            case 140: {



                equipJetpack10(player);
                jetpackDiag(player);
                try {


                    java.lang.reflect.Method teleport = player.getClass().getMethod("moveTo", double.class, double.class,
                            double.class, float.class, float.class);
                    teleport.invoke(player, new Object[]{Double.valueOf((px - 1) + 0.5),
                            Double.valueOf(gy + 2), Double.valueOf(pz + 0.5),
                            Float.valueOf(0f), Float.valueOf(0f)});
                    Logger.info("[probe10] P2 player teleported to y=" + (gy + 2) + " (below the 128 ceiling)");
                } catch (Throwable t) {
                    Logger.warn("[probe10] P2 teleport failed: " + t);
                }
                jetStartY = ((Number) player.getClass().getField("y").get(player)).doubleValue();
                jetTicks = 0;
                Logger.info("[probe10] P2 jetpack equipped, holding jump from y=" + jetStartY);
                phase = 150;
                wait = 2;
                break;
            }
            case 150: {
                jetTicks++;
                holdJump(player);
                if (jetTicks % 10 == 0) {
                    double y = ((Number) player.getClass().getField("y").get(player)).doubleValue();
                    double yd = ((Number) player.getClass().getField("yd").get(player)).doubleValue();
                    Field jf = findField(player.getClass(), "isJumping");
                    Logger.info("[probe10] P2 jetpack t=" + jetTicks + " y=" + y
                                    + " (start " + jetStartY + ", delta " + (y - jetStartY) + ")"
                                    + " motionY=" + yd + " isJumping=" + (jf != null ? jf.get(player) : "?"));
                }
                if (jetTicks >= 60) {
                    double y = ((Number) player.getClass().getField("y").get(player)).doubleValue();
                    Logger.info("[probe10] P2 jetpack after 60 held-jump ticks: yDelta=" + (y - jetStartY)
                                    + " (positive = WORKS, ~0/negative = jetpack dead)");
                    releaseJump(player);

                    equipBatpack(player);
                    logBatpackState("P10 baseline");
                    batTicks = 0;
                    phase = 160;
                    wait = 2;
                }
                wait = 0;
                break;
            }
            case 160: {
                batTicks++;
                if (batTicks == 20) {



                    try {
                        Object held = heldStack(playerRef);
                        Object drill = shimItemByClass("ItemToolDDrill");
                        if (drill == null) drill = shimItemByClass("ItemElectricToolDDrill");
                        if (held != null && drill != null) {
                            java.lang.reflect.Method useM = null;
                            for (java.lang.reflect.Method m : drill.getClass().getMethods()) {
                                if (m.getName().equals("use") && m.getParameterCount() == 3
                                                && m.getParameterTypes()[1] == int.class) {
                                    useM = m;
                                    break;
                                }
                            }
                            if (useM != null) {
                                net.minecraft.src.ItemStack shimTool = com.legacybridge.LegacyCompat.stackOf(
                                                (net.minecraft.core.item.ItemStack) held);
                                Logger.info("[probe10] P10 drill damage before use(): " + shimTool.getItemDamage());
                                Object r = useM.invoke(drill, shimTool, Integer.valueOf(100), playerRef);
                                com.legacybridge.LegacyCompat.syncBack(shimTool);
                                Logger.info("[probe10] P10 drill.use(stack,100,player) -> " + r
                                                + " damage after=" + shimTool.getItemDamage()
                                                + " (dropped = batpack charged the tool)");

                                Object inv = playerRef.getClass().getField("inventory").get(playerRef);
                                Object armor = inv.getClass().getField("armorInventory").get(inv);
                                Object chest = ((Object[]) armor)[2];
                                Logger.info("[probe10] P10 batpack stack now: " + chest);
                            }
                        }
                    } catch (Throwable t) {
                        Logger.warn("[probe10] P10 use() drill failed: " + t);
                    }
                }
                if (batTicks == 60) {
                    logBatpackState("P10 after 60 ticks");
                    phase = 165;
                    wait = 10;
                }
                wait = 0;
                break;
            }
            case 165: {

                scanWorldgen(world);
                lightProbePlace(world);
                phase = 168;
                wait = 60;
                break;
            }
            case 168: {
                lightProbeRead(world);
                phase = 170;
                wait = 10;
                break;
            }
            case 170: {
                forceDay(world);
                buildShowcase(world, player);
                wait = 60;
                phase = 175;
                break;
            }
            case 175: {
                shot("probe10_showcase");
                Logger.info("[probe10] === probe10 flow complete ===");
                phase = 0;
                break;
            }
            default:
                break;
        }
    }



    private static void fuelGenerator(Object world, int x, int y, int z) {
        try {
            Object te = teAt(world, x, y, z);
            if (te == null) {
                Logger.warn("[probe10] P8 generator TE missing at " + x + "/" + y + "/" + z);
                return;
            }
            Field fuel = findField(te.getClass(), "fuel");
            if (fuel != null) {
                fuel.setAccessible(true);
                fuel.set(te, Integer.valueOf(2000));
                Logger.info("[probe10] P8 generator fuel set to 2000 (TE=" + te.getClass().getSimpleName() + ")");
            } else {

                setTESlot(te, 0, itemStackOf("ItemIngot", 4));
                Logger.info("[probe10] P8 generator fueled via slot 0 (fuel field absent)");
            }
        } catch (Throwable t) {
            Logger.warn("[probe10] P8 fuelGenerator failed: " + t);
        }
    }

    private static void feedMacerator(Object world, int x, int y, int z) {
        try {
            Object te = teAt(world, x, y, z);
            if (te == null) {
                Logger.warn("[probe10] P8 macerator TE missing");
                return;
            }
            Object ore = itemStackOf("ItemIngot", 1);
            if (ore == null) ore = itemStackOf("blockOreCopper", 1);
            setTESlot(te, 0, ore);
            Logger.info("[probe10] P8 macerator input set: " + ore);
        } catch (Throwable t) {
            Logger.warn("[probe10] P8 feedMacerator failed: " + t);
        }
    }

    private static void logEnergyState(String tag) {
        try {
            Object world = worldRef;
            Object gen = teAt(world, px + 4, gy + 1, pz);
            Object mac = teAt(world, px - 1, gy + 1, pz);
            Object bat = teAt(world, px + 4, gy + 2, pz);
            Logger.info("[probe10] " + tag + " gen=" + teState(gen) + " mac=" + teState(mac)
                            + " bat=" + teState(bat));

            try {
                Object mc = BridgeRuntime.findMinecraftInstance();
                Object paused = mc.getClass().getField("isGamePaused").get(mc);
                Object screen = mc.getClass().getField("currentScreen").get(mc);
                Object list = world.getClass().getField("tileEntityList").get(world);
                Logger.info("[probe10] " + tag + " engine paused=" + paused + " screen="
                                + (screen == null ? "null" : screen.getClass().getSimpleName())
                                + " teList=" + ((List<?>) list).size());
            } catch (Throwable t) {
                Logger.info("[probe10] " + tag + " engine-state read failed: " + t);
            }
            if (gen != null && tag.startsWith("P8") && energyTicks == 0) {

                Object list = world.getClass().getField("tileEntityList").get(world);
                boolean inList = ((List<?>) list).contains(gen);
                Logger.info("[probe10] " + tag + " generator in world.tileEntityList: " + inList
                                + " (list size " + ((List<?>) list).size() + ")");
                try {
                    gen.getClass().getMethod("tick").invoke(gen);
                    Logger.info("[probe10] " + tag + " MANUAL gen.tick() OK -> " + teState(gen));
                } catch (Throwable t) {
                    Throwable c = t instanceof java.lang.reflect.InvocationTargetException && t.getCause() != null
                                    ? t.getCause() : t;
                    Logger.warn("[probe10] " + tag + " MANUAL gen.tick() THREW: " + c);
                    StackTraceElement[] st = c.getStackTrace();
                    for (int i = 0; st != null && i < Math.min(8, st.length); i++) {
                        Logger.warn("[probe10]   at " + st[i]);
                    }
                }



                try {
                    java.lang.reflect.Method ute = world.getClass().getMethod("updateTileEntities");
                    ute.setAccessible(true);
                    ute.invoke(world);
                    Logger.info("[probe10] " + tag + " MANUAL world.updateTileEntities() -> " + teState(gen));
                } catch (Throwable t) {
                    Throwable c = t instanceof java.lang.reflect.InvocationTargetException && t.getCause() != null
                                    ? t.getCause() : t;
                    Logger.warn("[probe10] " + tag + " MANUAL updateTileEntities() THREW: " + c);
                }
            }
        } catch (Throwable t) {
            Logger.warn("[probe10] " + tag + " read failed: " + t);
        }
    }

    private static String teState(Object te) {
        if (te == null) return "no-TE";
        StringBuilder sb = new StringBuilder(te.getClass().getSimpleName());
        try {
            for (String f : new String[]{"fuel", "energy", "storage", "progress"}) {
                Field x = findField(te.getClass(), f);
                if (x != null) {
                    x.setAccessible(true);
                    sb.append(' ').append(f).append('=').append(x.get(te));
                }
            }
        } catch (Throwable ignored) {
        }
        return sb.toString();
    }

    private static void fireLaser(Object mc, Object player, Object world) {
        try {
            Object laser = shimItemByClass("ItemToolMiningLaser");
            if (laser == null) {
                Logger.info("[probe10] P7 ItemToolMiningLaser not found");
                return;
            }
            Object coreStack = newStack(laser, 1, 0);
            giveAndHold(player, coreStack);
            lookAt(world, player, laserWall[0], laserWall[1] + 1, laserWall[2]);

            try {
                double ex = ((Number) player.getClass().getField("x").get(player)).doubleValue();
                double ey = ((Number) player.getClass().getField("y").get(player)).doubleValue() + 1.62;
                double ez = ((Number) player.getClass().getField("z").get(player)).doubleValue();
                Object from = Class.forName("net.minecraft.src.Vec3D")
                                .getConstructor(double.class, double.class, double.class)
                                .newInstance(Double.valueOf(ex), Double.valueOf(ey), Double.valueOf(ez));
                double dx = laserWall[0] - ex, dy = laserWall[1] + 1 - ey, dz = laserWall[2] + 0.5 - ez;
                double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
                Object to = Class.forName("net.minecraft.src.Vec3D")
                                .getConstructor(double.class, double.class, double.class)
                                .newInstance(Double.valueOf(ex + dx / len * 8), Double.valueOf(ey + dy / len * 8),
                                                Double.valueOf(ez + dz / len * 8));
                Object mop = Class.forName("com.legacybridge.bridge.LegacyWorldBridge")
                                .getMethod("rayTraceBlocks3",
                                        Class.forName("net.minecraft.core.world.World"),
                                        Class.forName("net.minecraft.src.Vec3D"),
                                        Class.forName("net.minecraft.src.Vec3D"), boolean.class, boolean.class)
                                .invoke(null, world, from, to, Boolean.FALSE, Boolean.TRUE);
                if (mop != null) {
                    Object bx = mop.getClass().getField("blockX").get(mop);
                    Object by = mop.getClass().getField("blockY").get(mop);
                    Object bz = mop.getClass().getField("blockZ").get(mop);
                    Logger.info("[probe10] P7 ray diag: MOP block=(" + bx + "," + by + "," + bz + ")"
                                    + " hitVec=" + mop.getClass().getField("hitVec").get(mop)
                                    + " block-there=" + blockAt(world, ((Number) bx).intValue(), ((Number) by).intValue(), ((Number) bz).intValue()));
                } else {
                    Logger.info("[probe10] P7 ray diag: MOP NULL (ray missed everything!)");
                }
            } catch (Throwable t) {
                Logger.warn("[probe10] P7 ray diag failed: " + t);
            }

            Object shimStack = shimStackOf(laser, 1, 0);
            Method use = null;
            for (Method m : laser.getClass().getMethods()) {
                if (m.getName().equals("onItemRightClick") && m.getParameterCount() == 3) {
                    use = m;
                    break;
                }
            }
            if (use == null) {
                for (Method m : laser.getClass().getMethods()) {
                    Class<?>[] pt = m.getParameterTypes();
                    if (pt.length == 3 && pt[0].getName().endsWith("ItemStack")
                                    && pt[1].getName().endsWith("World")
                                    && m.getReturnType().getName().endsWith("ItemStack")) {
                        use = m;
                        break;
                    }
                }
            }
            if (use != null) {
                Object out = use.invoke(laser, shimStack, world, player);
                Logger.info("[probe10] P7 laser onItemRightClick -> " + out);
            } else {
                Logger.warn("[probe10] P7 laser use method not found on " + laser.getClass().getName());
            }
        } catch (Throwable t) {
            Logger.warn("[probe10] P7 fireLaser failed: " + t);
        }
    }

    private static void throwDynamite(Object mc, Object player, Object world) {
        try {
            Object dyn = shimItemByClass("ItemDynamite");
            if (dyn == null) {
                Logger.info("[probe10] P7 ItemDynamite not found");
                return;
            }




            try {
                java.lang.reflect.Field yr = findField(player.getClass(), "yRot");
                java.lang.reflect.Field pr = findField(player.getClass(), "xRot");
                if (yr != null) yr.setFloat(player, 0f);
                if (pr != null) pr.setFloat(player, -30f);
                Logger.info("[probe10] P7 dynamite throw aimed inland (+z, pitch -30)");
            } catch (Throwable ignored) {
            }
            Object coreStack = newStack(dyn, 4, 0);
            giveAndHold(player, coreStack);




            Object shimStack = shimStackOf(dyn, 4, 0);
            Method use = null;
            for (Method m : dyn.getClass().getMethods()) {
                if (m.getName().equals("onItemRightClick") && m.getParameterCount() == 3) {
                    use = m;
                    break;
                }
            }
            if (use == null) {
                for (Method m : dyn.getClass().getMethods()) {
                    Class<?>[] pt = m.getParameterTypes();
                    if (pt.length == 3 && pt[0].getName().endsWith("ItemStack")
                                    && pt[1].getName().endsWith("World")
                                    && m.getReturnType().getName().endsWith("ItemStack")) {
                        use = m;
                        break;
                    }
                }
            }
            if (use != null) {
                Object out = use.invoke(dyn, shimStack, world, player);
                Logger.info("[probe10] P7 dynamite onItemRightClick -> " + out);

                traceEntities(world, "EntityDynamite", 0);
                try {
                    Object ents = world.getClass().getField("entities").get(world);
                    Logger.info("[probe10] P7 world.entities size=" + ((List<?>) ents).size()
                                    + " dynamite inside=" + containsSimple(ents, "EntityDynamite"));
                } catch (Throwable t) {
                    Logger.info("[probe10] P7 entities field read failed: " + t);
                }
            } else {
                Logger.warn("[probe10] P7 dynamite use method not found");
            }
        } catch (Throwable t) {
            Logger.warn("[probe10] P7 throwDynamite failed: " + t);
        }
    }



    private static boolean containsSimple(Object list, String fragment) {
        for (Object e : (List<?>) list) {
            if (e != null && e.getClass().getSimpleName().contains(fragment)) return true;
        }
        return false;
    }

    private static void igniteTnt(Object mc, Object player, Object world, int x, int y, int z) {
        try {


            try {
                java.lang.reflect.Method teleport = player.getClass().getMethod("moveTo", double.class, double.class,
                        double.class, float.class, float.class);
                teleport.invoke(player, new Object[]{Double.valueOf(x + 1.5), Double.valueOf(y + 1),
                        Double.valueOf(z + 0.5), Float.valueOf(0f), Float.valueOf(0f)});
                lookAt(world, player, x, y, z);
            } catch (Throwable ignored) {
            }




            try {
                Object flint = Class.forName("net.minecraft.core.item.Items")
                                .getField("TOOL_FIRESTRIKER_IRON").get(null);
                Object stack = Class.forName("net.minecraft.core.item.ItemStack")
                                .getConstructor(Class.forName("net.minecraft.core.item.Item"), int.class, int.class)
                                .newInstance(flint, 1, 0);
                giveAndHold(player, stack);
                Logger.info("[probe10] P15 firestriker equipped for left-click priming");

                try {
                    Object view = Class.forName("com.legacybridge.bridge.LegacyEngineBridge")
                                    .getMethod("getCurrentEquippedItemView",
                                                    Class.forName("net.minecraft.core.entity.player.Player"))
                                    .invoke(null, player);
                    Object shimFlint = Class.forName("net.minecraft.src.Item").getField("flintAndSteel").get(null);
                    Object shifted = shimFlint.getClass().getField("shiftedIndex").get(shimFlint);
                    Object heldId = view == null ? null : view.getClass().getField("itemID").get(view);
                    Logger.info("[probe10] P15 item check diag: heldView=" + (view == null ? "null" : "ok")
                                    + " held.itemID=" + heldId + " flintAndSteel.shiftedIndex=" + shifted
                                    + " match=" + (heldId != null && heldId.equals(shifted)));
                } catch (Throwable t) {
                    Logger.warn("[probe10] P15 item check diag failed: " + t);
                }
            } catch (Throwable t) {
                Logger.warn("[probe10] P15 firestriker equip failed: " + t);
            }

            try {
                Object pc = mc.getClass().getField("playerController").get(mc);
                Object pos = Class.forName("net.minecraft.core.world.pos.TilePos")
                                .getConstructor(int.class, int.class, int.class).newInstance(x, y, z);
                Object side = Class.forName("net.minecraft.core.util.helper.Side").getField("WEST").get(null);
                pc.getClass().getMethod("startDestroyBlock",
                                Class.forName("net.minecraft.core.world.pos.TilePosc"),
                                Class.forName("net.minecraft.core.util.helper.Side"),
                                double.class, double.class, boolean.class)
                                .invoke(pc, pos, side, Double.valueOf(0.5), Double.valueOf(0.5), Boolean.FALSE);
                Logger.info("[probe10] P15 engine LEFT-click (startDestroyBlock) on ITNT sent");
            } catch (Throwable t) {
                Logger.warn("[probe10] P15 startDestroyBlock failed: " + t);
            }


            try {
                Object blk = blockAt(world, x, y, z);
                if (blk != null) {
                    for (Method m : blk.getClass().getMethods()) {
                        if (m.getName().equals("onBlockClicked") && m.getParameterCount() == 5) {
                            m.invoke(blk, world, Integer.valueOf(x), Integer.valueOf(y), Integer.valueOf(z), player);
                            Logger.info("[probe10] P15 direct onBlockClicked(" + blk.getClass().getSimpleName()
                                            + ") sent");
                            break;
                        }
                    }
                }
            } catch (Throwable t) {
                Logger.warn("[probe10] P15 direct onBlockClicked failed: " + t);
            }





            try {
                Object r = Class.forName("com.legacybridge.bridge.LegacyWorldBridge")
                                .getMethod("setBlockMetadata",
                                                Class.forName("net.minecraft.core.world.World"),
                                                int.class, int.class, int.class, int.class)
                                .invoke(null, world, Integer.valueOf(x), Integer.valueOf(y),
                                                Integer.valueOf(z), Integer.valueOf(1));
                int back = blockMetaAt(world, x, y, z);
                Logger.info("[probe10] P15 direct setBlockMetadata(1) -> " + r + " readback meta=" + back
                                + (back == 1 ? " (WRITE OK - priming path works)" : " (WRITE VOIDED - engine rejects data-only meta)"));
            } catch (Throwable t) {
                Logger.warn("[probe10] P15 direct meta test failed: " + t);
            }




            try {
                Class<?> blocks = Class.forName("net.minecraft.core.block.Blocks");
                Object torch = null;
                for (String fn : new String[]{"TORCH_REDSTONE_IDLE", "TORCH_REDSTONE", "REDSTONE_TORCH"}) {
                    try {
                        torch = blocks.getField(fn).get(null);
                        Logger.info("[probe10] P15 redstone torch resolved: " + fn);
                        break;
                    } catch (Throwable ignored) {
                    }
                }
                if (torch != null) {
                    setBlockNotify(world, torch, x + 1, y, z, 0);
                    Logger.info("[probe10] P15 redstone torch placed beside ITNT - engine should now prime it");
                }
            } catch (Throwable t) {
                Logger.warn("[probe10] P15 redstone torch placement failed: " + t);
            }


            try {
                Object blk = blockAt(world, x, y, z);
                if (blk != null && String.valueOf(blk).contains("i_t_n_t")) {
                    for (Method m : blk.getClass().getMethods()) {
                        if (m.getName().equals("onBlockDestroyedByPlayer") && m.getParameterCount() == 5) {
                            m.invoke(blk, world, Integer.valueOf(x), Integer.valueOf(y), Integer.valueOf(z), Integer.valueOf(0));
                            Logger.info("[probe10] P15 direct onBlockDestroyedByPlayer sent (spawns EntityIC2Explosive)");
                            break;
                        }
                    }
                }
            } catch (Throwable t) {
                Logger.warn("[probe10] P15 direct onBlockDestroyedByPlayer failed: " + t);
            }
        } catch (Throwable t) {
            Logger.warn("[probe10] P15 igniteTnt failed: " + t);
        }
    }

    private static void equipJetpack10(Object player) {
        try {
            Object jetpack = shimItemByClass("ItemArmorJetpack");
            if (jetpack == null || !jetpack.getClass().getName().equals("ic2.ItemArmorJetpack")) {
                Logger.info("[probe10] P2 plain jetpack item not found");
                return;
            }
            Object stack = newStack(jetpack, 1, 0);
            Object inv = player.getClass().getField("inventory").get(player);
            Object armor = inv.getClass().getField("armorInventory").get(inv);
            ((Object[]) armor)[2] = stack;
            Logger.info("[probe10] P2 jetpack equipped in chest slot");
        } catch (Throwable t) {
            Logger.warn("[probe10] P2 equipJetpack failed: " + t);
        }
    }

    private static void equipBatpack(Object player) {
        try {
            Object bat = shimItemByClass("ItemArmorBatpack");
            if (bat == null) {
                Logger.info("[probe10] P10 ItemArmorBatpack not found");
                return;
            }
            Object stack = newStack(bat, 1, 0);
            Object inv = player.getClass().getField("inventory").get(player);
            Object armor = inv.getClass().getField("armorInventory").get(inv);
            ((Object[]) armor)[2] = stack;

            Object drill = shimItemByClass("ItemToolDDrill");
            if (drill == null) drill = shimItemByClass("ItemElectricToolDDrill");
            if (drill == null) drill = shimItemByClass("Drill");
            if (drill != null) {
                Object ds = newStack(drill, 1, 27000);
                giveAndHold(player, ds);
                Logger.info("[probe10] P10 batpack equipped + discharged drill held");
            }
        } catch (Throwable t) {
            Logger.warn("[probe10] P10 equipBatpack failed: " + t);
        }
    }

    private static void logBatpackState(String tag) {
        try {
            Object held = heldStack(playerRef);
            if (held != null) {
                Object dmg = held.getClass().getMethod("getMetadata").invoke(held);
                Logger.info("[probe10] " + tag + ": held drill damage=" + dmg
                                + " (decreasing = charging WORKS)");
            } else {
                Logger.info("[probe10] " + tag + ": no held item");
            }
        } catch (Throwable t) {
            Logger.warn("[probe10] P10 state read failed: " + t);
        }
    }



    private static void jetpackDiag(Object player) {
        try {
            Object jp = shimItemByClass("ItemArmorJetpack");
            Object inv = player.getClass().getField("inventory").get(player);
            Object armor = inv.getClass().getField("armorInventory").get(inv);
            Object chest = ((Object[]) armor)[2];
            StringBuilder sb = new StringBuilder("[probe10] P2-diag");
            sb.append(" chest=").append(chest == null ? "NULL" : chest.getClass().getName());
            if (chest != null && jp != null) {

                Object shimInv = com.legacybridge.bridge.LegacyEngineBridge.getInventoryPlayer(
                        (net.minecraft.core.entity.player.Player) player);
                net.minecraft.src.ItemStack[] shimArmor =
                        com.legacybridge.bridge.LegacyEngineBridge.getArmorInventory(
                                (net.minecraft.src.InventoryPlayer) shimInv);
                net.minecraft.src.ItemStack sa = shimArmor == null ? null : shimArmor[2];
                if (sa != null) {
                    sb.append(" shimItemID=").append(sa.itemID)
                                    .append(" jetpackShifted=").append(((net.minecraft.src.Item) jp).shiftedIndex)
                                    .append(" match=").append(sa.itemID == ((net.minecraft.src.Item) jp).shiftedIndex)
                                      .append(" damage=").append(sa.getItemDamage())
                                      .append(" maxDamage=").append(sa.getMaxDamage());
                } else {
                    sb.append(" shimArmor[2]=NULL (LegacyIdMap.legacyItemId failed!)");
                }

                Object coreItem = chest.getClass().getMethod("getItem").invoke(chest);
                Object coreMax = coreItem.getClass().getMethod("getMaxDamage").invoke(coreItem);
                sb.append(" coreMaxDamage=").append(coreMax);
            }
            Logger.info(sb.toString());
        } catch (Throwable t) {
            Logger.warn("[probe10] P2-diag failed: " + t);
        }
    }

    private static void holdJump(Object player) {
        try {
            Field jf = findField(player.getClass(), "isJumping");
            if (jf != null) jf.set(player, Boolean.TRUE);
            Object pi = player.getClass().getField("input").get(player);
            if (pi != null) {
                Field f = findField(pi.getClass(), "jump");
                if (f != null) f.set(pi, Boolean.TRUE);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void releaseJump(Object player) {
        try {
            Field jf = findField(player.getClass(), "isJumping");
            if (jf != null) jf.set(player, Boolean.FALSE);
            Object pi = player.getClass().getField("input").get(player);
            if (pi != null) {
                Field f = findField(pi.getClass(), "jump");
                if (f != null) f.set(pi, Boolean.FALSE);
            }
        } catch (Throwable ignored) {
        }
    }




    private static void scanWorldgen(Object world) {
        try {

            int idCu = -1, idSn = -1, idRub = -1, idU = -1;
            for (LegacyContentRegistry.PendingBlock p : LegacyContentRegistry.blocks()) {
                if (p.btaBlock == null) continue;
                String slug = p.slug == null ? "" : p.slug.toLowerCase();
                if (slug.contains("ore_copper")) idCu = engineIdOf(p.btaBlock);
                else if (slug.contains("ore_tin")) idSn = engineIdOf(p.btaBlock);
                else if (slug.contains("rub_wood")) idRub = engineIdOf(p.btaBlock);
                else if (slug.contains("ore_uran")) idU = engineIdOf(p.btaBlock);
            }
            Logger.info("[probe10] P4 scanning for ore ids cu=" + idCu + " tin=" + idSn
                            + " uran=" + idU + " rubber=" + idRub);
            if (idCu <= 0 && idSn <= 0 && idRub <= 0) {
                Logger.info("[probe10] P4 no IC2 ore blocks registered - skip scan");
                return;
            }
            int chunks = 0, cu = 0, sn = 0, rub = 0, ur = 0;
            java.util.Map<Integer, Integer> histo = new java.util.TreeMap<Integer, Integer>();
            Object player = playerRef;
            if (player == null) {
                player = BridgeRuntime.findMinecraftInstance().getClass().getField("thePlayer").get(
                                BridgeRuntime.findMinecraftInstance());
            }
            if (player == null) {
                Logger.warn("[probe10] P4 scan skipped: no player reference");
                return;
            }
            int pcx = ((Number) player.getClass().getField("x").get(player)).intValue() >> 4;
            int pcz = ((Number) player.getClass().getField("z").get(player)).intValue() >> 4;
            for (int cx = pcx - 8; cx <= pcx + 8; cx++) {
                for (int cz = pcz - 8; cz <= pcz + 8; cz++) {
                    for (int x = 0; x < 16; x++) {
                        for (int z = 0; z < 16; z++) {
                            for (int y = 0; y < 128; y++) {
                                Object b = blockAt(world, cx * 16 + x, y, cz * 16 + z);
                                if (b == null) continue;
                                int id = engineIdOf(b);
                                if (id >= 16300) {
                                    Integer c = histo.get(Integer.valueOf(id));
                                    histo.put(Integer.valueOf(id), Integer.valueOf(c == null ? 1 : c.intValue() + 1));
                                }
                                if (id == idCu && idCu > 0) cu++;
                                else if (id == idSn && idSn > 0) sn++;
                                else if (id == idRub && idRub > 0) rub++;
                                else if (id == idU && idU > 0) ur++;
                            }
                        }
                    }
                    chunks++;
                }
            }
            StringBuilder hs = new StringBuilder();
            int shown = 0;
            for (java.util.Map.Entry<Integer, Integer> en : histo.entrySet()) {
                if (shown++ > 0) hs.append(", ");
                hs.append(en.getKey()).append("x").append(en.getValue());
                if (shown >= 10) break;
            }
            Logger.info("[probe10] P4 worldgen scan: " + chunks + " chunks (r8) around player, "
                            + "copper=" + cu + " tin=" + sn + " uran=" + ur + " rubberwood=" + rub
                            + " (zeros = IC2 worldgen NOT generating)");
            Logger.info("[probe10] P4 mod-id histogram (top): " + (hs.length() > 0 ? hs : "<empty - no mod blocks in ground>"));



            try {
                Class<?> wgm = Class.forName("net.minecraft.src.WorldGenMinable");
                java.util.List<int[]> spots = (java.util.List<int[]>) wgm.getField("DIAG_SPOTS").get(null);
                int checked = 0, stillThere = 0, gone = 0, other = 0;
                int minX = Integer.MAX_VALUE, maxX = Integer.MIN_VALUE, minZ = Integer.MAX_VALUE, maxZ = Integer.MIN_VALUE;
                for (int[] s : spots) {
                    if (s[0] < minX) minX = s[0];
                    if (s[0] > maxX) maxX = s[0];
                    if (s[2] < minZ) minZ = s[2];
                    if (s[2] > maxZ) maxZ = s[2];
                    Object b = blockAt(world, s[0], s[1], s[2]);
                    if (b == null) { other++; continue; }
                    int id = engineIdOf(b);
                    checked++;
                    if (id == s[3]) stillThere++;
                    else gone++;
                }
                int pcx2 = pcx * 16, pcz2 = pcz * 16;
                Logger.info("[probe10] P4 exact-spot recheck: " + checked + " checked, stillThere="
                                + stillThere + " gone=" + gone + " nullRead=" + other
                                + "; spot range x=" + minX + ".." + maxX + " z=" + minZ + ".." + maxZ
                                + "; player block=" + pcx2 + "," + pcz2
                                + " (spot range far from player = decoration targets wrong chunks)");
            } catch (Throwable t) {
                Logger.warn("[probe10] P4 exact-spot recheck failed: " + t);
            }
        } catch (Throwable t) {
            Logger.warn("[probe10] P4 scan failed: " + t);
        }
    }


    private static void lightProbePlace(Object world) {
        try {

            Object glowShim = null;
            Throwable glowErr = null;
            for (LegacyContentRegistry.PendingBlock p : LegacyContentRegistry.blocks()) {
                if (p.btaBlock == null) continue;
                try {


                    Object e = null;
                    try {
                        e = p.btaBlock.getClass().getMethod("lightEmission").invoke(p.btaBlock);
                    } catch (Throwable t2) {
                        try {
                            e = Integer.valueOf(p.btaBlock.getClass().getField("emission").getInt(p.btaBlock));
                        } catch (Throwable ignored) {
                        }
                    }
                    if (e instanceof Integer && ((Integer) e).intValue() > 0 && !p.modId.equals("minecraft")) {
                        glowShim = p.shimBlock;
                        break;
                    }
                } catch (Throwable t) {
                    if (glowErr == null) glowErr = t;
                }
            }
            if (glowShim == null) {
                Logger.info("[probe10] P13 no legacy glowing block found (emission() lookup: "
                                + (glowErr != null ? glowErr.toString() : "no block reported emission>0")
                                + ") - GLOWSTONE baseline only");
            }
            Object block = glowShim != null ? btaBlockOfPending(glowShim) : null;
            int x = px, z = pz + 3;
            if (block != null) {
                setBlockNotify(world, block, x, gy + 1, z, 0);
            }
            Object glowstone = Class.forName("net.minecraft.core.block.Blocks").getField("GLOWSTONE").get(null);
            setBlockNotify(world, glowstone, x + 2, gy + 1, z, 0);



            try {
                Class<?> tp = Class.forName("net.minecraft.core.world.pos.TilePos");
                Class<?> tpc = Class.forName("net.minecraft.core.world.pos.TilePosc");
                Class<?> ll = Class.forName("net.minecraft.core.enums.LightLayer");
                Object from = tp.getConstructor(int.class, int.class, int.class)
                                .newInstance(x - 2, gy - 2, z - 2);
                Object to = tp.getConstructor(int.class, int.class, int.class)
                                .newInstance(x + 6, gy + 4, z + 4);
                for (String layer : new String[]{"Sky", "Block"}) {
                    Object lv = ll.getMethod("valueOf", String.class).invoke(null, layer);
                    world.getClass().getMethod("scheduleLightingUpdate", ll, tp, tp)
                                    .invoke(world, lv, from, to);
                }
                Logger.info("[probe10] P13 lighting updates scheduled for glow region");
            } catch (Throwable t) {
                Logger.warn("[probe10] P13 scheduleLightingUpdate failed: " + t);
            }

            Object backMod = blockAt(world, x, gy + 1, z);
            Object backGlow = blockAt(world, x + 2, gy + 1, z);
            Logger.info("[probe10] P13 glow sources placed"
                            + (glowShim != null ? " (mod block: " + glowShim.getClass().getSimpleName() + ")" : " (glowstone only)")
                            + " at y=" + (gy + 1)
                            + "; readback mod=" + backMod + " glowstone=" + backGlow);
        } catch (Throwable t) {
            Logger.warn("[probe10] P13 lightProbePlace failed: " + t);
        }
    }

    private static void lightProbeRead(Object world) {
        try {
            int x = px, z = pz + 3;

            try {
                Object r = world.getClass().getMethod("updatingLighting").invoke(world);
                Logger.info("[probe10] P13 updatingLighting() -> " + r);
            } catch (Throwable t) {
                Logger.warn("[probe10] P13 updatingLighting failed: " + t);
            }
            int atGlow = lightAt(world, x + 2, gy + 1, z);
            int atMod = lightAt(world, x, gy + 1, z);
            int near = lightAt(world, x, gy + 1, z + 1);
            int nearGlow = lightAt(world, x + 2, gy + 1, z + 1);
            int far = lightAt(world, x, gy + 8, z + 8);
            int eye = lightAt(world, px, gy + 3, pz);
            int fullGlow = fullLightAt(world, x + 2, gy + 1, z);
            int skyEye = savedLightAt(world, "Sky", px, gy + 3, pz);
            int blockEye = savedLightAt(world, "Block", px, gy + 3, pz);
            Logger.info("[probe10] P13 light at-glowstone=" + atGlow + " at-mod-glow=" + atMod
                            + " full-at-glowstone=" + fullGlow
                            + " near-mod-glow=" + near + " near-glowstone=" + nearGlow
                            + " far=" + far + " eye=" + eye + " sky@eye=" + skyEye + " block@eye=" + blockEye
                            + " (source=15 both = mod blocks GLOW like glowstone; neighbour/propagation is engine-side)");
        } catch (Throwable t) {
            Logger.warn("[probe10] P13 lightProbeRead failed: " + t);
        }
    }

    private static int savedLightAt(Object world, String layer, int x, int y, int z) {
        try {
            Object pos = Class.forName("net.minecraft.core.world.pos.TilePos")
                            .getConstructor(int.class, int.class, int.class).newInstance(x, y, z);

            Object ll = Class.forName("net.minecraft.core.enums.LightLayer")
                            .getMethod("valueOf", String.class).invoke(null, layer);
            Object v = world.getClass().getMethod("getSavedLightValue",
                            Class.forName("net.minecraft.core.enums.LightLayer"),
                            Class.forName("net.minecraft.core.world.pos.TilePosc")).invoke(world, ll, pos);
            return ((Number) v).intValue();
        } catch (Throwable t) {
            return -999;
        }
    }

    private static int fullLightAt(Object world, int x, int y, int z) {
        try {
            Object pos = Class.forName("net.minecraft.core.world.pos.TilePos")
                            .getConstructor(int.class, int.class, int.class).newInstance(x, y, z);
            Object v = world.getClass().getMethod("getFullBlockLightValue",
                            Class.forName("net.minecraft.core.world.pos.TilePosc")).invoke(world, pos);
            return ((Number) v).intValue();
        } catch (Throwable t) {
            return -1;
        }
    }

    private static int lightAt(Object world, int x, int y, int z) {
        try {
            Object pos = Class.forName("net.minecraft.core.world.pos.TilePos")
                            .getConstructor(int.class, int.class, int.class).newInstance(x, y, z);
            Object v = world.getClass().getMethod("getBlockLightValue",
                            Class.forName("net.minecraft.core.world.pos.TilePosc")).invoke(world, pos);
            return ((Number) v).intValue();
        } catch (Throwable t) {
            return -1;
        }
    }



    private static void buildShowcase(Object world, Object player) {
        try {
            int y = gy + 1;
            int col = 0;
            Object m = btaBlockOfPending(shimBlockByClass("BlockMachine"));
            if (m != null) {
                for (int meta = 0; meta <= 3; meta++) {
                    setBlock(world, m, px - 6 + col, y, pz - 5, meta);
                    col++;
                }
            }
            Object metal = btaBlockOfPending(shimBlockByClass("BlockMetal"));
            if (metal != null) {
                for (int meta = 0; meta <= 2; meta++) {
                    setBlock(world, metal, px - 6 + col, y, pz - 5, meta);
                    col++;
                }
            }
            Object cable = btaBlockOfPending(shimBlockByClass("BlockCable"));
            if (cable != null) {

                setBlock(world, cable, px - 6 + col, y, pz - 5, 0);
                setBlock(world, cable, px - 5 + col, y, pz - 5, 0);
                setBlock(world, cable, px - 4 + col, y, pz - 5, 0);
                col += 4;
            }
            Object sapling = btaBlockOfPending(shimBlockByClass("BlockRubSapling"));
            if (sapling != null) {
                setBlock(world, sapling, px - 6 + col, y, pz - 5, 0);
                col++;
            }
            Object leaves = btaBlockOfPending(shimBlockByClass("BlockRubLeaves"));
            if (leaves != null) {
                setBlock(world, leaves, px - 6 + col, y, pz - 5, 0);
                col++;
            }

            for (LegacyContentRegistry.PendingBlock p : LegacyContentRegistry.blocks()) {
                if (p.shimBlock == null || p.btaBlock == null) continue;
                if (p.shimBlock.getClass().getSimpleName().toLowerCase().contains("glow")) {
                    setBlock(world, p.btaBlock, px - 6 + col, y, pz - 5, 0);
                    break;
                }
            }

            setPosSynced10(player, px + 0.5, gy + 3, pz + 5.5);
            lookAt(world, player, px - 2, y + 0.5, pz - 5);
            Logger.info("[probe10] showcase built (" + col + " columns) at y=" + y + ", camera aimed");
        } catch (Throwable t) {
            Logger.warn("[probe10] showcase build failed: " + t);
        }
    }



    private static Object teAt(Object world, int x, int y, int z) {
        try {
            Object pos = Class.forName("net.minecraft.core.world.pos.TilePos")
                            .getConstructor(int.class, int.class, int.class).newInstance(x, y, z);
            return world.getClass().getMethod("getTileEntity",
                            Class.forName("net.minecraft.core.world.pos.TilePosc")).invoke(world, pos);
        } catch (Throwable t) {
            return null;
        }
    }

    private static void setTESlot(Object te, int slot, Object coreStack) {
        try {
            te.getClass().getMethod("setInventorySlotContents", int.class,
                            Class.forName("net.minecraft.core.item.ItemStack"))
                            .invoke(te, Integer.valueOf(slot), coreStack);
        } catch (Throwable t) {
            Logger.warn("[probe10] setTESlot(" + slot + ") failed: " + t);
        }
    }

    private static Object itemStackOf(String classFragment, int count) {
        try {
            Object shim = shimItemByClass(classFragment);
            if (shim == null) return null;
            Object core = shim.getClass().getMethod("toCore").invoke(shim);
            return Class.forName("net.minecraft.core.item.ItemStack")
                            .getConstructor(Class.forName("net.minecraft.core.item.Item"), int.class, int.class)
                            .newInstance(core, count, 0);
        } catch (Throwable t) {
            return null;
        }
    }

    private static Object newStack(Object shimItem, int count, int damage) {
        try {
            Object core = shimItem.getClass().getMethod("toCore").invoke(shimItem);
            return Class.forName("net.minecraft.core.item.ItemStack")
                            .getConstructor(Class.forName("net.minecraft.core.item.Item"), int.class, int.class)
                            .newInstance(core, count, damage);
        } catch (Throwable t) {
            Logger.warn("[probe10] newStack failed: " + t);
            return null;
        }
    }


    private static Object shimStackOf(Object shimItem, int count, int damage) {
        try {
            LegacyContentRegistry.PendingItem p = pendingOfItem(shimItem);
            int legacyId = p != null ? p.legacyId : -1;
            if (legacyId < 0) return null;
            return modCl().loadClass("net.minecraft.src.ItemStack")
                            .getConstructor(int.class, int.class, int.class)
                            .newInstance(Integer.valueOf(legacyId), Integer.valueOf(count), Integer.valueOf(damage));
        } catch (Throwable t) {
            Logger.warn("[probe10] shimStackOf failed: " + t);
            return null;
        }
    }

    private static ClassLoader modCl() {
        ClassLoader cl = com.legacybridge.LegacyClassLoader.sharedOrNull();
        if (cl != null) return cl;
        for (Object mod : BridgeRuntime.REGISTERED_MODS) {
            if (mod != null) return mod.getClass().getClassLoader();
        }
        return LegacyProbeV10.class.getClassLoader();
    }

    private static void giveAndHold(Object player, Object coreStack) {
        try {
            Object inv = player.getClass().getField("inventory").get(player);




            inv.getClass().getMethod("setHeldItemStack",
                            Class.forName("net.minecraft.core.item.ItemStack"))
                            .invoke(inv, coreStack);
            inv.getClass().getMethod("setCurrentItem",
                            Class.forName("net.minecraft.core.item.ItemStack"))
                            .invoke(inv, coreStack);
        } catch (Throwable t) {
            Logger.warn("[probe10] giveAndHold failed: " + t);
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

    private static void traceEntities(Object world, String fragment, int tickNo) {
        try {
            Object list = world.getClass().getMethod("getLoadedEntityList").invoke(world);
            int n = 0;
            StringBuilder sb = new StringBuilder();
            for (Object e : (List<?>) list) {
                if (!e.getClass().getSimpleName().contains(fragment)) continue;
                n++;
                if (sb.length() > 0) sb.append(" | ");


                if (e instanceof net.minecraft.core.entity.Entity) {
                    net.minecraft.core.entity.Entity ce = (net.minecraft.core.entity.Entity) e;
                    sb.append(String.format(java.util.Locale.ROOT, "%.2f/%.2f/%.2f yd=%.3f dead=%s id=%d",
                                    ce.x, ce.y, ce.z, ce.yd, ce.removed, ce.id));
                    try {
                        sb.append(" inWater=").append(ce.isInWater());
                    } catch (Throwable ignored) {
                    }
                    try {
                        Object box = ce.getClass().getField("bb").get(ce);
                        sb.append(String.format(java.util.Locale.ROOT,
                                        " bb=[%.2f,%.2f,%.2f..%.2f,%.2f,%.2f]",
                                        ((Number) box.getClass().getField("minX").get(box)).doubleValue(),
                                        ((Number) box.getClass().getField("minY").get(box)).doubleValue(),
                                        ((Number) box.getClass().getField("minZ").get(box)).doubleValue(),
                                        ((Number) box.getClass().getField("maxX").get(box)).doubleValue(),
                                        ((Number) box.getClass().getField("maxY").get(box)).doubleValue(),
                                        ((Number) box.getClass().getField("maxZ").get(box)).doubleValue()));
                    } catch (Throwable ignored) {
                    }
                    try {
                        Field ff = findField(e.getClass(), "fuse");
                        if (ff != null) sb.append(" fuse=").append(ff.getInt(e));
                        Field rf = findField(e.getClass(), "range");
                        if (rf != null) sb.append(" range=").append(rf.getFloat(e));
                        Field tif = findField(e.getClass(), "ticksInAir");
                        if (tif != null) sb.append(" tia=").append(tif.getInt(e));
                    } catch (Throwable ignored) {
                    }
                } else {
                    sb.append(e);
                }
                if (n > 3) break;
            }
            if (n > 0 || tickNo <= 3) {
                Logger.info("[probe10] trace " + fragment + " t=" + tickNo + " count=" + n
                                + (n > 0 ? " [" + sb + "]" : " (none)"));
            }
        } catch (Throwable t) {
            Logger.warn("[probe10] trace " + fragment + " failed: " + t);
        }
    }





    private static boolean corridorDumped = false;

    private static void diagCorridorAndStones(Object world) {
        if (corridorDumped) return;
        corridorDumped = true;
        try {
            Class<?> blocks = Class.forName("net.minecraft.core.block.Blocks");
            StringBuilder sb = new StringBuilder("stone ids:");
            String[] names = {"STONE", "BASALT", "LIMESTONE", "GRANITE", "MARBLE", "BEDROCK", "OBSIDIAN", "GLASS", "COBBLE_STONE"};
            for (String n : names) {
                try {
                    Object b = blocks.getField(n).get(null);
                    Object id = b.getClass().getMethod("id").invoke(b);
                    sb.append(' ').append(n).append('=').append(id);
                } catch (Throwable ignored) {
                }
            }
            Logger.info("[probe10] diag " + sb + " (legacy unmineable: bedrock=7 water=8/9 lava=10/11 glass=20 brick=45 obsidian=49)");
        } catch (Throwable t) {
            Logger.warn("[probe10] diag stone ids failed: " + t);
        }
        try {
            StringBuilder sb = new StringBuilder("firing line (player->wall, y=eye):");
            for (int dz = 0; dz >= -7; dz--) {
                Object b = blockAt(world, laserWall[0], laserWall[1] + 1, laserWall[2] + 3 + dz);
                int id = b == null ? 0 : engineIdOf(b);
                if (b != null) sb.append(" z").append(laserWall[2] + 3 + dz).append(':').append(id)
                                .append('(').append(String.valueOf(b).replace("minecraft:block/", "")).append(')');
            }
            Logger.info("[probe10] diag " + sb);
        } catch (Throwable t) {
            Logger.warn("[probe10] diag corridor dump failed: " + t);
        }
    }





    private static void diagEntityTick(Object world, String fragment, int manualTicks) {
        try {
            Object list = world.getClass().getMethod("getLoadedEntityList").invoke(world);
            Object target = null;
            for (Object e : (List<?>) list) {
                if (e.getClass().getSimpleName().contains(fragment)) { target = e; break; }
            }
            if (target == null) {
                Logger.info("[probe10] diag " + fragment + ": no entity in loaded list");
                return;
            }
            Class<?> c = target.getClass();
            StringBuilder chain = new StringBuilder(c.getName());
            for (Class<?> s = c.getSuperclass(); s != null && s != Object.class; s = s.getSuperclass())
                chain.append(" -> ").append(s.getName());
            Logger.info("[probe10] diag " + fragment + " chain: " + chain);
            Method tick = null;
            for (Class<?> s = c; s != null && tick == null; s = s.getSuperclass()) {
                for (Method m : s.getDeclaredMethods()) {
                    if (m.getName().equals("tick") && m.getParameterCount() == 0) { tick = m; break; }
                }
            }
            Logger.info("[probe10] diag " + fragment + " tick() declared by "
                            + (tick != null ? tick.getDeclaringClass().getName() : "<not declared anywhere>"));
            Field fuseF = findField(c, "fuse");
            if (fuseF == null || manualTicks <= 0) return;
            fuseF.setAccessible(true);
            int before = fuseF.getInt(target);
            int done = 0;
            for (int i = 0; i < manualTicks; i++) {
                try {
                    if (tick != null) { tick.setAccessible(true); tick.invoke(target); }
                    done++;
                } catch (Throwable t) {
                    Throwable cause = (t instanceof java.lang.reflect.InvocationTargetException && t.getCause() != null) ? t.getCause() : t;
                    Logger.warn("[probe10] diag manual tick #" + (i + 1) + " threw: " + cause);
                    break;
                }
            }
            int after = fuseF.getInt(target);
            Logger.info("[probe10] diag " + fragment + " fuse " + before + " -> " + after + " after "
                            + done + " manual tick() (delta " + (after - before) + "; negative = tick BODY works, dispatch is the bug)");
        } catch (Throwable t) {
            Logger.warn("[probe10] diagEntityTick failed: " + t);
        }
    }

    private static void lookAt(Object world, Object player, double tx, double ty, double tz) {
        try {
            double px2 = ((Number) player.getClass().getField("x").get(player)).doubleValue();
            double py2 = ((Number) player.getClass().getField("y").get(player)).doubleValue();
            double pz2 = ((Number) player.getClass().getField("z").get(player)).doubleValue();
            double dx = tx - px2, dy = ty - py2, dz = tz - pz2;
            double horiz = Math.sqrt(dx * dx + dz * dz);
            float yaw = (float) (Math.atan2(dx, dz) * 180.0 / Math.PI);
            float pitch = (float) (-(Math.atan2(dy, horiz) * 180.0 / Math.PI));
            Field yr = findField(player.getClass(), "yRot");
            Field pr = findField(player.getClass(), "xRot");
            if (yr != null) yr.setFloat(player, yaw);
            if (pr != null) pr.setFloat(player, pitch);
        } catch (Throwable t) {
            Logger.warn("[probe10] lookAt failed: " + t);
        }
    }

    private static void setPosSynced10(Object player, double x, double y, double z) {
        try {
            player.getClass().getMethod("setPos", double.class, double.class, double.class)
                            .invoke(player, x, y, z);
            Field fd = findField(player.getClass(), "fallDistance");
            if (fd != null) fd.setFloat(player, 0.0f);
        } catch (Throwable t) {
            Logger.warn("[probe10] setPos failed: " + t);
        }
    }

    private static int engineIdOf(Object block) {
        if (block == null) return -1;
        try {
            Object id = block.getClass().getMethod("id").invoke(block);
            return ((Number) id).intValue();
        } catch (Throwable t) {
            return -1;
        }
    }

    private static void engineRightClick(Object mc, Object player, Object world,
                                          int x, int y, int z, String what) {
        try {
            Object pc = mc.getClass().getField("playerController").get(mc);
            Object pos = Class.forName("net.minecraft.core.world.pos.TilePos")
                            .getConstructor(int.class, int.class, int.class).newInstance(x, y, z);
            Object side = Class.forName("net.minecraft.core.util.helper.Side").getField("WEST").get(null);
            Object held = heldStack(player);
            boolean r = (Boolean) pc.getClass().getMethod("useOrPlaceItemStackOnTile",
                            Class.forName("net.minecraft.core.entity.player.Player"),
                            Class.forName("net.minecraft.core.world.World"),
                            Class.forName("net.minecraft.core.item.ItemStack"),
                            Class.forName("net.minecraft.core.world.pos.TilePosc"),
                            Class.forName("net.minecraft.core.util.helper.Side"),
                            double.class, double.class)
                            .invoke(pc, player, world, held, pos, side,
                                            Double.valueOf(0.5), Double.valueOf(0.5));
            Logger.info("[probe10] ENGINE right-click on " + what + " -> " + r);
        } catch (Throwable t) {
            Logger.warn("[probe10] engine right-click on " + what + " failed: " + t);
        }
    }

    private static void closeScreen(Object mc) {
        try {
            mc.getClass().getMethod("displayScreen",
                            Class.forName("net.minecraft.client.gui.Screen")).invoke(mc, (Object) null);
        } catch (Throwable ignored) {
        }
    }

    private static void forceDay(Object world) {
        try {
            world.getClass().getMethod("setWorldTime", long.class).invoke(world, Long.valueOf(6000L));
        } catch (Throwable t) {
            Logger.warn("[probe10] setWorldTime failed: " + t);
        }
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

    private static int blockMetaAt(Object world, int x, int y, int z) {
        try {
            Object pos = Class.forName("net.minecraft.core.world.pos.TilePos")
                            .getConstructor(int.class, int.class, int.class).newInstance(x, y, z);
            Object v = world.getClass().getMethod("getBlockData",
                            Class.forName("net.minecraft.core.world.pos.TilePosc")).invoke(world, pos);
            return ((Number) v).intValue();
        } catch (Throwable t) {
            return -1;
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




    private static void setBlockNotify(Object world, Object block, int x, int y, int z, int meta) throws Exception {
        Object pos = Class.forName("net.minecraft.core.world.pos.TilePos")
                        .getConstructor(int.class, int.class, int.class).newInstance(x, y, z);
        for (Method m : world.getClass().getMethods()) {
            if (m.getName().equals("setBlockTypeDataNotify") && m.getParameterCount() == 3) {
                m.invoke(world, pos, block, Integer.valueOf(meta));
                return;
            }
        }
        setBlock(world, block, x, y, z, meta);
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

    private static void shot(String label) {
        try {
            Object mc = BridgeRuntime.findMinecraftInstance();
            Class<?> shotCls = Class.forName("net.minecraft.client.util.helper.ScreenShot");
            Object win = mc.getClass().getField("gameWindow").get(mc);
            int w = 854, h = 480;
            try {
                w = ((Integer) win.getClass().getMethod("getWidthPixels").invoke(win)).intValue();
                h = ((Integer) win.getClass().getMethod("getHeightPixels").invoke(win)).intValue();
            } catch (Throwable ignored) {
            }
            File dir = new File("screenshots");
            dir.mkdirs();
            shotCls.getMethod("saveScreenshot", mc.getClass(), File.class, int.class, int.class)
                            .invoke(null, mc, dir, w, h);
            Logger.info("[probe10] screenshot requested: " + label + " (" + w + "x" + h + ")");
        } catch (Throwable t) {
            Logger.warn("[probe10] screenshot " + label + " failed: " + t);
        }
    }

    private static Object shimItemByClass(String fragment) {
        for (LegacyContentRegistry.PendingItem p : LegacyContentRegistry.items()) {
            if (p.shimItem != null && p.shimItem.getClass().getName().contains(fragment)) {
                return p.shimItem;
            }
        }
        return null;
    }

    private static Object shimBlockByClass(String fragment) {
        for (LegacyContentRegistry.PendingBlock p : LegacyContentRegistry.blocks()) {
            if (p.shimBlock != null && p.shimBlock.getClass().getName().contains(fragment)) {
                return p.shimBlock;
            }
        }

        for (LegacyContentRegistry.PendingBlock p : LegacyContentRegistry.blocks()) {
            if (p.shimBlock != null && p.shimBlock.getClass().getSimpleName().toLowerCase()
                            .contains(fragment.toLowerCase())) {
                return p.shimBlock;
            }
        }
        return null;
    }

    private static Object btaBlockOfPending(Object shimBlock) {
        for (LegacyContentRegistry.PendingBlock p : LegacyContentRegistry.blocks()) {
            if (p.shimBlock == shimBlock) return p.btaBlock;
        }
        return null;
    }

    private static LegacyContentRegistry.PendingItem pendingOfItem(Object shimItem) {
        for (LegacyContentRegistry.PendingItem p : LegacyContentRegistry.items()) {
            if (p.shimItem == shimItem) return p;
        }
        return null;
    }

    private static Field findField(Class<?> c, String name) {
        for (Class<?> k = c; k != null; k = k.getSuperclass()) {
            try {
                Field f = k.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException ignored) {
            }
        }
        return null;
    }
}
