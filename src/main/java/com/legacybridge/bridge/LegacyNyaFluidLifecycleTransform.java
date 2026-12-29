package com.legacybridge.bridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

public final class LegacyNyaFluidLifecycleTransform implements Opcodes {
    private static final String LISTENER="net/danygames2014/nyalib/init/fluid/ItemListener";
    private static final String BRIDGE="com/legacybridge/bridge/LegacyNyaFluidLifecycle";
    private static final String EVENT="(Lnet/modificationstation/stationapi/api/event/registry/ItemRegistryEvent;)V";
    private LegacyNyaFluidLifecycleTransform(){}
    private static byte[] managedTankDefault(ClassReader reader){
        String managed="net/danygames2014/nyalib/fluid/block/ManagedFluidHandler",tank="net/danygames2014/nyalib/fluid/TankManager";
        ClassNode node=new ClassNode();reader.accept(node,0);
        for(MethodNode method:node.methods)if(method.name.equals("getTankManager")&&method.desc.equals("()L"+tank+";")){
            boolean verified=false;
            for(AbstractInsnNode insn:method.instructions.toArray())if(insn instanceof MethodInsnNode call&&call.owner.equals("net/modificationstation/stationapi/api/util/Util")&&call.name.equals("assertImpl")&&call.desc.equals("()Ljava/lang/Object;"))verified=true;
            if(!verified)throw new IllegalStateException("Unreviewed original NyaLib ManagedFluidHandler.getTankManager");
            method.instructions.clear();method.tryCatchBlocks.clear();if(method.localVariables!=null)method.localVariables.clear();
            method.instructions.add(new VarInsnNode(ALOAD,0));method.instructions.add(new LdcInsnNode(Type.getObjectType(managed)));
            method.instructions.add(new MethodInsnNode(INVOKESTATIC,"com/legacybridge/bridge/LegacyNyaManagedTank","get","(Ljava/lang/Object;Ljava/lang/Class;)Ljava/lang/Object;",false));
            method.instructions.add(new TypeInsnNode(CHECKCAST,tank));method.instructions.add(new InsnNode(ARETURN));method.maxStack=2;method.maxLocals=1;
            ClassWriter writer=new ClassWriter(0);node.accept(writer);return writer.toByteArray();
        }
        throw new IllegalStateException("Missing original NyaLib ManagedFluidHandler.getTankManager");
    }
    private static byte[] networkStorage(ClassReader reader){
        ClassNode node=new ClassNode();reader.accept(node,0);int file=0,chunk=0;
        for(MethodNode method:node.methods)if(method.name.equals("loadNetworks")||method.name.equals("saveNetworks"))for(AbstractInsnNode insn:method.instructions.toArray())if(insn instanceof MethodInsnNode call&&call.getOpcode()==INVOKEINTERFACE&&call.owner.equals("net/minecraft/src/ISaveHandler")){
            if(call.name.equals("getMapFile")&&call.desc.equals("(Ljava/lang/String;)Ljava/io/File;")){call.owner="net/minecraft/core/world/save/LevelStorage";call.name="getDataFile";file++;}
            else if(call.name.equals("getChunkLoader")&&call.desc.equals("(Lnet/minecraft/src/WorldProvider;)Lnet/minecraft/src/IChunkLoader;")){method.instructions.set(call,new MethodInsnNode(INVOKESTATIC,"com/legacybridge/bridge/LegacyNyaSourceStorage","chunkStorage","(Lnet/minecraft/core/world/save/LevelStorage;Lnet/minecraft/src/WorldProvider;)Lnet/minecraft/core/world/chunk/ChunkLoader;",false));chunk++;}
        }
        if(file!=2||chunk!=1)throw new IllegalStateException("Unreviewed original NyaLib network persistence ABI "+file+"/"+chunk);
        ClassWriter writer=new ClassWriter(0);node.accept(writer);return writer.toByteArray();
    }
    public static byte[] transform(byte[] raw){
        ClassReader reader=new ClassReader(raw);if(reader.getClassName().equals("net/danygames2014/nyalib/network/NetworkLoader"))return networkStorage(reader);if(reader.getClassName().equals("net/danygames2014/nyalib/fluid/block/ManagedFluidHandler"))return managedTankDefault(reader);if(!LISTENER.equals(reader.getClassName()))return raw;
        ClassNode node=new ClassNode();reader.accept(node,0);
        for(MethodNode method:node.methods)if(method.name.equals("registerBuckets")&&method.desc.equals(EVENT)){
            FieldInsnNode initialize=null;
            for(AbstractInsnNode insn:method.instructions.toArray())if(insn instanceof FieldInsnNode field&&field.getOpcode()==PUTSTATIC&&field.owner.equals(LISTENER)&&field.name.equals("bucketFluids")&&field.desc.equals("Ljava/util/HashMap;")){
                if(initialize!=null)throw new IllegalStateException("Ambiguous original NyaLib bucket initialization");initialize=field;
            }
            if(initialize==null)throw new IllegalStateException("Missing original NyaLib bucket initialization");


            LabelNode proceed=new LabelNode();InsnList guard=new InsnList();
            guard.add(new LdcInsnNode(Type.getObjectType(LISTENER)));
            guard.add(new MethodInsnNode(INVOKESTATIC,BRIDGE,"bucketRegistrationReady","(Ljava/lang/Class;)Z",false));
            guard.add(new JumpInsnNode(IFNE,proceed));guard.add(new InsnNode(RETURN));guard.add(proceed);guard.add(new FrameNode(F_SAME,0,null,0,null));
            method.instructions.insert(initialize,guard);



            LabelNode end=new LabelNode(),handler=new LabelNode();int errorLocal=method.maxLocals;
            InsnList failure=new InsnList();failure.add(end);failure.add(handler);
            failure.add(new FrameNode(F_FULL,2,new Object[]{LISTENER,"net/modificationstation/stationapi/api/event/registry/ItemRegistryEvent"},1,new Object[]{"java/lang/Throwable"}));
            failure.add(new VarInsnNode(ASTORE,errorLocal));failure.add(new VarInsnNode(ALOAD,errorLocal));failure.add(new LdcInsnNode(Type.getObjectType(LISTENER)));
            failure.add(new MethodInsnNode(INVOKESTATIC,BRIDGE,"bucketRegistrationFailed","(Ljava/lang/Throwable;Ljava/lang/Class;)V",false));failure.add(new InsnNode(RETURN));
            method.instructions.add(failure);method.tryCatchBlocks.add(new TryCatchBlockNode(proceed,end,handler,"java/lang/RuntimeException"));method.tryCatchBlocks.add(new TryCatchBlockNode(proceed,end,handler,"java/lang/LinkageError"));
            ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);node.accept(writer);return writer.toByteArray();
        }
        throw new IllegalStateException("Missing reviewed original NyaLib registerBuckets method");
    }
}
