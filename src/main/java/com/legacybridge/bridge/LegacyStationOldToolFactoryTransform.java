package com.legacybridge.bridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;




public final class LegacyStationOldToolFactoryTransform implements Opcodes {
    private static final String M="Lnet/minecraft/src/EnumToolMaterial;",OWNER="net/minecraft/src/EnumToolMaterial";
    private static final String API="net/modificationstation/stationapi/api/",FACTORY=API+"item/tool/ToolMaterialFactory",ENUM=API+"factory/EnumFactory";
    private static final String BRIDGE="com/legacybridge/bridge/LegacyStationOldToolFactory";
    private static final String CREATE="(Ljava/lang/String;IIFI)"+M,VALUES="()["+M,VALUEOF="(Ljava/lang/String;)"+M;
    private LegacyStationOldToolFactoryTransform(){}
    public static byte[] transform(byte[] raw,boolean exactToolsDistribution){
        ClassNode node=new ClassNode();new ClassReader(raw).accept(node,0);boolean changed=false,needsValues=false,needsValueOf=false,itf=(node.access&ACC_INTERFACE)!=0;int matched=0;
        for(MethodNode m:node.methods){
            if(exactToolsDistribution&&node.name.equals(FACTORY)&&m.name.equals("create")&&m.desc.equals(CREATE)){
                int factoryCalls=0,casts=0;boolean materialLiteral=false;
                for(AbstractInsnNode n:m.instructions.toArray()){
                    if(n instanceof MethodInsnNode c&&c.getOpcode()==INVOKESTATIC&&c.owner.equals(ENUM)&&c.name.equals("addEnum")&&c.desc.equals("(Ljava/lang/Class;Ljava/lang/String;[Ljava/lang/Class;[Ljava/lang/Object;)Ljava/lang/Enum;"))factoryCalls++;
                    if(n instanceof TypeInsnNode c&&c.getOpcode()==CHECKCAST&&c.desc.equals(OWNER))casts++;
                    if(n instanceof LdcInsnNode c&&c.cst instanceof Type t&&t.getSort()==Type.OBJECT&&t.getInternalName().equals(OWNER))materialLiteral=true;
                }
                if(factoryCalls!=1||casts!=1||!materialLiteral)throw new IllegalStateException("Exact old StationAPI EnumFactory material call missing");



                m.instructions.clear();m.tryCatchBlocks.clear();if(m.localVariables!=null)m.localVariables.clear();m.visibleLocalVariableAnnotations=null;m.invisibleLocalVariableAnnotations=null;
                for(int i=0;i<5;i++)m.instructions.add(new VarInsnNode(i==0?ALOAD:i==3?FLOAD:ILOAD,i));
                m.instructions.add(new LdcInsnNode(Type.getObjectType(node.name)));
                m.instructions.add(new MethodInsnNode(INVOKESTATIC,BRIDGE,"create","(Ljava/lang/String;IIFILjava/lang/Class;)"+M,false));
                m.instructions.add(new InsnNode(ARETURN));matched++;changed=true;continue;
            }
            for(AbstractInsnNode n:m.instructions.toArray()){
                if(n instanceof MethodInsnNode c&&c.getOpcode()==INVOKESTATIC&&c.owner.equals(OWNER)){
                    if(c.name.equals("values")&&c.desc.equals(VALUES)){c.owner=node.name;c.name="lb$oldStationValues";c.itf=itf;needsValues=changed=true;}
                    else if(c.name.equals("valueOf")&&c.desc.equals(VALUEOF)){c.owner=node.name;c.name="lb$oldStationValueOf";c.itf=itf;needsValueOf=changed=true;}
                }else if(n instanceof InvokeDynamicInsnNode indy){
                    for(int i=0;i<indy.bsmArgs.length;i++)if(indy.bsmArgs[i] instanceof Handle h&&h.getTag()==H_INVOKESTATIC&&h.getOwner().equals(OWNER)){
                        if(h.getName().equals("values")&&h.getDesc().equals(VALUES)){indy.bsmArgs[i]=new Handle(H_INVOKESTATIC,node.name,"lb$oldStationValues",VALUES,itf);needsValues=changed=true;}
                        else if(h.getName().equals("valueOf")&&h.getDesc().equals(VALUEOF)){indy.bsmArgs[i]=new Handle(H_INVOKESTATIC,node.name,"lb$oldStationValueOf",VALUEOF,itf);needsValueOf=changed=true;}
                    }
                }
            }
        }
        if(exactToolsDistribution&&node.name.equals(FACTORY)&&matched!=1)throw new IllegalStateException("Exact old StationAPI material factory missing: "+matched);
        if(!changed)return raw;if(needsValues)add(node,true);if(needsValueOf)add(node,false);
        ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);node.accept(writer);return writer.toByteArray();
    }
    private static void add(ClassNode owner,boolean values){
        String name=values?"lb$oldStationValues":"lb$oldStationValueOf",desc=values?VALUES:VALUEOF;
        for(MethodNode m:owner.methods)if(m.name.equals(name)&&m.desc.equals(desc))throw new IllegalStateException("Reserved old Station tool material table wrapper collision");
        var m=new MethodNode(ACC_PRIVATE|ACC_STATIC|ACC_SYNTHETIC,name,desc,null,null);
        if(!values)m.instructions.add(new VarInsnNode(ALOAD,0));m.instructions.add(new LdcInsnNode(Type.getObjectType(owner.name)));
        m.instructions.add(new MethodInsnNode(INVOKESTATIC,BRIDGE,values?"values":"valueOf",values?"(Ljava/lang/Class;)["+M:"(Ljava/lang/String;Ljava/lang/Class;)"+M,false));m.instructions.add(new InsnNode(ARETURN));owner.methods.add(m);
    }
}
