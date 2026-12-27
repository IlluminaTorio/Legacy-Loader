package com.legacybridge;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.List;



public final class LegacyBabricLibraries {
    private static final String RESOURCE = "/META-INF/legacybridge-libs/";
    private record Library(String file, String sha256, String sentinel) {}
    private static final Library GUAVA = new Library("guava-31.0.1-jre.jar",
            "d5be94d65e87bd219fb3193ad1517baa55a3b88fc91d21cf735826ab5af087b9",
            "com.google.common.base.Supplier");
    private static final Library FAILURE = new Library("failureaccess-1.0.1.jar",
            "a171ee4c734dd2da837e4b16be9df4661afab72a41adaf31eb84dfdaf936ca26",
            "com.google.common.util.concurrent.internal.InternalFutureFailureAccess");
    private static final Library LANG = new Library("commons-lang3-3.12.0.jar",
            "d919d904486c037f8d193412da0c92e22a9fa24230b9d67a57855c5c31c7e94e",
            "org.apache.commons.lang3.Validate");
    private LegacyBabricLibraries() {}

    public static List<File> prepare(ClassLoader nativeLoader) throws IOException {
        List<File> result = prepareGuava(nativeLoader);
        if (!present(nativeLoader, LANG.sentinel)) result.add(materialize(LANG));
        return result;
    }


    public static List<File> prepareGuava(ClassLoader nativeLoader) throws IOException {
        List<File> result = new ArrayList<>();
        if (!present(nativeLoader, GUAVA.sentinel)) {
            result.add(materialize(GUAVA));
            if (!present(nativeLoader, FAILURE.sentinel)) result.add(materialize(FAILURE));
        }
        return result;
    }

    private static boolean present(ClassLoader nativeLoader, String name) {
        try {
            Class.forName(name, false, nativeLoader);

            return true;
        } catch (ClassNotFoundException absent) { return false; }
    }

    private static File materialize(Library lib) throws IOException {
        Path directory = LegacyArchiveCache.confinedDirectory(FabricPaths.gameDir()
                .resolve("config/legacybridge/cache/babric-libraries/v1").resolve(lib.sha256));
        Path target = directory.resolve(lib.file);
        if (Files.isSymbolicLink(target)) throw new IOException("Unconfined Babric library cache: " + target);
        if (Files.isRegularFile(target, LinkOption.NOFOLLOW_LINKS)
                && lib.sha256.equals(LegacyArchiveCache.fingerprint(target))) return target.toFile();
        Path incoming = Files.createTempFile(directory, ".library-", ".tmp");
        try {
            MessageDigest hash = LegacyArchiveCache.newDigest();
            try (InputStream in = LegacyBabricLibraries.class.getResourceAsStream(RESOURCE + lib.file);
                    OutputStream out = Files.newOutputStream(incoming)) {
                if (in == null) throw new IOException("Missing pinned Babric library: " + lib.file);
                byte[] buffer = new byte[16384];
                long remaining = 8L << 20;
                for (int n; (n = in.read(buffer)) != -1;) {
                    if ((remaining -= n) < 0) throw new IOException("Oversized embedded Babric library");
                    hash.update(buffer, 0, n);
                    out.write(buffer, 0, n);
                }
            }
            if (!lib.sha256.equals(LegacyArchiveCache.hex(hash.digest())))
                throw new IOException("Pinned Babric library hash mismatch: " + lib.file);
            LegacyArchiveCache.publish(incoming, target);
            Logger.info("[babric] Prepared pinned library " + lib.file);
            return target.toFile();
        } finally { Files.deleteIfExists(incoming); }
    }
}
