package com.legacybridge;

import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.fabricmc.loader.api.metadata.ModOrigin;
import org.objectweb.asm.ClassReader;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipFile;

final class LegacyRemapCache {
    private static final String SCHEMA = "batch-remap-v1";
    private final Path directory;
    private final List<Input> inputs;

    private LegacyRemapCache(Path directory, List<Input> inputs) {
        this.directory = directory;
        this.inputs = inputs;
    }

    static LegacyRemapCache open(List<LegacyModScanner.ScanResult> mods) {
        if (mods.isEmpty() || Boolean.getBoolean("legacybridge.disableRemapCache")
                || System.getProperty("legacybridge.dumpremapped") != null) return null;
        try {
            FabricLoader loader = FabricLoader.getInstance();
            List<Path> runtime = runtimeInputs(loader);
            if(runtime==null)return null;
            Path cache = FabricPaths.gameDir().resolve("config/legacybridge/cache/remapped");
            return create(cache, loader.getEnvironmentType().name(), runtime, mods);
        } catch (Exception | LinkageError e) {
            Logger.warn("Remap cache unavailable; using normal translation: " + e);
            return null;
        }
    }


    static List<Path> runtimeInputs(FabricLoader loader)throws Exception {
        List<Path> runtime = new ArrayList<>();
        runtime.add(packagedArchive(LegacyRemapCache.class));
        runtime.add(packagedArchive(ClassReader.class));
        runtime.add(packagedArchive(org.objectweb.asm.commons.ClassRemapper.class));
        runtime.add(packagedArchive(org.objectweb.asm.tree.ClassNode.class));
        runtime.add(packagedArchive(org.objectweb.asm.tree.analysis.Analyzer.class));
        runtime.add(packagedArchive(FabricLoader.class));
        ModContainer game = loader.getModContainer("minecraft").orElse(null);
        if(game==null||game.getOrigin().getKind()!=ModOrigin.Kind.PATH||game.getOrigin().getPaths().isEmpty())return null;
        for(ModContainer mod:loader.getAllMods()){
            if("java".equals(mod.getMetadata().getId()))continue;
            ModOrigin origin=mod.getOrigin();
            if(origin.getKind()==ModOrigin.Kind.PATH)runtime.addAll(origin.getPaths());
            else if(origin.getKind()!=ModOrigin.Kind.NESTED)return null;
        }
        return runtime;
    }

    private static Path packagedArchive(Class<?> type) throws Exception {
        URL location = type.getProtectionDomain().getCodeSource().getLocation();
        if (!"file".equals(location.getProtocol())) throw new IOException("No packaged archive for " + type.getName());
        return Paths.get(location.toURI());
    }

    static LegacyRemapCache create(Path cache, String side, List<Path> runtime,
                                  List<LegacyModScanner.ScanResult> mods) throws IOException {
        MessageDigest key = LegacyArchiveCache.newDigest();
        add(key, SCHEMA);
        add(key, side);
        add(key,LegacyExternalPatches.remapSignature());
        add(key, System.getProperty("java.runtime.version", ""));
        Map<Path, String> known = new HashMap<>();
        add(key, Integer.toString(runtime.size()));
        for (Path path : runtime) add(key, digest(known, path.toRealPath()));
        List<Input> inputs = new ArrayList<>(mods.size());
        add(key, Integer.toString(mods.size()));
        for (LegacyModScanner.ScanResult mod : mods) {
            Path path = mod.jar.toPath().toRealPath();
            String bytes = digest(known, path);
            String root = mod.classRoot == null ? "" : mod.classRoot;
            add(key, path.toString());
            add(key, mod.jar.getName());
            add(key, root);
            add(key, bytes);



            if(LegacyMillenaireChildCompat.isStableCodeHash(bytes))
                add(key,Boolean.toString(LegacyMillenaireChildCompat.verified(mod.jar,mod.dataArchive!=null?mod.dataArchive:mod.parentJar)));
            inputs.add(new Input(path, bytes, mod.jar.getName()));
        }
        Path directory = cache.resolve(SCHEMA).resolve(LegacyArchiveCache.hex(key.digest()));
        return new LegacyRemapCache(directory, inputs);
    }

    private static String digest(Map<Path, String> known, Path real) throws IOException {
        String digest = known.get(real);
        if (digest != null) return digest;
        if (!Files.isRegularFile(real)) throw new IOException("Non-archive cache input " + real.getFileName());
        digest = LegacyArchiveCache.fingerprint(real);
        known.put(real, digest);
        return digest;
    }

    private static void add(MessageDigest digest, String value) {
        byte[] bytes = value.getBytes(StandardCharsets.UTF_8);
        int n = bytes.length;
        digest.update((byte) (n >>> 24));
        digest.update((byte) (n >>> 16));
        digest.update((byte) (n >>> 8));
        digest.update((byte) n);
        digest.update(bytes);
    }

    Path folder(int index) {
        return directory.resolve(Integer.toString(index));
    }

    private Path output(int index) {
        return folder(index).resolve(inputs.get(index).name);
    }

    List<File> read() {
        Path receipt = directory.resolve("complete");
        try {
            if (!Files.isRegularFile(receipt, LinkOption.NOFOLLOW_LINKS)
                    || Files.size(receipt) != 65L * inputs.size()) return null;
            List<String> expected = Files.readAllLines(receipt, StandardCharsets.US_ASCII);
            if (expected.size() != inputs.size()) return null;
            List<File> files = new ArrayList<>(inputs.size());
            for (int i = 0; i < inputs.size(); i++) {
                Path output = output(i);
                if (!Files.isRegularFile(output, LinkOption.NOFOLLOW_LINKS)
                        || !expected.get(i).equals(LegacyArchiveCache.fingerprint(output))) return null;
                try (ZipFile zip = new ZipFile(output.toFile())) {
                    if (zip.size() == 0) return null;
                }
                files.add(output.toFile());
            }
            return files;
        } catch (IOException e) {
            return null;
        }
    }

    void commit(List<File> archives) {
        if (archives.size() != inputs.size()) return;
        Path pending = null;
        try {
            StringBuilder manifest = new StringBuilder();
            for (int i = 0; i < inputs.size(); i++) {
                Path output = output(i);
                if (!output.equals(archives.get(i).toPath())
                        || !inputs.get(i).digest.equals(LegacyArchiveCache.fingerprint(inputs.get(i).path))) return;
                manifest.append(LegacyArchiveCache.fingerprint(output)).append('\n');
            }
            pending = Files.createTempFile(directory, ".complete-", ".tmp");
            Files.write(pending, manifest.toString().getBytes(StandardCharsets.US_ASCII));
            LegacyArchiveCache.publish(pending, directory.resolve("complete"));
        } catch (IOException e) {
            Logger.warn("Translated archives loaded, but remap cache could not be committed: " + e);
        } finally {
            if (pending != null) {
                try { Files.deleteIfExists(pending); }
                catch (IOException ignored) {}
            }
        }
    }

    private static final class Input {
        final Path path;
        final String digest;
        final String name;

        Input(Path path, String digest, String name) {
            this.path = path;
            this.digest = digest;
            this.name = name;
        }
    }
}
