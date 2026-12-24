package com.legacybridge;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

                                                                           
                                                                         
                                
final class LegacyResources {
    private final String root;
    private final String prefix;
    private final Map<String,String> names = new HashMap<>();
    private final Map<String,String> insensitive = new HashMap<>();

    LegacyResources(File file, String root) throws IOException {
        this.root = root;
        prefix = "jar:" + file.toURI().toASCIIString().replace("!", "%21") + "!/";
    }

    void add(String rawName) {
        String path = LegacyArchiveLayout.normalize(rawName);
        if (LegacyArchiveLayout.ignored(path)) return;
        names.putIfAbsent(path, rawName);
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
        String parent=wanted.substring(0,slash+1),suffix=wanted.substring(slash);
        String result=null;
        for(var e:names.entrySet()){
            String key=e.getKey();
            if(key.startsWith(parent)&&key.endsWith(suffix)&&!key.equals(wanted)){
                if(result!=null&&!result.equals(e.getValue()))return "";                             
                result=e.getValue();
            }
        }
        return result;
    }

    static InputStream open(URL url) throws IOException {
        if (url == null) return null;
        var connection = url.openConnection();
        connection.setUseCaches(false);
        return connection.getInputStream();
    }
}
