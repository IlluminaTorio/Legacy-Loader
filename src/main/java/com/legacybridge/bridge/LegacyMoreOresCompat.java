package com.legacybridge.bridge;

import com.legacybridge.FabricPaths;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

public final class LegacyMoreOresCompat {
    private static final String ORIGINAL =
            "3e534876536aef9c3fb560511a5bec3c2c63ecdcd7a6fc28001b5dfbe214ecc7";

    private LegacyMoreOresCompat() {}

    public static String gameDirectory() {
        return FabricPaths.gameDir().toAbsolutePath().normalize().toString();
    }

    public static byte[] remapOriginal(byte[] bytes) {
        ClassReader reader = new ClassReader(bytes);
        if (!"PReader".equals(reader.getClassName())) return bytes;
        try {
            StringBuilder digest = new StringBuilder(64);
            for (byte b : MessageDigest.getInstance("SHA-256").digest(bytes)) {
                digest.append(Character.forDigit((b >>> 4) & 15, 16));
                digest.append(Character.forDigit(b & 15, 16));
            }
            if (!ORIGINAL.contentEquals(digest)) return bytes;
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
        ClassNode clazz = new ClassNode();
        reader.accept(clazz, 0);
        for (MethodNode m : clazz.methods) {
            if (!"MF".equals(m.name) || !"()Ljava/lang/String;".equals(m.desc)) continue;
            m.instructions.clear();
            m.tryCatchBlocks.clear();
            m.localVariables = null;
            m.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,
                    "com/legacybridge/bridge/LegacyMoreOresCompat", "gameDirectory",
                    "()Ljava/lang/String;", false));
            m.instructions.add(new InsnNode(Opcodes.ARETURN));
            ClassWriter writer = new ClassWriter(ClassWriter.COMPUTE_MAXS);
            clazz.accept(writer);
            return writer.toByteArray();
        }
        return bytes;
    }
}
