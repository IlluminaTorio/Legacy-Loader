package com.legacybridge.bridge;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.zip.ZipFile;

                                                                                       
final class LegacyBTA73Cache {
    private static final String SCHEMA = "cache73-content-v1";
    final Path original;
    final Path jar;
    private final Path digestFile;
    private final String originalHash;

    static LegacyBTA73Cache open(Path folder, String id, Path original, String pipeline) throws IOException {
        if (Files.isSymbolicLink(folder)) throw new IOException("Refusing a symbolic cache directory");
        Files.createDirectories(folder);
        return new LegacyBTA73Cache(folder, id, original.toRealPath(), pipeline);
    }

    private LegacyBTA73Cache(Path folder, String id, Path original, String pipeline) throws IOException {
        this.original = original;
        originalHash = digest(original);
        String safe = id.replaceAll("[^A-Za-z0-9._-]", "_");
        safe = safe.substring(0, Math.min(42, safe.length()));
        String key = hex(hash().digest((SCHEMA + "\n" + id + "\n" + pipeline + "\n" + originalHash)
                .getBytes(StandardCharsets.UTF_8)));
        jar = folder.resolve("mod-" + safe + "-" + key + "-bta801.jar");
        digestFile = jar.resolveSibling(jar.getFileName().toString() + ".sha256");
    }

    static String transformFingerprint(Class<?> owner, String[] resources) throws IOException {
        MessageDigest sha = hash();
        byte[] buffer = new byte[16384];
        for (String resource : resources) {
            MessageDigest part = hash();
            try (InputStream in = owner.getResourceAsStream(resource)) {
                if (in == null) throw new IOException("Missing remap pipeline input: " + resource);
                for (int n; (n = in.read(buffer)) != -1;) part.update(buffer, 0, n);
            }
            sha.update(resource.getBytes(StandardCharsets.UTF_8));
            sha.update((byte) 0);
            sha.update(part.digest());
        }
        return hex(sha.digest());
    }

    boolean isHit() throws IOException {
        if (!Files.isRegularFile(jar, java.nio.file.LinkOption.NOFOLLOW_LINKS)
                || !Files.isRegularFile(digestFile, java.nio.file.LinkOption.NOFOLLOW_LINKS) || Files.size(digestFile) != 64) return false;
        String expected = new String(Files.readAllBytes(digestFile), StandardCharsets.US_ASCII);
        if (!expected.matches("[a-f0-9]{64}") || !expected.equals(digest(jar))) return false;
        try (ZipFile zip = new ZipFile(jar.toFile())) {
            return zip.size() > 0;
        } catch (IOException badZip) {
            return false;
        }
    }

    Path stagingFile() throws IOException {
        return Files.createTempFile(jar.getParent(), ".cache73-", ".part");
    }

    void publish(Path staging) throws IOException {
        if (!digest(original).equals(originalHash))
            throw new IOException("The original mod changed while remapping; reopen before retry");
        try (ZipFile zip = new ZipFile(staging.toFile())) {
            if (zip.size() < 1) throw new IOException("Refusing to cache an empty remap");
        }
        String result = digest(staging);
        Path stamp = Files.createTempFile(jar.getParent(), ".cache73-sha-", ".part");
        try {
            Files.write(stamp, result.getBytes(StandardCharsets.US_ASCII));
            replace(staging, jar);
                                                                                                   
            replace(stamp, digestFile);
        } finally {
            Files.deleteIfExists(stamp);
        }
    }

    private static void replace(Path from, Path to) throws IOException {
        try {
            Files.move(from, to, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(from, to, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private static String digest(Path path) throws IOException {
        MessageDigest sha = hash();
        byte[] data = new byte[32768];
        try (InputStream in = Files.newInputStream(path)) {
            for (int n; (n = in.read(data)) != -1;) sha.update(data, 0, n);
        }
        return hex(sha.digest());
    }

    private static MessageDigest hash() {
        try { return MessageDigest.getInstance("SHA-256"); }
        catch (NoSuchAlgorithmException e) { throw new IllegalStateException(e); }
    }

    private static String hex(byte[] value) {
        char[] chars = "0123456789abcdef".toCharArray(), result = new char[value.length * 2];
        for(int i=0;i<value.length;i++) {
            result[i*2] = chars[(value[i] & 255) >>> 4];
            result[i*2+1] = chars[value[i] & 15];
        }
        return new String(result);
    }
}

