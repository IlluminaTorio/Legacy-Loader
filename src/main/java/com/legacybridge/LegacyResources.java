package com.legacybridge;

import java.io.File;
import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.JarURLConnection;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.zip.ZipException;
import java.util.zip.ZipFile;




final class LegacyResources {
    private final String root;
    private final String prefix;
    private final Map<String,String> names = new HashMap<>();
    private final Map<String,String> insensitive = new HashMap<>();


    private final Map<String,List<String>> pngByBasename = new HashMap<>();

    LegacyResources(File file, String root) throws IOException {
        this.root = root;
        prefix = "jar:" + file.toURI().toASCIIString().replace("!", "%21") + "!/";
    }

    void add(String rawName) {
        String path = LegacyArchiveLayout.normalize(rawName);
        if (LegacyArchiveLayout.ignored(path)) return;
        if (names.putIfAbsent(path, rawName) == null) {
            int slash = path.lastIndexOf('/');
            if (slash >= 0 && path.toLowerCase(Locale.ROOT).endsWith(".png")) {
                pngByBasename.computeIfAbsent(path.substring(slash + 1), key -> new ArrayList<>()).add(path);
            }
        }
        insensitive.merge(path.toLowerCase(Locale.ROOT), rawName, (a, b) -> a.equals(b) ? a : "");
    }

    static String normalize(String request) {
        if (request == null || request.isEmpty()) return null;
        String path = LegacyArchiveLayout.normalize(request);
        if (path.startsWith("/")) path = path.substring(1);
        return LegacyArchiveLayout.ignored(path) ? null : path;
    }

    URL lookup(String path) {
        if (path == null) return null;



        String rooted = root.isEmpty() ? path : root + path;
        String raw = names.get(rooted);
        if (raw == null) raw = names.get(path);
        if (raw == null && !path.endsWith(".class")) {
            raw = insensitive.get(rooted.toLowerCase(Locale.ROOT));
            if (raw == null) raw = insensitive.get(path.toLowerCase(Locale.ROOT));
        }





        if(raw==null&&path.toLowerCase(Locale.ROOT).endsWith(".png")){
            raw=uniqueDescendant(rooted);
            if(raw==null&&!rooted.equals(path))raw=uniqueDescendant(path);
        }
        if (raw == null || raw.isEmpty()) return null;
        try {


            String entry = new URI(null, null, "/" + raw, null).toASCIIString().substring(1);
            return new URL(prefix + entry.replace("!", "%21"));
        } catch (IOException | URISyntaxException badName) {
            Logger.debug("Invalid legacy resource " + path + ": " + badName);
            return null;
        }
    }

    private String uniqueDescendant(String wanted){
        int slash=wanted.lastIndexOf('/');
        if(slash<1)return null;
        List<String> candidates = pngByBasename.get(wanted.substring(slash + 1));
        if (candidates == null) return null;
        String parent = wanted.substring(0, slash + 1);
        String result = null;
        for (String key : candidates) {
            if (key.startsWith(parent) && !key.equals(wanted)) {
                String raw = names.get(key);
                if (result != null && !result.equals(raw)) return "";
                result = raw;
            }
        }
        return result;
    }

    static InputStream open(URL url) throws IOException {
        if (url == null) return null;
        var connection = url.openConnection();
        connection.setUseCaches(false);
        try {
            return connection.getInputStream();
        } catch (ZipException failure) {


            if (!(connection instanceof JarURLConnection jar)
                    || !"file".equals(jar.getJarFileURL().getProtocol())
                    || jar.getEntryName() == null || failure.getMessage() == null
                    || !failure.getMessage().contains("entry name")) throw failure;
            try {
                return openLegacyEntry(new File(jar.getJarFileURL().toURI()), jar.getEntryName());
            } catch (IOException | URISyntaxException | IllegalArgumentException fallback) {
                failure.addSuppressed(fallback);
                throw failure;
            }
        }
    }

    private static InputStream openLegacyEntry(File archive, String name) throws IOException {
        ZipFile zip = LegacyArchiveLayout.open(archive);
        try {
            var entry = zip.getEntry(name);
            if (entry == null || entry.isDirectory()) throw new IOException("Missing legacy resource " + name);
            return new FilterInputStream(zip.getInputStream(entry)) {
                @Override public void close() throws IOException {
                    try (ZipFile owner = zip) {
                        super.close();
                    }
                }
            };
        } catch (IOException | RuntimeException failure) {
            try { zip.close(); } catch (IOException close) { failure.addSuppressed(close); }
            throw failure;
        }
    }
}
