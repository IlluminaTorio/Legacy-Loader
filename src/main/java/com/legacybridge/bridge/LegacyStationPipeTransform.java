package com.legacybridge.bridge;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
public final class LegacyStationPipeTransform implements Opcodes {
    private static final String PIPE="net/danygames2014/buildcraft/block/entity/pipe/PipeBlockEntity";
    private static final String HELPER="net/modificationstation/stationapi/api/network/packet/PacketHelper";
    private static final String DESC="(Lnet/minecraft/core/entity/player/Player;Lnet/minecraft/core/net/packet/Packet;)V";
    private LegacyStationPipeTransform(){}
    public static byte[] transform(byte[] raw){
        ClassReader reader=new ClassReader(raw);if(!PIPE.equals(reader.getClassName()))return raw;
        ClassNode node=new ClassNode();reader.accept(node,0);int replaced=0;
        for(MethodNode m:node.methods)if(m.name.equals("tick")&&m.desc.equals("()V"))for(AbstractInsnNode i:m.instructions.toArray())if(i instanceof MethodInsnNode call&&call.getOpcode()==INVOKESTATIC&&call.owner.equals(HELPER)&&call.name.equals("sendTo")&&call.desc.equals(DESC)){call.owner="com/legacybridge/bridge/LegacyStationPipeServer";call.name="periodic";replaced++;}
        if(replaced!=1)throw new IllegalStateException("Unreviewed source ordinary pipe update-send callsite "+replaced);
        ClassWriter writer=new ClassWriter(0);node.accept(writer);return writer.toByteArray();
    }
}
