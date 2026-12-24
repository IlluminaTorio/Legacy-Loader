  
                             
   
package com.legacybridge;

import com.legacybridge.LegacyBiomeResolver;
import java.util.Locale;
import net.minecraft.core.world.World;
import net.minecraft.src.BiomeGenBase;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.VarInsnNode;

public final class LegacyMillenaireBiome
implements Opcodes {
    private static final String WORLD = "net/minecraft/core/world/World";
    private static final String MANAGER = "net/minecraft/src/WorldChunkManager";

    private LegacyMillenaireBiome() {
    }

    public static String biomeName(World world, int n, int n2) {
        BiomeGenBase biomeGenBase = LegacyBiomeResolver.shimFor(world.getBiomeProvider().getBiome(n, 0, n2));
        if (biomeGenBase == null || biomeGenBase.biomeName == null) {
            return "";
        }
        String string = biomeGenBase.biomeName.toLowerCase(Locale.ROOT);
        return "seasonalforest".equals(string) ? "seasonal forest" : string;
    }

    static byte[] remap(byte[] byArray) {
        ClassReader classReader = new ClassReader(byArray);
        if (!classReader.getClassName().equals("MLWorldGenVillage")) {
            return byArray;
        }
        ClassNode classNode = new ClassNode();
        classReader.accept(classNode, 0);
        for (MethodNode methodNode : classNode.methods) {
            if (!methodNode.name.equals("testLocation")) continue;
            AbstractInsnNode[] abstractInsnNodeArray = methodNode.instructions.toArray();
            int n = abstractInsnNodeArray.length;
            int n2 = 0;
            while (n2 < n) {
                AbstractInsnNode abstractInsnNode = abstractInsnNodeArray[n2];
                if (abstractInsnNode instanceof MethodInsnNode) {
                    MethodInsnNode methodInsnNode = (MethodInsnNode)abstractInsnNode;
                    if (methodInsnNode.owner.equals("com/legacybridge/bridge/LegacyEngineBridge") && methodInsnNode.name.equals("getWorldChunkManager") && methodInsnNode.desc.equals("(Lnet/minecraft/core/world/World;)Lnet/minecraft/src/WorldChunkManager;")) {
                        AbstractInsnNode abstractInsnNode2;
                        AbstractInsnNode abstractInsnNode3 = methodInsnNode.getNext();
                        AbstractInsnNode abstractInsnNode4 = abstractInsnNode3 == null ? null : abstractInsnNode3.getNext();
                        AbstractInsnNode abstractInsnNode5 = abstractInsnNode4 == null ? null : abstractInsnNode4.getNext();
                        AbstractInsnNode abstractInsnNode6 = abstractInsnNode2 = abstractInsnNode5 == null ? null : abstractInsnNode5.getNext();
                        if (abstractInsnNode3 instanceof VarInsnNode && abstractInsnNode3.getOpcode() == 21 && abstractInsnNode4 instanceof VarInsnNode && abstractInsnNode4.getOpcode() == 21 && abstractInsnNode5 instanceof MethodInsnNode && abstractInsnNode2 instanceof FieldInsnNode) {
                            MethodInsnNode methodInsnNode2 = (MethodInsnNode)abstractInsnNode5;
                            FieldInsnNode fieldInsnNode = (FieldInsnNode)abstractInsnNode2;
                            if (methodInsnNode2.owner.equals(MANAGER) && methodInsnNode2.name.equals("getBiomeGenAt") && methodInsnNode2.desc.equals("(II)Lnet/minecraft/src/BiomeGenBase;") && fieldInsnNode.owner.equals("net/minecraft/src/BiomeGenBase") && fieldInsnNode.name.equals("biomeName") && fieldInsnNode.getOpcode() == 180 && fieldInsnNode.desc.equals("Ljava/lang/String;")) {
                                methodNode.instructions.remove(methodInsnNode);
                                methodNode.instructions.remove(abstractInsnNode5);
                                methodNode.instructions.set(abstractInsnNode2, new MethodInsnNode(184, "com/legacybridge/LegacyMillenaireBiome", "biomeName", "(Lnet/minecraft/core/world/World;II)Ljava/lang/String;", false));
                                ClassWriter classWriter = new ClassWriter(classReader, 1);
                                classNode.accept(classWriter);
                                return classWriter.toByteArray();
                            }
                        }
                    }
                }
                ++n2;
            }
        }
        return byArray;
    }
}

