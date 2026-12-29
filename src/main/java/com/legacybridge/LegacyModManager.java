package com.legacybridge;

import java.io.File;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import com.legacybridge.bridge.BabricBridge;
import com.legacybridge.bridge.LegacyBabricIntermediary;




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
        com.legacybridge.experimental.FutureLegacyInbox.append(gameDir,candidates,loaded);


        candidates.removeIf(r -> {
            LegacyUnsafeBaseEditGuard.Unsupported guard=LegacyUnsafeBaseEditGuard.unsupported(r);
            if(guard==null)return false;
            LegacyModContainer unsupported=new LegacyModContainer(r.modId==null?sanitize(r.jar.getName()):r.modId,r.jar.getName(),r.jar,r.kind,null);
            unsupported.status="unsupported";
            unsupported.version=guard.version();
            unsupported.error=guard.reason();
            unsupported.entryClasses.addAll(r.modClassNames);
            unsupported.parentJar=r.parentJar;
            unsupported.classRoot=r.classRoot==null?"":r.classRoot;
            loaded.add(unsupported);
            Logger.warn("[compatibility] "+r.jar.getName()+": "+guard.reason());
            return true;
        });
        LegacyMillenaireCompat.configureCandidates(candidates);
        LegacyConfigManager.configureBuiltinTargets(candidates);
        LegacyExternalPatches.discover(gameDir,candidates);
        Logger.info("Legacy mod scan: " + candidates.size() + " candidate(s) in " + modsDir);

        LegacyModProperties.prepare(candidates);


        LegacyRemapper remapper = LegacyRemapper.create();
        Logger.info("Remapper: " + remapper.describe());

        long remapStartedAt = System.nanoTime();
        java.util.List<com.legacybridge.bridge.BabricBridge.BabricMod> babricMods =
                        LegacyBabricNested.expand(com.legacybridge.bridge.BabricBridge.detect());
        boolean babricInboxPresent = false;
        for (com.legacybridge.bridge.BabricBridge.BabricMod bm : babricMods) {
            if (bm.inbox && bm.applies()) babricInboxPresent = true;
        }

        LegacyRemapCache cache = remapper.available() && !babricInboxPresent
                ? LegacyRemapCache.open(candidates) : null;
        java.util.List<File> cached = cache == null ? null : cache.read();
        for (LegacyModScanner.ScanResult r : candidates) {
            remapper.preScanHierarchy(r.jar, r.classRoot == null ? "" : r.classRoot);
        }


        StationApiBridge.init();
        LegacyBiomeResolver.resolve();
        if(com.legacybridge.experimental.FutureLegacyInbox.hasAdmitted()) net.minecraft.src.BiomeGenBase.ll$populateFuture();




        java.util.List<File> remappedJars = new java.util.ArrayList<File>();
        java.util.List<String> remappedRoots = new java.util.ArrayList<String>();

        List<BabricBridge.BabricMod> babricInbox = new ArrayList<>();
        java.util.Map<BabricBridge.BabricMod,File> babricInputs = new java.util.IdentityHashMap<>();
        java.util.Map<BabricBridge.BabricMod,File> babricArchives = new java.util.IdentityHashMap<>();
        java.util.Map<String,BabricBridge.BabricMod> babricById = new java.util.LinkedHashMap<>();
        for (BabricBridge.BabricMod bm : babricMods) {
            if(!bm.inbox) continue;
            babricInbox.add(bm);
            if(babricById.putIfAbsent(bm.id,bm)!=null) bm.fail("metadata","Duplicate Babric mod ID: "+bm.id);
        }
        var intermediaryHierarchy=new LegacyBabricIntermediary.SharedHierarchy();
        var intermediaryEligible=new ArrayList<BabricBridge.BabricMod>();
        for(BabricBridge.BabricMod bm:babricInbox) {
            if(!bm.failures.isEmpty()) continue;
            if(!bm.applies()) { bm.skipped.put("environment",bm.environment); continue; }
            String missing=BabricBridge.missingDependency(bm,babricById,false);
            if(missing!=null) { bm.fail("dependency","Required dependency unavailable: "+missing); continue; }
            try {
                if(!remapper.available()) throw new java.io.IOException("Legacy remapper unavailable");



                if(!bm.rawLibrary)intermediaryHierarchy.add(bm.jar);
                intermediaryEligible.add(bm);
            } catch(Throwable t) { bm.fail("remap",String.valueOf(t)); Logger.error("Failed to scan Babric source hierarchy "+bm.jar.getName(),t); }
        }
        intermediaryHierarchy.freeze();
        for(BabricBridge.BabricMod bm:intermediaryEligible) {
            try {



                File input=bm.rawLibrary?bm.jar:LegacyBabricIntermediary.normalize(bm.jar,FabricPaths.gameDir().resolve("config/legacybridge/cache/babric-intermediary").toFile(),intermediaryHierarchy,net.fabricmc.loader.api.FabricLoader.getInstance().getEnvironmentType()==net.fabricmc.api.EnvType.CLIENT);
                if(!bm.rawLibrary) remapper.preScanHierarchy(input, "");
                babricInputs.put(bm,input);
            } catch(Throwable t) { bm.fail("remap",String.valueOf(t)); Logger.error("Failed to normalize Babric mod "+bm.jar.getName(),t); }
        }
        long babricOrdinaryStarted=System.nanoTime();
        LegacyBabricRemapCache babricCache=LegacyBabricRemapCache.open(babricInbox,babricInputs,candidates,intermediaryHierarchy.cacheIdentity());
        var babricCached=babricCache==null?null:babricCache.read();
        if(babricCached!=null)Logger.info("[babric remap cache] reused "+babricCached.size()+" translated archives in "+(System.nanoTime()-babricOrdinaryStarted)/1000000L+" ms");
        for(BabricBridge.BabricMod bm:babricInbox) {
            File input=babricInputs.get(bm);
            if(input==null) continue;
            if(bm.rawLibrary) {remappedJars.add(input);remappedRoots.add("");babricArchives.put(bm,input);continue;}
            if(babricCached!=null){
                File remapped=babricCached.get(bm);
                remappedJars.add(remapped);remappedRoots.add("");babricArchives.put(bm,remapped);
                continue;
            }
            Path stage=null;
            try {
                Path target;
                if(babricCache!=null) {
                    try {
                        target=babricCache.folder(bm);
                        stage=java.nio.file.Files.createTempDirectory(target,".remap-");
                    } catch(java.io.IOException cacheFailure) {
                        Logger.warn("[babric remap cache] using ordinary staging for "+bm.id+": "+cacheFailure);
                        target=LegacyArchiveCache.remapDirectory(bm.jar,"babric");
                        stage=java.nio.file.Files.createTempDirectory(target,".remap-");
                    }
                } else {
                    target=LegacyArchiveCache.remapDirectory(bm.jar,"babric");
                    stage=java.nio.file.Files.createTempDirectory(target,".remap-");
                }
                File prepared=remapper.remapJar(input,stage.toFile(),"",bm.distribution==null?bm.jar:bm.distribution,com.legacybridge.bridge.LegacyStationLookup.declaredClasses(bm));
                if(prepared==null||!prepared.isFile()||!prepared.getCanonicalFile().getParentFile().equals(stage.toFile().getCanonicalFile())) throw new java.io.IOException("No freshly remapped Babric archive");
                try(java.util.zip.ZipFile zip=new java.util.zip.ZipFile(prepared)) { if(zip.size()==0) throw new java.io.IOException("Empty Babric archive"); }
                Path output=target.resolve(bm.jar.getName());
                try {
                    if(java.nio.file.Files.isSymbolicLink(output))throw new java.io.IOException("Unsafe remap output link");
                    LegacyArchiveCache.publish(prepared.toPath(),output);
                }catch(java.io.IOException cacheFailure){
                    if(babricCache==null||!prepared.isFile())throw cacheFailure;
                    Logger.warn("[babric remap cache] using ordinary output for "+bm.id+": "+cacheFailure);
                    output=LegacyArchiveCache.remapDirectory(bm.jar,"babric").resolve(bm.jar.getName());
                    if(java.nio.file.Files.isSymbolicLink(output))throw new java.io.IOException("Unsafe ordinary remap output link");
                    LegacyArchiveCache.publish(prepared.toPath(),output);
                }
                File remapped=output.toFile();
                remappedJars.add(remapped); remappedRoots.add(""); babricArchives.put(bm,remapped);
            } catch(Throwable t) { bm.fail("remap",String.valueOf(t)); Logger.error("Failed to prepare Babric mod "+bm.jar.getName(),t); }
            finally { if(stage!=null) try {
                try(var entries=java.nio.file.Files.newDirectoryStream(stage)) { for(Path path:entries) java.nio.file.Files.deleteIfExists(path); }
                java.nio.file.Files.deleteIfExists(stage);
            } catch(java.io.IOException e) { Logger.warn("Cannot remove Babric remap staging directory "+stage+": "+e); } }
        }

        if(babricCache!=null&&babricCached==null)babricCache.commit(babricArchives);
        if(babricCached==null&&!babricInputs.isEmpty())Logger.info("[babric remap] ordinary translation stage "+(System.nanoTime()-babricOrdinaryStarted)/1000000L+" ms");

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



        boolean apiFailed;
        do{
            apiFailed=false;
            for(var it=loadable.iterator();it.hasNext();){
                var r=it.next();
                if(r.futureApiProviders.values().stream().anyMatch(provider->!loadable.contains(provider))){
                    var fail=new LegacyModContainer(r.modId,r.jar.getName(),r.jar,r.kind,null);
                    fail.status="unsupported";fail.error="Canonical future API provider failed to prepare";loaded.add(fail);
                    int at=remappedJars.indexOf(r.preparedJar);if(at>=0){remappedJars.remove(at);remappedRoots.remove(at);}
                    it.remove();apiFailed=true;
                }
            }
        }while(apiFailed);
        if (cache != null && cached == null&&!apiFailed&&loadable.size()==candidates.size()) cache.commit(remappedJars);
        if (!candidates.isEmpty()) {
            Logger.info("[remap] " + (cached == null ? "prepared " : "reused ") + loadable.size()
                    + " archive(s) in " + (System.nanoTime() - remapStartedAt) / 1_000_000L + " ms");
        }
        var stationBase=babricInbox.stream().filter(bm->"station-api-base".equals(bm.id)&&babricArchives.containsKey(bm)).findFirst().orElse(null);
        if(stationBase!=null) try {
            for(File library:LegacyBabricLibraries.prepare(LegacyBridge.class.getClassLoader())) {remappedJars.add(library);remappedRoots.add("");}
        } catch(java.io.IOException failure) {stationBase.fail("libraries",String.valueOf(failure));Logger.error("Cannot prepare pinned Babric runtime libraries",failure);}
        ClassLoader sharedLoader;
        try {
            sharedLoader = new LegacyClassLoader(remappedJars.toArray(new File[0]),
                    remappedRoots.toArray(new String[0]),
                    LegacyBridge.class.getClassLoader());
            LegacyClassLoader.noteShared((LegacyClassLoader) sharedLoader);




            applyVerifiedBtwPeacefulOverlay((LegacyClassLoader) sharedLoader,loadable);



            for(var provider:loadable)for(String entry:provider.futureApiOwnedClasses)
                ((LegacyClassLoader)sharedLoader).selectVerifiedOverlay(entry.substring(0,entry.length()-6).replace('/','.'),provider.preparedJar,provider.classRoot);

        } catch (Throwable t) {
            Logger.error("Shared legacy classloader failed - falling back per-mod", t);
            sharedLoader = null;
        }
        java.util.Map<BabricBridge.BabricMod,LegacyModContainer> babricContainers=new java.util.IdentityHashMap<>();
        java.util.Map<BabricBridge.BabricMod,LegacyBabricFabricContainer> babricProviders=new java.util.IdentityHashMap<>();
        var pending=new java.util.LinkedHashSet<BabricBridge.BabricMod>();
        for(BabricBridge.BabricMod bm:babricInbox) {
            File archive=babricArchives.get(bm);
            LegacyModContainer bc=new LegacyModContainer(bm.id,bm.jar.getName(),bm.jar,"babric",sharedLoader,archive);
            bc.version=bm.version; bc.displayName=bm.displayName; bc.parentJar=bm.distribution;
            bc.babricParentId=bm.parentId;bc.babricParentLocation=bm.parentLocation;
            babricContainers.put(bm,bc); loaded.add(bc);
            if(archive!=null&&bm.failures.isEmpty()&&bm.applies()&&sharedLoader instanceof LegacyClassLoader legacyLoader) {
                try {
                    LegacyBabricFabricContainer provider=new LegacyBabricFabricContainer(bc);
                    try { LegacyModMenuBridge.stageBabric(provider); } catch(Throwable failure) {provider.close();throw failure;}
                    bc.babricProvider=provider;
                    babricProviders.put(bm,provider);bm.loader=sharedLoader;
                    BridgeRuntime.bindOwner(sharedLoader,bc);pending.add(bm);
                } catch(Throwable failure) {bm.fail("metadata",String.valueOf(failure));Logger.error("Cannot expose Babric metadata for "+bm.id,failure);}
            }
        }
        var eventPending=new java.util.LinkedHashSet<>(pending);
        var orderedEvents=new ArrayList<BabricBridge.BabricMod>();
        while(!eventPending.isEmpty()) {
            boolean progressed=false;
            for(var bm:new ArrayList<>(eventPending)) {
                if(BabricBridge.pendingDependency(bm,babricById,eventPending)) continue;
                eventPending.remove(bm);progressed=true;
                boolean ready=true;
                for(String required:bm.dependencies.keySet()) {
                    var dependency=babricById.get(required);
                    if(dependency!=null&&dependency.applies()&&(!babricProviders.containsKey(dependency)||!orderedEvents.contains(dependency))) {ready=false;break;}
                }
                if(ready) orderedEvents.add(bm);
            }
            if(!progressed) break;
        }
        com.legacybridge.bridge.LegacyBabricEntrypoints.install(sharedLoader,orderedEvents,babricProviders);
        com.legacybridge.bridge.LegacyGcapiLifecycle.initialize(sharedLoader,orderedEvents,babricProviders);
        com.legacybridge.bridge.LegacyStationEvents.initialize(sharedLoader,orderedEvents,babricProviders);
        com.legacybridge.bridge.LegacyStationContent.dispatch(sharedLoader,orderedEvents);
        com.legacybridge.bridge.LegacyStationLanguage.initialize(sharedLoader,orderedEvents,babricProviders);
        while(!pending.isEmpty()) {
            boolean progressed=false;
            for(var bm:new ArrayList<>(pending)) {
                if(BabricBridge.pendingDependency(bm,babricById,pending)) continue;
                pending.remove(bm); progressed=true;
                for(var child:bm.children) if(child.applies()&&!"loaded".equals(child.status())) bm.unsupported.put("nested:"+child.id,child.status()+(child.error==null?"":": "+child.error));
                String missing=BabricBridge.missingDependency(bm,babricById);
                if(missing!=null) { bm.fail("dependency","Required dependency unavailable: "+missing); continue; }
                var bc=babricContainers.get(bm);
                ClassLoader previous=Thread.currentThread().getContextClassLoader();
                BridgeRuntime.pushOwner(bc);
                try {
                    Thread.currentThread().setContextClassLoader(sharedLoader);
                    BabricBridge.runEntrypoints(bm,sharedLoader);
                } catch(Throwable t) { bm.fail("entrypoints",String.valueOf(t)); Logger.error("Failed to load Babric mod "+bm.jar.getName(),t); }
                finally { Thread.currentThread().setContextClassLoader(previous); BridgeRuntime.popOwner(); }
            }
            if(!progressed) {
                for(var bm:pending) bm.fail("dependency","Cyclic Babric dependency order unsupported");
                break;
            }
        }
        for(var bm:babricInbox) {
            var bc=babricContainers.get(bm);
            bc.status=bm.status(); bc.error=bm.error;
            bc.entryClasses.addAll(bm.successful); bc.failures.putAll(bm.failures);
            bc.skipped.putAll(bm.skipped); bm.unsupported.forEach((key,value)->bc.skipped.put("unsupported:"+key,value));
            if(bc.babricProvider!=null) {
                if(!bc.active()) {LegacyModMenuBridge.removeBabric(bc.babricProvider);bc.babricProvider=null;}
                else if(sharedLoader instanceof LegacyClassLoader legacyLoader) legacyLoader.noteBabricProvider(bc.babricProvider);
            }
            Logger.info("[babric] "+bm.id+" "+bc.status+(bc.error==null?"":": "+bc.error)+(bm.unsupported.isEmpty()?"":"; unsupported="+bm.unsupported));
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





        orderExactAdvancedMachines(entrypointOrder);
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
        forge.oredict.OreRecipe.flush();
        for (LegacyModContainer c : legacy) if (c.active()) configManager.generateFor(c);



        try {
            LegacyNamekCompat.registerTiles();
            LegacyDonorTileMappings.register(loaded);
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
            try{LegacyMangoTwilightDimension.register();}catch(Throwable t){Logger.error("Twilight dimension registration failed",t);}
            try{LegacyMoonDimension.register();}catch(Throwable t){Logger.error("Moon dimension registration failed",t);}
            try{com.legacybridge.bridge.LegacyNfcCheeseland.register();}catch(Throwable t){Logger.error("NFC Cheeseland dimension registration failed",t);}
            try{com.legacybridge.bridge.LegacyNfcCraving.register();}catch(Throwable t){Logger.error("NFC craving progression registration failed",t);}
            try{LegacyLabyrinthDimension.register();}catch(Throwable t){Logger.error("Labyrinth dimension registration failed",t);}
        } finally {
            writeReport(gameDir.resolve("config/legacybridge/load-report.json"));
        }


        LegacyRegistryBridge.dumpRegistered(gameDir.resolve("config/legacybridge/registry-dump.txt"));
        Logger.info("Legacy pipeline finished: " + loaded.size() + " mod(s) processed");
    }

    public static void refreshRuntimeReport() {
        if(INSTANCE!=null)INSTANCE.writeReport(FabricPaths.gameDir().resolve("config/legacybridge/load-report.json"));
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

    private static void applyVerifiedBtwPeacefulOverlay(LegacyClassLoader loader,List<LegacyModScanner.ScanResult> loadable){
        LegacyModScanner.ScanResult btw=null,peaceful=null;
        try{
            for(var source:loadable){
                if(!source.modClassNames.contains("mod_FCBetterThanWolves")&&!source.modClassNames.contains("mod_BTWPeaceful"))continue;
                String sha=java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(java.nio.file.Files.readAllBytes(source.jar.toPath())));
                if(source.modClassNames.contains("mod_FCBetterThanWolves")&&"4f01497b3556309c105858211d0aff40d1b21a5d58dffa58e8bb4afab7e12e78".equals(sha))btw=source;
                if(source.modClassNames.contains("mod_BTWPeaceful")&&"b6c3f5e68067be86f011f1180459be55033cf3d60992bb2c632577df4fe44041".equals(sha))peaceful=source;
            }
            if(btw!=null&&peaceful!=null)loader.selectVerifiedOverlay("FCTileEntityMillStone",peaceful.preparedJar,peaceful.classRoot);
        }catch(Exception|LinkageError failure){Logger.warn("[legacy-overlay] BTW Peaceful unavailable: "+failure);}
    }

    static void orderExactAdvancedMachines(List<LegacyModScanner.ScanResult> entrypointOrder){
        LegacyModScanner.ScanResult base=null,addon=null;
        for(var r:entrypointOrder){
            if(r.modClassNames.contains("mod_IC2")){if(base!=null)return;base=r;}
            if(r.modClassNames.contains("mod_IC2_AdvMachine")){if(addon!=null)return;addon=r;}
        }
        if(base==null||addon==null)return;
        if(!exactEntrypointArchive(base,"ic2","c6653359f6e6dbbb3d5a49945f25d27abed30c08a58b03b1fae5dca6198e682d")
                ||!exactEntrypointArchive(addon,"ic2_advmachine","210752a14a67c3651681842c38082de85214c4c0f1b91d58cbcad4f908a6a1cc"))return;
        if(LegacyIdMap.blockContaminatedAdvancedMachinesManifest())return;
        if(entrypointOrder.indexOf(addon)>entrypointOrder.indexOf(base))return;
        entrypointOrder.remove(addon);
        entrypointOrder.add(entrypointOrder.indexOf(base)+1,addon);
        Logger.info("[bootstrap] exact Advanced Machines v1.00 deferred until IndustrialCraft 2 v1.00 base entrypoint");
    }

    private static boolean exactEntrypointArchive(LegacyModScanner.ScanResult candidate,String id,String sha){
        if(!id.equals(candidate.modId)||!"modloader".equals(candidate.kind)||candidate.jar==null
                ||candidate.modClassNames.size()!=1||(candidate.classRoot!=null&&!candidate.classRoot.isEmpty()))return false;
        try{
            return sha.equals(java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(java.nio.file.Files.readAllBytes(candidate.jar.toPath()))));
        }catch(Exception|LinkageError failure){return false;}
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
