package com.legacybridge.bridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.util.EnumSet;



public final class LegacyStationOldToolTransform implements Opcodes {
    private static final String M="Lnet/minecraft/src/EnumToolMaterial;",OWNER="net/minecraft/src/EnumToolMaterial";
    private static final String API="net/modificationstation/stationapi/api/",ID="L"+API+"util/Identifier;",TAG="L"+API+"tag/TagKey;",STATE="L"+API+"block/BlockState;";
    private static final String SET="Lit/unimi/dsi/fastutil/objects/ReferenceSet;";
    private static final String BRIDGE="com/legacybridge/bridge/LegacyStationOldToolMaterials";
    private LegacyStationOldToolTransform(){}
    private record Verification(java.io.File file,long size,long modified,boolean verified){}
    private static Verification latest;
    public static synchronized boolean verifiedDistributionPresent(){
        var all=BabricBridge.detect();var root=all.stream().filter(m->"stationapi".equals(m.id)&&m.jar!=null).findFirst().orElse(null);
        if(root==null)return false;
        java.io.File file=root.jar;long size=file.length(),modified=file.lastModified();
        if(latest!=null&&latest.file.equals(file)&&latest.size==size&&latest.modified==modified)return latest.verified;
        boolean verified=LegacyStationOldFields.verifiedStation(all);latest=new Verification(file,size,modified,verified);return verified;
    }
    private enum Call {
        PARENTS("getParentMaterials","()"+LegacyStationOldToolTransform.SET,"parents","", "Ljava/lang/Object;",LegacyStationOldToolTransform.SET),
        TAG("getRequiredBlockTag","()"+LegacyStationOldToolTransform.TAG,"tag","", "Ljava/lang/Object;",LegacyStationOldToolTransform.TAG),
        INHERIT("inheritsFrom","(["+M+")"+M,"inherit","["+M,M,null),
        REQUIRE("requiredBlockTag","("+ID+")"+M,"requireTag","Ljava/lang/Object;",M,null),
        MATCH("matches","("+STATE+")Z","matches","Ljava/lang/Object;","Z",null);
        final String legacy,desc,bridge,arg,ret,cast;
        Call(String legacy,String desc,String bridge,String arg,String ret,String cast){this.legacy=legacy;this.desc=desc;this.bridge=bridge;this.arg=arg;this.ret=ret;this.cast=cast;}
        String wrapper(){return "lb$oldStation$"+bridge;}
        String staticDesc(){return "("+M+desc.substring(1);}
        static Call find(String name,String desc){for(Call c:values())if(c.legacy.equals(name)&&c.desc.equals(desc))return c;return null;}
    }
    public static byte[] transform(byte[] raw){
        ClassNode node=new ClassNode();new ClassReader(raw).accept(node,0);
        EnumSet<Call> calls=EnumSet.noneOf(Call.class);boolean itf=(node.access&ACC_INTERFACE)!=0;
        for(MethodNode method:node.methods)for(AbstractInsnNode insn:method.instructions.toArray()){
            if(insn instanceof MethodInsnNode m&&m.getOpcode()==INVOKEVIRTUAL&&m.owner.equals(OWNER)){
                Call c=Call.find(m.name,m.desc);if(c==null)continue;calls.add(c);
                m.setOpcode(INVOKESTATIC);m.owner=node.name;m.name=c.wrapper();m.desc=c.staticDesc();m.itf=itf;
            }else if(insn instanceof InvokeDynamicInsnNode indy){
                for(int i=0;i<indy.bsmArgs.length;i++)if(indy.bsmArgs[i] instanceof Handle h&&h.getTag()==H_INVOKEVIRTUAL&&h.getOwner().equals(OWNER)){
                    Call c=Call.find(h.getName(),h.getDesc());if(c==null)continue;calls.add(c);
                    indy.bsmArgs[i]=new Handle(H_INVOKESTATIC,node.name,c.wrapper(),c.staticDesc(),itf);
                }
            }
        }
        if(calls.isEmpty())return raw;
        for(Call c:calls){
            String name=c.wrapper(),desc=c.staticDesc();
            for(MethodNode m:node.methods)if(m.name.equals(name)&&m.desc.equals(desc))throw new IllegalStateException("Reserved old Station tool material wrapper collision");
            var m=new MethodNode(ACC_PRIVATE|ACC_STATIC|ACC_SYNTHETIC,name,desc,null,null);
            m.instructions.add(new VarInsnNode(ALOAD,0));if(!c.arg.isEmpty())m.instructions.add(new VarInsnNode(ALOAD,1));
            m.instructions.add(new LdcInsnNode(Type.getObjectType(node.name)));
            m.instructions.add(new MethodInsnNode(INVOKESTATIC,BRIDGE,c.bridge,"("+M+c.arg+"Ljava/lang/Class;)"+c.ret,false));
            if(c.cast!=null)m.instructions.add(new TypeInsnNode(CHECKCAST,Type.getType(c.cast).getInternalName()));
            m.instructions.add(new InsnNode(c.ret.equals("Z")?IRETURN:ARETURN));node.methods.add(m);
        }
        ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);node.accept(writer);return writer.toByteArray();
    }
}
