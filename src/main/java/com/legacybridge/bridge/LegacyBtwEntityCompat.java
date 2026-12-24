  
                             
   
package com.legacybridge.bridge;

import com.legacybridge.bridge.LegacyEngineBridge;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.EntityItem;
import net.minecraft.core.world.World;
import net.minecraft.core.world.WorldSource;
import net.minecraft.core.world.pos.TilePosc;
import net.minecraft.src.Block;
import org.joml.primitives.AABBd;
import org.joml.primitives.AABBdc;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.IntInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.VarInsnNode;

public final class LegacyBtwEntityCompat {
    private static final String WORLD = "net/minecraft/core/world/World";

    private LegacyBtwEntityCompat() {
    }

    public static void playPulleySound(TileEntity tileEntity, String string, float f, float f2, float f3, float f4, float f5) {
        LegacyEngineBridge.playSoundEffect(LegacyEngineBridge.getTEWorld(tileEntity), f, f2, f3, string, f4, f5);
    }

    public static AABBdc hopperCollision(Block block, WorldSource worldSource, TilePosc tilePosc) {
        if (worldSource instanceof World) {
            return block.getCollisionBoundingBoxFromPool((World)worldSource, tilePosc.x(), tilePosc.y(), tilePosc.z());
        }
        double d = tilePosc.x();
        double d2 = tilePosc.y();
        double d3 = tilePosc.z();
        double d4 = (worldSource.getBlockData(tilePosc) & 8) != 0 ? 0.99 : 0.5;
        return new AABBd(d, d2, d3, d + 1.0, d2 + d4, d3 + 1.0);
    }

    public static boolean hopperPushes(Block block, WorldSource worldSource, TilePosc tilePosc, Class<? extends Entity> clazz) {
        return !EntityItem.class.isAssignableFrom(clazz) && block.suffocatesEntities(worldSource, tilePosc, clazz);
    }

    public static byte[] remap(byte[] byArray) {
        ClassReader classReader = new ClassReader(byArray);
        String string = classReader.getClassName();
        boolean bl = "FCEntityWindMill".equals(string);
        boolean bl2 = "FCUtils".equals(string);
        boolean bl3 = "FCEntityWaterWheel".equals(string);
        boolean bl4 = "FCEntityMovingAnchor".equals(string) || "FCEntityMovingPlatform".equals(string);
        boolean bl5 = "FCTileEntityPulley".equals(string);
        boolean bl6 = "FCBlockHopper".equals(string);
        if (!(bl2 || bl || bl3 || bl4 || bl5 || bl6)) {
            return byArray;
        }
        ClassNode classNode = new ClassNode();
        classReader.accept(classNode, 0);
        boolean bl7 = false;
        for (MethodNode object2 : classNode.methods) {
            Object abstractInsnNodeArray;
            AbstractInsnNode abstractInsnNode7;
            if (bl5 && "()Z".equals(object2.desc) && ("AttemptToDispenseRope".equals(object2.name) || "AttemptToRetractRope".equals(object2.name))) {
                abstractInsnNode7 = null;
                AbstractInsnNode insnList = null;
                AbstractInsnNode n = null;
                AbstractInsnNode[] abstractInsnNodeArray2 = object2.instructions.toArray();
                int n2 = abstractInsnNodeArray2.length;
                int methodInsnNode = 0;
                while (methodInsnNode < n2) {
                    AbstractInsnNode abstractInsnNode;
                    abstractInsnNodeArray = abstractInsnNodeArray2[methodInsnNode];
                    if (abstractInsnNodeArray instanceof MethodInsnNode) {
                        MethodInsnNode soundCall = (MethodInsnNode)abstractInsnNodeArray;
                        if ("net/minecraft/src/ModLoader".equals(soundCall.owner) && "getMinecraftInstance".equals(soundCall.name) && "()Lnet/minecraft/client/Minecraft;".equals(soundCall.desc)) {
                            abstractInsnNode7 = soundCall;
                        }
                        if ("net/minecraft/src/SoundManager".equals(soundCall.owner) && "playSound".equals(soundCall.name) && "(Ljava/lang/String;FFFFF)V".equals(soundCall.desc)) {
                            n = soundCall;
                        }
                    } else if (abstractInsnNodeArray instanceof FieldInsnNode) {
                        abstractInsnNode = (FieldInsnNode)abstractInsnNodeArray;
                        if ("net/minecraft/client/Minecraft".equals(((FieldInsnNode)abstractInsnNode).owner) && "Lnet/minecraft/src/SoundManager;".equals(((FieldInsnNode)abstractInsnNode).desc)) {
                            insnList = abstractInsnNode;
                        }
                    }
                    ++methodInsnNode;
                }
                if (abstractInsnNode7 != null && insnList != null && n != null && abstractInsnNode7.getNext() == insnList) {
                    object2.instructions.set(abstractInsnNode7, new VarInsnNode(25, 0));
                    object2.instructions.remove(insnList);
                    object2.instructions.set(n, new MethodInsnNode(184, "com/legacybridge/bridge/LegacyBtwEntityCompat", "playPulleySound", "(Lnet/minecraft/core/block/entity/TileEntity;Ljava/lang/String;FFFFF)V", false));
                    bl7 = true;
                }
            }
            if (bl3 && "getEffectiveFlowDecay".equals(object2.name) && "(Lnet/minecraft/src/Block;Lnet/minecraft/src/IBlockAccess;III)I".equals(object2.desc)) {
                abstractInsnNodeArray = object2.instructions.toArray();
                int n = ((AbstractInsnNode[])abstractInsnNodeArray).length;
                int n5 = 0;
                while (n5 < n) {
                    abstractInsnNode7 = ((AbstractInsnNode[])abstractInsnNodeArray)[n5];
                    if (abstractInsnNode7 instanceof FieldInsnNode && abstractInsnNode7.getOpcode() == 180) {
                        FieldInsnNode fieldInsnNode = (FieldInsnNode)abstractInsnNode7;
                        if ("net/minecraft/src/Block".equals(fieldInsnNode.owner) && "blockMaterial".equals(fieldInsnNode.name) && "Lnet/minecraft/src/Material;".equals(fieldInsnNode.desc)) {
                            object2.instructions.insertBefore(abstractInsnNode7, new InsnNode(87));
                            object2.instructions.set(abstractInsnNode7, new FieldInsnNode(178, "net/minecraft/src/Material", "water", "Lnet/minecraft/src/Material;"));
                            bl7 = true;
                        }
                    }
                    ++n5;
                }
            }
            if (bl2 && "IsBlockBeingPrecipitatedOn".equals(object2.name) && "(Lnet/minecraft/core/world/World;III)Z".equals(object2.desc)) {
                boolean n = false;
                AbstractInsnNode[] abstractInsnNodeArray3 = object2.instructions.toArray();
                int n3 = abstractInsnNodeArray3.length;
                int n7 = 0;
                while (n7 < n3) {
                    AbstractInsnNode n6 = abstractInsnNodeArray3[n7];
                    if (n6 instanceof MethodInsnNode) {
                        MethodInsnNode methodInsnNode = (MethodInsnNode)n6;
                        if (WORLD.equals(methodInsnNode.owner) && "isRaining".equals(methodInsnNode.name) && "()Z".equals(methodInsnNode.desc)) {
                            n = true;
                        }
                    }
                    ++n7;
                }
                if (!n) continue;
                InsnList methodNode2 = new InsnList();
                methodNode2.add(new VarInsnNode(25, 0));
                n7 = 1;
                while (n7 < 4) {
                    methodNode2.add(new VarInsnNode(21, n7));
                    ++n7;
                }
                methodNode2.add(new MethodInsnNode(182, WORLD, "canBlockBeRainedOn", "(III)Z", false));
                methodNode2.add(new InsnNode(172));
                object2.instructions = methodNode2;
                object2.tryCatchBlocks.clear();
                object2.localVariables = null;
                object2.maxStack = 4;
                object2.maxLocals = 4;
                bl7 = true;
            }
            if (bl && "ComputeRotation".equals(object2.name) && "(III)F".equals(object2.desc)) {
                AbstractInsnNode[] abstractInsnNodeArray4 = object2.instructions.toArray();
                int n = abstractInsnNodeArray4.length;
                int n4 = 0;
                while (n4 < n) {
                    AbstractInsnNode string2 = abstractInsnNodeArray4[n4];
                    if (string2 instanceof IntInsnNode && string2.getOpcode() == 17 && ((IntInsnNode)string2).operand == 128) {
                        object2.instructions.set(string2, new VarInsnNode(21, 2));
                        bl7 = true;
                    }
                    ++n4;
                }
            }
            if ((bl2 || !"<init>".equals(object2.name) || !object2.desc.startsWith("(Lnet/minecraft/core/world/World;DDD")) && (!bl4 || !"MoveEntityInternal".equals(object2.name) || !"(DDD)V".equals(object2.desc))) continue;
            AbstractInsnNode[] abstractInsnNodeArray5 = object2.instructions.toArray();
            int n = abstractInsnNodeArray5.length;
            int n5 = 0;
            while (n5 < n) {
                MethodInsnNode methodInsnNode;
                AbstractInsnNode abstractInsnNode = abstractInsnNodeArray5[n5];
                if (abstractInsnNode instanceof MethodInsnNode && (methodInsnNode = (MethodInsnNode)abstractInsnNode).getOpcode() == 182 && string.equals(methodInsnNode.owner) && "push".equals(methodInsnNode.name) && "(DDD)V".equals(methodInsnNode.desc)) {
                    methodInsnNode.name = "setPos";
                    bl7 = true;
                }
                ++n5;
            }
        }
        if (bl6) {
            String string2 = "(Lnet/minecraft/core/world/WorldSource;Lnet/minecraft/core/world/pos/TilePosc;)Lorg/joml/primitives/AABBdc;";
            MethodNode methodNode = new MethodNode(1, "getCollisionAABB", string2, null, null);
            int n = 0;
            while (n < 3) {
                methodNode.instructions.add(new VarInsnNode(25, n));
                ++n;
            }
            methodNode.instructions.add(new MethodInsnNode(184, "com/legacybridge/bridge/LegacyBtwEntityCompat", "hopperCollision", "(Lnet/minecraft/src/Block;" + string2.substring(1), false));
            methodNode.instructions.add(new InsnNode(176));
            methodNode.maxStack = 3;
            methodNode.maxLocals = 3;
            classNode.methods.add(methodNode);
            String string3 = "(Lnet/minecraft/core/world/WorldSource;Lnet/minecraft/core/world/pos/TilePosc;Ljava/lang/Class;)Z";
            MethodNode methodNode2 = new MethodNode(1, "pushesEntities", string3, null, null);
            int n6 = 0;
            while (n6 < 4) {
                methodNode2.instructions.add(new VarInsnNode(25, n6));
                ++n6;
            }
            methodNode2.instructions.add(new MethodInsnNode(184, "com/legacybridge/bridge/LegacyBtwEntityCompat", "hopperPushes", "(Lnet/minecraft/src/Block;" + string3.substring(1), false));
            methodNode2.instructions.add(new InsnNode(172));
            methodNode2.maxStack = 4;
            methodNode2.maxLocals = 4;
            classNode.methods.add(methodNode2);
            bl7 = true;
        }
        if (!bl7) {
            return byArray;
        }
        ClassWriter classWriter = new ClassWriter(classReader, 0);
        classNode.accept(classWriter);
        return classWriter.toByteArray();
    }
}

