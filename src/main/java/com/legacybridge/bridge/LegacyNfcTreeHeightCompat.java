package com.legacybridge.bridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

public final class LegacyNfcTreeHeightCompat {
    private static final String ORIGINAL="net/newfrontiercraft/nfc/world/gen/feature/AlphaTreeFeature";
    private LegacyNfcTreeHeightCompat(){}
    public static byte[] transform(byte[] raw){
        var reader=new ClassReader(raw);if(!ORIGINAL.equals(reader.getClassName()))return raw;
        var node=new ClassNode();reader.accept(node,0);int replaced=0;
        for(var method:node.methods)if(method.name.equals("generate")&&method.desc.equals("(Lnet/minecraft/core/world/World;Ljava/util/Random;III)Z")){
            for(var i:method.instructions.toArray())if(i instanceof IntInsnNode constant&&constant.operand==128&&(constant.getOpcode()==Opcodes.BIPUSH||constant.getOpcode()==Opcodes.SIPUSH)){
                InsnList worldHeight=new InsnList();worldHeight.add(new VarInsnNode(Opcodes.ALOAD,1));worldHeight.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL,"net/minecraft/core/world/World","getHeightBlocks","()I",false));
                method.instructions.insertBefore(i,worldHeight);method.instructions.remove(i);replaced++;
            }
        }
        if(replaced!=2)throw new IllegalStateException("Unreviewed source AlphaTreeFeature height checks: "+replaced);
        ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);node.accept(writer);return writer.toByteArray();
    }
}
