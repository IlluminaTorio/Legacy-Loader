package com.legacybridge.bridge;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;

public final class LegacyStationRecipeRemap {
    private static final String API="net/modificationstation/stationapi/api/recipe/";
    private static final String STATION="net/modificationstation/stationapi/";
    private static final String SELF="com/legacybridge/bridge/LegacyStationRecipes";
    private static final String STACK="Lnet/minecraft/src/ItemStack;";
    private LegacyStationRecipeRemap() {}

    public static byte[] transform(byte[] bytes) {
        ClassNode node=new ClassNode();new ClassReader(bytes).accept(node,0);
        if(node.name.startsWith(STATION))return bytes;
        boolean changed=false;
        for(var method:node.methods)for(var insn:method.instructions.toArray()) {
            if(!(insn instanceof MethodInsnNode call)||call.getOpcode()!=Opcodes.INVOKESTATIC)continue;
            if(call.owner.equals(API+"CraftingRegistry")&&(call.name.equals("addShapedRecipe")||call.name.equals("addShapelessRecipe"))
                    &&call.desc.equals("("+STACK+"[Ljava/lang/Object;)V")) {
                call.owner=SELF;changed=true;
            } else if(call.owner.equals(API+"SmeltingRegistry")) {
                if(call.name.equals("addSmeltingRecipe")&&(call.desc.equals("(I"+STACK+")V")||call.desc.equals("("+STACK+STACK+")V"))) {
                    call.owner=SELF;changed=true;
                } else if(call.name.equals("addSmeltingRecipe")&&call.desc.equals("(Lnet/modificationstation/stationapi/api/tag/TagKey;"+STACK+")V")) {
                    call.owner=SELF;call.desc="(Ljava/lang/Object;"+STACK+")V";changed=true;
                } else if(call.name.equals("getResultFor")&&call.desc.equals("("+STACK+")"+STACK)) {
                    call.owner=SELF;changed=true;
                }
            }
        }
        if(!changed)return bytes;
        var out=new ClassWriter(0);node.accept(out);return out.toByteArray();
    }
}
