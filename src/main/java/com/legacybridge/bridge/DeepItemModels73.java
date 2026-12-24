package com.legacybridge.bridge;

import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

final class DeepItemModels73 {
    private static final String MODELS = "silveon22/deep/DEEPModels";
    private static final String ROD = "silveon22/deep/DEEPModelFishingrodSteel";
    private static final String MODEL = "net/minecraft/client/render/item/model/ItemModelStandard";
    private static final String BOW = "net/minecraft/client/render/item/model/ItemModelBow";
    private static final String HELPER = "com/legacybridge/client/LegacyItemModelPoses73";
    private static final String OLD_BUILDER = "()L" + MODEL + ";";

    private DeepItemModels73() {}

    static boolean adapt(String owner, MethodNode method) {
        if (!MODELS.equals(owner) || !method.name.startsWith("lambda$initItemModels$")) return false;
        boolean rod = false;
        boolean bow = false;
        boolean explicitIcon = false;
        for (AbstractInsnNode insn : method.instructions.toArray()) {
            if (insn instanceof MethodInsnNode) {
                MethodInsnNode call = (MethodInsnNode) insn;
                if (ROD.equals(call.owner) && "setFull3D".equals(call.name) && OLD_BUILDER.equals(call.desc)) rod = true;
                if (BOW.equals(call.owner) && "<init>".equals(call.name)
                        && "(Lnet/minecraft/core/item/Item;Ljava/lang/String;)V".equals(call.desc)) bow = true;
            } else if (insn instanceof org.objectweb.asm.tree.FieldInsnNode) {
                org.objectweb.asm.tree.FieldInsnNode field = (org.objectweb.asm.tree.FieldInsnNode) insn;
                if (field.getOpcode() == Opcodes.PUTFIELD && MODEL.equals(field.owner) && "icon".equals(field.name)) explicitIcon = true;
            }
        }
        if (!explicitIcon || !(rod || bow)) return false;
        boolean changed = false;
        for (AbstractInsnNode insn : method.instructions.toArray()) {
            if (!(insn instanceof MethodInsnNode)) continue;
            MethodInsnNode call = (MethodInsnNode) insn;
            if (bow && call.getOpcode() == Opcodes.INVOKESPECIAL && BOW.equals(call.owner)
                    && "<init>".equals(call.name) && "(Lnet/minecraft/core/item/Item;Ljava/lang/String;)V".equals(call.desc)) {
                InsnList replaceNamespace = new InsnList();
                replaceNamespace.add(new InsnNode(Opcodes.POP));
                replaceNamespace.add(new InsnNode(Opcodes.ICONST_0));
                method.instructions.insertBefore(call, replaceNamespace);
                call.desc = "(Lnet/minecraft/core/item/Item;Z)V";
                changed = true;
            } else if (call.getOpcode() == Opcodes.INVOKEVIRTUAL && OLD_BUILDER.equals(call.desc)) {
                if ("setFull3D".equals(call.name) && (ROD.equals(call.owner) || BOW.equals(call.owner))) {
                    pose(call, "handheld");
                    changed = true;
                } else if (rod && "setRotateWhenRendering".equals(call.name) && MODEL.equals(call.owner)) {
                    pose(call, "fishingRod");
                    changed = true;
                }
            }
        }
        return changed;
    }

    private static void pose(MethodInsnNode call, String method) {
        call.setOpcode(Opcodes.INVOKESTATIC);
        call.owner = HELPER;
        call.name = method;
        call.desc = "(L" + MODEL + ";)L" + MODEL + ";";
        call.itf = false;
    }
}
