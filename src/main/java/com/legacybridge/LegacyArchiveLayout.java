package com.legacybridge;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Locale;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipException;
import java.util.zip.ZipFile;


final class LegacyArchiveLayout {
    static final int MAX_CLASS = 16 * 1024 * 1024;
    private static final Pattern SERVER = Pattern.compile(
            "(^|[ \\[(._-])(server|bukkit|craftbukkit|smp)([ \\])._-]|$)");
    private LegacyArchiveLayout() {}

    static ZipFile open(File file) throws IOException {
        try {
            return new ZipFile(file);
        } catch (ZipException ex) {


            if (ex.getMessage() == null || !ex.getMessage().contains("entry name")) throw ex;
            return new ZipFile(file, Charset.forName("IBM437"));
        }
    }

    static String normalize(String name) {
        String n = name.replace('\\', '/');
        while (n.startsWith("./")) n = n.substring(2);
        return n;
    }

    static boolean ignored(String normalized) {
        if (normalized.isEmpty() || normalized.startsWith("/") || normalized.indexOf('\0') >= 0
                || normalized.startsWith("../") || normalized.contains("/../") || normalized.endsWith("/..")
                || normalized.startsWith("._") || normalized.contains("/._")) return true;
        String n = normalized.toLowerCase(Locale.ROOT);
        return n.startsWith("__macosx/") || n.contains("/__macosx/") || n.startsWith("meta-inf/versions/")
                || n.equals(".ds_store") || n.endsWith("/.ds_store");
    }

    static boolean otherBuild(String normalized) {
        String n = normalized.toLowerCase(Locale.ROOT);
        int start = 0;
        for (int end; (end = n.indexOf('/', start)) >= 0; start = end + 1) {
            String segment = n.substring(start, end);
            if (segment.equals("source") || segment.equals("sources") || segment.equals("javadoc")
                    || segment.equals("server") || segment.equals("bukkit") || segment.equals("craftbukkit")
                    || segment.equals("smp") || segment.equals("server files") || segment.startsWith("(server)")
                    || segment.startsWith("[server]") || segment.startsWith("server version")
                    || segment.contains("minecraft_server.jar")) return true;
        }
        return false;
    }

    static boolean serverArchive(String name) {
        String n = name.substring(name.lastIndexOf('/') + 1).toLowerCase(Locale.ROOT);
        return !n.contains("server compat") && (SERVER.matcher(n).find() || n.endsWith("server.zip")
                || n.endsWith("server.jar"));
    }

    static boolean optional(String normalized) {
        String n = "/" + normalized.toLowerCase(Locale.ROOT);
        return n.contains("/extra/") || n.contains("/extras/") || n.contains("/optional/")
                || n.contains("/src/") || n.contains("/textures/") || n.contains("/examples/");
    }

    static byte[] readClass(ZipFile zip, ZipEntry e) throws IOException {
        if (e.getSize() > MAX_CLASS) throw new IOException("Oversized class " + e.getName());
        try (InputStream in = zip.getInputStream(e)) {
            byte[] data = in.readNBytes(MAX_CLASS + 1);
            if (data.length > MAX_CLASS) throw new IOException("Oversized class " + e.getName());
            return data;
        }
    }


    private static final byte[][] FUTURE_ADAPTER_OWNERS = {
            "com/legacybridge/experimental/Beta181ItemBlockBridge".getBytes(StandardCharsets.US_ASCII),
            "legacybridge_b181_generated_adapter_marker".getBytes(StandardCharsets.US_ASCII),
            "legacybridge_r125_generated_adapter_marker".getBytes(StandardCharsets.US_ASCII)
    };




    static boolean referencesGeneratedFutureAdapter(ZipFile zip, ZipEntry entry) throws IOException {
        if (entry.getSize() < 10 || entry.getSize() > MAX_CLASS) return false;
        try (DataInputStream in = new DataInputStream(new BufferedInputStream(zip.getInputStream(entry)))) {
            if (in.readInt() != 0xcafebabe) return false;
            in.skipNBytes(4);
            int count = in.readUnsignedShort();
            boolean[] reservedNames = new boolean[count];
            int[] className = new int[count];
            long consumed = 10;
            for (int i = 1; i < count; i++) {
                int tag = in.readUnsignedByte();
                consumed++;
                switch (tag) {
                    case 1 -> {
                        int len = in.readUnsignedShort();
                        consumed += 2L + len;
                        if (consumed > MAX_CLASS) throw new IOException("Oversized constant pool");
                        boolean possible = false;
                        for (byte[] owner : FUTURE_ADAPTER_OWNERS) if (owner.length == len) possible = true;
                        if (!possible) in.skipNBytes(len);
                        else {
                            byte[] bytes = new byte[len];
                            in.readFully(bytes);
                            for (byte[] owner : FUTURE_ADAPTER_OWNERS)
                                if (Arrays.equals(owner, bytes)) reservedNames[i] = true;
                        }
                    }
                    case 7 -> { className[i] = in.readUnsignedShort(); consumed += 2; }
                    case 3, 4, 9, 10, 11, 12, 17, 18 -> { in.skipNBytes(4); consumed += 4; }
                    case 5, 6 -> { in.skipNBytes(8); consumed += 8; i++; }
                    case 8, 16, 19, 20 -> { in.skipNBytes(2); consumed += 2; }
                    case 15 -> { in.skipNBytes(3); consumed += 3; }
                    default -> throw new IOException("Unknown constant-pool tag " + tag);
                }
                if (consumed > MAX_CLASS) throw new IOException("Oversized constant pool");
            }
            for (int nameIndex : className)
                if (nameIndex > 0 && nameIndex < count && reservedNames[nameIndex]) return true;
            return false;
        }
    }



    static String root(String entryPath, String internalName) {
        String suffix = internalName + ".class";
        if (!entryPath.endsWith(suffix)) return null;
        int prefix = entryPath.length() - suffix.length();
        if (prefix != 0 && entryPath.charAt(prefix - 1) != '/') return null;
        return entryPath.substring(0, prefix);
    }

    static boolean constructible(ClassReader reader) {
        if ((reader.getAccess() & (Opcodes.ACC_INTERFACE | Opcodes.ACC_ABSTRACT | Opcodes.ACC_ENUM)) != 0)
            return false;
        boolean[] found = {false};
        reader.accept(new ClassVisitor(Opcodes.ASM9) {
            @Override
            public MethodVisitor visitMethod(int access, String name, String desc, String sig, String[] exceptions) {
                if ("<init>".equals(name) && "()V".equals(desc)) found[0] = true;
                return null;
            }
        }, ClassReader.SKIP_CODE | ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
        return found[0];
    }
}
