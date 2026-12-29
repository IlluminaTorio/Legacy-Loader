package com.legacybridge.bridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;



public final class LegacyStationBiomeFeatureTransform implements Opcodes {
    private static final String BIOME="net/minecraft/src/BiomeGenBase",B="L"+BIOME+";",F="Lnet/minecraft/src/WorldGenerator;",BRIDGE="com/legacybridge/bridge/LegacyStationBiomeFeatures";
    private static final String ADD="("+F+")V",GET="()Ljava/util/List;";
    private LegacyStationBiomeFeatureTransform(){}
    public static byte[] transform(byte[] raw){
        ClassNode node=new ClassNode();new ClassReader(raw).accept(node,0);boolean changed=false,needsAdd=false,needsGet=false,itf=(node.access&ACC_INTERFACE)!=0;
        for(MethodNode m:node.methods){if(classicTreeHeight(m))changed=true;for(AbstractInsnNode n:m.instructions.toArray()){
            if(n instanceof FieldInsnNode f&&f.getOpcode()==GETFIELD&&f.owner.equals(BIOME)&&f.name.equals("biomeName")&&f.desc.equals("Ljava/lang/String;")){
                m.instructions.set(f,new MethodInsnNode(INVOKESTATIC,BRIDGE,"biomeName","("+B+")Ljava/lang/String;",false));changed=true;
            }else if(n instanceof MethodInsnNode c&&c.getOpcode()==INVOKEVIRTUAL&&c.owner.equals(BIOME)){
                if(c.name.equals("addFeature")&&c.desc.equals(ADD)){c.setOpcode(INVOKESTATIC);c.owner=node.name;c.name="lb$stationAddFeature";c.desc="("+B+F+")V";c.itf=itf;needsAdd=changed=true;}
                else if(c.name.equals("getFeatures")&&c.desc.equals(GET)){c.setOpcode(INVOKESTATIC);c.owner=node.name;c.name="lb$stationGetFeatures";c.desc="("+B+")Ljava/util/List;";c.itf=itf;needsGet=changed=true;}
            }else if(n instanceof InvokeDynamicInsnNode indy){
                for(int i=0;i<indy.bsmArgs.length;i++)if(indy.bsmArgs[i] instanceof Handle h&&h.getTag()==H_INVOKEVIRTUAL&&h.getOwner().equals(BIOME)){
                    if(h.getName().equals("addFeature")&&h.getDesc().equals(ADD)){indy.bsmArgs[i]=new Handle(H_INVOKESTATIC,node.name,"lb$stationAddFeature","("+B+F+")V",itf);needsAdd=changed=true;}
                    else if(h.getName().equals("getFeatures")&&h.getDesc().equals(GET)){indy.bsmArgs[i]=new Handle(H_INVOKESTATIC,node.name,"lb$stationGetFeatures","("+B+")Ljava/util/List;",itf);needsGet=changed=true;}
                }
            }
        }}
        if(!changed)return raw;if(needsAdd)add(node,true);if(needsGet)add(node,false);
        ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);node.accept(writer);return writer.toByteArray();
    }




    private static boolean classicTreeHeight(MethodNode m){
        if(!m.name.equals("generate")||!m.desc.equals("(Lnet/minecraft/core/world/World;Ljava/util/Random;III)Z"))return false;
        java.util.List<AbstractInsnNode> code=new java.util.ArrayList<>();for(AbstractInsnNode n:m.instructions.toArray())if(n.getOpcode()>=0)code.add(n);
        AbstractInsnNode upper=null,loop=null,soil=null;int height=-1,soilHeight=-1;int upperCount=0,loopCount=0,soilCount=0;
        for(int i=0;i<code.size();i++){
            AbstractInsnNode n=code.get(i);if(!(n instanceof IntInsnNode value)||value.getOpcode()!=SIPUSH||value.operand!=128)continue;
            if(i>=5&&i+1<code.size()&&local(code.get(i-5),ILOAD,4)&&code.get(i-4) instanceof VarInsnNode h&&h.getOpcode()==ILOAD&&h.var>=6&&code.get(i-3).getOpcode()==IADD&&code.get(i-2).getOpcode()==ICONST_1&&code.get(i-1).getOpcode()==IADD&&code.get(i+1).getOpcode()==IF_ICMPGT){upper=n;height=h.var;upperCount++;continue;}
            if(i>=3&&i+1<code.size()&&code.get(i-3) instanceof VarInsnNode a&&a.getOpcode()==ILOAD&&a.var>=6&&code.get(i-2) instanceof JumpInsnNode lo&&lo.getOpcode()==IFLT&&local(code.get(i-1),ILOAD,a.var)&&code.get(i+1) instanceof JumpInsnNode hi&&hi.getOpcode()==IF_ICMPGE&&lo.label==hi.label){loop=n;loopCount++;continue;}
            if(i>=1&&i+5<code.size()&&local(code.get(i-1),ILOAD,4)&&code.get(i+1) instanceof VarInsnNode h&&h.getOpcode()==ILOAD&&h.var>=6&&code.get(i+2).getOpcode()==ISUB&&code.get(i+3).getOpcode()==ICONST_1&&code.get(i+4).getOpcode()==ISUB&&code.get(i+5).getOpcode()==IF_ICMPGE){soil=n;soilHeight=h.var;soilCount++;}
        }
        if(upperCount!=1||loopCount!=1||soilCount!=1||height!=soilHeight)return false;
        for(AbstractInsnNode n:new AbstractInsnNode[]{upper,loop,soil}){
            InsnList replacement=new InsnList();replacement.add(new VarInsnNode(ALOAD,1));replacement.add(new MethodInsnNode(INVOKESTATIC,"com/legacybridge/bridge/LegacyStationWorldState","topY","(Lnet/minecraft/core/world/World;)I",false));m.instructions.insertBefore(n,replacement);m.instructions.remove(n);
        }
        return true;
    }
    private static boolean local(AbstractInsnNode n,int op,int id){return n instanceof VarInsnNode v&&v.getOpcode()==op&&v.var==id;}
    private static void add(ClassNode owner,boolean set){
        String name=set?"lb$stationAddFeature":"lb$stationGetFeatures",desc=set?"("+B+F+")V":"("+B+")Ljava/util/List;";
        for(MethodNode m:owner.methods)if(m.name.equals(name)&&m.desc.equals(desc))throw new IllegalStateException("Reserved source biome feature wrapper collision");
        var m=new MethodNode(ACC_PRIVATE|ACC_STATIC|ACC_SYNTHETIC,name,desc,null,null);
        m.instructions.add(new VarInsnNode(ALOAD,0));if(set)m.instructions.add(new VarInsnNode(ALOAD,1));m.instructions.add(new LdcInsnNode(Type.getObjectType(owner.name)));
        m.instructions.add(new MethodInsnNode(INVOKESTATIC,BRIDGE,set?"add":"get",set?"("+B+F+"Ljava/lang/Class;)V":"("+B+"Ljava/lang/Class;)Ljava/util/List;",false));
        m.instructions.add(new InsnNode(set?RETURN:ARETURN));owner.methods.add(m);
    }
}
