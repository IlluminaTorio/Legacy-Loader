package com.legacybridge.bridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

public final class LegacyStationContentTransform {
    private static final String API="net/modificationstation/stationapi/api/";
    private static final String BRIDGE="com/legacybridge/bridge/LegacyStationContent";
    private static final String BLOCK="net/minecraft/src/Block";
    private static final String ITEM="net/minecraft/src/Item";
    private static final String IDENT="L"+API+"util/Identifier;";
    private static final String NS="L"+API+"util/Namespace;";
    private LegacyStationContentTransform() {}

    public static byte[] transform(byte[] bytes) {
        ClassNode node=new ClassNode();new ClassReader(bytes).accept(node,0);
        boolean changed=false;
        for(MethodNode method:node.methods) {
            if(node.name.equals("net/modificationstation/stationapi/impl/vanillafix/block/VanillaBlockFixImpl")
                    &&(method.name.equals("lambda$registerBlockItems$3")||method.name.equals("lambda$registerBlockItems$4"))
                    &&method.desc.equals("(L"+API+"event/registry/BlockItemRegistryEvent;L"+BLOCK+";)V")) {
                method.instructions.clear();method.tryCatchBlocks.clear();if(method.localVariables!=null)method.localVariables.clear();
                method.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));method.instructions.add(new VarInsnNode(Opcodes.ALOAD,1));
                method.instructions.add(new InsnNode(method.name.endsWith("$4")?Opcodes.ICONST_1:Opcodes.ICONST_0));
                method.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/bridge/LegacyStationBlockItems","registerVanilla","(Ljava/lang/Object;L"+BLOCK+";Z)V",false));
                method.instructions.add(new InsnNode(Opcodes.RETURN));changed=true;continue;
            }
            int identifierIndex=-1,identifiers=0,local=1;
            if(method.name.equals("<init>"))for(Type arg:Type.getArgumentTypes(method.desc)) {if(arg.getDescriptor().equals(IDENT)){identifierIndex=local;identifiers++;}local+=arg.getSize();}

            if(node.name.equals(API+"registry/SimpleRegistry")&&method.name.equals("set")&&method.desc.equals("(IL"+API+"registry/RegistryKey;Ljava/lang/Object;Lcom/mojang/serialization/Lifecycle;Z)L"+API+"registry/RegistryEntry$Reference;")) {
                InsnList prelude=new InsnList();prelude.add(new VarInsnNode(Opcodes.ALOAD,0));prelude.add(new VarInsnNode(Opcodes.ILOAD,1));prelude.add(new VarInsnNode(Opcodes.ALOAD,3));
                prelude.add(new MethodInsnNode(Opcodes.INVOKESTATIC,BRIDGE,"reserveRegistryEntry","(Ljava/lang/Object;ILjava/lang/Object;)V",false));
                method.instructions.insert(prelude);changed=true;
            }
            for(AbstractInsnNode insn:method.instructions.toArray()) {
                if(insn instanceof MethodInsnNode call) {
                    if(identifiers==1&&call.getOpcode()==Opcodes.INVOKESTATIC&&call.name.equals("getNextId")&&call.desc.equals("()I")&&(call.owner.equals(API+"template/item/ItemTemplate")||call.owner.equals(API+"template/block/BlockTemplate"))) {
                        boolean item=call.owner.contains("/item/");method.instructions.insertBefore(call,new VarInsnNode(Opcodes.ALOAD,identifierIndex));call.owner=BRIDGE;call.name=item?"allocateItem":"allocateBlock";call.desc="(Ljava/lang/Object;)I";call.itf=false;changed=true;
                    }
                    if(call.name.equals("setTranslationKey")&&(call.desc.equals("("+NS+"Ljava/lang/String;)L"+ITEM+";")||call.desc.equals("("+NS+"Ljava/lang/String;)L"+BLOCK+";")||call.desc.equals("("+IDENT+")L"+ITEM+";")||call.desc.equals("("+IDENT+")L"+BLOCK+";"))) {
                        boolean item=call.desc.endsWith("L"+ITEM+";"),single=call.desc.startsWith("("+IDENT+")");
                        call.setOpcode(Opcodes.INVOKESTATIC);call.owner=BRIDGE;call.name="set"+(item?"Item":"Block")+"Translation"+(single?"Identifier":"Key");call.desc=single?"(Ljava/lang/Object;Ljava/lang/Object;)L"+(item?ITEM:BLOCK)+";":"(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;)L"+(item?ITEM:BLOCK)+";";call.itf=false;changed=true;
                    }
                    String replacement=toggleMethod(call.owner,call.name,call.desc);
                    if(replacement!=null) {
                        AbstractInsnNode prior=call.getPrevious();
                        while(prior!=null&&prior.getOpcode()<0)prior=prior.getPrevious();
                        if(prior instanceof TypeInsnNode cast&&cast.getOpcode()==Opcodes.CHECKCAST&&cast.desc.equals(API+"block/StationBlockItemsBlock"))cast.desc=BLOCK;
                        call.setOpcode(Opcodes.INVOKESTATIC);call.owner=BRIDGE;call.desc=replacement;call.itf=false;changed=true;
                    }
                } else if(insn instanceof InvokeDynamicInsnNode indy) {
                    for(int i=0;i<indy.bsmArgs.length;i++) if(indy.bsmArgs[i] instanceof Handle handle) {
                        String replacement=toggleMethod(handle.getOwner(),handle.getName(),handle.getDesc());
                        if(replacement!=null) {indy.bsmArgs[i]=new Handle(Opcodes.H_INVOKESTATIC,BRIDGE,handle.getName(),replacement,false);changed=true;}
                    }
                }
            }
        }
        if(!changed)return bytes;
        ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);node.accept(writer);return writer.toByteArray();
    }

    private static String toggleMethod(String owner,String name,String descriptor) {
        if(!owner.equals(API+"block/StationBlockItemsBlock")&&!owner.equals(API+"block/BlockItemToggle")&&!owner.equals(BLOCK))return null;
        if(name.equals("disableAutoItemRegistration")&&descriptor.equals("()L"+BLOCK+";"))return "(L"+BLOCK+";)L"+BLOCK+";";
        if(name.equals("isAutoItemRegistrationDisabled")&&descriptor.equals("()Z"))return "(L"+BLOCK+";)Z";
        return null;
    }
}
