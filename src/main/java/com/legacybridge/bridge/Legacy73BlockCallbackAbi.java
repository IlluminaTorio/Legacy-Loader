package com.legacybridge.bridge;

import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.*;


final class Legacy73BlockCallbackAbi {
    private static final String POS = "net/minecraft/core/world/pos/TilePosc";
    private static final String W = "Lnet/minecraft/core/world/World;";
    private static final String SRC = "Lnet/minecraft/core/world/WorldSource;";
    private static final String P = "L" + POS + ";";
    private static final String CAUSE = "Lnet/minecraft/core/enums/EnumDropCause;";
    private static final String TILE = "Lnet/minecraft/core/block/entity/TileEntity;";
    private static final String STACK = "Lnet/minecraft/core/item/ItemStack;";
    private static final String PLAYER = "Lnet/minecraft/core/entity/player/Player;";
    private static final String SIDE = "Lnet/minecraft/core/util/helper/Side;";
    private Legacy73BlockCallbackAbi() {}

    static boolean adapt(ClassNode c) {
        boolean changed = false;


        String old = "(" + SRC + "III)Lorg/joml/primitives/AABBd;";
        String modern = "(" + SRC + P + ")Lorg/joml/primitives/AABBdc;";
        if (has(c, "getCollisionBoundingBoxFromPool", old) && !has(c, "getCollisionAABB", modern)) {
            MethodNode method = method("getCollisionAABB", modern, 6);
            InsnList body = method.instructions;
            load(body, 0); load(body, 1); pos(body, 2);
            call(body, c, "getCollisionBoundingBoxFromPool", old);
            body.add(new InsnNode(Opcodes.ARETURN));
            c.methods.add(method);
            changed = true;
        }



        old = "(" + W + CAUSE + "IIII" + TILE + ")[" + STACK;
        modern = "(" + W + CAUSE + P + "I" + TILE + ")[" + STACK;
        if (has(c, "getBreakResult", old) && !has(c, "getBreakResult", modern)) {
            MethodNode method = method("getBreakResult", modern, 6);
            InsnList body = method.instructions;
            load(body, 0); load(body, 1); load(body, 2); pos(body, 3);
            body.add(new VarInsnNode(Opcodes.ILOAD, 4));
            load(body, 5);
            call(body, c, "getBreakResult", old);
            body.add(new InsnNode(Opcodes.ARETURN));
            c.methods.add(method);
            changed = true;
        }



        old = "(" + STACK + PLAYER + W + "III" + SIDE + "DD)Z";
        modern = "(" + STACK + PLAYER + W + P + SIDE + "DD)Z";
        if (has(c, "onBonemealUsed", old) && !has(c, "onBonemealUsed", modern)) {
            MethodNode method = method("onBonemealUsed", modern, 10);
            InsnList body = method.instructions;
            load(body, 0); load(body, 1); load(body, 2); load(body, 3); pos(body, 4);
            load(body, 5);
            body.add(new VarInsnNode(Opcodes.DLOAD, 6));
            body.add(new VarInsnNode(Opcodes.DLOAD, 8));
            call(body, c, "onBonemealUsed", old);
            body.add(new InsnNode(Opcodes.IRETURN));
            c.methods.add(method);
            changed = true;
        }
        return changed;
    }

    private static boolean has(ClassNode c, String name, String desc) {
        for (MethodNode m : c.methods)
            if (m.name.equals(name) && m.desc.equals(desc) && (m.access & Opcodes.ACC_STATIC) == 0) return true;
        return false;
    }

    private static MethodNode method(String name, String desc, int locals) {
        MethodNode node = new MethodNode(Opcodes.ACC_PUBLIC, name, desc, null, null);
        node.maxLocals = locals;
        node.maxStack = 14;
        return node;
    }

    private static void load(InsnList body, int i) { body.add(new VarInsnNode(Opcodes.ALOAD, i)); }
    private static void pos(InsnList body, int i) {
        for (String coord : new String[] {"x", "y", "z"}) {
            load(body, i);
            body.add(new MethodInsnNode(Opcodes.INVOKEINTERFACE, POS, coord, "()I", true));
        }
    }
    private static void call(InsnList body, ClassNode c, String name, String desc) {
        body.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL, c.name, name, desc, false));
    }
}
