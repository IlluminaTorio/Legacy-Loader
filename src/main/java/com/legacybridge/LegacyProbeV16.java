package com.legacybridge;

import com.legacybridge.BridgeRuntime;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.EntityItem;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.core.world.pos.TilePosc;



















public final class LegacyProbeV16 {

    private LegacyProbeV16() {
    }

    public static boolean enabled() {
        return Boolean.getBoolean("legacybridge.probe16");
    }

    private static boolean worldRequested = false;
    private static int phase = 0;
    private static int wait = 0;
    private static String dPlace = "?", dDoorI = "?", dShift = "?", dDrop = "?", dBoom = "?";
    private static Boolean tPlace, tDoorI, tShift, tDrop, tBoom;


    private static TilePos machinePos;
    private static TilePos maceratorPos;
    private static Object machineTe;
    private static Object machineItemStack;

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
                    f.set(cfg, "lb-probe16");
                    mc.getClass().getMethod("createAndStartWorld",
                                    Class.forName("net.minecraft.core.world.settings.WorldConfiguration"))
                                    .invoke(mc, cfg);
                    Logger.info("[probe16] world creation requested");
                } catch (Throwable t) {
                    Logger.warn("[probe16] world creation failed: " + t);
                }
            }
            wait = 20;
        }
        if (playerObj == null) {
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
            Logger.warn("[probe16] phase " + phase + " failed: " + t);
            wait = 20;
        }
    }

    private static void step(Object mc, Object playerObj, World world) throws Exception {
        Player player = (Player) playerObj;
        switch (phase) {
            case 0: {
                Logger.info("[probe16] start: real-path placement round");
                phase = 1;
                wait = 10;
                break;
            }
            case 1: {
                tPlace = testRealPathMachineFacing(world, player);
                Logger.info("[probe16] TPLACE=" + pass(tPlace) + " " + dPlace);
                phase = 2;
                wait = 10;
                break;
            }
            case 2: {
                tDoorI = testDoorItemPath(world, player);
                Logger.info("[probe16] TDOORI=" + pass(tDoorI) + " " + dDoorI);
                phase = 3;
                wait = 10;
                break;
            }
            case 3: {
                tShift = testShiftTransfer(world, player, mc);
                Logger.info("[probe16] TSHIFT=" + pass(tShift) + " " + dShift);
                phase = 4;
                wait = 10;
                break;
            }
            case 4: {
                tDrop = testTrainDrop(world, player);
                Logger.info("[probe16] TDROP=" + pass(tDrop) + " " + dDrop);
                phase = 5;
                wait = 10;
                break;
            }
            case 5: {
                tBoom = testOvervoltageExplosion(world, player);
                Logger.info("[probe16] TBOOM=" + pass(tBoom) + " " + dBoom);
                phase = 99;
                wait = 0;
                break;
            }
            case 99: {
                Logger.info("[probe16] ================= PROBE16 SUMMARY =================");
                Logger.info("[probe16] TPLACE (engine-path machine facing) = " + pass(tPlace) + "  " + dPlace);
                Logger.info("[probe16] TDOORI (door item places)           = " + pass(tDoorI) + "  " + dDoorI);
                Logger.info("[probe16] TSHIFT (shift transfer no dupe)     = " + pass(tShift) + "  " + dShift);
                Logger.info("[probe16] TDROP  (train drop no ic2 copper)   = " + pass(tDrop) + "  " + dDrop);
                Logger.info("[probe16] TBOOM  (overvoltage explodes)       = " + pass(tBoom) + "  " + dBoom);
                Logger.info("[probe16] ===================================================");
                phase = 100;
                break;
            }
        }
    }

    private static String pass(Boolean b) {
        return b == null ? "?" : (b ? "PASS" : "FAIL");
    }



    private static boolean testRealPathMachineFacing(World world, Player player) {
        Object modIc2 = modInstance("mod_IC2");
        if (modIc2 == null) {
            dPlace = "mod_IC2 not loaded";
            return false;
        }
        try {
            Object machineShim = null;
            for (Field f : modIc2.getClass().getFields()) {
                Object v = f.get(modIc2);
                if (v != null && v.getClass().getSimpleName().equals("BlockMachine")) {
                    machineShim = v;
                    break;
                }
            }
            if (machineShim == null) {
                dPlace = "no BlockMachine";
                return false;
            }
            Object wrapper = machineShim.getClass().getMethod("handle").invoke(machineShim);
            if (!(wrapper instanceof Block)) {
                dPlace = "no BTA wrapper (handle=null)";
                return false;
            }
            Block btaBlock = (Block) wrapper;

            try {
                Logger.info("[probe16] machine wrapper logic=" + btaBlock.getLogic().getClass().getName()
                                + " shim=" + machineShim.getClass().getName());
            } catch (Throwable ignored) {
            }

            try {
                Logger.info("[probe16] machine wrapper logic=" + btaBlock.getLogic().getClass().getName()
                                + " shim=" + machineShim.getClass().getName());
            } catch (Throwable ignored) {
            }
            int px = (int) Math.floor(player.x);
            int pz = (int) Math.floor(player.z);
            int gy = groundY(world, px + 4, pz + 4, (int) Math.floor(player.y));
            TilePos posA = new TilePos(px + 4, gy, pz + 4);
            TilePos posB = new TilePos(px + 6, gy, pz + 4);
            TilePos posC = new TilePos(px + 8, gy, pz + 4);


            world.setBlockTypeData((TilePosc) posA, btaBlock, 0);
            world.setBlockTypeData((TilePosc) posB, btaBlock, 0);
            world.setBlockTypeData((TilePosc) posC, btaBlock, 3);
            maceratorPos = posC;
            Field yRot0 = player.getClass().getField("yRot");

            try {
                for (Method m : machineShim.getClass().getMethods()) {
                    if (m.getName().equals("onBlockPlacedBy")) {
                        Logger.info("[probe16] declared: " + machineShim.getClass().getName()
                                        + ".onBlockPlacedBy " + java.util.Arrays.toString(m.getParameterTypes())
                                        + " declaredIn=" + m.getDeclaringClass().getName());
                    }
                }

                yRot0.setFloat(player, 0.0f);
                machineShim.getClass().getMethod("onBlockPlacedBy",
                                net.minecraft.core.world.World.class, int.class, int.class, int.class,
                                net.minecraft.core.entity.Mob.class)
                                .invoke(machineShim, world, posA.x(), posA.y(), posA.z(), player);
                Logger.info("[probe16] direct onBlockPlacedBy(A, south) -> facing=" + readFacing(world, posA));
            } catch (Throwable t) {
                Logger.warn("[probe16] direct onBlockPlacedBy diag failed: " + t);
            }
            Field yRot = player.getClass().getField("yRot");
            float orig = yRot.getFloat(player);
            try {
                yRot.setFloat(player, 0.0f);
                btaBlock.onPlacedByMob(world, (TilePosc) posA, Side.TOP, (net.minecraft.core.entity.Mob) player, 0.5, 0.5);
                Logger.info("[probe16] engine path A (yaw 0) -> facing=" + readFacing(world, posA));
                yRot.setFloat(player, 180.0f);
                btaBlock.onPlacedByMob(world, (TilePosc) posB, Side.TOP, (net.minecraft.core.entity.Mob) player, 0.5, 0.5);
                Logger.info("[probe16] engine path B (yaw 180) -> facing=" + readFacing(world, posB));
            } finally {
                yRot.setFloat(player, orig);
            }
            int facingA = readFacing(world, posA);
            int facingB = readFacing(world, posB);
            dPlace = "facingA=" + facingA + " facingB=" + facingB;
            return facingA >= 0 && facingB >= 0 && facingA != facingB;
        } catch (Throwable t) {
            dPlace = "failed: " + t;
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


    private static boolean testDoorItemPath(World world, Player player) {
        Object modIc2 = modInstance("mod_IC2");
        if (modIc2 == null) {
            dDoorI = "mod_IC2 not loaded";
            return false;
        }
        try {
            Object doorItem = null;
            for (Field f : modIc2.getClass().getFields()) {
                if (!f.getName().toLowerCase().contains("door")) continue;
                Object v = f.get(modIc2);
                if (v != null && v.getClass().getName().endsWith("ItemIC2Door")) {
                    doorItem = v;
                    break;
                }
            }
            if (doorItem == null) {
                dDoorI = "no ItemIC2Door field";
                return false;
            }
            int px = (int) Math.floor(player.x);
            int pz = (int) Math.floor(player.z);
            int gy = groundY(world, px - 4, pz - 4, (int) Math.floor(player.y));
            int bx = px - 4, bz = pz - 4;

            for (int dy = 0; dy < 3; dy++) {
                world.setBlockTypeData((TilePosc) new TilePos(bx, gy + dy, bz), Blocks.AIR, 0);
            }
            ItemStack stack = new ItemStack((net.minecraft.core.item.Item) doorItem, 1);

            Method use = null;
            for (Method m : doorItem.getClass().getMethods()) {
                if (!m.getName().equals("onItemUse")) continue;
                Class<?>[] pt = m.getParameterTypes();
                if (pt.length >= 7 && (pt[0] == ItemStack.class
                                || pt[0].getName().equals("net.minecraft.src.ItemStack"))) {
                    use = m;
                    break;
                }
            }
            if (use == null) {
                dDoorI = "no onItemUse on " + doorItem.getClass().getName();
                return false;
            }
            use.setAccessible(true);
            Object result;
            Field yRot = player.getClass().getField("yRot");
            float orig = yRot.getFloat(player);
            try {
                yRot.setFloat(player, 90.0f);
                Object[] args = new Object[use.getParameterTypes().length];

                Class<?> shimStack = use.getParameterTypes()[0];
                args[0] = shimStack.getConstructor(int.class, int.class).newInstance(1, 1);
                args[1] = player;
                args[2] = world;
                args[3] = bx;
                args[4] = gy - 1;
                args[5] = bz;
                args[6] = 1;
                if (args.length > 7) args[7] = 0.5f;
                if (args.length > 8) args[8] = 1.0f;
                if (args.length > 9) args[9] = 0.5f;
                result = use.invoke(doorItem, args);
            } finally {
                yRot.setFloat(player, orig);
            }
            Block lower = world.getBlockType((TilePosc) new TilePos(bx, gy, bz));
            Block upper = world.getBlockType((TilePosc) new TilePos(bx, gy + 1, bz));
            int metaL = world.getBlockData((TilePosc) new TilePos(bx, gy, bz));
            int metaU = world.getBlockData((TilePosc) new TilePos(bx, gy + 1, bz));
            boolean placed = lower != null && lower != Blocks.AIR
                            && upper != null && upper != Blocks.AIR;
            dDoorI = "ret=" + result + " lower=" + (lower == null ? "?" : lower.getClass().getSimpleName())
                            + "/" + metaL + " upper=" + (upper == null ? "?" : upper.getClass().getSimpleName())
                            + "/" + metaU;
            return placed && (metaU & 8) != 0;
        } catch (Throwable t) {
            dDoorI = "failed: " + t;
            return false;
        }
    }


    private static boolean testShiftTransfer(World world, Player player, Object mc) {
        try {
            if (machineTe == null) {


                if (maceratorPos != null) {
                    machinePos = maceratorPos;
                }
                if (machinePos == null) {
                    dShift = "no machine from TPLACE";
                    return false;
                }
                machineTe = world.getTileEntity((TilePosc) machinePos);
            }
            if (machineTe == null) {
                dShift = "machine TE null";
                return false;
            }


            Class<?> teClass = machineTe.getClass();

            Object container = null;
            try {
                container = teClass.getMethod("getGuiInventory").invoke(machineTe);
            } catch (NoSuchMethodException ignored) {
            }
            if (container == null) {

                for (Field f : teClass.getFields()) {
                    if (f.getType().isArray() && (f.getType().getComponentType() == ItemStack.class
                                    || f.getType().getComponentType().getName().equals("net.minecraft.src.ItemStack"))) {
                        container = f.get(machineTe);
                        break;
                    }
                }
            }
            if (container == null) {
                dShift = "no container on " + teClass.getSimpleName();
                return false;
            }
            machineItemStack = container;
            Object[] arr = (Object[]) container;
            Class<?> stackType = container.getClass().getComponentType();
            net.minecraft.core.item.Item pork = getItem("PORKCHOP_COOKED");

            Object rawPork = newShimStack(stackType, 320, 3, pork);
            arr[0] = rawPork;
            if (arr.length > 2) {
                arr[2] = newShimStack(stackType, 320, 5, pork);
            }

            Block btaBlock = world.getBlockType((TilePosc) machinePos);
            if (btaBlock == null) {
                dShift = "machine block gone";
                return false;
            }
            boolean interacted = btaBlock.getLogic().onInteracted(world, (TilePosc) machinePos,
                            player, Side.TOP, 0.5, 0.5);
            Object screen = mc.getClass().getField("currentScreen").get(mc);
            if (!interacted || screen == null) {
                dShift = "interacted=" + interacted + " screen=" + screen;
                return false;
            }


            Object menu = null;
            try {
                Object delegate = screen.getClass().getField("delegate").get(screen);
                Logger.info("[probe16] TSHIFT delegate=" + delegate.getClass().getName());
                menu = delegate.getClass().getField("inventorySlots").get(delegate);
            } catch (Throwable t) {
                Logger.warn("[probe16] delegate/inventorySlots lookup failed: " + t);
            }
            if (menu == null) {
                dShift = "no legacy container on " + screen.getClass().getSimpleName();
                return false;
            }
            int before = countIn(machineItemStack);

            try {
                Object cSlot2 = menu.getClass().getMethod("getSlot", int.class).invoke(menu, 2);
                Logger.info("[probe16] TSHIFT slot2=" + cSlot2 + " hasStack="
                                + (cSlot2 != null && (Boolean) cSlot2.getClass().getMethod("getHasStack").invoke(cSlot2)));
                Object invView = menu.getClass().getMethod("containerPlayerView").invoke(menu);
                Logger.info("[probe16] TSHIFT invView=" + invView
                                + (invView != null ? " player=" + invView.getClass().getField("player").get(invView) : ""));
            } catch (Throwable t) {
                Logger.warn("[probe16] TSHIFT diag failed: " + t);
            }
            Method transfer = null;
            for (String n : new String[] { "transferStackInSlot", "lb$transferStackInSlot", "shiftClick" }) {
                try {
                    transfer = menu.getClass().getMethod(n, net.minecraft.core.entity.player.Player.class, int.class);
                    break;
                } catch (NoSuchMethodException ignored) {
                }
            }
            if (transfer == null) {

                for (Method m : menu.getClass().getMethods()) {
                    Class<?>[] pt = m.getParameterTypes();
                    if (pt.length == 2 && pt[0] == net.minecraft.core.entity.player.Player.class
                                    && pt[1] == int.class && m.getReturnType() == ItemStack.class) {
                        transfer = m;
                        break;
                    }
                }
            }
            if (transfer == null) {
                dShift = "no transfer method on " + menu.getClass().getName();
                return false;
            }
            transfer.setAccessible(true);

            Object moved = transfer.invoke(menu, player, 2);
            int after = countIn(machineItemStack);

            try {
                menu.getClass().getMethod("slotClick", int.class, int.class, boolean.class,
                                net.minecraft.core.entity.player.Player.class)
                                .invoke(menu, 2, 0, Boolean.TRUE, player);
            } catch (Throwable t) {
                Logger.warn("[probe16] slotClick(shift) probe failed: " + t);
            }
            int afterClick = countIn(machineItemStack);
            Logger.info("[probe16] TSHIFT counts: before=" + before + " afterTransfer=" + after
                            + " afterSlotClick=" + afterClick);
            dShift = "moved=" + moved + " out-count " + before + " -> " + afterClick;



            return afterClick < before;
        } catch (Throwable t) {
            dShift = "failed: " + t;
            return false;
        }
    }



    private static Object newShimStack(Class<?> stackType, int legacyId, int count,
                    net.minecraft.core.item.Item coreFallback) throws Exception {
        try {
            return stackType.getConstructor(int.class, int.class).newInstance(legacyId, count);
        } catch (NoSuchMethodException ignored) {
        }
        return stackType.getConstructor(net.minecraft.core.item.Item.class, int.class)
                        .newInstance(coreFallback, count);
    }

    private static int countIn(Object container) {
        try {
            Object[] arr = (Object[]) container;
            int n = 0;
            for (Object o : arr) {
                if (o == null) continue;
                try {
                    n += o.getClass().getField("stackSize").getInt(o);
                } catch (Throwable ignored) {
                    n++;
                }
            }
            return n;
        } catch (Throwable t) {
            return -1;
        }
    }

    private static net.minecraft.core.item.Item getItem(String... names) {

        try {
            Class<?> items = Class.forName("net.minecraft.core.item.Items");
            for (Field f : items.getFields()) {
                for (String n : names) {
                    if (f.getName().equalsIgnoreCase(n)) {
                        return (net.minecraft.core.item.Item) f.get(null);
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        try {
            net.minecraft.core.item.Item[] arr = net.minecraft.core.item.Item.itemsList;
            for (int i = 0; i < arr.length && i < 600; i++) {
                if (arr[i] != null && arr[i].getDefaultStack() != null
                                && String.valueOf(arr[i].getDefaultStack()).toLowerCase().contains("porkchop")) {
                    return arr[i];
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }



    private static boolean testTrainDrop(World world, Player player) {
        try {
            ClassLoader loader = legacyLoader();
            if (loader == null) {
                dDrop = "no legacy loader";
                return false;
            }
            Class<?> locoCls = null;
            for (String n : new String[] { "EntityMinecartBis", "Train_mod_v1.21.EntityMinecartBis" }) {
                try {
                    locoCls = Class.forName(n, true, loader);
                    break;
                } catch (ClassNotFoundException ignored) {
                }
            }
            if (locoCls == null) {

                for (Class<?> c : new Class<?>[] {}) {
                }
                dDrop = "no EntityMinecartBis class found";
                return false;
            }
            int px = (int) Math.floor(player.x);
            int pz = (int) Math.floor(player.z);
            int gy = groundY(world, px - 6, pz - 6, (int) Math.floor(player.y));
            Object loco = locoCls.getConstructor(World.class, double.class, double.class,
                            double.class, int.class).newInstance(world, (double) (px - 6), (double) (gy + 1), (double) (pz - 6), 5);
            world.entityJoinedWorld((Entity) loco);

            org.joml.primitives.AABBd box = ((Entity) loco).bb;
            org.joml.primitives.AABBd grown = new org.joml.primitives.AABBd(
                            box.minX() - 8, box.minY() - 4, box.minZ() - 8,
                            box.maxX() + 8, box.maxY() + 4, box.maxZ() + 8);
            List<? extends Entity> before = new java.util.ArrayList<Entity>(
                            world.getEntitiesWithinAABB(EntityItem.class, grown));

            try {
                locoCls.getMethod("attackEntityFrom", net.minecraft.core.entity.Entity.class, int.class)
                                .invoke(loco, player, 1000);
            } catch (Throwable t) {
                dDrop = "kill failed: " + t;
                return false;
            }

            Thread.sleep(200);
            List<? extends Entity> after = world.getEntitiesWithinAABB(EntityItem.class, grown);
            int newDrops = 0;
            String foreign = null;
            for (Entity e : after) {
                if (before.contains(e)) continue;
                newDrops++;
                if (e instanceof EntityItem) {
                    net.minecraft.core.item.ItemStack s = ((EntityItem) e).item;
                    if (s != null && s.getItem() != null) {
                        String cls = s.getItem().getClass().getName();
                        if (cls.contains("ic2") || cls.contains("BlockIC2")) {
                            foreign = cls + " x" + s.stackSize;
                        }
                    }
                }
            }
            dDrop = "drops=" + newDrops + (foreign != null ? (" FOREIGN=" + foreign) : "");
            return newDrops > 0 && foreign == null;
        } catch (Throwable t) {
            dDrop = "failed: " + t;
            return false;
        }
    }

    private static Object modInstance(String simpleName) {
        for (Object o : BridgeRuntime.REGISTERED_MODS) {
            if (o != null && o.getClass().getSimpleName().equals(simpleName)) return o;
        }
        return null;
    }



    private static boolean testOvervoltageExplosion(World world, Player player) {
        try {
            TilePos boomPos = maceratorPos != null ? maceratorPos : machinePos;
            if (boomPos == null) {
                dBoom = "no machine from TPLACE";
                return false;
            }
            Object te = world.getTileEntity((TilePosc) boomPos);
            if (te == null) {
                dBoom = "machine TE null";
                return false;
            }

            Method inject = null;
            for (Method m : te.getClass().getMethods()) {
                if (!m.getName().equals("injectEnergy")) continue;
                Class<?>[] pt = m.getParameterTypes();
                if (pt.length == 2 && pt[1] == int.class) {
                    inject = m;
                    break;
                }
            }
            if (inject == null) {
                dBoom = "no injectEnergy on " + te.getClass().getSimpleName();
                return false;
            }
            inject.setAccessible(true);
            int maxInput = 32;
            try {
                maxInput = te.getClass().getField("maxInput").getInt(te);
            } catch (Throwable ignored) {
            }
            Object direction = inject.getParameterTypes()[0].getEnumConstants()[0];
            Block before = world.getBlockType((TilePosc) boomPos);

            Object left = inject.invoke(te, direction, Integer.valueOf(maxInput * 32 + 512));
            Thread.sleep(300);
            Block after = world.getBlockType((TilePosc) boomPos);
            dBoom = "maxInput=" + maxInput + " left=" + left
                            + " before=" + (before == null ? "?" : before.getClass().getSimpleName())
                            + " after=" + (after == null ? "?" : after.getClass().getSimpleName());
            return after == null || after == Blocks.AIR;
        } catch (Throwable t) {
            Throwable cause = t.getCause() != null ? t.getCause() : t;
            java.io.StringWriter sw = new java.io.StringWriter();
            cause.printStackTrace(new java.io.PrintWriter(sw));
            dBoom = "failed: " + cause + " @ " + sw.toString().split("\n")[1].trim();
            return false;
        }
    }

    private static ClassLoader legacyLoader() {
        for (Object o : BridgeRuntime.REGISTERED_MODS) {
            if (o != null && o.getClass().getSimpleName().equals("mod_Train")) {
                return o.getClass().getClassLoader();
            }
        }
        for (Object o : BridgeRuntime.REGISTERED_MODS) {
            if (o != null) return o.getClass().getClassLoader();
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
}
