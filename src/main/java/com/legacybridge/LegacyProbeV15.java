package com.legacybridge;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.minecraft.core.block.Block;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.Item;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.util.collection.NamespaceID;
import net.minecraft.core.world.World;
import net.minecraft.core.world.chunk.Chunk;
import net.minecraft.core.world.pos.TilePos;



















public final class LegacyProbeV15 {

        private LegacyProbeV15() {
        }

        static boolean enabled() {
                return Boolean.getBoolean("legacybridge.probe15");
        }

        private static int phase = 0;
        private static int wait;
        private static boolean worldRequested;


        private static Boolean tReg, tNs, tName, tCr, tGen, tGeo;
        private static String dReg = "-", dNs = "-", dName = "-", dCr = "-",
                        dGen = "-", dGeo = "-";


        private static final Map<Integer, String> blockIds73 = new HashMap<Integer, String>();
        private static final Map<Integer, String> oreIds73 = new HashMap<Integer, String>();
        private static final Map<Integer, String> geoIds73 = new HashMap<Integer, String>();
        private static int item73Count;
        private static double tpX, tpZ;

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
                                                                .getDeclaredConstructor(new Class[0]).newInstance(new Object[0]);
                                                Field f = cfg.getClass().getDeclaredField("worldName");
                                                f.setAccessible(true);
                                                f.set(cfg, "lb-probe15");
                                                mc.getClass().getMethod("createAndStartWorld",
                                                                Class.forName("net.minecraft.core.world.settings.WorldConfiguration"))
                                                                .invoke(mc, cfg);
                                                Logger.info("[probe15] world creation requested");
                                        } catch (Throwable t) {
                                                Logger.warn("[probe15] world creation failed: " + t);
                                        }
                                }
                                return;
                        }
                        Object w = worldOf(player);
                        if (w == null) return;
                        if (wait > 0) {
                                --wait;
                                return;
                        }
                        step(mc, player, w);
                } catch (Throwable t) {
                        Logger.warn("[probe15] tick failed: " + t);
                }
        }

        private static void step(Object mc, Object player, Object w) throws Exception {
                World world = (World) w;
                switch (phase) {
                        case 0: {
                                Logger.info("[probe15] === 7.3x content probe (world ready) ===");
                                try {
                                        mc.getClass().getMethod("displayScreen",
                                                        Class.forName("net.minecraft.client.gui.Screen"))
                                                        .invoke(mc, new Object[]{null});
                                } catch (Throwable ignored) {
                                }
                                collect73Content();
                                tReg = !blockIds73.isEmpty();
                                dReg = blockIds73.size() + " blocks + " + item73Count
                                                + " items in 73 namespaces"
                                                + (blockIds73.isEmpty() ? "" : "; e.g. "
                                                                + new ArrayList<String>(blockIds73.values()).subList(0, Math.min(5, blockIds73.size())));
                                Logger.info("[probe15] TREG=" + pass(tReg) + " " + dReg);
                                phase = 1;
                                wait = 60;
                                break;
                        }
                        case 1: {

                                try {
                                        Set<String> want = com.legacybridge.bridge.LegacyBTA73Bridge.active73Namespaces();
                                        List<String> missing = new ArrayList<String>();
                                        Object reg = Class.forName("net.minecraft.core.data.registry.Registries")
                                                        .getField("NAMESPACES").get(null);
                                        for (String ns : want) {
                                                try {
                                                        boolean has = (Boolean) reg.getClass()
                                                                        .getMethod("isRegistered", String.class).invoke(reg, ns);
                                                        if (!has) missing.add(ns);
                                                } catch (NoSuchMethodException e) {

                                                        boolean found = false;
                                                        for (Object o : (Iterable<Object>) reg) {
                                                                if (String.valueOf(o).equals(ns)) { found = true; break; }
                                                        }
                                                        if (!found) missing.add(ns);
                                                }
                                        }
                                        tNs = missing.isEmpty();
                                        dNs = want.isEmpty() ? "no 73 namespaces (no 7.3x mods loaded)"
                                                        : (missing.isEmpty() ? "all registered: " + want : "MISSING: " + missing);
                                } catch (Throwable t) {
                                        tNs = false;
                                        dNs = "check failed: " + t;
                                }
                                Logger.info("[probe15] TNS=" + pass(tNs) + " " + dNs);


                                try {
                                        Object i18n = Class.forName("net.minecraft.core.lang.I18n")
                                                        .getMethod("getInstance").invoke(null);
                                        Method tr = i18n.getClass().getMethod("translateKey", String.class);
                                        int named = 0, checked = 0;
                                        StringBuilder sample = new StringBuilder();
                                        for (Map.Entry<Integer, String> e : blockIds73.entrySet()) {
                                                Block b = Blocks.blocksList[e.getKey()];
                                                if (b == null) continue;
                                                checked++;
                                                ItemStack st = new ItemStack(b);
                                                String key = st.getItemKey();
                                                Object name = tr.invoke(i18n, key + ".name");
                                                boolean nameOk = name != null && !String.valueOf(name).equals(key + ".name")
                                                                && !String.valueOf(name).trim().isEmpty();
                                                String dkey = st.getItemKey() + ".desc";
                                                Object desc = tr.invoke(i18n, dkey);
                                                boolean descOk = desc != null && !String.valueOf(desc).equals(dkey);
                                                if (nameOk) named++;
                                                if (sample.length() == 0) {
                                                        sample.append(b.getKey()).append(" -> '").append(name).append("'")
                                                                        .append(descOk ? " desc-ok" : " desc-MISSING");
                                                }
                                                if (checked >= 12) break;
                                        }
                                        tName = checked > 0 && named == checked;
                                        dName = named + "/" + checked + " named; " + sample;
                                } catch (Throwable t) {
                                        tName = false;
                                        dName = "check failed: " + t;
                                }
                                Logger.info("[probe15] TNAME=" + pass(tName) + " " + dName);


                                try {
                                        Class<?> mic = Class.forName("net.minecraft.core.player.inventory.menu.MenuInventoryCreative");
                                        List<ItemStack> cc = (List<ItemStack>) mic.getField("creativeContents").get(null);
                                        int present = 0;
                                        for (ItemStack st : cc) {
                                                if (st != null && blockIds73.containsKey(st.itemID)) present++;
                                        }
                                        tCr = present > 0;
                                        dCr = present + " 73-items of " + cc.size() + " creative entries";
                                } catch (Throwable t) {
                                        tCr = false;
                                        dCr = "check failed: " + t;
                                }
                                Logger.info("[probe15] TCR=" + pass(tCr) + " " + dCr);


                                Player p = (Player) player;
                                tpX = p.x + 700.0;
                                tpZ = p.z + 700.0;
                                p.getClass().getMethod("moveTo", Double.TYPE, Double.TYPE, Double.TYPE, Float.TYPE, Float.TYPE)
                                                .invoke(p, tpX, 130.0, tpZ, 0.0f, 20.0f);
                                Logger.info("[probe15] TGEN teleported to ~" + (int) tpX + "/" + (int) tpZ
                                                + " - waiting for chunk gen (25s)");
                                phase = 2;
                                wait = 500;
                                break;
                        }
                        case 2: {
                                Logger.info("[probe15] scanning chunks for 73 ore/geode blocks...");


                                try {
                                        Class<?> oreCu = Class.forName("luke.cavecliff.block.BlockLogicOreCopper");
                                        Object vm = oreCu.getField("variantMap").get(null);
                                        Logger.info("[probe15] diag: variantMap=" + vm);
                                        Logger.info("[probe15] diag: variantMap.size=" + vm.getClass().getMethod("size").invoke(vm));
                                        Object it = vm.getClass().getMethod("int2IntEntrySet").invoke(vm);
                                        for (Object e : (Iterable<?>) it) {
                                                Logger.info("[probe15] diag: map entry " + e);
                                        }
                                } catch (Throwable t) {
                                        Logger.warn("[probe15] diag failed: " + t);
                                }
                                int oreCount = 0, geoCount = 0;
                                int chunksScanned = 0;
                                int pcx = (int) tpX >> 4, pcz = (int) tpZ >> 4;
                                java.util.Map<String, Integer> byKey = new java.util.TreeMap<String, Integer>();
                                StringBuilder firstOre = new StringBuilder();
                                for (int cx = pcx - 7; cx <= pcx + 7; cx++) {
                                        for (int cz = pcz - 7; cz <= pcz + 7; cz++) {
                                                Chunk ch;
                                                try {
                                                        ch = world.getChunkFromChunkCoords(cx, cz);
                                                } catch (Throwable t) {
                                                        continue;
                                                }
                                                if (ch == null) continue;
                                                chunksScanned++;
                                                int minY = 0, maxY = 128;
                                                try {
                                                        minY = world.getWorldType().getMinY((net.minecraft.core.world.WorldSource) world);
                                                        maxY = world.getWorldType().getMaxY((net.minecraft.core.world.WorldSource) world);
                                                } catch (Throwable ignored) {
                                                }
                                                for (int lx = 0; lx < 16; lx++) {
                                                        for (int lz = 0; lz < 16; lz++) {
                                                                for (int y = minY; y <= maxY; y++) {
                                                                        int id = ch.getBlockID(lx, y, lz) & 0xFFFF;
                                                                        String k73 = oreIds73.get(id);
                                                                        if (k73 == null) k73 = geoIds73.get(id);
                                                                        if (k73 != null) {
                                                                                if (k73.contains("ore")) oreCount++;
                                                                                if (geoIds73.containsKey(id)) geoCount++;
                                                                                Integer cur = byKey.get(k73);
                                                                                byKey.put(k73, cur == null ? 1 : cur + 1);
                                                                                if (k73.contains("ore") && firstOre.length() == 0) {
                                                                                        firstOre.append((cx << 4) + lx).append("/").append(y).append("/").append((cz << 4) + lz)
                                                                                                        .append(" ").append(k73);
                                                                                }
                                                                        }
                                                                }
                                                        }
                                                }
                                        }
                                }
                                tGen = oreCount > 0;
                                dGen = oreCount + " 73-ore blocks in " + chunksScanned + " chunks"
                                                + (firstOre.length() > 0 ? "; first: " + firstOre : "");
                                tGeo = geoCount > 0;
                                dGeo = geoCount + " geode/amethyst-family blocks";
                                Logger.info("[probe15] TGEN=" + pass(tGen) + " " + dGen);
                                Logger.info("[probe15] TGEO=" + pass(tGeo) + " " + dGeo);
                                Logger.info("[probe15] 73-block census: " + byKey);
                                phase = 3;
                                break;
                        }
                        case 3: {
                                Logger.info("[probe15] ================= PROBE15 SUMMARY =================");
                                Logger.info("[probe15] TREG  (73 content registered) = " + pass(tReg) + "  " + dReg);
                                Logger.info("[probe15] TNS   (namespaces registered)  = " + pass(tNs) + "  " + dNs);
                                Logger.info("[probe15] TNAME (names+descs resolve)    = " + pass(tName) + "  " + dName);
                                Logger.info("[probe15] TCR   (creative menu entries)   = " + pass(tCr) + "  " + dCr);
                                Logger.info("[probe15] TGEN  (73 ore worldgen)         = " + pass(tGen) + "  " + dGen);
                                Logger.info("[probe15] TGEO  (geodes worldgen)         = " + pass(tGeo) + "  " + dGeo);
                                Logger.info("[probe15] ====================================================");
                                phase = 4;
                                break;
                        }
                        default:
                                break;
                }
        }


        private static void collect73Content() {
                Set<String> ns73 = com.legacybridge.bridge.LegacyBTA73Bridge.active73Namespaces();
                Logger.info("[probe15] 73 namespaces: " + ns73);
                blockIds73.clear();
                oreIds73.clear();
                geoIds73.clear();
                item73Count = 0;
                for (int i = 0; i < Blocks.blocksList.length; i++) {
                        Block b = Blocks.blocksList[i];
                        if (b == null) continue;
                        NamespaceID ns;
                        try {
                                ns = b.namespaceId();
                        } catch (Throwable t) {
                                continue;
                        }
                        if (ns == null || !ns73.contains(ns.namespace())) continue;
                        String key = b.getKey();
                        blockIds73.put(i, ns.namespace() + ":" + key);
                        String k = key.toLowerCase();
                        if (k.contains("ore")) oreIds73.put(i, ns.namespace() + ":" + key);
                        if (k.contains("amethyst") || k.contains("geode") || k.contains("calcite")
                                        || k.contains("budding")) geoIds73.put(i, ns.namespace() + ":" + key);
                }
                Item[] items;
                try {
                        Field f = Item.class.getField("itemsList");
                        items = (Item[]) f.get(null);
                } catch (Throwable t) {
                        items = null;
                }
                if (items != null) {
                        for (int i = 0; i < items.length; i++) {
                                Item it = items[i];
                                if (it == null) continue;
                                NamespaceID ns;
                                try {
                                        ns = (NamespaceID) it.getClass().getField("namespaceID").get(it);
                                } catch (Throwable t) {
                                        continue;
                                }
                                if (ns != null && ns73.contains(ns.namespace())) item73Count++;
                        }
                }
        }

        private static String pass(Boolean b) {
                return b == null ? "FAIL" : (b ? "PASS" : "FAIL");
        }

        private static Object clientMinecraft() {
                try {
                        Class<?> c = Class.forName("net.minecraft.client.Minecraft");
                        return c.getMethod("getMinecraft").invoke(null);
                } catch (Throwable t) {
                        return null;
                }
        }

        private static Object worldOf(Object player) {
                try {
                        return player.getClass().getMethod("getWorld").invoke(player);
                } catch (Throwable t) {
                        try {
                                return player.getClass().getField("world").get(player);
                        } catch (Throwable t2) {
                                return null;
                        }
                }
        }
}
