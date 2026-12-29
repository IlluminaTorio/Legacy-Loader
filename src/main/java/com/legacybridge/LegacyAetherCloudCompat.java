package com.legacybridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;



public final class LegacyAetherCloudCompat {
    private static final String ORIGINAL="a027cec94a9b932ea2e5900595e8d3f202619adc66ede87330718b2694c8eab5";
    private LegacyAetherCloudCompat(){}


    public static void registerNetworkIdentity(LegacyModContainer owner,ClassLoader loader){
        try{if(owner==null||!"ce61528130eda2482d65ee0a6c50e810688563d2dc51acefd8076b0d2498d2b9".equals(LegacyArchiveCache.fingerprint(owner.jar.toPath())))return;
            Class<?> type=Class.forName("EntityCloudParachute",false,loader);
            LegacyEntityRegistry.registerNetEntry(type);
        }catch(ReflectiveOperationException|java.io.IOException|RuntimeException|LinkageError failure){Logger.warn("[aether] transient original cloud network entry unavailable: "+failure);}
    }
    public static byte[] remapOriginal(byte[] b){
        ClassReader reader=new ClassReader(b);
        if(!reader.getClassName().equals("EntityCloudParachute")||!LegacyPortalOriginCompat.sourceClass(b,ORIGINAL))return b;
        ClassNode n=new ClassNode();reader.accept(n,0);
        boolean server=net.fabricmc.loader.api.FabricLoader.getInstance().getEnvironmentType()==net.fabricmc.api.EnvType.SERVER;
        boolean smoke=false,tick=false;
        for(MethodNode m:n.methods){
            if(server&&m.name.equals("doCloudSmoke")&&m.desc.equals("(Lfd;Lls;)V")){


                for(AbstractInsnNode ins:m.instructions.toArray())if(ins instanceof MethodInsnNode call&&call.getOpcode()==Opcodes.INVOKESTATIC&&call.owner.equals("ModLoader")&&call.name.equals("getMinecraftInstance")&&call.desc.equals("()Lnet/minecraft/client/Minecraft;")){
                    if(!m.tryCatchBlocks.isEmpty())return b;
                    for(AbstractInsnNode x=ins;x!=null;){AbstractInsnNode next=x.getNext();m.instructions.remove(x);x=next;}
                    m.instructions.add(new InsnNode(Opcodes.RETURN));if(m.localVariables!=null)m.localVariables.clear();m.visibleLocalVariableAnnotations=null;m.invisibleLocalVariableAnnotations=null;
                    smoke=true;break;
                }
            }
            if(m.name.equals("w_")&&m.desc.equals("()V")){
                InsnList guard=new InsnList();LabelNode proceed=new LabelNode();guard.add(new VarInsnNode(Opcodes.ALOAD,0));guard.add(new MethodInsnNode(Opcodes.INVOKESTATIC,server?"com/legacybridge/LegacyAetherCloudServer":"com/legacybridge/LegacyAetherCloudRemoteVisuals",server?"keepTick":"allowTick","(Lnet/minecraft/core/entity/Entity;)Z",false));guard.add(new JumpInsnNode(Opcodes.IFNE,proceed));guard.add(new InsnNode(Opcodes.RETURN));guard.add(proceed);guard.add(new FrameNode(Opcodes.F_SAME,0,null,0,null));m.instructions.insert(guard);tick=true;
            }
        }
        if(!tick||(server&&!smoke)){Logger.warn("[aether] original cloud exact transform rejected");return b;}
        ClassWriter writer=new ClassWriter(reader,ClassWriter.COMPUTE_MAXS);n.accept(writer);
        Logger.info(server?"[aether] original cloud dedicated particle call removed and owner lifetime guarded":"[aether] original remote cloud waits for typed native owner");return writer.toByteArray();
    }
}
