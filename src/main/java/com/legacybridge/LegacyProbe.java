package com.legacybridge;

import java.io.File;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.item.Item;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.Blocks;












public final class LegacyProbe {

    private static boolean done;
    private static int phase;
    private static int wait;

    private LegacyProbe() {
    }

    public static boolean enabled() {
        return Boolean.getBoolean("legacybridge.probe");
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
        if (player == null) return;
        if (!done) {
            done = true;
            try {
                run();
                phase = 1;
                wait = 0;
            } catch (Throwable t) {
                Logger.error("[probe] failed", t);
            }
            return;
        }

        try {
            switch (phase) {
                case 1: {

                    try {
                        Class<?> cls = Class.forName("io.github.prospector.modmenu.gui.ModListScreen");
                        Object parent = mc.getClass().getField("currentScreen").get(mc);
                        Object screen = null;
                        for (java.lang.reflect.Constructor<?> c : cls.getDeclaredConstructors()) {
                            c.setAccessible(true);
                            if (c.getParameterTypes().length == 1) {
                                screen = c.newInstance(parent);
                                break;
                            }
                        }
                        if (screen == null) {
                            for (java.lang.reflect.Constructor<?> c : cls.getDeclaredConstructors()) {
                                c.setAccessible(true);
                                if (c.getParameterTypes().length == 0) {
                                    screen = c.newInstance();
                                    break;
                                }
                            }
                        }
                        mc.getClass().getMethod("displayScreen", Class.forName("net.minecraft.client.gui.Screen"))
                                .invoke(mc, screen);
                        Logger.info("[probe] modmenu screen opened: " + screen);
                    } catch (Throwable t) {
                        Logger.info("[probe] modmenu screen open failed: " + t);
                        phase = 3;
                        return;
                    }
                    phase = 2;
                    wait = 0;
                    break;
                }
                case 2: {
                    if (++wait < 30) break;
                    dumpModMenuEntries();
                    shot("probe_modmenu");
                    phase = 3;
                    wait = 0;
                    break;
                }
                case 3: {

                    try {
                        mc.getClass().getMethod("displayScreen", mc.getClass().getField("currentScreen")
                                .get(mc).getClass()).invoke(mc, (Object) null);
                    } catch (Throwable ignored) {
                    }
                    seedHotbar(player);
                    try {
                        Class<?> inv = Class.forName("net.minecraft.client.gui.container.ScreenInventory");
                        Object screen = inv.getConstructor(Class.forName("net.minecraft.core.entity.player.Player"))
                                .newInstance(player);
                        mc.getClass().getMethod("displayScreen", Class.forName("net.minecraft.client.gui.Screen"))
                                .invoke(mc, screen);
                        Logger.info("[probe] inventory screen opened");
                    } catch (Throwable t) {
                        Logger.info("[probe] inventory open failed: " + t);
                    }
                    phase = 4;
                    wait = 0;
                    break;
                }
                case 4: {
                    if (++wait < 30) break;
                    shot("probe_blockitems");
                    phase = 5;
                    break;
                }
                default:
                    break;
            }
        } catch (Throwable t) {
            Logger.warn("[probe] screenshot flow failed: " + t);
            phase = 5;
        }
    }



    private static void seedHotbar(Object player) {
        try {
            Object inv = player.getClass().getField("inventory").get(player);
            Object main = inv.getClass().getField("mainInventory").get(inv);
            Object[] slots = (Object[]) main;
            List<ItemStack> seeds = new ArrayList<ItemStack>();

            ItemStack mg = wiredItemFor("moreglass", "yellow_glass");
            if (mg != null) seeds.add(mg);
            ItemStack machine = wiredItemFor("ic2", "machine");
            if (machine == null) machine = wiredItemFor("ic2", "generator");
            if (machine != null) seeds.add(machine);

            for (LegacyContentRegistry.PendingBlock p : LegacyContentRegistry.blocks()) {
                if (p.shimBlock != null && p.shimBlock.getClass().getName().contains("RubLeaves")) {
                    if (p.btaId >= 0) {
                        Object[] itemsList = (Object[]) Item.class.getField("itemsList").get(null);
                        if (p.btaId < itemsList.length && itemsList[p.btaId] instanceof Item) {
                            seeds.add(new ItemStack((Item) itemsList[p.btaId], 1, 0));
                        }
                    }
                    break;
                }
            }
            for (LegacyContentRegistry.PendingItem p : LegacyContentRegistry.items()) {
                if (p.btaItem instanceof Item && p.shimItem != null
                        && p.shimItem.getClass().getName().contains("Pickaxe")) {
                    seeds.add(new ItemStack((Item) p.btaItem, 1, 0));
                    break;
                }
            }
            for (LegacyContentRegistry.PendingItem p : LegacyContentRegistry.items()) {
                if (p.btaItem instanceof Item && p.shimItem != null
                        && p.shimItem.getClass().getName().contains("Chainsaw")) {
                    seeds.add(new ItemStack((Item) p.btaItem, 1, 0));
                    break;
                }
            }
            for (int i = 0; i < seeds.size() && i < slots.length; i++) {
                slots[i] = seeds.get(i);
            }
            Logger.info("[probe] hotbar seeded with " + seeds.size() + " items");
        } catch (Throwable t) {
            Logger.warn("[probe] hotbar seed failed: " + t);
        }
    }


    private static ItemStack wiredItemFor(String modId, String slugFragment) {
        try {
            Object[] itemsList = (Object[]) Item.class.getField("itemsList").get(null);
            for (LegacyContentRegistry.PendingBlock p : LegacyContentRegistry.blocks()) {
                if (!modId.equals(p.modId)) continue;
                if (p.slug == null || !p.slug.contains(slugFragment)) continue;
                if (p.btaId >= 0 && p.btaId < itemsList.length && itemsList[p.btaId] instanceof Item) {
                    return new ItemStack((Item) itemsList[p.btaId], 1, 0);
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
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
            Logger.info("[probe] screenshot requested: " + label + " (" + w + "x" + h + ")");
        } catch (Throwable t) {
            Logger.warn("[probe] screenshot " + label + " failed: " + t);
        }
    }



    private static void dumpModMenuEntries() {
        try {
            Object mc = BridgeRuntime.findMinecraftInstance();
            Object screen = mc.getClass().getField("currentScreen").get(mc);
            Object list = null;
            for (java.lang.reflect.Field f : screen.getClass().getDeclaredFields()) {
                if (f.getName().equals("modList")) {
                    f.setAccessible(true);
                    list = f.get(screen);
                    break;
                }
            }
            if (list == null) {
                Logger.info("[probe] modlist widget not found on " + screen.getClass().getName());
                return;
            }
            Object children = list.getClass().getMethod("children").invoke(list);
            List<String> ids = new ArrayList<String>();
            if (children instanceof List) {
                for (Object e : (List<?>) children) {
                    try {
                        Object container = null;
                        try {
                            container = e.getClass().getField("container").get(e);
                        } catch (Throwable ignored) {
                        }
                        if (container != null) {
                            Object meta = container.getClass().getMethod("getMetadata").invoke(container);
                            Object id = meta.getClass().getMethod("getId").invoke(meta);
                            Object nm = meta.getClass().getMethod("getName").invoke(meta);
                            ids.add(id + "(\"" + nm + "\")");
                        }
                    } catch (Throwable ignored) {
                    }
                }
            }
            Logger.info("[probe] ModMenu rows (" + ids.size() + "): " + ids);
        } catch (Throwable t) {
            Logger.warn("[probe] modmenu entry dump failed: " + t);
        }
    }

    private static void run() {
        Logger.info("[probe] === v1.7.8 bug probe ===");
        probeToolSpeed();
        probeTint();
        probeBlockItemModels();
        probeRecipes();
        probeModMenu();
        Logger.info("[probe] === probe log complete (screenshots follow) ===");
    }



    private static Object findItemByClass(String fragment) {
        for (LegacyContentRegistry.PendingItem p : LegacyContentRegistry.items()) {
            if (p.shimItem != null && p.shimItem.getClass().getName().contains(fragment)) {
                return p.shimItem;
            }
        }
        return null;
    }

    private static Object findShimBlockByClass(String fragment) {
        for (LegacyContentRegistry.PendingBlock p : LegacyContentRegistry.blocks()) {
            if (p.shimBlock != null && p.shimBlock.getClass().getName().contains(fragment)) {
                return p.shimBlock;
            }
        }
        return null;
    }



    private static void probeToolSpeed() {
        try {
            Object bronzePick = findItemByClass("Pickaxe");
            Object chainsaw = findItemByClass("Chainsaw");
            Block stone = Blocks.STONE;
            Block planks = Blocks.PLANKS_OAK;
            Logger.info("[probe] bronzePick=" + name(bronzePick) + " chainsaw=" + name(chainsaw)
                    + " stone=" + (stone == null ? "?" : stone.id()));
            if (bronzePick instanceof Item) {
                ItemStack is = new ItemStack((Item) bronzePick, 1, 0);
                float vsStone = ((Item) bronzePick).getStrVsBlock(is, stone);
                boolean harvest = ((Item) bronzePick).canHarvestBlock(is, null, stone);
                int dmg = ((Item) bronzePick).getDamageVsEntity(is, null);
                Logger.info("[probe] BRONZE PICKAXE: speed(stone)=" + vsStone
                        + " (expect >1), harvest(stone)=" + harvest + ", damageVsEntity=" + dmg);
            }
            if (chainsaw instanceof Item) {
                ItemStack is = new ItemStack((Item) chainsaw, 1, 0);
                float vsPlanks = ((Item) chainsaw).getStrVsBlock(is, planks);
                float vsStone = ((Item) chainsaw).getStrVsBlock(is, stone);
                Logger.info("[probe] CHAINSAW: speed(planks)=" + vsPlanks
                        + " speed(stone)=" + vsStone
                        + " (charged stack: damage 0 of "
                        + ((Item) chainsaw).getMaxDamage() + ")");
            }
        } catch (Throwable t) {
            Logger.warn("[probe] tool probe failed: " + t);
        }
    }



    private static void probeTint() {
        try {
            Object leaves = findShimBlockByClass("RubLeaves");
            if (leaves == null) {
                leaves = findShimBlockByClass("Leaves");
            }
            Logger.info("[probe] leaves shim=" + name(leaves));
            if (leaves != null) {
                StringBuilder sb = new StringBuilder("leaves chain: ");
                for (Class<?> k = leaves.getClass(); k != null && k != Object.class; k = k.getSuperclass()) {
                    sb.append(k.getName());
                    if (k.getSuperclass() != null && k.getSuperclass() != Object.class) sb.append(" -> ");
                }
                Logger.info("[probe] " + sb);

                int px = 0, py = 0, pz = 0;
                Object liveWorld = null;
                try {
                    Object mc = BridgeRuntime.findMinecraftInstance();
                    Object world = mc.getClass().getField("currentWorld").get(mc);
                    Object player = mc.getClass().getField("thePlayer").get(mc);
                    liveWorld = world;
                    if (world != null && player != null && leaves instanceof net.minecraft.src.Block) {
                        px = (int) Math.round((Double) player.getClass().getField("x").get(player));
                        py = (int) Math.round((Double) player.getClass().getField("y").get(player)) + 4;
                        pz = (int) Math.round((Double) player.getClass().getField("z").get(player));
                        try {
                            int color = ((net.minecraft.src.Block) leaves).colorMultiplier(
                                    (net.minecraft.src.IBlockAccess) world, px, py, pz);
                            Logger.info("[probe] leaves.colorMultiplier(world," + px + "," + py + "," + pz
                                    + ") = 0x" + Integer.toHexString(color) + " (expect green, not ffffff)");
                        } catch (Throwable t) {
                            Logger.info("[probe] leaves.colorMultiplier threw " + t);
                        }
                    }
                } catch (Throwable t) {
                    Logger.info("[probe] direct colorMultiplier call n/a: " + t);
                }

                try {
                    Class<?> dCls = Class.forName("net.minecraft.client.render.block.color.BlockColorDispatcher");
                    Object d = dCls.getMethod("getInstance").invoke(null);
                    Object handle = LegacyIdMap.blockHandleById(
                            ((net.minecraft.src.Block) leaves).legacyId);
                    Object dispatch = dCls.getMethod("getDispatch", Object.class).invoke(d, handle);
                    Logger.info("[probe] leaves BlockColor dispatch=" + dispatch
                            + (dispatch != null ? (" (" + dispatch.getClass().getName() + ")") : " (NULL - no tint!)"));
                    if (dispatch != null) {
                        Object fallback = dispatch.getClass()
                                .getMethod("getFallbackColor", int.class, int.class)
                                .invoke(dispatch, 0, 0);
                        Logger.info("[probe] leaves fallback color=" + Integer.toHexString(
                                fallback instanceof Integer ? (Integer) fallback : -1)
                                + " (expect a green)");

                        try {
                            Object mc2 = BridgeRuntime.findMinecraftInstance();
                            Object world2 = liveWorld != null ? liveWorld
                                    : mc2.getClass().getField("currentWorld").get(mc2);
                            Object pos = Class.forName("net.minecraft.core.world.pos.TilePos")
                                    .getConstructor(int.class, int.class, int.class)
                                    .newInstance(px, py, pz);
                            Object wc = dispatch.getClass()
                                    .getMethod("getWorldColor",
                                            Class.forName("net.minecraft.core.world.WorldSource"),
                                            Class.forName("net.minecraft.core.world.pos.TilePosc"),
                                            int.class)
                                    .invoke(dispatch, world2, pos, 0);
                            Logger.info("[probe] leaves WORLD tint (renderer path) = 0x"
                                    + Integer.toHexString(wc instanceof Integer ? (Integer) wc : -1)
                                    + " (expect biome green, NOT ffffff)");
                        } catch (Throwable t) {
                            Logger.info("[probe] leaves world-tint call failed: " + t);
                        }
                    }
                } catch (Throwable t) {
                    Logger.warn("[probe] dispatch probe failed: " + t);
                }
            }
        } catch (Throwable t) {
            Logger.warn("[probe] tint probe failed: " + t);
        }
    }



    private static void probeBlockItemModels() {
        try {
            Class<?> dCls = Class.forName("net.minecraft.client.render.item.model.ItemModelDispatcher");
            Object d = dCls.getMethod("getInstance").invoke(null);
            Method getDisp = dCls.getMethod("getDispatch", ItemStack.class);
            Object[] itemsList = (Object[]) Item.class.getField("itemsList").get(null);
            int moreglassItems = 0, with3d = 0;
            for (LegacyContentRegistry.PendingBlock p : LegacyContentRegistry.blocks()) {
                if (!"moreglass".equals(p.modId)) continue;
                if (p.btaId < 0 || p.btaId >= itemsList.length) continue;
                Object item = itemsList[p.btaId];
                if (item == null) continue;
                moreglassItems++;
                try {
                    Object model = getDisp.invoke(d, new ItemStack((Item) item, 1, 0));
                    boolean is3d = model != null && model.getClass().getName().contains("Block3D");
                    if (is3d) with3d++;
                    if (moreglassItems <= 4) {
                        Logger.info("[probe] moreglass " + p.slug + " item="
                                + item.getClass().getSimpleName() + " model="
                                + (model == null ? "NONE" : model.getClass().getSimpleName())
                                + (is3d ? " [3D OK]" : " [FLAT/BROKEN]"));
                    }
                } catch (Throwable t) {
                    Logger.warn("[probe] model lookup failed for " + p.slug + ": " + t);
                }
            }
            Logger.info("[probe] moreglass block items: " + moreglassItems + ", 3D models: " + with3d);
        } catch (Throwable t) {
            Logger.warn("[probe] block item model probe failed: " + t);
        }
    }



    private static void probeRecipes() {
        try {




            Class<?> recipesClass = Class.forName("net.minecraft.core.data.registry.recipe.RecipeRegistry");
            Object registry = Class.forName("net.minecraft.core.data.registry.Registries")
                    .getField("RECIPES").get(null);
            Object group = recipesClass.getField("WORKBENCH").get(registry);
            Object all = group.getClass().getMethod("getAllRecipes").invoke(group);
            int n = 0, legacy = 0;
            if (all instanceof List) {
                for (Object e : (List<?>) all) {
                    n++;
                    try {
                        Object out = e.getClass().getMethod("getOutput").invoke(e);
                        String key = String.valueOf(out);
                        if (key.contains("ic2") || key.contains("moreglass") || key.contains("moreores")) {
                            legacy++;
                            if (legacy <= 4) {
                                Object inp = e.getClass().getMethod("getInput").invoke(e);
                                Logger.info("[probe] bridged recipe: " + out + " <- " + describeRecipeInput(inp));
                            }
                        }
                    } catch (Throwable ignored) {
                    }
                }
            }
            Logger.info("[probe] WORKBENCH recipes: " + n + " total, " + legacy + " with legacy ns result");
        } catch (Throwable t) {
            Logger.warn("[probe] recipe probe failed: " + t);
        }
    }

    private static String describeRecipeInput(Object input) {
        try {
            if (input instanceof Object[]) {
                StringBuilder sb = new StringBuilder("[");
                boolean first = true;
                for (Object o : (Object[]) input) {
                    if (!first) sb.append(", ");
                    first = false;
                    sb.append(o == null ? "-" : String.valueOf(o));
                }
                return sb.append("]").toString();
            }
            return String.valueOf(input);
        } catch (Throwable t) {
            return "?" + t;
        }
    }



    private static void probeModMenu() {
        try {
            Class<?> fl = Class.forName("net.fabricmc.loader.api.FabricLoader");
            Object loader = fl.getMethod("getInstance").invoke(null);
            Object all = fl.getMethod("getAllMods").invoke(loader);
            List<String> ids = new ArrayList<String>();
            if (all instanceof java.util.Collection) {
                for (Object c : (java.util.Collection<?>) all) {
                    try {
                        Object meta = c.getClass().getMethod("getMetadata").invoke(c);
                        Object id = meta.getClass().getMethod("getId").invoke(meta);
                        ids.add(String.valueOf(id));
                    } catch (Throwable ignored) {
                    }
                }
            }
            Logger.info("[probe] FabricLoader.getAllMods: " + ids.size() + " -> " + ids);
        } catch (Throwable t) {
            Logger.warn("[probe] modmenu probe failed: " + t);
        }
    }

    private static String name(Object o) {
        return o == null ? "null" : o.getClass().getName();
    }
}
