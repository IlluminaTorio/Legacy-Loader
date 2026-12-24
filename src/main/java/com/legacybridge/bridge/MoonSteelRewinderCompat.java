package com.legacybridge.bridge;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.VarInsnNode;
import org.objectweb.asm.tree.TypeInsnNode;
import net.minecraft.core.entity.player.Player;

public final class MoonSteelRewinderCompat {
    private static final String MOON = "useless/moonsteel/block/";
    private static final String PARENT_MODEL = "net/minecraft/client/render/block/model/BlockModelHorizontalRotation";
    private static final String TILE_BASE = "net/minecraft/core/block/entity/TileEntity";
    private static final String TEXTURE_HEAD = "(Lnet/minecraft/core/world/WorldSource;";
    private static final String TEXTURE_TAIL =
            "Lnet/minecraft/core/util/helper/Side;)Lnet/minecraft/client/render/texture/stitcher/IconCoordinate;";
    private static final String OLD_TEXTURE = TEXTURE_HEAD + "III" + TEXTURE_TAIL;
    private static final String NEW_TEXTURE = TEXTURE_HEAD + "Lnet/minecraft/core/world/pos/TilePosc;" + TEXTURE_TAIL;
    private static final String SIDE = "net/minecraft/core/util/helper/Side";
    private static final String POS = "net/minecraft/core/world/pos/TilePos";
    private static final String NBT = "(Lcom/mojang/nbt/tags/CompoundTag;)V";

    private MoonSteelRewinderCompat() {}

    static byte[] repair(String entry, byte[] bytes) {
        boolean isModel = entry.equals(MOON + "BlockModelStellarRewinder.class");
        if (entry.equals("useless/moonsteel/item/ItemConnectedStar.class")) return repairConnectedStar(bytes);
        if (!isModel && !entry.equals(MOON + "TileEntityStellarRewinder.class")) return bytes;

        ClassNode node = new ClassNode();
        new ClassReader(bytes).accept(node, 0);
        if (!(isModel ? PARENT_MODEL : TILE_BASE).equals(node.superName)) return bytes;

        boolean changed = false;
        for (MethodNode method : node.methods) {
            if (isModel && "getBlockTexture".equals(method.name) && NEW_TEXTURE.equals(method.desc)) {
                changed |= repairModel(method);
            } else if (!isModel) {
                if (NBT.equals(method.desc)) {
                    if ("readAdditionalData".equals(method.name)) changed |= removeNbtPrefix(method, "readFromNBT");
                    if ("writeAdditionalData".equals(method.name)) changed |= removeNbtPrefix(method, "writeToNBT");
                }
                changed |= repairTileMembers(node.name, method);
            }
        }
        if (!changed) return bytes;

        ClassWriter writer = new ClassWriter(0);
        node.accept(writer);
        return writer.toByteArray();
    }

    private static byte[] repairConnectedStar(byte[] bytes) {
        ClassNode node = new ClassNode();
        new ClassReader(bytes).accept(node, 0);
        String teleporter = "useless/moonsteel/interfaces/ITeleporter";
        boolean changed = false;
        for (MethodNode method : node.methods) {
            if (!"onUse".equals(method.name) || !method.desc.endsWith("Lnet/minecraft/core/entity/player/Player;)Lnet/minecraft/core/item/ItemStack;")) continue;
            TypeInsnNode cast = null;
            MethodInsnNode transfer = null;
            for (AbstractInsnNode insn : method.instructions.toArray()) {
                if (insn.getOpcode() == Opcodes.CHECKCAST && teleporter.equals(((TypeInsnNode) insn).desc)) {
                    cast = (TypeInsnNode) insn;
                } else if (insn instanceof MethodInsnNode) {
                    MethodInsnNode call = (MethodInsnNode) insn;
                    if (teleporter.equals(call.owner) && "moonsteel$teleport".equals(call.name) && "(DDD)V".equals(call.desc)) transfer = call;
                    if (SIDE.equals(call.owner) && "()I".equals(call.desc)) {
                        if ("getOffsetX".equals(call.name)) { call.name = "offsetX"; changed = true; }
                        if ("getOffsetY".equals(call.name)) { call.name = "offsetY"; changed = true; }
                        if ("getOffsetZ".equals(call.name)) { call.name = "offsetZ"; changed = true; }
                    }
                }
            }
            if (cast != null && transfer != null) {
                method.instructions.remove(cast);
                method.instructions.set(transfer, new MethodInsnNode(Opcodes.INVOKESTATIC,
                        "com/legacybridge/bridge/MoonSteelRewinderCompat", "teleport",
                        "(Lnet/minecraft/core/entity/player/Player;DDD)V", false));
                changed = true;
            }
        }
        if (!changed) return bytes;
        ClassWriter writer = new ClassWriter(0);
        node.accept(writer);
        return writer.toByteArray();
    }

    public static void teleport(Player player, double x, double y, double z) {
        if (player.world.isClientSide) return;
        if (player instanceof Enchanting73Network.Window) {
            Enchanting73Network.teleport(player, x, y, z);
        } else {
            player.moveTo(x, y, z, player.yRot, player.xRot);
        }
    }

    private static boolean repairModel(MethodNode method) {
        for (AbstractInsnNode n : method.instructions.toArray()) {
            if (!special(n, PARENT_MODEL, "getBlockTexture", OLD_TEXTURE)) continue;
            AbstractInsnNode side = n.getPrevious();
            AbstractInsnNode z = previous(side);
            AbstractInsnNode y = previous(z);
            AbstractInsnNode x = previous(y);
            AbstractInsnNode world = previous(x);
            AbstractInsnNode self = previous(world);
            if (!local(self, Opcodes.ALOAD, 0) || !local(world, Opcodes.ALOAD, 1)
                    || !local(x, Opcodes.ILOAD, 4) || !local(y, Opcodes.ILOAD, 5)
                    || !local(z, Opcodes.ILOAD, 6) || !local(side, Opcodes.ALOAD, 3)) continue;

            method.instructions.set(x, new VarInsnNode(Opcodes.ALOAD, 2));
            method.instructions.remove(y);
            method.instructions.remove(z);
            ((MethodInsnNode) n).desc = NEW_TEXTURE;
            return true;
        }
        return false;
    }

    private static AbstractInsnNode previous(AbstractInsnNode n) {
        return n == null ? null : n.getPrevious();
    }

    private static boolean repairTileMembers(String owner, MethodNode method) {
        boolean changed = false;
        for (AbstractInsnNode n : method.instructions.toArray()) {
            if (n instanceof FieldInsnNode && n.getOpcode() == Opcodes.GETFIELD) {
                FieldInsnNode field = (FieldInsnNode) n;
                if ((owner.equals(field.owner) || TILE_BASE.equals(field.owner)) && "I".equals(field.desc)
                        && ("x".equals(field.name) || "y".equals(field.name) || "z".equals(field.name))) {
                    method.instructions.insertBefore(field, new FieldInsnNode(Opcodes.GETFIELD, TILE_BASE, "tilePos",
                            "L" + POS + ";"));
                    field.owner = POS;
                    changed = true;
                }
            } else if (n instanceof MethodInsnNode) {
                MethodInsnNode call = (MethodInsnNode) n;
                if (!SIDE.equals(call.owner)) continue;
                if (call.getOpcode() == Opcodes.INVOKEVIRTUAL && "getId".equals(call.name) && "()I".equals(call.desc)) {
                    method.instructions.set(call, new FieldInsnNode(Opcodes.GETFIELD, SIDE, "id", "I"));
                    changed = true;
                } else if (call.getOpcode() == Opcodes.INVOKESTATIC && "getSideById".equals(call.name)
                        && ("(I)L" + SIDE + ";").equals(call.desc)) {
                    call.name = "fromId";
                    changed = true;
                }
            }
        }
        return changed;
    }

    private static boolean removeNbtPrefix(MethodNode method, String oldName) {
        AbstractInsnNode self = method.instructions.getFirst();
        while (self != null && self.getOpcode() < 0) self = self.getNext();
        if (!local(self, Opcodes.ALOAD, 0)) return false;
        AbstractInsnNode tag = self.getNext();
        if (!local(tag, Opcodes.ALOAD, 1)) return false;
        AbstractInsnNode call = tag.getNext();
        if (!special(call, TILE_BASE, oldName, NBT)) return false;

        method.instructions.remove(self);
        method.instructions.remove(tag);
        method.instructions.remove(call);
        return true;
    }

    private static boolean local(AbstractInsnNode n, int opcode, int slot) {
        return n instanceof VarInsnNode && n.getOpcode() == opcode && ((VarInsnNode) n).var == slot;
    }

    private static boolean special(AbstractInsnNode n, String owner, String name, String descriptor) {
        if (!(n instanceof MethodInsnNode) || n.getOpcode() != Opcodes.INVOKESPECIAL) return false;
        MethodInsnNode call = (MethodInsnNode) n;
        return owner.equals(call.owner) && name.equals(call.name) && descriptor.equals(call.desc);
    }
}
