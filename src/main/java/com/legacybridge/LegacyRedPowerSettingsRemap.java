package com.legacybridge;
import org.objectweb.asm.*;import org.objectweb.asm.tree.*;
public final class LegacyRedPowerSettingsRemap {
    private LegacyRedPowerSettingsRemap(){}
    public static byte[] remapOriginal(byte[] raw,byte[] compatible){
        var reader=new ClassReader(raw);String name=reader.getClassName();
        boolean intred=name.equals("eloraam/intred/IntredProxy"),core=name.equals("eloraam/core/CoreProxy");
        if(!intred&&!core)return compatible;
        String hash=intred?"5eac5999515ec2d85e4958206406dcb456541c560ed92ed4b8dd4e0ce6e760b4":"5f9da34d45c87ce1891b4ba86a3cc566a2ea8496b2daec7800513d6ebd80e7b0";
        if(!LegacyPortalOriginCompat.sourceClass(raw,hash))return compatible;
        ClassNode node=new ClassNode();new ClassReader(compatible).accept(node,0);int n=0;
        for(MethodNode m:node.methods){
            if(intred&&m.desc.equals("(Lfd;Lgs;Low;)V")&&(m.name.equals("displayGuiTimer")||m.name.equals("displayGuiCounter"))){
                clear(m);m.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));m.instructions.add(new VarInsnNode(Opcodes.ALOAD,1));m.instructions.add(new VarInsnNode(Opcodes.ALOAD,2));m.instructions.add(new InsnNode(m.name.equals("displayGuiTimer")?Opcodes.ICONST_1:Opcodes.ICONST_2));
                m.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyRedPowerSettings","open","(Lnet/minecraft/core/world/World;Lnet/minecraft/core/entity/player/Player;Lnet/minecraft/core/block/entity/TileEntity;I)V",false));m.instructions.add(new InsnNode(Opcodes.RETURN));n++;
            }else if(core&&m.name.equals("sendPacket")&&m.desc.equals("(Lki;)V")){
                clear(m);m.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));m.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyRedPowerSettings","submitLegacy","(Lnet/minecraft/core/net/packet/Packet;)V",false));m.instructions.add(new InsnNode(Opcodes.RETURN));n++;
            }
        }
        if(n==0)return compatible;ClassWriter w=new ClassWriter(ClassWriter.COMPUTE_MAXS);node.accept(w);Logger.info("[rp-settings] original proxy routes restored: "+name+" "+n);return w.toByteArray();
    }
    private static void clear(MethodNode m){m.instructions.clear();m.tryCatchBlocks.clear();m.localVariables=null;}
}
