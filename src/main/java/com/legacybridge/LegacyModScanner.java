package com.legacybridge;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.Locale;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
















public class LegacyModScanner {
    public static class ScanResult {
        public File jar;



        public File parentJar;
        public String kind;
        public List<String> modClassNames = new ArrayList<String>();
        public boolean hasMcmodInfo;
        public String error;

        public String modId;

        public String classRoot = "";
        File preparedJar;
        public com.legacybridge.experimental.FutureLegacyNormalization.Prepared future;

        public final java.util.Set<String> futureApiOwnedClasses=new java.util.LinkedHashSet<>();
        public final java.util.Map<String,ScanResult> futureApiProviders=new java.util.LinkedHashMap<>();
        File dataArchive;

        public String toString() {
            return kind + ":" + jar.getName() + " mods=" + modClassNames;
        }
    }

    private final File modsDir;
    private final com.legacybridge.experimental.FutureLegacyNormalization.Prepared future;
    private static final int MAX_DEPTH = 5;
    private static final int MAX_CHILDREN = 128;

    private static final class Budget {
        int count;
        long remaining = 512L << 20;
    }

    public LegacyModScanner(File modsDir) {
        this(modsDir,null);
    }

    private LegacyModScanner(File modsDir,com.legacybridge.experimental.FutureLegacyNormalization.Prepared future){this.modsDir=modsDir;this.future=future;}
    public static List<ScanResult> scanFuture(com.legacybridge.experimental.FutureLegacyNormalization.Prepared prepared)throws IOException{
        if(!com.legacybridge.experimental.FutureLegacyNormalization.verifyPreparedArtifact(prepared))throw new IOException("Unverified future normalization artifact");
        var scanner=new LegacyModScanner(prepared.normalized().getParent().toFile(),prepared);var result=scanner.inspectDeep(prepared.normalized().toFile(),0,new Budget());
        for(var r:result)r.future=prepared;return result;
    }

    public List<ScanResult> scan() {
        List<ScanResult> out = new ArrayList<>();
        File[] files = modsDir.listFiles();
        if (files == null) return out;


        java.util.Arrays.sort(files, java.util.Comparator.comparing(File::getName, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(File::getName));
        for (File f : files) {
            if (!f.isFile()) continue;
            boolean loose = f.getName().toLowerCase(Locale.ROOT).endsWith(".class");
            if (!loose && !archiveName(f.getName())) continue;
            try {
                File archive = loose ? LegacyArchiveCache.wrapLooseEntrypoint(f) : f;
                if (archive == null) continue;
                archive = LegacyExactRarArchive.maybeWrap(archive);
                for (ScanResult r : inspectDeep(archive, 0, new Budget())) {
                    Logger.info("Detected legacy archive: " + f.getName()
                            + (!r.classRoot.isEmpty() ? " [root: " + r.classRoot + "]" : "")
                            + " (" + r.kind + ", " + r.modClassNames.size() + " mod classes, id=" + r.modId + ")");
                    out.add(r);
                }
            } catch (IOException | RuntimeException | LinkageError t) {
                Logger.warn("[scan] Cannot inspect " + f.getName() + ": " + t);
            }
        }
        return out;
    }

    private static boolean archiveName(String name) {
        String n = name.toLowerCase(Locale.ROOT);
        return n.endsWith(".zip") || n.endsWith(".jar");
    }

    private record Candidate(String root, String binary) {}

    private List<ScanResult> inspectDeep(File jar, int depth, Budget budget) throws IOException {
        List<ScanResult> out = new ArrayList<>();
        if(future==null&&com.legacybridge.experimental.FutureLegacyNormalization.knownFutureOriginal(jar.toPath())){
            Logger.warn("[scan] Known later-generation original belongs only in explicit future-mods/<version>/ inbox: "+jar.getName());return out;
        }
        try (ZipFile zip = LegacyArchiveLayout.open(jar)) {
            ZipEntry futureMarker=zip.getEntry(com.legacybridge.experimental.FutureLegacyNormalization.MARKER);
            if((futureMarker!=null||zip.getEntry(com.legacybridge.experimental.FutureLegacyNormalization.SNEAK_HELD)!=null)&&(future==null||depth!=0||!jar.toPath().toAbsolutePath().normalize().equals(future.normalized().toAbsolutePath().normalize()))){
                Logger.warn("[scan] Generated future normalization artifact rejected outside verified explicit inbox: "+jar.getName());return out;
            }
            if(future!=null&&(futureMarker==null||depth!=0))return out;

            if (ownCorepatch(jar,zip)) {
                Logger.warn("[scan] Ignoring optional Legacy Loader corepatch artifact in mods/: " + jar.getName()
                        + "; install only the main augmented Legacy Loader JAR.");
                return out;
            }
            if (zip.getEntry(LegacyExternalPatches.MANIFEST) != null) {
                Logger.warn("[scan] Patch archive belongs in patches/, not mods/: " + jar.getName());
                return out;
            }
            ZipEntry fabric = zip.getEntry("fabric.mod.json");
            if (fabric != null) {
                JsonObject metadata = readMetadata(zip, fabric);
                if (!hasLegacyPatchMarker(metadata)) return out;
                String id = modId(metadata);
                if (id != null && com.legacybridge.bridge.LegacyBTA73Bridge.isNative801Mod(id)) {
                    Logger.warn("[scan] Use the native BTA archive of " + id + " in place of " + jar.getName());
                    return out;
                }
            }
            if (zip.getEntry("quilt.mod.json") != null || zip.getEntry("META-INF/mods.toml") != null
                    || zip.getEntry("META-INF/neoforge.mods.toml") != null) return out;

            List<ZipEntry> nested = new ArrayList<>();
            List<ZipEntry> classes = new ArrayList<>();
            List<ZipEntry> futureGuardClasses = future == null ? new ArrayList<>() : List.of();
            List<Candidate> candidates = new ArrayList<>();
            List<Candidate> identity = new ArrayList<>();
            boolean forge = false;
            Enumeration<? extends ZipEntry> it = zip.entries();
            while (it.hasMoreElements()) {
                ZipEntry entry = it.nextElement();
                if (entry.isDirectory()) continue;
                String path = LegacyArchiveLayout.normalize(entry.getName());
                if (LegacyArchiveLayout.ignored(path)) continue;


                if (future == null && path.endsWith(".class") && !path.endsWith("module-info.class")) futureGuardClasses.add(entry);
                if (LegacyArchiveLayout.otherBuild(path)) continue;
                if (archiveName(path)) {
                    if (depth < MAX_DEPTH && !LegacyArchiveLayout.serverArchive(path)
                            && !LegacyArchiveLayout.optional(path)) nested.add(entry);
                    continue;
                }
                if (path.equals("mcmod.info") || path.endsWith("/mcmod.info")) forge = true;
                if (!path.endsWith(".class") || path.endsWith("module-info.class")) continue;
                classes.add(entry);
                String simple = path.substring(path.lastIndexOf('/') + 1);
                if (!simple.startsWith("mod_") || simple.contains("$")) continue;
                try {
                    org.objectweb.asm.ClassReader reader =
                            new org.objectweb.asm.ClassReader(LegacyArchiveLayout.readClass(zip, entry));
                    String name = reader.getClassName();
                    String root = LegacyArchiveLayout.root(path, name);
                    if (root == null || LegacyArchiveLayout.optional(root)) continue;
                    Candidate c = new Candidate(root, name.replace('/', '.'));
                    identity.add(c);
                    if (LegacyArchiveLayout.constructible(reader)) candidates.add(c);
                } catch (RuntimeException | IOException ex) {
                    Logger.warn("[scan] Invalid entry " + jar.getName() + "!/" + path + ": " + ex);
                }
            }
            boolean direct = !candidates.isEmpty();
            if (!classes.isEmpty()) {
                ScanResult r = new ScanResult();
                r.jar = jar;
                r.hasMcmodInfo = forge;
                if (direct) {
                    int best = -1;
                    for (Candidate c : candidates) {
                        int score = scoreRoot(c.root);
                        if (score > best) { r.classRoot = c.root; best = score; }
                    }
                    for (Candidate c : candidates) {
                        if (c.root.equals(r.classRoot) && !r.modClassNames.contains(c.binary)) {
                            r.modClassNames.add(c.binary);
                        }
                    }
                    r.kind = forge ? "forge" : "modloader";
                } else {
                    r.kind = "jarmod";
                    r.classRoot = libraryRoot(zip, classes);
                }


                if (future == null) for (ZipEntry classEntry : futureGuardClasses) {
                    String path = LegacyArchiveLayout.normalize(classEntry.getName());
                    boolean generated;
                    try {
                        generated = LegacyArchiveLayout.referencesGeneratedFutureAdapter(zip, classEntry);
                        if (generated) {


                            String binary = new org.objectweb.asm.ClassReader(LegacyArchiveLayout.readClass(zip, classEntry)).getClassName();
                            String actualRoot = LegacyArchiveLayout.root(path, binary);
                            generated = r.classRoot.equals(actualRoot)
                                    || !r.classRoot.isEmpty() && "".equals(actualRoot)
                                    && !LegacyArchiveLayout.otherBuild(path)
                                    && !path.substring(path.lastIndexOf('/') + 1).startsWith("mod_")
                                    && zip.getEntry(r.classRoot + path) == null;
                        }
                    } catch (IOException | RuntimeException bad) { continue; }
                    if (generated) {
                        Logger.warn("[scan] Reserved future generated adapter link rejected outside verified explicit inbox: "
                                + jar.getName() + "!/" + path);
                        return out;
                    }
                }


                List<String> names = direct ? identity.stream().filter(c -> c.root.equals(r.classRoot))
                        .map(Candidate::binary).toList() : r.modClassNames;
                r.modId = deriveModId(jar.getName(), names);
                if(names.isEmpty()&&future==null)r.modId=LegacyArchiveIdentity.classOnly(jar,zip,r.classRoot,r.modId);
                if(direct&&LegacyDirtArmorCompat.verified(zip)&&r.modClassNames.contains("mod_Armor")){r.modClassNames.replaceAll(c->c.equals("mod_Armor")?"mod_DirtArmor":c);r.modId="dirtarmor";}
                if(direct&&LegacyMoonArmorCompat.verified(zip,r.classRoot)&&r.modClassNames.contains("mod_MoonArmor")){r.modClassNames.removeIf(n->!n.equals("mod_MoonArmor"));r.modId="moonarmor";}
                out.add(r);
            }





            for (ZipEntry entry : nested) {
                String path = LegacyArchiveLayout.normalize(entry.getName());
                String base = path.substring(path.lastIndexOf('/') + 1).toLowerCase(Locale.ROOT);
                if (direct && !bundledDependency(path, base)) continue;
                if (++budget.count > MAX_CHILDREN) {
                    Logger.warn("[scan] Too many nested archives in " + jar.getName());
                    break;
                }
                if (entry.getSize() <= 0 || entry.getSize() > budget.remaining || entry.getSize() > (256L << 20)) {
                    Logger.warn("[scan] Skipping empty or oversized nested archive " + path);
                    continue;
                }
                budget.remaining -= entry.getSize();
                try {
                    File child = LegacyArchiveCache.extractNested(jar, zip, entry);
                    List<ScanResult> found = inspectDeep(child, depth + 1, budget);
                    for (ScanResult result : found) {
                        if (!base.startsWith("modloader") && (result.parentJar == null || fabric != null)) {
                            result.parentJar = jar;
                        }
                        if (result.modClassNames.contains("mod_Millenaire") && result.dataArchive == null) {
                            result.dataArchive = jar;
                        }
                    }
                    out.addAll(found);
                    if (!found.isEmpty()) Logger.info("Extracted nested mod jar: " + path + " from " + jar.getName());
                } catch (IOException | RuntimeException | LinkageError ex) {
                    Logger.warn("[scan] Cannot read nested archive " + path + " from " + jar.getName() + ": " + ex);
                }
            }
        }
        return out;
    }





    private static boolean ownCorepatch(File jar,ZipFile zip) throws IOException {
        final String oldHash="96fdfe98256f12ee33d1831b3f0932bd65e5183c0546650088aadc0365ec70d8";
        if(jar.length()==594769L&&oldHash.equals(LegacyArchiveCache.fingerprint(jar.toPath())))return true;
        var entry=zip.getEntry("META-INF/legacybridge-corepatch-only.txt");
        if(entry==null||entry.getSize()!=26||zip.getEntry("fabric.mod.json")!=null
                ||zip.getEntry("com/mojang/nbt/tags/CompoundTag.class")==null
                ||zip.getEntry("net/minecraft/client/entity/player/PlayerLocal.class")==null)return false;
        try(var in=zip.getInputStream(entry)){
            return java.util.Arrays.equals(in.readNBytes(27),"legacybridge-corepatch-v1\n".getBytes(java.nio.charset.StandardCharsets.US_ASCII));
        }
    }

    private static boolean bundledDependency(String path, String base) {
        String n = "/" + path.toLowerCase(Locale.ROOT);
        return base.startsWith("shockahpi") || base.startsWith("guiapi") || base.startsWith("modoptionsapi")
                || base.startsWith("playerapi") || base.startsWith("scottools") || base.startsWith("inventorywatch")
                || n.contains("/libs/") || n.contains("/dependencies/") || n.contains("/place in mods/")
                || n.contains("/put in mods folder/") || n.contains("/mods/");
    }

    private static int scoreRoot(String root) {
        String n = root.toLowerCase(Locale.ROOT);
        if (n.isEmpty()) return 100;
        if (n.startsWith("client")) return 90;
        if (n.contains("single player") && !n.contains("multi player")) return 85;
        if (n.startsWith("single/") || n.contains("/client/")) return 80;
        if (n.startsWith("jar")) return 70;
        if (n.startsWith("mods")) return 60;
        if (n.contains("common")) return 50;
        return 1;
    }



    private static String libraryRoot(ZipFile zip, List<ZipEntry> classes) {
        java.util.Map<String, Integer> counts = new java.util.LinkedHashMap<>();
        int count = 0;
        for (ZipEntry entry : classes) {
            String path = LegacyArchiveLayout.normalize(entry.getName());
            if (!path.contains("/")) return "";
            if (count >= 32) continue;
            try {
                String name = new org.objectweb.asm.ClassReader(LegacyArchiveLayout.readClass(zip, entry)).getClassName();
                String prefix = LegacyArchiveLayout.root(path, name);
                if (prefix != null) { counts.merge(prefix, 1, Integer::sum); count++; }
            } catch (IOException | RuntimeException ignored) {}
        }
        for (var pair : counts.entrySet()) if (pair.getValue() * 2 > count) return pair.getKey();
        return "";
    }







    static String deriveModId(String jarName, List<String> modClassNames) {
        for (String cn : modClassNames) {
            String simple = cn.substring(cn.lastIndexOf('.') + 1);
            if (simple.startsWith("mod_") && simple.length() > 4) {
                String id = simple.substring(4);
                id = cleanId(id);
                if (id.length() >= 2 && !id.equals("minecraft")) return id;
            }
        }
        String s = LegacyModManager.sanitize(jarName);

        s = s.replaceAll("(_v?\\d+.*)$", "").replaceAll("_+$", "");
        return s.length() >= 2 ? s : "legacymod";
    }

    private static String cleanId(String s) {
        StringBuilder b = new StringBuilder();
        for (char c : s.toCharArray()) {
            if ((c >= 'a' && c <= 'z') || (c >= '0' && c <= '9') || c == '_') b.append(c);
            else if (c >= 'A' && c <= 'Z') b.append(Character.toLowerCase(c));
        }
        return b.toString();
    }

    private static JsonObject readMetadata(ZipFile zip, ZipEntry entry) throws IOException {
        final int max = 1024 * 1024;
        if (entry.getSize() > max) return null;
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (InputStream in = zip.getInputStream(entry)) {
            byte[] chunk = new byte[8192];
            for (int n; (n = in.read(chunk)) != -1;) {
                if (bytes.size() + n > max) return null;
                bytes.write(chunk, 0, n);
            }
        }
        try {
            JsonElement value = JsonParser.parseString(new String(bytes.toByteArray(), StandardCharsets.UTF_8));
            return value.isJsonObject() ? value.getAsJsonObject() : null;
        } catch (JsonParseException ignored) {
            return null;
        }
    }

    private static boolean hasLegacyPatchMarker(JsonObject metadata) {
        if (metadata == null) return false;
        JsonElement custom = metadata.get("custom");
        if (custom == null || !custom.isJsonObject()) return false;
        JsonElement bridge = custom.getAsJsonObject().get("legacybridge");
        if (bridge == null || !bridge.isJsonObject()) return false;
        JsonElement patched = bridge.getAsJsonObject().get("patched");
        return patched != null && patched.isJsonPrimitive() && patched.getAsJsonPrimitive().isBoolean() && patched.getAsBoolean();
    }

    private static String modId(JsonObject metadata) {
        JsonElement id = metadata.get("id");
        return id != null && id.isJsonPrimitive() && id.getAsJsonPrimitive().isString() ? id.getAsString() : null;
    }
}
