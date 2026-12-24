package com.legacybridge.bridge;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.TypeInsnNode;
import java.lang.reflect.Method;
import com.legacybridge.Logger;

public final class Enchanting73Compat {
    private static final String ROOT = "googy/betterwithenchanting/";
    private static final String ENTRY = ROOT + "BetterWithEnchanting.class";
    private static final String TABLE = ROOT + "block/entity/TileEntityEnchantmentTable";
    private static final String TILE = "net/minecraft/core/block/entity/TileEntity";
    private static final String POS = "net/minecraft/core/world/pos/TilePos";
    private static final String PLAYER_HOOK = ROOT + "interfaces/mixins/IEntityPlayer";
    private static final String BLOCK = ROOT + "block/BlockEnchantmentTable";
    private static final String GUI = ROOT + "gui/GuiEnchantmentTable";
    private static final String FONT = "net/minecraft/client/render/font/Font";
    private static final String RENDERER = "Lnet/minecraft/client/render/font/FontRenderer;";
    private static final String TEXT = "com/legacybridge/client/Enchanting73Text";
    private static final String MODELS = "turniplabs/halplibe/util/ModelEntrypoint";

    private Enchanting73Compat() {}

    static byte[] adapt(String entry, byte[] bytes, boolean server) {
        if (!entry.startsWith(ROOT)) return bytes;
        ClassNode node = new ClassNode(Opcodes.ASM9);
        new ClassReader(bytes).accept(node, 0);
        boolean changed = false;
        if (server && ENTRY.equals(entry) && node.interfaces.remove(MODELS)) {
            node.methods.removeIf(method -> method.name.startsWith("init")
                    && method.desc.contains("Lnet/minecraft/client/render/"));
            changed = true;
        }
        for (MethodNode method : node.methods) {
            if ((ROOT + "inventory/ContainerEnchantmentTable").equals(node.name)
                    && ("getMoveSlots".equals(method.name) || "getTargetSlots".equals(method.name))
                    && method.desc.endsWith(")Ljava/util/List;")) {
                AbstractInsnNode last = method.instructions.getLast();
                while (last != null && last.getOpcode() < 0) last = last.getPrevious();
                AbstractInsnNode value = previousInstruction(last);
                if (last != null && last.getOpcode() == Opcodes.ARETURN && value != null
                        && value.getOpcode() == Opcodes.ACONST_NULL && previousInstruction(value) == null) {
                    method.desc = method.desc.substring(0, method.desc.indexOf(')') + 1) + "Lit/unimi/dsi/fastutil/ints/IntList;";
                    method.signature = null;
                    changed = true;
                }
            }
            for (AbstractInsnNode insn : method.instructions.toArray()) {
                if (BLOCK.equals(node.name) && insn instanceof MethodInsnNode) {
                    MethodInsnNode call = (MethodInsnNode) insn;
                    if (call.getOpcode() == Opcodes.INVOKEINTERFACE && PLAYER_HOOK.equals(call.owner)
                            && "displayGUIEnchantmentTable".equals(call.name)
                            && ("(L" + TABLE + ";)V").equals(call.desc)) {
                        AbstractInsnNode argument = previousInstruction(insn);
                        AbstractInsnNode cast = previousInstruction(argument);
                        if (argument != null && argument.getOpcode() == Opcodes.ALOAD
                                && cast instanceof TypeInsnNode && cast.getOpcode() == Opcodes.CHECKCAST
                                && PLAYER_HOOK.equals(((TypeInsnNode) cast).desc)) {
                            method.instructions.remove(cast);
                            method.instructions.set(insn, new MethodInsnNode(Opcodes.INVOKESTATIC,
                                    "com/legacybridge/bridge/Enchanting73Compat", "interact",
                                    "(Ljava/lang/Object;Ljava/lang/Object;)V", false));
                            changed = true;
                        }
                    }
                }
                if (!server && GUI.equals(node.name) && insn instanceof MethodInsnNode) {
                    MethodInsnNode call = (MethodInsnNode) insn;
                    MethodInsnNode replacement = null;
                    if (call.getOpcode() == Opcodes.INVOKESPECIAL && (ROOT + "network/packet/PacketEnchantItem").equals(call.owner)
                            && "<init>".equals(call.name) && "(II)V".equals(call.desc)) {
                        AbstractInsnNode start = previousInstruction(insn);
                        while (start != null && !(start instanceof TypeInsnNode && start.getOpcode() == Opcodes.NEW)) {
                            start = previousInstruction(start);
                        }
                        AbstractInsnNode dup = start == null ? null : start.getNext();
                        if (start instanceof TypeInsnNode && (ROOT + "network/packet/PacketEnchantItem").equals(((TypeInsnNode) start).desc)
                                && dup != null && dup.getOpcode() == Opcodes.DUP) {
                            method.instructions.remove(dup);
                            method.instructions.remove(start);
                            replacement = new MethodInsnNode(Opcodes.INVOKESTATIC,
                                    "com/legacybridge/client/Enchanting73Client", "select",
                                    "(II)Lnet/minecraft/core/net/packet/Packet;", false);
                        }
                    } else if ("org/lwjgl/opengl/GL11".equals(call.owner) && "glColor4f".equals(call.name)
                            && "(FFFF)V".equals(call.desc)) {
                        call.owner = "com/legacybridge/gl/LegacyGL11";
                        changed = true;
                    } else if (FONT.equals(call.owner) && "getStringWidth".equals(call.name)
                            && "(Ljava/lang/String;)I".equals(call.desc)) {
                        replacement = new MethodInsnNode(Opcodes.INVOKESTATIC, TEXT, "width",
                                "(" + RENDERER + "Ljava/lang/String;)I", false);
                    } else if (FONT.equals(call.owner) && "drawStringWithShadow".equals(call.name)
                            && "(Ljava/lang/String;III)V".equals(call.desc)) {
                        replacement = new MethodInsnNode(Opcodes.INVOKESTATIC, TEXT, "shadow",
                                "(" + RENDERER + "Ljava/lang/String;III)V", false);
                    }
                    if (replacement != null) {
                        method.instructions.set(insn, replacement);
                        changed = true;
                    }
                }
                if (insn instanceof FieldInsnNode) {
                    FieldInsnNode field = (FieldInsnNode) insn;
                    if (!server && GUI.equals(node.name) && field.getOpcode() == Opcodes.GETFIELD) {
                        if ("net/minecraft/client/Minecraft".equals(field.owner) && "font".equals(field.name)
                                && ("L" + FONT + ";").equals(field.desc)) {
                            field.desc = RENDERER;
                            changed = true;
                        } else if (FONT.equals(field.owner) && "fontHeight".equals(field.name)
                                && "I".equals(field.desc)) {
                            method.instructions.set(insn, new MethodInsnNode(Opcodes.INVOKESTATIC,
                                    TEXT, "height", "(" + RENDERER + ")I", false));
                            changed = true;
                        }
                    }
                    if (field.getOpcode() == Opcodes.GETFIELD && TABLE.equals(field.owner)
                            && "I".equals(field.desc) && ("x".equals(field.name)
                                    || "y".equals(field.name) || "z".equals(field.name))) {
                        InsnList replacement = new InsnList();
                        replacement.add(new FieldInsnNode(Opcodes.GETFIELD, TILE, "tilePos", "L" + POS + ";"));
                        replacement.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL, POS, field.name, "()I", false));
                        method.instructions.insertBefore(insn, replacement);
                        method.instructions.remove(insn);
                        changed = true;
                    } else if (field.getOpcode() == Opcodes.GETSTATIC && "creative".equals(field.name)
                            && "net/minecraft/core/player/gamemode/Gamemode".equals(field.owner)
                            && ("L" + field.owner + ";").equals(field.desc)) {
                        field.owner = "net/minecraft/core/player/gamemode/Gamemodes";
                        field.name = "CREATIVE";
                        changed = true;
                    }
                }
                if (TABLE.equals(node.name) && insn instanceof MethodInsnNode) {
                    MethodInsnNode call = (MethodInsnNode) insn;
                    if (call.getOpcode() == Opcodes.INVOKESPECIAL && TILE.equals(call.owner)
                            && "(Lcom/mojang/nbt/tags/CompoundTag;)V".equals(call.desc)
                            && (("readAdditionalData".equals(method.name) && "readFromNBT".equals(call.name))
                                || ("writeAdditionalData".equals(method.name) && "writeToNBT".equals(call.name)))) {
                                                                                                          
                        method.instructions.set(insn, new InsnNode(Opcodes.POP2));
                        changed = true;
                    }
                }
            }
        }
        if (!changed) return bytes;
        ClassWriter writer = new ClassWriter(0);
        node.accept(writer);
        return writer.toByteArray();
    }

    private static AbstractInsnNode previousInstruction(AbstractInsnNode value) {
        if (value == null) return null;
        do { value = value.getPrevious(); }
        while (value != null && value.getOpcode() < 0);
        return value;
    }

    public static void interact(Object player, Object table) {
        if (player instanceof Enchanting73Network.Window) {
            Enchanting73Network.open(player, table);
            return;
        }
        openLocalTable(player, table);
    }

    private static void openLocalTable(Object player, Object table) {
        if (player == null || table == null) return;
        try {
            ClassLoader loader = player.getClass().getClassLoader();
            Class<?> tile = Class.forName(TABLE.replace('/', '.'), false, loader);
            Class<?> hook = Class.forName(PLAYER_HOOK.replace('/', '.'), false, loader);
            if (hook.isInstance(player)) {
                hook.getMethod("displayGUIEnchantmentTable", tile).invoke(player, table);
                return;
            }
            Class<?> local = Class.forName("net.minecraft.client.entity.player.PlayerLocal", false, loader);
            if (!local.isInstance(player)) return;
            Class<?> mcType = Class.forName("net.minecraft.client.Minecraft", false, loader);
            Object mc = mcType.getMethod("getMinecraft").invoke(null);
            if (mcType.getField("thePlayer").get(mc) != player) return;
            Class<?> inventory = Class.forName("net.minecraft.core.player.inventory.container.ContainerInventory", false, loader);
            Class<?> gui = Class.forName("googy.betterwithenchanting.gui.GuiEnchantmentTable", true, loader);
            Object screen = gui.getConstructor(inventory, tile).newInstance(local.getField("inventory").get(player), table);
            Class<?> screenType = Class.forName("net.minecraft.client.gui.Screen", false, loader);
            Method display = mcType.getMethod("displayScreen", screenType);
            display.invoke(mc, screen);
        } catch (ReflectiveOperationException | LinkageError e) {
            Logger.warn("[bta73] Better With Enchanting table could not open: " + e);
        }
    }
}
