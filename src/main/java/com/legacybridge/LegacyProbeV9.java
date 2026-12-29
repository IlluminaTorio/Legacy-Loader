package com.legacybridge;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

















public final class LegacyProbeV9 {

    private static boolean ran;
    private static boolean worldRequested;
    private static int phase;
    private static int wait;
    private static Object placedCablePos;
    private static Object machineGuiOpenedAt;
    private static Object itemMachinePlacedAt;
    private static boolean jetpackEquipped;
    private static int jetpackHoldTicks = 15;
    private static int jetpackGuardDumps;

    private LegacyProbeV9() {}

    public static boolean enabled() {
        return Boolean.getBoolean("legacybridge.probe9");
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
                        wn.set(cfg, "lb-probe9");
                    } catch (Throwable ignored) {
                    }
                    try {
                        String seedProp = System.getProperty("legacybridge.probe9.seed");
                        if (seedProp != null && !seedProp.trim().isEmpty()) {
                            cfg.getClass().getMethod("setNumericSeed", long.class)
                                    .invoke(cfg, Long.parseLong(seedProp.trim()));
                        }
                    } catch (Throwable ignored) {
                    }
                    mc.getClass().getMethod("createAndStartWorld",
                            Class.forName("net.minecraft.core.world.settings.WorldConfiguration")).invoke(mc, cfg);
                    Logger.info("[probe9] world creation requested");
                } catch (Throwable t) {
                    Logger.warn("[probe9] world creation failed: " + t);
                }
            }
            return;
        }
        if (!ran) {
            ran = true;
            try {
                runDiagnostics(mc, player);
                phase = 100;
                wait = 40;
            } catch (Throwable t) {
                Logger.error("[probe9] diagnostics failed", t);
            }
            return;
        }
        try {
            step(mc, player);
        } catch (Throwable t) {


            Logger.warn("[probe9] step " + phase + " failed (continuing): " + t);
            phase = nextPhase(phase);
            wait = 5;
        }
    }










    public static void preDispatch() {
        if (!enabled() || jetpackHoldTicks <= 0) return;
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

    private static int nextPhase(int cur) {
        if (cur < 105) return 105;
        if (cur < 108) return 108;
        if (cur < 110) return 110;
        if (cur < 115) return 115;
        if (cur < 120) return 120;
        if (cur < 122) return 122;
        if (cur < 124) return 124;
        if (cur < 126) return 126;
        if (cur < 130) return 130;
        if (cur < 131) return 131;
        if (cur < 136) return 136;
        if (cur < 137) return 137;
        if (cur < 138) return 138;
        if (cur < 139) return 139;
        if (cur < 142) return 142;
        if (cur < 140) return 140;
        if (cur < 145) return 145;
        if (cur < 150) return 150;
        return 0;
    }

    private static void runDiagnostics(Object mc, Object player) {
        Logger.info("[probe9] === v1.7.9 diagnostics ===");
        try { diagChainsaw(); } catch (Throwable t) { Logger.warn("[probe9] chainsaw: " + t); }
        try { diagWoodFamily(); } catch (Throwable t) { Logger.warn("[probe9] woodfamily: " + t); }
        try { diagJetpack(mc, player); } catch (Throwable t) { Logger.warn("[probe9] jetpack: " + t); }
        try { diagJetpackArmorRead(player); } catch (Throwable t) { Logger.warn("[probe9] jetpack armor: " + t); }
        try { diagCableItems(); } catch (Throwable t) { Logger.warn("[probe9] cable items: " + t); }
        try { diagRecipes(); } catch (Throwable t) { Logger.warn("[probe9] recipes: " + t); }
        try { diagMultiMeta(); } catch (Throwable t) { Logger.warn("[probe9] multimeta: " + t); }
        try { diagLeavesTint(); } catch (Throwable t) { Logger.warn("[probe9] leaves: " + t); }
        Logger.info("[probe9] === diagnostics complete, interaction flow follows ===");
    }


    private static void diagWoodFamily() {
        try {
            Class<?> blocks = Class.forName("net.minecraft.core.block.Blocks");
            String[] names = {"LOG_BIRCH", "LOG_CHERRY", "LOG_PINE", "LOG_EUCALYPTUS", "LOG_PALM",
                    "BOOKSHELF_PLANKS_OAK", "FENCE_PLANKS_OAK", "SLAB_PLANKS_OAK",
                    "DOOR_PLANKS_OAK_BOTTOM", "WORKBENCH"};
            StringBuilder sb = new StringBuilder("[probe9] shimOf identities:");
            for (String n : names) {
                try {
                    Object b = blocks.getField(n).get(null);
                    net.minecraft.src.Block shim = net.minecraft.src.Block.shimOf(
                            (net.minecraft.core.block.Block) b);
                    sb.append(" ").append(n).append("=>")
                            .append(shim == null ? "null" : shim.getClass().getSimpleName()
                                    + "[id=" + shim.legacyId
                                    + ",mat=" + (shim.blockMaterial == net.minecraft.src.Material.wood
                                            ? "WOOD" : shim.blockMaterial == net.minecraft.src.Material.leaves
                                            ? "LEAVES" : "other") + "]");
                } catch (Throwable t) {
                    sb.append(" ").append(n).append("=ERR(").append(t.getClass().getSimpleName()).append(")");
                }
            }
            Logger.info(sb.toString());


            Logger.info("[probe9] statics after material fix: planks.mat="
                    + net.minecraft.src.Block.planks.blockMaterial
                    + " workbench.mat=" + net.minecraft.src.Block.workbench.blockMaterial
                    + " fence.mat=" + net.minecraft.src.Block.fence.blockMaterial
                    + " chest.mat=" + net.minecraft.src.Block.chest.blockMaterial
                    + " leaves.mat=" + net.minecraft.src.Block.leaves.blockMaterial
                    + " (wood/leaves expected)");
        } catch (Throwable t) {
            Logger.warn("[probe9] woodfamily diag failed: " + t);
        }
    }


    private static void diagJetpackArmorRead(Object player) {
        try {
            Object jetpackShim = shimItemByClass("ItemArmorJetpack");
            if (jetpackShim == null) return;

            equipJetpack(player);

            Object view = com.legacybridge.bridge.LegacyEngineBridge.getInventoryPlayer(
                    (net.minecraft.core.entity.player.Player) player);
            Logger.info("[probe9] getInventoryPlayer -> " + view);
            if (view != null) {
                net.minecraft.src.ItemStack[] arr = com.legacybridge.bridge.LegacyEngineBridge
                        .getArmorInventory((net.minecraft.src.InventoryPlayer) view);
                net.minecraft.src.ItemStack chest = arr == null || arr.length < 3 ? null : arr[2];
                Logger.info("[probe9] legacy armor[2] = " + chest
                        + (chest != null ? " itemID=" + chest.itemID
                                + " stackSize=" + chest.stackSize
                                + " damage=" + chest.itemDamage : " (NULL - jetpack check fails!)"));
                if (chest != null) {
                    Logger.info("[probe9] chest.getItem()=" + chest.getItem()
                            + " jetpack shim=" + jetpackShim
                            + " same=" + (chest.getItem() == jetpackShim)
                            + " itemID==shiftedIndex: " + (chest.itemID == ((net.minecraft.src.Item) jetpackShim).shiftedIndex)
                            + " chest.getMaxDamage()=" + chest.getMaxDamage()
                            + " item.maxDamage=" + ((net.minecraft.src.Item) jetpackShim).maxDamage
                            + " core.getMaxDamage()=" + ((net.minecraft.src.Item) jetpackShim).toCore().getMaxDamage());
                }






                try {
                    double py = ((Number) player.getClass().getField("y").get(player)).doubleValue();
                    if (py > 90.0) {
                        Object world0 = BridgeRuntime.findMinecraftInstance()
                                .getClass().getField("currentWorld").get(
                                        BridgeRuntime.findMinecraftInstance());
                        int px0 = (int) Math.floor((Double) player.getClass().getField("x").get(player));
                        int pz0 = (int) Math.floor((Double) player.getClass().getField("z").get(player));
                        int gy = 64;
                        for (int yy = 60; yy > 8; yy--) {
                            if (isSolid(blockAt(world0, px0, yy, pz0))
                                    && isAir(blockAt(world0, px0, yy + 1, pz0))) {
                                gy = yy + 2;
                                break;
                            }
                        }
                        player.getClass().getMethod("setPos", double.class, double.class, double.class)
                                .invoke(player, px0 + 0.5, (double) gy, pz0 + 0.5);
                        syncOldPos(player, px0 + 0.5, gy, pz0 + 0.5);
                        Logger.info("[probe9] jetpack test: teleported player to y=" + gy
                                + " (was " + (int) py + ", cap 103/128)");
                    }
                } catch (Throwable t) {
                    Logger.info("[probe9] jetpack pre-teleport failed: " + t);
                }
                try {
                    Class<?> c = modClass("ic2.ItemArmorJetpack");
                    java.lang.reflect.Method use = null;
                    for (java.lang.reflect.Method m : c.getDeclaredMethods()) {
                        if (m.getName().equals("useJetpack") && m.getParameterTypes().length == 1) {
                            use = m;
                            break;
                        }
                    }
                    if (use != null) {
                        use.setAccessible(true);
                        Object ydBefore = player.getClass().getField("yd").get(player);
                        use.invoke(null, player);
                        Object ydAfter = player.getClass().getField("yd").get(player);
                        Logger.info("[probe9] useJetpack WITH armor: yd " + ydBefore + " -> " + ydAfter
                                + " (>0 = jetpack physics WORK)");
                    }
                } catch (Throwable t) {
                    Throwable cause = t.getCause() != null ? t.getCause() : t;
                    Logger.warn("[probe9] useJetpack(with armor) THREW: " + cause);
                    StackTraceElement[] st = cause.getStackTrace();
                    for (int i = 0; st != null && i < Math.min(5, st.length); i++) {
                        Logger.warn("[probe9]   at " + st[i]);
                    }
                }
            }
        } catch (Throwable t) {
            Logger.warn("[probe9] jetpack armor read failed: " + t);
        }
    }


    private static void equipJetpack(Object player) throws Exception {
        Object jetpackShim = shimItemByClass("ItemArmorJetpack");
        if (jetpackShim == null) return;
        Object core = ((net.minecraft.src.Item) jetpackShim).toCore();
        Object stack = new net.minecraft.core.item.ItemStack(
                (net.minecraft.core.item.Item) core, 1, 0);
        Object inv = player.getClass().getField("inventory").get(player);
        Object armor = inv.getClass().getField("armorInventory").get(inv);
        ((Object[]) armor)[2] = stack;
    }



    private static ClassLoader modCl() {
        ClassLoader cl = com.legacybridge.LegacyClassLoader.sharedOrNull();
        if (cl != null) return cl;
        for (Object mod : BridgeRuntime.REGISTERED_MODS) {
            if (mod != null) return mod.getClass().getClassLoader();
        }
        return LegacyProbeV9.class.getClassLoader();
    }

    private static Class<?> modClass(String name) throws ClassNotFoundException {
        return Class.forName(name, false, modCl());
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
        return null;
    }

    private static Object btaBlockOfPending(Object shimBlock) {
        for (LegacyContentRegistry.PendingBlock p : LegacyContentRegistry.blocks()) {
            if (p.shimBlock == shimBlock) return p.btaBlock;
        }
        return null;
    }



    private static void diagChainsaw() throws Exception {
        Object chainsawShim = shimItemByClass("Chainsaw");
        if (chainsawShim == null) {
            Logger.info("[probe9] chainsaw item not found");
            return;
        }

        try {
            Class<?> c = chainsawShim.getClass();
            Field f = null;
            for (Field fl : c.getDeclaredFields()) {
                if (fl.getType().isArray() && fl.getName().contains("mineable")) f = fl;
            }
            if (f == null) {
                for (Field fl : c.getSuperclass().getDeclaredFields()) {
                    if (fl.getType().isArray() && !fl.getType().getComponentType().isPrimitive()) f = fl;
                }
            }
            if (f != null) {
                f.setAccessible(true);
                Object[] mineables = (Object[]) f.get(null);
                StringBuilder sb = new StringBuilder("[probe9] chainsaw mineables (" + mineables.length + "):");
                for (Object m : mineables) {
                    sb.append(" ").append(m == null ? "null" : m.getClass().getSimpleName()
                            + "#" + System.identityHashCode(m));
                    if (m instanceof net.minecraft.src.Block) {
                        sb.append("[legacyId=").append(((net.minecraft.src.Block) m).legacyId).append("]");
                    }
                }
                Logger.info(sb.toString());
            }
        } catch (Throwable t) {
            Logger.info("[probe9] mineableBlocks read failed: " + t);
        }



        Object chainsawCore = ((net.minecraft.src.Item) chainsawShim).toCore();
        if (chainsawCore instanceof net.minecraft.core.item.Item) {
            net.minecraft.core.item.Item item = (net.minecraft.core.item.Item) chainsawCore;
            Class<?> blocks = Class.forName("net.minecraft.core.block.Blocks");
            String[] names = {"PLANKS_OAK", "LOG_OAK", "LOG_BIRCH", "LOG_CHERRY", "LOG_PINE",
                    "LOG_EUCALYPTUS", "BOOKSHELF_PLANKS_OAK", "CHEST_LEGACY", "WORKBENCH",
                    "FENCE_PLANKS_OAK", "FENCE_GATE_PLANKS_OAK", "DOOR_PLANKS_OAK_BOTTOM",
                    "SLAB_PLANKS_OAK", "LEAVES_OAK", "STONE", "DIRT"};
            StringBuilder sb = new StringBuilder("[probe9] chainsaw getStrVsBlock:");
            for (String n : names) {
                try {
                    Object b = blocks.getField(n).get(null);
                    Object st = item.getClass().getMethod("getDefaultStack").invoke(item);
                    float v = item.getStrVsBlock((net.minecraft.core.item.ItemStack) st,
                            (net.minecraft.core.block.Block) b);
                    sb.append(" ").append(n).append("=").append(v);
                } catch (Throwable t) {
                    sb.append(" ").append(n).append("=ERR(").append(t.getClass().getSimpleName()).append(")");
                }
            }
            Logger.info(sb.toString());
        }
    }



    private static void diagJetpack(Object mc, Object player) throws Exception {
        Object jetpackShim = shimItemByClass("ItemArmorJetpack");
        if (jetpackShim == null) {

            for (LegacyContentRegistry.PendingItem p : LegacyContentRegistry.items()) {
                if (p.shimItem != null && p.shimItem.getClass().getName().contains("Jetpack")) {
                    jetpackShim = p.shimItem;
                    break;
                }
            }
        }
        Logger.info("[probe9] jetpack shim=" + (jetpackShim == null ? "null" : jetpackShim.getClass().getName()));


        try {
            Class<?> c = modClass("ic2.ItemArmorJetpack");
            Method use = null;
            for (Method m : c.getDeclaredMethods()) {
                if (m.getName().equals("useJetpack") && m.getParameterTypes().length == 1) {
                    use = m;
                    break;
                }
            }
            if (use != null) {
                use.setAccessible(true);
                double before = ((Number) player.getClass().getField("y").get(player)).doubleValue();
                try {
                    use.invoke(null, player);
                    Logger.info("[probe9] useJetpack direct invoke OK");
                } catch (Throwable t) {
                    Throwable cause = t.getCause() != null ? t.getCause() : t;
                    Logger.warn("[probe9] useJetpack THREW: " + cause);
                    StackTraceElement[] st = cause.getStackTrace();
                    for (int i = 0; st != null && i < Math.min(6, st.length); i++) {
                        Logger.warn("[probe9]   at " + st[i]);
                    }
                }
                double after = ((Number) player.getClass().getField("y").get(player)).doubleValue();
                Logger.info("[probe9] player.y " + before + " -> " + after);
            } else {
                Logger.info("[probe9] useJetpack method not found on " + c.getName());
            }
        } catch (Throwable t) {
            Logger.warn("[probe9] jetpack direct test failed: " + t);
        }


        try {
            Class<?> modIc2 = modClass("mod_IC2");
            Method tick = null;
            for (Method m : modIc2.getDeclaredMethods()) {
                if (m.getName().equals("OnTickInGame") && m.getParameterTypes().length == 1) {
                    tick = m;
                    break;
                }
            }
            if (tick != null) {
                tick.setAccessible(true);
                tick.invoke(modIc2.getDeclaredConstructor().newInstance(), mc);
                Logger.info("[probe9] OnTickInGame direct invoke OK (throwaway instance)");
            }
        } catch (Throwable t) {
            Throwable cause = t.getCause() != null ? t.getCause() : t;
            Logger.warn("[probe9] OnTickInGame direct THREW: " + cause);
            StackTraceElement[] st = cause.getStackTrace();
            for (int i = 0; st != null && i < Math.min(6, st.length); i++) {
                Logger.warn("[probe9]   at " + st[i]);
            }
        }

        try {
            Field jump = findField(player.getClass(), "isJumping");
            Logger.info("[probe9] player.isJumping field=" + (jump == null ? "MISSING" : "present")
                    + " value=" + (jump != null ? jump.get(player) : "?"));
        } catch (Throwable t) {
            Logger.info("[probe9] isJumping probe failed: " + t);
        }
    }



    private static void dumpPlayerState(Object player, String tag) {
        try {
            Object mc = BridgeRuntime.findMinecraftInstance();
            Object world = mc.getClass().getField("currentWorld").get(mc);
            Object screen = null;
            try {
                screen = mc.getClass().getField("currentScreen").get(mc);
            } catch (Throwable ignored) {
            }
            boolean dead = false;
            boolean removed = false;
            try {
                dead = (Boolean) player.getClass().getField("dead").get(player);
            } catch (Throwable ignored) {
            }
            try {
                removed = (Boolean) player.getClass().getField("removed").get(player);
            } catch (Throwable ignored) {
            }
            int health = -1;
            try {
                Object h = player.getClass().getMethod("getHealth").invoke(player);
                health = ((Number) h).intValue();
            } catch (Throwable ignored) {
            }
            long worldTime = -1;
            try {
                Object wi = world.getClass().getMethod("getWorldInfo").invoke(world);
                worldTime = ((Number) wi.getClass().getMethod("getWorldTime").invoke(wi)).longValue();
            } catch (Throwable ignored) {
            }
            boolean sleeping = false;
            try {
                sleeping = (Boolean) player.getClass().getMethod("isSleeping").invoke(player);
            } catch (Throwable ignored) {
            }
            double motionY = ((Number) player.getClass().getField("yd").get(player)).doubleValue();
            double py = ((Number) player.getClass().getField("y").get(player)).doubleValue();
            Logger.info("[probe9] player state [" + tag + "]: y=" + String.format("%.1f", py)
                    + " motionY=" + String.format("%.3f", motionY)
                    + " dead=" + dead + " removed=" + removed + " health=" + health + " sleeping=" + sleeping
                    + " screen=" + (screen == null ? "null" : screen.getClass().getSimpleName())
                    + " worldTime=" + worldTime
                    + (removed ? "  <- REMOVED FROM TICK LIST (spawn above height limit?)" : ""));
        } catch (Throwable t) {
            Logger.info("[probe9] player state dump failed: " + t);
        }
    }


    private static void dumpJetpackGuards(Object player) {
        try {
            double px = ((Number) player.getClass().getField("x").get(player)).doubleValue();
            double py = ((Number) player.getClass().getField("y").get(player)).doubleValue();
            double motionY = ((Number) player.getClass().getField("yd").get(player)).doubleValue();
            boolean inWater = false;
            try {
                inWater = (Boolean) player.getClass().getMethod("isInWater").invoke(player);
            } catch (Throwable ignored) {
            }
            Field jump = findField(player.getClass(), "isJumping");
            boolean isJumping = jump != null && (Boolean) jump.get(player);
            String armorDesc = "none";
            try {
                Object view = com.legacybridge.bridge.LegacyEngineBridge.getInventoryPlayer(
                        (net.minecraft.core.entity.player.Player) player);
                net.minecraft.src.ItemStack[] arr = com.legacybridge.bridge.LegacyEngineBridge
                        .getArmorInventory((net.minecraft.src.InventoryPlayer) view);
                net.minecraft.src.ItemStack chest = arr == null || arr.length < 3 ? null : arr[2];
                if (chest != null) armorDesc = "id" + chest.itemID + "dmg" + chest.itemDamage;
            } catch (Throwable t) {
                armorDesc = "ERR " + t.getClass().getSimpleName();
            }
            Logger.info("[probe9] jetpack guards: pos=" + String.format("%.1f/%.1f", px, py)
                    + " inWater=" + inWater + " isJumping=" + isJumping
                    + " armor=" + armorDesc + " motionY=" + String.format("%.3f", motionY));
        } catch (Throwable t) {
            Logger.info("[probe9] guard dump failed: " + t);
        }
    }



    private static void diagCableItems() throws Exception {
        Object cableShim = shimItemByClass("ItemCable");
        if (cableShim == null) {
            Logger.info("[probe9] ItemCable shim not found");
            return;
        }
        Logger.info("[probe9] itemCable shim=" + cableShim.getClass().getName()
                + " core=" + ((net.minecraft.src.Item) cableShim).toCore().getClass().getName());

        StringBuilder sb = new StringBuilder("[probe9] cable icons by damage:");
        try {
            Method icon = null;
            for (Method m : cableShim.getClass().getMethods()) {
                Class<?>[] pt = m.getParameterTypes();
                if (pt.length == 1 && pt[0] == int.class && m.getReturnType() == int.class
                        && (m.getName().equals("getIconFromDamage") || m.getName().equals("a"))) {
                    icon = m;
                    break;
                }
            }
            if (icon != null) {
                for (int dmg = 0; dmg < 11; dmg++) {
                    sb.append(" ").append(dmg).append("->").append(icon.invoke(cableShim, dmg));
                }
            } else {
                sb.append(" (no icon method)");
            }
        } catch (Throwable t) {
            sb.append(" ERR ").append(t);
        }
        Logger.info(sb.toString());
    }



    private static void diagRecipes() throws Exception {
        Class<?> recipesClass = Class.forName("net.minecraft.core.data.registry.recipe.RecipeRegistry");
        Object registry = Class.forName("net.minecraft.core.data.registry.Registries")
                .getField("RECIPES").get(null);
        Object group = recipesClass.getField("WORKBENCH").get(registry);
        Object all = group.getClass().getMethod("getAllRecipes").invoke(group);
        List<String> wanted = new ArrayList<String>();

        String[] keys = {"drill", "chainsaw", "laser", "wrench", "cutter", "cable", "circuit",
                "battery", "fuel_can", "jetpack", "batpack", "saber"};
        int ic2 = 0;
        if (all instanceof List) {
            for (Object e : (List<?>) all) {
                try {
                    Object out = e.getClass().getMethod("getOutput").invoke(e);
                    String s = String.valueOf(out);
                    if (s.contains("ic2")) {
                        ic2++;
                        for (String k : keys) {
                            if (s.toLowerCase().contains(k)) wanted.add(s + "  <-  " + e.getClass().getSimpleName());
                        }
                    }
                } catch (Throwable ignored) {
                }
            }
        }
        Logger.info("[probe9] WORKBENCH recipes with ic2 output: " + ic2);
        for (String w : wanted) Logger.info("[probe9]   recipe: " + w);


    }



    private static void diagMultiMeta() {
        String[] frags = {"BlockMachine", "BlockMetal", "BlockElectric", "BlockGenerator", "BlockCable"};
        for (String frag : frags) {
            Object shim = shimBlockByClass(frag);
            if (shim == null) {
                Logger.info("[probe9] " + frag + ": not found");
                continue;
            }
            StringBuilder sb = new StringBuilder("[probe9] " + frag + " textures (side,meta):");
            try {
                Method m = shim.getClass().getMethod("getBlockTextureFromSideAndMetadata", int.class, int.class);
                for (int meta = 0; meta < 6; meta++) {
                    sb.append(" m").append(meta).append("=[");
                    for (int side = 0; side < 6; side++) {
                        sb.append(m.invoke(shim, side, meta)).append(side < 5 ? "," : "]");
                    }
                }
            } catch (Throwable t) {
                sb.append(" ERR ").append(t);
            }
            Logger.info(sb.toString());
        }
    }



    private static void diagLeavesTint() {
        Object leaves = shimBlockByClass("RubLeaves");
        if (leaves == null) {
            Logger.info("[probe9] RubLeaves shim not found");
            return;
        }
        try {
            Object mc = BridgeRuntime.findMinecraftInstance();
            Object world = mc.getClass().getField("currentWorld").get(mc);
            Object player = mc.getClass().getField("thePlayer").get(mc);
            int px = (int) Math.round((Double) player.getClass().getField("x").get(player));
            int py = (int) Math.round((Double) player.getClass().getField("y").get(player)) + 2;
            int pz = (int) Math.round((Double) player.getClass().getField("z").get(player));
            int color = ((net.minecraft.src.Block) leaves).colorMultiplier(
                    (net.minecraft.src.IBlockAccess) world, px, py, pz);
            Logger.info("[probe9] RubLeaves colorMultiplier(world) = 0x" + Integer.toHexString(color)
                    + " (white/ffffff = gray leaves bug)");
            Class<?> dCls = Class.forName("net.minecraft.client.render.block.color.BlockColorDispatcher");
            Object d = dCls.getMethod("getInstance").invoke(null);
            Object handle = LegacyIdMap.blockHandleById(((net.minecraft.src.Block) leaves).legacyId);
            Object dispatch = dCls.getMethod("getDispatch", Object.class).invoke(d, handle);
            Logger.info("[probe9] RubLeaves BlockColor dispatch=" + dispatch);
        } catch (Throwable t) {
            Logger.info("[probe9] leaves tint probe failed: " + t);
        }
    }









    private static void step(Object mc, Object player) throws Exception {
        Object world = mc.getClass().getField("currentWorld").get(mc);
        if (world == null) return;
        if (wait > 0) { wait--; return; }
        int px = (int) Math.floor((Double) player.getClass().getField("x").get(player));
        int py = (int) Math.floor((Double) player.getClass().getField("y").get(player));
        int pz = (int) Math.floor((Double) player.getClass().getField("z").get(player));
        switch (phase) {
            case 100: {




                try {
                    boolean removed = (Boolean) player.getClass().getField("removed").get(player);
                    if (removed) {
                        Logger.warn("[probe9] player was REMOVED from the tick list"
                                + " (spawn at y=" + py + " >= height limit) - reviving");
                        player.getClass().getField("removed").set(player, Boolean.FALSE);
                        player.getClass().getField("dead").set(player, Boolean.FALSE);


                        player.getClass().getMethod("setPos", double.class, double.class, double.class)
                                .invoke(player, px + 0.5, 64.0, pz + 0.5);
                        try {
                            world.getClass().getMethod("spawnEntityInWorld",
                                    Class.forName("net.minecraft.core.entity.Entity"))
                                    .invoke(world, player);
                            Logger.info("[probe9] player re-added via spawnEntityInWorld");
                        } catch (Throwable t) {
                            Logger.info("[probe9] spawnEntityInWorld failed: " + t);
                        }
                    }
                } catch (Throwable t) {
                    Logger.info("[probe9] removed-check failed: " + t);
                }




                surfaceLift(world, player);
                int tx = -1, ty = -1, tz = -1;
                outer:
                for (int dy = 4; dy >= -24; dy--) {
                    for (int dx = 1; dx <= 6; dx++) {
                        for (int dz = -3; dz <= 3; dz++) {
                            int cx = px + dx, cy = py + dy, cz = pz + dz;
                            if (isSolid(blockAt(world, cx, cy, cz))
                                    && isAir(blockAt(world, cx, cy + 1, cz))
                                    && isAir(blockAt(world, cx, cy + 2, cz))) {
                                tx = cx; ty = cy + 1; tz = cz;
                                break outer;
                            }
                        }
                    }
                }
                Object cableShim = shimItemByClass("ItemCable");
                Object core = cableShim != null ? ((net.minecraft.src.Item) cableShim).toCore() : null;
                if (cableShim == null || core == null) {
                    Logger.info("[probe9] ItemCable not found - skipping cable test");
                } else if (ty < 0) {
                    Logger.info("[probe9] no air target found for cable test");
                } else {
                    net.minecraft.core.item.ItemStack stack = new net.minecraft.core.item.ItemStack(
                            (net.minecraft.core.item.Item) core, 1, 0);
                    Object view = com.legacybridge.LegacyCompat.stackOf(stack);

                    boolean r = ((net.minecraft.src.Item) cableShim).onItemUse(
                            (net.minecraft.src.ItemStack) view,
                            (net.minecraft.core.entity.player.Player) player,
                            (net.minecraft.core.world.World) world, tx, ty - 1, tz, 1, 0.5f, 0.5f);
                    Logger.info("[probe9] cable onItemUse(air target " + tx + "/" + ty + "/" + tz + ") -> " + r);
                    placedCablePos = new int[]{tx, ty, tz};
                }
                phase = 105;
                wait = 5;
                break;
            }
            case 105: {
                if (placedCablePos instanceof int[]) {
                    int[] p = (int[]) placedCablePos;
                    Object at = blockAt(world, p[0], p[1], p[2]);
                    Logger.info("[probe9] cable placed block now = " + at
                            + (isAir(at) ? " (AIR - VANISHED!)" : " (PERSISTS - bug 1 fixed)"));
                    Object at2 = blockAt(world, p[0], p[1] + 1, p[2]);
                    Object at3 = blockAt(world, p[0], p[1] - 1, p[2]);
                    Logger.info("[probe9] cable vicinity: +1=" + at2 + " -1=" + at3);
                }
                phase = 108;
                wait = 2;
                break;
            }
            case 108: {




                Object machineItem = shimItemByClass("ItemMachine");
                if (machineItem != null) {
                    int tx = -1, ty = -1, tz = -1;
                    outer:
                    for (int dy = 2; dy >= -12; dy--) {
                        for (int dx = 2; dx <= 5; dx++) {
                            for (int dz = -2; dz <= 2; dz++) {
                                int cx = px + dx, cy = py + dy, cz = pz + dz;
                                if (isSolid(blockAt(world, cx, cy, cz))
                                        && isAir(blockAt(world, cx, cy + 1, cz))
                                        && isAir(blockAt(world, cx, cy + 2, cz))) {
                                    tx = cx; ty = cy + 1; tz = cz;
                                    break outer;
                                }
                            }
                        }
                    }
                    if (ty < 0) {
                        Logger.info("[probe9] no air target for ItemMachine test");
                    } else {
                        Object core = ((net.minecraft.src.Item) machineItem).toCore();
                        net.minecraft.core.item.ItemStack stack = new net.minecraft.core.item.ItemStack(
                                (net.minecraft.core.item.Item) core, 1, 3);
                        Object view = com.legacybridge.LegacyCompat.stackOf(stack);
                        boolean r = ((net.minecraft.src.Item) machineItem).onItemUse(
                                (net.minecraft.src.ItemStack) view,
                                (net.minecraft.core.entity.player.Player) player,
                                (net.minecraft.core.world.World) world, tx, ty - 1, tz, 1, 0.5f, 0.5f);
                        Logger.info("[probe9] ItemMachine(macerator) onItemUse -> " + r
                                + " at " + tx + "/" + ty + "/" + tz);
                        itemMachinePlacedAt = new int[]{tx, ty, tz};
                    }
                } else {
                    Logger.info("[probe9] ItemMachine item not found");
                }
                phase = 110;
                wait = 5;
                break;
            }
            case 110: {
                if (itemMachinePlacedAt instanceof int[]) {
                    int[] p = (int[]) itemMachinePlacedAt;
                    Object at = blockAt(world, p[0], p[1], p[2]);
                    int meta = blockMetaAt(world, p[0], p[1], p[2]);
                    Logger.info("[probe9] item-placed machine block = " + at + " meta=" + meta
                            + " (expect ic2 machine, meta 3)");
                    Object te = null;
                    try {
                        Object pos = Class.forName("net.minecraft.core.world.pos.TilePos")
                                .getConstructor(int.class, int.class, int.class)
                                .newInstance(p[0], p[1], p[2]);
                        for (Method m : world.getClass().getMethods()) {
                            if (m.getName().equals("getBlockTileEntity") && m.getParameterCount() == 1) {
                                te = m.invoke(world, pos);
                                break;
                            }
                        }
                    } catch (Throwable ignored) {
                    }
                    Logger.info("[probe9] item-placed machine TE = " + te
                            + (te == null ? " (NULL - GUI would freeze!)" : " (TileEntityMachine - GUI safe)"));
                }

                try {
                    Object genShim = shimBlockByClass("BlockGenerator");
                    Object genBta = genShim != null ? btaBlockOfPending(genShim) : null;
                    if (genBta != null) {
                        setBlock(world, genBta, px + 2, py - 1, pz + 2, 0);
                        Logger.info("[probe9] generator (meta 0) placed at " + (px + 2) + "/" + (py - 1) + "/" + (pz + 2));
                    }
                } catch (Throwable t) {
                    Logger.info("[probe9] generator placement failed: " + t);
                }
                phase = 115;
                wait = 5;
                break;
            }
            case 115: {



                Object machineShim = shimBlockByClass("BlockMachine");
                int mx = -1, my = -1, mz = -1;
                if (itemMachinePlacedAt instanceof int[]) {
                    int[] p = (int[]) itemMachinePlacedAt;
                    mx = p[0]; my = p[1]; mz = p[2];
                }
                if (mx < 0) {
                    Logger.info("[probe9] no machine for GUI test - using setBlock fallback");
                    Object bta = machineShim != null ? btaBlockOfPending(machineShim) : null;
                    if (bta != null) {
                        setBlock(world, bta, px + 2, py, pz, 3);
                        mx = px + 2; my = py; mz = pz;
                    }
                }
                machineGuiOpenedAt = new int[]{mx, my, mz};
                engineRightClick(mc, player, world, mx, my, mz, "macerator");
                phase = 120;
                wait = 100;
                break;
            }
            case 120: {
                Logger.info("[probe9] macerator GUI: 100 ticks ticked, NO FREEZE - closing");
                verifyMachineAfterGui(world, "macerator", 3);
                shot("probe9_machine_gui");
                closeScreen(mc);
                phase = 122;
                wait = 10;
                break;
            }
            case 122: {

                int[] mp = (int[]) machineGuiOpenedAt;
                try {
                    Object machineShim = shimBlockByClass("BlockMachine");
                    Object bta = machineShim != null ? btaBlockOfPending(machineShim) : null;
                    if (bta != null && mp != null) {
                        setBlock(world, bta, mp[0], mp[1], mp[2], 1);
                    }
                } catch (Throwable ignored) {
                }
                int[] mp2 = (int[]) machineGuiOpenedAt;
                if (mp2 != null) engineRightClick(mc, player, world, mp2[0], mp2[1], mp2[2], "iron furnace");
                phase = 124;
                wait = 40;
                break;
            }
            case 124: {
                Logger.info("[probe9] iron furnace GUI: 40 ticks ticked, NO FREEZE - closing");
                closeScreen(mc);
                phase = 126;
                wait = 10;
                break;
            }
            case 126: {

                engineRightClick(mc, player, world, px + 2, py - 1, pz + 2, "generator");
                phase = 128;
                wait = 40;
                break;
            }
            case 128: {
                Logger.info("[probe9] generator GUI: 40 ticks ticked, NO FREEZE");
                shot("probe9_generator_gui");
                closeScreen(mc);
                phase = 130;
                wait = 10;
                break;
            }
            case 130: {




                surfaceLift(world, player);
                try {
                    int surf = topSolidY(world, px, pz);
                    setPosSynced(player, px + 0.5, (double) (surf + 12), pz + 0.5);
                    Logger.info("[probe9] jetpack CONTROL: player at " + px + "/" + (surf + 12) + "/" + pz
                            + " (no armor, expecting free fall)");
                } catch (Throwable t) {
                    Logger.info("[probe9] jetpack control teleport failed: " + t);
                }
                jetpackHoldTicks = 0;
                phase = 131;
                wait = 25;
                break;
            }
            case 131: {
                dumpPlayerState(player, "control (no armor, mid-air)");
                if (!jetpackEquipped) {
                    jetpackEquipped = true;
                    try {
                        equipJetpack(player);
                        Logger.info("[probe9] jetpack equipped for live test");
                    } catch (Throwable t) {
                        Logger.info("[probe9] jetpack equip failed: " + t);
                    }
                }
                jetpackHoldTicks = 15;
                jetpackGuardDumps = 0;
                phase = 136;
                wait = 10;
                break;
            }
            case 136: {


                if (jetpackHoldTicks > 0) {
                    jetpackHoldTicks--;
                    if (jetpackGuardDumps++ < 8 || jetpackGuardDumps % 5 == 0) {
                        dumpJetpackGuards(player);
                    }
                    wait = 1;
                    break;
                }
                double v = ((Number) player.getClass().getField("yd").get(player)).doubleValue();
                Logger.info("[probe9] live jetpack: player motionY after held jump = " + v
                        + " (>0 = thrust WORKS through the real tick pipeline)");
                dumpPlayerState(player, "after jetpack hold");
                phase = 137;
                break;
            }
            case 137: {

                forceDay(world);
                lookSouth(player);
                spawnLegacyEntity(mc, world, player, "ic2.EntityDynamite",
                        px + 0.5, py + 1.2, pz + 3.5, 100);
                phase = 138;
                wait = 4;
                break;
            }
            case 138: {
                shot("probe9_dynamite_a");
                phase = 139;
                wait = 8;
                break;
            }
            case 139: {
                shot("probe9_dynamite_b");



                lookSouth(player);
                spawnLegacyEntity(mc, world, player, "ic2.EntityMiningLaser",
                        px + 0.5, py + 1.2, pz + 10.5, -1);
                phase = 142;
                wait = 4;
                break;
            }
            case 142: {
                shot("probe9_laser_a");
                phase = 140;
                wait = 10;
                break;
            }
            case 140: {





                forceDay(world);
                try {
                    Object machineShim = shimBlockByClass("BlockMachine");
                    Object metalShim = shimBlockByClass("BlockMetal");
                    Object electricShim = shimBlockByClass("BlockElectric");
                    Object cableShim = shimBlockByClass("BlockCable");
                    Object leavesShim = shimBlockByClass("RubLeaves");




                    int gy = topSolidY(world, px, pz);
                    int col = 0;
                    if (machineShim != null) {
                        for (int meta = 0; meta <= 5; meta++) {
                            setBlock(world, btaBlockOfPending(machineShim), px - 5 + col, gy + 1, pz - 5, meta);
                            col++;
                        }
                    }
                    if (metalShim != null) {
                        for (int meta = 0; meta <= 3; meta++) {
                            setBlock(world, btaBlockOfPending(metalShim), px - 5 + col, gy + 1, pz - 5, meta);
                            col++;
                        }
                    }
                    if (electricShim != null) {
                        for (int meta = 0; meta <= 2; meta++) {
                            setBlock(world, btaBlockOfPending(electricShim), px - 5 + col, gy + 1, pz - 5, meta);
                            col++;
                        }
                    }
                    if (leavesShim != null) {
                        setBlock(world, btaBlockOfPending(leavesShim), px - 5 + col, gy + 1, pz - 5, 0);
                        col++;
                    }
                    if (cableShim != null) {
                        setBlock(world, btaBlockOfPending(cableShim), px - 5 + col, gy + 1, pz - 5, 0);
                        col++;
                    }

                    try {
                        Object glow = Class.forName("net.minecraft.core.block.Blocks")
                                .getField("GLOWSTONE").get(null);
                        setBlock(world, glow, px + 1, gy + 3, pz + 1, 0);
                    } catch (Throwable ignored) {
                    }



                    setPosSynced(player, px + 2.5, (double) (gy + 2), pz + 4.5);
                    lookAtBlock(player, px + 2.5, gy + 1.5, pz - 5);
                    Logger.info("[probe9] showcase built: " + col + " blocks at y=" + (gy + 1)
                            + " (machines m0-5, metals m0-3, electric m0-2, leaves, cable), camera aimed");
                } catch (Throwable t) {
                    Logger.info("[probe9] showcase build failed: " + t);
                }
                phase = 141;
                wait = 60;
                break;
            }
            case 141: {



                verifyShowcaseModels(world, px, pz - 5);
                shot("probe9_showcase");
                phase = 145;
                wait = 10;
                break;
            }
            case 145: {
                diagTmbData();
                phase = 150;
                wait = 5;
                break;
            }
            case 150: {
                shot("probe9_final");

                surfaceLift(world, player);
                Logger.info("[probe9] === probe9 flow complete ===");
                phase = 0;
                break;
            }
            default:
                break;
        }
    }










    private static void verifyShowcaseModels(Object world, int px, int pz) {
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
            java.lang.reflect.Method getModel = null;



            int distinct = 0, total = 0;
            int wallY = -1;
            for (int dy = 66; dy >= 54 && wallY < 0; dy--) {
                for (int dx = -6; dx <= 10; dx++) {
                    Object at = blockAt(world, px + dx, dy, pz);
                    if (at != null && String.valueOf(at).contains("ic2")) { wallY = dy; break; }
                }
            }
            if (wallY < 0) {
                Logger.info("[probe9] showcase model verify: no ic2 wall row found at z=" + pz);
                return;
            }
            for (int dx = -6; dx <= 10; dx++) {
                Object at = blockAt(world, px + dx, wallY, pz);
                if (at == null || isAir(at)) continue;
                String s = String.valueOf(at);
                if (!s.contains("ic2")) continue;
                int meta = blockMetaAt(world, px + dx, wallY, pz);
                try {
                    if (getDisp != null) {
                        Object model = getDisp.invoke(disp, at);
                        if (model != null) {
                            for (Method m2 : model.getClass().getMethods()) {
                                if (m2.getName().equals("getModelFromData") && m2.getParameterCount() == 1) {
                                    getModel = m2;
                                    break;
                                }
                            }
                            if (getModel != null) {
                                Object m0 = getModel.invoke(model, 0);
                                Object mm = getModel.invoke(model, meta);
                                total++;
                                if (mm != null && !mm.equals(m0)) distinct++;
                            }
                        }
                    }
                } catch (Throwable ignored) {
                }
            }
            Logger.info("[probe9] showcase model dispatch: " + distinct + "/" + total
                    + " ic2 blocks resolve a META-SPECIFIC model (>=10 expected: 6 machines"
                    + " + 3 metals + 2 electric + cable share base) - bug 4 "
                    + (distinct >= 10 ? "FIXED (per-meta models active)" : "CHECK"));
        } catch (Throwable t) {
            Logger.info("[probe9] showcase model verify failed: " + t);
        }
    }


    private static void engineRightClick(Object mc, Object player, Object world,
                                          int x, int y, int z, String what) {
        try {
            Object pc = mc.getClass().getField("playerController").get(mc);
            Object pos = Class.forName("net.minecraft.core.world.pos.TilePos")
                    .getConstructor(int.class, int.class, int.class).newInstance(x, y, z);
            Object side = Class.forName("net.minecraft.core.util.helper.Side")
                    .getField("WEST").get(null);
            boolean r = (Boolean) pc.getClass().getMethod("useOrPlaceItemStackOnTile",
                    Class.forName("net.minecraft.core.entity.player.Player"),
                    Class.forName("net.minecraft.core.world.World"),
                    Class.forName("net.minecraft.core.item.ItemStack"),
                    Class.forName("net.minecraft.core.world.pos.TilePosc"),
                    Class.forName("net.minecraft.core.util.helper.Side"),
                    double.class, double.class)
                    .invoke(pc, player, world, null, pos, side,
                            Double.valueOf(0.5), Double.valueOf(0.5));
            Logger.info("[probe9] ENGINE right-click on " + what + " -> " + r
                    + " - GUI should now be open through the real pipeline");
        } catch (Throwable t) {
            Logger.info("[probe9] engine right-click on " + what + " failed: " + t);
        }
    }

    private static void verifyMachineAfterGui(Object world, String what, int expectMeta) {
        try {
            int[] mp = (int[]) machineGuiOpenedAt;
            if (mp == null) return;
            Object b = blockAt(world, mp[0], mp[1], mp[2]);
            int meta = blockMetaAt(world, mp[0], mp[1], mp[2]);
            Logger.info("[probe9] " + what + " block after GUI = " + b + " meta=" + meta
                    + " (expect " + expectMeta + ")");
        } catch (Throwable t) {
            Logger.info("[probe9] verify after GUI failed: " + t);
        }
    }

    private static void closeScreen(Object mc) {
        try {
            mc.getClass().getMethod("displayScreen",
                    Class.forName("net.minecraft.client.gui.Screen")).invoke(mc, (Object) null);
        } catch (Throwable ignored) {
        }
    }


    private static void lookAtBlock(Object player, double tx, double ty, double tz) {
        try {
            double px = ((Number) player.getClass().getField("x").get(player)).doubleValue();
            double py = ((Number) player.getClass().getField("y").get(player)).doubleValue() + 1.62;
            double pz = ((Number) player.getClass().getField("z").get(player)).doubleValue();
            double dx = tx - px, dy = ty - py, dz = tz - pz;
            float yaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
            float hDist = (float) Math.sqrt(dx * dx + dz * dz);
            float pitch = (float) -Math.toDegrees(Math.atan2(dy, hDist));
            setRot(player, yaw, pitch);
        } catch (Throwable t) {
            Logger.info("[probe9] lookAt failed: " + t);
        }
    }


    private static void lookSouth(Object player) {
        setRot(player, 0.0f, 5.0f);
    }

    private static void setRot(Object player, float yaw, float pitch) {
        try {
            for (String n : new String[]{"yRot", "yRotO"}) {
                Field f = findField(player.getClass(), n);
                if (f != null) f.setFloat(player, yaw);
            }
            for (String n : new String[]{"xRot", "xRotO"}) {
                Field f = findField(player.getClass(), n);
                if (f != null) f.setFloat(player, pitch);
            }
        } catch (Throwable t) {
            Logger.info("[probe9] setRot failed: " + t);
        }
    }





    private static void surfaceLift(Object world, Object player) {
        try {
            int px = (int) Math.floor((Double) player.getClass().getField("x").get(player));
            int pz = (int) Math.floor((Double) player.getClass().getField("z").get(player));
            int surf = topSolidY(world, px, pz);
            setPosSynced(player, px + 0.5, (double) (surf + 1), pz + 0.5);
            Logger.info("[probe9] surface lift: player -> " + px + "/" + (surf + 1) + "/" + pz);
        } catch (Throwable t) {
            Logger.info("[probe9] surface lift failed: " + t);
        }
    }


    private static void setPosSynced(Object player, double x, double y, double z) throws Exception {
        player.getClass().getMethod("setPos", double.class, double.class, double.class)
                .invoke(player, x, y, z);
        try {
            Field xo = findField(player.getClass(), "xo");
            Field yo = findField(player.getClass(), "yo");
            Field zo = findField(player.getClass(), "zo");
            Field xf = findField(player.getClass(), "x");
            Field yf = findField(player.getClass(), "y");
            Field zf = findField(player.getClass(), "z");
            if (xo != null && xf != null) xo.set(player, xf.get(player));
            if (yo != null && yf != null) yo.set(player, yf.get(player));
            if (zo != null && zf != null) zo.set(player, zf.get(player));
        } catch (Throwable ignored) {
        }
        try {
            Field fd = findField(player.getClass(), "fallDistance");
            if (fd != null) fd.setFloat(player, 0.0f);
        } catch (Throwable ignored) {
        }
    }



    private static void forceDay(Object world) {
        try {
            world.getClass().getMethod("setWorldTime", long.class)
                    .invoke(world, Long.valueOf(6000L));
        } catch (Throwable t) {
            Logger.info("[probe9] setWorldTime failed: " + t);
        }
    }


    private static void syncOldPos(Object player, double x, double y, double z) {
        try {
            Field xo = findField(player.getClass(), "xo");
            Field yo = findField(player.getClass(), "yo");
            Field zo = findField(player.getClass(), "zo");
            if (xo != null) xo.set(player, x);
            if (yo != null) yo.set(player, y);
            if (zo != null) zo.set(player, z);
        } catch (Throwable ignored) {
        }
    }


    private static int topSolidY(Object world, int x, int z) {
        try {
            for (int y = 120; y > 8; y--) {
                if (isSolid(blockAt(world, x, y, z))
                        && isAir(blockAt(world, x, y + 1, z))
                        && isAir(blockAt(world, x, y + 2, z))) {
                    return y;
                }
            }
        } catch (Throwable ignored) {
        }
        return 64;
    }









    private static void diagTmbData() {
        try {
            Object[] itemsList = (Object[]) Class.forName("net.minecraft.core.item.Item")
                    .getField("itemsList").get(null);
            int ic2 = 0, moreores = 0, nulls = 0;
            StringBuilder sample = new StringBuilder();
            for (Object it : itemsList) {
                if (it == null) { nulls++; continue; }
                String s = String.valueOf(it);
                if (s.contains("ic2")) {
                    ic2++;
                    if (sample.length() < 220) sample.append(" ").append(s);
                } else if (s.contains("moreores")) {
                    moreores++;
                }
            }
            Logger.info("[probe9] TMB data: itemsList ic2=" + ic2 + " moreores=" + moreores
                    + " (total slots " + itemsList.length + ", empty " + nulls + ")");
            Logger.info("[probe9] TMB sample items:" + sample);



            Class<?> recipesClass = Class.forName("net.minecraft.core.data.registry.recipe.RecipeRegistry");
            Object registry = Class.forName("net.minecraft.core.data.registry.Registries")
                    .getField("RECIPES").get(null);
            Object group = recipesClass.getField("WORKBENCH").get(registry);
            Object all = group.getClass().getMethod("getAllRecipes").invoke(group);
            String[] wanted = {"item_tool_drill", "item_tool_d_drill", "item_tool_chainsaw",
                    "item_tool_mining_laser", "item_armor_jetpack", "item_tool_wrench",
                    "copper_cable"};
            if (all instanceof List) {
                for (String w : wanted) {
                    int found = 0;
                    for (Object e : (List<?>) all) {
                        try {
                            Object out = e.getClass().getMethod("getOutput").invoke(e);
                            if (String.valueOf(out).contains(w)) found++;
                        } catch (Throwable ignored) {
                        }
                    }
                    Logger.info("[probe9] TMB recipe lookup '" + w + "': " + found
                            + " recipe(s) found" + (found == 0 ? "  <- TMI/TMB WOULD SHOW NOTHING" : ""));
                }
            }
        } catch (Throwable t) {
            Logger.warn("[probe9] TMB data check failed: " + t);
        }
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
            Logger.info("[probe9] screenshot requested: " + label + " (" + w + "x" + h + ")");
        } catch (Throwable t) {
            Logger.warn("[probe9] screenshot " + label + " failed: " + t);
        }
    }

    private static boolean isAir(Object block) {
        if (block == null) return true;
        String s = String.valueOf(block);
        return s.contains("/air") || s.contains("AIR") || s.endsWith(".air");
    }

    private static boolean isSolid(Object block) {
        return block != null && !isAir(block);
    }


    private static Object blockAt(Object world, int x, int y, int z) throws Exception {
        Object pos = Class.forName("net.minecraft.core.world.pos.TilePos")
                .getConstructor(int.class, int.class, int.class).newInstance(x, y, z);
        for (Method m : world.getClass().getMethods()) {
            if (m.getName().equals("getBlockType") && m.getParameterCount() == 1
                    && !m.getReturnType().getName().equals("int")) {
                return m.invoke(world, pos);
            }
        }
        return null;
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


    private static int blockMetaAt(Object world, int x, int y, int z) throws Exception {
        Object pos = Class.forName("net.minecraft.core.world.pos.TilePos")
                .getConstructor(int.class, int.class, int.class).newInstance(x, y, z);
        for (Method m : world.getClass().getMethods()) {
            if (m.getName().equals("getBlockData") && m.getParameterCount() == 1
                    && m.getReturnType() == int.class) {
                return (Integer) m.invoke(world, pos);
            }
        }
        return -1;
    }

    private static void spawnLegacyEntity(Object mc, Object world, Object player,
                                          String cls, double x, double y, double z, int fuse) {
        try {
            Class<?> c = modClass(cls);
            Object e = null;


            for (java.lang.reflect.Constructor<?> ct : c.getDeclaredConstructors()) {
                Class<?>[] pt = ct.getParameterTypes();
                ct.setAccessible(true);
                if (pt.length == 3 && pt[0].getName().endsWith(".World")
                        && !pt[0].getName().startsWith("net.minecraft.src")
                        && pt[2] == boolean.class) {
                    e = ct.newInstance(world, player, Boolean.FALSE);
                    break;
                }
            }
            if (e == null) {
                for (java.lang.reflect.Constructor<?> ct : c.getDeclaredConstructors()) {
                    Class<?>[] pt = ct.getParameterTypes();
                    if (pt.length == 1 && pt[0].getName().endsWith(".World")
                            && !pt[0].getName().startsWith("net.minecraft.src")) {
                        ct.setAccessible(true);
                        e = ct.newInstance(world);
                        break;
                    }
                }
            }
            if (e == null) {
                Logger.info("[probe9] " + cls + ": no core-typed ctor found");
                return;
            }

            try {
                e.getClass().getMethod("setPos", double.class, double.class, double.class)
                        .invoke(e, x, y, z);
            } catch (Throwable ignored) {
            }
            world.getClass().getMethod("entityJoinedWorld", Class.forName("net.minecraft.core.entity.Entity"))
                    .invoke(world, e);
            Logger.info("[probe9] spawned " + cls + " at " + x + "/" + y + "/" + z
                    + " (in front of the camera)");
        } catch (Throwable t) {
            Logger.info("[probe9] spawn " + cls + " failed: " + t);
        }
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
