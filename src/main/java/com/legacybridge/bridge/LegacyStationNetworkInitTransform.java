package com.legacybridge.bridge;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.util.ArrayList;



public final class LegacyStationNetworkInitTransform {
    private static final String TYPE="net/modificationstation/stationapi/impl/network/packet/StationNetworkingImpl",ACCESSOR="net/modificationstation/stationapi/mixin/network/AbstractPacketAccessor";
    private LegacyStationNetworkInitTransform(){}
    public static byte[] transform(byte[] raw){
        ClassReader reader=new ClassReader(raw);if(!TYPE.equals(reader.getClassName()))return raw;
        ClassNode node=new ClassNode();reader.accept(node,0);MethodNode method=null;
        for(MethodNode m:node.methods)if(m.name.equals("onInitialize")&&m.desc.equals("()V")){if(method!=null)throw new IllegalStateException("Duplicate original Station networking initializer");method=m;}
        if(method==null)throw new IllegalStateException("Missing original Station networking initializer");
        ArrayList<AbstractInsnNode> code=new ArrayList<>();for(AbstractInsnNode insn:method.instructions.toArray())if(insn.getOpcode()>=0)code.add(insn);
        if(code.size()!=18)throw new IllegalStateException("Unexpected exact source packet initialization instruction count "+code.size());
        String[] sides={"getClientBoundPackets","getServerBoundPackets"};
        for(int i=0;i<2;i++){
            int k=i*5;
            if(!call(code.get(k),Opcodes.INVOKESTATIC,ACCESSOR,sides[i],"()Ljava/util/Set;")||!(code.get(k+1) instanceof IntInsnNode id)||id.getOpcode()!=Opcodes.SIPUSH||id.operand!=254||!call(code.get(k+2),Opcodes.INVOKESTATIC,"java/lang/Integer","valueOf","(I)Ljava/lang/Integer;")||!call(code.get(k+3),Opcodes.INVOKEINTERFACE,"java/util/Set","add","(Ljava/lang/Object;)Z")||code.get(k+4).getOpcode()!=Opcodes.POP)throw new IllegalStateException("Unexpected exact source raw marker registration sequence "+sides[i]);
        }
        if(!(code.get(10) instanceof FieldInsnNode first)||first.getOpcode()!=Opcodes.GETSTATIC||!first.owner.equals("net/modificationstation/stationapi/api/registry/PacketTypeRegistry")||!first.name.equals("INSTANCE")||!(code.get(12) instanceof LdcInsnNode id)||!"message".equals(id.cst)||!(code.get(14) instanceof FieldInsnNode packet)||!packet.owner.equals("net/modificationstation/stationapi/api/network/packet/MessagePacket")||!packet.name.equals("TYPE")||!call(code.get(15),Opcodes.INVOKESTATIC,"net/modificationstation/stationapi/api/registry/Registry","register","(Lnet/modificationstation/stationapi/api/registry/Registry;Lnet/modificationstation/stationapi/api/util/Identifier;Ljava/lang/Object;)Ljava/lang/Object;")||code.get(16).getOpcode()!=Opcodes.POP||code.get(17).getOpcode()!=Opcodes.RETURN)throw new IllegalStateException("Original source named message registration moved");
        for(int i=0;i<10;i++)method.instructions.remove(code.get(i));
        ClassWriter writer=new ClassWriter(0);node.accept(writer);return writer.toByteArray();
    }
    private static boolean call(AbstractInsnNode insn,int opcode,String owner,String name,String desc){return insn instanceof MethodInsnNode m&&m.getOpcode()==opcode&&m.owner.equals(owner)&&m.name.equals(name)&&m.desc.equals(desc);}
}
