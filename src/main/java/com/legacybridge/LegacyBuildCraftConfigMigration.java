package com.legacybridge;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.*;




public final class LegacyBuildCraftConfigMigration {
    private LegacyBuildCraftConfigMigration(){}
    public static byte[] remapOriginal(byte[] bytes) {
        ClassReader reader=new ClassReader(bytes);
        if(!"buildcraft/core/BuildCraftConfiguration".equals(reader.getClassName())
                ||!LegacyPortalOriginCompat.sourceClass(bytes,"70f7377acf300bfd9295fba04bf8a7ad38a55971937cff10e09281a7c0469996")) return bytes;
        ClassNode node=new ClassNode();reader.accept(node,0);
        for(MethodNode m:node.methods)if(m.name.equals("loadLegacyProperties")&&m.desc.equals("()V")){
            MethodInsnNode delete=null;
            for(AbstractInsnNode insn:m.instructions.toArray())if(insn instanceof MethodInsnNode call
                    &&call.getOpcode()==Opcodes.INVOKEVIRTUAL&&call.owner.equals("java/io/File")
                    &&call.name.equals("delete")&&call.desc.equals("()Z")){
                if(delete!=null)return bytes;delete=call;
            }
            if(delete==null)return bytes;

            InsnList keep=new InsnList();keep.add(new InsnNode(Opcodes.POP));keep.add(new InsnNode(Opcodes.ICONST_0));
            m.instructions.insertBefore(delete,keep);m.instructions.remove(delete);
            ClassWriter out=new ClassWriter(0);node.accept(out);
            Logger.info("[buildcraft] retained original migration config as backup (2.1.1)");
            return out.toByteArray();
        }
        return bytes;
    }
}
