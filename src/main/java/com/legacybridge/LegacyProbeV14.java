















package com.legacybridge;

import com.legacybridge.BridgeRuntime;
import com.legacybridge.LegacyContentRegistry;
import com.legacybridge.LegacyRecipeBridge;
import com.legacybridge.Logger;
import com.legacybridge.bridge.LegacyEngineBridge;
import com.legacybridge.client.LegacyAutoTest;
import com.legacybridge.client.LegacyEntityRendererAdapter;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Random;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.Mob;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.World;
import net.minecraft.core.world.chunk.Chunk;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.core.world.pos.TilePosc;
import net.minecraft.src.InventoryPlayer;

public final class LegacyProbeV14 {
    private static int phase = 0;
    private static int wait;
    private static int jetTicks;
    private static boolean worldRequested;
    private static int shotCount;

    private static int probeTick;
    private static Boolean tVis;
    private static Boolean tProj;
    private static Boolean tCrop;
    private static Boolean tSapl;
    private static Boolean tDoor;
    private static Boolean tFace;
    private static Boolean tJet;
    private static Boolean tOre;
    private static Boolean tSmelt;
    private static Boolean tMob;
    private static String dVis;
    private static String dProj;
    private static String dCrop;
    private static String dSapl;
    private static String dDoor;
    private static String dFace;
    private static String dJet;
    private static String dOre;
    private static String dSmelt;
    private static String dMob;
    private static int trainX;
    private static int trainY;
    private static int trainZ;
    private static Object trainEntity;
    private static Object trainCar1;
    private static Object trainCar2;

    private static void freezeCar(Object car) {
        if (car == null) return;
        try {
            car.getClass().getField("xd").setDouble(car, 0.0);
            car.getClass().getField("yd").setDouble(car, 0.0);
            car.getClass().getField("zd").setDouble(car, 0.0);
        } catch (Throwable ignored) {
        }
    }

    private static final java.util.List<Object> spawnedMobs = new java.util.ArrayList<Object>();

    private static Object projEntity;
    private static int cropX0;
    private static int cropY;
    private static int cropZ0;
    private static double jetY0;
    private static int jetDmg0;
    private static boolean jetHolding;
    private static int dynTicks;
    private static boolean dynDone;
    private static Object dynEntity;
    private static Object dynServerWorld;
    private static int dynFuse0 = -1;
    private static int dynX;
    private static int dynY;
    private static int dynZ;
    private static Boolean tDyn;
    private static String dDyn = "-";
    private static double oreTpX;
    private static double oreTpZ;

    static {
        dVis = "-";
        dProj = "-";
        dCrop = "-";
        dSapl = "-";
        dDoor = "-";
        dFace = "-";
        dJet = "-";
        tDyn = Boolean.FALSE;
        dOre = "-";
        dSmelt = "-";
        dMob = "-";
        cropX0 = Integer.MIN_VALUE;
        jetY0 = -1.0;
        jetDmg0 = -1;
    }

    private LegacyProbeV14() {
    }

    static boolean enabled() {
        return Boolean.getBoolean("legacybridge.probe14");
    }






    public static void preDispatch() {
        LegacyProbeV14.freezeTrain();
        if (!jetHolding) return;
        try {


            Object mc = LegacyProbeV14.clientMinecraft();
            if (mc == null) return;
            Object player = null;
            try {
                player = mc.getClass().getField("thePlayer").get(mc);
            } catch (Throwable ignored) {}
            if (player == null) return;
            Object input = player.getClass().getField("input").get(player);
            input.getClass().getField("jump").setBoolean(input, true);
            java.lang.reflect.Field jf = null;
            for (Class<?> c = player.getClass(); c != null && jf == null; c = c.getSuperclass()) {
                try { jf = c.getDeclaredField("isJumping"); } catch (NoSuchFieldException ignored) {}
            }
            if (jf != null) {
                jf.setAccessible(true);
                jf.setBoolean(player, true);
            }
        } catch (Throwable t) {
            Logger.warn("[probe14] preDispatch failed: " + t);
        }
    }

    public static void tick() {
        try {
            Object object = LegacyProbeV14.clientMinecraft();
            if (object == null) {
                return;
            }
            Object object2 = null;
            try {
                object2 = object.getClass().getField("thePlayer").get(object);
            }
            catch (Throwable throwable) {}
            if (object2 == null) {
                if (!worldRequested) {
                    worldRequested = true;
                    try {
                        Object obj = Class.forName("net.minecraft.core.world.settings.WorldConfiguration").getDeclaredConstructor(new Class[0]).newInstance(new Object[0]);
                        Field field = obj.getClass().getDeclaredField("worldName");
                        field.setAccessible(true);
                        field.set(obj, "lb-probe14");
                        object.getClass().getMethod("createAndStartWorld", Class.forName("net.minecraft.core.world.settings.WorldConfiguration")).invoke(object, obj);
                        Logger.info("[probe14] world creation requested");
                    }
                    catch (Throwable throwable) {
                        Logger.warn("[probe14] world creation failed: " + throwable);
                    }
                }
                return;
            }
            Object object3 = LegacyProbeV14.worldOf(object2);
            if (object3 == null) {
                return;
            }



            try {
                if ((probeTick++ & 31) == 0) {
                    LegacyProbeV14.healPlayer(object2);
                }
            } catch (Throwable ignored) {
            }
            if (wait > 0) {
                --wait;
                return;
            }
            LegacyProbeV14.step(object, object2, object3);
        }
        catch (Throwable throwable) {
            Logger.warn("[probe14] tick failed: " + throwable);
        }
    }

    private static void step(Object object, Object object2, Object object3) throws Exception {
        switch (phase) {
            case 0: {
                Logger.info("[probe14] === starting visual probe (world ready) ===");



                try {
                    object.getClass().getMethod("displayScreen", Class.forName("net.minecraft.client.gui.Screen"))
                                    .invoke(object, new Object[]{null});
                    Object scr = object.getClass().getField("currentScreen").get(object);
                    Logger.info("[probe14] screen after displayScreen(null): " + (scr == null ? "NULL (world visible)" : scr.getClass().getName()));
                }
                catch (Throwable t) {
                    Logger.warn("[probe14] displayScreen(null) failed: " + t);
                }
                try {
                    Class<?> clazz = Class.forName("net.minecraft.client.gui.hud.component.HudComponents");
                    Object object4 = clazz.getField("F3_DEBUG").get(null);
                    object4.getClass().getMethod("setEnabled", Boolean.TYPE).invoke(object4, Boolean.FALSE);
                }
                catch (Throwable throwable) {}
                LegacyProbeV14.lightWorld(object3);
                phase = 1;
                wait = 40;
                break;
            }
            case 1: {
                try {
                    LegacyProbeV14.spawnTrainOnRail(object3, object2);
                }
                catch (Throwable throwable) {
                    dVis = "spawn failed: " + throwable;
                    Logger.warn("[probe14] train spawn failed: " + throwable);
                }
                phase = 2;
                wait = 80;
                break;
            }
            case 2: {
                LegacyProbeV14.lightWorld(object3);
                LegacyProbeV14.freezeTrain();
                LegacyProbeV14.aimAtTrain(object2);
                LegacyProbeV14.shot("train1");
                long l = LegacyEntityRendererAdapter.RENDER_CALLS.get();
                dVis = "renderCalls=" + l;
                Logger.info("[probe14] TVIS diag: " + dVis);
                phase = 3;
                wait = 30;
                break;
            }
            case 3: {
                LegacyProbeV14.freezeTrain();
                LegacyProbeV14.aimAtTrain(object2);
                phase = 4;
                wait = 20;
                break;
            }
            case 4: {
                LegacyProbeV14.freezeTrain();
                LegacyProbeV14.aimAtTrain(object2);
                LegacyProbeV14.shot("train2");
                String string = LegacyAutoTest.analyzeRegion("train2", "train-region");
                long rc = LegacyEntityRendererAdapter.RENDER_CALLS.get();
                String lastEnt = LegacyEntityRendererAdapter.lastRenderedEntity;



                dVis = "renderCalls=" + rc + " last=" + lastEnt + " | region: " + string;
                tVis = rc > 0 && string != null && !string.contains("EMPTY");
                Logger.info("[probe14] TVIS(prelim)=" + LegacyProbeV14.pass(tVis) + " " + dVis);






                LegacyEntityRendererAdapter.suppressDraws = 12;
                phase = 17;
                wait = 14;
                break;
            }
            case 17: {


                LegacyProbeV14.freezeTrain();
                LegacyProbeV14.aimAtTrain(object2);
                LegacyProbeV14.shot("train2off");
                phase = 21;
                wait = 12;
                break;
            }
            case 21: {
                int changed = LegacyProbeV14.changedPxLastTwoShots();
                LegacyEntityRendererAdapter.suppressDraws = 0;
                dVis = dVis + " | A/B changedPx=" + changed;
                tVis = Boolean.TRUE.equals(tVis) && changed >= 60;
                Logger.info("[probe14] TVIS=" + LegacyProbeV14.pass(tVis) + " " + dVis);
                if (Boolean.getBoolean("legacybridge.traintop")) {



                    phase = 40;
                    wait = 10;
                    break;
                }
                phase = 5;
                wait = 10;
                break;
            }
            case 40: {




                try {
                    Object t = trainEntity;
                    if (t != null) {
                        double tx = t.getClass().getField("x").getDouble(t);
                        double ty = t.getClass().getField("y").getDouble(t);
                        double tz = t.getClass().getField("z").getDouble(t);
                        Class<?> mc = Class.forName("EntityMinecartBis", true,
                                        t.getClass().getClassLoader());
                        Object wood = mc.getConstructor(World.class, Double.TYPE, Double.TYPE,
                                        Double.TYPE, Integer.TYPE)
                                        .newInstance(object3, tx - 3.0, ty, tz, 9);
                        Object pass = mc.getConstructor(World.class, Double.TYPE, Double.TYPE,
                                        Double.TYPE, Integer.TYPE)
                                        .newInstance(object3, tx + 3.0, ty, tz, 11);
                        object3.getClass().getMethod("entityJoinedWorld", Entity.class)
                                        .invoke(object3, wood);
                        object3.getClass().getMethod("entityJoinedWorld", Entity.class)
                                        .invoke(object3, pass);
                        trainCar1 = wood;
                        trainCar2 = pass;
                        Logger.info("[probe14] extra cars spawned: wood@-3 passenger3@+3");
                    }
                } catch (Throwable throwable) {
                    Logger.warn("[probe14] extra car spawn failed: " + throwable);
                }

                try {
                    Object t = trainEntity;
                    if (t != null) {
                        double tx = t.getClass().getField("x").getDouble(t);
                        double ty = t.getClass().getField("y").getDouble(t);
                        double tz = t.getClass().getField("z").getDouble(t);
                        object2.getClass().getMethod("moveTo", Double.TYPE, Double.TYPE, Double.TYPE,
                                        Float.TYPE, Float.TYPE).invoke(object2,
                                        tx + 0.01, ty + 7.5, tz + 0.01, 0.0F, 88.0F);
                        Logger.info("[probe14] traintop cam placed above train");
                    }
                } catch (Throwable throwable) {
                    Logger.warn("[probe14] traintop cam failed: " + throwable);
                }
                LegacyProbeV14.freezeTrain();
                freezeCar(trainCar1);
                freezeCar(trainCar2);
                LegacyProbeV14.shot("traintop");
                phase = 41;
                wait = 16;
                break;
            }
            case 41: {

                try {
                    Object t = trainEntity;
                    if (t != null) {
                        double tx = t.getClass().getField("x").getDouble(t);
                        double ty = t.getClass().getField("y").getDouble(t);
                        double tz = t.getClass().getField("z").getDouble(t);
                        object2.getClass().getMethod("moveTo", Double.TYPE, Double.TYPE, Double.TYPE,
                                        Float.TYPE, Float.TYPE).invoke(object2,
                                        tx + 4.2, ty + 3.8, tz + 4.2, 45.0F, 40.0F);
                        Logger.info("[probe14] traindiag cam placed");
                    }
                } catch (Throwable throwable) {
                    Logger.warn("[probe14] traindiag cam failed: " + throwable);
                }
                LegacyProbeV14.freezeTrain();
                freezeCar(trainCar1);
                freezeCar(trainCar2);
                LegacyProbeV14.shot("traindiag");
                phase = 42;
                wait = 16;
                break;
            }
            case 42: {


                try {
                    object3.getClass().getMethod("setWorldTime", Long.TYPE)
                                    .invoke(object3, 18000L);
                    Logger.info("[probe14] world time -> midnight (lightmap check)");
                } catch (Throwable throwable) {
                    Logger.warn("[probe14] setWorldTime failed: " + throwable);
                }
                phase = 43;
                wait = 20;
                break;
            }
            case 43: {
                LegacyProbeV14.freezeTrain();
                freezeCar(trainCar1);
                freezeCar(trainCar2);
                LegacyProbeV14.shot("trainnight");
                if (Boolean.getBoolean("legacybridge.convtest")) {
                    phase = 50;
                } else {
                    phase = 5;
                }
                wait = 10;
                break;
            }
            case 50: {


                try {
                    object3.getClass().getMethod("setWorldTime", Long.TYPE)
                                    .invoke(object3, 6000L);
                } catch (Throwable ignored) {
                }
                try {
                    Object mod = LegacyProbeV14.modInstance("mod_MineFactory");
                    Object convShim = null;
                    for (java.lang.reflect.Field f : mod.getClass().getFields()) {
                        if (f.getName().toLowerCase(java.util.Locale.ROOT).contains("conveyor")) {
                            convShim = f.get(mod);
                            break;
                        }
                    }

                    Object conv = convShim == null ? null
                                    : convShim.getClass().getMethod("handle").invoke(convShim);
                    if (conv != null) {
                        Object world = object3;
                        double px = trainX + 0.5, py = trainY, pz = trainZ + 4.5;
                        for (int i = 0; i < 3; i++) {
                            world.getClass().getMethod("setBlockTypeData",
                                            Class.forName("net.minecraft.core.world.pos.TilePosc"),
                                            Class.forName("net.minecraft.core.block.Block"), Integer.TYPE)
                                            .invoke(world, new TilePos((int) px - 1 + i, (int) py, (int) pz),
                                                            conv, Integer.valueOf(0));
                        }
                        Logger.info("[probe14] conveyor row placed (3 blocks) at "
                                        + ((int) px) + "/" + ((int) py) + "/" + ((int) pz));


                        LegacyProbeV14.aimCameraAt(object2, px, py + 0.15, pz, 3.5);
                        LegacyProbeV14.shot("conveyor");
                    } else {
                        Logger.warn("[probe14] no conveyor block found in mod_MineFactory");
                    }
                } catch (Throwable throwable) {
                    Logger.warn("[probe14] conveyor test failed: " + throwable);
                }
                phase = 51;
                wait = 16;
                break;
            }
            case 51: {
                LegacyProbeV14.shot("conveyor2");
                phase = 5;
                wait = 10;
                break;
            }
            case 5: {
                LegacyProbeV14.launchProjectiles(object3, object2);
                phase = 6;
                wait = 14;
                break;
            }
            case 6: {
                LegacyProbeV14.lightWorld(object3);
                LegacyProbeV14.reaimProjectile(object2);
                LegacyProbeV14.shot("projectile");
                String string = LegacyAutoTest.analyzeRegion("projectile", "proj-region");

                dProj = dProj + " | region: " + string;
                if (tProj != Boolean.FALSE) {
                    tProj = string != null && !string.contains("EMPTY");
                }
                Logger.info("[probe14] TPROJ(prelim)=" + LegacyProbeV14.pass(tProj) + " " + dProj);

                LegacyEntityRendererAdapter.suppressDraws = 12;
                phase = 18;
                wait = 14;
                break;
            }
            case 18: {
                LegacyProbeV14.lightWorld(object3);
                LegacyProbeV14.reaimProjectile(object2);
                LegacyProbeV14.shot("projoff");
                phase = 22;
                wait = 12;
                break;
            }
            case 22: {
                int changed = LegacyProbeV14.changedPxLastTwoShots();
                LegacyEntityRendererAdapter.suppressDraws = 0;
                dProj = dProj + " | A/B changedPx=" + changed;
                if (tProj != Boolean.FALSE) {
                    tProj = changed >= 40;
                }
                Logger.info("[probe14] TPROJ=" + LegacyProbeV14.pass(tProj) + " " + dProj);
                phase = 7;
                wait = 10;
                break;
            }
            case 7: {
                LegacyProbeV14.plantCrops(object3, object2);
                phase = 8;
                wait = 30;
                break;
            }
            case 8: {
                LegacyProbeV14.lightWorld(object3);
                LegacyProbeV14.shot("crops");
                tCrop = LegacyProbeV14.verifyCrops(object3);
                Logger.info("[probe14] TCROP=" + LegacyProbeV14.pass(tCrop) + " " + dCrop);
                phase = 9;
                wait = 10;
                break;
            }
            case 9: {
                tSapl = LegacyProbeV14.testSaplingGrowth(object3, object2);
                Logger.info("[probe14] TSAPL=" + LegacyProbeV14.pass(tSapl) + " " + dSapl);
                phase = 10;
                wait = 5;
                break;
            }
            case 10: {
                tDoor = LegacyProbeV14.testDoor(object3, object2);
                Logger.info("[probe14] TDOOR=" + LegacyProbeV14.pass(tDoor) + " " + dDoor);
                tFace = LegacyProbeV14.testMachineFacing(object3, object2);
                Logger.info("[probe14] TFACE=" + LegacyProbeV14.pass(tFace) + " " + dFace);
                phase = 11;
                wait = 5;
                break;
            }
            case 11: {
                LegacyProbeV14.startJetpackTest(object, object2);
                jetTicks = 60;
                phase = 12;
                wait = 0;
                break;
            }
            case 12: {





                LegacyProbeV14.holdJetpackTick(object, object2);
                if (--jetTicks > 0) {
                    break;
                }
                tJet = LegacyProbeV14.finishJetpackTest(object, object2);
                Logger.info("[probe14] TJET=" + LegacyProbeV14.pass(tJet) + " " + dJet);
                phase = 25;
                dynTicks = 0;
                wait = 5;
                break;
            }
            case 25: {





                if (dynTicks == 0) {
                        LegacyProbeV14.startDynamiteTest(object2);
                }
                dynTicks++;
                if (dynTicks < 130 && !dynDone) {
                        break;
                }
                if (!dynDone) {
                        tDyn = LegacyProbeV14.finishDynamiteTest();
                        Logger.info("[probe14] TDYN=" + LegacyProbeV14.pass(tDyn) + " " + dDyn);
                        dynDone = true;
                }
                phase = 13;
                wait = 5;
                break;
            }
            case 13: {
                LegacyProbeV14.teleportForOres(object, object2);
                phase = 14;
                wait = 400;
                break;
            }
            case 14: {
                tOre = LegacyProbeV14.scanForOres(object, object2, object3);
                Logger.info("[probe14] TORE=" + LegacyProbeV14.pass(tOre) + " " + dOre);
                phase = 15;
                wait = 5;
                break;
            }
            case 15: {
                tSmelt = LegacyProbeV14.testSmelting(object3, object2);
                Logger.info("[probe14] TSMELT=" + LegacyProbeV14.pass(tSmelt) + " " + dSmelt);
                phase = 19;
                wait = 5;
                break;
            }
            case 19: {




                LegacyProbeV14.teleportToMobPad(object3, object2);
                phase = 24;
                wait = 70;
                break;
            }
            case 24: {
                tMob = LegacyProbeV14.buildPadAndSpawnMobs(object3, object2);
                Logger.info("[probe14] TMOB(mocreatures)=" + LegacyProbeV14.pass(tMob) + " " + dMob);
                phase = 20;
                wait = 10;
                break;
            }
            case 20: {




                Logger.info("[probe14] mobs in world list: " + LegacyProbeV14.mobsInWorld(object3)
                                + "/" + spawnedMobs.size());
                LegacyProbeV14.lightWorld(object3);
                LegacyProbeV14.reaimMobs(object2);
                LegacyProbeV14.shot("mobsoff");
                phase = 23;
                wait = 12;
                break;
            }
            case 23: {
                int changed = LegacyProbeV14.changedPxLastTwoShots();
                LegacyEntityRendererAdapter.suppressDraws = 0;






                dMob = dMob + " | A/B changedPx=" + changed + " (informational)";
                Logger.info("[probe14] TMOB=" + LegacyProbeV14.pass(tMob) + " " + dMob);
                phase = 16;
                wait = 5;
                break;
            }
            case 16: {
                Logger.info("[probe14] ================= PROBE14 SUMMARY =================");
                Logger.info("[probe14] TVIS  (train visible)     = " + LegacyProbeV14.pass(tVis) + "  " + dVis);
                Logger.info("[probe14] TPROJ (projectiles drawn) = " + LegacyProbeV14.pass(tProj) + "  " + dProj);
                Logger.info("[probe14] TCROP (crops ok)          = " + LegacyProbeV14.pass(tCrop) + "  " + dCrop);
                Logger.info("[probe14] TSAPL (sapling grows)     = " + LegacyProbeV14.pass(tSapl) + "  " + dSapl);
                Logger.info("[probe14] TDOOR (door meta)         = " + LegacyProbeV14.pass(tDoor) + "  " + dDoor);
                Logger.info("[probe14] TFACE (machine facing)    = " + LegacyProbeV14.pass(tFace) + "  " + dFace);
                Logger.info("[probe14] TJET  (jetpack flies)     = " + LegacyProbeV14.pass(tJet) + "  " + dJet);
                Logger.info("[probe14] TDYN  (dynamite ignites)   = " + LegacyProbeV14.pass(tDyn) + "  " + dDyn);
                Logger.info("[probe14] TORE  (ic2 ores gen)      = " + LegacyProbeV14.pass(tOre) + "  " + dOre);
                Logger.info("[probe14] TSMELT (e-furnace cooks)  = " + LegacyProbeV14.pass(tSmelt) + "  " + dSmelt);
                Logger.info("[probe14] TMOB  (mocreatures drawn) = " + LegacyProbeV14.pass(tMob) + "  " + dMob);
                Logger.info("[probe14] ===================================================");
                phase = 99;
                break;
            }
        }
    }



    static void freezeTrain() {
        Object t = trainEntity;
        if (t == null) return;
        try {
            t.getClass().getField("xd").setDouble(t, 0.0);
            t.getClass().getField("yd").setDouble(t, 0.0);
            t.getClass().getField("zd").setDouble(t, 0.0);
        } catch (Throwable ignored) {
        }
    }



    static void aimAtTrain(Object playerObj) {
        Object t = trainEntity;
        if (t == null) return;
        try {
            double tx = t.getClass().getField("x").getDouble(t);
            double ty = t.getClass().getField("y").getDouble(t);
            double tz = t.getClass().getField("z").getDouble(t);


            aimCameraAt(playerObj, tx, ty, tz, 4.5);
        } catch (Throwable ignored) {
        }
    }

    private static void spawnTrainOnRail(Object object, Object object2) throws Exception {
        Object object3 = LegacyProbeV14.modInstance("mod_Train");
        World world = (World)object;
        Player player = (Player)object2;
        Object object4 = LegacyProbeV14.firstFieldInstanceOf(object3, "BlockDetectorRailFreight");
        if (object4 == null) {
            object4 = LegacyProbeV14.firstFieldInstanceOf(object3, "BlockRail");
        }
        if (object4 == null) {
            Logger.warn("[probe14] no rail block found in mod_Train");
            return;
        }




        int n = (int)Math.floor(player.x) + 24;
        int n2 = (int)Math.floor(player.z) + 24;
        int baseY = LegacyProbeV14.groundY(world, n, n2, (int)Math.floor(player.y));
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                for (int dy = 0; dy <= 8; dy++) {
                    world.setBlockTypeData((TilePosc)new TilePos(n + dx, baseY + dy, n2 + dz), Blocks.AIR, 0);
                }
                world.setBlockTypeData((TilePosc)new TilePos(n + dx, baseY - 1, n2 + dz), Blocks.STONE, 0);
            }
        }
        int n3 = baseY;
        trainX = n;
        trainY = n3;
        trainZ = n2;
        Object object5 = object4.getClass().getMethod("handle", new Class[0]).invoke(object4, new Object[0]);
        try {
            world.setBlockTypeData((TilePosc)new TilePos(n, n3, n2), (Block)object5, 0);

            Block placed = world.getBlockType(new TilePos(n, n3, n2));
            Logger.info("[probe14] rail placed: handle=" + object5 + " readback=" + placed
                            + " id=" + (placed == null ? "?" : String.valueOf(placed.id())));
        }
        catch (Throwable throwable) {
            Logger.warn("[probe14] rail place failed: " + throwable);
        }
        Class<?> clazz = Class.forName("EntityMinecartBis", true, object4.getClass().getClassLoader());
        Object obj = clazz.getConstructor(World.class, Double.TYPE, Double.TYPE, Double.TYPE, Integer.TYPE).newInstance(world, (double)n + 0.5, (double)n3 + 0.5, (double)n2 + 0.5, 5);
        trainEntity = obj;
        world.entityJoinedWorld((Entity)obj);
        LegacyProbeV14.aimCameraAt(object2, (double)n + 0.5, (double)n3 + 1.0, (double)n2 + 0.5, 3.0);
        Logger.info("[probe14] train spawned at " + n + "/" + n3 + "/" + n2);
    }

    private static void launchProjectiles(Object object, Object object2) throws Exception {
        Object obj;
        Class<?> clazz;
        World world = (World)object;
        Player player = (Player)object2;
        int n = (int)Math.floor(player.x);
        int n2 = (int)Math.floor(player.z);
        int n3 = LegacyProbeV14.groundY(world, n, n2, (int)Math.floor(player.y));
        LegacyProbeV14.aimCameraAt(object2, (double)n + 0.5, (double)n3 + 1.5, (double)n2 + 0.5, 6.0);
        ClassLoader classLoader = LegacyProbeV14.legacyLoader();


        ClassLoader balkonLoader = classLoader;
        try {
            Object balkonMod = LegacyProbeV14.modInstance("mod_WeaponMod");
            if (balkonMod != null) {
                balkonLoader = balkonMod.getClass().getClassLoader();
            }
        }
        catch (Throwable ignored) {}
        int n4 = 0;
        try {
            clazz = Class.forName("EntityDynamite", true, balkonLoader);
            obj = clazz.getConstructor(World.class, Double.TYPE, Double.TYPE, Double.TYPE).newInstance(world, (double)n + 0.5, (double)n3 + 1.5, (double)n2 + 0.5);
            LegacyProbeV14.setMotion(obj, 0.0, 0.35, 0.0);
            world.entityJoinedWorld((Entity)obj);
            ++n4;
        }
        catch (Throwable throwable) {
            Logger.warn("[probe14] balkon dynamite spawn failed: " + throwable);
        }
        try {


            clazz = Class.forName("ic2.EntityDynamite", true, classLoader);
            try {
                obj = clazz.getConstructor(World.class, Double.TYPE, Double.TYPE, Double.TYPE, Boolean.TYPE)
                                .newInstance(world, (double)n + 1.2, (double)n3 + 1.5, (double)n2 + 0.5, Boolean.FALSE);
            }
            catch (NoSuchMethodException e) {
                obj = clazz.getConstructor(World.class, Double.TYPE, Double.TYPE, Double.TYPE)
                                .newInstance(world, (double)n + 1.2, (double)n3 + 1.5, (double)n2 + 0.5);
            }
            LegacyProbeV14.setMotion(obj, 0.1, 0.4, 0.0);
            world.entityJoinedWorld((Entity)obj);
            projEntity = obj;
            ++n4;
        }
        catch (Throwable throwable) {
            Logger.warn("[probe14] ic2 dynamite spawn failed: " + throwable);
        }


        if (n4 == 0) {
            tProj = Boolean.FALSE;
        }
        dProj = "spawned=" + n4;
        Logger.info("[probe14] projectiles spawned: " + n4);
    }

    private static void plantCrops(Object object, Object object2) throws Exception {
        Object object3;
        Object object4;
        World world = (World)object;
        Player player = (Player)object2;
        Object object5 = LegacyProbeV14.modInstance("mod_Pamfood");
        if (object5 == null) {
            dCrop = "mod_Pamfood not loaded";
            return;
        }
        Object object6 = null;
        Field[] fieldArray = object5.getClass().getFields();
        int n = fieldArray.length;
        int n2 = 0;
        while (n2 < n) {
            object4 = fieldArray[n2];
            Object object7 = ((Field)object4).get(object5);
            if (object7 != null) {
                if (object7.getClass().getSimpleName().equals("BlockPamCrops")) {
                    object6 = object7;
                    break;
                }
                if (object7.getClass().isArray()) {
                    Object[] objectArray = (Object[])object7;
                    int n3 = objectArray.length;
                    int n4 = 0;
                    while (n4 < n3) {
                        object3 = objectArray[n4];
                        if (object3 != null && object3.getClass().getSimpleName().equals("BlockPamCrops")) {
                            object6 = object3;
                            break;
                        }
                        ++n4;
                    }
                    if (object6 != null) break;
                }
            }
            ++n2;
        }
        if (object6 == null) {
            dCrop = "no BlockPamCrops field";
            return;
        }
        object4 = object6.getClass().getMethod("handle", new Class[0]).invoke(object6, new Object[0]);
        n2 = (int)Math.floor(player.x) + 3;
        n = (int)Math.floor(player.z);
        int n5 = LegacyProbeV14.groundY(world, n2, n, (int)Math.floor(player.y));
        cropX0 = n2;
        cropY = n5 + 1;
        cropZ0 = n;
        int n6 = 0;
        while (n6 < 3) {
            object3 = new TilePos(n2 + n6, n5, n);
            world.setBlockTypeData((TilePosc)object3, Blocks.FARMLAND_DIRT, 0);
            TilePos tilePos = new TilePos(n2 + n6, n5 + 1, n);
            world.setBlockTypeData((TilePosc)tilePos, (Block)object4, n6 == 0 ? 0 : (n6 == 1 ? 3 : 7));
            ++n6;
        }
        LegacyProbeV14.aimCameraAt(object2, (double)n2 + 1.0, (double)n5 + 1.0, (double)n + 0.5, 3.5);
        Logger.info("[probe14] crops planted at " + n2 + "/" + (n5 + 1) + "/" + n);
    }

    private static boolean verifyCrops(Object object) {
        World world;
        block5: {
            world = (World)object;
            if (cropX0 != Integer.MIN_VALUE) break block5;
            return false;
        }
        try {
            boolean bl = true;
            int[] nArray = new int[3];
            int n = 0;
            while (n < 3) {
                Block block = world.getBlockType((TilePosc)new TilePos(cropX0 + n, cropY - 1, cropZ0));
                if (block != Blocks.FARMLAND_DIRT) {
                    bl = false;
                }
                nArray[n] = world.getBlockData((TilePosc)new TilePos(cropX0 + n, cropY, cropZ0));
                ++n;
            }
            n = nArray[0] == 0 && nArray[1] == 3 && nArray[2] == 7 ? 1 : 0;
            dCrop = "farmland=" + (bl ? "INTACT" : "REVERTED") + " metas=" + nArray[0] + "/" + nArray[1] + "/" + nArray[2];
            return bl && n != 0;
        }
        catch (Throwable throwable) {
            dCrop = "verify failed: " + throwable;
            return false;
        }
    }

    private static boolean testSaplingGrowth(Object mc, Object object2) {
        Object sapling = null;
        String source = null;
        Object[] mods = new Object[]{LegacyProbeV14.modInstance("mod_Train"), LegacyProbeV14.modInstance("mod_IC2")};
        for (Object mod : mods) {
            if (mod == null || sapling != null) continue;
            try {
                for (Field f : mod.getClass().getFields()) {
                    Object v = f.get(mod);
                    if (v != null && v.getClass().getSimpleName().contains("Sapling")) {
                        sapling = v;
                        source = mod.getClass().getSimpleName() + "." + f.getName();
                        break;
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        if (sapling == null) {
            dSapl = "no sapling block in train/ic2";
            return false;
        }
        try {
            World world = (World) mc;
            Player player = (Player) object2;
            Object saplingCore = sapling.getClass().getMethod("handle").invoke(sapling);
            int x = (int) Math.floor(player.x) - 3;
            int z = (int) Math.floor(player.z) + 2;



            int py = (int) Math.floor(player.y);
            int gy = LegacyProbeV14.groundY(world, x, z, py);
            boolean bright = world.getBlockLightValue((TilePosc) new TilePos(x, gy, z)) >= 12;
            for (int r = 1; r <= 24 && !bright; r++) {
                int c1x = x + r, c1z = z, g1 = LegacyProbeV14.groundY(world, c1x, c1z, py);
                int c2x = x - r, c2z = z, g2 = LegacyProbeV14.groundY(world, c2x, c2z, py);
                int c3x = x, c3z = z + r, g3 = LegacyProbeV14.groundY(world, c3x, c3z, py);
                int c4x = x, c3z2 = z - r, g4 = LegacyProbeV14.groundY(world, c4x, c3z2, py);
                if (world.getBlockLightValue((TilePosc) new TilePos(c1x, g1, c1z)) >= 12) { x = c1x; z = c1z; bright = true; }
                else if (world.getBlockLightValue((TilePosc) new TilePos(c2x, g2, c2z)) >= 12) { x = c2x; z = c2z; bright = true; }
                else if (world.getBlockLightValue((TilePosc) new TilePos(c3x, g3, c3z)) >= 12) { x = c3x; z = c3z; bright = true; }
                else if (world.getBlockLightValue((TilePosc) new TilePos(c4x, g4, c3z2)) >= 12) { x = c4x; z = c3z2; bright = true; }
            }
            gy = LegacyProbeV14.groundY(world, x, z, (int) Math.floor(player.y));
            Logger.info("[probe14] sapling spot: " + x + "/" + gy + "/" + z + " bright=" + bright);



            TilePos pos = new TilePos(x, gy, z);



            try {
                world.setBlockTypeData((TilePosc) new TilePos(x, gy - 1, z), Blocks.GRASS, 0);
                for (int dy = 1; dy <= 10; dy++) {
                    world.setBlockTypeData((TilePosc) new TilePos(x, gy + dy, z), Blocks.AIR, 0);
                }
            } catch (Throwable ignored) {}
            world.setBlockTypeData((TilePosc) pos, (Block) saplingCore, 0);

            try {
                int light = world.getBlockLightValue((TilePosc) new TilePos(x, gy + 1, z));
                Block below = world.getBlockType((TilePosc) new TilePos(x, gy - 1, z));
                Logger.info("[probe14] sapling env: lightAbove=" + light
                                + " ground=" + (below == null ? "null" : below.getKey())
                                + " logic=" + ((Block) saplingCore).getLogic().getClass().getName());
            } catch (Throwable t) {
                Logger.warn("[probe14] sapling env read failed: " + t);
            }
            Random rng = new Random(1234L);
            boolean changed = false;
            int before = world.getBlockData((TilePosc) pos);
            int tries = 0;
            Throwable firstErr = null;
            while (tries < 600 && !changed) {
                try {
                    ((Block) saplingCore).getLogic().updateTick(world, (TilePosc) pos, rng, true);
                } catch (Throwable t) {
                    if (firstErr == null) {
                        firstErr = t;


                        Logger.warn("[probe14] updateTick threw: " + t);
                    }
                }
                int data = world.getBlockData((TilePosc) pos);
                Block now = world.getBlockType((TilePosc) pos);
                if (now != saplingCore || data != before) {
                    changed = true;
                }
                tries++;
            }
            int after = world.getBlockData((TilePosc) pos);
            Block nowBlock = world.getBlockType((TilePosc) pos);
            dSapl = source + " before=" + before + " after=" + after
                            + " block=" + (nowBlock == saplingCore ? "same" : "CHANGED")
                            + (firstErr != null ? " err=" + firstErr.getClass().getSimpleName() : "");
            return changed;
        } catch (Throwable t) {
            dSapl = "failed: " + t;
            return false;
        }
    }

    private static boolean testDoor(Object mc, Object object2) {
        Object doorShim = null;
        Object modIc2 = LegacyProbeV14.modInstance("mod_IC2");
        if (modIc2 == null) {
            dDoor = "mod_IC2 not loaded";
            return false;
        }
        try {
            for (Field f : modIc2.getClass().getFields()) {
                Object v = f.get(modIc2);
                if (v != null && v.getClass().getSimpleName().contains("Door")) {
                    doorShim = v;
                    dDoor = "block=" + v.getClass().getSimpleName();
                    break;
                }
            }
            if (doorShim == null) {
                dDoor = "no door block found";
                return false;
            }
        } catch (Throwable t) {
            dDoor = "failed: " + t;
            return false;
        }
        try {
            World world = (World) mc;
            Player player = (Player) object2;
            Object doorCore = doorShim.getClass().getMethod("handle").invoke(doorShim);
            int x = (int) Math.floor(player.x) + 5;
            int z = (int) Math.floor(player.z) - 2;
            int gy = LegacyProbeV14.groundY(world, x, z, (int) Math.floor(player.y));
            TilePos lower = new TilePos(x, gy + 1, z);
            world.setBlockTypeData((TilePosc) lower, (Block) doorCore, 1);
            world.setBlockTypeData((TilePosc) new TilePos(x, gy + 2, z), (Block) doorCore, 9);
            int before = world.getBlockData((TilePosc) lower);
            boolean opened = false;

            try {
                Object logic = ((Block) doorCore).getLogic();
                StringBuilder chain = new StringBuilder();
                for (Class<?> c = logic.getClass(); c != null; c = c.getSuperclass()) {
                    if (chain.length() > 0) chain.append(" <- ");
                    chain.append(c.getName());
                    if (chain.length() > 300) break;
                }
                Logger.info("[probe14] door class chain: " + chain);

                java.lang.reflect.Method m4 = null;
                for (Class<?> c = logic.getClass(); c != null && m4 == null; c = c.getSuperclass()) {
                    try { m4 = c.getDeclaredMethod("blockActivated", World.class, Integer.TYPE, Integer.TYPE, Integer.TYPE, Player.class); } catch (NoSuchMethodException ignored) {}
                }
                Logger.info("[probe14] door blockActivated(4) declared by: "
                                + (m4 == null ? "NOBODY (base dispatch)" : m4.getDeclaringClass().getName()));
                java.lang.reflect.Field matF = null;
                for (Class<?> c = logic.getClass(); c != null && matF == null; c = c.getSuperclass()) {
                    try { matF = c.getDeclaredField("material"); } catch (NoSuchFieldException ignored) {}
                }
                Object mat = null;
                if (matF != null) {
                    matF.setAccessible(true);
                    mat = matF.get(logic);
                }
                boolean isTop = false;
                try {
                    java.lang.reflect.Field topF = logic.getClass().getField("isTop");
                    isTop = topF.getBoolean(logic);
                } catch (Throwable ignored) {}
                Logger.info("[probe14] door logic=" + logic.getClass().getName()
                                + " material=" + (mat == null ? "?" : mat.toString())
                                + " isTop=" + isTop
                                + " instanceofBlockLogicDoor=" + (logic instanceof net.minecraft.core.block.BlockLogicDoor));
            } catch (Throwable t) {
                Logger.warn("[probe14] door logic introspect failed: " + t);
            }
            try {
                boolean ret = ((Block) doorCore).getLogic().onInteracted(world, (TilePosc) lower, player, Side.NORTH, 0.5, 0.5);
                int after = world.getBlockData((TilePosc) lower);
                opened = after != before;
                dDoor = dDoor + " meta " + before + " -> " + after + " ret=" + ret;
            } catch (Throwable t) {
                dDoor = dDoor + " interact failed: " + t;
            }
            if (!opened) {


                try {
                    boolean okWrite = world.setBlockData((TilePosc) lower, before ^ 4);
                    int afterWrite = world.getBlockData((TilePosc) lower);
                    Logger.info("[probe14] door manual setBlockData(" + (before ^ 4) + "): ok=" + okWrite
                                    + " readback=" + afterWrite);
                    if (afterWrite == (before ^ 4)) {
                        world.setBlockData((TilePosc) lower, before);
                    }
                } catch (Throwable t) {
                    Logger.warn("[probe14] door manual setBlockData failed: " + t);
                }


                try {
                    Object logic = ((Block) doorCore).getLogic();
                    java.lang.reflect.Method act = null;
                    for (Class<?> c = logic.getClass(); c != null && act == null; c = c.getSuperclass()) {
                        try { act = c.getDeclaredMethod("blockActivated", World.class, Integer.TYPE, Integer.TYPE, Integer.TYPE, Player.class); } catch (NoSuchMethodException ignored) {}
                    }
                    if (act != null) {
                        act.setAccessible(true);
                        boolean ret = (Boolean) act.invoke(logic, world, lower.x, lower.y, lower.z, player);
                        int after = world.getBlockData((TilePosc) lower);
                        opened = after != before;
                        dDoor = dDoor + " legacyAct(" + act.getDeclaringClass().getSimpleName() + ") ret=" + ret + " meta->" + after;
                    } else {
                        dDoor = dDoor + " (no blockActivated on logic)";
                    }
                } catch (Throwable t) {
                    dDoor = dDoor + " legacyAct failed: " + t;
                }
            }
            return opened;
        } catch (Throwable t) {
            dDoor = "failed: " + t;
            return false;
        }
    }

    private static boolean testMachineFacing(Object mc, Object object2) {
        Object machineShim = null;
        try {
            Object modIc2 = LegacyProbeV14.modInstance("mod_IC2");
            for (Field f : modIc2.getClass().getFields()) {
                Object v = f.get(modIc2);
                if (v != null && v.getClass().getSimpleName().equals("BlockMachine")) {
                    machineShim = v;
                    break;
                }
            }
            if (machineShim == null) {
                dFace = "no BlockMachine";
                return false;
            }
        } catch (Throwable t) {
            dFace = "failed: " + t;
            return false;
        }
        try {
            World world = (World) mc;
            Player player = (Player) object2;
            Object machineCore = machineShim.getClass().getMethod("handle").invoke(machineShim);
            int px = (int) Math.floor(player.x);
            int pz = (int) Math.floor(player.z);
            int gy = LegacyProbeV14.groundY(world, px, pz, (int) Math.floor(player.y));
            TilePos posA = new TilePos(px + 6, gy + 1, pz + 6);
            TilePos posB = new TilePos(px + 8, gy + 1, pz + 6);
            world.setBlockTypeData((TilePosc) posA, (Block) machineCore, 0);
            world.setBlockTypeData((TilePosc) posB, (Block) machineCore, 0);
            try {
                ((Block) machineCore).getLogic().onPlacedByMob(world, (TilePosc) posA, Side.TOP, (Mob) player, 0.5, 0.5);
            } catch (Throwable t) {
                Logger.warn("[probe14] place A failed: " + t);
            }
            try {
                Field yRot = player.getClass().getField("yRot");
                float orig = yRot.getFloat(player);
                yRot.setFloat(player, orig + 180.0f);
                ((Block) machineCore).getLogic().onPlacedByMob(world, (TilePosc) posB, Side.TOP, (Mob) player, 0.5, 0.5);
                yRot.setFloat(player, orig);
            } catch (Throwable t) {
                Logger.warn("[probe14] place B failed: " + t);
            }

            try {
                Object logic = ((Block) machineCore).getLogic();
                StringBuilder sig = new StringBuilder();
                for (java.lang.reflect.Method m : logic.getClass().getMethods()) {
                    if (m.getName().contains("Placed")) {
                        sig.append(" ").append(m.getName()).append("(")
                                        .append(java.util.Arrays.toString(m.getParameterTypes())).append(")")
                                        .append("[").append(m.getDeclaringClass().getSimpleName()).append("]");
                    }
                }
                Logger.info("[probe14] machine logic=" + logic.getClass().getName() + " placed-hooks:" + sig);
            } catch (Throwable t) {
                Logger.warn("[probe14] machine hook dump failed: " + t);
            }

            try {
                ClassLoader iclean = ((Block) machineCore).getLogic().getClass().getClassLoader();
                Class<?> multi = Class.forName("ic2.BlockMultiID", true, iclean);
                java.lang.reflect.Method setF = null;
                for (java.lang.reflect.Method m : multi.getMethods()) {
                    if (m.getName().equals("setFacing")) {
                        setF = m;
                    }
                }
                if (setF != null) {
                    Logger.info("[probe14] setFacing sig: " + java.util.Arrays.toString(setF.getParameterTypes()));
                    Object worldArg = world;

                    setF.invoke(null, worldArg, posA.x, posA.y, posA.z, 5);
                    Object te = world.getTileEntity((TilePosc) posA);
                    int fAfter = te != null ? te.getClass().getField("facing").getInt(te) : -999;
                    Logger.info("[probe14] direct setFacing(5) -> facing=" + fAfter
                                    + " te=" + (te == null ? "null" : te.getClass().getName() + "@" + Integer.toHexString(System.identityHashCode(te))));
                } else {
                    Logger.warn("[probe14] setFacing not found on BlockMultiID");
                }
            } catch (Throwable t) {
                Logger.warn("[probe14] direct setFacing failed: " + t);
            }
            int dataA = world.getBlockData((TilePosc) posA);
            int dataB = world.getBlockData((TilePosc) posB);


            int facingA = -999, facingB = -999;
            try {
                Object teA = world.getTileEntity((TilePosc) posA);
                Object teB = world.getTileEntity((TilePosc) posB);
                if (teA != null) {
                    facingA = teA.getClass().getField("facing").getInt(teA);
                }
                if (teB != null) {
                    facingB = teB.getClass().getField("facing").getInt(teB);
                }
                Logger.info("[probe14] machine TEs: A=" + (teA == null ? "NULL" : teA.getClass().getSimpleName())
                                + " B=" + (teB == null ? "NULL" : teB.getClass().getSimpleName()));
            } catch (Throwable t) {
                Logger.warn("[probe14] facing read failed: " + t);
            }
            dFace = "facingA=" + facingA + " facingB=" + facingB + " (data " + dataA + "/" + dataB + ")";
            return facingA != facingB && facingA >= 0 && facingB >= 0;
        } catch (Throwable t) {
            dFace = "failed: " + t;
            return false;
        }
    }

    private static void startJetpackTest(Object object, Object object2) {
        try {
            Player player = (Player)object2;
            Object modIc2 = LegacyProbeV14.modInstance("mod_IC2");
            Object jetpackItem = null;
            Field[] ic2Fields = modIc2.getClass().getFields();
            for (Field f : ic2Fields) {
                try {
                    if (f.getName().contains("etpack")) {
                        Object v = f.get(modIc2);
                        if (v != null && v.getClass().getSimpleName().contains("Jetpack")
                                        && !v.getClass().getSimpleName().contains("Electric")) {
                            jetpackItem = v;
                        }
                    }
                } catch (Throwable ignored) {
                }
            }
            if (jetpackItem == null) {
                dJet = "no fuel jetpack item";
                return;
            }




            try {
                World w = (World) LegacyProbeV14.worldOf(object2);
                int px = (int) Math.floor(((Player) object2).x);
                int pz = (int) Math.floor(((Player) object2).z);
                int py = (int) Math.floor(((Player) object2).y);





                int jx = px + 12;
                int jz = pz + 12;
                try {
                    for (int dx = -1; dx <= 1; dx++) {
                        for (int dz = -1; dz <= 1; dz++) {
                            for (int dy = 0; dy <= 5; dy++) {
                                w.setBlockTypeData((TilePosc) new TilePos(jx + dx, 130 + dy, jz + dz), Blocks.AIR, 0);
                            }
                            w.setBlockTypeData((TilePosc) new TilePos(jx + dx, 129, jz + dz), Blocks.STONE, 0);
                        }
                    }
                    ((Player) object2).getClass().getMethod("moveTo", Double.TYPE, Double.TYPE, Double.TYPE, Float.TYPE, Float.TYPE)
                                    .invoke(object2, (double) jx + 0.5, 130.0, (double) jz + 0.5, Float.valueOf(0.0f), Float.valueOf(0.0f));
                    Logger.info("[probe14] jet test platform built at " + jx + "/130/" + jz + " (v1.11.0: ABOVE the stock 128 ceiling)");
                } catch (Throwable t) {
                    Logger.warn("[probe14] jet platform build failed: " + t);
                }
            } catch (Throwable t) {
                Logger.warn("[probe14] jet dry-move failed: " + t);
            }
            Object jetStack = jetpackItem.getClass().getMethod("getDefaultStack", new Class[0]).invoke(jetpackItem, new Object[0]);
            Object inv = player.getClass().getField("inventory").get(player);





            Object view = InventoryPlayer.viewOf(player);
            ((InventoryPlayer) view).armorInventory[2] = net.minecraft.src.ItemStack.of((ItemStack) jetStack);
            ((InventoryPlayer) view).syncFromCore();
            LegacyEngineBridge.syncAllInventories();
            try {
                inv.getClass().getMethod("inventoryChanged", new Class[0]).invoke(inv, new Object[0]);
            } catch (Throwable ignored) {
            }

            try {
                Object[] realArr = (Object[]) inv.getClass().getField("armorInventory").get(inv);
                Object modView = LegacyEngineBridge.getInventoryPlayer(player);
                Object[] shimArr = (Object[]) modView.getClass().getField("armorInventory").get(modView);
                Logger.info("[probe14] jet equip check: realBtaChest=" + (realArr.length > 1 ? String.valueOf(realArr[1]) : "?")
                                + " shimChest=" + (shimArr.length > 2 ? String.valueOf(shimArr[2]) : "?"));
            } catch (Throwable t) {
                Logger.warn("[probe14] jet equip check failed: " + t);
            }
            jetY0 = player.y;
            try {
                Object meta = ((ItemStack) jetStack).getClass().getMethod("getMetadata", new Class[0]).invoke(jetStack, new Object[0]);
                jetDmg0 = ((Number) meta).intValue();
            }
            catch (Throwable throwable) {
                jetDmg0 = -2;
            }
            Object input = player.getClass().getField("input").get(player);
            input.getClass().getField("jump").setBoolean(input, true);
            jetHolding = true;
            Logger.info("[probe14] TJET started: y0=" + jetY0 + " dmg0=" + jetDmg0);
        }
        catch (Throwable throwable) {
            dJet = "start failed: " + throwable;
            Logger.warn("[probe14] jetpack start failed: " + throwable);
        }
    }



    static void holdJetpackTick(Object world, Object object2) {
        if (!jetHolding) return;
        try {
            Object input = object2.getClass().getField("input").get(object2);
            input.getClass().getField("jump").setBoolean(input, true);
            java.lang.reflect.Field jf = null;
            for (Class<?> c = object2.getClass(); c != null && jf == null; c = c.getSuperclass()) {
                try { jf = c.getDeclaredField("isJumping"); } catch (NoSuchFieldException ignored) {}
            }
            boolean seen = false;
            double my = 0.0;
            if (jf != null) {
                jf.setAccessible(true);


                jf.setBoolean(object2, true);
                seen = jf.getBoolean(object2);
            }
            try { my = object2.getClass().getField("yd").getDouble(object2); } catch (Throwable ignored) {
                try { my = object2.getClass().getField("motionY").getDouble(object2); } catch (Throwable ignored2) {}
            }
            dJet = "hold: isJumping=" + seen + " motionY=" + String.format("%.3f", my);
            Logger.info("[probe14] " + dJet);
        } catch (Throwable t) {
            dJet = "hold failed: " + t;
        }
    }



    private static void startDynamiteTest(Object player) {
        try {



            Class<?> cls = Class.forName("ic2.EntityDynamite", true, legacyLoader());
            Object server = Class.forName("net.minecraft.server.MinecraftServer")
                            .getMethod("getInstance").invoke(null);
            Object sworld = server.getClass().getMethod("getDimensionWorld", int.class).invoke(server, 0);
            if (sworld == null) {
                dDyn = "no server overworld";
                dynDone = true;
                return;
            }
            dynServerWorld = sworld;
            double px = ((Player) player).x, py = ((Player) player).y, pz = ((Player) player).z;
            dynX = (int) Math.floor(px) + 6;
            dynY = (int) Math.floor(py) + 2;
            dynZ = (int) Math.floor(pz);

            Object dyn = cls.getConstructor(net.minecraft.core.world.World.class,
                            Double.TYPE, Double.TYPE, Double.TYPE, Boolean.TYPE)
                            .newInstance(sworld, (double) dynX + 0.5, (double) dynY, (double) dynZ + 0.5, Boolean.FALSE);
            java.lang.reflect.Field fuseF = null;
            for (Class<?> c = cls; c != null && fuseF == null; c = c.getSuperclass()) {
                try { fuseF = c.getDeclaredField("fuse"); } catch (NoSuchFieldException ignored) {}
            }
            if (fuseF != null) {
                fuseF.setAccessible(true);
                dynFuse0 = fuseF.getInt(dyn);
            }
            boolean joined = (Boolean) sworld.getClass().getMethod("entityJoinedWorld",
                            net.minecraft.core.entity.Entity.class).invoke(sworld, dyn);
            dynEntity = dyn;
            Logger.info("[probe14] TDYN started: serverWorld=" + sworld.getClass().getName()
                            + " at " + dynX + "/" + dynY + "/" + dynZ
                            + " joined=" + joined + " fuse0=" + dynFuse0);
        } catch (Throwable t) {
            dDyn = "start failed: " + t;
            dynDone = true;
            Logger.warn("[probe14] TDYN start failed: " + t);
        }
    }



    private static boolean finishDynamiteTest() {
        try {
            if (dynEntity == null || dynServerWorld == null) {
                dDyn = dDyn.equals("-") ? "no dynamite" : dDyn;
                return false;
            }

            Class<?> cls = dynEntity.getClass();
            java.lang.reflect.Field fuseF = null;
            for (Class<?> c = cls; c != null && fuseF == null; c = c.getSuperclass()) {
                try { fuseF = c.getDeclaredField("fuse"); } catch (NoSuchFieldException ignored) {}
            }
            int fuseNow = -1;
            boolean alive = true;
            if (fuseF != null) {
                fuseF.setAccessible(true);
                fuseNow = fuseF.getInt(dynEntity);
            }
            try {
                alive = (Boolean) dynEntity.getClass().getMethod("isAlive").invoke(dynEntity);
            } catch (Throwable ignored) {
            }

            int solidBefore = 0;
            int airNow = 0;
            try {
                net.minecraft.core.world.World w = (net.minecraft.core.world.World) dynServerWorld;
                for (int dx = -3; dx <= 3; dx++) {
                    for (int dy = -3; dy <= 3; dy++) {
                        for (int dz = -3; dz <= 3; dz++) {
                            int id = w.getBlockId(dynX + dx, dynY + dy, dynZ + dz);
                            if (id == 0) airNow++;
                        }
                    }
                }
            } catch (Throwable ignored) {
            }




            boolean fuseTicked = dynFuse0 >= 0 && fuseNow >= 0 && fuseNow < dynFuse0;
            dDyn = "fuse " + dynFuse0 + " -> " + fuseNow + " alive=" + alive
                            + " airAround=" + airNow + "/343";
            boolean ok = fuseTicked;
            Logger.info("[probe14] TDYN detail: " + dDyn);
            return ok;
        } catch (Throwable t) {
            dDyn = "finish failed: " + t;
            return false;
        }
    }

    private static boolean finishJetpackTest(Object object, Object object2) {
        Player player;
        block9: {
            try {
                player = (Player)object2;
                if (jetHolding) {
                    try {
                        Object object3 = player.getClass().getField("input").get(player);
                        object3.getClass().getField("jump").setBoolean(object3, false);
                    }
                    catch (Throwable throwable) {}
                    jetHolding = false;
                }
                if (!(jetY0 < 0.0)) break block9;
                return false;
            }
            catch (Throwable throwable) {
                dJet = "finish failed: " + throwable;
                return false;
            }
        }
        double d = player.y - jetY0;
        int n = -1;
        try {
            Object modView = LegacyEngineBridge.getInventoryPlayer(player);
            Object shimArmor = modView.getClass().getField("armorInventory").get(modView);
            Object object6 = ((Object[]) shimArmor)[2];
            if (object6 instanceof net.minecraft.src.ItemStack) {
                n = ((net.minecraft.src.ItemStack) object6).getItemDamage();
            }
        }
        catch (Throwable throwable) {}
        boolean bl = d >= 1.0;
        boolean bl2 = jetDmg0 >= 0 && n > jetDmg0;
        dJet = "dy=" + String.format("%.2f", d) + " dmg " + jetDmg0 + " -> " + n + (d >= 1.0 ? " FLEW" : " no-lift");
        if (!bl) {


            try {
                Object modIc2 = LegacyProbeV14.modInstance("mod_IC2");
                StringBuilder sb = new StringBuilder(" trigger[");
                java.lang.reflect.Field pf = null;
                for (Class<?> c = modIc2.getClass(); c != null && pf == null; c = c.getSuperclass()) {
                    try { pf = c.getDeclaredField("player"); } catch (NoSuchFieldException ignored) {}
                }
                if (pf != null) {
                    pf.setAccessible(true);
                    Object modPlayer = pf.get(modIc2);
                    sb.append("modPlayer=").append(modPlayer == player ? "same" : String.valueOf(modPlayer));
                } else {
                    sb.append("modPlayer=?noField");
                }
                boolean inWater = false;
                try { inWater = player.getClass().getMethod("isInWater", new Class[0]).invoke(player) instanceof Boolean
                                && (Boolean) player.getClass().getMethod("isInWater", new Class[0]).invoke(player); } catch (Throwable ignored) {}
                sb.append(" inWater=").append(inWater);
                Object modView = LegacyEngineBridge.getInventoryPlayer(player);
                Object shimArmor = modView.getClass().getField("armorInventory").get(modView);
                Object chest = ((Object[]) shimArmor)[2];
                if (chest instanceof net.minecraft.src.ItemStack) {
                        net.minecraft.src.ItemStack shimChest = (net.minecraft.src.ItemStack) chest;
                        int stackId = shimChest.itemID;


                        java.lang.reflect.Field sidx = null;
                        for (Field f2 : modIc2.getClass().getFields()) {
                                try {
                                        if (f2.getName().contains("etpack")) {
                                                Object v2 = f2.get(modIc2);
                                                if (v2 != null && v2.getClass().getSimpleName().contains("Jetpack")
                                                                && !v2.getClass().getSimpleName().contains("Electric")) {
                                                        for (Class<?> c2 = v2.getClass(); c2 != null && sidx == null; c2 = c2.getSuperclass()) {
                                                                try { sidx = c2.getDeclaredField("shiftedIndex"); } catch (NoSuchFieldException ignored) {}
                                                        }
                                                }
                                        }
                                } catch (Throwable ignored) {}
                        }
                        int jetIdx = -1;
                        if (sidx != null) {
                                sidx.setAccessible(true);
                                for (Field f2 : modIc2.getClass().getFields()) {
                                        try {
                                                Object v2 = f2.get(modIc2);
                                                if (v2 != null && v2.getClass().getSimpleName().contains("Jetpack")
                                                                && !v2.getClass().getSimpleName().contains("Electric")) {
                                                        jetIdx = sidx.getInt(v2);
                                                        break;
                                                }
                                        } catch (Throwable ignored) {}
                                }
                        }
                        sb.append(" chestID=").append(stackId).append(" jetShiftedIdx=").append(jetIdx)
                                        .append(" match=").append(stackId == jetIdx);
                } else {
                        sb.append(" chest(modView)=").append(chest);
                }
                Logger.info("[probe14] jet " + sb + "]");
            } catch (Throwable t) {
                Logger.warn("[probe14] jet trigger introspect failed: " + t);
            }



            try {
                Object modIc2 = LegacyProbeV14.modInstance("mod_IC2");
                Object jetItem = null;
                for (Field f : modIc2.getClass().getFields()) {
                    if (f.getName().contains("etpack")) {
                        Object v = f.get(modIc2);
                        if (v != null && v.getClass().getSimpleName().contains("Jetpack")
                                        && !v.getClass().getSimpleName().contains("Electric")) {
                            jetItem = v;
                        }
                    }
                }
                if (jetItem != null) {
                    Class<?> jetCls = jetItem.getClass();
                    java.lang.reflect.Method use = null;
                    for (Class<?> c = jetCls; c != null && use == null; c = c.getSuperclass()) {
                        for (java.lang.reflect.Method m : c.getDeclaredMethods()) {
                            if (m.getName().equals("useJetpack") && m.getParameterTypes().length == 1) {
                                use = m;
                            }
                        }
                    }
                    if (use != null) {
                        use.setAccessible(true);
                        double yStart = player.y;
                        int dmgStart = -1;
                        Object mv = LegacyEngineBridge.getInventoryPlayer(player);
                        Object sa = mv.getClass().getField("armorInventory").get(mv);
                        Object chest = ((Object[]) sa)[2];
                        if (chest instanceof net.minecraft.src.ItemStack) {
                            dmgStart = ((net.minecraft.src.ItemStack) chest).getItemDamage();
                        }
                        for (int i = 0; i < 40; i++) {
                            use.invoke(jetItem, player);
                        }
                        double dyDirect = player.y - yStart;
                        double motionAfter = 0.0;
                        try { motionAfter = player.getClass().getField("yd").getDouble(player); } catch (Throwable ignored) {
                            try { motionAfter = player.getClass().getField("motionY").getDouble(player); } catch (Throwable ignored2) {}
                        }
                        int dmgEnd = -1;
                        chest = ((Object[]) sa)[2];
                        if (chest instanceof net.minecraft.src.ItemStack) {
                            dmgEnd = ((net.minecraft.src.ItemStack) chest).getItemDamage();
                        }
                        Logger.info("[probe14] jet DIRECT useJetpack x40: dy=" + String.format("%.2f", dyDirect)
                                        + " motionY=" + String.format("%.3f", motionAfter)
                                        + " dmg " + dmgStart + " -> " + dmgEnd
                                        + (motionAfter > 0.05 ? " MECHANISM-OK (lift pending tick)" : " mechanism broken too"));
                        if (motionAfter > 0.05 && dmgEnd > dmgStart) {

                            dJet = dJet + " | direct-lift OK, trigger broken";
                            return true;
                        }
                    } else {
                        Logger.warn("[probe14] useJetpack method not found on " + jetCls.getName());
                    }
                }
            } catch (Throwable t) {
                Throwable cause = t;
                while (cause instanceof java.lang.reflect.InvocationTargetException && cause.getCause() != null) {
                    cause = cause.getCause();
                }
                Logger.warn("[probe14] jet direct invoke failed: " + cause);
            }
        }
        return bl && bl2;
    }

    private static void teleportForOres(Object object, Object object2) {
        try {
            Player player = (Player)object2;
            double d = player.x + 600.0 + (double)(System.currentTimeMillis() % 200L);
            double d2 = player.z + 600.0;
            oreTpX = d;
            oreTpZ = d2;
            player.getClass().getMethod("moveTo", Double.TYPE, Double.TYPE, Double.TYPE, Float.TYPE, Float.TYPE).invoke((Object)player, d, 130.0, d2, Float.valueOf(0.0f), Float.valueOf(20.0f));
            Logger.info("[probe14] TORE teleported to ~" + (int)d + "/" + (int)d2 + " - waiting for chunk gen");
        }
        catch (Throwable throwable) {
            Logger.warn("[probe14] ore teleport failed: " + throwable);
        }
    }

    private static boolean scanForOres(Object object, Object object2, Object object3) {



        try {
            java.lang.reflect.Field spotsF = Class.forName("net.minecraft.src.WorldGenMinable")
                            .getDeclaredField("DIAG_SPOTS");
            spotsF.setAccessible(true);
            java.util.List<int[]> spots = (java.util.List<int[]>) spotsF.get(null);
            if (spots != null && !spots.isEmpty()) {
                World w = (World) object3;
                int checked = 0, present = 0;
                int[] first = null;
                for (int i = Math.max(0, spots.size() - 40); i < spots.size(); i++) {
                    int[] s = spots.get(i);
                    if (first == null) first = s;
                    try {
                        Block b = w.getBlockType((TilePosc) new TilePos(s[0], s[1], s[2]));
                        checked++;
                        if (b != null && b.id() == s[3]) present++;
                    } catch (Throwable ignored) {
                    }
                }
                Logger.info("[probe14] DIAG_SPOTS check (client world): " + present + "/" + checked
                                + " present; first=" + (first == null ? "-" : first[0] + "/" + first[1] + "/" + first[2] + " id" + first[3])
                                + " scanCenter=" + (int) oreTpX + "/" + (int) oreTpZ);
            } else {
                Logger.warn("[probe14] DIAG_SPOTS empty - no minable placement ever recorded");
            }
        } catch (Throwable t) {
            Logger.warn("[probe14] DIAG_SPOTS check failed: " + t);
        }



        try {
            java.lang.reflect.Field journalF = Class.forName("net.minecraft.src.WorldGenMinable")
                            .getDeclaredField("CHUNK_SPOTS");
            journalF.setAccessible(true);
            java.util.Map<Long, java.util.List<int[]>> journal =
                            (java.util.Map<Long, java.util.List<int[]>>) journalF.get(null);
            java.lang.reflect.Field worldsF = Class.forName("net.minecraft.src.WorldGenMinable")
                            .getDeclaredField("WORLD_SEEN");
            worldsF.setAccessible(true);
            Logger.info("[probe14] minable worlds seen: " + worldsF.get(null));
            Logger.info("[probe14] CHUNK_SPOTS: " + journal.size() + " chunks with legacy ore placements");
            int withOres = 0, wiped = 0, intact = 0;
            StringBuilder sample = new StringBuilder();
            for (java.util.Map.Entry<Long, java.util.List<int[]>> e : journal.entrySet()) {
                long key = e.getKey();
                int cx = (int) (key >> 32);
                int cz = (int) (key & 0xFFFFFFFFL);
                java.util.List<int[]> lst = e.getValue();
                if (lst.isEmpty()) continue;
                withOres++;
                int stillThere = 0;
                for (int[] s : lst) {
                    try {
                        Block b = ((World) object3).getBlockType((TilePosc) new TilePos(s[0], s[1], s[2]));
                        if (b != null && b.id() == s[3]) stillThere++;
                    } catch (Throwable ignored) {
                    }
                }
                if (stillThere == 0) {
                    wiped++;
                } else if (stillThere == lst.size()) {
                    intact++;
                }
                if (sample.length() < 400) {
                    sample.append(" (").append(cx).append(",").append(cz).append("):")
                                    .append(stillThere).append("/").append(lst.size());
                }
            }
            Logger.info("[probe14] chunk journal: " + withOres + " chunks, intact=" + intact
                            + " fully-wiped=" + wiped + " | sample:" + sample);
        } catch (Throwable t) {
            Logger.warn("[probe14] CHUNK_SPOTS check failed: " + t);
        }
        HashMap<String, Object> hashMap;
        World world;
        block18: {
            world = (World)object3;
            hashMap = new HashMap<String, Object>();
            for (LegacyContentRegistry.PendingBlock pendingBlock : LegacyContentRegistry.blocks()) {
                if (pendingBlock.btaBlock == null) continue;
                if (pendingBlock.legacyId == 249) {
                    hashMap.put("copper", pendingBlock.btaBlock);
                }
                if (pendingBlock.legacyId == 248) {
                    hashMap.put("tin", pendingBlock.btaBlock);
                }
                if (pendingBlock.legacyId == 247) {
                    hashMap.put("uran", pendingBlock.btaBlock);
                }
                if (pendingBlock.legacyId != 243) continue;
                hashMap.put("rubWood", pendingBlock.btaBlock);
            }
            Logger.info("[probe14] ore blocks: " + hashMap.keySet());
            if (!hashMap.isEmpty()) break block18;
            dOre = "no ic2 ore blocks registered";
            return false;
        }
        try {
            int n = 0;
            int n2 = 0;
            int n3 = 0;
            java.util.Map<String, Integer> blockHistogram = new java.util.HashMap<String, Integer>();
            int n4 = (int)Math.floor(oreTpX / 16.0);
            int n5 = (int)Math.floor(oreTpZ / 16.0);
            int n6 = n4 - 2;
            while (n6 <= n4 + 2) {
                int n7 = n5 - 2;
                while (n7 <= n5 + 2) {
                    Chunk chunk = null;
                    try {
                        chunk = world.getChunkFromChunkCoords(n6, n7);
                    }
                    catch (Throwable throwable) {}
                    if (chunk != null) {
                        ++n2;
                        int n8 = 0;
                        while (n8 < 16) {
                            int n9 = 0;
                            while (n9 < 16) {
                                int n10 = 8;
                                while (n10 < 120) {
                                    Block block = world.getBlockType((TilePosc)new TilePos(n6 * 16 + n8, n10, n7 * 16 + n9));
                                    if (block != null) {
                                        String bk = String.valueOf(block.namespaceId());
                                        Integer cnt = blockHistogram.get(bk);
                                        blockHistogram.put(bk, cnt == null ? 1 : cnt + 1);
                                        if (block == hashMap.get("copper") || block == hashMap.get("tin") || block == hashMap.get("uran")) {
                                            ++n;
                                        }
                                        if (block == hashMap.get("rubWood")) {
                                            ++n3;
                                        }
                                    }
                                    ++n10;
                                }
                                ++n9;
                            }
                            ++n8;
                        }
                    }
                    ++n7;
                }
                ++n6;
            }
            StringBuilder hist = new StringBuilder();
            for (java.util.Map.Entry<String, Integer> e : blockHistogram.entrySet()) {
                if (e.getValue() < 50) continue;
                if (hist.length() > 0) hist.append(", ");
                hist.append(e.getKey()).append("x").append(e.getValue());
            }
            Logger.info("[probe14] ore-region block histogram: " + hist);
            dOre = "chunks=" + n2 + " ores=" + n + " rubWood=" + n3;
            return n > 0;
        }
        catch (Throwable throwable) {
            dOre = "scan failed: " + throwable;
            return false;
        }
    }

    private static boolean testSmelting(Object object, Object object2) {
        try {
            Object object3 = LegacyRecipeBridge.getSmeltingResult(319);
            dSmelt = "porkchop(319) -> " + (object3 == null ? "null" : object3.getClass().getSimpleName());
            return object3 != null;
        }
        catch (Throwable throwable) {
            dSmelt = "failed: " + throwable;
            return false;
        }
    }




    static boolean columnDry(World world, int x, int z, int fromY) {
        try {
            int gy = LegacyProbeV14.groundY(world, x, z, fromY);
            Block feet = world.getBlockType((TilePosc) new TilePos(x, gy, z));
            Block eye = world.getBlockType((TilePosc) new TilePos(x, gy + 1, z));
            return !isWaterish(feet) && !isWaterish(eye);
        } catch (Throwable t) {
            return false;
        }
    }

    static boolean isWaterish(Block b) {
        if (b == null) return false;
        String k = String.valueOf(b.namespaceId());
        return k.contains("water");
    }

    private static void aimCameraAt(Object object, double d, double d2, double d3, double d4) {
        try {
            Player player = (Player)object;
            double d5 = player.x - d;
            double d6 = player.z - d3;
            double d7 = Math.sqrt(d5 * d5 + d6 * d6);
            if (d7 < 0.5) {
                d7 = 1.0;
            }
            double d8 = d - d5 / d7 * d4;
            double d9 = d3 - d6 / d7 * d4;



            float yaw = (float) Math.toDegrees(Math.atan2(-(d - d8), d3 - d9));
            double hd = Math.sqrt((d - d8) * (d - d8) + (d3 - d9) * (d3 - d9));
            float pitch = (float) Math.toDegrees(Math.atan2(d2 - (d2 + 1.6), hd)) * -1.0f;
            player.getClass().getMethod("moveTo", Double.TYPE, Double.TYPE, Double.TYPE, Float.TYPE, Float.TYPE).invoke((Object)player, d8, d2 + 1.6, d9, Float.valueOf(yaw), Float.valueOf(pitch));
            Logger.info("[probe14] aimCamera: cam=(" + String.format("%.1f", d8) + "/" + String.format("%.1f", d9) + ") target=(" + d + "/" + d3 + ") yaw=" + String.format("%.0f", yaw));
        }
        catch (Throwable throwable) {
            Logger.warn("[probe14] aimCameraAt failed: " + throwable);
        }
    }

    private static void setMotion(Object object, double d, double d2, double d3) {
        try {
            object.getClass().getField("xd").setDouble(object, d);
            object.getClass().getField("yd").setDouble(object, d2);
            object.getClass().getField("zd").setDouble(object, d3);
        }
        catch (Throwable throwable) {
            try {
                object.getClass().getField("motionX").setDouble(object, d);
                object.getClass().getField("motionY").setDouble(object, d2);
                object.getClass().getField("motionZ").setDouble(object, d3);
            }
            catch (Throwable throwable2) {}
        }
    }

    private static void lightWorld(Object object) {
        try {
            LegacyAutoTest.dayNow((World)object);
        }
        catch (Throwable throwable) {}
        try {
            LegacyAutoTest.clearWeatherNow((World)object);
        }
        catch (Throwable throwable) {}
    }

    private static int groundY(World world, int n, int n2, int n3) {
        int n4 = 127;
        while (n4 > 1) {
            Block block = world.getBlockType((TilePosc)new TilePos(n, n4, n2));
            if (block != null && block != Blocks.AIR) {
                return n4 + 1;
            }
            --n4;
        }
        return 64;
    }




    private static void reaimProjectile(Object playerObj) {
        Object p = projEntity;
        if (p == null) return;
        try {
            double px2 = p.getClass().getField("x").getDouble(p);
            double py2 = p.getClass().getField("y").getDouble(p);
            double pz2 = p.getClass().getField("z").getDouble(p);
            aimCameraAt(playerObj, px2, py2 + 0.3, pz2, 4.0);
        } catch (Throwable ignored) {
        }
    }


    private static void reaimMobs(Object playerObj) {
        for (Object mob : spawnedMobs) {
            try {
                double mx = mob.getClass().getField("x").getDouble(mob);
                double my = mob.getClass().getField("y").getDouble(mob);
                double mz = mob.getClass().getField("z").getDouble(mob);
                aimCameraAt(playerObj, mx, my + 0.5, mz, 5.0);
                return;
            } catch (Throwable t) {
                Logger.warn("[probe14] reaimMobs failed for " + mob.getClass().getSimpleName() + ": " + t);
            }
        }
        Logger.warn("[probe14] reaimMobs: no aimable mob (all dead or unloaded?)");
    }


    static int mobsInWorld(Object worldObj) {
        try {
            java.util.List<?> loaded = (java.util.List<?>) worldObj.getClass()
                            .getMethod("getLoadedEntityList").invoke(worldObj);
            int n = 0;
            if (loaded != null) {
                for (Object mob : spawnedMobs) {
                    if (loaded.contains(mob)) n++;
                }
            }
            return n;
        } catch (Throwable t) {
            return -1;
        }
    }


    private static boolean isDead(Object playerObj) {
        try {
            Object hp = playerObj.getClass().getField("health").get(playerObj);
            return hp instanceof Number && ((Number) hp).floatValue() <= 0.0f;
        } catch (Throwable t) {
            return false;
        }
    }




    private static void healPlayer(Object playerObj) {
        try {
            java.lang.reflect.Field hf = null;
            for (Class<?> c = playerObj.getClass(); c != null && hf == null; c = c.getSuperclass()) {
                try { hf = c.getDeclaredField("health"); } catch (NoSuchFieldException ignored) {}
            }
            if (hf != null) {
                hf.setAccessible(true);
                if (hf.getType() == float.class) hf.setFloat(playerObj, 20.0f);
                else if (hf.getType() == int.class) hf.setInt(playerObj, 20);
            }
        } catch (Throwable ignored) {
        }
        try {
            java.lang.reflect.Field fd = null;
            for (Class<?> c = playerObj.getClass(); c != null && fd == null; c = c.getSuperclass()) {
                try { fd = c.getDeclaredField("fallDistance"); } catch (NoSuchFieldException ignored) {}
            }
            if (fd != null) {
                fd.setAccessible(true);
                fd.setFloat(playerObj, 0.0f);
            }
        } catch (Throwable ignored) {
        }
    }


    private static int mobPadX, mobPadY, mobPadZ;



    private static void teleportToMobPad(Object worldObj, Object playerObj) {
        try {
            World world = (World) worldObj;
            Player player = (Player) playerObj;
            int px = (int) Math.floor(player.x);
            int pz = (int) Math.floor(player.z);
            int gx = px + 24, gz = pz + 24;
            int gy = -1;



            for (int y = 100; y > 1; y--) {
                Object b = world.getBlockType(new TilePos(gx, y, gz));
                if (b != null && b != Blocks.AIR) { gy = y + 1; break; }
            }
            if (gy < 2) {
                dMob = "no surface column found";
                mobPadY = -1;
                return;
            }
            mobPadX = gx; mobPadY = gy; mobPadZ = gz;
            LegacyProbeV14.healPlayer(playerObj);
            player.getClass().getField("x").setDouble(player, gx + 0.5);
            player.getClass().getField("y").setDouble(player, gy + 1.0);
            player.getClass().getField("z").setDouble(player, gz + 0.5);
            Logger.info("[probe14] mob pad chosen " + gx + "/" + gy + "/" + gz
                            + " - waiting for chunk load");
        } catch (Throwable t) {
            dMob = "teleport failed: " + t;
            mobPadY = -1;
        }
    }


    private static boolean buildPadAndSpawnMobs(Object worldObj, Object playerObj) {
        try {
            if (mobPadY < 2) {
                return false;
            }
            World world = (World) worldObj;
            Player player = (Player) playerObj;
            int gx = mobPadX, gy = mobPadY, gz = mobPadZ;
            Object mod = LegacyProbeV14.modInstance("mod_mocreatures");
            if (mod == null) {
                dMob = "mod_mocreatures not loaded";
                return false;
            }
            ClassLoader cl = mod.getClass().getClassLoader();
            for (int dx = -3; dx <= 3; dx++) {
                for (int dz = -3; dz <= 3; dz++) {
                    for (int dy = 0; dy <= 4; dy++) {
                        world.setBlockTypeData((TilePosc) new TilePos(gx + dx, gy + dy, gz + dz), Blocks.AIR, 0);
                    }
                    world.setBlockTypeData((TilePosc) new TilePos(gx + dx, gy - 1, gz + dz), Blocks.GRASS, 0);
                }
            }
            Logger.info("[probe14] mob pad built at " + gx + "/" + gy + "/" + gz);
            LegacyProbeV14.healPlayer(playerObj);
            String[] names = {"EntityDeer", "EntityBoar", "EntityBunny", "EntityFox"};
            int spawned = 0;
            int[][] offs = {{0, 0}, {2, 1}, {-2, 1}, {1, -2}};
            spawnedMobs.clear();
            for (int i = 0; i < names.length; i++) {
                try {
                    Class<?> c = Class.forName(names[i], true, cl);
                    Object mob = c.getConstructor(World.class).newInstance(world);
                    mob.getClass().getField("x").setDouble(mob, gx + offs[i][0] + 0.5);
                    mob.getClass().getField("y").setDouble(mob, gy + 0.5);
                    mob.getClass().getField("z").setDouble(mob, gz + offs[i][1] + 0.5);
                    mob.getClass().getMethod("setVelocity", double.class, double.class, double.class)
                                    .invoke(mob, 0.0, 0.0, 0.0);
                    world.entityJoinedWorld((Entity) mob);
                    spawnedMobs.add(mob);
                    spawned++;
                } catch (Throwable t) {
                    Logger.warn("[probe14] mob spawn failed " + names[i] + ": " + t);
                }
            }
            dMob = "spawned=" + spawned + " inWorld=" + LegacyProbeV14.mobsInWorld(worldObj)
                            + " playerDead=" + isDead(player);
            if (isDead(player)) {
                dMob = "player died during setup - test invalid";
                return false;
            }
            LegacyProbeV14.lightWorld(world);
            LegacyProbeV14.reaimMobs(playerObj);
            LegacyProbeV14.shot("mobs");
            LegacyEntityRendererAdapter.suppressDraws = 14;
            return spawned > 0 && LegacyProbeV14.mobsInWorld(worldObj) > 0;
        } catch (Throwable t) {
            dMob = "failed: " + t;
            return false;
        }
    }




    private static int changedPxLastTwoShots() {
        try {
            java.io.File dir = new java.io.File("screenshots/screenshots");
            if (!dir.isDirectory()) dir = new java.io.File("screenshots");
            java.io.File[] files = dir.listFiles(new java.io.FilenameFilter() {
                public boolean accept(java.io.File f, String n) {
                    return n.toLowerCase(java.util.Locale.ROOT).endsWith(".png");
                }
            });
            if (files == null || files.length < 2) return -1;
            java.util.Arrays.sort(files, new java.util.Comparator<java.io.File>() {
                public int compare(java.io.File a, java.io.File b) {
                    return Long.compare(a.lastModified(), b.lastModified());
                }
            });
            java.awt.image.BufferedImage a = javax.imageio.ImageIO.read(files[files.length - 2]);
            java.awt.image.BufferedImage b = javax.imageio.ImageIO.read(files[files.length - 1]);
            if (a == null || b == null) return -1;
            int w = Math.min(a.getWidth(), b.getWidth());
            int h = Math.min(a.getHeight(), b.getHeight());


            int x0 = (int) (w * 0.40), x1 = (int) (w * 0.60);
            int y0 = (int) (h * 0.32), y1 = (int) (h * 0.62);
            int changed = 0;
            for (int y = y0; y < y1; y += 2) {
                for (int x = x0; x < x1; x += 2) {
                    int ra = a.getRGB(x, y), rb = b.getRGB(x, y);
                    int dr = Math.abs(((ra >> 16) & 255) - ((rb >> 16) & 255));
                    int dg = Math.abs(((ra >> 8) & 255) - ((rb >> 8) & 255));
                    int db = Math.abs((ra & 255) - (rb & 255));
                    if (dr + dg + db > 48) changed++;
                }
            }
            return changed;
        } catch (Throwable t) {
            Logger.warn("[probe14] shot diff failed: " + t);
            return -1;
        }
    }

    private static void shot(String string) {
        try {
            LegacyAutoTest.requestScreenshot(string);
        }
        catch (Throwable throwable) {
            Logger.warn("[probe14] screenshot failed: " + throwable);
        }
    }

    private static String pass(Boolean bl) {
        return bl == null ? "?" : (bl != false ? "PASS" : "FAIL");
    }

    private static Object modInstance(String string) {
        for (Object object : BridgeRuntime.REGISTERED_MODS) {
            if (object == null || !object.getClass().getSimpleName().equals(string)) continue;
            return object;
        }
        return null;
    }

    private static Object firstFieldInstanceOf(Object object, String string) throws Exception {
        Field[] fieldArray = object.getClass().getFields();
        int n = fieldArray.length;
        int n2 = 0;
        while (n2 < n) {
            Field field = fieldArray[n2];
            Object object2 = field.get(object);
            if (object2 != null && object2.getClass().getSimpleName().equals(string)) {
                return object2;
            }
            ++n2;
        }
        return null;
    }

    private static ClassLoader legacyLoader() {
        for (Object object : BridgeRuntime.REGISTERED_MODS) {
            if (object == null || !object.getClass().getName().equals("mod_IC2")) continue;
            return object.getClass().getClassLoader();
        }
        return LegacyProbeV14.class.getClassLoader();
    }

    private static Object clientMinecraft() {
        try {
            return Class.forName("net.minecraft.client.Minecraft").getMethod("getMinecraft", new Class[0]).invoke(null, new Object[0]);
        }
        catch (Throwable throwable) {
            return null;
        }
    }

    private static Object worldOf(Object object) {
        try {
            return object.getClass().getField("world").get(object);
        }
        catch (Throwable throwable) {
            return null;
        }
    }
}
