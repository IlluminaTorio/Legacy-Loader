package com.legacybridge.bridge;

import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.ItemBucket;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.item.Items;
import net.minecraft.core.util.collection.NamespaceID;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.*;


public final class Legacy73BucketCalls {
    private static final String ITEMS = "net/minecraft/core/item/Items";
    private static final String ITEM = "net/minecraft/core/item/Item";
    private static final String STACK = "net/minecraft/core/item/ItemStack";
    private static final String OWNER = "com/legacybridge/bridge/Legacy73BucketCalls";
    private Legacy73BucketCalls() {}

    private static String stateName(String field) {
        return switch (field) {
            case "BUCKET", "BUCKET_EMPTY" -> "empty";
            case "BUCKET_WATER" -> "water";
            case "BUCKET_LAVA" -> "lava";
            case "BUCKET_MILK" -> "milk";
            default -> null;
        };
    }

    private static NamespaceID state(String name) {
        return switch (name) {
            case "empty" -> ItemBucket.STATE_EMPTY;
            case "water" -> ItemBucket.STATE_WATER;
            case "lava" -> ItemBucket.STATE_LAVA;
            case "milk" -> ItemBucket.STATE_MILK;
            default -> throw new IllegalArgumentException("Unmapped old bucket state: " + name);
        };
    }

    public static ItemStack stack(String name) {
        NamespaceID target = state(name);
        return ItemBucket.createItemStack(Items.BUCKET_IRON, target,
                        target.equals(ItemBucket.STATE_EMPTY) ? 0 : 1);
    }

    public static boolean matches(ItemStack stack, String name) {
        return stack != null && stack.getItem() instanceof ItemBucket
                        && state(name).equals(ItemBucket.getState(stack));
    }

    public static boolean useBucket(Player player, ItemStack result) {
        if (player == null || player.world == null || result == null
                        || !(result.getItem() instanceof ItemBucket)) return false;
        ItemStack held = player.inventory.getCurrentItem();
        if (held == null || !(held.getItem() instanceof ItemBucket)) return false;
        return ItemBucket.useBucket(held, player, player.world, ItemBucket.getState(result));
    }

    static boolean adapt(MethodNode method, AbstractInsnNode insn) {
        if (insn instanceof MethodInsnNode call && call.getOpcode() == Opcodes.INVOKESTATIC
                        && (call.owner.equals("net/minecraft/core/item/ItemBucketEmpty") || call.owner.equals("net/minecraft/core/item/ItemBucket"))
                        && call.name.equals("useBucket")
                        && call.desc.equals("(Lnet/minecraft/core/entity/player/Player;Lnet/minecraft/core/item/ItemStack;)Z")) {
            call.owner = OWNER;
            call.itf = false;
            return true;
        }
        if (!(insn instanceof FieldInsnNode field) || field.getOpcode() != Opcodes.GETSTATIC
                        || !field.owner.equals(ITEMS) || !field.desc.equals("L" + ITEM + ";")) return false;
        String oldState = stateName(field.name);
        if (oldState == null) return false;


        AbstractInsnNode prev = field.getPrevious(), next = field.getNext();
        if (prev != null && prev.getOpcode() == Opcodes.DUP
                        && prev.getPrevious() instanceof TypeInsnNode alloc
                        && alloc.getOpcode() == Opcodes.NEW && alloc.desc.equals(STACK)
                        && next instanceof MethodInsnNode ctor && ctor.getOpcode() == Opcodes.INVOKESPECIAL
                        && ctor.owner.equals(STACK) && ctor.name.equals("<init>") && ctor.desc.equals("(L"+ITEM+";)V")) {
            method.instructions.remove(alloc);
            method.instructions.remove(prev);
            method.instructions.set(field, new LdcInsnNode(oldState));
            method.instructions.set(ctor, new MethodInsnNode(Opcodes.INVOKESTATIC, OWNER,
                            "stack", "(Ljava/lang/String;)L"+STACK+";", false));
            return true;
        }



        if (prev instanceof FieldInsnNode id && id.getOpcode() == Opcodes.GETFIELD
                        && id.owner.equals(STACK) && id.name.equals("itemID") && id.desc.equals("I")
                        && next instanceof FieldInsnNode expected && expected.getOpcode() == Opcodes.GETFIELD
                        && expected.owner.equals(ITEM) && expected.name.equals("id") && expected.desc.equals("I")
                        && expected.getNext() instanceof JumpInsnNode jump
                        && (jump.getOpcode() == Opcodes.IF_ICMPEQ || jump.getOpcode() == Opcodes.IF_ICMPNE)) {
            method.instructions.remove(id);
            method.instructions.set(field, new LdcInsnNode(oldState));
            method.instructions.set(expected, new MethodInsnNode(Opcodes.INVOKESTATIC, OWNER,
                            "matches", "(L"+STACK+";Ljava/lang/String;)Z", false));
            jump.setOpcode(jump.getOpcode() == Opcodes.IF_ICMPEQ ? Opcodes.IFNE : Opcodes.IFEQ);
            return true;
        }
        return false;
    }
}
