package com.legacybridge;

import java.io.File;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

   
                                                  
   
public class LegacyModManager {

    private final List<LegacyModContainer> loaded = new ArrayList<LegacyModContainer>();
    private static LegacyModManager INSTANCE;

                                                                           
    public static List<LegacyModContainer> loaded() {
        return INSTANCE != null ? INSTANCE.loaded : java.util.Collections.<LegacyModContainer>emptyList();
    }
    private final LegacyConfigManager configManager = new LegacyConfigManager();
    private File modsDir;

    public List<LegacyModContainer> getLoaded() {
        return loaded;
    }

    public int getLoadedCount() {
        return (int) loaded.stream().filter(LegacyModContainer::active).count();
    }

    public LegacyConfigManager getConfigManager() {
        return configManager;
    }

    public void discoverAndLoad() {
        INSTANCE = this;
        Path gameDir = FabricPaths.gameDir();
        Path modsPath = gameDir.resolve("mods");
        modsDir = modsPath.toFile();

        Logger.initFile(gameDir.resolve("config/legacybridge/bridge.log"));

        if (modsDir == null || !modsDir.isDirectory()) {
            Logger.warn("mods/ folder not found at " + modsPath + " - nothing to load");
            return;
        }

                  
        LegacyModScanner scanner = new LegacyModScanner(modsDir);
        List<LegacyModScanner.ScanResult> candidates = scanner.scan();
        LegacyMillenaireCompat.configureCandidates(candidates);
        LegacyExternalPatches.discover(gameDir,candidates);
        Logger.info("Legacy mod scan: " + candidates.size() + " candidate(s) in " + modsDir);

        LegacyModProperties.prepare(candidates);

                              
        LegacyRemapper remapper = LegacyRemapper.create();
        Logger.info("Remapper: " + remapper.describe());

        long remapStartedAt = System.nanoTime();
        java.util.List<com.legacybridge.bridge.BabricBridge.BabricMod> babricMods =
                        com.legacybridge.bridge.BabricBridge.detect();
        boolean babricInboxPresent = false;
        for (com.legacybridge.bridge.BabricBridge.BabricMod bm : babricMods) {
            if (bm.loader == null) babricInboxPresent = true;
        }

        LegacyRemapCache cache = remapper.available() && !babricInboxPresent
                ? LegacyRemapCache.open(candidates) : null;
        java.util.List<File> cached = cache == null ? null : cache.read();
        if (cached == null) {
            for (LegacyModScanner.ScanResult r : candidates) {
                remapper.preScanHierarchy(r.jar, r.classRoot == null ? "" : r.classRoot);
            }
        }

                                                
        StationApiBridge.init();
        LegacyBiomeResolver.resolve();

                                                                              
                                                                             
                                                                      
        java.util.List<File> remappedJars = new java.util.ArrayList<File>();
        java.util.List<String> remappedRoots = new java.util.ArrayList<String>();

                                                                                
        java.util.List<com.legacybridge.bridge.BabricBridge.BabricMod> babricInbox =
                        new java.util.ArrayList<com.legacybridge.bridge.BabricBridge.BabricMod>();
        java.util.Map<com.legacybridge.bridge.BabricBridge.BabricMod,File> babricArchives =
                        new java.util.IdentityHashMap<com.legacybridge.bridge.BabricBridge.BabricMod,File>();
        for (com.legacybridge.bridge.BabricBridge.BabricMod bm : babricMods) {
            if (bm.loader != null) continue;                                   
            try {
                remapper.preScanHierarchy(bm.jar, "");
                LegacyModScanner.ScanResult pseudo = new LegacyModScanner.ScanResult();
                pseudo.jar = bm.jar;
                pseudo.kind = "babric";
                pseudo.classRoot = "";
                pseudo.modId = bm.id;
                File remapped = LegacyModLoader.prepareRemappedJar(pseudo, remapper);
                remappedJars.add(remapped);
                remappedRoots.add("");
                babricArchives.put(bm, remapped);
                babricInbox.add(bm);
            } catch (Throwable t) {
                Logger.error("Failed to prepare babric mod " + bm.jar.getName(), t);
            }
        }

        java.util.List<LegacyModScanner.ScanResult> loadable = new java.util.ArrayList<LegacyModScanner.ScanResult>();
        for (int index = 0; index < candidates.size(); index++) {
            LegacyModScanner.ScanResult r = candidates.get(index);
            try {
                File remapped = cached == null
                        ? LegacyModLoader.prepareRemappedJar(r, remapper, cache == null ? null : cache.folder(index))
                        : cached.get(index);
                r.preparedJar = remapped;
                remappedJars.add(remapped);
                remappedRoots.add(r.classRoot == null ? "" : r.classRoot);
                loadable.add(r);
            } catch (Throwable t) {
                Logger.error("Failed to prepare legacy mod " + r.jar.getName(), t);
                LegacyModContainer failed = new LegacyModContainer(
                        sanitize(r.jar.getName()), r.jar.getName(), r.jar, r.kind, null);
                failed.status = "failed";
                failed.error = String.valueOf(t);
                loaded.add(failed);
            }
        }
        if (cache != null && cached == null) cache.commit(remappedJars);
        if (!candidates.isEmpty()) {
            Logger.info("[remap] " + (cached == null ? "prepared " : "reused ") + loadable.size()
                    + " archive(s) in " + (System.nanoTime() - remapStartedAt) / 1_000_000L + " ms");
        }
        ClassLoader sharedLoader;
        try {
            sharedLoader = new LegacyClassLoader(remappedJars.toArray(new File[0]),
                    remappedRoots.toArray(new String[0]),
                    LegacyBridge.class.getClassLoader());
            LegacyClassLoader.noteShared((LegacyClassLoader) sharedLoader);
        } catch (Throwable t) {
            Logger.error("Shared legacy classloader failed - falling back per-mod", t);
            sharedLoader = null;
        }
                                                                          
                                                                             
        for (com.legacybridge.bridge.BabricBridge.BabricMod bm : babricInbox) {
            try {
                LegacyModContainer bc = new LegacyModContainer(bm.id, bm.jar.getName(), bm.jar, "babric",
                        sharedLoader instanceof LegacyClassLoader ? (LegacyClassLoader) sharedLoader : null,
                        babricArchives.get(bm));
                                                                         
                                                                             
                                                                       
                                                                        
                                                                              
                BridgeRuntime.pushOwner(bc);
                try {
                    com.legacybridge.bridge.BabricBridge.runEntrypoints(bm, sharedLoader);
                } finally {
                    BridgeRuntime.popOwner();
                }
                bc.status = bm.entryOk ? "loaded" : "failed";
                if (bm.error != null) bc.error = bm.error;
                loaded.add(bc);
            } catch (Throwable t) {
                Logger.error("Failed to load babric mod " + bm.jar.getName(), t);
            }
        }
                                                                                 
                                                                              
                                                                                   
        List<LegacyModScanner.ScanResult> entrypointOrder = new ArrayList<>(loadable);
        int aetherBase = -1;
        for (int i = 0; i < entrypointOrder.size(); i++) {
            if (entrypointOrder.get(i).modClassNames.contains("mod_Aether")) {
                aetherBase = i;
                break;
            }
        }
        if (aetherBase >= 0) {
            for (int i = 0; i < aetherBase; i++) {
                if (entrypointOrder.get(i).modClassNames.contains("mod_AetherExtended")
                        || entrypointOrder.get(i).modClassNames.contains("mod_Aetherv102")) {
                    LegacyModScanner.ScanResult extension = entrypointOrder.remove(i);
                    entrypointOrder.add(aetherBase, extension);
                    Logger.info("[bootstrap] Aether add-on entrypoint deferred until base initialisation");
                    aetherBase--;
                    i--;
                }
            }
        }
                                                                       
                                                                        
                                                                          
                                                                             
        LegacyModScanner.ScanResult eqAddon=null;
        for(var r:entrypointOrder)if(r.modClassNames.contains("mod_IC2EqEx")){eqAddon=r;break;}
        if(eqAddon!=null){
            int ic=-1,ee=-1;
            for(int i=0;i<entrypointOrder.size();i++){
                if(entrypointOrder.get(i).modClassNames.contains("mod_IC2"))ic=i;
                if(entrypointOrder.get(i).modClassNames.contains("mod_EE"))ee=i;
            }
            if(ic>=0&&ee>=0&&entrypointOrder.indexOf(eqAddon)<Math.max(ic,ee)){
                entrypointOrder.remove(eqAddon);
                int after=-1;
                for(int i=0;i<entrypointOrder.size();i++)if(entrypointOrder.get(i).modClassNames.contains("mod_IC2")||entrypointOrder.get(i).modClassNames.contains("mod_EE"))after=i;
                entrypointOrder.add(after+1,eqAddon);
                Logger.info("[bootstrap] IC2EqEx deferred until IndustrialCraft and Equivalent Exchange base entrypoints");
            }
        }
        List<LegacyModContainer> legacy = new ArrayList<LegacyModContainer>();
        for (LegacyModScanner.ScanResult r : entrypointOrder) {
            try {
                if (r.dataArchive != null) LegacyMillenaireCompat.installData(r.dataArchive);
                LegacyMillenaireCompat.requirePatchData(r);
                LegacyWolfFiles.install(r);
                LegacyVillagerCompat.install(r);
                LegacyModContainer c = LegacyModLoader.instantiateForBootstrap(r, remapper, sharedLoader);
                if (c != null) {
                    if (r.dataArchive != null && !r.dataArchive.equals(r.parentJar)) c.dataDependency = r.dataArchive;
                    loaded.add(c);
                    legacy.add(c);
                }
            } catch (Throwable t) {
                Logger.error("Failed to load legacy mod " + r.jar.getName(), t);
                LegacyModContainer failed = new LegacyModContainer(
                        sanitize(r.jar.getName()), r.jar.getName(), r.jar, r.kind, null);
                failed.status = "failed";
                failed.error = String.valueOf(t);
                loaded.add(failed);
            }
        }

                                                                               
        for (LegacyModContainer c : legacy) LegacyModLoader.finishLoading(c);
        for (LegacyModContainer c : legacy) if (c.active()) configManager.generateFor(c);

                                                                                
                                                                             
        try {
            LegacyNamekCompat.registerTiles();
            LegacyNetherInfection.register();
            LegacyNatureOverhaul.register();
            LegacyNoBiomesCompat.register();
            LegacyLabyrinthDimension.registerContentNames();
            LegacyContentRegistry.finalizeAll();
            LegacyLiquidTankCompat.register();
            LegacyShardsCompat.initialize();
            try { LegacyAetherDimension.register(); } catch(Throwable t) { Logger.error("Aether dimension registration failed",t); }
            try{LegacyBiosphereDimension.register();}catch(Throwable t){Logger.error("Biosphere dimension registration failed",t);}
            try{LegacyFlatLandDimension.register();}catch(Throwable t){Logger.error("FlatLand dimension registration failed",t);}
            try{LegacyPagamosDimension.register();}catch(Throwable t){Logger.error("Pagamos dimension registration failed",t);}
            try{LegacyNamekDimension.register();}catch(Throwable t){Logger.error("Namek dimensions registration failed",t);}
            try{LegacyMoonDimension.register();}catch(Throwable t){Logger.error("Moon dimension registration failed",t);}
            try{LegacyLabyrinthDimension.register();}catch(Throwable t){Logger.error("Labyrinth dimension registration failed",t);}
        } finally {
            writeReport(gameDir.resolve("config/legacybridge/load-report.json"));
        }

                                         
        LegacyRegistryBridge.dumpRegistered(gameDir.resolve("config/legacybridge/registry-dump.txt"));
        Logger.info("Legacy pipeline finished: " + loaded.size() + " mod(s) processed");
    }

    private void writeReport(Path target) {
        Path tmp = null;
        try {
            var report = new java.util.LinkedHashMap<String,Object>();
            report.put("version", LegacyBridge.VERSION);
            report.put("activeArchives", getLoadedCount());
            report.put("archives", loaded.stream().map(LegacyModContainer::toMap).toList());
            String json = new com.google.gson.GsonBuilder().setPrettyPrinting().create().toJson(report);
            java.nio.file.Files.createDirectories(target.getParent());
            tmp = java.nio.file.Files.createTempFile(target.getParent(), ".load-report-", ".json");
            java.nio.file.Files.writeString(tmp, json + "\n");
            LegacyArchiveCache.publish(tmp, target);
        } catch (Exception ex) {
            Logger.warn("Could not write load report: " + ex);
        } finally {
            try { if (tmp != null) java.nio.file.Files.deleteIfExists(tmp); } catch (java.io.IOException ignored) {}
        }
    }

    public static String sanitize(String jarName) {
        String s = jarName;
        int dot = s.lastIndexOf('.');
        if (dot > 0) s = s.substring(0, dot);
        StringBuilder sb = new StringBuilder();
        for (char ch : s.toLowerCase(java.util.Locale.ROOT).toCharArray()) {
            sb.append((ch >= 'a' && ch <= 'z') || (ch >= '0' && ch <= '9') || ch == '_' || ch == '-' ? ch : '_');
        }
        return sb.toString();
    }
}
