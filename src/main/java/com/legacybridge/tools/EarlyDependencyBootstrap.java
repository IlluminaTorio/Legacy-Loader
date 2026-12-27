package com.legacybridge.tools;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.regex.Pattern;
import java.util.zip.ZipFile;
import net.fabricmc.loader.api.Version;
import net.fabricmc.loader.api.metadata.version.VersionPredicate;

public final class EarlyDependencyBootstrap {
    private static final String TARGET="8.0.1";
    private static final int LIMIT=2_000_000;
    private static final Pattern ID=Pattern.compile("[a-z][a-z0-9_-]{1,63}");
    private static final Pattern OLD=Pattern.compile("(?<![A-Za-z0-9._+\\-])7\\.[23](?![A-Za-z0-9])");
    private static final Pattern BETA=Pattern.compile("(?i)(?:beta[.-]7[.-]3|(?:^|[^0-9.])(?:b)?1\\.7\\.3(?:$|[^0-9.]))");
    private static final Pattern MODERN=Pattern.compile("[-+]8\\.\\d+(?:\\.\\d+)?(?:[_-][A-Za-z0-9._-]+)?$");
    private static final List<String> OLD_VERSIONS=List.of("7.2","7.2.0","7.2.1","7.2.2","7.2.3","7.2.4","7.2_01","7.2_02","7.2_03","7.2_04","7.3","7.3.0","7.3.1","7.3.2","7.3.3","7.3.4","7.3_01","7.3_02","7.3_03","7.3_04");
    private static final Map<String,Object> RULE;
    static {
        Map<String,Object> order=new LinkedHashMap<>();
        order.put("-depends",Map.of("minecraft","*"));
        order.put("+depends",Map.of("minecraft",TARGET));
        RULE=Collections.unmodifiableMap(order);
    }
    private EarlyDependencyBootstrap(){}

    static boolean oldPin(Map<String,Object> meta) {
        if (meta.get("version") instanceof String v && MODERN.matcher(v).find()) return false;
        if (!(meta.get("depends") instanceof Map<?,?> dep)) return false;
        Object mc=dep.get("minecraft");
        List<?> specs=mc instanceof String s ? List.of(s) : mc instanceof List<?> list ? list : List.of();
        boolean old=false, hasOld=false;
        try {
            for (Object value : specs) {
                if (!(value instanceof String text) || text.isBlank() || BETA.matcher(text).find()) return false;
                hasOld |= OLD.matcher(text).find();
                VersionPredicate predicate=VersionPredicate.parse(text);
                if (predicate.test(Version.parse(TARGET))) return false;
                boolean acceptsOld=false;
                for (String ver : OLD_VERSIONS) if (predicate.test(Version.parse(ver))) acceptsOld=true;
                if(!acceptsOld)return false;
                old=true;
            }
        } catch (Exception failure) { return false; }
        return old && hasOld;
    }

    static Map<String,Object> parse(byte[] value) throws IOException {
        return RepairRin.map(RepairRin.Json.parse(RepairRin.text(value)),"JSON root");
    }
    static byte[] read(Path path) throws IOException {
        if (Files.isSymbolicLink(path)) throw new IOException("Refusing linked file: "+path);
        if (!Files.exists(path)) return null;
        long max=path.getFileName().toString().equals("early-fabric-version.jar")?32_000_000L:LIMIT;
        if (!Files.isRegularFile(path) || Files.size(path)>max) throw new IOException("Invalid file: "+path);
        return Files.readAllBytes(path);
    }
    static void write(Path path, byte[] prior, byte[] next) throws IOException {
        if (Arrays.equals(prior,next)) return;
        if (!Arrays.equals(prior,read(path))) throw new IOException("Concurrent file change: "+path);
        Path temp=Files.createTempFile(path.getParent(),"ll-preflight-",".tmp");
        try {
            Files.write(temp,next);
            if (!Arrays.equals(prior,read(path))) throw new IOException("Concurrent file change: "+path);
            Files.move(temp,path,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);
        } finally { Files.deleteIfExists(temp); }
    }
    static byte[] encode(Map<String,Object> map) { return (RepairRin.Json.write(map)+"\n").getBytes(StandardCharsets.UTF_8); }
    static void directory(Path dir) throws IOException {
        if (Files.isSymbolicLink(dir)) throw new IOException("Refusing linked directory: "+dir);
        Files.createDirectories(dir);
        if (!dir.toRealPath().equals(dir.toAbsolutePath().normalize())) throw new IOException("Refusing linked directory: "+dir);
    }
}
