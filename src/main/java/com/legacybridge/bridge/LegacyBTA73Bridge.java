package com.legacybridge.bridge;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.commons.ClassRemapper;
import org.objectweb.asm.commons.Remapper;

import com.legacybridge.FabricPaths;
import com.legacybridge.Logger;

   
                                                        
  
                                                                            
                                                                          
                                                                         
                                             
  
            
                                                                     
                                                                            
                                                                           
                                                                            
                                                                          
                                          
                                                                            
                                                                           
                                                                            
                   
                                                                           
                                                                           
                                                                          
                                                                    
                                                                      
                                                                          
                                                     
  
                                                                          
                                                                            
                                                 
   
public final class LegacyBTA73Bridge {

    private LegacyBTA73Bridge() {
    }

    private static final String RENDERER_CACHE_ABI = "render-owner4-buried1";

                                
    static class ClaimedMod {
        File jar;
        String id;
        boolean fromInbox;
        Map<String, List<String>> entrypoints = new LinkedHashMap<String, List<String>>();
        List<String> mixinConfigs = new ArrayList<String>();
        int lastClassCount;
    }

                                                                          
                                                                           
                                                                          
                                                                           
                                   
    private static final java.util.Set<String> fabricActive =
                    java.util.Collections.synchronizedSet(new java.util.HashSet<String>());

                                                                 
    private static volatile Map<String, ClaimedMod> claimed;
    private static final Object SCAN_LOCK = new Object();

                                                                            
                                                                           
                                                                          
                                                         
                                                                           
                                                                          
    public static boolean isNative801Mod(String modId) {
        return modId != null && NATIVE_801_WHITELIST.contains(modId.toLowerCase(Locale.ROOT));
    }

    public static Set<String> active73Namespaces() {
        Set<String> out = new java.util.HashSet<String>(fabricActive);
        Map<String, ClaimedMod> c = claimed;
        if (c != null) out.addAll(c.keySet());
        return out;
    }

                                                                          
    private static volatile Set<String> markers;

                                                                          
    static volatile Map<String, String> classRenames = new HashMap<String, String>();
                                                                             
    static volatile Map<String, String> methodRedirects = new HashMap<String, String>();
                                                                
    static volatile Set<String> redirectOwners = new HashSet<String>();
                                                                                                 
    static volatile Map<String, String> fieldRedirects = new HashMap<String, String>();

    static {
        loadMappings();
    }

                                                                             

    private static void loadMappings() {
        try {
            InputStream in = LegacyBTA73Bridge.class.getClassLoader()
                            .getResourceAsStream("assets/legacybridge/mappings/bta73-to-bta801.json");
            if (in == null) {
                Logger.warn("[bta73] mapping file missing - 7.3x support disabled");
                return;
            }
            String s = new String(readAll(in), "UTF-8");
            Object rootObj = MiniJson.parse(s);
            if (!(rootObj instanceof Map)) {
                Logger.warn("[bta73] mapping file malformed - 7.3x support disabled");
                return;
            }
            Map<?, ?> root = (Map<?, ?>) rootObj;
            Map<String, String> ren = new HashMap<String, String>();
            Object cr = root.get("class_renames");
            if (cr instanceof Map) {
                for (Map.Entry<?, ?> e : ((Map<?, ?>) cr).entrySet()) {
                    ren.put(String.valueOf(e.getKey()), String.valueOf(e.getValue()));
                }
            }
            Map<String, String> fred = new HashMap<String, String>();
            Object fr = root.get("field_redirects");
            if (fr instanceof Map) {
                for (Map.Entry<?, ?> e : ((Map<?, ?>) fr).entrySet()) {
                    fred.put(String.valueOf(e.getKey()), String.valueOf(e.getValue()));
                }
            }
            Map<String, String> redir = new HashMap<String, String>();
            Set<String> owners = new HashSet<String>();
            Object mr = root.get("method_redirects");
            if (mr instanceof List) {
                for (Object o : (List<?>) mr) {
                    if (!(o instanceof Map)) continue;
                    Map<?, ?> m = (Map<?, ?>) o;
                    String key = String.valueOf(m.get("owner73")) + "\t"
                                    + String.valueOf(m.get("name")) + "\t"
                                    + String.valueOf(m.get("desc"));
                    redir.put(key, String.valueOf(m.get("new_name")));
                    owners.add(String.valueOf(m.get("owner73")));
                }
            }
                                                                
                                                                       
                                                                       
                                                                          
                                                                        
                                                                   
                                                                     
            Object mren = root.get("member_renames");
            if (mren instanceof Map) {
                Object mm = ((Map<?, ?>) mren).get("methods");
                if (mm instanceof Map) {
                    for (Map.Entry<?, ?> e : ((Map<?, ?>) mm).entrySet()) {
                        MixinRemap73.methodRenames.put(
                                        String.valueOf(e.getKey()), String.valueOf(e.getValue()));
                    }
                }
                Object fm = ((Map<?, ?>) mren).get("fields");
                if (fm instanceof Map) {
                    for (Map.Entry<?, ?> e : ((Map<?, ?>) fm).entrySet()) {
                        MixinRemap73.fieldRenames.put(
                                        String.valueOf(e.getKey()), String.valueOf(e.getValue()));
                    }
                }
                Logger.info("[bta73] member renames: " + MixinRemap73.methodRenames.size()
                                + " methods, " + MixinRemap73.fieldRenames.size() + " fields");
            }
            classRenames = ren;
            methodRedirects = redir;
            redirectOwners = owners;
            fieldRedirects = fred;
            Logger.info("[bta73] mappings: " + ren.size() + " class renames, "
                            + redir.size() + " method redirects, "
                            + fred.size() + " field redirects");
                                                                             
                                                               
            try {
                InputStream sd = LegacyBTA73Bridge.class.getClassLoader()
                                .getResourceAsStream("assets/legacybridge/mappings/bta73-sigdrift.json");
                if (sd != null) {
                    Object sdObj = MiniJson.parse(new String(readAll(sd), "UTF-8"));
                    if (sdObj instanceof Map) {
                        int n = 0;
                        for (Map.Entry<?, ?> ce : ((Map<?, ?>) sdObj).entrySet()) {
                            String cls = String.valueOf(ce.getKey());
                            if (!(ce.getValue() instanceof Map)) continue;
                            Map<String, Map<String, String>> byName =
                                            new HashMap<String, Map<String, String>>();
                            for (Map.Entry<?, ?> ne : ((Map<?, ?>) ce.getValue()).entrySet()) {
                                String mname = String.valueOf(ne.getKey());
                                if (!(ne.getValue() instanceof Map)) continue;
                                Map<String, String> dd = new HashMap<String, String>();
                                for (Map.Entry<?, ?> de : ((Map<?, ?>) ne.getValue()).entrySet()) {
                                    dd.put(String.valueOf(de.getKey()), String.valueOf(de.getValue()));
                                    n++;
                                }
                                byName.put(mname, dd);
                            }
                            MixinRemap73.sigDrift.put(cls, byName);
                        }
                        Logger.info("[bta73] sig-drift table: " + n
                                        + " drifted methods in " + MixinRemap73.sigDrift.size() + " classes");
                    }
                }
            } catch (Throwable t) {
                Logger.warn("[bta73] sig-drift table load failed: " + t);
            }
                                                               
            try {
                InputStream fm = LegacyBTA73Bridge.class.getClassLoader()
                                .getResourceAsStream("assets/legacybridge/mappings/bta73-final-methods.json");
                if (fm != null) {
                    Object fmObj = MiniJson.parse(new String(readAll(fm), "UTF-8"));
                    if (fmObj instanceof Map) {
                        int nf = 0;
                        for (Map.Entry<?, ?> ce : ((Map<?, ?>) fmObj).entrySet()) {
                            String cls = String.valueOf(ce.getKey());
                            if (!(ce.getValue() instanceof Map)) continue;
                            Map<String, String> mm = new HashMap<String, String>();
                            for (Map.Entry<?, ?> me : ((Map<?, ?>) ce.getValue()).entrySet()) {
                                mm.put(String.valueOf(me.getKey()), String.valueOf(me.getValue()));
                                if ("F".equals(me.getValue())) nf++;
                            }
                            MixinRemap73.finalMethods.put(cls, mm);
                        }
                        Logger.info("[bta73] final-methods table: " + nf + " finals in "
                                        + MixinRemap73.finalMethods.size() + " classes");
                    }
                }
                InputStream fredirect = LegacyBTA73Bridge.class.getClassLoader()
                                .getResourceAsStream("assets/legacybridge/mappings/bta73-final-redirects.json");
                if (fredirect != null) {
                    Object frObj = MiniJson.parse(new String(readAll(fredirect), "UTF-8"));
                    if (frObj instanceof Map) {
                        int nr = 0;
                        for (Map.Entry<?, ?> ce : ((Map<?, ?>) frObj).entrySet()) {
                            String cls = String.valueOf(ce.getKey());
                            if (!(ce.getValue() instanceof Map)) continue;
                            Map<String, Map<String, String>> mm = new HashMap<String, Map<String, String>>();
                            for (Map.Entry<?, ?> me : ((Map<?, ?>) ce.getValue()).entrySet()) {
                                if (!(me.getValue() instanceof Map)) continue;
                                Map<String, String> rd = new HashMap<String, String>();
                                for (Map.Entry<?, ?> re : ((Map<?, ?>) me.getValue()).entrySet()) {
                                    rd.put(String.valueOf(re.getKey()), String.valueOf(re.getValue()));
                                }
                                mm.put(String.valueOf(me.getKey()), rd);
                                nr++;
                            }
                            MixinRemap73.finalRedirects.put(cls, mm);
                        }
                        Logger.info("[bta73] final-redirects table: " + nr + " entries");
                    }
                }
            } catch (Throwable t) {
                Logger.warn("[bta73] final-methods table load failed: " + t);
            }
        } catch (Throwable t) {
            Logger.warn("[bta73] mapping load failed: " + t);
        }
    }

                                                                             

                                                                 
    private static Map<String, ClaimedMod> claimedMods() {
        Map<String, ClaimedMod> c = claimed;
        if (c != null) return c;
        synchronized (SCAN_LOCK) {
            if (claimed != null) return claimed;
            Map<String, ClaimedMod> out = new LinkedHashMap<String, ClaimedMod>();
            try {
                                                                             
                                                                            
                                                                        
                File inbox = FabricPaths.gameDir().resolve("mods").resolve("legacy73").toFile();
                File[] inboxFiles = inbox.listFiles();
                if (inboxFiles != null) {
                    for (File f : inboxFiles) {
                        if (!f.isFile()) continue;
                        String ln = f.getName().toLowerCase(Locale.ROOT);
                        if (!ln.endsWith(".jar") && !ln.endsWith(".zip")) continue;
                        if (ln.contains("legacybridge")) continue;
                        ClaimedMod cm = inspectInbox(f);
                        if (cm != null) out.put(cm.id, cm);
                    }
                }
                File mods = FabricPaths.gameDir().resolve("mods").toFile();
                File[] files = mods.listFiles();
                if (files != null) {
                    for (File f : files) {
                        if (!f.isFile()) continue;
                        String ln = f.getName().toLowerCase(Locale.ROOT);
                        if (!ln.endsWith(".jar") && !ln.endsWith(".zip")) continue;
                        if (ln.contains("legacybridge")) continue;
                        ClaimedMod cm = inspect(f);
                        if (cm != null) out.put(cm.id, cm);
                                                                                
                                                                                 
                                                                                 
                                                                             
                                                                       
                    }
                }
            } catch (Throwable t) {
                Logger.warn("[bta73] mods scan failed: " + t);
            }
            claimed = out;
            if (!out.isEmpty()) {
                Logger.info("[bta73] claimed 7.3x mods (fabric loader will skip them): "
                                + out.keySet());
            }
            return out;
        }
    }

                                                                                     

       
                                                                       
                                                                            
                                                                            
                             
       
                                                                      
                                                                     
                                                                          
                                                                       
                                                                     
                                                                          
                                                                          
                                                                     
                                                                   
                                                                       
                                                                    
                                                                  
    private static final java.util.Set<String> NATIVE_801_WHITELIST = new HashSet<String>(java.util.Arrays.asList(
                    "ironfurnaces", "betterwithenchanting"));

    private static final String[] KNOWN_73X_MODS = {
        "moonsteel", "cavecliff", "deep", "ironfurnaces", "betterwithenchanting",
    };

       
                                                                             
                                                                           
                                                                        
                                                                            
                                                                             
                                                                         
                         
      
                                                                            
                                                                          
                                                                        
                                                                         
                                                                          
                                                                     
       
    public static void writeDependencyOverrides() {
        try {
            Path cfgDir = FabricPaths.gameDir().resolve("config");
            Path f = cfgDir.resolve("fabric_loader_dependencies.json");
            Map<String, Object> root = new LinkedHashMap<String, Object>();
            Map<String, Object> overrides = new LinkedHashMap<String, Object>();
            if (Files.exists(f)) {
                try {
                    Object o = MiniJson.parse(new String(Files.readAllBytes(f), "UTF-8"));
                    if (o instanceof Map) {
                        for (Map.Entry<?, ?> e : ((Map<?, ?>) o).entrySet()) {
                            root.put(String.valueOf(e.getKey()), e.getValue());
                        }
                        Object ov = ((Map<?, ?>) o).get("overrides");
                        if (ov instanceof Map) {
                            for (Map.Entry<?, ?> e : ((Map<?, ?>) ov).entrySet()) {
                                overrides.put(String.valueOf(e.getKey()), e.getValue());
                            }
                        }
                    }
                } catch (Throwable t) {
                    Logger.warn("[bta73] existing fabric_loader_dependencies.json unreadable ("
                                    + t + ") - backing it up and rewriting");
                    try {
                        Files.copy(f, f.resolveSibling("fabric_loader_dependencies.json.bak"),
                                        StandardCopyOption.REPLACE_EXISTING);
                    } catch (Throwable ignored) {
                    }
                    root.clear();
                    overrides.clear();
                }
            }
            root.put("version", Integer.valueOf(1));                             
            Set<String> want = new java.util.LinkedHashSet<String>();
            for (String k : KNOWN_73X_MODS) want.add(k);
                                                                            
            try {
                File[] files = FabricPaths.gameDir().resolve("mods").toFile().listFiles();
                if (files != null) {
                    for (File mf : files) {
                        if (!mf.isFile()) continue;
                        String ln = mf.getName().toLowerCase(Locale.ROOT);
                        if (!ln.endsWith(".jar") && !ln.endsWith(".zip")) continue;
                        if (ln.contains("legacybridge")) continue;
                        ZipFile zf = null;
                        try {
                            zf = new ZipFile(mf);
                            ZipEntry e = zf.getEntry("fabric.mod.json");
                            if (e == null) continue;
                            Object o = MiniJson.parse(new String(readAll(zf.getInputStream(e)), "UTF-8"));
                            if (!(o instanceof Map)) continue;
                            Object id = ((Map<?, ?>) o).get("id");
                            Object deps = ((Map<?, ?>) o).get("depends");
                            if (!(id instanceof String) || !(deps instanceof Map)) continue;
                            Object mc = ((Map<?, ?>) deps).get("minecraft");
                            if (mc != null && mentions73(mc)) want.add((String) id);
                        } catch (Throwable ignored) {
                        } finally {
                            if (zf != null) try { zf.close(); } catch (Throwable ignored) { }
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
            boolean changed = false;
            for (String id : want) {
                if (overrides.containsKey(id)) continue;                   
                Map<String, Object> dep = new LinkedHashMap<String, Object>();
                dep.put("minecraft", "*");
                Map<String, Object> ent = new LinkedHashMap<String, Object>();
                ent.put("depends", dep);
                overrides.put(id, ent);
                changed = true;
            }
            root.put("overrides", overrides);
            if (!changed && Files.exists(f)) return;                        
            String out = miniJsonSerialize(root);
            String prev = Files.exists(f)
                            ? new String(Files.readAllBytes(f), "UTF-8") : null;
            if (out.equals(prev)) return;
            Files.createDirectories(cfgDir);
            Files.write(f, out.getBytes("UTF-8"));
            Logger.info("[bta73] config/fabric_loader_dependencies.json written - minecraft 7.x"
                            + " pins relaxed for " + want + " (effective next launch for new mods)");
        } catch (Throwable t) {
            Logger.warn("[bta73] writeDependencyOverrides failed: " + t);
        }
    }

                                                                                   
    private static String miniJsonSerialize(Object o) {
        StringBuilder sb = new StringBuilder();
        miniJsonWrite(sb, o);
        return sb.toString();
    }

    @SuppressWarnings("unchecked")
    private static void miniJsonWrite(StringBuilder sb, Object o) {
        if (o instanceof String) {
            sb.append('"');
            for (int i = 0; i < ((String) o).length(); i++) {
                char c = ((String) o).charAt(i);
                if (c == '"' || c == '\\') sb.append('\\').append(c);
                else if (c == '\n') sb.append("\\n");
                else sb.append(c);
            }
            sb.append('"');
        } else if (o instanceof Map) {
            sb.append('{');
            boolean first = true;
            for (Map.Entry<String, Object> e : ((Map<String, Object>) o).entrySet()) {
                if (!first) sb.append(',');
                first = false;
                miniJsonWrite(sb, e.getKey());
                sb.append(':');
                miniJsonWrite(sb, e.getValue());
            }
            sb.append('}');
        } else if (o instanceof List) {
            sb.append('[');
            boolean first = true;
            for (Object v : (List<?>) o) {
                if (!first) sb.append(',');
                first = false;
                miniJsonWrite(sb, v);
            }
            sb.append(']');
        } else {
            sb.append(String.valueOf(o));
        }
    }

                                                                                

       
                                                                            
                                                                         
                                                           
      
                                                                        
                                                                            
                                                                         
                                                                          
                                                                        
                                                                            
                                                                         
                                                                   
       
       
                                                                            
                                                                               
                                                                             
                                                                    
                                                                   
                                                                         
                                                                           
                                                                      
                                                                          
                                                                     
                                                                      
                                                 
       
    public static void softenNativeMixinConfigs() {
        try {
            Set<String> configs = new HashSet<String>();
            File mods = FabricPaths.gameDir().resolve("mods").toFile();
            File[] files = mods.listFiles();
            if (files != null) {
                for (File f : files) {
                    String ln = f.getName().toLowerCase(Locale.ROOT);
                    if (!f.isFile() || !(ln.endsWith(".jar") || ln.endsWith(".zip"))) continue;
                    if (ln.contains("legacybridge")) continue;
                    try {
                        ZipFile zf = new ZipFile(f);
                        try {
                            ZipEntry fmj = zf.getEntry("fabric.mod.json");
                            if (fmj == null) continue;
                            Object rootObj = MiniJson.parse(new String(readAll(zf.getInputStream(fmj)), "UTF-8"));
                            if (!(rootObj instanceof Map)) continue;
                            Object id = ((Map<?, ?>) rootObj).get("id");
                            if (!(id instanceof String)) continue;
                                                                                 
                                                                               
                                                                              
                                                
                            boolean ours = false;
                            Object custom = ((Map<?, ?>) rootObj).get("custom");
                            if (custom instanceof Map) {
                                Object lb = ((Map<?, ?>) custom).get("legacybridge");
                                if (lb instanceof Map && Boolean.valueOf(String.valueOf(
                                                ((Map<?, ?>) lb).get("patched")))) ours = true;
                            }
                            if (ours) continue;
                            if (!NATIVE_801_WHITELIST.contains(((String) id).toLowerCase(Locale.ROOT))) continue;
                            Object mixins = ((Map<?, ?>) rootObj).get("mixins");
                            if (!(mixins instanceof List)) continue;
                            for (Object e : (List<?>) mixins) {
                                if (e instanceof String && ((String) e).length() > 0) {
                                    configs.add((String) e);
                                }
                            }
                        } finally {
                            zf.close();
                        }
                    } catch (Throwable ignored) {
                    }
                }
            }
            if (configs.isEmpty()) {
                Logger.info("[bta73] soften: no whitelist mixin configs found in mods/");
                return;
            }
            Logger.info("[bta73] soften: whitelist configs = " + configs);

            List<Object> all = new ArrayList<Object>();
            try {
                Class<?> cfgCls = Class.forName("org.spongepowered.asm.mixin.transformer.Config");
                java.lang.reflect.Field allF = cfgCls.getDeclaredField("allConfigs");
                allF.setAccessible(true);
                Object registry = allF.get(null);
                if (registry instanceof Map) {
                    for (Object e : ((Map<?, ?>) registry).values()) all.add(e);
                }
            } catch (Throwable t) {
                Logger.warn("[bta73] soften: allConfigs read failed: " + t);
            }
            int softened = 0;
            for (Object e : all) {
                try {
                    Method getName = e.getClass().getDeclaredMethod("getName");
                    getName.setAccessible(true);
                    String name = String.valueOf(getName.invoke(e));
                    boolean match = false;
                    for (String c : configs) {
                        if (name.equals(c) || name.endsWith("/" + c) || name.endsWith("\\" + c)) {
                            match = true;
                            break;
                        }
                    }
                    if (!match) continue;
                                                                                
                    Object raw = e;
                    try {
                        Method get = e.getClass().getDeclaredMethod("get");
                        get.setAccessible(true);
                        raw = get.invoke(e);
                    } catch (Throwable ignored) {
                    }
                    java.lang.reflect.Field reqF = null;
                    Class<?> c = raw.getClass();
                    while (c != null && reqF == null) {
                        try {
                            reqF = c.getDeclaredField("required");
                            break;
                        } catch (NoSuchFieldException ex) {
                            c = c.getSuperclass();
                        }
                    }
                    if (reqF == null) continue;
                    reqF.setAccessible(true);
                    if (reqF.getBoolean(raw)) {
                        reqF.setBoolean(raw, false);
                    }
                                                                           
                                                                               
                                                                    
                                                                            
                                                                          
                    try {
                        java.lang.reflect.Field injF = null;
                        Class<?> c2 = raw.getClass();
                        while (c2 != null && injF == null) {
                            try {
                                injF = c2.getDeclaredField("injectorOptions");
                                break;
                            } catch (NoSuchFieldException ex) {
                                c2 = c2.getSuperclass();
                            }
                        }
                        if (injF != null) {
                            injF.setAccessible(true);
                            Object inj = injF.get(raw);
                            if (inj != null) {
                                java.lang.reflect.Field drF = null;
                                for (java.lang.reflect.Field f2 : inj.getClass().getDeclaredFields()) {
                                    if (f2.getName().equals("defaultRequireValue")) { drF = f2; break; }
                                }
                                if (drF != null) {
                                    drF.setAccessible(true);
                                    drF.setInt(inj, 0);
                                }
                            }
                        }
                    } catch (Throwable ignored2) {
                    }
                    softened++;
                    Logger.info("[bta73] mixin config softened (required=false, defaultRequire=0): "
                                    + name + " - stale 7.3-era mixins now warn instead of crashing");
                } catch (Throwable ignored) {
                }
            }
            if (softened > 0 || Boolean.getBoolean("legacybridge.debug")) {
                Logger.info("[bta73] " + softened + " BTA-native mixin config(s) softened"
                                + " (candidate configs: " + all.size() + ")");
            }
        } catch (Throwable t) {
            Logger.warn("[bta73] softenNativeMixinConfigs failed: " + t);
        }
    }

    public static void preLaunchHook() {
                                                                            
                                                                         
                                                                      
                                          
        writeDependencyOverrides();
        try {
            Map<String, ClaimedMod> mods = claimedMods();
            ClassLoader knot = knotClassLoader();
            if (knot == null || !"net.fabricmc.loader.impl.launch.knot.KnotClassLoader"
                            .equals(knot.getClass().getName())) {
                return;
            }
            java.lang.reflect.Field fl = knot.getClass().getDeclaredField("urlLoader");
            fl.setAccessible(true);
            Object urlLoader = fl.get(knot);
            if (!(urlLoader instanceof java.net.URLClassLoader)) return;
            java.net.URL[] urls = ((java.net.URLClassLoader) urlLoader).getURLs();
            java.lang.reflect.Constructor<?> ctor = null;
            for (ClaimedMod cm : mods.values()) {
                try {
                    if (fabricActive.contains(cm.id)) continue;
                    String want = "/" + cm.jar.getName();
                    int idx = -1;
                    for (int i = 0; i < urls.length; i++) {
                        if (urls[i] == null) continue;
                        String p = urlPath(urls[i]);
                        if (p != null && p.endsWith(want)) { idx = i; break; }
                    }
                    if (idx < 0) {                                                    
                        if (Boolean.getBoolean("legacybridge.debug")) {
                            StringBuilder sb = new StringBuilder("[bta73] " + cm.id
                                            + ": not on knot URLs (loader has "
                                            + urls.length + "): ");
                            for (java.net.URL u : urls) sb.append(urlPath(u)).append(" ");
                            Logger.info(sb.toString());
                        }
                        continue;
                    }
                    File cache = buildRemappedJar(cm);
                    java.net.URL newUrl = cache.toURI().toURL();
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
                    fabricActive.add(cm.id);
                    Logger.info("[bta73] " + cm.id + ": fabric classpath entry swapped to remapped "
                                    + cache.getName() + " (" + cm.lastClassCount + " classes) - same-launch load");
                                                                                    
                                                                               
                                                                                 
                                                                                   
                                                                                  
                                                                                  
                    reRegisterMixinConfigs(cm, knot, cache);
                } catch (Throwable t) {
                    StringBuilder sb = new StringBuilder("[bta73] " + cm.id
                                    + ": preLaunch remap swap failed (" + t
                                    + ") - the unremapped fabric copy will stay active!");
                    for (StackTraceElement st : t.getStackTrace()) {
                        sb.append("\n    at ").append(st);
                    }
                    Throwable cause = t.getCause();
                    while (cause != null && cause != t) {
                        sb.append("\n  Caused by: ").append(cause);
                        for (StackTraceElement st : cause.getStackTrace()) {
                            sb.append("\n    at ").append(st);
                        }
                        cause = cause.getCause();
                        if (sb.length() > 12000) break;
                    }
                    Logger.warn(sb.toString());
                }
            }
            if (!fabricActive.isEmpty()) {
                Logger.info("[bta73] fabric-active (remapped in place, fabric-native load): " + fabricActive);
            }
                                                                        
                                                                            
                                                                           
                                                                        
                                                                         
                                                                          
                                                                          
                                                                        
                                                                           
                                                                        
            try {
                boolean agentPresent = false;
                try {
                    for (String a : java.lang.management.ManagementFactory
                                    .getRuntimeMXBean().getInputArguments()) {
                        if (a != null && a.startsWith("-javaagent")) { agentPresent = true; break; }
                    }
                } catch (Throwable ignored) {
                }
                if (!agentPresent) {
                    java.net.URL minimal = stageMinimalCorepatch();
                    if (minimal != null) {
                        java.net.URL[] newUrls = new java.net.URL[urls.length + 1];
                        newUrls[0] = minimal;
                        System.arraycopy(urls, 0, newUrls, 1, urls.length);
                        if (ctor == null) {
                            ctor = urlLoader.getClass().getDeclaredConstructor(java.net.URL[].class);
                            ctor.setAccessible(true);
                        }
                        Object newLoader = ctor.newInstance((Object) newUrls);
                        fl.set(knot, newLoader);
                        Logger.info("[bta73] own-JAR minimal corepatch staged first in Knot lookup order");
                    }
                }
            } catch (Throwable t) {
                Logger.warn("[bta73] minimal corepatch injection failed: " + t);
            }
        } catch (Throwable t) {
            Logger.warn("[bta73] preLaunchHook failed: " + t);
        }
    }

                                                                                  
                                                                                
    private static final String[] MINIMAL_CLASSES = {
            "net/minecraft/core/block/BlockLogic",
            "net/minecraft/core/world/biome/Biome",
            "net/minecraft/core/item/ItemArmor",
            "net/minecraft/core/entity/EntityItem",
            "net/minecraft/core/entity/EntityFallingBlock",
            "net/minecraft/core/world/chunk/EmptyChunk",
            "net/minecraft/client/GLAllocation"
    };

    private static java.net.URL stageMinimalCorepatch() throws Exception {
        final String prefix = "assets/legacybridge/corepatch-min/";
        final java.security.CodeSource owner = LegacyBTA73Bridge.class.getProtectionDomain().getCodeSource();
        final java.net.URL source = owner == null ? null : owner.getLocation();
        if (source == null || !"file".equals(source.getProtocol())) return null;
        final java.nio.file.Path ownSource = java.nio.file.Paths.get(source.toURI()).toRealPath();
        final boolean onServer = net.fabricmc.loader.api.FabricLoader.getInstance().getEnvironmentType()
                == net.fabricmc.api.EnvType.SERVER;
        final Map<String, byte[]> staged = new LinkedHashMap<>();
        boolean directory = Files.isDirectory(ownSource);
        try (ZipFile ownJar = directory ? null : new ZipFile(ownSource.toFile())) {
            for (String name : MINIMAL_CLASSES) {
                if (onServer && name.startsWith("net/minecraft/client/")) continue;
                String resource = prefix + name + ".class";
                byte[] data;
                if (directory) {
                    Path f = ownSource.resolve(resource);
                    if (!Files.isRegularFile(f)) {
                        if (staged.isEmpty()) return null;
                        throw new java.io.IOException("Partial built-in engine patch: " + name);
                    }
                    if (!f.toRealPath().startsWith(ownSource) || Files.size(f) > 400000L)
                        throw new java.io.IOException("Unexpected built-in class: " + name);
                    data = Files.readAllBytes(f);
                } else {
                    ZipEntry e = ownJar.getEntry(resource);
                    if (e == null) {
                        if (staged.isEmpty()) return null;                                            
                        throw new java.io.IOException("Partial built-in engine patch: " + name);
                    }
                    if (e.getSize() < 4 || e.getSize() > 400000L)
                        throw new java.io.IOException("Unexpected built-in class size: " + name);
                    try (InputStream in = ownJar.getInputStream(e)) {
                                                                                  
                        ByteArrayOutputStream out = new ByteArrayOutputStream();
                        byte[] buffer = new byte[8192];
                        for (int n; (n = in.read(buffer)) != -1;) {
                            if (out.size() + n > 400000) throw new java.io.IOException("Oversized embedded class");
                            out.write(buffer,0,n);
                        }
                        data = out.toByteArray();
                    }
                }
                ClassReader reader = new ClassReader(data);
                if (!name.equals(reader.getClassName())) throw new java.io.IOException("Unexpected internal name in " + name);
                staged.put(name, data);
            }
        }
        Path base = Files.createTempDirectory("legacybridge-corepatch-");
        base.toFile().deleteOnExit();
        Set<Path> directories = new HashSet<>();
        directories.add(base);
        for (Map.Entry<String, byte[]> e : staged.entrySet()) {
            Path out = base.resolve(e.getKey() + ".class");
            List<Path> create = new ArrayList<>();
            for (Path dir = out.getParent(); !directories.contains(dir); dir = dir.getParent()) create.add(dir);
            for (int i = create.size() - 1; i >= 0; i--) {
                Path dir = create.get(i);
                Files.createDirectory(dir);
                dir.toFile().deleteOnExit();
                directories.add(dir);
            }
            Files.write(out, e.getValue(), java.nio.file.StandardOpenOption.CREATE_NEW);
            out.toFile().deleteOnExit();
        }
        return base.toUri().toURL();
    }


                                                                          
                                                                          
                                         
    private static String urlPath(java.net.URL u) {
        try {
            return new java.net.URI(u.toString()).getPath();
        } catch (Throwable t) {
            return u.getPath();
        }
    }

       
                                                                              
                                                                          
                                                                             
                                                            
                                                                              
                                                                             
                                                            
       
                                                                            
                                                               
                                                                            
                                                                      
                                                                     
                                                                            
                                                                          
                                                                            
                                                                            
                                                            
    @SuppressWarnings("unchecked")
    private static void sanitizeLateMixinConfig(String cfgName, ClassLoader knot, File remappedJar) {
        try {
            Class<?> configCls = Class.forName("org.spongepowered.asm.mixin.transformer.Config", true, knot);
            Class<?> mconfCls = Class.forName("org.spongepowered.asm.mixin.transformer.MixinConfig", true, knot);
            Class<?> mixinsCls = Class.forName("org.spongepowered.asm.mixin.Mixins", true, knot);
            Field mconfF = configCls.getDeclaredField("config");
            mconfF.setAccessible(true);
            Field pkgF = mconfCls.getDeclaredField("mixinPackage");
            pkgF.setAccessible(true);
            Field[] listFields = {
                    mconfCls.getDeclaredField("mixinClasses"),
                    mconfCls.getDeclaredField("mixinClassesClient"),
                    mconfCls.getDeclaredField("mixinClassesServer")
            };
            for (Field f : listFields) f.setAccessible(true);
                                                                             
                                                                                    
            Object tracker = Class.forName("org.spongepowered.asm.service.MixinService", true, knot)
                            .getMethod("getService").invoke(null)
                            .getClass().getMethod("getClassTracker").invoke(
                                            Class.forName("org.spongepowered.asm.service.MixinService", true, knot)
                                                            .getMethod("getService").invoke(null));
            java.lang.reflect.Method isLoaded = tracker.getClass().getMethod("isClassLoaded", String.class);

                                                            
            Map<String, byte[]> jarClasses = new HashMap<String, byte[]>();
            try {
                ZipFile zf = new ZipFile(remappedJar);
                try {
                    Enumeration<? extends ZipEntry> en = zf.entries();
                    while (en.hasMoreElements()) {
                        ZipEntry e = en.nextElement();
                        String n = e.getName();
                        if (n.endsWith(".class")) {
                            jarClasses.put(n.substring(0, n.length() - 6), readAll(zf.getInputStream(e)));
                        }
                    }
                } finally {
                    zf.close();
                }
            } catch (Throwable ignored) {
            }

            Iterable<Object> configs = (Iterable<Object>) mixinsCls.getMethod("getConfigs").invoke(null);
            Object target = null;
            for (Object c : configs) {
                if (String.valueOf(c).contains(cfgName)) { target = c; break; }
            }
            if (target == null) return;
            Object mconf = mconfF.get(target);
            if (mconf == null) return;
                                                                       
                                                                      
                                                                          
                                                                    
            String pkg = String.valueOf(pkgF.get(mconf));
            if (pkg != null && pkg.endsWith(".")) {
                pkg = pkg.substring(0, pkg.length() - 1);
            }
            int dropped = 0;
            for (Field lf : listFields) {
                List<Object> names = (List<Object>) lf.get(mconf);
                if (names == null || names.isEmpty()) continue;
                List<Object> keep = new ArrayList<Object>();
                for (Object nObj : names) {
                    String n = String.valueOf(nObj);
                    String fqn = (pkg == null || "null".equals(pkg) || pkg.isEmpty())
                                    ? n : pkg + "." + n;
                    byte[] cls = jarClasses.get(fqn.replace('.', '/'));
                    boolean drop = false;
                    String dropWhy = null;
                    if (cls != null) {
                        org.objectweb.asm.tree.ClassNode cn = new org.objectweb.asm.tree.ClassNode();
                        new org.objectweb.asm.ClassReader(cls).accept(cn, 0);
                        for (String t : MixinRemap73.mixinTargets(cn)) {
                            String tn = t.replace('/', '.');
                            boolean loaded;
                            try {
                                loaded = (Boolean) isLoaded.invoke(tracker, tn);
                            } catch (Throwable ex) {
                                loaded = false;
                            }
                            if (loaded) {
                                drop = true;
                                dropWhy = "target " + tn + " already loaded";
                                break;
                            }
                                                                                  
                                                                               
                                                                                   
                                                                                
                                                                               
                                                                               
                                                                                 
                                                                                    
                            Set<String> members = null;
                                                                              
                                                                             
                                                                           
                                                                             
                                                                          
                                                                      
                                                                             
                                                                              
                                                                 
                            Set<String> declaredMembers = null;
                            try {
                                members = collectHierarchyMembers(knot, t);
                                if (Boolean.getBoolean("legacybridge.debug")) {
                                    Logger.info("[bta73-san] " + n + " -> " + t + ": members="
                                                    + (members == null ? "NULL" : String.valueOf(members.size())));
                                }
                                declaredMembers = collectHierarchyMembers(knot, t, true);
                                if (members != null) {
                                    for (org.objectweb.asm.tree.MethodNode mn2 : cn.methods) {
                                        for (org.objectweb.asm.tree.AbstractInsnNode ai : mn2.instructions.toArray()) {
                                            if (ai instanceof org.objectweb.asm.tree.FieldInsnNode) {
                                                org.objectweb.asm.tree.FieldInsnNode fi = (org.objectweb.asm.tree.FieldInsnNode) ai;
                                                if (t.equals(fi.owner) && !members.contains("f" + fi.name + ":" + fi.desc)) {
                                                    drop = true;
                                                    dropWhy = "field " + tn + "." + fi.name + " missing in 8.0.1";
                                                    break;
                                                }
                                            } else if (ai instanceof org.objectweb.asm.tree.MethodInsnNode) {
                                                org.objectweb.asm.tree.MethodInsnNode m2 = (org.objectweb.asm.tree.MethodInsnNode) ai;
                                                if (t.equals(m2.owner) && !"<init>".equals(m2.name) && !members.contains("m" + m2.name + m2.desc)) {
                                                    drop = true;
                                                    dropWhy = "method " + tn + "." + m2.name + " missing in 8.0.1";
                                                    break;
                                                }
                                            }
                                        }
                                        if (drop) break;
                                    }
                                }
                            } catch (Throwable ex) {
                                                                                       
                            }
                                                                           
                                                                                
                                                                                   
                                                                                   
                                                                                  
                                                                      
                                                                              
                                                                                    
                                                                                  
                                                                                 
                                                                                  
                                                                                    
                            if (!drop && members != null) {
                                for (Object fo : cn.fields) {
                                    org.objectweb.asm.tree.FieldNode fn = (org.objectweb.asm.tree.FieldNode) fo;
                                    boolean shadowF = fieldHasAnno(fn, "Lorg/spongepowered/asm/mixin/Shadow;");
                                    boolean accessorF = fieldHasAnno(fn, "Lorg/spongepowered/asm/mixin/gen/Accessor;");
                                    if (!shadowF && !accessorF) continue;
                                    String nm = fn.name.startsWith("shadow$") ? fn.name.substring(7) : fn.name;
                                    if (shadowF) {
                                                                                 
                                                                                
                                                                                    
                                                                                    
                                                                                 
                                        if (!members.contains("f" + nm + ":" + fn.desc)) {
                                            drop = true;
                                            dropWhy = "@Shadow field " + nm + " " + fn.desc
                                                            + " not in " + tn + " (7.3->8.0.1 drift)";
                                            break;
                                        }
                                    } else if (accessorF) {
                                                                                     
                                        boolean found = false;
                                        for (String mbr : members) {
                                            if (mbr.startsWith("f" + nm + ":")) { found = true; break; }
                                        }
                                        if (!found) {
                                            drop = true;
                                            dropWhy = "@Accessor field " + nm + " not in " + tn;
                                            break;
                                        }
                                    }
                                }
                                if (!drop) {
                                    for (Object mo2 : cn.methods) {
                                        org.objectweb.asm.tree.MethodNode mn3 = (org.objectweb.asm.tree.MethodNode) mo2;
                                        if (mn3.name.startsWith("<")) continue;
                                        boolean shadowM = annoHasDesc(annosOf(mn3), "Lorg/spongepowered/asm/mixin/Shadow;");
                                        boolean overwriteM = annoHasDesc(annosOf(mn3), "Lorg/spongepowered/asm/mixin/Overwrite;");
                                        boolean accessorM = annoHasDesc(annosOf(mn3), "Lorg/spongepowered/asm/mixin/gen/Accessor;")
                                                        || annoHasDesc(annosOf(mn3), "Lorg/spongepowered/asm/mixin/gen/Invoker;");
                                        if (!shadowM && !overwriteM && !accessorM) continue;
                                        if (shadowM || overwriteM) {
                                            if (!members.contains("m" + mn3.name + mn3.desc)) {
                                                drop = true;
                                                dropWhy = (shadowM ? "@Shadow" : "@Overwrite") + " method "
                                                                + mn3.name + mn3.desc + " not in " + tn;
                                                break;
                                            }
                                        } else {
                                                                                    
                                                                                 
                                                                                 
                                            String accName = accessorName(mn3);
                                            if (accName != null) {
                                                boolean accFound = false;
                                                for (String mbr : members) {
                                                    if (mbr.startsWith("f" + accName + ":") || mbr.startsWith("m" + accName)) {
                                                        accFound = true; break;
                                                    }
                                                }
                                                if (!accFound) {
                                                    drop = true;
                                                    dropWhy = "@Accessor/@Invoker member " + accName + " not in " + tn;
                                                    break;
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                                                                               
                                                                               
                                                                               
                                                                          
                                                                                
                                                                                  
                                                                                 
                                                                                  
                                                                             
                                                               
                            if (!drop && members != null) {
                                for (Object mo3 : cn.methods) {
                                    org.objectweb.asm.tree.MethodNode mn4 = (org.objectweb.asm.tree.MethodNode) mo3;
                                    String missing = findMissingMethodSelector(annosOf(mn4), declaredMembers != null ? declaredMembers : members);
                                    if (missing != null) {
                                        drop = true;
                                        dropWhy = "injection method '" + missing + "' not in " + tn;
                                        break;
                                    }
                                }
                            }
                                                                              
                                                                                 
                                                                                  
                                                                              
                                                                                  
                                                                                 
                                                                                   
                                                                                  
                                                                          
                            if (!drop && members != null) {
                                for (Object mo4 : cn.methods) {
                                    org.objectweb.asm.tree.MethodNode mn5 = (org.objectweb.asm.tree.MethodNode) mo4;
                                    String bad = findBadInjectDescriptor(annosOf(mn5), mn5, declaredMembers != null ? declaredMembers : members);
                                    if (bad != null) {
                                        drop = true;
                                        dropWhy = bad + " (target " + tn + ")";
                                        break;
                                    }
                                }
                            }
                                                                                 
                                                                       
                                                                          
                                                                       
                                                                          
                                                                           
                                                                       
                                                                      
                                                                     
                                                                          
                                                                          
                                                                           
                                                                       
                                                                   
                                                        
                                                                    
                                                                           
                                                                             
                                                                          
                                                                            
                                                                           
                                                                            
                                                                          
                            if (!drop && members != null) {
                                for (Object mo5 : cn.methods) {
                                    org.objectweb.asm.tree.MethodNode mn6 = (org.objectweb.asm.tree.MethodNode) mo5;
                                    String bad = findBadModHandlerDescriptor(annosOf(mn6), mn6, declaredMembers != null ? declaredMembers : members);
                                    if (bad != null) {
                                        drop = true;
                                        dropWhy = bad + " (target " + tn + ")";
                                        break;
                                    }
                                }
                            }
                                                                                 
                                                                               
                                                                              
                                                                                  
                                                                                
                                                                           
                                                                                
                            if (!drop) {
                                try {
                                    java.io.InputStream tin = knot.getResourceAsStream(t + ".class");
                                    if (tin != null) {
                                        byte[] tdata;
                                        try {
                                            tdata = readAll(tin);
                                        } finally {
                                            tin.close();
                                        }
                                        org.objectweb.asm.tree.ClassNode tcn = new org.objectweb.asm.tree.ClassNode();
                                        new org.objectweb.asm.ClassReader(tdata).accept(tcn, 0);
                                                                                           
                                        Set<String> targetInvokes = new HashSet<String>();
                                        for (Object mo : tcn.methods) {
                                            org.objectweb.asm.tree.MethodNode tmn = (org.objectweb.asm.tree.MethodNode) mo;
                                            for (org.objectweb.asm.tree.AbstractInsnNode ai : tmn.instructions.toArray()) {
                                                if (ai instanceof org.objectweb.asm.tree.MethodInsnNode) {
                                                    org.objectweb.asm.tree.MethodInsnNode mi2 = (org.objectweb.asm.tree.MethodInsnNode) ai;
                                                    targetInvokes.add(mi2.owner + "." + mi2.name + mi2.desc);
                                                }
                                            }
                                        }
                                                                                                     
                                        for (Object mo : cn.methods) {
                                            org.objectweb.asm.tree.MethodNode mmn = (org.objectweb.asm.tree.MethodNode) mo;
                                            for (org.objectweb.asm.tree.AnnotationNode aan : annosOf(mmn)) {
                                                String missing = findMissingAtInvoke(aan, targetInvokes);
                                                if (missing != null) {
                                                    drop = true;
                                                    dropWhy = "@At target " + missing
                                                                    + " not called by " + tn + " in 8.0.1";
                                                    break;
                                                }
                                            }
                                            if (drop) break;
                                        }
                                    }
                                } catch (Throwable ex) {
                                                                                
                                }
                            }
                            if (drop) break;
                        }
                    }
                    if (drop) {
                        Logger.info("[bta73] late-mixin drop: " + fqn + " (" + dropWhy + ")");
                        dropped++;
                    } else {
                        keep.add(nObj);
                    }
                }
                lf.set(mconf, keep);
            }
            if (dropped > 0) {
                Logger.info("[bta73] " + cfgName + ": dropped " + dropped
                                + " mixin(s) without valid 8.0.1 targets/members");
            }
        } catch (Throwable t) {
            Logger.warn("[bta73] late-mixin sanitize failed for " + cfgName + ": " + t);
        }
    }

                                                            
    private static List<org.objectweb.asm.tree.AnnotationNode> annosOf(org.objectweb.asm.tree.MethodNode mn) {
        List<org.objectweb.asm.tree.AnnotationNode> out = new ArrayList<org.objectweb.asm.tree.AnnotationNode>();
        if (mn.visibleAnnotations != null) out.addAll(mn.visibleAnnotations);
        if (mn.invisibleAnnotations != null) out.addAll(mn.invisibleAnnotations);
        return out;
    }

                                                                       
    private static boolean annoHasDesc(List<org.objectweb.asm.tree.AnnotationNode> annos, String desc) {
        if (annos == null) return false;
        for (org.objectweb.asm.tree.AnnotationNode an : annos) {
            if (desc.equals(an.desc)) return true;
        }
        return false;
    }

                                                                         
    private static boolean fieldHasAnno(org.objectweb.asm.tree.FieldNode fn, String desc) {
        return annoHasDesc(fn.visibleAnnotations, desc) || annoHasDesc(fn.invisibleAnnotations, desc);
    }

                                                                       
                                                                         
                                                                              
                                                                       
                               
    private static String findMissingMethodSelector(List<org.objectweb.asm.tree.AnnotationNode> annos, Set<String> members) {
        if (annos == null) return null;
        for (org.objectweb.asm.tree.AnnotationNode an : annos) {
                                                                                     
                                                                          
            boolean injector = an.desc.contains("org/spongepowered/asm/mixin/injection")
                            || an.desc.contains("com/llamalad7/mixinextras");
            if (!injector || an.values == null) continue;
            for (int i = 0; i < an.values.size() - 1; i += 2) {
                if (!"method".equals(an.values.get(i))) continue;
                Object v = an.values.get(i + 1);
                List<?> vs = v instanceof List ? (List<?>) v : java.util.Collections.singletonList(v);
                for (Object o : vs) {
                    String sel = String.valueOf(o);
                    if (sel == null || sel.isEmpty() || sel.contains("*")) continue;
                    String name = sel;
                    String desc = null;
                    int paren = sel.indexOf('(');
                    if (paren >= 0) {
                        desc = sel.substring(paren);
                        name = sel.substring(0, paren);
                    }
                                                  
                    int semi = name.lastIndexOf(';');
                    if (semi >= 0) name = name.substring(semi + 1);
                                               
                    int dot = name.lastIndexOf('.');
                    if (dot >= 0) name = name.substring(dot + 1);
                    if (name.isEmpty()) continue;
                    if (desc != null) {
                        if (!members.contains("m" + name + desc)) return sel;
                    } else {
                        boolean any = false;
                        for (String m : members) {
                            if (m.startsWith("m" + name + "(")) { any = true; break; }
                        }
                        if (!any) return sel;
                    }
                }
            }
        }
        return null;
    }

                                                                         
                                                                        
                                                                         
                                                                         
                                                                     
    private static String findBadInjectDescriptor(List<org.objectweb.asm.tree.AnnotationNode> annos,
                    org.objectweb.asm.tree.MethodNode mn, Set<String> members) {
        for (org.objectweb.asm.tree.AnnotationNode an : annos) {
            if (!an.desc.endsWith("injection/Inject;") || an.values == null) continue;
            Object mv = null;
            for (int i = 0; i < an.values.size() - 1; i += 2) {
                if ("method".equals(an.values.get(i))) { mv = an.values.get(i + 1); break; }
            }
            if (mv == null) continue;
                                                                           
            int paren = mn.desc.indexOf('(');
            int cparen = mn.desc.lastIndexOf(')');
            if (paren < 0 || cparen < 0) continue;
            List<String> hparams = splitParams(mn.desc.substring(paren + 1, cparen));
            int ciIdx = -1;
            for (int i = 0; i < hparams.size(); i++) {
                if (hparams.get(i).startsWith("Lorg/spongepowered/asm/mixin/injection/callback/CallbackInfo")) {
                    ciIdx = i;
                    break;
                }
            }
            if (ciIdx <= 0) continue;                                                          
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < ciIdx; i++) sb.append(hparams.get(i));
            String captured = sb.toString();
            List<?> sels = mv instanceof List ? (List<?>) mv : java.util.Collections.singletonList(mv);
            boolean anyPossible = false;
            for (Object so : sels) {
                String sel = String.valueOf(so);
                if (sel.isEmpty() || sel.contains("*")) { anyPossible = true; continue; }
                String name = sel;
                String desc = null;
                int p = sel.indexOf('(');
                if (p >= 0) { desc = sel.substring(p); name = sel.substring(0, p); }
                int semi = name.lastIndexOf(';');
                if (semi >= 0) name = name.substring(semi + 1);
                int dot = name.lastIndexOf('.');
                if (dot >= 0) name = name.substring(dot + 1);
                for (String m : members) {
                    if (!m.startsWith("m" + name + "(")) continue;
                    String tdesc = m.substring(1 + name.length());
                    if (desc != null && !tdesc.equals(desc)) continue;
                    int tp = tdesc.indexOf('(');
                    int tc = tdesc.lastIndexOf(')');
                    if (tp < 0 || tc < 0) continue;
                    String targs = tdesc.substring(tp + 1, tc);
                    if (targs.startsWith(captured)) { anyPossible = true; break; }
                }
                if (anyPossible) break;
            }
            if (!anyPossible) {
                return "@Inject handler " + mn.name + " captured args not a prefix of 8.0.1 params";
            }
        }
        return null;
    }

                                                                         
                                                                  
                                                                         
                                                                          
                                                                        
                                                                           
                                                                    
                                                                 
                                                                         
                                                                       
                                                                    
                                                                          
                                                                         
                                                                          
                                                             
    private static String findBadModHandlerDescriptor(List<org.objectweb.asm.tree.AnnotationNode> annos,
                    org.objectweb.asm.tree.MethodNode mn, Set<String> members) {
        if (annos == null) return null;
        for (org.objectweb.asm.tree.AnnotationNode an : annos) {
            if (an.values == null) continue;
            String kind = null;
            boolean afterOperation = false;
            if (an.desc.endsWith("injection/ModifyVariable;")) kind = "ModifyVariable";
            else if (an.desc.endsWith("injection/ModifyArg;")) kind = "ModifyArg";
            else if (an.desc.endsWith("injection/ModifyArgs;")) kind = "ModifyArgs";
            else if (an.desc.endsWith("injection/ModifyConstant;")) kind = "ModifyConstant";
                                                                    
                                                                                  
                                                                            
                                                                             
            else if (an.desc.contains("mixinextras/injector/ModifyExpressionValue;")) kind = "ModifyExpressionValue";
            else if (an.desc.contains("mixinextras/injector/ModifyReturnValue;")) kind = "ModifyReturnValue";
            else if (an.desc.contains("mixinextras/injector/WrapOperation;")) { kind = "WrapOperation"; afterOperation = true; }
            if (kind == null) continue;
                                                                           
            for (int i = 0; i < an.values.size() - 1; i += 2) {
                if (!"require".equals(an.values.get(i))) continue;
                Object rv = an.values.get(i + 1);
                if (rv instanceof Integer && ((Integer) rv).intValue() == 0) return null;
            }
            Object mv = null;
            for (int i = 0; i < an.values.size() - 1; i += 2) {
                if ("method".equals(an.values.get(i))) { mv = an.values.get(i + 1); break; }
            }
            if (mv == null) continue;                                                                       
            int paren = mn.desc.indexOf('(');
            int cparen = mn.desc.lastIndexOf(')');
            if (paren < 0 || cparen < 0) continue;
            List<String> hparams = splitParams(mn.desc.substring(paren + 1, cparen));
            int startIdx;
            if (afterOperation) {
                startIdx = -1;
                for (int i = 0; i < hparams.size(); i++) {
                    if (hparams.get(i).startsWith("Lcom/llamalad7/mixinextras/injector/wrapoperation/Operation")) {
                        startIdx = i + 1;
                        break;
                    }
                }
                if (startIdx < 0) continue;                                                   
            } else {
                startIdx = 1;                                   
            }
                                                                            
            if (hparams.size() <= startIdx) continue;
                                                                                
                                                                              
                                                                              
                                                                               
                                                                              
                                                                                  
                                                                              
                                                                                   
            if (hasSugarParamAnnotations(mn)) continue;
            StringBuilder sb = new StringBuilder();
            for (int i = startIdx; i < hparams.size(); i++) sb.append(hparams.get(i));
            String captured = sb.toString();
            List<?> sels = mv instanceof List ? (List<?>) mv : java.util.Collections.singletonList(mv);
            boolean anyPossible = false;
            for (Object so : sels) {
                String sel = String.valueOf(so);
                if (sel.isEmpty() || sel.contains("*")) { anyPossible = true; continue; }
                String name = sel;
                String desc = null;
                int p = sel.indexOf('(');
                if (p >= 0) { desc = sel.substring(p); name = sel.substring(0, p); }
                int semi = name.lastIndexOf(';');
                if (semi >= 0) name = name.substring(semi + 1);
                int dot = name.lastIndexOf('.');
                if (dot >= 0) name = name.substring(dot + 1);
                if (name.isEmpty()) continue;
                for (String m : members) {
                    if (!m.startsWith("m" + name + "(")) continue;
                    String tdesc = m.substring(1 + name.length());
                    if (desc != null && !tdesc.equals(desc)) continue;
                    int tp = tdesc.indexOf('(');
                    int tc = tdesc.lastIndexOf(')');
                    if (tp < 0 || tc < 0) continue;
                    String targs = tdesc.substring(tp + 1, tc);
                    if (targs.startsWith(captured)) { anyPossible = true; break; }
                }
                if (anyPossible) break;
            }
            if (!anyPossible) {
                return "@" + kind + " handler " + mn.name + " captured args not a prefix of 8.0.1 params";
            }
        }
        return null;
    }

                                                                          
                                 
    private static List<String> splitParams(String desc) {
        List<String> out = new ArrayList<String>();
        int i = 0;
        while (i < desc.length()) {
            char c = desc.charAt(i);
            if (c == 'L') {
                int semi = desc.indexOf(';', i);
                if (semi < 0) break;
                out.add(desc.substring(i, semi + 1));
                i = semi + 1;
            } else if (c == '[') {
                int j = i;
                while (j < desc.length() && desc.charAt(j) == '[') j++;
                if (j < desc.length() && desc.charAt(j) == 'L') {
                    int semi = desc.indexOf(';', j);
                    if (semi < 0) break;
                    out.add(desc.substring(i, semi + 1));
                    i = semi + 1;
                } else {
                    out.add(desc.substring(i, j + 1));
                    i = j + 1;
                }
            } else {
                out.add(String.valueOf(c));
                i++;
            }
        }
        return out;
    }

                                                                               
                                                                              
                                                                             
                                                  
    private static boolean hasSugarParamAnnotations(org.objectweb.asm.tree.MethodNode mn) {
                                                               
        if (mn.visibleParameterAnnotations != null) {
            for (List<org.objectweb.asm.tree.AnnotationNode> one : mn.visibleParameterAnnotations) {
                if (one == null) continue;
                for (org.objectweb.asm.tree.AnnotationNode an : one) {
                    if (an.desc != null && an.desc.contains("mixinextras/sugar")) return true;
                }
            }
        }
        if (mn.invisibleParameterAnnotations != null) {
            for (List<org.objectweb.asm.tree.AnnotationNode> one : mn.invisibleParameterAnnotations) {
                if (one == null) continue;
                for (org.objectweb.asm.tree.AnnotationNode an : one) {
                    if (an.desc != null && an.desc.contains("mixinextras/sugar")) return true;
                }
            }
        }
        return false;
    }

                                                                             
                                                                           
    private static String accessorName(org.objectweb.asm.tree.MethodNode mn) {
        List<org.objectweb.asm.tree.AnnotationNode> annos = annosOf(mn);
        if (annos != null) {
            for (org.objectweb.asm.tree.AnnotationNode an : annos) {
                if (!an.desc.endsWith("mixin/gen/Accessor;") && !an.desc.endsWith("mixin/gen/Invoker;")) continue;
                if (an.values != null) {
                    for (int i = 0; i < an.values.size() - 1; i += 2) {
                        if ("value".equals(an.values.get(i))) {
                            Object v = an.values.get(i + 1);
                            if (v instanceof String && !((String) v).isEmpty()) return (String) v;
                        }
                    }
                }
            }
        }
        String n = mn.name;
        for (String p : new String[] { "get", "is", "set", "call", "invoke" }) {
            if (n.length() > p.length() && n.startsWith(p)) {
                String rest = n.substring(p.length());
                return Character.toLowerCase(rest.charAt(0)) + rest.substring(1);
            }
        }
        return null;
    }

                                                                            
                                                                              
                                                                            
    @SuppressWarnings("unchecked")
    private static String findMissingAtInvoke(Object annoObj, Set<String> invokeSet) {
        if (!(annoObj instanceof org.objectweb.asm.tree.AnnotationNode)) return null;
        org.objectweb.asm.tree.AnnotationNode an = (org.objectweb.asm.tree.AnnotationNode) annoObj;
        if (an.values == null) return null;
        for (int i = 0; i < an.values.size() - 1; i += 2) {
                String key = String.valueOf(an.values.get(i));
                Object val = an.values.get(i + 1);
                if ("value".equals(key)) {
                                                                                  
                        if ("INVOKE".equals(val) && an.desc != null
                                        && an.desc.endsWith("injection/At;")) {
                                for (int j = 0; j < an.values.size() - 1; j += 2) {
                                        if (!"target".equals(an.values.get(j))) continue;
                                        Object tv = an.values.get(j + 1);
                                        List<?> tvs = tv instanceof List ? (List<?>) tv
                                                        : java.util.Collections.singletonList(tv);
                                        for (Object o : tvs) {
                                                String s = String.valueOf(o);
                                                String parsed = parseAtInvokeRef(s);
                                                if (parsed != null && !invokeSet.contains(parsed)) return s;
                                        }
                                }
                        }
                        continue;
                }
                                                                              
                if (val instanceof org.objectweb.asm.tree.AnnotationNode) {
                        String m = findMissingAtInvoke(val, invokeSet);
                        if (m != null) return m;
                } else if (val instanceof List) {
                        for (Object o : (List<Object>) val) {
                                if (o instanceof org.objectweb.asm.tree.AnnotationNode) {
                                        String m = findMissingAtInvoke(o, invokeSet);
                                        if (m != null) return m;
                                }
                        }
                }
        }
        return null;
    }

                                                                          
                                                                              
    private static String parseAtInvokeRef(String s) {
        if (s == null || !s.startsWith("L")) return null;
        int semi = s.indexOf(';');
        if (semi < 0) return null;
        String owner = s.substring(1, semi);
        String rest = s.substring(semi + 1);
        if (!rest.contains("(") || !rest.contains(")")) return null;
        return owner + "." + rest;
    }

                                                                           
                                                                            
                         
    private static Set<String> collectHierarchyMembers(ClassLoader knot, String internalName) {
        return collectHierarchyMembers(knot, internalName, false);
    }

                                                                            
                                                                            
                                                                        
    private static Set<String> collectHierarchyMembers(ClassLoader knot, String internalName, boolean declaredOnly) {
        try {
            Set<String> out = new HashSet<String>();
            String cur = internalName;
            int guard = 0;
            while (cur != null && cur.startsWith("net/minecraft/") && guard++ < 8) {
                java.io.InputStream in = knot.getResourceAsStream(cur + ".class");
                if (in == null) return out.isEmpty() ? null : out;
                byte[] data;
                try {
                    data = readAll(in);
                } finally {
                    in.close();
                }
                org.objectweb.asm.tree.ClassNode cn = new org.objectweb.asm.tree.ClassNode();
                new org.objectweb.asm.ClassReader(data).accept(cn, 0);
                for (Object f : cn.fields) {
                    org.objectweb.asm.tree.FieldNode fn = (org.objectweb.asm.tree.FieldNode) f;
                    out.add("f" + fn.name + ":" + fn.desc);
                }
                for (Object m : cn.methods) {
                    org.objectweb.asm.tree.MethodNode mn = (org.objectweb.asm.tree.MethodNode) m;
                    out.add("m" + mn.name + mn.desc);
                }
                if (declaredOnly) break;
                cur = cn.superName;
            }
            return out;
        } catch (Throwable t) {
            return null;
        }
    }

                                                                           
                                                                              
                                                                             
                                                                          
                                                                         
                                                                       
                                                                            
                                                                          
                                                                             
                                                                          
                                        
    static void forceMixinReselect(ClassLoader knot) {
        try {
            Object service = Class.forName("org.spongepowered.asm.service.MixinService", true, knot)
                            .getMethod("getService").invoke(null);
            Field trF = service.getClass().getDeclaredField("transformer");
            trF.setAccessible(true);
            Object transformer = trF.get(service);
            if (transformer == null) {
                Logger.warn("[bta73] mixin transformer not created yet - reselect skipped");
                return;
            }
            Class<?> mtCls = Class.forName("org.spongepowered.asm.mixin.transformer.MixinTransformer", true, knot);
            Field procF = mtCls.getDeclaredField("processor");
            procF.setAccessible(true);
            Object processor = procF.get(transformer);
            if (processor == null) return;
            try {
                Field tcF = processor.getClass().getDeclaredField("transformedCount");
                tcF.setAccessible(true);
                tcF.setInt(processor, 0);
                Logger.info("[bta73] mixin transformer re-select armed (transformedCount reset)");
            } catch (NoSuchFieldException e) {
                Logger.warn("[bta73] MixinProcessor.transformedCount not found - late configs may stay unselected");
            }
        } catch (Throwable t) {
            Logger.warn("[bta73] forceMixinReselect failed: " + t);
        }
    }

    private static void reRegisterMixinConfigs(ClaimedMod cm, ClassLoader knot, File remappedJar) {
        if (cm.mixinConfigs.isEmpty()) return;
        try {
            Class<?> configCls = Class.forName("org.spongepowered.asm.mixin.transformer.Config", true, knot);
            Class<?> mconfCls = Class.forName("org.spongepowered.asm.mixin.transformer.MixinConfig", true, knot);
            Class<?> mixinsCls = Class.forName("org.spongepowered.asm.mixin.Mixins", true, knot);
            Class<?> cinfoCls = Class.forName("org.spongepowered.asm.mixin.transformer.ClassInfo", true, knot);

            Field allConfigsF = configCls.getDeclaredField("allConfigs");
            allConfigsF.setAccessible(true);
            Map<Object, Object> allConfigs = (Map<Object, Object>) allConfigsF.get(null);

            Field globalListF = mconfCls.getDeclaredField("globalMixinList");
            globalListF.setAccessible(true);
            java.util.Collection<Object> globalList = (java.util.Collection<Object>) globalListF.get(null);

            Field cacheF = cinfoCls.getDeclaredField("cache");
            cacheF.setAccessible(true);
            Map<Object, Object> cinfoCache = (Map<Object, Object>) cacheF.get(null);

            Field mconfF = configCls.getDeclaredField("config");
            mconfF.setAccessible(true);
            Field mixinClassesF = mconfCls.getDeclaredField("mixinClasses");
            mixinClassesF.setAccessible(true);
            Field mixinClassesClientF = mconfCls.getDeclaredField("mixinClassesClient");
            mixinClassesClientF.setAccessible(true);
            Field mixinClassesServerF = mconfCls.getDeclaredField("mixinClassesServer");
            mixinClassesServerF.setAccessible(true);
            Field mixinPackageF = mconfCls.getDeclaredField("mixinPackage");
            mixinPackageF.setAccessible(true);

            Set<Object> liveConfigs = (Set<Object>) mixinsCls.getMethod("getConfigs").invoke(null);

                                                                                  
                                                                                
                                                                               
                                                                
            List<Object> processorConfigs = null;
            List<Object> processorPending = null;
            try {
                Object service = Class.forName("org.spongepowered.asm.service.MixinService", true, knot)
                                .getMethod("getService").invoke(null);
                Field trF = service.getClass().getDeclaredField("transformer");
                trF.setAccessible(true);
                Object transformer = trF.get(service);
                if (transformer != null) {
                    Class<?> mtCls = Class.forName("org.spongepowered.asm.mixin.transformer.MixinTransformer", true, knot);
                    Field procF = mtCls.getDeclaredField("processor");
                    procF.setAccessible(true);
                    Object processor = procF.get(transformer);
                    if (processor != null) {
                        Field cfgsF = processor.getClass().getDeclaredField("configs");
                        cfgsF.setAccessible(true);
                        processorConfigs = (List<Object>) cfgsF.get(processor);
                        Field pendF = processor.getClass().getDeclaredField("pendingConfigs");
                        pendF.setAccessible(true);
                        processorPending = (List<Object>) pendF.get(processor);
                    }
                }
            } catch (Throwable t) {
                Logger.warn("[bta73] " + cm.id + ": processor config list unreachable: " + t);
            }

            for (String cfgName : cm.mixinConfigs) {
                try {
                    Object stale = allConfigs.get(cfgName);
                    if (stale != null) {
                        liveConfigs.remove(stale);
                        allConfigs.remove(cfgName);
                        Object mconf = mconfF.get(stale);
                        if (mconf != null) {
                                                                               
                                                                                 
                            if (processorConfigs != null) processorConfigs.remove(mconf);
                            if (processorPending != null) processorPending.remove(mconf);
                            String pkg = String.valueOf(mixinPackageF.get(mconf));
                                                                   
                                                                       
                                                                         
                                                                         
                                                                          
                            if (pkg != null && pkg.endsWith(".")) {
                                pkg = pkg.substring(0, pkg.length() - 1);
                            }
                            java.util.List<List<?>> nameLists = new java.util.ArrayList<List<?>>();
                            nameLists.add((List<?>) mixinClassesF.get(mconf));
                            nameLists.add((List<?>) mixinClassesClientF.get(mconf));
                            nameLists.add((List<?>) mixinClassesServerF.get(mconf));
                            for (List<?> names : nameLists) {
                                if (names == null) continue;
                                for (Object n : names) {
                                    String fqn = (pkg == null || "null".equals(pkg) || pkg.isEmpty())
                                                    ? String.valueOf(n) : pkg + "." + n;
                                    globalList.remove(fqn);
                                                                               
                                                                          
                                                                              
                                                                          
                                                                              
                                                                               
                                                                            
                                                                               
                                                        
                                    cinfoCache.remove(fqn);
                                    cinfoCache.remove(fqn.replace('.', '/'));
                                }
                            }
                        }
                    }
                                                                         
                                                                          
                                                           
                                                                          
                                                                         
                                                                            
                                                                            
                                                                     
                                                                          
                                                                           
                    try {
                        Field regConfigsF = mixinsCls.getDeclaredField("registeredConfigs");
                        regConfigsF.setAccessible(true);
                        java.util.Collection<?> regConfigs = (java.util.Collection<?>) regConfigsF.get(null);
                        if (regConfigs != null && regConfigs.remove(cfgName)) {
                            Logger.info("[bta73] " + cm.id + ": purged " + cfgName
                                            + " from Mixins.registeredConfigs (was blocking re-registration)");
                        }
                    } catch (Throwable t) {
                        Logger.warn("[bta73] " + cm.id + ": registeredConfigs purge failed (" + t
                                        + ") - re-registration may be silently skipped!");
                    }
                                                                             
                                                             
                    mixinsCls.getMethod("addConfiguration", String.class).invoke(null, cfgName);
                                                                             
                                                                                
                    boolean queued = false;
                    for (Object c : liveConfigs) {
                        if (String.valueOf(c).contains(cfgName)) { queued = true; break; }
                    }
                    Logger.info("[bta73] " + cm.id + ": mixin config re-registered post-swap: " + cfgName
                                    + (queued ? " (queued)" : " (NOT QUEUED - registerConfiguration dropped it!)"));
                                                                             
                                                                             
                                                                          
                                                                          
                                                                         
                                                                             
                                                                            
                                                                             
                                                                         
                    sanitizeLateMixinConfig(cfgName, knot, remappedJar);
                } catch (Throwable t) {
                    Logger.warn("[bta73] " + cm.id + ": re-register " + cfgName + " failed: " + t);
                }
            }
                                                                             
                                                                                
            forceMixinReselect(knot);
        } catch (Throwable t) {
            Logger.warn("[bta73] " + cm.id + ": mixin config re-registration setup failed: " + t);
        }
    }

                                                                           
                                                                             
                                                                     
    private static void tryMoveToInbox(ClaimedMod cm) {
        if (cm.fromInbox || fabricActive.contains(cm.id)) return;
        try {
            File inbox = FabricPaths.gameDir().resolve("mods").resolve("legacy73").toFile();
            java.nio.file.Files.createDirectories(inbox.toPath());
            java.nio.file.Path to = inbox.toPath().resolve(cm.jar.getName());
            java.nio.file.Files.move(cm.jar.toPath(), to,
                            java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            cm.jar = to.toFile();
            Logger.info("[bta73] moved 7.3x mod " + to.getFileName() + " -> mods/legacy73/");
        } catch (Throwable t) {
                                                                             
                                                                        
            Logger.warn("[bta73] could not move " + cm.jar.getName() + " to legacy73/: " + t);
        }
    }

                                                                 
                                                                           
                                                                         
                                                                         
                                                                 
                                                                        
                                                                           
    private static byte[] readAllFabricModJson(ZipFile zf) {
        byte[] best = null;
        try {
            Enumeration<? extends ZipEntry> en = zf.entries();
            while (en.hasMoreElements()) {
                ZipEntry e = en.nextElement();
                if (!"fabric.mod.json".equals(e.getName())) continue;
                try {
                    byte[] raw = readAll(zf.getInputStream(e));
                    if (best == null || fabricJsonScore(raw) > fabricJsonScore(best)) {
                        best = raw;
                    }
                } catch (Throwable ignored) {
                }
            }
        } catch (Throwable ignored) {
        }
        return best;
    }

                                                         
    private static int fabricJsonScore(byte[] raw) {
        try {
            Object o = MiniJson.parse(new String(raw, "UTF-8"));
            if (!(o instanceof Map)) return 0;
            Map<?, ?> m = (Map<?, ?>) o;
            int score = 0;
            Object ep = m.get("entrypoints");
            if (ep instanceof Map) score += 100 * ((Map<?, ?>) ep).size();
            Object mx = m.get("mixins");
            if (mx instanceof List) score += 10 * ((List<?>) mx).size();
            score += Math.min(50, raw.length / 100);
            return score;
        } catch (Throwable t) {
            return 0;
        }
    }

                                                                                      
    private static ClaimedMod inspectInbox(File jar) {
        try {
            ZipFile zf = new ZipFile(jar);
            try {
                byte[] rich = readAllFabricModJson(zf);
                if (rich == null) return null;
                String meta = new String(rich, "UTF-8");
                ClaimedMod cm = new ClaimedMod();
                cm.jar = jar;
                parseFabricModJson(meta, cm);
                if (cm.id == null) return null;
                cm.fromInbox = true;
                return cm;
            } finally {
                zf.close();
            }
        } catch (Throwable t) {
            return null;
        }
    }

                                                                                 
    private static ClaimedMod inspect(File jar) {
                                                                              
                                                                             
                                                                           
        try {
            if (com.legacybridge.bridge.BabricBridge.isBabric(jar.getName())) return null;
        } catch (Throwable ignored) {
        }
        try {
            ZipFile zf = new ZipFile(jar);
            try {
                byte[] rich = readAllFabricModJson(zf);
                if (rich == null) return null;                                  
                String meta = new String(rich, "UTF-8");
                boolean is73 = false;
                String why = null;
                try {
                    Object rootProbe = MiniJson.parse(meta);
                    if (rootProbe instanceof Map) {
                        Map<?, ?> metadata = (Map<?, ?>) rootProbe;
                        Object id = metadata.get("id");
                        if ("ironfurnaces".equals(id) && "1.5.4".equals(metadata.get("version"))) {
                            is73 = true;
                            why = "Iron Furnaces 1.5.4 uses the legacy HalpLibe API";
                        } else if (id instanceof String && isNative801Mod((String) id)) {
                            return null;
                        }
                    }
                } catch (Throwable ignored) {
                }
                                                                               
                                                                           
                                                                           
                try {
                    Object rootObj = MiniJson.parse(meta);
                    if (rootObj instanceof Map) {
                        Object deps = ((Map<?, ?>) rootObj).get("depends");
                        if (deps instanceof Map) {
                            Object mc = ((Map<?, ?>) deps).get("minecraft");
                            if (mc != null && mentions73(mc)) {
                                                                              
                                                                            
                                                                        
                                if (com.legacybridge.bridge.BabricBridge.isBabric(jar.getName())) {
                                    return null;
                                }
                                is73 = true;
                                why = "minecraft " + mc + " pin";
                            }
                        }
                    }
                } catch (Throwable ignored) {
                }
                Set<String> marks = markers();
                Enumeration<? extends ZipEntry> en = zf.entries();
                java.util.Set<String> mcRefs = new java.util.LinkedHashSet<String>();
                while (en.hasMoreElements() && !is73) {
                    ZipEntry e = en.nextElement();
                    String nm = e.getName();
                    if (!nm.endsWith(".class") && !nm.endsWith(".json")) continue;
                    byte[] data = readAll(zf.getInputStream(e));
                    for (String m : marks) {
                        if (indexOf(data, m) >= 0) {
                            is73 = true;
                            why = "7.3x-only class " + m;
                            break;
                        }
                    }
                    if (!is73 && nm.endsWith(".class")) {
                                                                                
                        int i = 0;
                        while (true) {
                            int j = indexOf(data, "Lnet/minecraft/", i);
                            if (j < 0) break;
                            int k = j + 1;            
                            while (k < data.length) {
                                char c = (char) (data[k] & 0xFF);
                                boolean ok = (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z')
                                                || (c >= '0' && c <= '9') || c == '_' || c == '$' || c == '/';
                                if (!ok) break;
                                k++;
                            }
                            if (k > j + 16 && k < data.length && data[k] == ';') {
                                mcRefs.add(new String(data, j + 1, k - j - 1,
                                                java.nio.charset.StandardCharsets.US_ASCII));
                            }
                            i = j + 14;
                        }
                    }
                }
                                                                               
                                                                              
                                                                              
                                                            
                                                                                
                                                                             
                                                                           
                                                               
                                                                            
                                                                         
                                                                             
                                                      
                boolean anySrc = false;
                for (String r : mcRefs) {
                    if (r.startsWith("net/minecraft/src/")) { anySrc = true; break; }
                }
                if (anySrc) {
                    return null;                                            
                }
                if (!is73 && !mcRefs.isEmpty() && !Boolean.getBoolean("legacybridge.bta73.noprobe")) {
                    int probed = 0;
                    for (String r : mcRefs) {
                        if (probed++ > 400) break;                     
                        if (r.startsWith("net/minecraft/server/")) continue;
                        if (isServerEnvironment() && r.startsWith("net/minecraft/client/")) continue;
                        if (classRenames.containsKey(r)) continue;                  
                        if (readEngineClass(r) == null) {
                            is73 = true;
                            why = "engine class missing: " + r;
                            break;
                        }
                    }
                }
                if (!is73) return null;
                ClaimedMod cm = new ClaimedMod();
                cm.jar = jar;
                parseFabricModJson(meta, cm);
                if (cm.id == null) return null;
                Logger.info("[bta73] " + cm.id + " claimed (" + why + ")");
                return cm;
            } finally {
                zf.close();
            }
        } catch (Throwable t) {
            return null;
        }
    }

                                                               
    private static void parseFabricModJson(String meta, ClaimedMod cm) {
        try {
            Object rootObj = MiniJson.parse(meta);
            if (!(rootObj instanceof Map)) return;
            Map<?, ?> root = (Map<?, ?>) rootObj;
            Object id = root.get("id");
            if (id instanceof String) cm.id = (String) id;
            Object eps = root.get("entrypoints");
            if (eps instanceof Map) {
                for (Map.Entry<?, ?> e : ((Map<?, ?>) eps).entrySet()) {
                    List<String> vals = new ArrayList<String>();
                    if (e.getValue() instanceof List) {
                        for (Object v : (List<?>) e.getValue()) vals.add(String.valueOf(v));
                    } else {
                        vals.add(String.valueOf(e.getValue()));
                    }
                    cm.entrypoints.put(String.valueOf(e.getKey()), vals);
                }
            }
        } catch (Throwable t) {
            Logger.warn("[bta73] fabric.mod.json parse failed: " + t);
        }
    }

                                                                          
                                                                               
    private static final Set<String> STILL_IN_801 = new HashSet<String>(java.util.Arrays.asList(
                    "net/minecraft/client/render/tessellator/Tessellator"));

                                                 
    private static Set<String> markers() {
        Set<String> m = markers;
        if (m != null) return m;
        synchronized (LegacyBTA73Bridge.class) {
            if (markers != null) return markers;
            Set<String> out = new HashSet<String>();
                                                              
            out.add("net/minecraft/client/entity/particle/");
            out.add("net/minecraft/client/gui/createworld/");
            out.add("net/minecraft/client/render/EntityRenderDispatcher");
            out.add("net/minecraft/client/render/Vertex");
            out.add("net/minecraft/client/render/DisplayList");
            out.add("net/minecraft/client/render/Polygon");
            out.add("net/minecraft/client/render/Framebuffer");
            out.add("net/minecraft/client/render/CameraSorter");
            out.add("net/minecraft/client/render/ChunkRendererComparator");
            out.add("net/minecraft/client/render/RenderBlockCache");
            out.add("net/minecraft/client/gui/ScreenHudDesigner");
            out.add("net/minecraft/client/gui/ScreenSelectServer");
            out.add("net/minecraft/client/MinecraftApplet");
                                                                            
                                                                             
                                                                              
                                                                          
            for (String k : classRenames.keySet()) {
                    if (STILL_IN_801.contains(k)) continue;
                    out.add(k);
            }
            markers = out;
            return out;
        }
    }

                                                                                    
    private static int indexOf(byte[] data, String ascii) {
        return indexOf(data, ascii, 0);
    }

                                                              
    private static int indexOf(byte[] data, String ascii, int from) {
        byte[] pat = ascii.getBytes(java.nio.charset.StandardCharsets.US_ASCII);
        outer: for (int i = from; i <= data.length - pat.length; i++) {
            for (int j = 0; j < pat.length; j++) {
                if (data[i + j] != pat[j]) continue outer;
            }
            return i;
        }
        return -1;
    }

                                                                             

       
                                                                       
                                                                             
                                                                          
       
    public static boolean blockCandidate(Object candidate) {
        try {
            Map<String, ClaimedMod> c = claimedMods();
            if (c.isEmpty()) return false;
            Class<?> k = candidate.getClass();
            String id = null;
                                                                           
                                            
            try {
                id = (String) k.getMethod("getId").invoke(candidate);
            } catch (NoSuchMethodException e) {
                Object info = k.getMethod("getInfo").invoke(candidate);
                id = (String) info.getClass().getMethod("getId").invoke(info);
            }
            boolean block = id != null && c.containsKey(id);
            if (block) {
                Logger.info("[bta73] fabric loader skipping claimed 7.3x mod: " + id);
            }
            return block;
        } catch (Throwable t) {
            System.out.println("[bta73] blockCandidate failed: " + t);
            return false;
        }
    }

                                                                            

       
                                                                             
                                                                       
                                                                        
                                                                
      
                                                                        
                                                                                
                                                                     
                                        
                                                                      
                                                            
                                                                              
                                                 
                                                                            
                                                                              
       
    public static java.io.InputStream rewriteCandidateJson(java.io.InputStream in, String origin) {
        byte[] out = null;
        try {
            byte[] raw = readAll(in);
            if (Boolean.getBoolean("legacybridge.debug") || raw.length < 4) {
                Logger.info("[bta73] candidate metadata: " + origin + " (" + raw.length + " bytes)");
            }
            out = relax73Pins(raw, origin);
            if (out == null) out = raw;
        } catch (Throwable t) {
            Logger.warn("[bta73] candidate metadata rewrite failed (" + origin + "): " + t);
            if (out == null) out = new byte[0];
        }
        return new java.io.ByteArrayInputStream(out);
    }

                                                                             
    private static byte[] relax73Pins(byte[] raw, String origin) {
        try {
            Object rootObj = MiniJson.parse(new String(raw, "UTF-8"));
            if (!(rootObj instanceof Map)) return null;
            Map<String, Object> root = (Map<String, Object>) rootObj;
            Object idO = root.get("id");
            String id = idO instanceof String ? (String) idO : String.valueOf(origin);
            Object depO = root.get("depends");
            if (!(depO instanceof Map)) return null;
            Map<String, Object> deps = (Map<String, Object>) depO;
            boolean changed = false;
            Object mc = deps.get("minecraft");
            if (mc != null && mentions73(mc)) {
                deps.put("minecraft", "*");
                changed = true;
                Logger.info("[bta73] " + id + ": minecraft pin " + mc + " relaxed to * (7.3x mod)");
            }
            Object df = deps.remove("dragonfly");
            if (df != null) {
                changed = true;
                Logger.info("[bta73] " + id + ": dragonfly " + df
                                + " dependency REMOVED (merged into BTA 8.0.1)");
            }
            Object hl = deps.get("halplibe");
            if (hl != null && eraLt6(hl)) {
                deps.put("halplibe", "*");
                changed = true;
                Logger.info("[bta73] " + id + ": halplibe pin " + hl
                                + " relaxed to * (7.3-era; the 8.0.1 build provides it)");
            }
            for (String lib : new String[] {"catalyst", "stationapi", "betalib"}) {
                Object pin = deps.get(lib);
                if (pin != null && !"*".equals(pin)) {
                    deps.put(lib, "*");
                    changed = true;
                    Logger.info("[bta73] " + id + ": " + lib + " pin " + pin
                                    + " relaxed to * (7.3-era library - install the modern BTA-tagged release from Modrinth if this mod needs it)");
                }
            }
            if (!changed) return null;
            return MiniJson.write(root).getBytes("UTF-8");
        } catch (Throwable t) {
            Logger.warn("[bta73] relax73Pins failed (" + origin + "): " + t);
            return null;
        }
    }

                                                                             
    private static boolean mentions73(Object v) {
        String s = String.valueOf(v);
        return s.contains("7.3") || s.contains("7.2");
    }

                                                                              
    private static boolean eraLt6(Object v) {
        String s = String.valueOf(v);
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("\\d+").matcher(s);
        return m.find() && Integer.parseInt(m.group()) < 6;
    }

                                                                     
                                                                              
                                                                       
                                                                       
                                                                         
    public static void loadAll() {
        Map<String, ClaimedMod> mods = claimedMods();
        if (mods.isEmpty()) return;
        ClassLoader knot = knotClassLoader();
        for (ClaimedMod cm : mods.values()) {
            if (fabricActive.contains(cm.id)) {
                                                                              
                                                                        
                                                                            
                                                                             
                                                                           
                                                                           
                                                                          
                                                                      
                                                                              
                Logger.info("[bta73] " + cm.id + ": fabric-active (preLaunch swap) - "
                                + "bridge dispatches entrypoints (fabric saw the stripped json)");
                if (knot != null) {
                    modLoaders.put(cm.id, knot);
                    deferred.add(new Object[] {cm, knot});
                    deferredRecipes.add(new Object[] {cm, knot});
                    invokeEntrypoint(cm, knot, "main", "onInitialize", new Class<?>[0]);
                    invokeEntrypoint(cm, knot, "client", "onInitializeClient", new Class<?>[0]);
                    invokeEntrypoint(cm, knot, "preLaunch", "onPreLaunch", new Class<?>[0]);
                }
                continue;
            }
            try {
                loadOne(cm);
            } catch (Throwable t) {
                Logger.error("[bta73] failed to load " + cm.id + " (" + cm.jar.getName() + ")", t);
            }
                                                                             
                                                                              
                                                               
            tryMoveToInbox(cm);
        }
                                                                  
                                                                          
                                                                         
                                                                    
                                                                      
                                                                      
                                                                          
                                                                        
                                                                            
                                                                           
        dispatchInitPhase();
                                                                            
                                                                          
                                                                            
        applyLightningConductorVisibility();
    }

                                                                          
                                                                         
                                                                         
    static volatile boolean conductorPassDone = false;

    public static void firstTickConductorPass() {
        if (conductorPassDone) return;
        conductorPassDone = true;
        applyLightningConductorVisibility();
    }

                                                                        
                                                                   
                                                               
                                                                        
                                                                           
                                                             
                                                                      
                                                                     
                                                                   
    private static void applyLightningConductorVisibility() {
        try {
            java.util.Set<String> modNses = new java.util.HashSet<String>();
            Map<String, ClaimedMod> mods = claimed;
            if (mods != null) {
                for (ClaimedMod cm : mods.values()) modNses.add(cm.id);
            }
            if (modNses.isEmpty()) return;
            Class<?> blocksClass = Class.forName("net.minecraft.core.block.Blocks");
            Object[] blocksList = (Object[]) blocksClass.getField("blocksList").get(null);
            int[] lightBlock = (int[]) blocksClass.getField("lightBlock").get(null);
            int n = 0;
            for (Object b : blocksList) {
                if (!(b instanceof net.minecraft.core.block.Block)) continue;
                try {
                    net.minecraft.core.block.Block<?> blk = (net.minecraft.core.block.Block<?>) b;
                    String ns = String.valueOf(blk.namespaceId());
                    int colon = ns.indexOf(':');
                    String nsOnly = colon > 0 ? ns.substring(0, colon) : ns;
                    if (!modNses.contains(nsOnly)) continue;                           
                    Object mat = blk.getMaterial();
                    int cond = (Integer) mat.getClass().getMethod("getConductivity").invoke(mat);
                    int id = blk.id();
                    if (cond >= 5 && id >= 0 && id < lightBlock.length && lightBlock[id] == 0) {
                        lightBlock[id] = 255;
                        n++;
                        Logger.info("[bta73] lightning conductor " + ns
                                        + " (conductivity " + cond + ") -> heightmap visible");
                    }
                } catch (Throwable ignored) {
                }
            }
            if (n > 0) {
                Logger.info("[bta73] lightning-conductor pass: " + n + " block(s) heightmap-visible");
            }
        } catch (Throwable t) {
            Logger.warn("[bta73] lightning-conductor pass failed: " + t);
        }
    }

                                                               
    private static boolean initPhaseDone = false;

                                                                          
                                                                          
                                                                           
                                                                         
                                  
    private static void dispatchInitPhase() {
        if (initPhaseDone) return;
        initPhaseDone = true;
        Map<String, ClaimedMod> mods = claimed;
        if (mods == null || mods.isEmpty()) return;
        for (String key : new String[] { "afterBlockInit", "afterItemInit" }) {
            for (ClaimedMod cm : mods.values()) {
                ClassLoader loader = modLoaders.get(cm.id);
                if (loader == null) continue;
                                                                        
                                                               
                invokeEntrypoint(cm, loader, key, key, new Class<?>[0]);
            }
        }
                                                                           
                                                                          
                                                                      
                                                                           
                                                                           
                                                          
    }

                                                                       
    private static final java.util.List<Object[]> deferred =
                    new java.util.concurrent.CopyOnWriteArrayList<Object[]>();

                                                                              
                                                                            
                                                                          
                                                                            
                                                                            
                                         
    private static final java.util.Map<String, ClassLoader> modLoaders =
                    new java.util.concurrent.ConcurrentHashMap<String, ClassLoader>();

                                                                         
                                                                           
                                                                            
                                                                       
                                                                    
    public static void dispatchBeforeGameStart() {
        boolean client = !isServerEnvironment();
        try {
            Legacy73ContentSync.registerNamespaces();
        } catch (Throwable ignored) {
        }
        Map<String, ClaimedMod> mods = claimed;
        if (mods == null) return;
        for (ClaimedMod cm : mods.values()) {
            ClassLoader loader = modLoaders.get(cm.id);
            if (loader == null) continue;
                                                                          
                                                     
            invokeEntrypoint(cm, loader, "beforeGameStart", "beforeGameStart", new Class<?>[0]);
            if (client) {
                invokeEntrypoint(cm, loader, "beforeClientStart", "beforeClientStart", new Class<?>[0]);
            }
        }
    }

                                                                             
                                                                         
                                                                          
                                                                            
                                                    
    public static void dispatchAfterGameStart() {
        com.legacybridge.LegacyAdvancedSurvivalCompat.initialize();
        boolean client = !isServerEnvironment();
        Map<String, ClaimedMod> mods = claimed;
        if (mods != null) {
            for (ClaimedMod cm : mods.values()) {
                ClassLoader loader = modLoaders.get(cm.id);
                if (loader == null) continue;
                                                                
                invokeEntrypoint(cm, loader, "afterGameStart", "afterGameStart", new Class<?>[0]);
                if (client) {
                    invokeEntrypoint(cm, loader, "afterClientStart", "afterClientStart", new Class<?>[0]);
                }
            }
        }
        try {
            com.legacybridge.SteelUnifier.refresh();
            Legacy73ContentSync.syncAll();
        } catch (Throwable t) {
            Logger.warn("[bta73] content sync failed: " + t);
        }
    }

                                                                          
                                                                            
                                                                              
                                                                          
                                                                          
                                                                         
    private static final java.util.List<Object[]> deferredRecipes =
                    new java.util.concurrent.CopyOnWriteArrayList<Object[]>();

                                                                             
                                                                    
                                                                             
                                              
    public static void runDeferredModelInits() {
        for (Object[] d : deferred) {
            try {
                invokeModelish((ClaimedMod) d[0], (ClassLoader) d[1], "initModels");
            } catch (Throwable t) {
                Logger.warn("[bta73] deferred initModels failed: " + t);
            }
        }
        deferred.clear();
        runDeferredRecipes();
                                                                              
                                                         
        try {
            Halplibe53Bridge.replayDeferredModels();
        } catch (Throwable t) {
            Logger.warn("[bta73] deferred model replay failed: " + t);
        }
    }

    public static void runDeferredRecipes() {
        com.legacybridge.SteelUnifier.refresh();
                                                                          
                                                                               
                                                                     
                                                                           
                                                                   
        for (Object[] d : deferredRecipes) {
            ClassLoader loader = (ClassLoader) d[1];
            invokeEntrypoint((ClaimedMod) d[0], loader, "recipesReady", "initNamespaces", new Class<?>[0]);
        }
        for (Object[] d : deferredRecipes) {
            ClassLoader loader = (ClassLoader) d[1];
            invokeEntrypoint((ClaimedMod) d[0], loader, "recipesReady", "onRecipesReady", new Class<?>[0]);
            invokeEntrypoint((ClaimedMod) d[0], loader, "tagsReady", "onTagsReady", new Class<?>[0]);
        }
        deferredRecipes.clear();
        com.legacybridge.SteelUnifier.refresh();
    }

    private static void loadOne(ClaimedMod cm) throws Exception {
        Logger.info("[bta73] loading " + cm.id + " from " + cm.jar.getName()
                        + (cm.fromInbox ? " (legacy73 inbox)" : "")
                        + " (entrypoints: " + cm.entrypoints.keySet() + ")");
        Set<String> assetDirs = new HashSet<String>();
        File outJar = buildRemappedJar(cm, assetDirs);
        int classCount = cm.lastClassCount;

                                                                               
                                                                             
                                                                   
        ClassLoader knot = knotClassLoader();
        boolean viaKnot = false;
        if (knot != null) {
            try {
                Method addUrl = knot.getClass().getMethod("addUrlFwd", java.net.URL.class);
                addUrl.setAccessible(true);
                addUrl.invoke(knot, outJar.toURI().toURL());
                viaKnot = true;
                Logger.info("[bta73] " + cm.id + ": jar on knot classloader ("
                                + outJar.getName() + ", " + classCount + " classes)");
            } catch (Throwable t) {
                Logger.warn("[bta73] " + cm.id + ": knot addUrlFwd failed (" + t
                                + ") - falling back to bridge classloader");
            }
        }

                                                                             
                                                                           
        if (viaKnot) {
            for (String cfg : cm.mixinConfigs) {
                try {
                                                                             
                                                                               
                                                                               
                                                                            
                                                                           
                                                                
                                                                               
                                    
                    Class<?> mixinsCls = Class.forName("org.spongepowered.asm.mixin.Mixins", true, knot);
                    Logger.info("[bta73] " + cm.id + ": Mixins service from "
                                    + mixinsCls.getClassLoader());
                    mixinsCls.getMethod("addConfiguration", String.class).invoke(null, cfg);
                    Object all = mixinsCls.getMethod("getConfigs").invoke(null);
                    Logger.info("[bta73] " + cm.id + ": mixin config registered: " + cfg
                                    + "; registry=" + all);
                    sanitizeLateMixinConfig(cfg, knot, outJar);
                    forceMixinReselect(knot);
                } catch (Throwable t) {
                    Logger.warn("[bta73] " + cm.id + ": mixin config " + cfg + " failed: " + t);
                }
            }
        }

        ClassLoader loader = viaKnot ? knot
                        : new BridgeClassLoader(toDotted(readCacheClasses(outJar)),
                                        Thread.currentThread().getContextClassLoader());
                                                                              
                                                                        
        modLoaders.put(cm.id, loader);
                                                          
        invokeEntrypoint(cm, loader, "main", "onInitialize", new Class<?>[0]);
                                                                          
                                                                            
                                                                           
                                                                            
                                  
        invokeEntrypoint(cm, loader, "onInitializeClient", "onInitializeClient", new Class<?>[0]);
                                                                    
                                                                             
                                                                            
                                                                            
                                                                           
        deferred.add(new Object[] {cm, loader});
        deferredRecipes.add(new Object[] {cm, loader});
        Logger.info("[bta73] " + cm.id + " loaded: " + classCount + " classes, "
                        + assetDirs.size() + " assets"
                        + (cm.mixinConfigs.isEmpty() ? "" : ", mixins: " + cm.mixinConfigs));
    }

       
                                                                          
                                                                       
                                                             
                                                       
                                                                 
                                                            
                                      
                                                                                  
                                                                       
       
    private static File buildRemappedJar(ClaimedMod cm) throws Exception {
        return buildRemappedJar(cm, new HashSet<String>());
    }

    private static boolean isServerEnvironment() {
        return net.fabricmc.loader.api.FabricLoader.getInstance().getEnvironmentType()
                == net.fabricmc.api.EnvType.SERVER;
    }

    private static volatile String transformCacheFingerprint;

    private static String cachePipeline() throws java.io.IOException {
        String digest = transformCacheFingerprint;
        if (digest == null) {
            digest = LegacyBTA73Cache.transformFingerprint(LegacyBTA73Bridge.class, new String[]{
                    "/com/legacybridge/bridge/LegacyBTA73Cache.class",
                    "/com/legacybridge/bridge/LegacyBTA73Bridge.class",
                    "/com/legacybridge/bridge/Enchanting73Compat.class",
                    "/com/legacybridge/bridge/TileCoordinates73.class",
                    "/com/legacybridge/bridge/MixinRemap73.class",
                    "/com/legacybridge/bridge/MixinRemap73$1.class",
                    "/com/legacybridge/bridge/DeepItemModels73.class",
                    "/com/legacybridge/bridge/MoonSteelRewinderCompat.class",
                    "/com/legacybridge/bridge/LegacyMobEffects73.class",
                    "/com/legacybridge/bridge/Legacy73Calls.class",
                    "/com/legacybridge/bridge/LegacyBTA73Bridge$Remapper73.class",
                    "/com/legacybridge/bridge/Legacy73Hits.class",
                    "/com/legacybridge/bridge/Legacy73Hits$HitType.class",
                    "/assets/legacybridge/mappings/bta73-to-bta801.json",
                    "/assets/legacybridge/mappings/bta73-sigdrift.json",
                    "/assets/legacybridge/mappings/bta73-final-methods.json",
                    "/assets/legacybridge/mappings/bta73-final-redirects.json"
            });
            transformCacheFingerprint = digest;
        }
        return com.legacybridge.LegacyBridge.VERSION + "|" + RENDERER_CACHE_ABI + "|" + digest + "|"
                + net.fabricmc.loader.api.FabricLoader.getInstance().getEnvironmentType().name();
    }

    private static synchronized File buildRemappedJar(ClaimedMod cm, Set<String> assetDirs) throws Exception {
        Path folder = FabricPaths.gameDir().resolve("config").resolve("legacybridge").resolve("cache73-content");
        LegacyBTA73Cache cache = LegacyBTA73Cache.open(folder, cm.id, cm.jar.toPath(), cachePipeline());
        File outJar = cache.jar.toFile();
        if (cache.isHit()) {
            long t0 = System.currentTimeMillis();
            try {
                ZipFile czf = new ZipFile(outJar);
                try {
                    Enumeration<? extends ZipEntry> cen = czf.entries();
                    int nClasses = 0;
                    while (cen.hasMoreElements()) {
                        ZipEntry ce = cen.nextElement();
                        String cn = ce.getName();
                        if (cn.endsWith(".class")) nClasses++;
                        if (!ce.isDirectory() && cn.startsWith("assets/")) assetDirs.add(cn);
                        if ((cn.endsWith(".mixins.json") || cn.equals("mixins.json"))
                                        && !cm.mixinConfigs.contains(cn)) {
                            cm.mixinConfigs.add(cn);
                        }
                    }
                    cm.lastClassCount = nClasses;
                } finally {
                    czf.close();
                }
                Logger.info("[bta73] " + cm.id + ": remap cache hit " + outJar.getName()
                                + " (" + cm.lastClassCount + " classes) in "
                                + (System.currentTimeMillis() - t0) + "ms");
                return outJar;
            } catch (Throwable t) {
                Logger.warn("[bta73] " + cm.id + ": cache jar unreadable (" + t + ") - remapping");
            }
        }
        Map<String, byte[]> classes = new LinkedHashMap<String, byte[]>();
        Map<String, byte[]> resources = new LinkedHashMap<String, byte[]>();
                                                                                
                                                                              
                                                                
        {
            ZipFile szf = new ZipFile(cm.jar);
            try {
                Enumeration<? extends ZipEntry> sen = szf.entries();
                while (sen.hasMoreElements()) {
                    ZipEntry se = sen.nextElement();
                    String sn = se.getName();
                    if (!sn.endsWith(".class")) continue;
                    try {
                        org.objectweb.asm.tree.ClassNode scn = new org.objectweb.asm.tree.ClassNode();
                        new org.objectweb.asm.ClassReader(readAll(szf.getInputStream(se))).accept(scn, 0);
                        MixinRemap73.registerSuper(sn.substring(0, sn.length() - 6), scn.superName);
                    } catch (Throwable ignored) {
                    }
                }
            } finally {
                szf.close();
            }
        }
        ZipFile zf = new ZipFile(cm.jar);
                                                                                
        byte[] richJson = readAllFabricModJson(zf);
        try {
            Enumeration<? extends ZipEntry> en = zf.entries();
            while (en.hasMoreElements()) {
                ZipEntry e = en.nextElement();
                String n = e.getName();
                if (n.endsWith(".class")) {
                    byte[] raw = readAll(zf.getInputStream(e));
                    byte[] bridged;
                    try {
                        bridged = MixinRemap73.bridgeCallSites(raw, classRenames);
                    } catch (Throwable tb) {
                                                                               
                                                                                
                                                                           
                        Logger.warn("[bta73] " + cm.id + ": bridgeCallSites failed on "
                                        + n + " (" + tb + ") - keeping unbridged bytes");
                        bridged = raw;
                    }
                    Remapper73 rm = new Remapper73();
                    byte[] remapped = remap(bridged, rm);
                    byte[] processed = MixinRemap73.processMixin(remapped, classRenames);
                                                                            
                                                                             
                                                                          
                                                                                
                                                                             
                                                                     
                                                                          
                    try {
                        processed = MixinRemap73.adaptOverrides(processed, classRenames);
                    } catch (Throwable t) {
                        com.legacybridge.Logger.warn("[bta73] adaptOverrides failed for "
                                        + n + " - keeping un-adapted class: " + t);
                    }
                    processed = MixinRemap73.fixInterfaceDefaultSupers(processed);
                    processed = MixinRemap73.redirectFinalOverrides(processed);
                    processed = MoonSteelRewinderCompat.repair(n, processed);
                    processed = MixinRemap73.neutralizeBrokenModelOverrides(processed);
                    if ("betterwithenchanting".equals(cm.id)) {
                        processed = Enchanting73Compat.adapt(n, processed, isServerEnvironment());
                    }
                    String outName = rm.mapType(n.substring(0, n.length() - 6));
                    classes.put(outName, processed);
                } else if (n.startsWith("assets/") && !n.endsWith("/")) {
                    extractAsset(cm, n, zf.getInputStream(e));
                    resources.put(n, readAll(zf.getInputStream(e)));
                    assetDirs.add(n);
                } else if (!n.endsWith("/")) {
                                                                       
                    resources.put(n, readAll(zf.getInputStream(e)));
                    if (n.endsWith(".mixins.json") || n.equals("mixins.json")) {
                        cm.mixinConfigs.add(n);
                    }
                                                                               
                                                                               
                                                                           
                                                                               
                                                                              
                    if (n.startsWith("lang/") && n.endsWith(".lang")) {
                        String[] parts = n.split("/");
                                                                                                  
                        if (parts.length == 4) {
                            String relocated = "assets/" + parts[1] + "/lang/" + parts[2] + "/" + parts[3];
                            if (!resources.containsKey(relocated)) {
                                resources.put(relocated, resources.get(n));
                                Logger.info("[bta73] " + cm.id + ": lang relocated " + n + " -> " + relocated);
                            }
                        } else if (parts.length == 3 && parts[2].endsWith(".lang")) {
                                                                               
                                                                                
                            String locale = parts[2].substring(0, parts[2].length() - 5);
                            String relocated = "assets/" + parts[1] + "/lang/" + locale + "/" + parts[2];
                            if (!resources.containsKey(relocated)) {
                                resources.put(relocated, resources.get(n));
                                Logger.info("[bta73] " + cm.id + ": lang relocated " + n + " -> " + relocated);
                            }
                        }
                    }
                }
            }
        } finally {
            zf.close();
        }
        TileCoordinates73.adapt(classes);
        cm.lastClassCount = classes.size();

                                                                     
                                                                       
                                                                              
                                                                             
                                                                             
                                                                      
        if (richJson != null) {
            resources.put("fabric.mod.json", richJson);
        }
        if (resources.containsKey("fabric.mod.json")) {
            resources.put("fabric.mod.json",
                            relaxDeps(new String(resources.get("fabric.mod.json"), "UTF-8")));
        }

                                                                 
                                                                        
                                                                         
                                                                           
                                                                      
        for (Map.Entry<String, byte[]> re : new java.util.ArrayList<Map.Entry<String, byte[]>>(resources.entrySet())) {
            String rn = re.getKey();
            if (!rn.endsWith(".mixins.json") && !rn.equals("mixins.json")) continue;
            try {
                String txt = new String(re.getValue(), "UTF-8");
                String out = txt;
                                                        
                out = out.replaceAll("(\"required\"\\s*:\\s*)true", "$1false");
                                                                                
                out = out.replaceAll("(\"defaultRequire\"\\s*:\\s*)[1-9]\\d*", "$1" + "0");
                if (!out.equals(txt)) {
                    resources.put(rn, out.getBytes("UTF-8"));
                    Logger.info("[bta73] " + cm.id + ": mixin config softened ("
                                    + rn + "): required=false, defaultRequire=0");
                }
            } catch (Throwable ignored) {
            }
        }

                                                                         
                                                                          
                                                                          
                                                                 
                                                                            
                                                                        
                                                                           
                                                                          
        {
            int wrapped = 0;
            for (List<String> eps : cm.entrypoints.values()) {
                for (String ep : eps) {
                    String key = ep.replace('.', '/');
                    byte[] cb = classes.get(key);
                    if (cb == null) continue;
                    byte[] guarded = MixinRemap73.wrapEntrypointMethods(key, cb, cm.id);
                    if (guarded != null) {
                        classes.put(key, guarded);
                        wrapped++;
                    }
                }
            }
            if (wrapped > 0) {
                Logger.info("[bta73] " + cm.id + ": " + wrapped
                                + " entrypoint class(es) wrapped (mod failure can no longer crash the game)");
            }
        }

                                                                            
                                                                            
                                                                            
                                                                          
                                                                          
                                                                           
                                                                         
                                                                          
                                                                   
                                                                         
                                                                           
                                                                
                                                                     
                                                                          
                                                                        
                                                                           
                                                                          
        for (String rn : new HashSet<String>(resources.keySet())) {
            if (!rn.endsWith("-refmap.json")) continue;
            byte[] raw = resources.get(rn);
            int mappings = 0;
            try {
                Object ro = MiniJson.parse(new String(raw, "UTF-8"));
                if (ro instanceof Map) {
                    Object mo = ((Map<?, ?>) ro).get("mappings");
                    if (mo instanceof Map) mappings = ((Map<?, ?>) mo).size();
                }
            } catch (Throwable ignored) {
            }
            if (mappings > 0) {
                resources.put(rn, "{\"mappings\":{},\"data\":{}}".getBytes("UTF-8"));
                Logger.info("[bta73] " + cm.id + ": refmap " + rn + " neutralized ("
                                + mappings + " stale 7.3x descriptor pin(s)) - "
                                + "drift-rewritten annotation values are the effective selectors");
            }
        }

        Path staging = cache.stagingFile();
        try {
            try (ZipOutputStream zos = new ZipOutputStream(Files.newOutputStream(staging))) {
                                                                                  
                                                                                   
                                                                              
                                                                             
                                                                             
                                                                      
                Set<String> dirs = new java.util.LinkedHashSet<String>();
                for (String n : classes.keySet()) {
                    for (int i = n.indexOf('/'); i >= 0; i = n.indexOf('/', i + 1)) {
                        dirs.add(n.substring(0, i + 1));
                    }
                }
                for (String n : resources.keySet()) {
                    for (int i = n.indexOf('/'); i >= 0; i = n.indexOf('/', i + 1)) {
                        dirs.add(n.substring(0, i + 1));
                    }
                }
                for (String d : dirs) {
                    zos.putNextEntry(new ZipEntry(d));
                    zos.closeEntry();
                }
                for (Map.Entry<String, byte[]> e : classes.entrySet()) {
                    zos.putNextEntry(new ZipEntry(e.getKey() + ".class"));
                    zos.write(e.getValue());
                    zos.closeEntry();
                }
                for (Map.Entry<String, byte[]> e : resources.entrySet()) {
                    zos.putNextEntry(new ZipEntry(e.getKey()));
                    zos.write(e.getValue());
                    zos.closeEntry();
                }
            }
            cache.publish(staging);
        } finally {
            Files.deleteIfExists(staging);
        }
        return outJar;
    }

                                                                      
    private static Map<String, byte[]> readCacheClasses(File jar) throws Exception {
        Map<String, byte[]> out = new LinkedHashMap<String, byte[]>();
        ZipFile zf = new ZipFile(jar);
        try {
            Enumeration<? extends ZipEntry> en = zf.entries();
            while (en.hasMoreElements()) {
                ZipEntry e = en.nextElement();
                if (e.getName().endsWith(".class")) {
                    out.put(e.getName().substring(0, e.getName().length() - 6)
                                    .replace('/', '.'), readAll(zf.getInputStream(e)));
                }
            }
        } finally {
            zf.close();
        }
        return out;
    }

                                                                    
    private static byte[] relaxDeps(String json) {
        try {
            StringBuilder sb = new StringBuilder(json);
                                                                                
                                                                            
            String[] pins = {"\"minecraft\"", "\"halplibe\"", "\"catalyst\"", "\"dragonfly\"",
                            "\"stationapi\"", "\"betalib\""};
            for (String pin : pins) {
                int i = sb.indexOf(pin);
                if (i < 0) continue;
                                                                               
                                                                             
                int c = sb.indexOf(":", i + pin.length());
                if (c < 0) continue;
                int v1 = sb.indexOf("\"", c);
                if (v1 < 0) continue;
                int v2 = sb.indexOf("\"", v1 + 1);
                if (v2 < 0) continue;
                sb.replace(v1 + 1, v2, "*");
            }
            return sb.toString().getBytes("UTF-8");
        } catch (Throwable t) {
            return json.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        }
    }

    private static Map<String, byte[]> toDotted(Map<String, byte[]> classes) {
        Map<String, byte[]> out = new LinkedHashMap<String, byte[]>();
        for (Map.Entry<String, byte[]> e : classes.entrySet()) {
            out.put(e.getKey().replace('/', '.'), e.getValue());
        }
        return out;
    }

                                                                                          
    private static ClassLoader knotClassLoader() {
        ClassLoader cl = LegacyBTA73Bridge.class.getClassLoader();
                                                                                
        while (cl != null) {
            if (cl.getClass().getName().endsWith("KnotClassLoader")) return cl;
            cl = cl.getParent();
        }
        cl = Thread.currentThread().getContextClassLoader();
        while (cl != null) {
            if (cl.getClass().getName().endsWith("KnotClassLoader")) return cl;
            cl = cl.getParent();
        }
        return null;
    }

                                                                           
                                                                    
    static byte[] readEngineClass(String internalName) throws Exception {
                                                                                
                                                                              
                                                                            
        InputStream in = LegacyBTA73Bridge.class.getClassLoader()
                        .getResourceAsStream(internalName + ".class");
        if (in == null) {
            ClassLoader knot = knotClassLoader();
            if (knot != null && knot != LegacyBTA73Bridge.class.getClassLoader()) {
                in = knot.getResourceAsStream(internalName + ".class");
            }
        }
        if (in == null) return null;
        try {
            return readAll(in);
        } finally {
            try { in.close(); } catch (Throwable ignored) { }
        }
    }

                                                                            
                                                                           
                                                                             
    public static ClassLoader readEngineClassCL() {
        ClassLoader knot = knotClassLoader();
        if (knot != null) return knot;
        return LegacyBTA73Bridge.class.getClassLoader();
    }

                                                                                
    private static void invokeModelish(ClaimedMod cm, ClassLoader loader, String key) {
        List<String> eps = cm.entrypoints.get(key);
        if (eps == null || eps.isEmpty()) return;
        for (String cn : eps) {
            if (LegacyNativeModelEntrypoints.owns(key, cm.id, cn)) {
                Logger.info("[bta73] native provider owns " + key + ": " + cm.id + " -> " + cn);
                continue;
            }
            try {
                Class<?> c = Class.forName(cn, true, loader);
                                                                                   
                                                                                                  
                tryInvoke(c, "initBlockModels", "net.minecraft.client.render.block.model.BlockModelDispatcher");
                tryInvoke(c, "initItemModels", "net.minecraft.client.render.item.model.ItemModelDispatcher");
                tryInvoke(c, "initEntityModels", "net.minecraft.client.render.EntityRendererDispatcher");
                Logger.info("[bta73] " + cm.id + ": " + key + " -> " + cn);
            } catch (Throwable t) {
                Logger.warn("[bta73] " + cm.id + ": " + key + " failed on " + cn + ": " + t
                                + (t.getCause() != null ? " (cause: " + t.getCause() + ")" : ""));
            }
        }
    }

    private static void tryInvoke(Class<?> c, String method, String dispatcherClass) {
        try {
            Method m = null;
            for (Method mm : c.getMethods()) {
                if (mm.getName().equals(method) && mm.getParameterTypes().length == 1) {
                    m = mm;
                    break;
                }
            }
            if (m == null) return;
            Class<?> dc = Class.forName(dispatcherClass, true, Thread.currentThread().getContextClassLoader());
            Object arg = null;
            try {
                arg = dc.getMethod("getInstance").invoke(null);
            } catch (Throwable ignored) {
            }
            if (arg == null) {
                try {
                    java.lang.reflect.Field f = dc.getField("INSTANCE");
                    arg = f.get(null);
                } catch (Throwable ignored) {
                }
            }
            m.invoke(c.newInstance(), arg);
        } catch (Throwable t) {
            Logger.warn("[bta73] " + c.getName() + "." + method + " failed: " + t);
        }
    }

    private static void invokeEntrypoint(ClaimedMod cm, ClassLoader loader,
                    String key, String method, Class<?>[] argTypes) {
        if ("client".equals(key) && "onInitializeClient".equals(method)
                && net.fabricmc.loader.api.FabricLoader.getInstance().getEnvironmentType()
                        == net.fabricmc.api.EnvType.SERVER) return;
        List<String> eps = cm.entrypoints.get(key);
        if (eps == null || eps.isEmpty()) return;
        for (String cn : eps) {
            if ("main".equals(key) && "onInitialize".equals(method) && fabricActive.contains(cm.id)
                    && LegacyNativeModelEntrypoints.ownsFabricMain(cm.id, cn)) {
                Logger.info("[bta73] Fabric owns main/onInitialize: " + cm.id + " -> " + cn);
                continue;
            }
                                                                            
                                                                          
                                                                                
                                                                                 
                                                                              
            if (("recipesReady".equals(key)
                    || ("ironfurnaces".equals(cm.id) && fabricActive.contains(cm.id)
                        && ("beforeGameStart".equals(key) || "afterGameStart".equals(key)))
                    || ("afterItemInit".equals(key) && "afterItemInit".equals(method)))
                    && LegacyNativeModelEntrypoints.owns(key, cm.id, cn)) {
                Logger.info("[bta73] native provider owns " + key + "/" + method + ": " + cm.id + " -> " + cn);
                continue;
            }
            try {
                Class<?> c = Class.forName(cn, true, loader);
                Object inst = c.newInstance();
                Method m = null;
                for (Method mm : c.getMethods()) {
                    if (mm.getName().equals(method) && mm.getParameterTypes().length == argTypes.length) {
                        m = mm;
                        break;
                    }
                }
                if (m != null) {
                    m.invoke(inst, new Object[argTypes.length]);
                }
                Logger.info("[bta73] " + cm.id + ": " + key + " -> " + cn
                                + (m == null ? " (no " + method + " method - class init only)" : " OK"));
            } catch (Throwable t) {
                Logger.warn("[bta73] " + cm.id + ": " + key + " failed on " + cn + ": " + t);
                Throwable cause = t.getCause() != null ? t.getCause() : t;
                java.io.StringWriter sw = new java.io.StringWriter();
                cause.printStackTrace(new java.io.PrintWriter(sw));
                Logger.warn("[bta73] cause: " + sw.toString().trim());
            }
        }
    }

                                                                             

                                                          
    static class Remapper73 extends Remapper {
        @Override
        public String map(String internalName) {
            String m = classRenames.get(internalName);
            return m != null ? m : internalName;
        }

        @Override
        public String mapMethodName(String owner, String name, String desc) {
            if (!redirectOwners.contains(owner)) return name;
            String nn = methodRedirects.get(owner + "\t" + name + "\t" + desc);
            return nn != null ? nn : name;
        }
    }

    static byte[] remap(byte[] raw, Remapper73 rm) {
        ClassReader cr = new ClassReader(raw);
        ClassWriter cw = new ClassWriter(0);
        org.objectweb.asm.ClassVisitor chain = new ClassRemapper(cw, rm);
                                                                             
                                                                             
                                                                        
                                                                            
                                          
        if (!fieldRedirects.isEmpty()) {
            chain = new org.objectweb.asm.ClassVisitor(org.objectweb.asm.Opcodes.ASM9, chain) {
                public org.objectweb.asm.MethodVisitor visitMethod(int acc, String n, String d, String s2, String[] ex) {
                    org.objectweb.asm.MethodVisitor mv = super.visitMethod(acc, n, d, s2, ex);
                    return new org.objectweb.asm.MethodVisitor(org.objectweb.asm.Opcodes.ASM9, mv) {
                        public void visitFieldInsn(int op, String owner, String name, String desc) {
                            if (op == org.objectweb.asm.Opcodes.GETFIELD
                                            && "net/minecraft/core/util/phys/HitResult".equals(owner)) {
                                String bridgeMethod = null;
                                if ("hitType".equals(name)
                                                && "Lnet/minecraft/core/util/phys/HitResult$HitType;".equals(desc)) {
                                    bridgeMethod = "type";
                                } else if ("entity".equals(name)
                                                && "Lnet/minecraft/core/entity/Entity;".equals(desc)) {
                                    bridgeMethod = "entity";
                                }
                                if (bridgeMethod != null) {
                                    super.visitMethodInsn(org.objectweb.asm.Opcodes.INVOKESTATIC,
                                                    "com/legacybridge/bridge/Legacy73Hits", bridgeMethod,
                                                    "(Lnet/minecraft/core/util/phys/HitResult;)" + desc, false);
                                    return;
                                }
                            }
                            String to = fieldRedirects.get(owner + "\t" + name + "\t" + desc);
                            if (to != null && to.startsWith("getter\t")) {
                                                                                
                                                                               
                                                                                 
                                                                             
                                                                        
                                String[] g = to.split("\t");
                                if (op == org.objectweb.asm.Opcodes.GETFIELD) {
                                    super.visitMethodInsn(org.objectweb.asm.Opcodes.INVOKEVIRTUAL,
                                                    owner, g[1], g[2], false);
                                } else {
                                                                              
                                    super.visitInsn(org.objectweb.asm.Opcodes.POP2);
                                }
                                return;
                            }
                            if (to != null) {
                                int t1 = to.indexOf('\t');
                                int t2 = to.indexOf('\t', t1 + 1);
                                if (t2 < 0) {
                                                                                  
                                    super.visitFieldInsn(op, to.substring(0, t1), to.substring(t1 + 1), desc);
                                    return;
                                }
                                                                                           
                                                                                                
                                                                                            
                                super.visitFieldInsn(op, to.substring(0, t1),
                                                to.substring(t1 + 1, t2), to.substring(t2 + 1));
                                return;
                            }
                            super.visitFieldInsn(op, owner, name, desc);
                        }
                    };
                }
            };
        }
        cr.accept(chain, 0);
        return cw.toByteArray();
    }

                                                                             

                                                                      
    private static void extractAsset(ClaimedMod cm, String entry, InputStream in) {
        try {
            Path out = FabricPaths.gameDir().resolve("legacybridge").resolve(entry);
            Files.createDirectories(out.getParent());
            if (!Files.exists(out)) {
                OutputStream os = Files.newOutputStream(out);
                byte[] buf = new byte[8192];
                int r;
                while ((r = in.read(buf)) > 0) os.write(buf, 0, r);
                os.close();
            }
        } catch (Throwable t) {
            Logger.warn("[bta73] asset extract failed: " + entry + " (" + t + ")");
        }
    }

    private static byte[] readAll(InputStream in) throws Exception {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        int r;
        while ((r = in.read(buf)) > 0) bos.write(buf, 0, r);
        in.close();
        return bos.toByteArray();
    }

                                                                     
    static class BridgeClassLoader extends ClassLoader {
        private final Map<String, byte[]> classes;

        BridgeClassLoader(Map<String, byte[]> classes, ClassLoader parent) {
            super(parent);
            this.classes = classes;
        }

        @Override
        protected Class<?> findClass(String name) throws ClassNotFoundException {
            byte[] b = classes.get(name);
            if (b == null) throw new ClassNotFoundException(name);
            return defineClass(name, b, 0, b.length);
        }

        @Override
        protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
            synchronized (getClassLoadingLock(name)) {
                Class<?> c = findLoadedClass(name);
                if (c == null) {
                    try {
                        c = getParent().loadClass(name);
                    } catch (ClassNotFoundException ignored) {
                    }
                    if (c == null) c = findClass(name);
                }
                if (resolve) resolveClass(c);
                return c;
            }
        }
    }

                                                                               
                                                                              
                                                     
                                                                               
                                                                            
                                                                             
                                                                              
                                                                               
                                                             

    private static final Map<Object, Object> RENDERER_MODELS = new java.util.IdentityHashMap<Object, Object>();

                                                                         
                                                    
                                                                 
                                                                             
                                                                         
                                                           
    private static final java.util.Set<String> REPORTED_HANDLER_FAILURES =
                    java.util.Collections.synchronizedSet(new java.util.HashSet<String>());

    public static void mixinHandlerFailed(String handler, Throwable t) {
                                                                            
        String key = handler + ":" + String.valueOf(t);
        if (!REPORTED_HANDLER_FAILURES.add(key)) return;
        if (REPORTED_HANDLER_FAILURES.size() > 512) return;                 
        Logger.warn("[bta73] mixin handler " + handler + " failed: " + t
                        + " - feature disabled, game continues");
    }

    public static void entrypointFailed(String modId, String method, Throwable t) {
        Logger.warn("[bta73] entrypoint " + method + " of mod " + modId
                        + " failed: " + t + " - the mod is skipped, game continues");
    }

    public static void attachModel(Object renderer, Object model) {
        if (renderer == null || model == null) return;
        RENDERER_MODELS.put(renderer, model);
        Logger.info("[bta73-model] bound " + model.getClass().getSimpleName()
                + " -> " + renderer.getClass().getSimpleName());
    }

                                                                               
                                                                               
                                                                          
    private static final Map<Class<?>, String> ENTITY_TEX73 = new HashMap<Class<?>, String>();

    public static void noteEntityTex73(Class<?> entityClass, String basePath) {
        if (entityClass == null || basePath == null) return;
        ENTITY_TEX73.put(entityClass, basePath);
        Logger.info("[bta73-model] texture path " + entityClass.getSimpleName() + " -> " + basePath);
    }

                                                                           
                                                                        
                                                                          
    public static void applyEntityTex73ForProbe(net.minecraft.core.entity.Mob mob) {
        applyEntityTex73(mob);
    }

    static void applyEntityTex73(net.minecraft.core.entity.Mob mob) {
        if (mob == null) return;
        String base = ENTITY_TEX73.get(mob.getClass());
        if (base == null) return;
        try {
            java.lang.reflect.Field f = net.minecraft.core.entity.Mob.class.getDeclaredField("basePath");
            f.setAccessible(true);
            if (!base.equals(f.get(mob))) {
                                                                       
                                                                           
                                                                         
                f.set(mob, base);
                java.lang.reflect.Field dt = net.minecraft.core.entity.Mob.class.getDeclaredField("defaultTexture");
                dt.setAccessible(true);
                dt.set(mob, base + "0.png");
                                                                               
                if (mob.getClass().getClassLoader().getResource(
                        (base + "variants.json").substring(1)) != null) {
                    java.lang.reflect.Field vj = net.minecraft.core.entity.Mob.class.getDeclaredField("variantJsonPath");
                    vj.setAccessible(true);
                    vj.set(mob, base + "variants.json");
                }
                Logger.info("[bta73-model] basePath applied: " + mob.getClass().getSimpleName()
                        + " -> " + base);
            }
        } catch (Throwable t) {
            Logger.warn("[bta73-model] basePath apply failed: " + t);
        }
    }

                                                                               
                                                                              
                                                                                
                                                                           
                                                                             
                                                 
    public static void registerModParticle73(Object dispatcher, String key, Object value) {
        if (key == null || value == null) return;
        try {
            Object entry = value;
            if (value instanceof Class) {
                entry = makeParticleEntry73((Class<?>) value);
            }
                                                                          
                                                                               
                                             
            Object disp = Class.forName("net.minecraft.client.render.particle.ParticleDispatcher", true,
                    readEngineClassCL()).getMethod("getInstance").invoke(null);
            disp.getClass().getMethod("addDispatch", Object.class, Object.class)
                    .invoke(disp, key, entry);
            Logger.info("[bta73-particle] registered '" + key + "' -> "
                    + (value instanceof Class ? ((Class<?>) value).getName() : String.valueOf(value)));
        } catch (Throwable t) {
            Logger.warn("[bta73-particle] register '" + key + "' failed: " + t);
        }
    }

    private static Object makeParticleEntry73(final Class<?> pc) throws Throwable {
        final Class<?> entryIface = Class.forName(
                "net.minecraft.client.render.particle.ParticleEntry", true, readEngineClassCL());
                                                                                    
        java.lang.reflect.Constructor<?> ctor = null;
        boolean withInt = false;
        for (java.lang.reflect.Constructor<?> c : pc.getDeclaredConstructors()) {
            Class<?>[] pt = c.getParameterTypes();
            if (pt.length == 7 && pt[0].getName().endsWith(".World")) { ctor = c; break; }
            if (pt.length == 8 && pt[0].getName().endsWith(".World")) { ctor = c; withInt = true; break; }
        }
        if (ctor == null) throw new IllegalStateException("no (World,double x6[+int]) ctor on " + pc.getName());
        ctor.setAccessible(true);
        final java.lang.reflect.Constructor<?> fctor = ctor;
        final boolean fint = withInt;
        return java.lang.reflect.Proxy.newProxyInstance(pc.getClassLoader(),
                new Class[]{entryIface}, new java.lang.reflect.InvocationHandler() {
                    @Override
                    public Object invoke(Object proxy, java.lang.reflect.Method m, Object[] a) throws Throwable {
                        String n = m.getName();
                        if ("enabled".equals(n)) return Boolean.TRUE;
                        if ("newParticle".equals(n)) {
                                                                       
                            Object w = a[0];
                            Object p;
                            if (fint) {
                                p = fctor.newInstance(w, a[1], a[2], a[3], a[4], a[5], a[6], a[7]);
                            } else {
                                p = fctor.newInstance(w, a[1], a[2], a[3], a[4], a[5], a[6]);
                            }
                            return p;
                        }
                        if ("equals".equals(n)) return proxy == a[0];
                        if ("hashCode".equals(n)) return System.identityHashCode(proxy);
                        if ("toString".equals(n)) return "LegacyBridgeParticleEntry[" + pc.getName() + "]";
                        return null;
                    }
                });
    }

                                                                             
                                                                                    
    public static final class ClientRendering {
        private ClientRendering() {}
        private static final Map<Object, Legacy73ModelAdapter> RENDERER_ADAPTERS =
                new java.util.IdentityHashMap<Object, Legacy73ModelAdapter>();
                                                                                  
                                                                              
                                                                                 
        public static org.useless.dragonfly.models.entity.StaticEntityModel legacyModelLayer(
                Object renderer, net.minecraft.core.entity.Mob mob, float f1, float f2, int layer) {
            if (layer != 0) return Legacy73ModelAdapter.NOOP;
            Legacy73ModelAdapter a = RENDERER_ADAPTERS.get(renderer);
            if (a == null) {
                Object model = RENDERER_MODELS.get(renderer);
                a = new Legacy73ModelAdapter(model);
                RENDERER_ADAPTERS.put(renderer, a);
                if (model == null) {
                    Logger.warn("[bta73-model] no 7.3 model bound to "
                            + renderer.getClass().getName() + " - renders empty");
                } else {
                    Logger.info("[bta73-model] adapter ready: " + model.getClass().getSimpleName()
                            + " via " + renderer.getClass().getSimpleName());
                }
            }
            a.prepare(mob, f1);
            return a;
        }
    }

                                                                           
    private static org.joml.Matrix4fStack debugModelStack() {
        try {
            java.lang.reflect.Method m = com.legacybridge.gl.LegacyGL11.class
                            .getDeclaredMethod("stackForPublic", int.class);
            m.setAccessible(true);
            return (org.joml.Matrix4fStack) m.invoke(null, Integer.valueOf(0x1700));
        } catch (Throwable t) {
            return null;
        }
    }

    private static String matrixBrief(org.joml.Matrix4f m) {
        try {
            return String.format("[%+.2f %+.2f %+.2f | %+.1f]",
                            m.m00(), m.m01(), m.m02(), m.m03());
        } catch (Throwable t) {
            return "?";
        }
    }

                                                                              
                                                                            
                                                                             
                                                                          
                                                                            
                                  
    public static int PRE_CALLS = 0;
    public static void legacyPreRender(Object self, net.minecraft.core.entity.Mob mob,
            double x, double y, double z, float f1, float f2) {
        if (mob == null) return;
        PRE_CALLS++;
        if (PRE_CALLS == 3) {
                                                                             
                                                                     
            try {
                org.joml.Matrix4fStack our = debugModelStack();
                Object glr = null;
                try {
                    java.lang.reflect.Field fInst = Class.forName("net.minecraft.client.render.renderer.GLRenderer")
                                    .getDeclaredField("instance");
                    fInst.setAccessible(true);
                    glr = fInst.get(null);
                } catch (Throwable ignored) {
                }
                org.joml.Matrix4f engine = glr == null ? null
                                : (org.joml.Matrix4f) glr.getClass().getMethod("modelM4f").invoke(null);
                com.legacybridge.Logger.warn("[p23diag] legacyPreRender call#3 mob="
                        + mob.getClass().getSimpleName() + " xyz=" + x + "/" + y + "/" + z
                        + " yRot=" + mob.yRot + " yBodyRot=" + mob.yBodyRot
                        + (our == null ? " OUR-STACK=NULL" : " our=" + matrixBrief(our))
                        + (engine == null ? " ENGINE-M4=NULL" : " engine=" + matrixBrief(engine))
                        + " same=" + (our != null && engine != null && our == engine));
            } catch (Throwable t) {
                com.legacybridge.Logger.warn("[p23diag] matrix dump failed: " + t);
            }
        }
        com.legacybridge.gl.LegacyGL11.glTranslatef((float) x, (float) y, (float) z);
        com.legacybridge.gl.LegacyGL11.glDisable(com.legacybridge.gl.LegacyGL11.GL_CULL_FACE);
                                                           
        float bodyYaw = com.legacybridge.bridge.LegacyEntityBridge.getBodyYaw(mob, f1);
        com.legacybridge.gl.LegacyGL11.glRotatef(180.0F - bodyYaw, 0.0F, 1.0F, 0.0F);
                                                                           
                                                           
        if (mob.deathTime > 0) {
            float death = ((float) mob.deathTime + f1 - 1.0F) / 20.0F * 1.6F;
            if (death < 0.0F) death = 0.0F;
            death = (float) Math.sqrt(death);
            if (death > 1.0F) death = 1.0F;
            com.legacybridge.gl.LegacyGL11.glRotatef(death * 90.0F, 0.0F, 0.0F, 1.0F);
        }
        com.legacybridge.gl.LegacyGL11.glScalef(-1.0F, -1.0F, 1.0F);
        com.legacybridge.gl.LegacyGL11.glTranslatef(0.0F, -24F * 0.0625F - 0.0078125F, 0.0F);
    }

                                                                             
                                                               
    public static final class Legacy73ModelAdapter implements org.useless.dragonfly.models.entity.StaticEntityModel {
        public static final Legacy73ModelAdapter NOOP = new Legacy73ModelAdapter(null);
        private static final org.joml.primitives.AABBd BOUNDS =
                new org.joml.primitives.AABBd(-2.0, -2.0, -2.0, 2.0, 2.0, 2.0);
                                                                         
                                                                       
                                                                  
        public static final java.util.concurrent.atomic.AtomicLong RENDER_CALLS =
                        new java.util.concurrent.atomic.AtomicLong();
        public static volatile long LAST_GL_VERTICES = -1;

                                                                         
                                                                        
                                                                    
                                                                          
                                                                            
                                                                   
                                                                             
                                                                     
                                                                         
                                                                        
                                                                     
                                                                            
        private static net.minecraft.client.render.tessellator.TessellatorGeneral tess() {
            try {
                return net.minecraft.client.render.renderer.GLRenderer.getTessellator();
            } catch (Throwable t) {
                return null;
            }
        }

                                                                            
                                                                        
                                                                             
                                                                       
                                                         
        private static java.lang.reflect.Method mGetEntityTex;
        private static java.lang.reflect.Method mLoadTexture;
        private static java.lang.reflect.Field fTextureManager;
        private static void bindMobTexture(net.minecraft.core.entity.Mob mob) {
            try {
                if (mGetEntityTex == null || !mGetEntityTex.getDeclaringClass().isInstance(mob)) {
                    mGetEntityTex = null;
                    for (java.lang.reflect.Method m : mob.getClass().getMethods()) {
                        if ("getEntityTexture".equals(m.getName()) && m.getParameterCount() == 0) {
                            mGetEntityTex = m; break;
                        }
                    }
                }
                if (mGetEntityTex == null) return;
                Object tex = mGetEntityTex.invoke(mob);
                if (!(tex instanceof String)) return;
                Object mc = net.minecraft.client.Minecraft.getMinecraft();
                if (fTextureManager == null) {
                    fTextureManager = mc.getClass().getField("textureManager");
                }
                Object tm = fTextureManager.get(mc);
                if (mLoadTexture == null) {
                    mLoadTexture = tm.getClass().getMethod("loadTexture", String.class);
                }
                Object t = mLoadTexture.invoke(tm, tex);
                if (t instanceof net.minecraft.client.render.texture.Texture) {
                    com.legacybridge.gl.LegacyGL11.noteExternalTexture(
                                    (net.minecraft.client.render.texture.Texture) t);
                }
            } catch (Throwable ignored) {
            }
        }

        private final Object model;                                                        
        private net.minecraft.core.entity.Mob mob;
        private float partialTick;
        private boolean warned;

        Legacy73ModelAdapter(Object model) {
            this.model = model;
        }

        void prepare(net.minecraft.core.entity.Mob mob, float partialTick) {
            this.mob = mob;
            this.partialTick = partialTick;
            applyEntityTex73(mob);
        }

        @Override
        public void render() {
            if (model == null || mob == null) return;
            RENDER_CALLS.incrementAndGet();
            long v0 = com.legacybridge.gl.LegacyGL11.vertexCount();
                                                                       
                                                                            
                                               
            net.minecraft.client.render.tessellator.TessellatorGeneral tess = tess();
            if (tess != null) {
                bindMobTexture(mob);
                byte light = 15;
                try {
                    light = mob.getLightIndex(partialTick);
                } catch (Throwable ignored) {
                }
                com.legacybridge.gl.LegacyGL11.beginEntityDraw(tess, light);
            }
            try {
                net.minecraft.client.render.model.ModelBase mb =
                        (net.minecraft.client.render.model.ModelBase) model;
                float pt = partialTick;
                                                                   
                                                                            
                                                                               
                                                                 
                                                                               
                                                                        
                                                              
                                                        
                                                
                                                                  
                                                                            
                                                                      
                                                                          
                                                                        
                                                           
                float swingAmount = com.legacybridge.bridge.LegacyEntityBridge.getLimbYaw(mob, pt);
                if (swingAmount > 1.0F) swingAmount = 1.0F;
                float swingPos = com.legacybridge.bridge.LegacyEntityBridge.getLimbSwing(mob, pt);
                float age = com.legacybridge.bridge.LegacyEntityBridge.getAge(mob, pt);
                float bodyYaw = com.legacybridge.bridge.LegacyEntityBridge.getBodyYaw(mob, pt);
                float headYaw = com.legacybridge.bridge.LegacyEntityBridge.getHeadYaw(mob, pt);
                float headPitch = com.legacybridge.bridge.LegacyEntityBridge.getHeadPitch(mob, pt);
                mb.onGround = swingAmount;
                mb.isRiding = com.legacybridge.bridge.LegacyEntityBridge.isRiding(mob);
                mb.setLivingAnimations(mob, swingPos, swingAmount, pt);
                mb.render(swingPos, swingAmount, age, headYaw - bodyYaw, headPitch, 0.0625F);
                LAST_GL_VERTICES = com.legacybridge.gl.LegacyGL11.vertexCount() - v0;
            } catch (Throwable t) {
                if (!warned) {
                    warned = true;
                    Logger.warn("[bta73-model] legacy model render failed: " + t);
                }
            } finally {
                if (tess != null) {
                    com.legacybridge.gl.LegacyGL11.endEntityDraw();
                }
            }
        }

        @Override
        public void resetBones() {
        }

        @Override
        public org.useless.dragonfly.models.entity.BoneTransform getTransform(String bone) {
            return null;
        }

        @Override
        public org.joml.primitives.AABBdc visibleBounds() {
            return BOUNDS;
        }

        @Override
        public void translateToBone(String bone) {
        }

        @Override
        public void delete() {
        }
    }
}
                                                                              
                                                                            
                                                             
final class MiniJson {
        private final String s;
        private int i;

        private MiniJson(String s) {
            this.s = s;
        }

        static Object parse(String s) {
            MiniJson p = new MiniJson(s);
            p.ws();
            Object v = p.value();
            return v;
        }

        private Object value() {
            if (i >= s.length()) return null;
            char c = s.charAt(i);
            switch (c) {
                case '{': return obj();
                case '[': return arr();
                case '"': return str();
                case 't': i += 4; return Boolean.TRUE;
                case 'f': i += 5; return Boolean.FALSE;
                case 'n': i += 4; return null;
                default: return num();
            }
        }

        private Map<String, Object> obj() {
            Map<String, Object> m = new LinkedHashMap<String, Object>();
            i++; ws();
            if (i < s.length() && s.charAt(i) == '}') { i++; return m; }
            while (i < s.length()) {
                ws();
                String k = str();
                ws();
                i++;       
                ws();
                m.put(k, value());
                ws();
                char c = s.charAt(i++);
                if (c == '}') break;
            }
            return m;
        }

        private List<Object> arr() {
            List<Object> l = new ArrayList<Object>();
            i++; ws();
            if (i < s.length() && s.charAt(i) == ']') { i++; return l; }
            while (i < s.length()) {
                ws();
                l.add(value());
                ws();
                char c = s.charAt(i++);
                if (c == ']') break;
            }
            return l;
        }

        private String str() {
            StringBuilder b = new StringBuilder();
            i++;                 
            while (i < s.length()) {
                char c = s.charAt(i++);
                if (c == '"') break;
                if (c == '\\' && i < s.length()) {
                    char e = s.charAt(i++);
                    switch (e) {
                        case 'n': b.append('\n'); break;
                        case 't': b.append('\t'); break;
                        case 'r': b.append('\r'); break;
                        case 'u':
                            if (i + 4 <= s.length()) {
                                b.append((char) Integer.parseInt(s.substring(i, i + 4), 16));
                                i += 4;
                            }
                            break;
                        default: b.append(e);
                    }
                } else {
                    b.append(c);
                }
            }
            return b.toString();
        }

        private Object num() {
            int start = i;
            while (i < s.length()) {
                char c = s.charAt(i);
                if ((c >= '0' && c <= '9') || c == '-' || c == '+' || c == '.' || c == 'e' || c == 'E') i++;
                else break;
            }
            try {
                String t = s.substring(start, i);
                if (t.contains(".") || t.contains("e") || t.contains("E")) return Double.valueOf(t);
                return Long.valueOf(t);
            } catch (Throwable t) {
                return null;
            }
        }

        private void ws() {
            while (i < s.length()) {
                char c = s.charAt(i);
                if (c == ' ' || c == '\n' || c == '\r' || c == '\t') i++;
                else break;
            }
        }

                                                                             
                                                                          
                                                                                    
        static String write(Object v) {
            StringBuilder b = new StringBuilder();
            writeValue(b, v);
            return b.toString();
        }

        private static void writeValue(StringBuilder b, Object v) {
            if (v == null) { b.append("null"); return; }
            if (v instanceof String) { writeString(b, (String) v); return; }
            if (v instanceof Boolean) { b.append(v.toString()); return; }
            if (v instanceof Double) {
                double d = (Double) v;
                if (d == Math.floor(d) && !Double.isInfinite(d) && Math.abs(d) < 1e15) {
                    b.append((long) d);                                 
                } else {
                    b.append(d);
                }
                return;
            }
            if (v instanceof Number) { b.append(v.toString()); return; }
            if (v instanceof Map) {
                b.append('{');
                boolean first = true;
                for (Map.Entry<?, ?> e : ((Map<?, ?>) v).entrySet()) {
                    if (!first) b.append(',');
                    first = false;
                    writeString(b, String.valueOf(e.getKey()));
                    b.append(':');
                    writeValue(b, e.getValue());
                }
                b.append('}');
                return;
            }
            if (v instanceof List) {
                b.append('[');
                boolean first = true;
                for (Object o : (List<?>) v) {
                    if (!first) b.append(',');
                    first = false;
                    writeValue(b, o);
                }
                b.append(']');
                return;
            }
            writeString(b, String.valueOf(v));
        }

        private static void writeString(StringBuilder b, String s) {
            b.append('"');
            for (int i = 0; i < s.length(); i++) {
                char c = s.charAt(i);
                switch (c) {
                    case '"': b.append("\\\""); break;
                    case '\\': b.append("\\\\"); break;
                    case '\n': b.append("\\n"); break;
                    case '\r': b.append("\\r"); break;
                    case '\t': b.append("\\t"); break;
                    default:
                        if (c < 0x20) b.append(String.format("\\u%04x", (int) c));
                        else b.append(c);
                }
            }
            b.append('"');
        }
    }

