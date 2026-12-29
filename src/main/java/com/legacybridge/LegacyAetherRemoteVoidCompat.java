package com.legacybridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;


public final class LegacyAetherRemoteVoidCompat {
    private static final String ORIGINAL="d5d92f315c6940c05872d77baf642308304b028cbec5ba35b650f5a3274575e5";
    private LegacyAetherRemoteVoidCompat(){}
    public static byte[] remapOriginal(byte[] bytes){
        ClassReader reader=new ClassReader(bytes);
        if(!reader.getClassName().equals("mod_Aether")||net.fabricmc.loader.api.FabricLoader.getInstance().getEnvironmentType()!=net.fabricmc.api.EnvType.CLIENT||!LegacyPortalOriginCompat.sourceClass(bytes,ORIGINAL))return bytes;
        ClassNode node=new ClassNode();reader.accept(node,0);
        for(MethodNode method:node.methods){
            if(!method.name.equals("OnTickInGame")||!method.desc.equals("(Lnet/minecraft/client/Minecraft;)Z"))continue;
            for(AbstractInsnNode ins:method.instructions.toArray()){
                if(!(ins instanceof FieldInsnNode field)||field.getOpcode()!=Opcodes.GETSTATIC||!field.owner.equals("fu")||!field.name.equals("mmactive")||!field.desc.equals("Z"))continue;
                AbstractInsnNode exitNode=nextOpcode(ins);if(!(exitNode instanceof JumpInsnNode exit)||exit.getOpcode()!=Opcodes.IFNE)continue;
                AbstractInsnNode before=previousOpcode(ins);
                if(!(before instanceof JumpInsnNode threshold)||threshold.getOpcode()!=Opcodes.IFGE||threshold.label!=exit.label)continue;
                AbstractInsnNode compare=previousOpcode(before),limit=previousOpcode(compare),height=previousOpcode(limit);
                if(compare==null||compare.getOpcode()!=Opcodes.DCMPG||!(limit instanceof LdcInsnNode constant)||!(constant.cst instanceof Double value)||value!=-2d||!(height instanceof FieldInsnNode h)||h.getOpcode()!=Opcodes.GETFIELD||!h.owner.equals("gs")||!h.name.equals("aN")||!h.desc.equals("D"))continue;
                InsnList guard=new InsnList();guard.add(new VarInsnNode(Opcodes.ALOAD,1));guard.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/client/LegacyAetherTravel","allowOriginalVoidReturn","(Lnet/minecraft/client/Minecraft;)Z",false));guard.add(new JumpInsnNode(Opcodes.IFEQ,exit.label));method.instructions.insert(exit,guard);
                ClassWriter writer=new ClassWriter(reader,ClassWriter.COMPUTE_MAXS);node.accept(writer);Logger.info("[aether] original local void callback guarded on independent remote client");return writer.toByteArray();
            }
        }
        Logger.warn("[aether] exact original void callback guard not applied");return bytes;
    }
    private static AbstractInsnNode previousOpcode(AbstractInsnNode n){if(n==null)return null;do{n=n.getPrevious();}while(n!=null&&n.getOpcode()<0);return n;}
    private static AbstractInsnNode nextOpcode(AbstractInsnNode n){if(n==null)return null;do{n=n.getNext();}while(n!=null&&n.getOpcode()<0);return n;}
}
