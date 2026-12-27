package com.legacybridge;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import net.fabricmc.loader.api.ModContainer;
import net.fabricmc.loader.api.Version;
import net.fabricmc.loader.api.metadata.ContactInformation;
import net.fabricmc.loader.api.metadata.CustomValue;
import net.fabricmc.loader.api.metadata.ModEnvironment;
import net.fabricmc.loader.api.metadata.ModMetadata;
import net.fabricmc.loader.api.metadata.Person;










public final class LegacyModMenuBridge {

    private LegacyModMenuBridge() {
    }

    public static void apply() {
        try {
            int injected = injectIntoLoader();
            if (injected > 0) {
                Logger.info("[modmenu] " + injected + " legacy mod container(s) injected into FabricLoader");
            }
            int patched = patchModMenuIfLate();
            if (patched > 0) {
                Logger.info("[modmenu] " + patched + " entry(ies) patched directly into ModMenu (late path)");
            }
        } catch (Throwable t) {
            Logger.error("[modmenu] integration failed", t);
        }
    }



    private static int injectIntoLoader() throws Exception {
        Class<?> impl = Class.forName("net.fabricmc.loader.impl.FabricLoaderImpl");
        Object instance = impl.getField("INSTANCE").get(null);
        Map<String, ModContainer> modMap = getField(instance, "modMap");
        List<ModContainer> mods = getField(instance, "mods");
        if (modMap == null || mods == null) {
            Logger.warn("[modmenu] FabricLoaderImpl.modMap/mods not found");
            return 0;
        }
        int n = 0;
        for (LegacyModContainer c : LegacyBridge.get().getModManager().getLoaded()) {
            if (!c.active()) continue;
            if (modMap.containsKey(c.id)) continue;
            LegacyModContainerImpl container = new LegacyModContainerImpl(c);
            modMap.put(c.id, container);
            mods.add(container);
            n++;
        }
        return n;
    }

    static void stageBabric(LegacyBabricFabricContainer provider) throws Exception {
        Class<?> impl=Class.forName("net.fabricmc.loader.impl.FabricLoaderImpl");
        Object instance=impl.getField("INSTANCE").get(null);
        Map<String,ModContainer> modMap=getField(instance,"modMap");
        List<ModContainer> mods=getField(instance,"mods");
        if(modMap==null||mods==null) throw new IllegalStateException("Fabric metadata table unavailable");
        String id=provider.getMetadata().getId();
        if(modMap.containsKey(id)) throw new IllegalStateException("Fabric mod ID already present: "+id);
        modMap.put(id,provider);
        try {mods.add(provider);}
        catch(RuntimeException failure) {modMap.remove(id,provider);throw failure;}
    }

    static void removeBabric(LegacyBabricFabricContainer provider) {
        try {
            Class<?> impl=Class.forName("net.fabricmc.loader.impl.FabricLoaderImpl");
            Object instance=impl.getField("INSTANCE").get(null);
            Map<String,ModContainer> modMap=getField(instance,"modMap");
            List<ModContainer> mods=getField(instance,"mods");
            if(modMap!=null) modMap.remove(provider.getMetadata().getId(),provider);
            if(mods!=null) mods.remove(provider);
        } catch(Throwable failure) {Logger.warn("Cannot remove Babric metadata: "+failure);}
        finally {provider.close();}
    }

    @SuppressWarnings("unchecked")
    private static <T> T getField(Object owner, String name) throws Exception {
        for (Class<?> c = owner.getClass(); c != null; c = c.getSuperclass()) {
            try {
                Field f = c.getDeclaredField(name);
                f.setAccessible(true);
                return (T) f.get(owner);
            } catch (NoSuchFieldException ignored) {
            }
        }
        return null;
    }


    private static int patchModMenuIfLate() throws Exception {
        Class<?> modMenu;
        try {
            modMenu = Class.forName("net.danygames2014.modmenu.ModMenu");
        } catch (Throwable t) {
            return 0;
        }
        Map<String, Object> modsMap = getField(modMenu, "MODS");
        if (modsMap == null) return 0;
        int n = 0;
        for (LegacyModContainer c : LegacyBridge.get().getModManager().getLoaded()) {
            if (!c.active() || modsMap.containsKey(c.id)) continue;
            try {
                Class<?> mod = Class.forName("net.danygames2014.modmenu.util.mod.Mod");
                Object proxy = java.lang.reflect.Proxy.newProxyInstance(
                        mod.getClassLoader(), new Class<?>[]{mod}, new ModEntryHandler(c));
                modsMap.put(c.id, proxy);
                n++;
            } catch (Throwable t) {
                Logger.warn("[modmenu] direct patch failed for " + c.id + ": " + t);
            }
        }
        return n;
    }


    private static class ModEntryHandler implements java.lang.reflect.InvocationHandler {
        private final LegacyModContainer c;

        ModEntryHandler(LegacyModContainer c) {
            this.c = c;
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            String name = method.getName();
            switch (name) {
                case "getId": return c.id;
                case "getName": return LegacyModPresentation.name(c);
                case "getVersion": return versionLabel(c);
                case "getDescription":
                    return "Beta 1.7.3 legacy mod loaded by LegacyBridge (" + c.kind + ")";
                case "getAuthors": return Collections.emptyList();
                case "getContributors": return Collections.emptyMap();
                case "getBadges": return Collections.emptySet();
                case "isHidden": return false;
                case "getParent": return null;
                case "toString": return c.id;
                default: return null;
            }
        }
    }




    public static class LegacyModContainerImpl implements ModContainer {
        public final LegacyMetadata metadata;
        private final LegacyModContainer c;

        public LegacyModContainerImpl(LegacyModContainer c) {
            this.c = c;
            this.metadata = new LegacyMetadata(c);
        }

        @Override
        public ModMetadata getMetadata() {
            return metadata;
        }

        @Override
        public List<Path> getRootPaths() {
            if (c.jar != null) {
                try { return Collections.singletonList(c.jar.toPath()); } catch (Throwable ignored) { }
            }
            return Collections.emptyList();
        }

        @Override
        public Path getRoot() {
            return c.jar != null ? c.jar.toPath() : null;
        }

        @Override
        public Path getRootPath() {
            return c.jar != null ? c.jar.toPath() : null;
        }

        @Override
        public Optional<Path> findPath(String file) {


            if (file == null) return Optional.empty();
            if(file.equals(LegacyModPresentation.ICON)){Path icon=LegacyModPresentation.icon(c);return icon!=null&&java.nio.file.Files.isRegularFile(icon)?Optional.of(icon):Optional.empty();}


            java.util.List<java.io.File> candidates = new java.util.ArrayList<java.io.File>(2);
            if (c.jar != null) candidates.add(c.jar);
            if (c.parentJar != null && !c.parentJar.equals(c.jar)) candidates.add(c.parentJar);
            for (java.io.File j : candidates) {
                java.util.zip.ZipFile zf = null;
                try {
                    zf = new java.util.zip.ZipFile(j);
                    java.util.zip.ZipEntry e = zf.getEntry(file);
                    if (e != null) return Optional.of(j.toPath());
                } catch (Throwable t) {
                    return Optional.empty();
                } finally {
                    try { if (zf != null) zf.close(); } catch (Throwable ignored) { }
                }
            }
            return Optional.empty();
        }

        @Override
        public Path getPath(String file) {
            if(LegacyModPresentation.ICON.equals(file))return findPath(file).orElseGet(()->FabricPaths.gameDir().resolve("config/legacybridge/modmenu-icons/missing.png"));
            return findPath(file).orElseGet(()->FabricPaths.gameDir().resolve("config/legacybridge/modmenu-icons/missing.png"));
        }

        @Override
        public net.fabricmc.loader.api.metadata.ModOrigin getOrigin() {
            return new LegacyOrigin();
        }

        @Override
        public Optional<ModContainer> getContainingMod() {
            return Optional.empty();
        }

        @Override
        public Collection<ModContainer> getContainedMods() {
            return Collections.emptyList();
        }
    }


    public static class LegacyOrigin implements net.fabricmc.loader.api.metadata.ModOrigin {
        @Override
        public Kind getKind() {
            return Kind.UNKNOWN;
        }

        @Override
        public List<Path> getPaths() {
            return Collections.emptyList();
        }

        @Override
        public String getParentModId() {
            return "";
        }

        @Override
        public String getParentSubLocation() {
            return "";
        }
    }


    public static class LegacyMetadata implements ModMetadata {
        public final LegacyModContainer c;

        public LegacyMetadata(LegacyModContainer c) {
            this.c = c;
        }

        @Override
        public String getType() {
            return "legacy";
        }

        @Override
        public String getId() {
            return c.id;
        }

        @Override
        public Collection<String> getProvides() {
            return Collections.emptyList();
        }

        @Override
        public Version getVersion() {
            return new SimpleVersion(versionLabel(c));
        }

        @Override
        public ModEnvironment getEnvironment() {
            return ModEnvironment.UNIVERSAL;
        }

        @Override
        public Collection<net.fabricmc.loader.api.metadata.ModDependency> getDependencies() {
            return Collections.emptyList();
        }

        @Override
        public Collection<net.fabricmc.loader.api.metadata.ModDependency> getDepends() {
            return Collections.emptyList();
        }

        @Override
        public Collection<net.fabricmc.loader.api.metadata.ModDependency> getRecommends() {
            return Collections.emptyList();
        }

        @Override
        public Collection<net.fabricmc.loader.api.metadata.ModDependency> getSuggests() {
            return Collections.emptyList();
        }

        @Override
        public Collection<net.fabricmc.loader.api.metadata.ModDependency> getConflicts() {
            return Collections.emptyList();
        }

        @Override
        public Collection<net.fabricmc.loader.api.metadata.ModDependency> getBreaks() {
            return Collections.emptyList();
        }

        @Override
        public String getName() {
            return LegacyModPresentation.name(c);
        }

        @Override
        public String getDescription() {

            if (c.description != null && c.description.length() > 0) return c.description;
            return "Beta 1.7.3 legacy mod loaded by LegacyBridge (" + c.kind + ")";
        }

        @Override
        public Collection<Person> getAuthors() {
            if (c.authors != null && c.authors.length() > 0) {
                final String a = c.authors;
                return Collections.singletonList(new Person() {
                    @Override public String getName() { return a; }
                    @Override public ContactInformation getContact() { return ContactInformation.EMPTY; }
                });
            }
            return Collections.emptyList();
        }

        @Override
        public Collection<Person> getContributors() {
            return Collections.emptyList();
        }

        @Override
        public ContactInformation getContact() {
            return ContactInformation.EMPTY;
        }

        @Override
        public Collection<String> getLicense() {
            return Collections.emptyList();
        }

        @Override
        public Optional<String> getIconPath(int size) {
            return LegacyModPresentation.icon(c)==null?Optional.empty():Optional.of(LegacyModPresentation.ICON);
        }

        @Override
        public boolean containsCustomValue(String key) {
            return false;
        }

        @Override
        public CustomValue getCustomValue(String key) {
            return null;
        }

        @Override
        public Map<String, CustomValue> getCustomValues() {
            return Collections.emptyMap();
        }

        @Override
        public boolean containsCustomElement(String key) {
            return false;
        }
    }

    private static String versionLabel(LegacyModContainer c) {
        if (c.patchVersion != null && !c.patchVersion.isBlank() && !"?".equals(c.patchVersion)) return c.patchVersion;
        String version = c.version;
        if (version != null && !version.isBlank() && !"?".equals(version)) return version;
        String file = c.jarName == null ? "" : c.jarName;

        var explicit = java.util.regex.Pattern.compile("(?i)(?:^|[^a-z0-9])v(\\d+(?:\\.\\d+)*(?:[a-z])?)").matcher(file);
        if (explicit.find()) return explicit.group(1);
        var numeric = java.util.regex.Pattern.compile("(?<!\\d)(\\d+(?:\\.\\d+)+(?:[a-z])?)").matcher(file);
        while (numeric.find()) {
            String candidate = numeric.group(1);
            if (!"1.7.3".equals(candidate) && !"1.7.2".equals(candidate)) return candidate;
        }

        return "unknown";
    }

    static class SimpleVersion implements Version {
        private final String s;

        SimpleVersion(String s) {
            this.s = s;
        }

        @Override
        public String getFriendlyString() {
            return s;
        }

        @Override
        public String toString() {
            return getFriendlyString();
        }

        @Override
        public int compareTo(Version o) {
            return getFriendlyString().compareTo(o.getFriendlyString());
        }
    }
}
