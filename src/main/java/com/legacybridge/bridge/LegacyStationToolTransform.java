package com.legacybridge.bridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;





public final class LegacyStationToolTransform implements Opcodes {
    private static final String API="net/modificationstation/stationapi/api/item/tool/";
    private static final String MATERIAL="net/minecraft/src/EnumToolMaterial";
    private static final String M="L"+MATERIAL+";",LEVEL=API+"ToolLevel",L="L"+LEVEL+";";
    private static final String FACTORY=API+"ToolMaterialFactory";
    private static final String ACCESSOR="net/modificationstation/stationapi/mixin/tools/ToolMaterialAccessor";
    private static final String BRIDGE="com/legacybridge/bridge/LegacyStationToolMaterials";
    private static final String SET="("+L+")"+M,GET="()"+L;
    private static final String CREATE="(Ljava/lang/String;IIIFI)"+M;
    private LegacyStationToolTransform(){}
    private record Verification(java.io.File file,long size,long modified,boolean verified){}
    private static Verification latest;



    public static synchronized boolean verifiedDistributionPresent(){
        var root=BabricBridge.detect().stream().filter(m->"stationapi".equals(m.id)&&m.jar!=null).findFirst().orElse(null);
        if(root==null)return false;
        java.io.File file=root.jar;long size=file.length(),modified=file.lastModified();
        if(latest!=null&&latest.file.equals(file)&&latest.size==size&&latest.modified==modified)return latest.verified;
        boolean verified=LegacyRetroFurnaceCompat.verifiedStationPresent();
        latest=new Verification(file,size,modified,verified);return verified;
    }


    public static byte[] transform(byte[] raw,boolean exactToolsDistribution){
        ClassNode node=new ClassNode();new ClassReader(raw).accept(node,0);
        boolean changed=false,needsSet=false,needsGet=false;int factories=0;
        boolean ownerInterface=(node.access&ACC_INTERFACE)!=0;
        for(MethodNode method:node.methods)for(AbstractInsnNode insn:method.instructions.toArray()){
            if(insn instanceof MethodInsnNode call){
                if(exactToolsDistribution&&node.name.equals(FACTORY)&&method.name.equals("create")
                        &&method.desc.equals("(Ljava/lang/String;IIFI)"+M)&&call.getOpcode()==INVOKESTATIC
                        &&call.owner.equals(ACCESSOR)&&call.name.equals("stationapi_create")&&call.desc.equals(CREATE)){
                    method.instructions.insertBefore(call,new LdcInsnNode(Type.getObjectType(node.name)));
                    call.owner=BRIDGE;call.name="create";call.desc="(Ljava/lang/String;IIIFILjava/lang/Class;)"+M;call.itf=false;
                    factories++;changed=true;
                }else if(call.getOpcode()==INVOKEVIRTUAL&&call.owner.equals(MATERIAL)){
                    if(call.name.equals("toolLevel")&&call.desc.equals(SET)){
                        call.setOpcode(INVOKESTATIC);call.owner=node.name;call.name="lb$stationSetToolLevel";call.desc="("+M+L+")"+M;call.itf=ownerInterface;needsSet=changed=true;
                    }else if(call.name.equals("getToolLevel")&&call.desc.equals(GET)){
                        call.setOpcode(INVOKESTATIC);call.owner=node.name;call.name="lb$stationGetToolLevel";call.desc="("+M+")"+L;call.itf=ownerInterface;needsGet=changed=true;
                    }
                }
            }else if(insn instanceof InvokeDynamicInsnNode indy){
                for(int i=0;i<indy.bsmArgs.length;i++)if(indy.bsmArgs[i] instanceof Handle h&&h.getTag()==H_INVOKEVIRTUAL&&h.getOwner().equals(MATERIAL)){
                    if(h.getName().equals("toolLevel")&&h.getDesc().equals(SET)){
                        indy.bsmArgs[i]=new Handle(H_INVOKESTATIC,node.name,"lb$stationSetToolLevel","("+M+L+")"+M,ownerInterface);needsSet=changed=true;
                    }else if(h.getName().equals("getToolLevel")&&h.getDesc().equals(GET)){
                        indy.bsmArgs[i]=new Handle(H_INVOKESTATIC,node.name,"lb$stationGetToolLevel","("+M+")"+L,ownerInterface);needsGet=changed=true;
                    }
                }
            }
        }
        if(exactToolsDistribution&&node.name.equals(FACTORY)&&factories!=1)
            throw new IllegalStateException("Exact StationAPI material accessor call missing: "+factories);
        if(!changed)return raw;
        if(needsSet)add(node,true);
        if(needsGet)add(node,false);
        ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);node.accept(writer);return writer.toByteArray();
    }
    private static void add(ClassNode owner,boolean set){
        String name=set?"lb$stationSetToolLevel":"lb$stationGetToolLevel";
        String desc=set?"("+M+L+")"+M:"("+M+")"+L;
        for(MethodNode m:owner.methods)if(m.name.equals(name)&&m.desc.equals(desc))throw new IllegalStateException("Reserved StationAPI tool material wrapper collision");
        var method=new MethodNode(ACC_PRIVATE|ACC_STATIC|ACC_SYNTHETIC,name,desc,null,null);
        method.instructions.add(new VarInsnNode(ALOAD,0));
        if(set)method.instructions.add(new VarInsnNode(ALOAD,1));
        method.instructions.add(new LdcInsnNode(Type.getObjectType(owner.name)));
        method.instructions.add(new MethodInsnNode(INVOKESTATIC,BRIDGE,set?"set":"get",set?"("+M+"Ljava/lang/Object;Ljava/lang/Class;)"+M:"("+M+"Ljava/lang/Class;)Ljava/lang/Object;",false));
        if(!set)method.instructions.add(new TypeInsnNode(CHECKCAST,LEVEL));
        method.instructions.add(new InsnNode(ARETURN));owner.methods.add(method);
    }
}
