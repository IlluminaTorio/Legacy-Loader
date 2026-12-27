package com.legacybridge.bridge;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.FieldNode;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

final class TileCoordinates73 {
    private static final String TILE = "net/minecraft/core/block/entity/TileEntity";
    private static final String COORDS = "net/minecraft/core/world/pos/TilePos";

    private TileCoordinates73() {}

    static void adapt(Map<String, byte[]> classes) {
        Map<String, ClassNode> headers = new HashMap<>();
        for (byte[] bytes : classes.values()) {
            ClassNode type = new ClassNode();
            new ClassReader(bytes).accept(type, ClassReader.SKIP_CODE | ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
            headers.put(type.name, type);
        }
        for (Map.Entry<String, byte[]> entry : new ArrayList<>(classes.entrySet())) {
            ClassNode type = new ClassNode();
            new ClassReader(entry.getValue()).accept(type, 0);
            boolean changed = false;
            for (MethodNode method : type.methods) {
                for (AbstractInsnNode insn : method.instructions.toArray()) {
                    if (insn instanceof FieldInsnNode && insn.getOpcode() == Opcodes.GETFIELD) {
                        FieldInsnNode field = (FieldInsnNode) insn;
                        if ("I".equals(field.desc) && ("x".equals(field.name) || "y".equals(field.name) || "z".equals(field.name))
                                && inheritedCoordinate(field.owner, field.name, headers)) {
                            method.instructions.insertBefore(insn, new FieldInsnNode(Opcodes.GETFIELD, TILE, "tilePos", "L" + COORDS + ";"));
                            method.instructions.set(insn, new MethodInsnNode(Opcodes.INVOKEVIRTUAL, COORDS, field.name, "()I", false));
                            changed = true;
                        }
                    } else if (insn instanceof MethodInsnNode && insn.getOpcode() == Opcodes.INVOKESPECIAL) {
                        MethodInsnNode call = (MethodInsnNode) insn;
                        if (TILE.equals(call.owner) && "(Lcom/mojang/nbt/tags/CompoundTag;)V".equals(call.desc)
                                && (("readAdditionalData".equals(method.name)
                                        && ("readFromNBT".equals(call.name) || "readAdditionalData".equals(call.name)))
                                || ("writeAdditionalData".equals(method.name)
                                        && ("writeToNBT".equals(call.name) || "writeAdditionalData".equals(call.name))))) {
                            method.instructions.set(call, new InsnNode(Opcodes.POP2));
                            changed = true;
                        }
                    }
                }
            }
            if (changed) {
                ClassWriter writer = new ClassWriter(0);
                type.accept(writer);
                classes.put(entry.getKey(), writer.toByteArray());
            }
        }
    }

    private static boolean inheritedCoordinate(String owner, String name, Map<String, ClassNode> headers) {
        for (int depth = 0; owner != null && depth < 24; depth++) {
            if (TILE.equals(owner)) return true;
            ClassNode type = headers.get(owner);
            if (type == null) {
                if (!owner.startsWith("net/minecraft/core/block/entity/")) return false;
                try {
                    byte[] engine = LegacyBTA73Bridge.readEngineClass(owner);
                    if (engine == null) return false;
                    type = new ClassNode();
                    new ClassReader(engine).accept(type, ClassReader.SKIP_CODE | ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
                    headers.put(type.name, type);
                } catch (Exception e) { return false; }
            }
            for (FieldNode field : type.fields) {
                if (field.name.equals(name) && "I".equals(field.desc)) return false;
            }
            owner = type.superName;
        }
        return false;
    }
}
