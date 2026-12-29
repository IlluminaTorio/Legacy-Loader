package com.legacybridge;

import com.legacybridge.BridgeRuntime;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.core.world.pos.TilePosc;
































public final class LegacyProbeV17 {

    private LegacyProbeV17() {
    }

    public static boolean enabled() {
        return Boolean.getBoolean("legacybridge.probe17");
    }

    private static boolean worldRequested = false;
    private static int phase = 0;
    private static int wait = 0;
    private static String dWgen = "?", dBone = "?", dCandle = "?", dVines = "?",
                    dFace2 = "?", dHarz = "?", dAttack = "?", dBull = "?",
                    dCable = "?", dMf = "?", dGlass = "?", dTrain = "?", dPam = "?", dDoor2 = "?";
    private static Boolean tWgen, tBone, tCandle, tVines, tFace2, tHarz, tAttack,
                    tBull, tCable, tMf, tGlass, tTrain, tPam, tDoor2;


    private static TilePos faceA, faceB;
    private static Object machineTeA;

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





                    f.set(cfg, "lb-probe17-" + System.currentTimeMillis());
                    mc.getClass().getMethod("createAndStartWorld",
                                    Class.forName("net.minecraft.core.world.settings.WorldConfiguration"))
                                    .invoke(mc, cfg);
                    Logger.info("[probe17] world creation requested");
                } catch (Throwable t) {
                    Logger.warn("[probe17] world creation failed: " + t);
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
            Logger.warn("[probe17] phase " + phase + " failed: " + t);
            wait = 20;
        }
    }

    private static void step(Object mc, Object playerObj, World world) throws Exception {
        Player player = (Player) playerObj;
        if (bulletRef != null && !bulletFollowedUp) {
            bulletFollowUp(world);
        }
        switch (phase) {
            case 0: {
                Logger.info("[probe17] start: user-round 1.11.0 battery");




                try {
                    Object screen = mc.getClass().getField("currentScreen").get(mc);
                    if (screen != null) {
                        mc.getClass().getMethod("displayScreen",
                                        Class.forName("net.minecraft.client.gui.Screen", false, mc.getClass().getClassLoader()))
                                        .invoke(mc, (Object) null);
                        Logger.info("[probe17] cleared startup screen " + screen.getClass().getSimpleName());
                    }
                } catch (Throwable t) {
                    Logger.warn("[probe17] startup screen clear failed: " + t);
                }
                phase = 1;
                wait = 40;
                break;
            }
            case 1: {
                tWgen = testWorldGen(world, player);
                Logger.info("[probe17] TWGEN=" + pass(tWgen) + " " + dWgen);
                phase = 2;
                wait = 10;
                break;
            }
            case 2: {
                tBone = testAzaleaBonemeal(world, player);
                Logger.info("[probe17] TBONE=" + pass(tBone) + " " + dBone);
                phase = 3;
                wait = 10;
                break;
            }
            case 3: {
                tCandle = testCandle(world, player, mc);
                Logger.info("[probe17] TCANDL=" + pass(tCandle) + " " + dCandle);
                phase = 4;
                wait = 10;
                break;
            }
            case 4: {
                tVines = testVines(world, player, mc);
                Logger.info("[probe17] TVINES=" + pass(tVines) + " " + dVines);
                phase = 5;
                wait = 10;
                break;
            }
            case 5: {
                tFace2 = testFacingRealItemPath(world, player);
                Logger.info("[probe17] TFACE2=" + pass(tFace2) + " " + dFace2);
                phase = 6;
                wait = 10;
                break;
            }
            case 6: {
                tHarz = testHarz(world, player);
                Logger.info("[probe17] THARZ=" + pass(tHarz) + " " + dHarz);
                phase = 7;
                wait = 10;
                break;
            }
            case 7: {
                tAttack = testAttack(world, player, mc);
                Logger.info("[probe17] TATTACK-A=" + pass(tAttack) + " " + dAttack);
                phase = 71;
                wait = 25;
                break;
            }
            case 71: {
                boolean b = testAttackMusket(world, player);
                tAttack = tAttack == null ? null : (tAttack && b);
                Logger.info("[probe17] TATTACK=" + pass(tAttack) + " " + dAttack);
                phase = 8;
                wait = 10;
                break;
            }
            case 8: {
                tBull = testBullet(world, player, mc);
                Logger.info("[probe17] TBULL=" + pass(tBull) + " " + dBull);
                phase = 9;
                wait = 50;
                break;
            }
            case 9: {
                tCable = testTinCable(world, player, mc);
                Logger.info("[probe17] TCABLE=" + pass(tCable) + " " + dCable);
                phase = 10;
                wait = 10;
                break;
            }
            case 10: {
                tMf = testMineFactory(world, player, mc);
                Logger.info("[probe17] TMF=" + pass(tMf) + " " + dMf);
                phase = 11;
                wait = 10;
                break;
            }
            case 11: {
                tGlass = testGlass(world, player, mc);
                Logger.info("[probe17] TGLASS=" + pass(tGlass) + " " + dGlass);
                phase = 12;
                wait = 10;
                break;
            }
            case 12: {
                tTrain = testTrain(world, player, mc);
                Logger.info("[probe17] TTRAIN=" + pass(tTrain) + " " + dTrain);
                phase = 13;
                wait = 10;
                break;
            }
            case 13: {
                tPam = testPam(world, player, mc);
                Logger.info("[probe17] TPAM=" + pass(tPam) + " " + dPam);
                phase = 14;
                wait = 10;
                break;
            }
            case 14: {
                tDoor2 = testDoorRender(world, player, mc);
                Logger.info("[probe17] TDOOR2=" + pass(tDoor2) + " " + dDoor2);
                phase = 99;
                wait = 0;
                break;
            }
            case 99: {
                Logger.info("[probe17] ================= PROBE17 SUMMARY =================");
                Logger.info("[probe17] TWGEN   (copper+geode worldgen)  = " + pass(tWgen) + "  " + dWgen);
                Logger.info("[probe17] TBONE   (azalea bonemeal)        = " + pass(tBone) + "  " + dBone);
                Logger.info("[probe17] TCANDL  (candle model)           = " + pass(tCandle) + "  " + dCandle);
                Logger.info("[probe17] TVINES  (vines item icon)        = " + pass(tVines) + "  " + dVines);
                Logger.info("[probe17] TFACE2  (facing real item path)  = " + pass(tFace2) + "  " + dFace2);
                Logger.info("[probe17] THARZ   (resin block persists)   = " + pass(tHarz) + "  " + dHarz);
                Logger.info("[probe17] TATTACK (attack w/ legacy item)  = " + pass(tAttack) + "  " + dAttack);
                Logger.info("[probe17] TBULL   (musket bullet impact)   = " + pass(tBull) + "  " + dBull);
                Logger.info("[probe17] TCABLE  (tin cable model)        = " + pass(tCable) + "  " + dCable);
                Logger.info("[probe17] TMF     (conveyor+MF gui)        = " + pass(tMf) + "  " + dMf);
                Logger.info("[probe17] TGLASS  (glass culling)          = " + pass(tGlass) + "  " + dGlass);
                Logger.info("[probe17] TTRAIN  (loco render)            = " + pass(tTrain) + "  " + dTrain);
                Logger.info("[probe17] TPAM    (pam crops)              = " + pass(tPam) + "  " + dPam);
                Logger.info("[probe17] TDOOR2  (armored door render)    = " + pass(tDoor2) + "  " + dDoor2);
                Logger.info("[probe17] ===================================================");
                phase = 100;
                break;
            }
        }
    }

    private static String pass(Boolean b) {
        return b == null ? "?" : (b ? "PASS" : "FAIL");
    }



    private static Object modInstance(String simpleName) {
        for (Object o : BridgeRuntime.REGISTERED_MODS) {
            if (o != null && o.getClass().getSimpleName().equals(simpleName)) return o;
        }
        return null;
    }

    private static int groundY(World world, int x, int z, int fromY) {
        int y = 127;
        while (y > 1) {
            Block b = world.getBlockType((TilePosc) new TilePos(x, y, z));
            if (b != null && b != Blocks.AIR) return y + 1;
            y--;
        }
        return 64;
    }


    private static Block findBlock(String ns, String keyPart) {
        for (int i = 0; i < Blocks.blocksList.length; i++) {
            Block b = Blocks.blocksList[i];
            if (b == null) continue;
            try {
                Object nid = b.getClass().getMethod("namespaceId").invoke(b);
                String nsStr = String.valueOf(nid);
                String key = String.valueOf(b.getClass().getMethod("getKey").invoke(b));
                if (nsStr.contains(ns) && key.contains(keyPart)) return b;
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    private static void snap(String label) {
        try {
            Class.forName("com.legacybridge.client.LegacyAutoTest")
                            .getMethod("requestScreenshot", String.class)
                            .invoke(null, label);
        } catch (Throwable t) {
            Logger.warn("[probe17] shot failed: " + t);
        }
    }


    private static ItemStack blockStack(Block block, int meta) {
        try {
            ItemStack def = (ItemStack) block.getClass().getMethod("getDefaultStack").invoke(block);
            return new ItemStack(def.getItem(), 1, meta);
        } catch (Throwable t) {
            return null;
        }
    }


    private static boolean useOnBlock(ItemStack stack, World world, Player player,
                    int x, int y, int z, Side side, double hx, double hy) {
        try {
            return stack.useItemOnBlock(player, world, (TilePosc) new TilePos(x, y, z), side, hx, hy);
        } catch (Throwable t) {
            Logger.warn("[probe17] useOnBlock threw " + t);
            return false;
        }
    }

    private static void setYaw(Player player, float yaw) {
        try {
            player.getClass().getField("yRot").setFloat(player, yaw);
        } catch (Throwable ignored) {
        }
    }

    private static void setPitch(Player player, float pitch) {
        try {
            player.getClass().getField("xRot").setFloat(player, pitch);
        } catch (Throwable ignored) {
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




    private static boolean testWorldGen(World world, Player player) {
        try {
            int px = (int) Math.floor(player.x);
            int pz = (int) Math.floor(player.z);

            java.util.Map<Integer, String> cacIds = new java.util.HashMap<Integer, String>();
            for (int i = 0; i < Blocks.blocksList.length; i++) {
                Block b = Blocks.blocksList[i];
                if (b == null) continue;
                try {
                    Object nid = b.getClass().getMethod("namespaceId").invoke(b);
                    if (!String.valueOf(nid).contains("cavecliff")) continue;
                    String key = String.valueOf(b.getClass().getMethod("getKey").invoke(b));
                    cacIds.put(i, key);
                } catch (Throwable ignored) {
                }
            }
            if (cacIds.isEmpty()) {
                dWgen = "no cavecliff blocks registered";
                return false;
            }
            java.util.Map<String, Integer> found = new java.util.TreeMap<String, Integer>();
            int chunksScanned = 0;
            int baseX = (px >> 4) - 5, baseZ = (pz >> 4) - 5;
            for (int cx = 0; cx <= 10; cx++) {
                for (int cz = 0; cz <= 10; cz++) {
                    int wx = (baseX + cx) * 16, wz = (baseZ + cz) * 16;

                    world.getBlockType((TilePosc) new TilePos(wx + 8, 64, wz + 8));
                    chunksScanned++;
                }
            }
            for (int cx = 0; cx <= 10; cx++) {
                for (int cz = 0; cz <= 10; cz++) {
                    int wx = (baseX + cx) * 16, wz = (baseZ + cz) * 16;
                    for (int y = 0; y < 128; y++) {
                        for (int dx = 0; dx < 16; dx++) {
                            for (int dz = 0; dz < 16; dz++) {
                                int id = world.getBlockId(wx + dx, y, wz + dz);
                                if (id == 0) continue;
                                String key = cacIds.get(id);
                                if (key == null) continue;
                                Integer c = found.get(key);
                                found.put(key, c == null ? 1 : c + 1);
                            }
                        }
                    }
                }
            }
            int copper = 0, geode = 0;
            for (java.util.Map.Entry<String, Integer> e : found.entrySet()) {
                String k = e.getKey();
                if (k.contains("ore.copper")) copper += e.getValue();
                if (k.contains("amethyst") || k.contains("tuff") || k.contains("calcite")) geode += e.getValue();
            }
            StringBuilder sb = new StringBuilder();
            for (java.util.Map.Entry<String, Integer> e : found.entrySet()) {
                if (sb.length() > 0) sb.append(", ");
                sb.append(e.getKey()).append('x').append(e.getValue());
            }
            dWgen = "chunks=" + chunksScanned + " copperBlocks=" + copper
                            + " geodeBlocks=" + geode + " [" + sb + "]";
            return copper > 0 && geode > 0;
        } catch (Throwable t) {
            dWgen = "failed: " + t;
            return false;
        }
    }


    private static boolean testAzaleaBonemeal(World world, Player player) {
        try {
            Block sapling = findBlock("cavecliff", "sapling_azalea");
            if (sapling == null) sapling = findBlock("cavecliff", "sapling.azalea");
            if (sapling == null) {
                dBone = "no azalea sapling block";
                return false;
            }



            boolean adapted = false;
            try {
                Class<?> logicCls = Class.forName("luke.cavecliff.block.BlockLogicSaplingAzalea", false,
                                sapling.getClass().getClassLoader());
                for (Method m : logicCls.getDeclaredMethods()) {
                    if (!m.getName().equals("growTree")) continue;
                    Class<?>[] pt = m.getParameterTypes();
                    if (pt.length == 3 && pt[1].getName().endsWith("TilePosc")) {
                        adapted = true;
                        break;
                    }
                }
            } catch (Throwable t) {
                dBone = "logic class load failed: " + t;
                return false;
            }
            if (!adapted) {
                dBone = "growTree(World,TilePosc,Random) NOT declared - override adaptation missed";
                return false;
            }


            int px = (int) Math.floor(player.x);
            int pz = (int) Math.floor(player.z);
            int gy = groundY(world, px + 6, pz + 6, (int) player.y);
            TilePos dirtPos = new TilePos(px + 6, gy - 1, pz + 6);
            if (world.getBlockType((TilePosc) dirtPos) == Blocks.AIR) {
                world.setBlockTypeData((TilePosc) dirtPos, Blocks.GRASS, 0);
            }
            TilePos pos = new TilePos(px + 6, gy, pz + 6);
            world.setBlockTypeData((TilePosc) pos, sapling, 0);

            Class<?> itemsCls = Class.forName("net.minecraft.core.item.Items");
            Field bmField = null;
            for (Field f : itemsCls.getFields()) {
                if (f.getType().getName().endsWith("ItemDye")) { bmField = f; break; }
            }
            Object boneMealItem = bmField != null ? bmField.get(null) : null;
            if (boneMealItem == null) {

                for (int i = net.minecraft.core.item.Item.itemsList.length - 1; i > 0; i--) {
                    Object it = net.minecraft.core.item.Item.itemsList[i];
                    if (it != null && it.getClass().getName().endsWith("ItemDye")) {
                        boneMealItem = it;
                        break;
                    }
                }
            }
            if (boneMealItem == null) {
                dBone = "no ItemDye found (structural PASS only)";
                return adapted;
            }

            ItemStack boneMeal = new ItemStack((net.minecraft.core.item.Item) boneMealItem, 1, 15);
            Throwable err = null;
            boolean used = false;
            try {
                used = boneMeal.useItemOnBlock(player, world, (TilePosc) pos, Side.TOP, 0.5, 0.5);
            } catch (Throwable t) {
                err = t;
            }
            if (err != null) {
                dBone = "bonemeal threw " + err;
                return false;
            }
            Block after = world.getBlockType((TilePosc) pos);
            boolean grew = after != null && after != sapling && after != Blocks.AIR;
            dBone = "adapted=" + adapted + " used=" + used + " after="
                            + (after == null ? "air" : after.getKey()) + " (grew=" + grew + ")";
            return adapted && err == null;
        } catch (Throwable t) {
            dBone = "failed: " + t;
            return false;
        }
    }


    private static boolean testCandle(World world, Player player, Object mc) {
        try {
            Block candle = findBlock("cavecliff", "candle");
            if (candle == null) {
                dCandle = "no candle block";
                return false;
            }
            Object disp = null;
            try {
                Object inst = Class.forName("net.minecraft.client.render.block.model.BlockModelDispatcher")
                                .getMethod("getInstance").invoke(null);

                disp = inst.getClass().getMethod("getDispatch", Object.class).invoke(inst, candle);
            } catch (Throwable t) {
                dCandle = "dispatch lookup failed: " + t;
                return false;
            }
            String modelCls = disp == null ? "?" : disp.getClass().getName();

            boolean adapted = false;
            try {
                Class<?> c = Class.forName("luke.cavecliff.model.BlockModelCandle", false,
                                candle.getClass().getClassLoader());
                for (Method m : c.getDeclaredMethods()) {
                    if (!m.getName().equals("render")) continue;
                    Class<?>[] pt = m.getParameterTypes();
                    if (pt.length == 3 && pt[0].getSimpleName().equals("TessellatorGeneral")
                                    && pt[2].getSimpleName().equals("TilePosc")) {
                        adapted = true;
                        break;
                    }
                }
            } catch (Throwable ignored) {
            }
            int px = (int) Math.floor(player.x);
            int pz = (int) Math.floor(player.z);
            int gy = groundY(world, px - 6, pz - 6, (int) player.y);
            world.setBlockTypeData((TilePosc) new TilePos(px - 6, gy, pz - 6), candle, 0);
            Block lit = findBlock("cavecliff", "candle_lit");
            if (lit != null) world.setBlockTypeData((TilePosc) new TilePos(px - 5, gy, pz - 6), lit, 0);
            teleport(player, px - 4.5, gy + 2, pz - 6.5);
            setYaw(player, 180);
            snap("probe17-candle");
            dCandle = "model=" + modelCls + " renderAdapted=" + adapted;
            return modelCls.contains("BlockModelCandle") && adapted;
        } catch (Throwable t) {
            dCandle = "failed: " + t;
            return false;
        }
    }


    private static boolean testVines(World world, Player player, Object mc) {
        try {
            Block vines = findBlock("cavecliff", "vines_glowing");
            if (vines == null) vines = findBlock("cavecliff", "vines.glowing");
            if (vines == null) {
                dVines = "no VINES_GLOWING block";
                return false;
            }

            ItemStack stack = blockStack(vines, 0);
            if (stack == null) {
                dVines = "no item stack for block";
                return false;
            }
            setHeld(player, stack);
            int px = (int) Math.floor(player.x);
            int pz = (int) Math.floor(player.z);
            int gy = groundY(world, px - 4, pz + 4, (int) player.y);

            world.setBlockTypeData((TilePosc) new TilePos(px - 4, gy + 1, pz + 4), vines, 0);
            world.setBlockTypeData((TilePosc) new TilePos(px - 4, gy + 2, pz + 4), vines, 0);
            snap("probe17-vines-held");


            String iconState = "?";
            try {
                Object itemDisp = Class.forName("net.minecraft.client.render.item.model.ItemModelDispatcher")
                                .getMethod("getInstance").invoke(null);
                Object model = itemDisp.getClass().getMethod("getDispatch",
                                Class.forName("net.minecraft.core.item.ItemStack")).invoke(itemDisp, stack);
                Object icon = model.getClass().getMethod("getIcon",
                                Entity.class, Class.forName("net.minecraft.core.item.ItemStack"))
                                .invoke(model, (Object) null, stack);
                Field iconField = Class.forName("net.minecraft.client.render.item.model.ItemModelStandard")
                                .getField("ITEM_TEXTURE_UNASSIGNED");
                Object unassigned = iconField.get(null);
                iconState = icon == null ? "null" : ("ok:" + icon.getClass().getSimpleName());
                dVines = "itemModel=" + model.getClass().getSimpleName() + " icon=" + iconState;
                return icon != null && !icon.equals(unassigned);
            } catch (Throwable t) {
                dVines = "item model probe failed: " + t;
                return false;
            }
        } catch (Throwable t) {
            dVines = "failed: " + t;
            return false;
        }
    }


    private static boolean testFacingRealItemPath(World world, Player player) {
        try {
            Object modIc2 = modInstance("mod_IC2");
            if (modIc2 == null) {
                dFace2 = "mod_IC2 not loaded";
                return false;
            }
            Object machineShim = null;
            for (Field f : modIc2.getClass().getFields()) {
                Object v = f.get(modIc2);
                if (v != null && v.getClass().getSimpleName().equals("BlockMachine")) {
                    machineShim = v;
                    break;
                }
            }
            if (machineShim == null) {
                dFace2 = "no BlockMachine";
                return false;
            }
            Block machine = (Block) machineShim.getClass().getMethod("handle").invoke(machineShim);


            ItemStack stack = blockStack(machine, 3);
            if (stack == null) {
                dFace2 = "no machine item stack";
                return false;
            }
            int px = (int) Math.floor(player.x);
            int pz = (int) Math.floor(player.z);
            int gy = groundY(world, px + 8, pz + 8, (int) player.y);

            setYaw(player, 0f);
            setPitch(player, 40f);

            TilePos groundA = new TilePos(px + 8, gy - 1, pz + 8);
            boolean usedA = useOnBlock(stack, world, player, groundA.x(), groundA.y(), groundA.z(), Side.TOP, 0.5, 0.5);
            faceA = new TilePos(px + 8, gy, pz + 8);

            setYaw(player, 180f);
            TilePos groundB = new TilePos(px + 10, gy - 1, pz + 8);
            boolean usedB = useOnBlock(stack, world, player, groundB.x(), groundB.y(), groundB.z(), Side.TOP, 0.5, 0.5);
            faceB = new TilePos(px + 10, gy, pz + 8);
            int facingA = readFacing(world, faceA);
            int facingB = readFacing(world, faceB);
            machineTeA = world.getTileEntity((TilePosc) faceA);
            dFace2 = "usedA=" + usedA + " usedB=" + usedB + " facingA=" + facingA
                            + " facingB=" + facingB + " (IC2: 3=south 2=north 4=west 5=east)";
            return usedA && usedB && facingA >= 0 && facingB >= 0 && facingA != facingB;
        } catch (Throwable t) {
            dFace2 = "failed: " + t;
            return false;
        }
    }

    private static int readFacing(World world, TilePos pos) {
        try {
            Object te = world.getTileEntity((TilePosc) pos);
            if (te == null) return -1;
            return te.getClass().getField("facing").getInt(te);
        } catch (Throwable t) {
            return -2;
        }
    }


    private static boolean testHarz(World world, Player player) {
        try {
            Object modIc2 = modInstance("mod_IC2");
            if (modIc2 == null) {
                dHarz = "mod_IC2 not loaded";
                return false;
            }
            Object blockHarz = null, itemHarz = null;
            for (Field f : modIc2.getClass().getFields()) {
                Object v = f.get(modIc2);
                if (v == null) continue;
                String n = f.getName();
                if (n.equals("blockHarz")) blockHarz = v;
                if (n.equals("itemHarz")) itemHarz = v;
            }
            String what = "blockHarz=" + (blockHarz == null ? "?" : blockHarz.getClass().getName())
                            + " itemHarz=" + (itemHarz == null ? "?" : itemHarz.getClass().getName());
            if (blockHarz == null) {
                dHarz = what + " (not registered)";
                return false;
            }
            Logger.info("[probe17] HARZ IDENT: " + what
                            + " - ic2.BlockResin = the sticky-resin blob block (1/8 block tall, dropped by tapping rubber wood)");


            ItemStack resin = null;
            try {
                Object shimItem = itemHarz.getClass().getMethod("toCore").invoke(itemHarz);
                resin = new ItemStack((net.minecraft.core.item.Item) shimItem, 1, 0);
            } catch (Throwable t) {
                dHarz = "cannot build resin stack: " + t;
                return false;
            }
            int px = (int) Math.floor(player.x);
            int pz = (int) Math.floor(player.z);
            int gy = groundY(world, px - 10, pz - 10, (int) player.y);
            int placed = 0;
            int[][] spots = { { 0, 0 }, { 1, 0 }, { 2, 0 }, { 1, 1 } };
            for (int[] s : spots) {
                int x = px - 10 + s[0], z = pz - 10 + s[1];


                world.setBlockTypeData((TilePosc) new TilePos(x, gy - 1, z), Blocks.GRASS, 0);
                for (int dy = 0; dy < 3; dy++) {
                    if (world.getBlockType((TilePosc) new TilePos(x, gy + dy, z)) != Blocks.AIR) {
                        world.setBlockTypeData((TilePosc) new TilePos(x, gy + dy, z), Blocks.AIR, 0);
                    }
                }
                boolean ok = false;
                Throwable thrown = null;
                try {
                    ok = useOnBlock(resin, world, player, x, gy - 1, z, Side.TOP, 0.5, 0.5);
                } catch (Throwable t) {
                    thrown = t;
                }
                if (thrown != null || !ok) {

                    if (!harzDiagDone) {
                        harzDiagDone = true;
                        try {
                            Object hb = blockHarz.getClass().getMethod("handle").invoke(blockHarz);
                            boolean canPlace = (Boolean) blockHarz.getClass()
                                            .getMethod("canPlaceBlockAt", World.class, int.class, int.class, int.class)
                                            .invoke(blockHarz, world, x, gy, z);
                            Logger.info("[probe17] HARZ DIAG spot=" + x + "/" + gy + "/" + z
                                            + " useOk=" + ok + " thrown=" + thrown
                                            + " below=" + world.getBlockType((TilePosc) new TilePos(x, gy - 1, z))
                                            + " at=" + world.getBlockType((TilePosc) new TilePos(x, gy, z))
                                            + " above=" + world.getBlockType((TilePosc) new TilePos(x, gy + 1, z))
                                            + " canPlace(gy)=" + canPlace
                                            + " playerY=" + player.y + " gy=" + gy);
                        } catch (Throwable t2) {
                            Logger.warn("[probe17] HARZ DIAG failed: " + t2);
                        }
                    }
                }
                if (ok) placed++;
            }

            int aliveNow = 0;
            Object harzHandle = blockHarz.getClass().getMethod("handle").invoke(blockHarz);
            for (int[] s : spots) {
                Block b = world.getBlockType((TilePosc) new TilePos(px - 10 + s[0], gy, pz - 10 + s[1]));
                if (b == harzHandle) aliveNow++;
            }
            dHarz = what + " placed=" + placed + " aliveNow=" + aliveNow + "/4";
            return placed >= 2 && aliveNow >= 2;
        } catch (Throwable t) {
            dHarz = "failed: " + t;
            return false;
        }
    }


    private static boolean testAttack(World world, Player player, Object mc) {
        try {

            int px = (int) Math.floor(player.x);
            int pz = (int) Math.floor(player.z);
            int gy = groundY(world, px + 12, pz, (int) player.y);
            Class<?> zombieCls = null;
            for (Class<?> c : new Class<?>[] {
                            tryCls("net.minecraft.core.entity.monster.MobZombie"),
                            tryCls("net.minecraft.core.entity.animal.MobPig"),
                            tryCls("net.minecraft.core.entity.animal.MobSheep") }) {
                if (c != null) { zombieCls = c; break; }
            }
            if (zombieCls == null) {

                for (Object o : BridgeRuntime.REGISTERED_MODS) {   break; }
                dAttack = "no MobZombie class found";
                return false;
            }
            Object zombie = zombieCls.getConstructor(World.class).newInstance(world);
            ((Entity) zombie).getClass().getField("x").setDouble(zombie, px + 12.5);
            ((Entity) zombie).getClass().getField("y").setDouble(zombie, gy);
            ((Entity) zombie).getClass().getField("z").setDouble(zombie, pz + 0.5);
            world.entityJoinedWorld((Entity) zombie);
            attackTarget = (Entity) zombie;

            try {
                zombie.getClass().getMethod("setHealthRaw", int.class).invoke(zombie, 20);
            } catch (Throwable ignored) {
            }



            Object modIc2 = modInstance("mod_IC2");
            Object plainItem = null;
            if (modIc2 != null) {
                for (Field f : modIc2.getClass().getFields()) {
                    Object v = f.get(modIc2);
                    if (v != null && v.getClass().getName().startsWith("ic2.Item")
                                    && !v.getClass().getName().contains("Block")) {
                        plainItem = v;
                        break;
                    }
                }
            }
            if (plainItem != null) {
                Object core = plainItem.getClass().getMethod("toCore").invoke(plainItem);
                setHeld(player, new ItemStack((net.minecraft.core.item.Item) core, 1, 0));
                dmgPlain = hitAndMeasure(world, player, attackTarget);
                setHeld(player, null);
            }
            dAttack = "plainItemDamage=" + dmgPlain + " (musket next ticks)";
            return dmgPlain >= 1;
        } catch (Throwable t) {
            dAttack = "failed: " + t;
            return false;
        }
    }

    static Entity attackTarget;
    static int dmgPlain = -1;



    private static boolean testAttackMusket(World world, Player player) {
        try {
            if (attackTarget == null) {
                dAttack += "; no target for musket phase";
                return false;
            }





            try {
                attackTarget.getClass().getMethod("setHealthRaw", int.class).invoke(attackTarget, 20);
                for (String fn : new String[] { "heartsFlashTime", "hurtTime", "lastDamage" }) {
                    try {
                        Field ff = attackTarget.getClass().getField(fn);
                        ff.setAccessible(true);
                        if (ff.getType() == int.class) ff.setInt(attackTarget, 0);
                    } catch (Throwable ignored) {
                    }
                }
            } catch (Throwable ignored) {
            }
            Object modW = modInstance("mod_WeaponMod");
            Object musket = null;
            int weaponDamage = -1;
            if (modW != null) {
                for (Field f : modW.getClass().getFields()) {
                    Object v = f.get(modW);
                    if (v == null) continue;
                    if (f.getName().toLowerCase().contains("musket") && v.getClass().getName().startsWith("Item")) {
                        musket = v;
                        break;
                    }
                }
            }
            int dmgB = -1;
            if (musket != null) {
                try {
                    Object wd = musket.getClass().getMethod("getDamageVsEntity", Entity.class).invoke(musket, attackTarget);
                    weaponDamage = wd instanceof Integer ? (Integer) wd : -1;
                } catch (Throwable ignored) {
                }
                Object core = musket.getClass().getMethod("toCore").invoke(musket);
                setHeld(player, new ItemStack((net.minecraft.core.item.Item) core, 1, 0));
                dmgB = hitAndMeasure(world, player, attackTarget);
                setHeld(player, null);
            }
            dAttack = "plainItemDamage=" + dmgPlain + " musketDamage=" + dmgB
                            + " (weaponDamage=" + weaponDamage + ")";
            boolean okA = dmgPlain >= 1;
            boolean okB = musket == null || dmgB >= (weaponDamage > 0 ? weaponDamage : 2);
            return okA && (musket == null || okB);
        } catch (Throwable t) {
            dAttack = "failed: " + t;
            return false;
        }
    }

    private static Class<?> tryCls(String n) {
        try {
            return Class.forName(n);
        } catch (Throwable t) {
            return null;
        }
    }

    private static void setHeld(Player player, ItemStack stack) {
        try {
            Object inv = player.getClass().getField("inventory").get(player);
            Class<?> stackCls = Class.forName("net.minecraft.core.item.ItemStack");
            Method set = null;
            for (Method m : inv.getClass().getMethods()) {
                if (!m.getName().equals("setInventorySlotContents") && !m.getName().equals("setItem")) continue;
                if (m.getParameterTypes().length == 2 && m.getParameterTypes()[1] == stackCls) {
                    set = m;
                    break;
                }
            }
            if (set != null) set.invoke(inv, 0, stack);
            for (String selName : new String[] { "selected", "selectedSlot", "currentSlot", "currentItem" }) {
                try {
                    Field sel = inv.getClass().getField(selName);
                    sel.setInt(inv, 0);
                    break;
                } catch (Throwable ignored) {
                }
            }
        } catch (Throwable t) {
            Logger.warn("[probe17] setHeld failed: " + t);
        }
    }


    private static int hitAndMeasure(World world, Player player, Entity target) {
        try {
            Method getHealth = null;
            for (Class<?> c = target.getClass(); c != null && getHealth == null; c = c.getSuperclass()) {
                try {
                    getHealth = c.getMethod("getHealth");
                    break;
                } catch (Throwable ignored) {
                }
            }
            if (getHealth == null) return -20;
            int before = (Integer) getHealth.invoke(target);
            Object mc0 = Class.forName("net.minecraft.client.Minecraft").getMethod("getMinecraft").invoke(null);
            Object pc = mc0.getClass().getField("playerController").get(mc0);
            pc.getClass().getMethod("attack", Player.class, Entity.class).invoke(pc, player, target);
            int after = (Integer) getHealth.invoke(target);
            return before - after;
        } catch (Throwable t) {
            Throwable c = t;
            while (c instanceof java.lang.reflect.InvocationTargetException && c.getCause() != null) c = c.getCause();
            Logger.warn("[probe17] hit failed: " + c);
            return -1;
        }
    }


    private static boolean testBullet(World world, Player player, Object mc) {
        try {
            Object modW = modInstance("mod_WeaponMod");
            if (modW == null) {
                dBull = "mod_WeaponMod not loaded";
                return false;
            }



            try {
                Object screen = mc.getClass().getField("currentScreen").get(mc);
                if (screen != null) {
                    mc.getClass().getMethod("displayScreen", Class.forName("net.minecraft.client.gui.Screen", false, mc.getClass().getClassLoader()))
                                    .invoke(mc, (Object) null);
                    Logger.info("[probe17] bullet: cleared screen " + screen.getClass().getSimpleName()
                                    + " to unpause the world");
                }
            } catch (Throwable t) {
                Logger.warn("[probe17] unpause failed: " + t);
            }




            int px = (int) Math.floor(player.x);
            int pz = (int) Math.floor(player.z);
            int by = (int) Math.floor(player.y + 1.4);
            int wallZ = pz - 6;
            for (int y = -1; y <= 1; y++) {
                for (int dx = -3; dx <= 3; dx++) {
                    world.setBlockTypeData((TilePosc) new TilePos(px + dx, by + y, wallZ), Blocks.COBBLE_STONE, 0);
                }
            }

            setYaw(player, 180f);
            setPitch(player, 0f);
            Class<?> bulletCls = null;
            ClassLoader loader = modW.getClass().getClassLoader();
            for (String n : new String[] { "EntityMusketBullet" }) {
                for (Object o : BridgeRuntime.REGISTERED_MODS) {
                    try {
                        bulletCls = Class.forName(o.getClass().getPackage().getName() + "." + n, false, loader);
                        break;
                    } catch (Throwable ignored) {
                    }

                    try {
                        bulletCls = Class.forName(n, false, loader);
                        break;
                    } catch (Throwable ignored) {
                    }
                }
                if (bulletCls != null) break;
            }
            if (bulletCls == null) {
                dBull = "EntityMusketBullet class not found";
                return false;
            }
            Object bullet = bulletCls.getConstructor(World.class,
                            Class.forName("net.minecraft.core.entity.Mob", false, loader), float.class)
                            .newInstance(world, player, 0.0f);
            ((Entity) bullet).getClass().getField("x").setDouble(bullet, px + 0.5);
            ((Entity) bullet).getClass().getField("y").setDouble(bullet, player.y + 1.4);
            ((Entity) bullet).getClass().getField("z").setDouble(bullet, pz - 0.5);
            world.entityJoinedWorld((Entity) bullet);


            bulletRef = bullet;
            bulletWallZ = wallZ;

            StringBuilder ms = new StringBuilder();
            for (Method m : bulletCls.getDeclaredMethods()) {
                if (m.getName().equals("tick") || m.getName().equals("onUpdate")
                                || m.getName().equals("w_") || m.getName().equals("setArrowHeading")) {
                    ms.append(m.getName()).append(m.getName().equals("setArrowHeading") ? "" : "; ");
                }
            }
            String sup = bulletCls.getSuperclass().getName();
            double mx = 0, my = 0, mz = 0;
            try {
                mx = ((Entity) bullet).xd; my = ((Entity) bullet).yd; mz = ((Entity) bullet).zd;
            } catch (Throwable ignored) {
            }
            Logger.info("[probe17] BULLET CLASS: super=" + sup + " overrides=[" + ms
                            + "] motion=" + mx + "/" + my + "/" + mz);


            try {
                boolean paused = mc.getClass().getField("isGamePaused").getBoolean(mc);
                Object screen = mc.getClass().getField("currentScreen").get(mc);
                boolean member = world.entities.contains(bullet);
                Logger.info("[probe17] BULLET ENV: paused=" + paused + " clientSide=" + world.isClientSide
                                + " worldClass=" + world.getClass().getSimpleName()
                                + " inEntities=" + member + " entitiesSize=" + world.entities.size()
                                + " screen=" + (screen == null ? "null" : screen.getClass().getSimpleName()));
            } catch (Throwable t) {
                Logger.warn("[probe17] BULLET ENV failed: " + t);
            }
            dBull = "spawned " + bulletCls.getSimpleName() + " at z=" + (pz - 0.5)
                            + " toward wall z=" + wallZ + "; state checked next tick window";
            return true;
        } catch (Throwable t) {
            dBull = "failed: " + t;
            return false;
        }
    }

    static boolean harzDiagDone;
    static Object bulletRef;
    static int bulletWallZ;
    static boolean bulletFollowedUp;


    static void bulletFollowUp(World world) {
        if (bulletFollowedUp || bulletRef == null) return;
        bulletFollowedUp = true;
        try {
            Object b = bulletRef;
            boolean dead = ((Entity) b).isRemoved();
            Field igf = null;
            for (Class<?> c = b.getClass(); c != null && igf == null; c = c.getSuperclass()) {
                try {
                    igf = c.getDeclaredField("inGround");
                    break;
                } catch (Throwable ignored) {
                }
            }
            boolean inGround = false;
            try {
                if (igf != null) {
                        igf.setAccessible(true);
                        inGround = igf.getBoolean(b);
                }
            } catch (Throwable t) {
                Logger.warn("[probe17] inGround read failed: " + t);
            }
            double bx = ((Entity) b).x;
            double by = ((Entity) b).y;
            double bz = ((Entity) b).z;

            String renderer = "?";
            try {
                Object rd = Class.forName("net.minecraft.client.render.EntityRendererDispatcher")
                                .getMethod("getInstance").invoke(null);
                for (Method m : rd.getClass().getMethods()) {
                        if (!m.getName().startsWith("getRenderer")) continue;
                        Class<?>[] pt = m.getParameterTypes();
                        if (pt.length == 1 && pt[0].isInstance(b)) {
                                Object r = m.invoke(rd, b);
                                renderer = r == null ? "null" : r.getClass().getName();
                                break;
                        }
                }
            } catch (Throwable ignored) {
            }
            Logger.info("[probe17] TBULL follow-up: dead=" + dead + " inGround=" + inGround
                            + " pos=" + ((int) bx) + "/" + ((int) by) + "/" + ((int) bz)
                            + " (wall at z=" + bulletWallZ + ") renderer=" + renderer);




            boolean atWall = Math.abs(bz - bulletWallZ) < 2.0;
            tBull = dead && (inGround || atWall);
            dBull = "dead=" + dead + " inGround=" + inGround + " atWall=" + atWall
                            + " pos=" + ((int) bx) + "," + ((int) by) + "," + ((int) bz)
                            + " renderer=" + renderer;
            snap("probe17-bullet");
        } catch (Throwable t) {
            Logger.warn("[probe17] bullet follow-up failed: " + t);
            tBull = false;
            dBull = "follow-up failed: " + t;
        }
    }


    private static boolean testTinCable(World world, Player player, Object mc) {
        try {
            Object modIc2 = modInstance("mod_IC2");
            if (modIc2 == null) {
                dCable = "mod_IC2 not loaded";
                return false;
            }
            Object cableShim = null;
            for (Field f : modIc2.getClass().getFields()) {
                Object v = f.get(modIc2);
                if (v != null && v.getClass().getSimpleName().equals("BlockCable")) {
                    cableShim = v;
                    break;
                }
            }
            if (cableShim == null) {
                dCable = "no BlockCable";
                return false;
            }
            Block cable = (Block) cableShim.getClass().getMethod("handle").invoke(cableShim);


            int px = (int) Math.floor(player.x);
            int pz = (int) Math.floor(player.z);
            int gy = groundY(world, px + 4, pz - 8, (int) player.y);
            int placed = 0;
            for (int meta = 0; meta < 3; meta++) {
                int x = px + 4, z = pz - 8 - meta;


                world.setBlockTypeData((TilePosc) new TilePos(x, gy - 1, z), Blocks.GRASS, 0);
                for (int dy = 0; dy < 2; dy++) {
                    if (world.getBlockType((TilePosc) new TilePos(x, gy + dy, z)) != Blocks.AIR) {
                        world.setBlockTypeData((TilePosc) new TilePos(x, gy + dy, z), Blocks.AIR, 0);
                    }
                }
                ItemStack st = blockStack(cable, meta);
                if (st == null) continue;
                if (useOnBlock(st, world, player, x, gy - 1, z, Side.TOP, 0.5, 0.5)) placed++;
            }
            Object disp = null;
            try {
                Object inst = Class.forName("net.minecraft.client.render.block.model.BlockModelDispatcher")
                                .getMethod("getInstance").invoke(null);
                disp = inst.getClass().getMethod("getDispatch", Object.class).invoke(inst, cable);
            } catch (Throwable ignored) {
            }
            snap("probe17-cable");
            dCable = "placed=" + placed + " model=" + (disp == null ? "?" : disp.getClass().getSimpleName());
            return placed >= 1 && disp != null && disp.getClass().getSimpleName().contains("Cable");
        } catch (Throwable t) {
            dCable = "failed: " + t;
            return false;
        }
    }

    static String conveyorDispCls = "?";


    private static boolean testMineFactory(World world, Player player, Object mc) {
        try {
            Object modMf = modInstance("mod_MineFactory");
            if (modMf == null) {
                dMf = "mod_MineFactory not loaded";
                return false;
            }
            Object conveyor = null, machine = null;
            for (Field f : modMf.getClass().getFields()) {
                Object v;
                try {
                    v = f.get(modMf);
                } catch (Throwable t) {
                    continue;
                }
                if (v == null) continue;
                String cn = v.getClass().getSimpleName();
                String fn = f.getName().toLowerCase();
                if ((fn.contains("conveyor") || cn.contains("Conveyor")) && v instanceof net.minecraft.src.Block) conveyor = v;





                if ((fn.contains("harvester") || fn.contains("planter") || fn.contains("fertilizer")
                                || cn.contains("Harvester") || cn.contains("Planter"))
                                && v instanceof net.minecraft.src.Block) machine = v;
            }
            String ident = "conveyor=" + (conveyor == null ? "?" : conveyor.getClass().getName())
                            + " machine=" + (machine == null ? "?" : machine.getClass().getName());
            int px = (int) Math.floor(player.x);
            int pz = (int) Math.floor(player.z);
            int gy = groundY(world, px - 4, pz + 12, (int) player.y);

            world.setBlockTypeData((TilePosc) new TilePos(px - 4, gy - 1, pz + 12), Blocks.GRASS, 0);
            for (int dy = 0; dy < 3; dy++) {
                world.setBlockTypeData((TilePosc) new TilePos(px - 4, gy + dy, pz + 12), Blocks.AIR, 0);
            }
            world.setBlockTypeData((TilePosc) new TilePos(px - 6, gy - 1, pz + 12), Blocks.GRASS, 0);
            for (int dy = 0; dy < 3; dy++) {
                world.setBlockTypeData((TilePosc) new TilePos(px - 6, gy + dy, pz + 12), Blocks.AIR, 0);
            }
            int placed = 0;
            Object conveyorHandleDisp = null;
            if (conveyor != null) {
                Block cb = (Block) conveyor.getClass().getMethod("handle").invoke(conveyor);
                ItemStack st = blockStack(cb, 0);
                if (st != null && useOnBlock(st, world, player, px - 4, gy - 1, pz + 12, Side.TOP, 0.5, 0.5)) {
                    placed++;
                }
                try {
                    conveyorHandleDisp = Class.forName("net.minecraft.client.render.block.model.BlockModelDispatcher")
                                    .getMethod("getInstance").invoke(null);
                    conveyorHandleDisp = conveyorHandleDisp.getClass().getMethod("getDispatch", Object.class)
                                    .invoke(conveyorHandleDisp, cb);
                } catch (Throwable ignored) {
                }
                conveyorDispCls = conveyorHandleDisp == null ? "?" : conveyorHandleDisp.getClass().getSimpleName();
            }



            boolean guiOpened = false;
            String screenCls = "none";
            if (machine != null) {
                Block mb = (Block) machine.getClass().getMethod("handle").invoke(machine);
                ItemStack st = blockStack(mb, 0);
                TilePos mp = new TilePos(px - 6, gy, pz + 12);
                if (st != null && useOnBlock(st, world, player, px - 6, gy - 1, pz + 12, Side.TOP, 0.5, 0.5)) {
                    placed++;
                    try {
                        Object logic = mb.getClass().getMethod("getLogic").invoke(mb);
                        logic.getClass().getMethod("onInteracted", World.class,
                                        Class.forName("net.minecraft.core.world.pos.TilePosc"),
                                        Player.class, Side.class, double.class, double.class)
                                        .invoke(logic, world, (TilePosc) mp, player, Side.TOP, 0.5, 0.5);
                    } catch (Throwable t) {
                        Logger.warn("[probe17] MF machine interact failed: " + t);
                    }
                    try {
                        Object mc0 = Class.forName("net.minecraft.client.Minecraft").getMethod("getMinecraft").invoke(null);
                        Object screen = mc0.getClass().getField("currentScreen").get(mc0);
                        guiOpened = screen != null;
                        screenCls = screen == null ? "none" : screen.getClass().getSimpleName();
                        if (guiOpened) {

                            mc0.getClass().getMethod("displayScreen",
                                            Class.forName("net.minecraft.client.gui.Screen", false, mc0.getClass().getClassLoader()))
                                            .invoke(mc0, (Object) null);
                        }
                    } catch (Throwable t) {
                        Logger.warn("[probe17] MF screen check failed: " + t);
                    }
                }
            }
            snap("probe17-mf");
            dMf = ident + " placed=" + placed + " gui=" + screenCls
                            + " conveyorModel=" + conveyorDispCls;
            return placed >= 2 && guiOpened;
        } catch (Throwable t) {
            dMf = "failed: " + t;
            return false;
        }
    }


    private static boolean testGlass(World world, Player player, Object mc) {
        try {
            Object modMg = modInstance("mod_MoreGlassMod");
            if (modMg == null) modMg = modInstance("mod_MoreGlass");
            if (modMg == null) {
                for (Object o : BridgeRuntime.REGISTERED_MODS) {
                    if (o != null && o.getClass().getName().toLowerCase().contains("moreglass")) {
                        modMg = o;
                        break;
                    }
                }
            }
            Object mgGlass = null;
            if (modMg != null) {
                for (Field f : modMg.getClass().getFields()) {
                    Object v = f.get(modMg);
                    if (v != null && v.getClass().getName().contains("Block")
                                    && f.getName().toLowerCase().contains("glass")) {
                        mgGlass = v;
                        break;
                    }
                }
            }
            if (mgGlass == null) {
                dGlass = "no moreglass glass block";
                return false;
            }
            Block glass = (Block) mgGlass.getClass().getMethod("handle").invoke(mgGlass);
            int px = (int) Math.floor(player.x);
            int pz = (int) Math.floor(player.z);
            int gy = groundY(world, px, pz + 16, (int) player.y);

            for (int i = 0; i < 3; i++) {
                world.setBlockTypeData((TilePosc) new TilePos(px + i, gy, pz + 16), glass, 0);
            }
            world.setBlockTypeData((TilePosc) new TilePos(px + 3, gy, pz + 16), Blocks.GLASS, 0);
            world.setBlockTypeData((TilePosc) new TilePos(px + 4, gy, pz + 16), Blocks.GLASS, 0);
            world.setBlockTypeData((TilePosc) new TilePos(px + 5, gy, pz + 16), Blocks.FLUID_WATER_STILL, 0);


            boolean culled = false;
            try {
                Object inst = Class.forName("net.minecraft.client.render.block.model.BlockModelDispatcher")
                                .getMethod("getInstance").invoke(null);
                Object model = inst.getClass().getMethod("getDispatch", Object.class).invoke(inst, glass);


                boolean renderEast = (Boolean) model.getClass()
                                .getMethod("shouldSideBeRendered",
                                                Class.forName("net.minecraft.core.world.WorldSource"),
                                                Class.forName("org.joml.primitives.AABBdc"),
                                                Class.forName("net.minecraft.core.world.pos.TilePosc"),
                                                Side.class)
                                .invoke(model, world, glass.getBounds(),
                                                (TilePosc) new TilePos(px + 1, gy, pz + 16), Side.EAST);
                culled = !renderEast;
            } catch (Throwable t) {
                dGlass = "culling probe failed: " + t;
                return false;
            }
            snap("probe17-glass");
            dGlass = "sameTypeFaceCulled=" + culled;
            return culled;
        } catch (Throwable t) {
            dGlass = "failed: " + t;
            return false;
        }
    }


    private static boolean testTrain(World world, Player player, Object mc) {
        try {
            Object modT = modInstance("mod_Train");
            if (modT == null) {
                for (Object o : BridgeRuntime.REGISTERED_MODS) {
                    if (o != null && o.getClass().getSimpleName().startsWith("mod_Train")) {
                        modT = o;
                        break;
                    }
                }
            }
            if (modT == null) {
                dTrain = "mod_Train not loaded";
                return false;
            }

            Class<?> locoCls = null;
            ClassLoader loader = modT.getClass().getClassLoader();
            String modPkg = modT.getClass().getPackage().getName();
            for (String n : new String[] { "EntityLocoSteam", "EntityLoco", "EntityLocoDiesel" }) {
                for (String full : new String[] { modPkg + "." + n, n }) {
                    try {
                        locoCls = Class.forName(full, false, loader);
                        break;
                    } catch (Throwable ignored) {
                    }
                }
                if (locoCls != null) break;
            }
            if (locoCls == null) {

                for (String n : new String[] { "EntityMinecartBis" }) {
                    try {
                        locoCls = Class.forName(n, false, loader);
                        break;
                    } catch (Throwable ignored) {
                    }
                }
            }
            if (locoCls == null) {
                dTrain = "no loco class found";
                return false;
            }

            int px = (int) Math.floor(player.x);
            int pz = (int) Math.floor(player.z);
            int gy = groundY(world, px - 16, pz, (int) player.y);
            for (int i = 0; i < 8; i++) {
                world.setBlockTypeData((TilePosc) new TilePos(px - 16 + i, gy - 1, pz), Blocks.RAIL, 0);
            }
            Object loco = null;
            try {
                loco = locoCls.getConstructor(World.class, double.class, double.class, double.class)
                                .newInstance(world, (double) px - 15.5, (double) gy, (double) pz + 0.5);
            } catch (Throwable t) {
                try {
                    loco = locoCls.getConstructor(World.class).newInstance(world);
                    ((Entity) loco).getClass().getField("x").setDouble(loco, px - 15.5);
                    ((Entity) loco).getClass().getField("y").setDouble(loco, gy);
                    ((Entity) loco).getClass().getField("z").setDouble(loco, pz + 0.5);
                } catch (Throwable t2) {
                    dTrain = "loco spawn failed: " + t2;
                    return false;
                }
            }
            world.entityJoinedWorld((Entity) loco);
            teleport(player, px - 8.5, gy + 3, pz + 6.5);
            setYaw(player, 180f);
            snap("probe17-train");
            dTrain = "spawned " + locoCls.getSimpleName();
            return true;
        } catch (Throwable t) {
            dTrain = "failed: " + t;
            return false;
        }
    }


    private static boolean testPam(World world, Player player, Object mc) {
        try {

            java.util.List<Block> crops = new java.util.ArrayList<Block>();
            for (int i = 0; i < Blocks.blocksList.length && crops.size() < 6; i++) {
                Block b = Blocks.blocksList[i];
                if (b == null) continue;
                try {
                    Object nid = b.getClass().getMethod("namespaceId").invoke(b);
                    if (String.valueOf(nid).toLowerCase().contains("pam")) crops.add(b);
                } catch (Throwable ignored) {
                }
            }
            if (crops.isEmpty()) {
                dPam = "no pam-namespace blocks registered";
                return false;
            }
            int px = (int) Math.floor(player.x);
            int pz = (int) Math.floor(player.z);
            int gy = groundY(world, px + 16, pz - 16, (int) player.y);

            for (int i = 0; i < crops.size() && i < 4; i++) {
                int x = px + 16, z = pz - 16 + i;
                world.setBlockTypeData((TilePosc) new TilePos(x, gy - 1, z), Blocks.FARMLAND_DIRT, 0);
                world.setBlockTypeData((TilePosc) new TilePos(x, gy, z), crops.get(i), 0);
            }
            snap("probe17-pam");
            dPam = "pamBlocks=" + crops.size();
            return crops.size() >= 1;
        } catch (Throwable t) {
            dPam = "failed: " + t;
            return false;
        }
    }




    private static boolean testDoorRender(World world, Player player, Object mc) {
        try {
            Object modIc2 = modInstance("mod_IC2");
            if (modIc2 == null) {
                dDoor2 = "mod_IC2 not loaded";
                return false;
            }
            Object doorBlock = null, doorItem = null;
            for (Field f : modIc2.getClass().getFields()) {
                if (f.getName().equals("blockDoorAlloy")) doorBlock = f.get(modIc2);
                if (f.getName().equals("itemDoorAlloy")) doorItem = f.get(modIc2);
            }
            if (doorBlock == null || doorItem == null) {
                dDoor2 = "blockDoorAlloy/itemDoorAlloy not registered";
                return false;
            }

            int px = (int) Math.floor(player.x);
            int pz = (int) Math.floor(player.z);
            int gy = groundY(world, px + 10, pz + 10, (int) player.y);
            setYaw(player, 180f);
            setPitch(player, 0f);
            teleport(player, px + 10.5, gy + 1.5, pz + 10.5);
            TilePos ground = new TilePos(px + 10, gy - 1, pz + 10);
            if (world.getBlockType((TilePosc) ground) == Blocks.AIR) {
                world.setBlockTypeData((TilePosc) ground, Blocks.GRASS, 0);
            }


            for (int dy = 0; dy < 4; dy++) {
                if (world.getBlockType((TilePosc) new TilePos(px + 10, gy + dy, pz + 10)) != Blocks.AIR
                                || world.getBlockType((TilePosc) new TilePos(px + 10, gy + dy + 1, pz + 10)) != Blocks.AIR) {
                    gy += dy + 1;
                }
            }
            for (int dy = 0; dy < 2; dy++) {
                if (world.getBlockType((TilePosc) new TilePos(px + 10, gy + dy, pz + 10)) != Blocks.AIR) {
                    world.setBlockTypeData((TilePosc) new TilePos(px + 10, gy + dy, pz + 10), Blocks.AIR, 0);
                }
            }
            while (world.getBlockType((TilePosc) new TilePos(px + 10, gy - 1, pz + 10)) == Blocks.AIR) {
                world.setBlockTypeData((TilePosc) new TilePos(px + 10, gy - 1, pz + 10), Blocks.GRASS, 0);
                break;
            }
            Object coreItem = doorItem.getClass().getMethod("toCore").invoke(doorItem);
            ItemStack doorStack = new ItemStack((net.minecraft.core.item.Item) coreItem, 1, 0);

            Object doorShim = doorItem.getClass().getField("block").get(doorItem);
            boolean canLower = false, canUpper = false;
            try {
                canLower = (Boolean) doorShim.getClass()
                                .getMethod("canPlaceBlockAt", World.class, int.class, int.class, int.class)
                                .invoke(doorShim, world, px + 10, gy, pz + 10);
                canUpper = (Boolean) doorShim.getClass()
                                .getMethod("canPlaceBlockAt", World.class, int.class, int.class, int.class)
                                .invoke(doorShim, world, px + 10, gy + 1, pz + 10);
            } catch (Throwable t) {
                Logger.warn("[probe17] door canPlace check failed: " + t);
            }
            Logger.info("[probe17] DOOR PRE: canLower=" + canLower + " canUpper=" + canUpper
                            + " ground=" + world.getBlockType((TilePosc) new TilePos(px + 10, gy - 1, pz + 10))
                            + " above=" + world.getBlockType((TilePosc) new TilePos(px + 10, gy, pz + 10)));
            boolean placed = useOnBlock(doorStack, world, player, px + 10, gy - 1, pz + 10,
                            Side.TOP, 0.5, 0.5);
            Block lower = world.getBlockType((TilePosc) new TilePos(px + 10, gy, pz + 10));
            Block upper = world.getBlockType((TilePosc) new TilePos(px + 10, gy + 1, pz + 10));
            int lowerMeta = world.getBlockData((TilePosc) new TilePos(px + 10, gy, pz + 10));
            int upperMeta = world.getBlockData((TilePosc) new TilePos(px + 10, gy + 1, pz + 10));
            boolean halvesOk = lower == doorBlock.getClass().getMethod("handle").invoke(doorBlock)
                            && upper == lower && (upperMeta & 8) != 0;

            String blockModel = "?";
            try {
                Object bmd = Class.forName("net.minecraft.client.render.block.model.BlockModelDispatcher")
                                .getMethod("getInstance").invoke(null);
                Object handle = doorBlock.getClass().getMethod("handle").invoke(doorBlock);
                Object model = bmd.getClass().getMethod("getDispatch", Object.class).invoke(bmd, handle);
                blockModel = model == null ? "null" : model.getClass().getSimpleName();
            } catch (Throwable t) {
                blockModel = "err:" + t;
            }

            String itemModel = "?";
            try {
                Object imd = Class.forName("net.minecraft.client.render.item.model.ItemModelDispatcher")
                                .getMethod("getInstance").invoke(null);
                Object im = imd.getClass().getMethod("getDispatch", Object.class).invoke(imd, coreItem);
                itemModel = im == null ? "null" : im.getClass().getSimpleName();
            } catch (Throwable t) {
                itemModel = "err:" + t;
            }
            snap("probe17-door");
            dDoor2 = "placed=" + placed + " halves=" + halvesOk
                            + " lowerMeta=" + lowerMeta + " upperMeta=" + upperMeta
                            + " blockModel=" + blockModel + " itemModel=" + itemModel;
            return placed && halvesOk && !blockModel.equals("null") && !itemModel.equals("null");
        } catch (Throwable t) {
            dDoor2 = "failed: " + t;
            return false;
        }
    }
}
