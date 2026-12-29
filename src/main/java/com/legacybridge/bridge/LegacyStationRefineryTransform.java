package com.legacybridge.bridge;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

public final class LegacyStationRefineryTransform implements Opcodes {
    private static final String SYNCED="net/danygames2014/buildcraft/block/entity/SyncedBlockEntity";
    private static final String HELPER="net/modificationstation/stationapi/api/network/packet/PacketHelper";
    private static final String DESC="(Lnet/minecraft/core/entity/player/Player;Lnet/minecraft/core/net/packet/Packet;)V";
    private LegacyStationRefineryTransform(){}
    public static byte[] transform(byte[] raw){
        ClassReader reader=new ClassReader(raw);if(!SYNCED.equals(reader.getClassName()))return raw;
        ClassNode node=new ClassNode();reader.accept(node,0);int periodic=0,initial=0;
        for(MethodNode method:node.methods)if(method.name.equals("sendNetworkUpdate")||method.name.equals("onBlockEntityUpdatePacket"))for(AbstractInsnNode insn:method.instructions.toArray())if(insn instanceof MethodInsnNode call&&call.getOpcode()==INVOKESTATIC&&call.owner.equals(HELPER)&&call.name.equals("sendTo")&&call.desc.equals(DESC)){
            call.owner="com/legacybridge/bridge/LegacyStationRefineryServer";if(method.name.equals("sendNetworkUpdate"))periodic++;else initial++;
        }
        if(periodic!=1||initial!=1)throw new IllegalStateException("Unreviewed source BC update-send callsite layout "+periodic+"/"+initial);
        ClassWriter writer=new ClassWriter(0);node.accept(writer);return writer.toByteArray();
    }
}
