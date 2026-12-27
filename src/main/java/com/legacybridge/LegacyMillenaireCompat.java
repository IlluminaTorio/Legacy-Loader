package com.legacybridge;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.LinkOption;
import java.security.MessageDigest;
import java.util.Locale;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

final class LegacyMillenaireCompat {
    private static final String ORIGINAL_SHA256 =
            "3f28455927674251414b799ad23572c1512f24fd6bc3ac160cc51697d6e49f29";
    private static final String PATCH_SHA256 = "c8ffc318104ef8fbd778f1efc3a86070753209b9c023057377d2c750fb6ee208";
    private static final String DATA_PATH = "/Put in minecraft folder/millenaire/";
    private static final String CUSTOM_PATH = "/Put in minecraft folder/millenaire-custom/";


    private static final java.util.Set<String> CUSTOM_TEMPLATES = java.util.Set.of(
            "config-custom.txt", "cultures/hindi/custom_traded_goods.txt",
            "cultures/norman/custom_traded_goods.txt", "cultures/Read me.txt",
            "custom cultures/Read me.txt");

    private LegacyMillenaireCompat() {}





    static void configureCandidates(java.util.List<LegacyModScanner.ScanResult> candidates) {
        LegacyModScanner.ScanResult base=null, patch=null; int bases=0,patches=0;
        try {
            for(var c:candidates){
                if(!c.modClassNames.contains("mod_Millenaire"))continue;
                if(c.dataArchive!=null&&c.dataArchive.length()==2869407&&isOriginal(c.dataArchive.toPath())){base=c;bases++;}
                if(isPatch(c.jar)){patch=c;patches++;}
            }
        }catch(IOException e){Logger.warn("[millenaire] Cannot verify exact companion pair: "+e);return;}
        if(bases==1&&patches==1&&base!=patch){
            patch.dataArchive=base.dataArchive;
            candidates.remove(base);
            Logger.info("[millenaire] exact 1.4.4b patch code selected from "+patch.jar.getName()+"; original 1.4.4 runtime data only from "+patch.dataArchive.getName()+"; base nested classes not loaded");
        }
    }




    static void requirePatchData(LegacyModScanner.ScanResult candidate) throws IOException {
        if(!candidate.modClassNames.contains("mod_Millenaire")||!isPatch(candidate.jar))return;
        Path root=FabricPaths.gameDir().resolve("millenaire");
        if(!nonemptyDirectory(root.resolve("cultures"))||!nonemptyDirectory(root.resolve("languages/english/parchments"))){
            throw new IOException("Millenaire 1.4.4b is a code-only patch; install the original 1.4.4 companion data (verified Millenaire1.4.4_b173.zip alongside the patch, or its original millenaire/ folder). No mod content registered.");
        }
        Logger.info("[millenaire] verified existing runtime data for original 1.4.4b patch");
    }
    private static boolean nonemptyDirectory(Path dir)throws IOException{
        if(!Files.isDirectory(dir))return false;
        try(var list=Files.list(dir)){return list.findAny().isPresent();}
    }
    private static boolean isPatch(File file)throws IOException{return file!=null&&file.length()==1768026&&digest(file.toPath()).equals(PATCH_SHA256);}

    static void installData(File outer) throws IOException {
        if (outer == null || outer.length() != 2869407 || !isOriginal(outer.toPath())) return;
        Path root = FabricPaths.gameDir().resolve("millenaire");
        directory(root);
        int installed = 0;
        try (ZipFile zip = new ZipFile(outer)) {
            java.util.Enumeration<? extends ZipEntry> files = zip.entries();
            while (files.hasMoreElements()) {
                ZipEntry entry = files.nextElement();
                String name = entry.getName();
                int start = name.indexOf(DATA_PATH);
                boolean custom = false;
                String prefix = DATA_PATH;
                if (start < 1) {
                    start = name.indexOf(CUSTOM_PATH);
                    custom = start >= 1;
                    prefix = CUSTOM_PATH;
                }
                if (start < 1 || entry.isDirectory()) continue;
                String suffix = name.substring(start + prefix.length());
                if (suffix.indexOf('\\') >= 0 || suffix.indexOf(':') >= 0 || suffix.isEmpty()) continue;
                String lower = suffix.toLowerCase(Locale.ROOT);
                if (!lower.endsWith(".txt") && !lower.endsWith(".png")) continue;
                String[] parts = suffix.split("/", -1);
                boolean allowed = parts.length > 1 && (parts[0].equals("cultures") || parts[0].equals("languages"));
                if (parts.length == 1) {
                    allowed = suffix.equals("blocklist.txt") || suffix.equals("Colour Sheet.png")
                            || suffix.equals("config.txt") || suffix.equals("goods.txt") || suffix.equals("resources used.txt");
                }
                if (custom) allowed = CUSTOM_TEMPLATES.contains(suffix);
                if (!allowed) continue;
                Path dest = custom ? root.resolveSibling("millenaire-custom") : root;
                if (custom) directory(dest);
                for (int i=0; i<parts.length; i++) {
                    if (parts[i].isEmpty() || parts[i].equals(".") || parts[i].equals(".."))
                        throw new IOException("Invalid Millenaire entry path");
                    dest = dest.resolve(parts[i]);
                    if (i < parts.length - 1) directory(dest);
                }
                if (Files.exists(dest, LinkOption.NOFOLLOW_LINKS)) {
                    if (!Files.isRegularFile(dest, LinkOption.NOFOLLOW_LINKS)) throw new IOException("Unsafe Millenaire data path");
                    continue;
                }
                if (entry.getSize() < 0 || entry.getSize() > 262144) throw new IOException("Unsafe Millenaire data size");
                try (InputStream input = zip.getInputStream(entry)) {
                    Files.copy(input,dest);
                }
                installed++;
            }
        }
        Logger.info("[millenaire] Installed " + installed + " original data file(s); existing files preserved");
    }

    private static void directory(Path path) throws IOException {
        if (!Files.exists(path, LinkOption.NOFOLLOW_LINKS)) Files.createDirectory(path);
        if (!Files.isDirectory(path, LinkOption.NOFOLLOW_LINKS)) throw new IOException("Unsafe Millenaire directory");
    }

    private static boolean isOriginal(Path file) throws IOException { return ORIGINAL_SHA256.equals(digest(file)); }
    private static String digest(Path file) throws IOException {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            try (InputStream input = Files.newInputStream(file)) {
                byte[] buf = new byte[16384];
                for (int n; (n = input.read(buf)) != -1; ) md.update(buf,0,n);
            }
            StringBuilder output = new StringBuilder(64);
            for (byte b : md.digest()) output.append(String.format(Locale.ROOT, "%02x", b & 255));
            return output.toString();
        } catch (java.security.NoSuchAlgorithmException e) {
            throw new IOException(e);
        }
    }
}
