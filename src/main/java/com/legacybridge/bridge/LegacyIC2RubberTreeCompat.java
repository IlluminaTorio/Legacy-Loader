package com.legacybridge.bridge;

import net.minecraft.core.world.World;
import net.minecraft.core.world.WorldSource;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.*;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public final class LegacyIC2RubberTreeCompat {
    private static final String ORIGINAL =
            "7c2993c828e4abfeb1674b537019d54a1909d325c2c9b041f85cc242933f1871";

    private LegacyIC2RubberTreeCompat() {}

    public static byte[] remapOriginal(byte[] bytes) {
        ClassReader reader = new ClassReader(bytes);
        if (!"ic2/WorldGenRubTree".equals(reader.getClassName()) || !ORIGINAL.equals(digest(bytes))) {
            return bytes;
        }

        ClassNode type = new ClassNode();
        reader.accept(type, 0);
        for (MethodNode method : type.methods) {
            if (!"a".equals(method.name) || !"(Lfd;Ljava/util/Random;III)Z".equals(method.desc)) continue;
            JumpInsnNode scanBack = null;
            JumpInsnNode growSuccess = null;
            for (AbstractInsnNode insn : method.instructions) {
                AbstractInsnNode next = insn.getNext();
                if (insn instanceof IincInsnNode && ((IincInsnNode) insn).var == 6
                        && ((IincInsnNode) insn).incr == -1 && next instanceof JumpInsnNode
                        && next.getOpcode() == Opcodes.GOTO) {
                    scanBack = (JumpInsnNode) next;
                }
                if (insn instanceof MethodInsnNode && "grow".equals(((MethodInsnNode) insn).name)
                        && next instanceof JumpInsnNode && next.getOpcode() == Opcodes.IFNE) {
                    growSuccess = (JumpInsnNode) next;
                }
            }

            if (scanBack == null || growSuccess == null) return bytes;
            AbstractInsnNode firstRead = scanBack.label.getNext();
            while (firstRead != null && firstRead.getOpcode() < 0) firstRead = firstRead.getNext();
            if (!(firstRead instanceof VarInsnNode) || firstRead.getOpcode() != Opcodes.ALOAD
                    || ((VarInsnNode) firstRead).var != 1) {
                return bytes;
            }

                                                                              
                                                                         
            InsnList guard = new InsnList();
            guard.add(new VarInsnNode(Opcodes.ILOAD, 6));
            guard.add(new VarInsnNode(Opcodes.ALOAD, 1));
            guard.add(new MethodInsnNode(Opcodes.INVOKESTATIC,
                    "com/legacybridge/bridge/LegacyIC2RubberTreeCompat", "minY",
                    "(Lnet/minecraft/core/world/World;)I", false));
            guard.add(new JumpInsnNode(Opcodes.IF_ICMPLE, growSuccess.label));
            method.instructions.insertBefore(firstRead, guard);
            ClassWriter writer = new ClassWriter(0);
            type.accept(writer);
            return writer.toByteArray();
        }
        return bytes;
    }

    public static int minY(World world) {
        return world.getWorldType().getMinY((WorldSource) world);
    }

    private static String digest(byte[] bytes) {
        try {
            StringBuilder hex = new StringBuilder(64);
            for (byte b : MessageDigest.getInstance("SHA-256").digest(bytes)) {
                hex.append(Character.forDigit((b & 0xF0) >>> 4, 16));
                hex.append(Character.forDigit(b & 0x0F, 16));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
