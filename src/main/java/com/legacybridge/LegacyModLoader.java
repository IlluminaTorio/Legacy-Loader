package com.legacybridge;

import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.zip.ZipFile;

   
                                                                                
                                                                         
   
public final class LegacyModLoader {

    private LegacyModLoader() {
    }

    public static LegacyModContainer loadMod(LegacyModScanner.ScanResult r, LegacyRemapper remapper) throws Exception {
        return loadMod(r, remapper, null);
    }

                                                                       
    public static File prepareRemappedJar(LegacyModScanner.ScanResult r, LegacyRemapper remapper) throws Exception {
        return prepareRemappedJar(r, remapper, null);
    }

    static File prepareRemappedJar(LegacyModScanner.ScanResult r, LegacyRemapper remapper, Path cacheFolder)
            throws Exception {
        File loadTarget = r.jar;
        if (remapper.available()) {
            String root = r.classRoot == null ? "" : r.classRoot;
            Path staging = null;
            try {
                Path targetDir;
                try {
                    targetDir = cacheFolder == null ? LegacyArchiveCache.remapDirectory(r.jar, root)
                            : Files.createDirectories(cacheFolder);
                } catch (java.io.IOException denied) {
                    if (cacheFolder == null) throw denied;
                    targetDir = LegacyArchiveCache.remapDirectory(r.jar, root);
                }
                staging = Files.createTempDirectory(targetDir, ".remap-");
                File candidate = remapper.remapJar(r.jar, staging.toFile(), root);
                if (candidate == null || !candidate.isFile()
                        || !candidate.getCanonicalFile().getParentFile().equals(staging.toFile().getCanonicalFile())) {
                    throw new java.io.IOException("No freshly remapped archive in staging");
                }
                                                                                            
                try (ZipFile checked = new ZipFile(candidate)) {
                    if (checked.size() == 0) throw new java.io.IOException("Empty remapped archive");
                }
                Path output = targetDir.resolve(r.jar.getName());
                LegacyArchiveCache.publish(candidate.toPath(), output);
                loadTarget = output.toFile();
                Logger.info("Remapped " + r.jar.getName() + " -> " + loadTarget.getName() + " (root '" + root + "')");
            } catch (Exception | LinkageError t) {
                Logger.error("Remapping failed for " + r.jar.getName() + ", loading original archive", t);
            } finally {
                if (staging != null) {
                    try {
                        try (java.nio.file.DirectoryStream<Path> entries = Files.newDirectoryStream(staging)) {
                            for (Path entry : entries) Files.deleteIfExists(entry);
                        }
                        Files.deleteIfExists(staging);
                    } catch (java.io.IOException t) {
                        Logger.warn("Cannot remove remap staging directory " + staging + ": " + t);
                    }
                }
            }
        }
        r.preparedJar = loadTarget;
        return loadTarget;
    }

       
                                                                            
                                                                             
                                       
       
    public static LegacyModContainer loadMod(LegacyModScanner.ScanResult r, LegacyRemapper remapper,
                                             ClassLoader sharedLoader) throws Exception {
        LegacyModContainer container = instantiateForBootstrap(r, remapper, sharedLoader);
        finishLoading(container);
        return container;
    }

                                                                                            
    static LegacyModContainer instantiateForBootstrap(LegacyModScanner.ScanResult r, LegacyRemapper remapper,
                                                      ClassLoader sharedLoader) throws Exception {
        String id = r.modId != null ? r.modId : LegacyModManager.sanitize(r.jar.getName());
                                                                              
                                                                           
        com.legacybridge.LegacyConfigManager.PatchData pd = null;
        try {
            pd = LegacyConfigManager.patchFor(id, r.jar, r.parentJar);
        } catch (Throwable ignored) {
        }
        if (pd != null && pd.meta != null && pd.meta.id != null) {
            String cand = pd.meta.id.trim().toLowerCase(java.util.Locale.ROOT);
            boolean ok = cand.length() >= 2 && cand.length() <= 32;
            for (char ch : cand.toCharArray()) {
                if (!((ch >= 'a' && ch <= 'z') || (ch >= '0' && ch <= '9') || ch == '_' || ch == '-')) { ok = false; break; }
            }
            if (ok && !cand.equals(id)) {
                Logger.info("[patch] " + r.jar.getName() + ": mod id \"" + id + "\" -> \"" + cand + "\" (patched)");
                id = cand;
                r.modId = cand;
            }
        }
        Logger.info("Loading legacy mod: " + r.jar.getName() + " [" + r.kind + "] as " + id
                + (r.classRoot != null && r.classRoot.length() > 0 ? " (root " + r.classRoot + ")" : ""));

        File loadTarget = r.preparedJar == null ? prepareRemappedJar(r, remapper) : r.preparedJar;

        LegacyClassLoader cl = sharedLoader instanceof LegacyClassLoader
                ? (LegacyClassLoader) sharedLoader
                : new LegacyClassLoader(new File[]{loadTarget}, new String[]{r.classRoot}, LegacyBridge.class.getClassLoader());
        LegacyModContainer c = new LegacyModContainer(id, r.jar.getName(), r.jar, r.kind, cl, loadTarget);
        c.classRoot = r.classRoot == null ? "" : r.classRoot;
        c.parentJar = r.parentJar;                                                     
                                                                              
                                                           
        if (pd != null && pd.meta != null) {
            if (pd.meta.name != null && pd.meta.name.length() > 0) c.displayName = pd.meta.name;
            if (pd.meta.version != null && pd.meta.version.length() > 0) c.patchVersion = pd.meta.version;
            if (pd.meta.description != null) c.description = pd.meta.description;
            if (pd.meta.icon != null) c.iconPath = pd.meta.icon;
            if (pd.meta.authors != null) c.authors = pd.meta.authors;
            if (pd.meta.license != null) c.license = pd.meta.license;
            if (pd.meta.website != null) c.website = pd.meta.website;
        }
        BridgeRuntime.bindOwner(cl, c);
        c.version = readVersion(r.jar);

                                                                                
                                                                                
        Thread previous = Thread.currentThread();
        ClassLoader oldTccl = previous.getContextClassLoader();
        previous.setContextClassLoader(cl);
        BridgeRuntime.pushOwner(c);
        try {
            return instantiate(r, c, cl);
        } finally {
            BridgeRuntime.popOwner();
            previous.setContextClassLoader(oldTccl);
        }
    }

    private static LegacyModContainer instantiate(LegacyModScanner.ScanResult r,
                                                  LegacyModContainer c,
                                                  LegacyClassLoader cl) {
        if(LegacyQuickHealCompat.skipOnDedicated(c)){
            c.status="skipped";c.skipped.put("mod_QuickHeal","exact client-only source archive on dedicated server");
            Logger.info("[QuickHeal] client-only source not initialized on dedicated server");return c;
        }
        if (r.modClassNames.isEmpty()) {
            c.status = (LegacyDeathChestBaseCompat.activate(c) || LegacyDoubleDoorCompat.activate(c) || LegacyLavaFurnaceCompat.activate(c) || LegacyInstaFurnaceCompat.activate(c) || LegacyRefreshingBedsCompat.activate(c) || LegacyBoatsNoBreakCompat.activate(c) || LegacyOldLaddersCompat.activate(c) || LegacyBetterFoodCompat.activate(c) || LegacyLazyMinerCompat.activate(c)) ? "loaded" : "library";
            return c;
        }
        for (String cls : r.modClassNames) {
            if (!LegacyModProperties.enabled(cls)) {
                c.skipped.put(cls, "disabled in ModLoader.cfg");
                continue;
            }
            String origin = cl.jarOfClass(cls);
            if (origin != null && !new File(origin).equals(c.loadedJar.getAbsoluteFile())) {
                String reason = "duplicate entry already provided by " + new File(origin).getName();
                c.skipped.put(cls, reason);
                Logger.warn("[load] " + cls + " in " + c.jarName + ": " + reason);
                continue;
            }
            Object inst = null;
            try {
                Class<?> modClass = Class.forName(cls, false, cl);
                                                                             
                                                                            
                boolean baseMod = net.minecraft.src.BaseMod.class.isAssignableFrom(modClass);
                if (!baseMod && r.modClassNames.size() > 1) {
                    c.skipped.put(cls, "helper class");
                    continue;
                }
                LegacyModProperties.apply(modClass);
                var ctor = modClass.getDeclaredConstructor();
                if (!ctor.canAccess(null)) ctor.setAccessible(true);
                inst = ctor.newInstance();
                if (baseMod) BridgeRuntime.registerMod(inst, cl);
                else c.baseMods.add(inst);                                           
                                                                               
                                                                               
                java.lang.invoke.MethodHandle method = BridgeRuntime.findLifecycleMethod(modClass, "load");
                if (method != null) method.invoke(inst);
                c.entryClasses.add(cls);
                if ("?".equals(c.version)) c.version = modVersion(inst);
            } catch (Throwable t) {
                if (t instanceof VirtualMachineError vm) throw vm;
                if (t instanceof ThreadDeath death) throw death;
                BridgeRuntime.discardFailed(c, cls, inst);
                c.failure(cls, t);
                Logger.error("Cannot initialize " + cls + " in " + c.jarName, t);
            }
        }
        if (c.entryClasses.isEmpty()) {
            c.status = c.error != null ? "failed" : c.skipped.values().stream()
                    .allMatch(v -> v.startsWith("disabled")) ? "disabled" : "skipped";
        } else {
            c.status = c.error == null ? "loaded" : "partial";
        }
        LegacySpongesBaseCompat.activate(c);
        LegacyBRHFoodCompat.activate(c);
        return c;
    }

    private static String modVersion(Object instance) {
        for (String name : new String[]{"Version", "getVersion"}) {
            try {
                var method = instance.getClass().getMethod(name);
                if (method.getReturnType() != String.class) continue;
                if (!method.canAccess(instance)) method.setAccessible(true);
                String value = (String) method.invoke(instance);
                if (value != null && !value.isBlank() && !value.equals("?")) return value;
            } catch (Exception | LinkageError ignored) {}
        }
        return "?";
    }

       
                                                                            
                                                                               
       
    static void finishLoading(LegacyModContainer c) {
        if (c == null || !c.active()) return;
        synchronized (c) {
            if (c.finishedLegacyCallbacks) return;
            c.finishedLegacyCallbacks = true;
        }
        Thread thread = Thread.currentThread();
        ClassLoader previous = thread.getContextClassLoader();
        thread.setContextClassLoader(c.classLoader);
        BridgeRuntime.pushOwner(c);
        try {
            for (Object mod : new java.util.ArrayList<Object>(c.baseMods)) {
                try {
                    java.lang.invoke.MethodHandle method = BridgeRuntime.findLifecycleMethod(mod.getClass(), "modsLoaded");
                    if (method != null) method.invoke(mod);
                    LegacyBetterBlocksCompat.apply(c,mod);
                    LegacyStackablesCompat.apply(c,mod);
                } catch (Throwable t) {
                    if (t instanceof VirtualMachineError vm) throw vm;
                    c.failure(mod.getClass().getName() + ".ModsLoaded", t);
                    c.status = "partial";
                    Logger.error("modsLoaded() failed for " + mod.getClass().getName(), t);
                }
            }
        } finally {
            BridgeRuntime.popOwner();
            thread.setContextClassLoader(previous);
        }
    }

                                                                       
    private static String readVersion(File jar) {
        try (ZipFile zip = LegacyArchiveLayout.open(jar)) {
            var manifest = zip.getEntry("META-INF/MANIFEST.MF");
            if (manifest != null && manifest.getSize() <= 1048576) {
                try (InputStream in = zip.getInputStream(manifest)) {
                    var attributes = new java.util.jar.Manifest(in).getMainAttributes();
                    String version = attributes.getValue("Implementation-Version");
                    if (version == null) version = attributes.getValue("Version");
                    if (version != null) return version;
                }
            }
            var info = zip.getEntry("mcmod.info");
            if (info != null && info.getSize() <= 1048576) {
                try (InputStream in = zip.getInputStream(info)) {
                    var value = com.google.gson.JsonParser.parseString(
                            new String(in.readNBytes(1048576), java.nio.charset.StandardCharsets.UTF_8));
                    if (value.isJsonArray() && value.getAsJsonArray().size() > 0) value = value.getAsJsonArray().get(0);
                    if (value.isJsonObject() && value.getAsJsonObject().has("version"))
                        return value.getAsJsonObject().get("version").getAsString();
                }
            }
        } catch (java.io.IOException | RuntimeException ignored) {}
        return "?";
    }
}
