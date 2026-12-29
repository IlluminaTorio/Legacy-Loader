package com.legacybridge.bridge;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.util.ArrayList;



public final class LegacyNyaPacketDeclarationTransform {
    private static final String LISTENER="net/danygames2014/nyalib/init/multipart/PacketListener",EVENT="net/modificationstation/stationapi/api/event/network/packet/PacketRegisterEvent",PACKETS="net/danygames2014/nyalib/packet/";
    private static final String[] KEYS={"multipart_data","break_multipart","attack_multipart","interact_multipart"},TYPES={"MultipartDataS2CPacket","BreakMultipartC2SPacket","AttackMultipartC2SPacket","InteractMultipartC2SPacket"};
    private LegacyNyaPacketDeclarationTransform(){}
    public static byte[] transform(byte[] raw){
        ClassReader reader=new ClassReader(raw);if(!LISTENER.equals(reader.getClassName()))return raw;
        ClassNode node=new ClassNode();reader.accept(node,0);MethodNode method=null;
        for(MethodNode m:node.methods)if(m.name.equals("registerPackets")&&m.desc.equals("(L"+EVENT+";)V")){if(method!=null)throw new IllegalStateException("Duplicate original Nya packet listener");method=m;}
        if(method==null||!method.tryCatchBlocks.isEmpty())throw new IllegalStateException("Missing/unreviewed original Nya packet listener");
        ArrayList<AbstractInsnNode> code=new ArrayList<>();for(AbstractInsnNode insn:method.instructions.toArray())if(insn.getOpcode()>=0)code.add(insn);
        if(code.size()!=25||code.get(24).getOpcode()!=Opcodes.RETURN)throw new IllegalStateException("Unexpected source multipart packet declaration shape "+code.size());
        for(int i=0;i<4;i++){
            int k=i*6;
            if(!(code.get(k) instanceof VarInsnNode a)||a.getOpcode()!=Opcodes.ALOAD||a.var!=1||!(code.get(k+1) instanceof FieldInsnNode ns)||ns.getOpcode()!=Opcodes.GETSTATIC||!ns.owner.equals("net/danygames2014/nyalib/NyaLibMultipart")||!ns.name.equals("NAMESPACE")||!(code.get(k+2) instanceof LdcInsnNode id)||!KEYS[i].equals(id.cst)||!(code.get(k+3) instanceof MethodInsnNode make)||make.getOpcode()!=Opcodes.INVOKEVIRTUAL||!make.owner.equals("net/modificationstation/stationapi/api/util/Namespace")||!make.name.equals("id")||!(code.get(k+4) instanceof FieldInsnNode type)||type.getOpcode()!=Opcodes.GETSTATIC||!type.owner.equals(PACKETS+TYPES[i])||!type.name.equals("TYPE")||!(code.get(k+5) instanceof MethodInsnNode register)||register.getOpcode()!=Opcodes.INVOKEVIRTUAL||!register.owner.equals(EVENT)||!register.name.equals("register"))throw new IllegalStateException("Unexpected original Nya packet declaration "+KEYS[i]);
        }
        for(int i=0;i<4;i++){
            int k=i*6;LabelNode start=new LabelNode(),end=new LabelNode(),handler=new LabelNode(),next=new LabelNode();
            method.instructions.insertBefore(code.get(k),start);
            InsnList boundary=new InsnList();boundary.add(end);boundary.add(new JumpInsnNode(Opcodes.GOTO,next));boundary.add(handler);boundary.add(new FrameNode(Opcodes.F_SAME1,0,null,1,new Object[]{"java/lang/LinkageError"}));boundary.add(new LdcInsnNode("nyalib-multipart:"+KEYS[i]));boundary.add(new InsnNode(Opcodes.SWAP));boundary.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/bridge/LegacyStationPacketRegistry","unsupportedDeclaration","(Ljava/lang/String;Ljava/lang/LinkageError;)V",false));boundary.add(next);boundary.add(new FrameNode(Opcodes.F_SAME,0,null,0,null));method.instructions.insert(code.get(k+5),boundary);
            method.tryCatchBlocks.add(new TryCatchBlockNode(start,end,handler,"java/lang/LinkageError"));
        }
        ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);node.accept(writer);return writer.toByteArray();
    }
}
