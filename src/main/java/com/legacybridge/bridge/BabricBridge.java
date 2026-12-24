package com.legacybridge.bridge;

import com.legacybridge.BridgeRuntime;
import com.legacybridge.FabricPaths;
import com.legacybridge.Logger;
import com.legacybridge.LegacyBridge;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

   
                                                     
  
                                                                 
                                                                     
                                                       
                                                     
  
                                                                         
                                                                           
                                                                      
                                                                        
                                                                   
                                                                           
                                                                         
  
                                                            
                                                                      
                                     
                              
                                                                                 
                                                     
                                                          
  
                                                                      
                                                                        
                                                                       
                                                                        
                                                               
   
public final class BabricBridge {

    private BabricBridge() {}

    public static class BabricMod {
        public File jar;
        public String id;
        public String version = "";
        public final Map<String, List<String>> entrypoints = new LinkedHashMap<String, List<String>>();
        public final List<String> mixinConfigs = new ArrayList<String>();
        public ClassLoader loader;
        public boolean entryOk;
        public String error;
    }

    private static volatile List<BabricMod> detected;
    private static final Object LOCK = new Object();

                                                                           
                                                                          
                                             
    public static boolean isBabric(String jarName) {
        List<BabricMod> d = detected;
        if (d == null) d = detect();
        for (BabricMod m : d) {
            if (m.jar != null && m.jar.getName().equals(jarName)) return true;
        }
        return false;
    }

                                                                        
    public static List<BabricMod> detect() {
        synchronized (LOCK) {
            if (detected != null) return detected;
            List<BabricMod> out = new ArrayList<BabricMod>();
            try {
                File[] roots = {
                        FabricPaths.gameDir().resolve("mods").resolve("babric").toFile(),
                        FabricPaths.gameDir().resolve("mods").toFile(),
                };
                for (File root : roots) {
                    File[] files = root.listFiles();
                    if (files == null) continue;
                    boolean inbox = root.getName().equals("babric");
                    for (File f : files) {
                        if (!f.isFile()) continue;
                        String ln = f.getName().toLowerCase(Locale.ROOT);
                        if (!ln.endsWith(".jar") && !ln.endsWith(".zip")) continue;
                        if (ln.contains("legacybridge")) continue;
                        BabricMod m = inspect(f, inbox);
                        if (m != null) out.add(m);
                    }
                }
            } catch (Throwable t) {
                Logger.warn("[babric] scan failed: " + t);
            }
            detected = out;
            if (!out.isEmpty()) {
                StringBuilder sb = new StringBuilder("[babric] claimed babric b1.7.3 mods:");
                for (BabricMod m : out) sb.append(' ').append(m.id).append(" (").append(m.jar.getName()).append(')');
                Logger.info(sb.toString());
            }
            return out;
        }
    }

                                                                                      
    private static BabricMod inspect(File jar, boolean inbox) {
        try {
            ZipFile zf = new ZipFile(jar);
            try {
                ZipEntry fmj = zf.getEntry("fabric.mod.json");
                if (fmj == null) return null;
                String meta = new String(readAll(zf.getInputStream(fmj)), "UTF-8");
                boolean hasSrc = inbox, hasCore = false, hasFabricApi = false;
                Enumeration<? extends ZipEntry> en = zf.entries();
                List<String> mixinCfgs = new ArrayList<String>();
                while (en.hasMoreElements()) {
                    ZipEntry e = en.nextElement();
                    String nm = e.getName();
                    if (nm.endsWith(".mixins.json") || nm.equals("mixins.json")) {
                        String mm = new String(readAll(zf.getInputStream(e)), "UTF-8");
                        if (mm.contains("\"mixins\"") || mm.contains("\"client\"")) mixinCfgs.add(nm);
                    }
                    if (hasSrc && hasCore) continue;
                    if (!nm.endsWith(".class")) continue;
                    byte[] data = readAll(zf.getInputStream(e));
                    if (indexOf(data, "net/minecraft/src/") >= 0) hasSrc = true;
                    if (indexOf(data, "net/minecraft/core/") >= 0) hasCore = true;
                    if (indexOf(data, "net/fabricmc/api/") >= 0) hasFabricApi = true;
                }
                if (!hasSrc || hasCore) return null;                                      
                BabricMod m = new BabricMod();
                m.jar = jar;
                m.mixinConfigs.addAll(mixinCfgs);
                parseMeta(meta, m);
                if (m.id == null) return null;
                if (!hasFabricApi && m.entrypoints.isEmpty()) return null;
                Logger.info("[babric] " + m.id + " claimed (" + (inbox ? "babric inbox" : "mods root scan")
                                + ", mixins=" + m.mixinConfigs + ")");
                return m;
            } finally {
                zf.close();
            }
        } catch (Throwable t) {
            return null;
        }
    }

    private static void parseMeta(String meta, BabricMod m) {
        try {
            Object rootObj = MiniJson.parse(meta);
            if (!(rootObj instanceof Map)) return;
            Map<?, ?> root = (Map<?, ?>) rootObj;
            Object id = root.get("id");
            if (id instanceof String) m.id = (String) id;
            Object ver = root.get("version");
            if (ver instanceof String) m.version = (String) ver;
            Object eps = root.get("entrypoints");
            if (eps instanceof Map) {
                for (Map.Entry<?, ?> e : ((Map<?, ?>) eps).entrySet()) {
                    List<String> vals = new ArrayList<String>();
                    if (e.getValue() instanceof List) {
                        for (Object v : (List<?>) e.getValue()) vals.add(String.valueOf(v));
                    } else {
                        vals.add(String.valueOf(e.getValue()));
                    }
                    m.entrypoints.put(String.valueOf(e.getKey()), vals);
                }
            }
        } catch (Throwable t) {
            Logger.warn("[babric] fabric.mod.json parse failed: " + t);
        }
    }

                                                                             
                                                                              
    static void extractAssets(File jar) {
        try {
            ZipFile zf = new ZipFile(jar);
            try {
                Enumeration<? extends ZipEntry> en = zf.entries();
                while (en.hasMoreElements()) {
                    ZipEntry e = en.nextElement();
                    String nm = e.getName();
                    if (!nm.startsWith("assets/") || e.isDirectory()) continue;
                    java.nio.file.Path out = FabricPaths.gameDir().resolve("legacybridge").resolve(nm);
                    if (Files.exists(out)) continue;
                    Files.createDirectories(out.getParent());
                    InputStream in = zf.getInputStream(e);
                    OutputStream os = Files.newOutputStream(out);
                    byte[] buf = new byte[8192];
                    int r;
                    while ((r = in.read(buf)) > 0) os.write(buf, 0, r);
                    os.close();
                    in.close();
                }
            } finally {
                zf.close();
            }
        } catch (Throwable t) {
            Logger.warn("[babric] asset extract failed for " + jar.getName() + ": " + t);
        }
    }

                                                                            
                                                                         
                                                                          
                                                                          
                                                                           
                                                                            
                                                                           
    public static void preLaunchSwap() {
        try {
            List<BabricMod> mods = detect();
            if (mods.isEmpty()) return;
            com.legacybridge.LegacyRemapper remapper = com.legacybridge.LegacyRemapper.create();
            if (!remapper.available()) {
                Logger.warn("[babric] remapper unavailable - root babric mods stay unremapped");
                return;
            }
            ClassLoader knot = BabricBridge.class.getClassLoader();
            java.lang.reflect.Field fl = null;
            Object urlLoader = null;
            for (Class<?> k = knot.getClass(); k != null && fl == null; k = k.getSuperclass()) {
                try { fl = k.getDeclaredField("urlLoader"); } catch (NoSuchFieldException ignored) { }
            }
            if (fl == null) {
                Logger.warn("[babric] knot urlLoader field not found - root swap skipped");
                return;
            }
            fl.setAccessible(true);
            urlLoader = fl.get(knot);
            if (!(urlLoader instanceof java.net.URLClassLoader)) {
                Logger.warn("[babric] knot urlLoader is not a URLClassLoader - root swap skipped");
                return;
            }
            java.net.URL[] urls = ((java.net.URLClassLoader) urlLoader).getURLs();
            java.lang.reflect.Constructor<?> ctor = null;
            for (BabricMod m : mods) {
                try {
                    boolean inbox = m.jar.getParentFile() != null
                                    && "babric".equals(m.jar.getParentFile().getName());
                    if (inbox) continue;                          
                    String want = "/" + m.jar.getName();
                    int idx = -1;
                    for (int i = 0; i < urls.length; i++) {
                        if (urls[i] == null) continue;
                        try {
                            String p = new java.net.URI(urls[i].toString()).getPath();
                            if (p != null && p.endsWith(want)) { idx = i; break; }
                        } catch (Throwable ignored) {
                        }
                    }
                    if (idx < 0) continue;
                                                    
                    File cacheDir = FabricPaths.gameDir().resolve("config")
                                    .resolve("legacybridge").resolve("cache").resolve("babric").toFile();
                    cacheDir.mkdirs();
                    File remapped = remapper.remapJar(m.jar, cacheDir, "");
                    java.net.URL newUrl = remapped.toURI().toURL();
                    if (!newUrl.equals(urls[idx])) {
                        java.net.URL[] newUrls = urls.clone();
                        newUrls[idx] = newUrl;
                        if (ctor == null) {
                            ctor = urlLoader.getClass().getDeclaredConstructor(java.net.URL[].class);
                            ctor.setAccessible(true);
                        }
                        Object newLoader = ctor.newInstance((Object) newUrls);
                        fl.set(knot, newLoader);
                        urls = newUrls;
                    }
                    m.loader = knot;
                    m.entryOk = true;                                      
                    Logger.info("[babric] " + m.id + ": fabric classpath entry swapped to remapped "
                                    + remapped.getName() + " (fabric-native load)");
                } catch (Throwable t) {
                    Logger.warn("[babric] " + m.id + ": preLaunch swap failed (" + t
                                    + ") - the unremapped fabric copy stays active");
                }
            }
        } catch (Throwable t) {
            Logger.warn("[babric] preLaunchSwap failed: " + t);
        }
    }

                                                                      
    public static void runEntrypoints(BabricMod m, ClassLoader loader) {
        m.loader = loader;
        try {
            extractAssets(m.jar);
        } catch (Throwable ignored) {
        }
        List<String> main = m.entrypoints.get("main");
        if (main != null) {
            for (String cn : main) runOne(m, loader, cn, "net.fabricmc.api.ModInitializer", "onInitialize");
        }
        List<String> client = m.entrypoints.get("client");
        if (client != null) {
            for (String cn : client) runOne(m, loader, cn, "net.fabricmc.api.ClientModInitializer", "onInitializeClient");
        }
        List<String> server = m.entrypoints.get("server");
        if (server != null) {
            for (String cn : server) runOne(m, loader, cn, "net.fabricmc.api.DedicatedServerModInitializer", "onInitializeServer");
        }
        if (!m.mixinConfigs.isEmpty()) {
            Logger.warn("[babric] " + m.id + ": mixin configs " + m.mixinConfigs
                            + " detected - engine-target mixin remap ships in the next babric increment"
                            + " (mod loads and runs without them)");
        }
    }

    private static void runOne(BabricMod m, ClassLoader loader, String cn, String iface, String method) {
        try {
            Class<?> k = Class.forName(cn, true, loader);
            Class<?> api = Class.forName(iface, true, LegacyBridge.class.getClassLoader());
            if (!api.isAssignableFrom(k)) {
                Logger.warn("[babric] " + m.id + ": entrypoint " + cn + " does not implement " + iface + " - skipped");
                return;
            }
            Object inst = k.getDeclaredConstructor().newInstance();
            api.getMethod(method).invoke(inst);
            m.entryOk = true;
            Logger.info("[babric] " + m.id + ": " + iface.substring(iface.lastIndexOf('.') + 1)
                            + "." + method + " OK (" + cn + ")");
        } catch (Throwable t) {
            Throwable c = t.getCause() != null ? t.getCause() : t;
            m.error = String.valueOf(c);
            Logger.error("[babric] " + m.id + ": entrypoint " + cn + " failed: " + c, c);
        }
    }

                                                   
    public static String describe(BabricMod m) {
        return "babric b1.7.3 mod " + m.id + " v" + m.version
                        + (m.entryOk ? " (entrypoints OK)" : (m.error != null ? " (FAILED: " + m.error + ")" : ""));
    }

    static int indexOf(byte[] data, String s) {
        byte[] pat = s.getBytes(java.nio.charset.StandardCharsets.US_ASCII);
        outer:
        for (int i = 0; i <= data.length - pat.length; i++) {
            for (int j = 0; j < pat.length; j++) {
                if (data[i + j] != pat[j]) continue outer;
            }
            return i;
        }
        return -1;
    }

    static byte[] readAll(InputStream in) throws Exception {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        int r;
        while ((r = in.read(buf)) > 0) bos.write(buf, 0, r);
        in.close();
        return bos.toByteArray();
    }
}
