package com.legacybridge.bridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

public final class LegacyStationAchievementPageTransform implements Opcodes {
    private static final String API="net/modificationstation/stationapi/api/",PAGE=API+"client/gui/screen/achievement/AchievementPage";
    private static final String IMPL="net/modificationstation/stationapi/impl/client/gui/screen/achievement/AchievementPageImpl";
    private static final String EVENT=API+"event/achievement/AchievementRegisterEvent",STAT=API+"registry/StatRegistry";
    private static final String OLD="net/minecraft/src/Achievement",NATIVE="net/minecraft/core/achievement/Achievement";
    private static final String ARR="[L"+NATIVE+";", OLDARR="[L"+OLD+";", RAW="(Ljava/lang/Object;)I";
    private static final String ADD="lb$addNativeAchievements";
    private LegacyStationAchievementPageTransform(){}
    public static byte[] transform(byte[] raw){
        ClassNode n=new ClassNode();new ClassReader(raw).accept(n,0);
        if(!n.name.equals(PAGE)&&!n.name.equals(IMPL))return raw;
        if(n.name.equals(IMPL)){
            int changed=0;
            for(MethodNode m:n.methods)if(m.name.equals("registerAchievements")&&m.desc.equals("(L"+EVENT+";)V")){
                FieldInsnNode old=null;MethodInsnNode add=null;int array=0,cast=0,lambda=0;
                for(AbstractInsnNode i:m.instructions.toArray()){
                    if(i instanceof FieldInsnNode f&&f.getOpcode()==GETSTATIC&&f.owner.equals("net/minecraft/src/AchievementList")&&f.name.equals("achievementList")&&f.desc.equals("Ljava/util/List;"))old=f;
                    if(i instanceof InvokeDynamicInsnNode a&&a.desc.equals("()Ljava/util/function/IntFunction;"))lambda++;
                    if(i instanceof MethodInsnNode c&&c.owner.equals("java/util/List")&&c.name.equals("toArray")&&c.desc.equals("(Ljava/util/function/IntFunction;)[Ljava/lang/Object;"))array++;
                    if(i instanceof TypeInsnNode t&&t.getOpcode()==CHECKCAST&&t.desc.equals(OLDARR))cast++;
                    if(i instanceof MethodInsnNode c&&c.owner.equals(PAGE)&&c.name.equals("addAchievements")&&c.desc.equals("("+OLDARR+")V"))add=c;
                }
                if(old==null||add==null||array!=1||cast!=1||lambda!=1)throw new IllegalStateException("Original source achievement page registration ABI mismatch");


                InsnList replacement=new InsnList();replacement.add(new VarInsnNode(ALOAD,0));
                replacement.add(new FieldInsnNode(GETFIELD,EVENT,"achievements","Ljava/util/List;"));
                replacement.add(new MethodInsnNode(INVOKESTATIC,"com/legacybridge/bridge/LegacyStationAchievementPage","stock","(Ljava/util/List;)"+ARR,false));
                m.instructions.insertBefore(old,replacement);
                for(AbstractInsnNode i=old;i!=add;){AbstractInsnNode next=i.getNext();m.instructions.remove(i);i=next;}
                add.name=ADD;add.desc="("+ARR+")V";changed++;
            }
            if(changed!=1)throw new IllegalStateException("Original source achievement page registration absent");
        }else{
            int addShape=0,ids=0,lambda=0;
            for(MethodNode m:n.methods){
                if(m.name.equals(ADD))throw new IllegalStateException("Reserved source native achievement append collision");
                if(m.name.equals("addAchievements")&&m.desc.equals("("+OLDARR+")V")){
                    for(AbstractInsnNode i:m.instructions.toArray())if(i instanceof MethodInsnNode c&&c.owner.equals("java/util/Collections")&&c.name.equals("addAll")&&c.desc.equals("(Ljava/util/Collection;[Ljava/lang/Object;)Z"))addShape++;
                }else if(m.name.equals("getAchievementIds")&&m.desc.equals("()Ljava/util/List;")){
                    for(AbstractInsnNode i:m.instructions.toArray())if(i instanceof InvokeDynamicInsnNode indy){
                        boolean target=false;
                        for(int j=0;j<indy.bsmArgs.length;j++)if(indy.bsmArgs[j] instanceof Handle h&&h.getOwner().equals(PAGE)&&h.getName().equals("lambda$getAchievementIds$0")&&h.getDesc().equals("(L"+OLD+";)I")){
                            indy.bsmArgs[j]=new Handle(h.getTag(),h.getOwner(),h.getName(),RAW,h.isInterface());target=true;
                        }
                        if(target){for(int j=0;j<indy.bsmArgs.length;j++)if(indy.bsmArgs[j] instanceof Type t&&t.getDescriptor().equals("(L"+OLD+";)I"))indy.bsmArgs[j]=Type.getMethodType(RAW);ids++;}
                    }
                }else if(m.name.equals("lambda$getAchievementIds$0")&&m.desc.equals("(L"+OLD+";)I")){
                    m.desc=RAW;m.instructions.clear();m.localVariables=null;m.visibleLocalVariableAnnotations=null;m.invisibleLocalVariableAnnotations=null;
                    m.instructions.add(new FieldInsnNode(GETSTATIC,STAT,"INSTANCE","L"+STAT+";"));m.instructions.add(new VarInsnNode(ALOAD,0));
                    m.instructions.add(new MethodInsnNode(INVOKEVIRTUAL,STAT,"getRawId",RAW,false));m.instructions.add(new InsnNode(IRETURN));lambda++;
                }
            }
            if(addShape!=1||ids!=1||lambda!=1)throw new IllegalStateException("Original source achievement page append/ID shape mismatch "+addShape+"/"+ids+"/"+lambda);
            MethodNode method=new MethodNode(ACC_PUBLIC|ACC_SYNTHETIC,ADD,"("+ARR+")V",null,null);
            method.instructions.add(new VarInsnNode(ALOAD,0));method.instructions.add(new FieldInsnNode(GETFIELD,PAGE,"achievements","Ljava/util/List;"));
            method.instructions.add(new VarInsnNode(ALOAD,1));method.instructions.add(new MethodInsnNode(INVOKESTATIC,"java/util/Collections","addAll","(Ljava/util/Collection;[Ljava/lang/Object;)Z",false));method.instructions.add(new InsnNode(POP));method.instructions.add(new InsnNode(RETURN));n.methods.add(method);
        }
        ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);n.accept(writer);return writer.toByteArray();
    }
}
