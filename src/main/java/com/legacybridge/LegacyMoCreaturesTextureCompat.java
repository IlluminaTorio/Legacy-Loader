package com.legacybridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;





public final class LegacyMoCreaturesTextureCompat {
    private LegacyMoCreaturesTextureCompat() {}

    private static final java.util.Map<String, String> ORIGINAL = java.util.Map.ofEntries(
            java.util.Map.entry("EntityBear", "4f34d4a0195282b0cde29e7b6452e023ba97dade7cd242f96183436234ecca29"),
            java.util.Map.entry("EntityBigCat", "195a60bb5d5f46d6f37683e96724bebb0ff5169cab09d33fdd962e96af0f70b1"),
            java.util.Map.entry("EntityBird", "fce14a3eef924497f4781c0e3564a3cd747254d4a3a0704f99a130fe45bf8b09"),
            java.util.Map.entry("EntityBoar", "bccf80af72fcfd1d73ef72bf29335fba2fc38b486917ba189e453fa418a29e65"),
            java.util.Map.entry("EntityBunny", "c170ef5ad3ccdbe078aa6513811f2a3d09345486ab76482012e1cd641bc48d33"),
            java.util.Map.entry("EntityCaveOgre", "066a92bb5252e43957907e10aa9a5a00646eb28cb1e18f53d9faddc2f999939e"),
            java.util.Map.entry("EntityDeer", "2db3c89cba7d63ba26df46e1686f09ec54c7aceae6276093706cba244dbf507e"),
            java.util.Map.entry("EntityDolphin", "679d680e291f5fef9a753decea0f61eb8470d45c6f8e4b63c44686d4cdd3d74b"),
            java.util.Map.entry("EntityDuck", "0e99fbd1738715d21ce3a26f9c25a061ba185a3c54cd11fd5aed98bf1ae14009"),
            java.util.Map.entry("EntityFireOgre", "814cc90a30e74d070fb7f5ce83640234112db20be742becbf9fd23c8dfe45b6c"),
            java.util.Map.entry("EntityFishy", "050bf86fa097b430a1bfcc88839bbab1979be208bcb9b732fea5cdb82c9491ba"),
            java.util.Map.entry("EntityFishyEgg", "e4166c3f8064d20203aa4df9cccd59c9b581711ecc54b339c68ab9838434c7f0"),
            java.util.Map.entry("EntityFlameWraith", "b19414f233d68a6ede454afa359743cbf6c7a30b9b991a7d4165d86484a63c3d"),
            java.util.Map.entry("EntityFox", "353e2a5ae6cbd2a6701272d46a102780484356a46f41dbd0f03654fefb507aa9"),
            java.util.Map.entry("EntityHellRat", "ff4d9dd04ae66c3c96dfe7fc93dfe4fd5298b57409c99ca3ecb66fca1cc51e73"),
            java.util.Map.entry("EntityHorse", "6776d8cca639f89ef9c2bcb3d12fa301870f4a62b4263ca05843cb2daa049ee8"),
            java.util.Map.entry("EntityKitty", "6eade54187a40cdb7b279627c31befb29be64b2ae83c268f7bd047f946a191de"),
            java.util.Map.entry("EntityMouse", "998af01925d28851c57b170ccce5a08dd94a7e92035dbdcb7ecb850373db0836"),
            java.util.Map.entry("EntityOgre", "6e523ddfc7a87557c88b3e8fc9b89e2887f911b84606ae998d8b08154d7b884a"),
            java.util.Map.entry("EntityPolarBear", "8d5eed64e3eaa9e00679a600169dad59cb2be4a25b71bd75d2489abb7612eb8e"),
            java.util.Map.entry("EntityRat", "979b00aacc318e32e710c98a9a8d53d17a6ebd61b1aa5befba4de7109a250cdf"),
            java.util.Map.entry("EntityShark", "cc2aa069bec54af500ba972a4aba712df17c21888fc8ac9955f74e57f44748f6"),
            java.util.Map.entry("EntitySharkEgg", "19f8cacd2fad02a52f725a93c5c6bf009fc306f955998194df44672e5e9859a9"),
            java.util.Map.entry("EntityWWolf", "148cfa32bfe1db7c674b3abdc837837ea90125eede84b6aa28689d1d595ed07f"),
            java.util.Map.entry("EntityWerewolf", "c5715cd202649acea308b7b74403aa64cfce8c7ba2965946b898cab02d4c288a"),
            java.util.Map.entry("EntityWraith", "0b4e901b1eb9af3668467ae3c9fe5d97c71405b0a3b441fa7856fb797624eb54"),
            java.util.Map.entry("RenderHorse", "24e3f837873aa2b9f497fb3fa4b9566b253422d21816a115588ba5246737c309"),
            java.util.Map.entry("RenderOgre", "a5077cf15c5979cae2c5711de8d01c22135b8a3c1b23c016ca0690b4552dc66d"),
            java.util.Map.entry("RenderWerewolf", "6361258554aea64c0487333c8d502ec23fa39c955789849a3191ff4cfc1646a9")
    );

    static byte[] remapOriginal(byte[] bytes) {
        ClassReader reader = new ClassReader(bytes);
        String expected = ORIGINAL.get(reader.getClassName());
        if (expected == null) return bytes;
        try {
            if (!expected.equals(java.util.HexFormat.of().formatHex(
                    java.security.MessageDigest.getInstance("SHA-256").digest(bytes)))) return bytes;
        } catch (java.security.NoSuchAlgorithmException e) {
            return bytes;
        }

        ClassNode node = new ClassNode();
        reader.accept(node, 0);
        int edits = 0;
        for (MethodNode m : node.methods) {
            for (AbstractInsnNode n : m.instructions.toArray()) {
                if (n instanceof FieldInsnNode field && "O".equals(field.name)
                        && "Ljava/lang/String;".equals(field.desc)
                        && (ORIGINAL.containsKey(field.owner) || "ls".equals(field.owner))) {
                    if (field.getOpcode() == Opcodes.PUTFIELD) {
                        m.instructions.set(field, new MethodInsnNode(Opcodes.INVOKESTATIC,
                                "com/legacybridge/NetherCraftRemap", "setTexture",
                                "(Lnet/minecraft/core/entity/Entity;Ljava/lang/String;)V", false));
                        edits++;
                    } else if (field.getOpcode() == Opcodes.GETFIELD) {
                        m.instructions.set(field, textureGetter());
                        edits++;
                    }
                } else if (n instanceof MethodInsnNode call && call.getOpcode() == Opcodes.INVOKEVIRTUAL
                        && "ls".equals(call.owner) && "q_".equals(call.name)
                        && "()Ljava/lang/String;".equals(call.desc)) {


                    m.instructions.set(call, textureGetter());
                    edits++;
                }
            }
        }





        if (addAquaticMaximum(node)) edits++;
        if (edits == 0) return bytes;
        ClassWriter writer = new ClassWriter(ClassWriter.COMPUTE_MAXS);
        node.accept(writer);
        return writer.toByteArray();
    }

    private static boolean addAquaticMaximum(ClassNode node) {
        if (!java.util.Set.of("EntityDolphin", "EntityShark").contains(node.name)
                || node.fields.stream().noneMatch(f -> f.name.equals("maxhealth") && f.desc.equals("I")
                        && (f.access & Opcodes.ACC_STATIC) == 0)
                || node.methods.stream().anyMatch(m -> m.name.equals("getMaxHealth") && m.desc.equals("()I"))) {
            return false;
        }
        MethodNode maximum = new MethodNode(Opcodes.ACC_PUBLIC, "getMaxHealth", "()I", null, null);
        maximum.visitVarInsn(Opcodes.ALOAD, 0);
        maximum.visitFieldInsn(Opcodes.GETFIELD, node.name, "maxhealth", "I");
        maximum.visitIntInsn(Opcodes.BIPUSH, 10);
        maximum.visitMethodInsn(Opcodes.INVOKESTATIC, "java/lang/Math", "max", "(II)I", false);
        maximum.visitInsn(Opcodes.IRETURN);
        maximum.visitMaxs(2, 1);
        node.methods.add(maximum);
        return true;
    }

    private static MethodInsnNode textureGetter() {
        return new MethodInsnNode(Opcodes.INVOKESTATIC,
                "com/legacybridge/bridge/LegacyEntityBridge", "getEntityTexture",
                "(Lnet/minecraft/core/entity/Mob;)Ljava/lang/String;", false);
    }
}
