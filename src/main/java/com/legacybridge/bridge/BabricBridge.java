package com.legacybridge.bridge;

import com.legacybridge.BridgeRuntime;
import com.legacybridge.FabricPaths;
import com.legacybridge.Logger;
import com.legacybridge.LegacyBridge;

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
        public String displayName;
        public String environment = "*";
        public boolean inbox;
        private boolean deferredRoot;
        public boolean intermediary;
        public File distribution;
        public String nestedPath;
        public String parentId;
        public String parentLocation;
        public boolean rawLibrary;
        public boolean libraryReady;
        public final List<String> declaredJars=new ArrayList<>();
        public final List<BabricMod> children=new ArrayList<>();
        public final Map<String,Object> dependencies = new LinkedHashMap<>();
        public final Map<String,String> failures = new LinkedHashMap<>();
        public final Map<String,String> skipped = new LinkedHashMap<>();
        public final Map<String,String> unsupported = new LinkedHashMap<>();
        public final List<String> successful = new ArrayList<>();
        private boolean attempted;
        public boolean applies() {
            String side=net.fabricmc.loader.api.FabricLoader.getInstance().getEnvironmentType().name();
            return "*".equals(environment)||side.equalsIgnoreCase(environment);
        }
        public String status() {
            if (!applies()) return "skipped";
            if (successful.isEmpty()&&!libraryReady) return "failed";
            return failures.isEmpty()&&unsupported.isEmpty()?"loaded":"partial";
        }
        public void fail(String stage,String message) {
            failures.put(stage,message);
            if(error==null) error=message;
        }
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

    public static boolean isBabric(File jar) {
        if(jar==null) return false;
        for(BabricMod m:detect()) {
            try { if(m.jar.getCanonicalFile().equals(jar.getCanonicalFile())) return true; }
            catch(java.io.IOException ignored) { if(m.jar.getAbsoluteFile().equals(jar.getAbsoluteFile())) return true; }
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
                    java.util.Arrays.sort(files, java.util.Comparator.comparing(File::getName));
                    boolean inbox = root.getName().equals("babric");
                    for (File f : files) {
                        if (!f.isFile()) continue;
                        String ln = f.getName().toLowerCase(Locale.ROOT);
                        if (!ln.endsWith(".jar") && !ln.endsWith(".zip")) continue;
                        if (ln.contains("legacybridge")) continue;
                        boolean deferred = !inbox && agentDeferred(f);
                        BabricMod m = inspect(f, inbox || deferred);
                        if (m != null) {m.deferredRoot=deferred;out.add(m);}
                        else if(deferred) throw new DropInFailure("Deferred original Babric archive failed source inspection: "+f.getName(),null);
                    }
                }
            } catch (DropInFailure failure) {
                throw failure;
            } catch (Throwable t) {
                Logger.warn("[babric] scan failed: " + t);
            }
            dedupeDeferred(out);
            detected = out;
            if (!out.isEmpty()) {
                StringBuilder sb = new StringBuilder("[babric] claimed babric b1.7.3 mods:");
                for (BabricMod m : out) sb.append(' ').append(m.id).append(" (").append(m.jar.getName()).append(')');
                Logger.info(sb.toString());
            }
            return out;
        }
    }

    private static final class DropInFailure extends IllegalStateException {
        DropInFailure(String message,Throwable cause){super(message,cause);}
    }

    private static Class<?> agentClass() throws Exception {
        try {
            return Class.forName("com.legacybridge.agent.BabricDropInAgent",false,ClassLoader.getSystemClassLoader());
        } catch(ClassNotFoundException ignored) {return null;}
    }

    private static boolean sameAgent(Class<?> agent)throws Exception {
        var source=agent.getProtectionDomain().getCodeSource();
        var own=BabricBridge.class.getProtectionDomain().getCodeSource();
        return source!=null&&own!=null&&java.nio.file.Files.isSameFile(java.nio.file.Paths.get(source.getLocation().toURI()),java.nio.file.Paths.get(own.getLocation().toURI()));
    }

    public static void verifyAgentReceipts() {
        try {
            Class<?> agent=agentClass();
            if(agent==null||!Boolean.TRUE.equals(agent.getMethod("validateDeferred",java.nio.file.Path.class).invoke(null,FabricPaths.gameDir().resolve("mods"))))return;
            if(!sameAgent(agent))throw new DropInFailure("Active Babric drop-in agent must be the same installed LL JAR",null);
            if(!net.fabricmc.loader.api.FabricLoader.getInstance().getModContainer("minecraft").map(m->"8.0.1".equals(m.getMetadata().getVersion().getFriendlyString())).orElse(false))
                throw new DropInFailure("Active Babric drop-in agent requires actual native Fabric Minecraft 8.0.1",null);
            detect();
        } catch(DropInFailure failure){throw failure;}
        catch(Exception|LinkageError failure){
            Throwable actual=failure instanceof java.lang.reflect.InvocationTargetException x&&x.getCause()!=null?x.getCause():failure;
            throw new DropInFailure("Babric drop-in receipt verification failed: "+actual,actual);
        }
    }

    public static boolean isAgentDeferredOriginal(java.nio.file.Path source) {return source!=null&&agentDeferred(source.toFile());}

    private static boolean agentDeferred(File file) {
        try {
            Class<?> agent=agentClass();
            if(agent==null||!sameAgent(agent))return false;
            return Boolean.TRUE.equals(agent.getMethod("claimedOriginal",java.nio.file.Path.class).invoke(null,file.toPath()));
        } catch(Exception|LinkageError failure) {
            Throwable actual=failure instanceof java.lang.reflect.InvocationTargetException x&&x.getCause()!=null?x.getCause():failure;
            throw new DropInFailure("Babric drop-in receipt rejected for "+file.getName()+": "+actual,actual);
        }
    }

    private static void dedupeDeferred(List<BabricMod> source) {
        Map<String,List<BabricMod>> groups=new LinkedHashMap<>();
        for(BabricMod mod:source)if(mod.inbox)groups.computeIfAbsent(mod.id,k->new ArrayList<>()).add(mod);
        for(var group:groups.values()){
            if(group.size()<2||group.stream().noneMatch(m->m.deferredRoot))continue;
            BabricMod first=group.get(0);
            for(int i=1;i<group.size();i++){
                BabricMod next=group.get(i);
                try {
                    var a=first.jar.toPath();var b=next.jar.toPath();
                    if(!Files.isRegularFile(a,java.nio.file.LinkOption.NOFOLLOW_LINKS)||!Files.isRegularFile(b,java.nio.file.LinkOption.NOFOLLOW_LINKS)||Files.size(a)>256L*1024*1024||Files.size(b)>256L*1024*1024||Files.mismatch(a,b)!=-1)
                        throw new DropInFailure("Conflicting Babric mod ID "+first.id+": "+a+" and "+b+"; keep exactly one original distribution before launch",null);
                    Logger.warn("[babric] Identical duplicate Babric original "+next.jar+" omitted; using "+first.jar+" once");
                } catch(java.io.IOException failure){throw new DropInFailure("Cannot verify duplicate Babric original "+first.id,failure);}
            }
            for(int i=1;i<group.size();i++)source.remove(group.get(i));
        }
    }

    private static boolean accepts(Object constraint,String version) {
        if(constraint instanceof List<?> list) {
            for(Object entry:list) if(accepts(entry,version)) return true;
            return false;
        }
        if(!(constraint instanceof String str)) return false;
        try {
            return net.fabricmc.loader.api.metadata.version.VersionPredicate.parse(str)
                .test(net.fabricmc.loader.api.Version.parse(version));
        } catch(Exception ignored) { return str.equals(version); }
    }

    private static boolean beta(Object constraint) {
        return accepts(constraint,"1.0.0-beta.7.3")||accepts(constraint,"b1.7.3");
    }

    private static BabricMod inspect(File jar, boolean inbox) { return inspect(jar,inbox,null,null); }

    public static BabricMod inspectNested(File jar,File distribution,String nestedPath) {
        return inspect(jar,true,distribution,nestedPath);
    }

    private static BabricMod inspect(File jar, boolean inbox,File distribution,String nestedPath) {
        try (ZipFile zf = new ZipFile(jar)) {
            ZipEntry fmj = zf.getEntry("fabric.mod.json");
            if (fmj == null) return null;
            if(zf.size()>32768) throw new java.io.IOException("Babric archive entry limit");
            BabricMod m = new BabricMod();
            m.jar=jar; m.inbox=inbox; m.distribution=distribution; m.nestedPath=nestedPath;
            byte[] originalMeta=readBounded(zf,fmj,1<<20);
            byte[] runtimeMeta=LegacyRetroBlocksDependency.project(jar,originalMeta);
            parseMeta(new String(runtimeMeta,java.nio.charset.StandardCharsets.UTF_8),m);
            if(runtimeMeta!=originalMeta){m.skipped.put("entrypoint:bhcreative:event_bus","Exact RetroBlocks BHCreative-only tab disabled in native BTA; dependency removed from runtime metadata");Logger.info("[babric] Exact RetroBlocks BHCreative-only dependency/tab omitted; original archive untouched");}
            if(m.id==null) return null;
            Object mc=m.dependencies.get("minecraft");
            if(mc!=null&&!beta(mc)) return null;
            boolean explicitBeta=mc!=null&&beta(mc)&&!accepts(mc,"8.0.1")&&!accepts(mc,"1.21.1");
            boolean hasSrc=false,hasCore=false,hasNumeric=false,engineReferences=false;
            long classBytes=0;
            var en=zf.entries();
            while(en.hasMoreElements()) {
                var e=en.nextElement();
                if(!e.getName().endsWith(".class")) continue;
                if(e.getSize()<0||e.getSize()>(96L<<20)-classBytes) throw new java.io.IOException("Babric aggregate class size limit");
                byte[] data=readBounded(zf,e,16<<20); classBytes+=data.length;
                hasSrc|=indexOf(data,"net/minecraft/src/")>=0;
                hasCore|=indexOf(data,"net/minecraft/core/")>=0;
                hasNumeric|=indexOf(data,"net/minecraft/class_")>=0;
                engineReferences|=indexOf(data,"net/minecraft/")>=0||indexOf(data,"org/lwjgl/")>=0||indexOf(data,"forge/")>=0;
                if(hasCore) return null;
            }
            m.intermediary=(explicitBeta||distribution!=null)&&hasNumeric&&LegacyBabricIntermediary.usesIntermediary(jar);
            if(!hasSrc&&!m.intermediary&&!(inbox&&explicitBeta)&&distribution==null) return null;
            m.rawLibrary=distribution!=null&&!engineReferences&&!m.intermediary&&m.entrypoints.isEmpty()&&m.unsupported.isEmpty();
            Logger.info("[babric] "+m.id+" claimed ("+(inbox?"babric inbox":"mods root scan")+", side="+m.environment+", intermediary="+m.intermediary+")");
            return m;
        } catch(Throwable t) { Logger.warn("[babric] inspection failed for "+jar.getName()+": "+t); return null; }
    }

    private static void parseMeta(String meta,BabricMod m) {
        if(!(MiniJson.parse(meta) instanceof Map<?,?> root)) return;
        if(root.get("id") instanceof String id&&id.matches("[a-z][a-z0-9_-]{1,63}")) m.id=id;
        if(root.get("version") instanceof String version) m.version=version;
        if(root.get("name") instanceof String name) m.displayName=name;
        if(root.get("environment") instanceof String side) m.environment=side;
        if(root.get("depends") instanceof Map<?,?> deps)
            deps.forEach((key,value)->m.dependencies.put(String.valueOf(key),value));
        if(root.get("entrypoints") instanceof Map<?,?> eps) {
            for(var e:eps.entrySet()) {
                String key=String.valueOf(e.getKey());
                List<String> vals=new ArrayList<>();
                List<?> entries=e.getValue() instanceof List<?> list?list:java.util.Collections.singletonList(e.getValue());
                for(Object v:entries) {
                    if(v instanceof String value) vals.add(value);
                    else if(v instanceof Map<?,?> def&&"default".equals(def.get("adapter"))&&def.get("value") instanceof String value) vals.add(value);
                    else if(!((key.equals("client")||key.equals("server"))&&!net.fabricmc.loader.api.FabricLoader.getInstance().getEnvironmentType().name().equalsIgnoreCase(key))) m.unsupported.put("entrypoint:"+key,"Unsupported language adapter or entrypoint declaration");
                }
                m.entrypoints.put(key,vals);
                if(!key.equals("main")&&!key.equals("client")&&!key.equals("server")) m.unsupported.put("entrypoint:"+key,"Custom entrypoint provider unavailable");
            }
        }
        if(root.get("mixins") instanceof List<?> mixins) for(Object def:mixins) {
            if(def instanceof String name) m.mixinConfigs.add(name);
            else if(def instanceof Map<?,?> entry&&entry.get("config") instanceof String name) {
                Object side=entry.get("environment");
                if(side==null||"*".equals(side)||net.fabricmc.loader.api.FabricLoader.getInstance().getEnvironmentType().name().equalsIgnoreCase(String.valueOf(side))) m.mixinConfigs.add(name);
            }
        }
        if(!m.mixinConfigs.isEmpty()) m.unsupported.put("mixins",String.join(", ",m.mixinConfigs));
        if(root.get("accessWidener") instanceof String aw) m.unsupported.put("accessWidener",aw);
        if(root.get("jars") instanceof List<?> nested) for(Object declaration:nested) {
            if(declaration instanceof Map<?,?> entry&&entry.get("file") instanceof String name) m.declaredJars.add(name);
            else m.unsupported.put("nestedJars","Invalid nested dependency declaration");
        }
    }

    public static String missingDependency(BabricMod m, Map<String,BabricMod> available) { return missingDependency(m,available,true); }

    public static String missingDependency(BabricMod m, Map<String,BabricMod> available,boolean initialized) {
        var fabric=net.fabricmc.loader.api.FabricLoader.getInstance();
        for(var e:m.dependencies.entrySet()) {
            String id=e.getKey(); Object constraint=e.getValue();
            if(id.equals("minecraft")&&beta(constraint)) continue;
            BabricMod dep=available.get(id);
            if(dep==m) return id+" (self dependency)";
            if(dep!=null) {
                if(accepts(constraint,dep.version)) {
                    if(dep.applies()) {
                        if(!initialized||"loaded".equals(dep.status())) continue;
                        if(activePartial(dep,id,constraint,fabric)) {



                            m.unsupported.put("dependency:"+id,"Active partial dependency; unsupported features remain");
                            Logger.info("[babric] "+m.id+": admitting active partial dependency "+id+" "+dep.version);
                            continue;
                        }
                    }
                    if(!dep.applies()&&m.children.contains(dep)) continue;
                }
                return id+" "+constraint;
            }
            var nativeDep=fabric.getModContainer(id);
            if(nativeDep.isPresent()&&accepts(constraint,nativeDep.get().getMetadata().getVersion().getFriendlyString())) continue;
            return id+" "+constraint;
        }
        return null;
    }





    private static boolean activePartial(BabricMod dep,String id,Object constraint,
            net.fabricmc.loader.api.FabricLoader fabric) {
        if(!"partial".equals(dep.status())||!dep.attempted||!dep.entryOk
                ||dep.successful.isEmpty()||!dep.failures.isEmpty()||dep.loader==null||dep.jar==null)return false;
        var found=fabric.getModContainer(id).orElse(null);
        if(!(found instanceof com.legacybridge.LegacyBabricFabricContainer provider))return false;
        var container=provider.legacyContainer();
        if(container.classLoader!=dep.loader||container.jar==null||!id.equals(container.id)
                ||!id.equals(found.getMetadata().getId())
                ||!accepts(constraint,found.getMetadata().getVersion().getFriendlyString()))return false;
        try{return container.jar.getCanonicalFile().equals(dep.jar.getCanonicalFile());}
        catch(java.io.IOException failure){return false;}
    }

    public static boolean pendingDependency(BabricMod m,Map<String,BabricMod> available,java.util.Set<BabricMod> pending) {
        for(BabricMod child:m.children) if(child!=m&&pending.contains(child)) return true;
        for(String id:m.dependencies.keySet()) { BabricMod d=available.get(id); if(d!=null&&d!=m&&pending.contains(d)) return true; }
        return false;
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
                    File input = m.intermediary ? LegacyBabricIntermediary.normalize(m.jar, new File(cacheDir,"intermediary")) : m.jar;
                    remapper.preScanHierarchy(input, "");
                    File remapped = remapper.remapJar(input, cacheDir, "", m.jar);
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
        if(m.attempted) return;
        m.attempted=true; m.loader=loader;
        if(!m.applies()) { m.skipped.put("environment",m.environment); return; }
        if(loader==null) { m.fail("classloader","Legacy classloader unavailable"); return; }
        extractAssets(m.jar);
        runGroup(m,loader,"main","net.fabricmc.api.ModInitializer","onInitialize");
        boolean client=net.fabricmc.loader.api.FabricLoader.getInstance().getEnvironmentType()==net.fabricmc.api.EnvType.CLIENT;
        runGroup(m,loader,client?"client":"server",client?"net.fabricmc.api.ClientModInitializer":"net.fabricmc.api.DedicatedServerModInitializer",client?"onInitializeClient":"onInitializeServer");
        String other=client?"server":"client";
        if(m.entrypoints.containsKey(other)) m.skipped.put("entrypoint:"+other,"Other environment");
        m.entryOk=!m.successful.isEmpty()&&m.failures.isEmpty();
        if(m.successful.isEmpty()&&m.failures.isEmpty()&&m.entrypoints.isEmpty()&&m.unsupported.isEmpty()) {
            m.libraryReady=true;
            m.skipped.put("library","No entrypoints; archive available to shared loader");
        }
        if(m.successful.isEmpty()&&m.failures.isEmpty()&&!m.libraryReady) m.fail("entrypoints","No supported entrypoint executed");
        if(!m.unsupported.isEmpty()) Logger.warn("[babric] "+m.id+": unsupported features "+m.unsupported);
    }

    private static void runGroup(BabricMod m,ClassLoader loader,String key,String iface,String method) {
        for(String cn:m.entrypoints.getOrDefault(key,java.util.Collections.emptyList())) {
            try {
                var owner=BridgeRuntime.ownerOfClass(cn);
                if(owner==null||owner.classLoader!=loader||!owner.jar.getCanonicalFile().equals(m.jar.getCanonicalFile())) throw new IllegalArgumentException("Declared entrypoint not owned by the source archive: "+cn);
                Class<?> k=Class.forName(cn,true,loader);
                Class<?> api=Class.forName(iface,true,LegacyBridge.class.getClassLoader());
                if(!api.isAssignableFrom(k)) throw new IllegalArgumentException("Does not implement "+iface);
                Object inst=k.getDeclaredConstructor().newInstance();
                api.getMethod(method).invoke(inst);
                m.successful.add(cn);
                Logger.info("[babric] "+m.id+": "+method+" OK ("+cn+")");
            } catch(Throwable t) {
                Throwable cause=t instanceof java.lang.reflect.InvocationTargetException&&t.getCause()!=null?t.getCause():t;
                m.fail(key+":"+cn,String.valueOf(cause));
                Logger.error("[babric] "+m.id+": entrypoint "+cn+" failed: "+cause,cause);
            }
        }
    }

    public static String describe(BabricMod m) {
        return "babric b1.7.3 mod "+m.id+" v"+m.version+" ("+m.status()+")";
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

    private static byte[] readBounded(ZipFile zip,ZipEntry entry,int limit) throws java.io.IOException {
        if(entry.getSize()<0||entry.getSize()>limit) throw new java.io.IOException("Babric entry size limit: "+entry.getName());
        try(InputStream in=zip.getInputStream(entry)) {
            byte[] data=in.readNBytes(limit+1);
            if(data.length!=entry.getSize()||data.length>limit) throw new java.io.IOException("Babric entry length mismatch: "+entry.getName());
            return data;
        }
    }
}
