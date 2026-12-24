package com.legacybridge;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

   
                                                                     
                                                                          
                                                                         
   
public class LegacyClassLoader extends URLClassLoader {

                                                                             
                                                                              
                                                                           
                                                                                
    private static volatile LegacyClassLoader shared;

                                                                      
    static void noteShared(LegacyClassLoader cl) { shared = cl; }

                                                                          
    public static LegacyClassLoader sharedOrNull() { return shared; }

                                                                               
    private static final String[] SHADOWED = {
            "com.legacybridge.",
            "net.minecraft.core.",
            "net.minecraft.src.",
            "net.minecraft.client.",
            "forge.",
    };

       
                                                                             
                                                                         
                                                                            
                                                                         
                                                                        
                                                                
       
    private static final java.util.Map<String, String> DEFAULT_PKG_ALIASES =
                    java.util.Collections.singletonMap("IItemTexture", "net.minecraft.src.IItemTexture");

    private final Set<String> jarClasses = new HashSet<String>();
                                                                     
                                                                     
                                                                                                   
    private final Map<String, String[]> classEntries = new LinkedHashMap<String, String[]>();
    private final Map<String, LegacyResources> resources = new LinkedHashMap<>();
    private final Map<String, LegacyModContainer> owners = new java.util.concurrent.ConcurrentHashMap<>();
    private final Map<String,java.security.CodeSource> sources = new HashMap<>();
    private volatile boolean closed;

    void bind(LegacyModContainer c) {
        if (c.loadedJar != null) owners.putIfAbsent(c.loadedJar.getAbsolutePath(), c);
    }

    LegacyModContainer ownerOf(String name) {
        String jar = jarOfClass(name);
        return jar == null ? null : owners.get(jar);
    }

    LegacyModContainer soleOwner() {
        return owners.size() == 1 ? owners.values().iterator().next() : null;
    }

    public LegacyClassLoader(File jar, ClassLoader parent) throws IOException {
        this(new File[]{jar}, parent);
    }

       
                                                                                
                                                                              
                                                                                
                                                                      
       
    public LegacyClassLoader(File[] jars, ClassLoader parent) throws IOException {
        this(jars, null, parent);
    }

    public LegacyClassLoader(File[] jars, String[] roots, ClassLoader parent) throws IOException {
        super(toUrls(jars), parent);
        for (int i = 0; i < jars.length; i++) {
            String root = roots != null && i < roots.length && roots[i] != null ? roots[i] : "";
            indexJar(jars[i], root);
        }
        INSTANCES.add(this);
    }

    @Override public void close() throws IOException {
        closed = true;
        INSTANCES.remove(this);
        if (shared == this) shared = null;
        owners.clear();
        super.close();
    }

                                                                           
                                                                        
                                                                             
                                                                          
                                                                         
    private static final java.util.Set<LegacyClassLoader> INSTANCES =
                    java.util.Collections.synchronizedSet(
                                    new java.util.HashSet<LegacyClassLoader>());

                                                                            
    public static java.util.List<Class<?>> allLoadedClasses() {
        java.util.List<Class<?>> out = new java.util.ArrayList<Class<?>>();
        synchronized (INSTANCES) {
            for (LegacyClassLoader l : INSTANCES) {
                synchronized (l.definedClasses) {
                    out.addAll(l.definedClasses.values());
                }
            }
        }
        return out;
    }

    private static URL[] toUrls(File[] jars) throws IOException {
        try {
            URL[] urls = new URL[jars.length];
            for (int i = 0; i < jars.length; i++) urls[i] = jars[i].toURI().toURL();
            return urls;
        } catch (java.net.MalformedURLException e) {
            throw new IOException(e);
        }
    }

    private void indexJar(File jar, String root) throws IOException {
        LegacyResources index = new LegacyResources(jar, root);
        resources.put(jar.getAbsolutePath(), index);
        sources.put(jar.getAbsolutePath(), new java.security.CodeSource(jar.toURI().toURL(),
                (java.security.cert.Certificate[]) null));
        ZipFile zf = LegacyArchiveLayout.open(jar);
        try {
            Enumeration<? extends ZipEntry> en = zf.entries();
            while (en.hasMoreElements()) {
                ZipEntry e = en.nextElement();
                if (e.isDirectory()) continue;
                String n = LegacyArchiveLayout.normalize(e.getName());
                if (LegacyArchiveLayout.ignored(n)) continue;
                index.add(e.getName());
                if (!n.endsWith(".class")) continue;
                String entryPath = e.getName();
                String clsPath = n.substring(0, n.length() - 6);
                                                                               
                if (root.length() > 0 && clsPath.startsWith(root)) {
                    clsPath = clsPath.substring(root.length());
                }
                                                                                   
                                                                                 
                                                                                
                                                                                    
                                                                                 
                                                                                 
                                                                                   
                String cls = clsPath.replace('/', '.');
                jarClasses.add(cls);
                if (!classEntries.containsKey(cls)) {
                    classEntries.put(cls, new String[]{jar.getAbsolutePath(), entryPath});
                }
            }
        } finally {
            zf.close();
        }
    }

                                                                            
                                                                              
                                                                            
                                                                         
                                                                              
    public String jarOfClass(String name) {
        String[] e = classEntries.get(name);
        return e == null ? null : e[0];
    }

    @Override
    protected Class<?> findClass(String name) throws ClassNotFoundException {
        String[] entry = classEntries.get(name);
        if (entry != null) {
            synchronized (definedClasses) {
                Class<?> cached = definedClasses.get(name);
                if (cached != null) return cached;
            }
            if (closed) throw new ClassNotFoundException(name + " (legacy loader closed)");
            try (ZipFile zf = LegacyArchiveLayout.open(new File(entry[0]))) {
                ZipEntry ze = zf.getEntry(entry[1]);
                if (ze == null) throw new ClassNotFoundException(name);
                byte[] bytes = com.legacybridge.bridge.TrainDedicatedCompat.classBytes(
                        name, LegacyArchiveLayout.readClass(zf, ze));
                int dot = name.lastIndexOf('.');
                if (dot > 0) {
                    String pkg = name.substring(0, dot);
                    if (getDefinedPackage(pkg) == null) {
                        try { definePackage(pkg, null, null, null, null, null, null, null); }
                        catch (IllegalArgumentException alreadyDefined) {
                            if (getDefinedPackage(pkg) == null) throw alreadyDefined;
                        }
                    }
                }
                Class<?> c = defineClass(name, bytes, 0, bytes.length, sources.get(entry[0]));
                synchronized (definedClasses) { definedClasses.put(name, c); }
                return c;
            } catch (IOException e) {
                throw new ClassNotFoundException(name + " in " + entry[0] + "!/" + entry[1], e);
            }
        }
        return super.findClass(name);
    }

                                                                              
                                                                             
    public Class<?> defineProbeClass(String name, byte[] bytes) {
        Class<?> existing;
        synchronized (definedClasses) {
            existing = definedClasses.get(name);
        }
        if (existing != null) return existing;
        Class<?> c = defineClass(name, bytes, 0, bytes.length);
        synchronized (definedClasses) {
            definedClasses.put(name, c);
        }
        return c;
    }

    private final Map<String, Class<?>> definedClasses = new LinkedHashMap<String, Class<?>>();

    private static boolean isShadowed(String name) {
        for (String p : SHADOWED) {
            if (name.equals(p) || name.startsWith(p) || name.startsWith(p + "$")) return true;
        }
        return false;
    }

    @Override
    protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
        synchronized (getClassLoadingLock(name)) {
            Class<?> c = findLoadedClass(name);
            if (c == null) {
                                                                            
                                                                            
                                                                             
                                                                           
                                                                             
                                                                           
                                                                              
                if (isShadowed(name)) {
                    try {
                        c = getParent().loadClass(name);
                    } catch (ClassNotFoundException ignored) {
                    }
                }
                if (c == null && jarClasses.contains(name)) c = findClass(name);
                if (c == null) {
                    try {
                        c = getParent().loadClass(name);
                    } catch (ClassNotFoundException ignored) {
                    }
                }
                if (c == null) {
                                                                             
                                                                               
                                                             
                    String alias = DEFAULT_PKG_ALIASES.get(name);
                    if (alias != null) {
                        c = loadClass(alias, resolve);
                        if (c != null) {
                            synchronized (definedClasses) {
                                definedClasses.put(name, c);
                            }
                        }
                    }
                }
                if (c == null) {
                    c = findClass(name);                   
                }
            }
            if (resolve) {
                resolveClass(c);
            }
            return c;
        }
    }

                                                                            
    URL resourceFrom(File source, String name) {
        if (closed || source == null) return null;
        LegacyResources index = resources.get(source.getAbsolutePath());
        return index == null ? null : index.lookup(LegacyResources.normalize(name));
    }

    private LegacyResources preferredResources() {
        if (resources.size() <= 1) return null;
        LegacyModContainer caller = BridgeRuntime.owner(this);
        if (caller == null || caller.classLoader != this || caller.loadedJar == null) return null;
        return resources.get(caller.loadedJar.getAbsolutePath());
    }

    @Override public URL findResource(String name) {
        String path = LegacyResources.normalize(name);
        if (path == null || closed) return null;
        LegacyResources preferred = preferredResources();
        if (preferred != null) {
            URL url = preferred.lookup(path);
            if (url != null) return url;
        }
        for (LegacyResources index : resources.values()) {
            if (index == preferred) continue;
            URL url = index.lookup(path);
            if (url != null) return url;
        }
        return null;
    }

    @Override public Enumeration<URL> findResources(String name) {
        String path = LegacyResources.normalize(name);
        if (path == null || closed) return java.util.Collections.emptyEnumeration();
        var urls = new ArrayList<URL>();
        for (LegacyResources index : resources.values()) {
            URL url = index.lookup(path);
            if (url != null) urls.add(url);
        }
        return java.util.Collections.enumeration(urls);
    }

    @Override public URL getResource(String name) {
        String path = LegacyResources.normalize(name);
        if (path == null || closed) return null;
        URL result = findResource(path);
        return result != null ? result : getParent().getResource(path);
    }

    @Override public InputStream getResourceAsStream(String name) {
        try {
            return LegacyResources.open(getResource(name));
        } catch (IOException e) {
            return null;
        }
    }
}
