package com.legacybridge.tools;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.ZipFile;
import net.fabricmc.loader.api.Version;
import net.fabricmc.loader.api.metadata.version.VersionPredicate;

public final class SeededDependencyCatalog {
    private static final Set<String> CATALOG=Set.of("shieldmod","moonsteel","dragonfly");
    private static final Map<String,Object> RULE;
    static {
        Map<String,Object> ordered=new LinkedHashMap<>();
        ordered.put("-depends",Map.of("minecraft","*"));
        ordered.put("+depends",Map.of("minecraft","8.0.1","legacybridge","*"));
        RULE=Collections.unmodifiableMap(ordered);
    }
    private SeededDependencyCatalog(){}
    private static Map<String,List<Map<String,Object>>> installed(Path game)throws IOException{
        Map<String,List<Map<String,Object>>> out=new HashMap<>();
        Path mods=game.resolve("mods");
        if(Files.isSymbolicLink(mods)||!Files.isDirectory(mods))throw new IOException("Invalid mods directory");
        try(var list=Files.list(mods)){
            for(Path path:list.sorted().toList()){
                if(!Files.isRegularFile(path,LinkOption.NOFOLLOW_LINKS)||!path.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".jar"))continue;
                if(com.legacybridge.bridge.BabricBridge.isAgentDeferredOriginal(path))continue;
                try(ZipFile jar=new ZipFile(path.toFile())){
                    var entry=jar.getEntry("fabric.mod.json");
                    if(entry==null)continue;
                    if(entry.getSize()<0||entry.getSize()>2_000_000)throw new IOException("Unbounded metadata");
                    Map<String,Object> meta;
                    try(InputStream in=jar.getInputStream(entry)){
                        byte[] bytes=in.readNBytes(2_000_001);
                        if(bytes.length>2_000_000)throw new IOException("Unbounded metadata");
                        meta=EarlyDependencyBootstrap.parse(bytes);
                    }
                    if(meta.get("id") instanceof String id&&CATALOG.contains(id))out.computeIfAbsent(id,k->new ArrayList<>()).add(meta);
                }
            }
        }
        return out;
    }
    private static boolean targetCompatible(Map<String,Object> meta){
        if(!(meta.get("depends") instanceof Map<?,?> deps)||!deps.containsKey("minecraft"))return true;
        Object mc=deps.get("minecraft");
        List<?> specs=mc instanceof String s?List.of(s):mc instanceof List<?> list?list:List.of();
        boolean ok=false;
        try{
            for(Object value:specs){
                if(!(value instanceof String text))return false;
                ok|=VersionPredicate.parse(text).test(Version.parse("8.0.1"));
            }
        }catch(Exception e){return false;}
        return ok;
    }
    public static void prepare(Path game,boolean enable)throws IOException{
        game=game.toAbsolutePath().normalize();
        if(!game.toRealPath().equals(game))throw new IOException("Linked game directory");
        Path config=game.resolve("config"), internal=config.resolve("legacybridge");
        EarlyDependencyBootstrap.directory(config);EarlyDependencyBootstrap.directory(internal);
        Path file=config.resolve("fabric_loader_dependencies.json");
        Path ownership=internal.resolve("seeded-dependencies.json");
        byte[] before=EarlyDependencyBootstrap.read(file), owned=EarlyDependencyBootstrap.read(ownership);
        Map<String,Object> root=before==null?new LinkedHashMap<>():EarlyDependencyBootstrap.parse(before);
        if(before==null){root.put("version",1);root.put("overrides",new LinkedHashMap<String,Object>());}
        if(!(root.get("version") instanceof Number n)||n.doubleValue()!=1.0)throw new IOException("Unsupported Fabric override version");
        Map<String,Object> overrides=RepairRin.map(root.get("overrides"),"overrides");
        Map<String,Object> prev=owned==null?Map.of():EarlyDependencyBootstrap.parse(owned);
        var actual=installed(game);
        Map<String,Object> next=new TreeMap<>();
        boolean changed=false;
        String rejected=null;
        for(String id:CATALOG){
            List<Map<String,Object>> archives=actual.getOrDefault(id,List.of());
            boolean old=archives.size()==1&&EarlyDependencyBootstrap.oldPin(archives.get(0));
            boolean current=archives.size()==1&&targetCompatible(archives.get(0));
            boolean ours=RULE.equals(prev.get(id))&&RULE.equals(overrides.get(id));
            if(ours&&(!archives.isEmpty()&&!old&&!current))rejected=id;
            if(ours){
                if(enable&&(archives.isEmpty()||old)){next.put(id,RULE);}
                else{overrides.remove(id);changed=true;}
            }else if(enable&&(archives.isEmpty()||old)&&!overrides.containsKey(id)){
                overrides.put(id,RULE);next.put(id,RULE);changed=true;
            }
        }
        if(changed){
            if(before!=null){
                Path backup=internal.resolve("seeded-dependency-backup.json");
                EarlyDependencyBootstrap.write(backup,EarlyDependencyBootstrap.read(backup),before);
            }
            Map<String,Object> journal=new TreeMap<>();
            for(var e:prev.entrySet())if(CATALOG.contains(e.getKey())&&RULE.equals(e.getValue()))journal.put(e.getKey(),RULE);
            journal.putAll(next);
            byte[] pending=EarlyDependencyBootstrap.encode(journal);
            EarlyDependencyBootstrap.write(ownership,owned,pending);
            EarlyDependencyBootstrap.write(file,before,EarlyDependencyBootstrap.encode(root));
            EarlyDependencyBootstrap.write(ownership,pending,EarlyDependencyBootstrap.encode(next));
        }else if(owned!=null&&!Arrays.equals(owned,EarlyDependencyBootstrap.encode(next))){
            EarlyDependencyBootstrap.write(ownership,owned,EarlyDependencyBootstrap.encode(next));
        }
        if(rejected!=null)throw new IllegalStateException("Legacy Loader refused a non-BTA-7.2/7.3 archive using its reserved catalog ID: "+rejected+". Its generated override has been removed. Install a release for BTA 8.0.1.");
        System.out.println("[LL preflight] Prepared catalog dependencies for next startup: "+next.keySet());
    }
}
