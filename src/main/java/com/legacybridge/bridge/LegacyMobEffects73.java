package com.legacybridge.bridge;

import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

final class LegacyMobEffects73 {
    static final String ENTITY = "net/minecraft/core/entity/Entity";
    private static final String WORLD = "net/minecraft/core/world/World";
    private static final String OLD_PARTICLE = "(Ljava/lang/String;DDDDDDI)V";
    private static final String NEW_PARTICLE = "(Ljava/lang/String;DDDDDDIZ)V";

    private LegacyMobEffects73() {}

    static boolean adapt(String owner, boolean inheritsNativePhysics, MethodNode method) {
        boolean changed = false;
        for (AbstractInsnNode insn : method.instructions.toArray()) {
            if (insn instanceof FieldInsnNode) {
                FieldInsnNode field = (FieldInsnNode) insn;
                if ("noPhysics".equals(field.name) && "Z".equals(field.desc)
                        && (ENTITY.equals(field.owner) || inheritsNativePhysics && owner.equals(field.owner))) {
                    if (field.getOpcode() == Opcodes.GETFIELD) {
                        method.instructions.set(field, new MethodInsnNode(Opcodes.INVOKEVIRTUAL, ENTITY, "hasNoPhysics", "()Z", false));
                        changed = true;
                    } else if (field.getOpcode() == Opcodes.PUTFIELD) {
                        method.instructions.set(field, new MethodInsnNode(Opcodes.INVOKEVIRTUAL, ENTITY, "setNoPhysics", "(Z)V", false));
                        changed = true;
                    }
                }
            } else if (insn instanceof MethodInsnNode) {
                MethodInsnNode call = (MethodInsnNode) insn;
                if (call.getOpcode() == Opcodes.INVOKEVIRTUAL && WORLD.equals(call.owner)
                        && "spawnParticle".equals(call.name) && OLD_PARTICLE.equals(call.desc)) {
                    method.instructions.insertBefore(call, new InsnNode(Opcodes.ICONST_0));
                    call.desc = NEW_PARTICLE;
                    changed = true;
                }
            }
        }
        return changed;
    }
}
