package com.legacybridge;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;
import java.util.Arrays;
import org.objectweb.asm.ClassReader;

final class LegacyArchiveCache {
    private static final String VERSION = "archive-v2";
    private static final int BUFFER = 8192;

    private LegacyArchiveCache() {}





    static File wrapLooseEntrypoint(File source) throws IOException {
        if (Files.size(source.toPath()) > LegacyArchiveLayout.MAX_CLASS) return null;
        byte[] data;
        try (InputStream in = Files.newInputStream(source.toPath())) {
            data = in.readNBytes(LegacyArchiveLayout.MAX_CLASS + 1);
        }
        if (data.length > LegacyArchiveLayout.MAX_CLASS) return null;
        ClassReader reader = new ClassReader(data);
        String binary = reader.getClassName();


        if (!binary.matches("(?:[A-Za-z_$][A-Za-z0-9_$]*/)*mod_[A-Za-z0-9_]+")
                || !LegacyArchiveLayout.constructible(reader)) return null;
        String entryName = binary + ".class";
        String digest = hex(newDigest().digest(data));
        Path base = FabricPaths.gameDir().resolve("config/legacybridge/cache/loose/v1");
        Path location = Files.createDirectories(base.resolve(identity(source, entryName, digest)));
        Path output = location.resolve(source.getName() + ".jar");


        if (Files.isRegularFile(output)) {
            try (ZipFile zip = new ZipFile(output.toFile())) {
                ZipEntry entry = zip.getEntry(entryName);
                if (zip.size() == 1 && entry != null && Arrays.equals(data, LegacyArchiveLayout.readClass(zip, entry))) {
                    return output.toFile();
                }
            } catch (IOException ignored) {   }
        }
        Path incoming = Files.createTempFile(location, ".wrap-", ".tmp");
        try {
            try (ZipOutputStream zip = new ZipOutputStream(Files.newOutputStream(incoming))) {
                ZipEntry entry = new ZipEntry(entryName);
                entry.setTimeLocal(java.time.LocalDateTime.of(2000, 1, 1, 0, 0));
                zip.putNextEntry(entry);
                zip.write(data);
                zip.closeEntry();
            }
            publish(incoming, output);
            return output.toFile();
        } finally {
            Files.deleteIfExists(incoming);
        }
    }

    static Path confinedDirectory(Path directory) throws IOException {
        Path absolute=directory.toAbsolutePath().normalize();
        Path current=absolute.getRoot();
        for(Path component:absolute) {
            current=current.resolve(component);
            if(!Files.exists(current,java.nio.file.LinkOption.NOFOLLOW_LINKS)) {
                try { Files.createDirectory(current); }
                catch(java.nio.file.FileAlreadyExistsException ignored) { }
            }
            if(Files.isSymbolicLink(current)||!Files.isDirectory(current,java.nio.file.LinkOption.NOFOLLOW_LINKS))
                throw new IOException("Unconfined nested archive cache directory: "+current);
        }
        return absolute;
    }

    static File extractNested(File outer, ZipFile zip, ZipEntry entry) throws IOException {
        Path base = FabricPaths.gameDir().resolve("config/legacybridge/cache/nested").resolve(VERSION);
        base=confinedDirectory(base);
        String entryName = LegacyArchiveLayout.normalize(entry.getName());
        String basename = entryName.substring(entryName.lastIndexOf('/') + 1);
        if (basename.isEmpty() || basename.equals(".") || basename.equals("..") || basename.contains(":") || basename.indexOf('\\') >= 0) {
            throw new IOException("Invalid nested archive name: " + entryName);
        }
        Path incoming = Files.createTempFile(base, ".extract-", ".tmp");
        try {
            MessageDigest bytes = newDigest();
            try (InputStream in = zip.getInputStream(entry); OutputStream out = Files.newOutputStream(incoming)) {
                copy(in, out, bytes, Math.min(entry.getSize(), 256L << 20));
            }
            String digest = hex(bytes.digest());
            Path location = base.resolve(identity(outer, entryName, digest));
            location=confinedDirectory(location);
            Path output = location.resolve(basename);
            if(Files.isSymbolicLink(output)) throw new IOException("Unconfined nested archive cache file: "+output);


            if (!Files.isRegularFile(output) || !digest.equals(fingerprint(output))) {
                publish(incoming, output);
            }
            return output.toFile();
        } finally {
            Files.deleteIfExists(incoming);
        }
    }

    static Path remapDirectory(File archive, String classRoot) throws IOException {
        Path base = FabricPaths.gameDir().resolve("config/legacybridge/cache/remapped").resolve(VERSION);
        return Files.createDirectories(base.resolve(identity(archive, classRoot, fingerprint(archive.toPath()))));
    }

    static LegacyModContainer ownerOfClass(Iterable<LegacyModContainer> containers, String className) {
        LegacyModContainer fallback = null;
        boolean ambiguous = false;
        LegacyClassLoader previous = null;
        File archive = null;
        String basename = null;
        for (LegacyModContainer container : containers) {
            if (!(container.classLoader instanceof LegacyClassLoader loader) || container.loadedJar == null) continue;




            if (previous != loader) {
                previous = loader;
                String selected = loader.jarOfClass(className);
                archive = selected == null ? null : new File(selected);
                basename = archive == null ? null : archive.getName();
            }
            if (archive == null) continue;
            if (archive.equals(container.loadedJarAbsolute)) return container;

            if (basename.equals(container.loadedJarBasename)) {
                if (fallback != null) ambiguous = true;
                else fallback = container;
            }
        }
        return ambiguous ? null : fallback;
    }

    static void publish(Path source, Path target) throws IOException {
        try {
            Files.move(source, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } catch (AtomicMoveNotSupportedException ignored) {
            Files.move(source, target, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private static String identity(File archive, String context, String bytes) throws IOException {
        MessageDigest key = newDigest();
        key.update(archive.getCanonicalPath().getBytes(StandardCharsets.UTF_8));
        key.update((byte) 0);
        key.update(context.getBytes(StandardCharsets.UTF_8));
        key.update((byte) 0);
        key.update(bytes.getBytes(StandardCharsets.US_ASCII));
        return hex(key.digest());
    }

    static String fingerprint(Path source) throws IOException {
        MessageDigest bytes = newDigest();
        try (InputStream in = Files.newInputStream(source)) {
            copy(in, null, bytes, Long.MAX_VALUE);
        }
        return hex(bytes.digest());
    }

    private static void copy(InputStream in, OutputStream out, MessageDigest bytes, long remaining) throws IOException {
        byte[] buffer = new byte[BUFFER];
        for (int n; (n = in.read(buffer)) != -1;) {
            if ((remaining -= n) < 0) throw new IOException("Nested archive exceeded declared size");
            bytes.update(buffer, 0, n);
            if (out != null) out.write(buffer, 0, n);
        }
    }

    static MessageDigest newDigest() {
        try {
            return MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException e) {
            throw new AssertionError("Java must provide SHA-256", e);
        }
    }

    static String hex(byte[] value) {
        char[] result = new char[value.length * 2];
        String chars = "0123456789abcdef";
        for (int i = 0; i < value.length; i++) {
            result[i * 2] = chars.charAt((value[i] & 0xFF) >>> 4);
            result[i * 2 + 1] = chars.charAt(value[i] & 0xF);
        }
        return new String(result);
    }
}
