package com.legacybridge;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.core.world.pos.TilePosc;




















public final class LegacyProbeV18 {

    private LegacyProbeV18() {
    }

    public static boolean enabled() {
        return Boolean.getBoolean("legacybridge.probe18");
    }

    private static boolean worldRequested = false;
    private static int phase = 0;
    private static int wait = 0;
    private static String dCull = "?", dWater = "?", dBand = "?";
    private static Boolean tCull, tWater, tBand;


    private static Object ic2Glass;
    private static Object mgGlass;
    private static Object rubLeaves;
    private static Object machine;
    private static Block btaIc2Glass, btaMgGlass, btaRubLeaves, btaMachine;

    private static int baseX, baseY, baseZ;

    public static void tick() {
        if (wait > 0) {
            wait--;
            return;
        }
        Object mc = null;
        Object playerObj = null;
        try {
            mc = Class.forName("net.minecraft.client.Minecraft")
                            .getMethod("getMinecraft").invoke(null);
            playerObj = mc.getClass().getField("thePlayer").get(mc);
        } catch (Throwable t) {
            wait = 40;
            return;
        }
        if (playerObj == null) {
            if (!worldRequested) {
                worldRequested = true;
                try {
                    Object cfg = Class.forName("net.minecraft.core.world.settings.WorldConfiguration")
                                    .getDeclaredConstructor().newInstance();
                    Field f = cfg.getClass().getDeclaredField("worldName");
                    f.setAccessible(true);
                    f.set(cfg, "lb-probe18-" + System.currentTimeMillis());
                    mc.getClass().getMethod("createAndStartWorld",
                                    Class.forName("net.minecraft.core.world.settings.WorldConfiguration"))
                                    .invoke(mc, cfg);
                    Logger.info("[probe18] world creation requested");
                } catch (Throwable t) {
                    Logger.warn("[probe18] world creation failed: " + t);
                }
            }
            wait = 20;
            return;
        }
        World w = null;
        try {
            w = (World) playerObj.getClass().getField("world").get(playerObj);
        } catch (Throwable ignored) {
        }
        if (w == null) {
            wait = 20;
            return;
        }
        try {
            step(mc, playerObj, w);
        } catch (Throwable t) {
            Logger.warn("[probe18] phase " + phase + " failed: " + t);
            wait = 20;
        }
    }

    private static void step(Object mc, Object playerObj, World world) throws Exception {
        Player player = (Player) playerObj;
        switch (phase) {
            case 0: {




                try {
                    Object screen = mc.getClass().getField("currentScreen").get(mc);
                    if (screen != null) {
                        mc.getClass().getMethod("displayScreen",
                                        Class.forName("net.minecraft.client.gui.Screen", false, mc.getClass().getClassLoader()))
                                        .invoke(mc, (Object) null);
                        Logger.info("[probe18] cleared startup screen " + screen.getClass().getSimpleName());
                    }
                } catch (Throwable t) {
                    Logger.warn("[probe18] startup screen clear failed: " + t);
                }
                Logger.info("[probe18] start: п.7 culling/banding battery");
                phase = 1;
                wait = 10;
                break;
            }
            case 1: {

                discoverBlocks();
                dCull = "found: ic2Glass=" + name(ic2Glass) + " mgGlass=" + name(mgGlass)
                                + " rubLeaves=" + name(rubLeaves) + " machine=" + name(machine);
                boolean ok = ic2Glass != null && machine != null;
                Logger.info("[probe18] discovery " + (ok ? "OK" : "PARTIAL") + " " + dCull);
                phase = 2;
                wait = 5;
                break;
            }
            case 2: {

                baseX = (int) Math.floor(player.x) + 6;
                baseZ = (int) Math.floor(player.z) + 6;
                baseY = 72;

                for (int y = 100; y > 50; y--) {
                    int id = world.getBlockId(baseX, y, baseZ);
                    if (id != 0) { baseY = y + 1; break; }
                }

                for (int dx = -2; dx < 26; dx++) {
                    for (int dz = -2; dz < 14; dz++) {
                        for (int dy = -1; dy < 12; dy++) {
                            world.setBlockType(new TilePos(baseX + dx, baseY + dy, baseZ + dz), Blocks.AIR);
                        }
                    }
                }
                for (int dx = -2; dx < 26; dx++) {
                    for (int dz = -2; dz < 14; dz++) {
                        world.setBlockTypeData(new TilePos(baseX + dx, baseY - 1, baseZ + dz), Blocks.STONE, 0);
                    }
                }
                Logger.info("[probe18] platform built at " + baseX + "/" + baseY + "/" + baseZ);
                phase = 3;
                wait = 8;
                break;
            }
            case 3: {





                placeWall(world);
                boolean ok = true;
                StringBuilder sb = new StringBuilder();
                ok &= checkOpaque(world, "ic2Glass", baseX + 4, baseY + 1, baseZ + 1, false, sb);
                ok &= checkOpaque(world, "mgGlass", baseX + 4, baseY + 1, baseZ + 3, false, sb);
                ok &= checkOpaque(world, "rubLeaves", baseX + 4, baseY + 1, baseZ + 5, false, sb);
                ok &= checkOpaque(world, "machine", baseX + 4, baseY + 1, baseZ + 7, true, sb);


                dCull = sb.toString();
                tCull = ok;
                Logger.info("[probe18] TCULL=" + pass(tCull) + " " + dCull);
                phase = 4;
                wait = 8;
                break;
            }
            case 4: {


                for (int dx = 0; dx < 3; dx++) {
                    for (int dz = 0; dz < 3; dz++) {
                        world.setBlockTypeData(new TilePos(baseX + 3 + dx, baseY, baseZ + 9 + dz), Blocks.FLUID_WATER_STILL, 0);
                        world.setBlockTypeData(new TilePos(baseX + 3 + dx, baseY + 1, baseZ + 9 + dz), Blocks.FLUID_WATER_STILL, 0);
                    }
                }
                Logger.info("[probe18] water basin placed behind glass");
                phase = 5;
                wait = 8;
                break;
            }
            case 5: {


                teleport(player, baseX - 4, baseY + 2.5, baseZ + 5.5);
                aimCameraAt(player, baseX + 4.5, baseY + 1.5, baseZ + 9.5);
                phase = 6;
                wait = 10;
                break;
            }
            case 6: {
                snap("cull_water");
                tWater = true;
                dWater = "shot through glass at water+leaves+machine";
                Logger.info("[probe18] TWATER=shot cull_water");
                phase = 7;
                wait = 12;
                break;
            }
            case 7: {

                int wx = baseX + 16;
                for (int dy = 0; dy < 8; dy++) {
                    for (int dz = 0; dz < 16; dz++) {
                        if (btaMachine != null) {
                            world.setBlockTypeData(new TilePos(wx, baseY + dy, baseZ + dz), btaMachine, 0);
                        } else {
                            world.setBlockTypeData(new TilePos(wx, baseY + dy, baseZ + dz), Blocks.STONE, 0);
                        }
                    }
                }
                Logger.info("[probe18] machine wall built at " + wx);
                phase = 8;
                wait = 10;
                break;
            }
            case 8: {

                teleport(player, baseX + 16 - 30, baseY + 4.5, baseZ + 8.5);
                setYawPitch(player, 0F, 0F);
                phase = 9;
                wait = 14;
                break;
            }
            case 9: {
                snap("band_far_a");
                phase = 10;
                wait = 4;
                break;
            }
            case 10: {
                snap("band_far_b");
                tBand = true;
                dBand = "two distant frames shot (z-fight flicker = culling bug; constant stripes = atlas bleed)";
                Logger.info("[probe18] TBAND=shots band_far_a/b");
                phase = 11;
                wait = 8;
                break;
            }
            case 11: {
                Logger.info("[probe18] === п.7 battery summary ===");
                Logger.info("[probe18] TCULL  (engine culling input)   = " + pass(tCull) + "  " + dCull);
                Logger.info("[probe18] TWATER (water behind glass)     = " + pass(tWater) + "  " + dWater);
                Logger.info("[probe18] TBAND  (distant edge banding)   = " + pass(tBand) + "  " + dBand);
                Logger.info("[probe18] п.7 battery done; starting п.8 train UV capture");
                phase = 12;
                wait = 10;
                break;
            }
            case 12: {





                try {
                    Object modT = null;
                    for (Object o : BridgeRuntime.REGISTERED_MODS) {
                        if (o != null && o.getClass().getSimpleName().startsWith("mod_Train")) {
                            modT = o;
                            break;
                        }
                    }
                    if (modT == null) {


                        for (LegacyContentRegistry.PendingBlock p : LegacyContentRegistry.blocks()) {
                            if (p.shimBlock != null && p.shimBlock.getClass().getSimpleName().equals("BlockDistil")) {
                                modT = p.shimBlock;
                                break;
                            }
                        }
                    }
                    ClassLoader loader = modT != null ? modT.getClass().getClassLoader()
                                    : LegacyProbeV18.class.getClassLoader();
                    Class<?> locoCls = Class.forName("EntityMinecartBis", false, loader);

                    int rx = baseX + 10, rz = baseZ + 4;
                    for (int i = 0; i < 6; i++) {
                        world.setBlockTypeData(new TilePos(rx + i, baseY, rz), Blocks.RAIL, 0);
                    }
                    Object loco = locoCls.getConstructor(net.minecraft.core.world.World.class,
                                    double.class, double.class, double.class, int.class)
                                    .newInstance(world, (double) rx + 0.5, (double) baseY, (double) rz + 0.5,
                                                    Integer.valueOf(2));
                    world.entityJoinedWorld((net.minecraft.core.entity.Entity) loco);
                    Logger.info("[probe18] п.8 loco spawned (type=2 ModelLoco) at "
                                    + rx + "/" + baseY + "/" + rz);


                    try {
                        Object levelData = world.getClass().getMethod("getLevelData").invoke(world);
                        long t = ((Number) levelData.getClass().getMethod("getWorldTime").invoke(levelData)).longValue();
                        long day = (t / 24000L) * 24000L;
                        levelData.getClass().getMethod("setWorldTime", long.class)
                                        .invoke(levelData, Long.valueOf(day + 1000L));
                        Logger.info("[probe18] world time -> " + (day + 1000L));
                    } catch (Throwable t) {
                        Logger.warn("[probe18] time set failed: " + t);
                    }



                    try {
                        Object glow = null;
                        for (java.lang.reflect.Field f : Blocks.class.getFields()) {
                            if (f.getName().contains("GLOW")) { glow = f.get(null); break; }
                        }
                        if (glow == null) glow = Blocks.STONE;
                        int[][] spots = { {2, 0, 2}, {-2, 0, 2}, {2, 0, -2}, {-2, 0, -2},
                                        {3, 2, 0}, {-3, 2, 0}, {0, 2, 3}, {0, 2, -3} };
                        for (int[] s : spots) {
                            world.setBlockTypeData(new TilePos(rx + s[0], baseY + s[1], rz + s[2]),
                                            (Block) glow, 0);
                        }
                        Logger.info("[probe18] glow blocks placed around loco");
                    } catch (Throwable t) {
                        Logger.warn("[probe18] glow placement failed: " + t);
                    }

                    teleport(player, rx + 0.5 - 5.5, baseY + 6.5, rz + 0.5 + 7.5);
                    aimCameraAt(player, rx + 0.5, baseY + 1.5, rz + 0.5);
                } catch (Throwable t) {
                    Logger.warn("[probe18] loco spawn failed: " + t);
                }
                phase = 13;
                wait = 20;
                break;
            }
            case 13: {
                snap("train_uv");
                Logger.info("[probe18] TUV=shot train_uv (CustomTexturedQuad data captured by uvtrace)");
                phase = 14;
                wait = 10;
                break;
            }
            case 14: {
                Logger.info("[probe18] DONE");
                phase = 99;
                wait = 40;
                break;
            }
            default:
                wait = 40;
        }
    }



    private static String name(Object shimBlock) {
        return shimBlock == null ? "NONE" : shimBlock.getClass().getSimpleName();
    }

    @SuppressWarnings("unchecked")
    private static void discoverBlocks() {
        try {
            for (LegacyContentRegistry.PendingBlock p : LegacyContentRegistry.blocks()) {
                if (p.shimBlock == null) continue;
                String cn = p.shimBlock.getClass().getSimpleName();
                if ("BlockTexGlass".equals(cn) && ic2Glass == null) {
                    ic2Glass = p.shimBlock;
                    btaIc2Glass = (Block) p.btaBlock;
                } else if (cn.startsWith("BlockBlueGlass") && mgGlass == null) {
                    mgGlass = p.shimBlock;
                    btaMgGlass = (Block) p.btaBlock;
                } else if ("BlockRubLeaves".equals(cn) && rubLeaves == null) {
                    rubLeaves = p.shimBlock;
                    btaRubLeaves = (Block) p.btaBlock;
                } else if ("BlockMachine".equals(cn) && machine == null) {
                    machine = p.shimBlock;
                    btaMachine = (Block) p.btaBlock;
                }
            }
        } catch (Throwable t) {
            Logger.warn("[probe18] discovery failed: " + t);
        }
    }

    private static void placeWall(World world) {

        int wx = baseX + 4;
        for (int dy = 0; dy < 3; dy++) {
            for (int dz = 0; dz <= 10; dz++) {
                Block put = Blocks.STONE;
                int z = baseZ + dz;
                if (dz == 1 && btaIc2Glass != null) put = btaIc2Glass;
                else if (dz == 3 && btaMgGlass != null) put = btaMgGlass;
                else if (dz == 5 && btaRubLeaves != null) put = btaRubLeaves;
                else if (dz == 7 && btaMachine != null) put = btaMachine;
                world.setBlockTypeData(new TilePos(wx, baseY + dy, z), put, 0);


                world.setBlockTypeData(new TilePos(wx + 1, baseY + dy, z), Blocks.STONE, 0);
            }
        }
    }


    private static boolean checkOpaque(World world, String label, int x, int y, int z,
                    boolean expected, StringBuilder sb) {
        try {
            boolean actual = world.isBlockOpaqueCube(new TilePos(x, y, z));
            sb.append(label).append('=').append(actual).append("(want ").append(expected).append(") ");
            return actual == expected;
        } catch (Throwable t) {
            sb.append(label).append("=ERR ").append(t).append(" ");
            return false;
        }
    }

    private static void teleport(Player player, double x, double y, double z) {
        try {
            player.getClass().getField("x").setDouble(player, x);
            player.getClass().getField("y").setDouble(player, y);
            player.getClass().getField("z").setDouble(player, z);
        } catch (Throwable ignored) {
        }
    }

    private static void setYawPitch(Player player, float yaw, float pitch) {
        try {
            player.getClass().getField("yRot").setFloat(player, yaw);
            player.getClass().getField("xRot").setFloat(player, pitch);
        } catch (Throwable ignored) {
        }
    }




    private static void aimCameraAt(Player player, double tx, double ty, double tz) {
        try {
            double px = player.getClass().getField("x").getDouble(player);
            double py = player.getClass().getField("y").getDouble(player) + 1.62;
            double pz = player.getClass().getField("z").getDouble(player);
            double dx = tx - px, dy = ty - py, dz = tz - pz;
            float yaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
            double horiz = Math.sqrt(dx * dx + dz * dz);
            float pitch = (float) (Math.toDegrees(Math.atan2(dy, horiz)));
            setYawPitch(player, yaw, pitch);
        } catch (Throwable ignored) {
        }
    }

    private static void snap(String label) {
        try {
            Class.forName("com.legacybridge.client.LegacyAutoTest")
                            .getMethod("requestScreenshot", String.class)
                            .invoke(null, label);
        } catch (Throwable t) {
            Logger.warn("[probe18] shot failed: " + t);
        }
    }

    private static String pass(Boolean b) {
        return b == null ? "?" : (b.booleanValue() ? "PASS" : "FAIL");
    }
}
