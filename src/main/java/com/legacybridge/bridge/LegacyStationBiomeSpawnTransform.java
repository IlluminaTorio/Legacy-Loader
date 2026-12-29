package com.legacybridge.bridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.util.*;

public final class LegacyStationBiomeSpawnTransform implements Opcodes {
    private static final String BIOME="net/minecraft/src/BiomeGenBase",B="L"+BIOME+";",OLD="(Ljava/lang/Class;I)V",NEW="("+B+"Ljava/lang/Class;I)V";
    private static final String BRIDGE="com/legacybridge/bridge/LegacyStationBiomeFeatures";
    private static final List<String> METHODS=List.of("addHostileEntity","addPassiveEntity","addWaterEntity");
    private LegacyStationBiomeSpawnTransform(){}
    public static byte[] transform(byte[] raw){
        var node=new ClassNode();new ClassReader(raw).accept(node,0);var changed=new LinkedHashSet<Integer>();boolean itf=(node.access&ACC_INTERFACE)!=0;
        for(var method:node.methods)for(var insn:method.instructions.toArray()){
            if(insn instanceof MethodInsnNode call&&call.getOpcode()==INVOKEVIRTUAL&&call.owner.equals(BIOME)&&call.desc.equals(OLD)){
                int kind=METHODS.indexOf(call.name);if(kind<0)continue;call.setOpcode(INVOKESTATIC);call.owner=node.name;call.name=helper(kind);call.desc=NEW;call.itf=itf;changed.add(kind);
            }else if(insn instanceof InvokeDynamicInsnNode indy){
                for(int i=0;i<indy.bsmArgs.length;i++)if(indy.bsmArgs[i] instanceof Handle h&&(h.getTag()==H_INVOKEVIRTUAL&&h.getOwner().equals(BIOME)||h.getTag()==H_INVOKEINTERFACE&&h.getOwner().equals("net/modificationstation/stationapi/api/worldgen/biome/StationBiome")&&indy.desc.startsWith("("+B))&&h.getDesc().equals(OLD)){
                    int kind=METHODS.indexOf(h.getName());if(kind<0)continue;indy.bsmArgs[i]=new Handle(H_INVOKESTATIC,node.name,helper(kind),NEW,itf);changed.add(kind);
                }
            }
        }
        if(changed.isEmpty())return raw;
        for(int kind:changed){
            String name=helper(kind);for(var m:node.methods)if(m.name.equals(name)&&m.desc.equals(NEW))throw new IllegalStateException("Reserved Station biome spawn wrapper collision");
            var m=new MethodNode(ACC_PRIVATE|ACC_STATIC|ACC_SYNTHETIC,name,NEW,null,null);m.visitCode();m.visitVarInsn(ALOAD,0);m.visitVarInsn(ALOAD,1);m.visitVarInsn(ILOAD,2);m.visitLdcInsn(kind);m.visitLdcInsn(Type.getObjectType(node.name));
            m.visitMethodInsn(INVOKESTATIC,BRIDGE,"addSpawn","("+B+"Ljava/lang/Class;IILjava/lang/Class;)V",false);m.visitInsn(RETURN);m.visitMaxs(5,3);m.visitEnd();node.methods.add(m);
        }
        var writer=new ClassWriter(0);node.accept(writer);return writer.toByteArray();
    }
    private static String helper(int kind){return "lb$stationBiomeSpawn"+kind;}
}
