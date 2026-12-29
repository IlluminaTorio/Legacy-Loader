package com.legacybridge.bridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

public final class LegacyStationStateTransform {
    private static final String API="net/modificationstation/stationapi/api/";
    private static final String STATE=API+"block/BlockState";
    private static final String MANAGER=API+"state/StateManager";
    private static final String REFERENCE=API+"registry/RegistryEntry$Reference";
    private static final String BLOCK="net/minecraft/src/Block";
    private static final String ITEM="net/minecraft/src/Item", STACK="net/minecraft/src/ItemStack", ITEM_TAGS="com/legacybridge/bridge/LegacyStationItemTags";
    private static final String BRIDGE="com/legacybridge/bridge/LegacyStationState";
    private LegacyStationStateTransform(){}

    public static byte[] transform(byte[] bytes) {
        ClassNode node=new ClassNode();new ClassReader(bytes).accept(node,0);
        boolean changed=false,needsDefault=false,needsManager=false,needsPackedPosition=false,needsWorldGet=false,needsWorldSet=false,needsWorldSetRaw=false,needsRegistryEntry=false,needsItemRegistryEntry=false;
        for(MethodNode method:node.methods)for(AbstractInsnNode insn:method.instructions.toArray()) {
            if(insn instanceof TypeInsnNode instance&&instance.getOpcode()==Opcodes.INSTANCEOF&&instance.desc.equals(API+"world/BlockStateView")&&!node.name.startsWith("net/modificationstation/stationapi/")){
                method.instructions.insertBefore(instance,new LdcInsnNode(Type.getObjectType(instance.desc)));
                method.instructions.set(instance,new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/bridge/LegacyStationWorldState","isView","(Ljava/lang/Object;Ljava/lang/Class;)Z",false));changed=true;
            }else if(insn instanceof TypeInsnNode cast&&cast.getOpcode()==Opcodes.CHECKCAST&&cast.desc.equals(API+"world/BlockStateView")&&!node.name.startsWith("net/modificationstation/stationapi/")){
                method.instructions.insertBefore(cast,new LdcInsnNode(Type.getObjectType(cast.desc)));
                method.instructions.insertBefore(cast,new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/bridge/LegacyStationWorldState","asView","(Ljava/lang/Object;Ljava/lang/Class;)Ljava/lang/Object;",false));changed=true;
            }else if(insn instanceof FieldInsnNode field&&field.getOpcode()==Opcodes.GETSTATIC&&field.owner.equals(BLOCK)&&field.name.equals("STATE_IDS")&&field.desc.equals("L"+API+"util/collection/IdList;")){
                String list=API+"util/collection/IdList";
                if(node.name.equals(API+"block/States")&&method.name.equals("<clinit>")){
                    InsnList create=new InsnList();create.add(new TypeInsnNode(Opcodes.NEW,list));create.add(new InsnNode(Opcodes.DUP));create.add(new MethodInsnNode(Opcodes.INVOKESPECIAL,list,"<init>","()V",false));method.instructions.insertBefore(field,create);method.instructions.remove(field);
                }else field.owner=API+"block/States";
                changed=true;
            }else if(insn instanceof MethodInsnNode ctor&&node.name.equals(API+"block/Air")&&method.name.equals("<init>")&&ctor.getOpcode()==Opcodes.INVOKESPECIAL&&ctor.owner.equals(BLOCK)&&ctor.name.equals("<init>")&&ctor.desc.equals("(ILnet/minecraft/src/Material;)V")){
                method.instructions.insertBefore(ctor,new InsnNode(Opcodes.ICONST_1));ctor.desc="(ILnet/minecraft/src/Material;Z)V";changed=true;
            }else if(insn instanceof MethodInsnNode harvest&&harvest.getOpcode()==Opcodes.INVOKESPECIAL&&harvest.name.equals("afterBreak")
                  &&(harvest.owner.equals(BLOCK)||harvest.owner.equals(API+"template/block/TemplateBlock"))
                  &&harvest.desc.equals("(Lnet/minecraft/core/world/World;Lnet/minecraft/core/entity/player/Player;IIIL"+STATE+";I)V")){
                    harvest.setOpcode(Opcodes.INVOKESTATIC);harvest.owner="com/legacybridge/bridge/LegacyStationHarvest";harvest.name="base";
                    harvest.desc="(L"+BLOCK+";Lnet/minecraft/core/world/World;Lnet/minecraft/core/entity/player/Player;IIILjava/lang/Object;I)V";harvest.itf=false;changed=true;
            }else if(insn instanceof MethodInsnNode call&&(call.getOpcode()==Opcodes.INVOKEVIRTUAL||call.getOpcode()==Opcodes.INVOKEINTERFACE)) {
                String tag="L"+API+"tag/TagKey;",context="L"+API+"tag/context/TagEvaluationContext;";
                if(call.owner.equals(STACK)&&call.name.equals("isIn")&&(call.desc.equals("("+tag+")Z")||call.desc.equals("("+tag+context+")Z"))){
                    boolean explicit=call.desc.equals("("+tag+context+")Z");call.setOpcode(Opcodes.INVOKESTATIC);call.owner=ITEM_TAGS;call.desc="(L"+STACK+";Ljava/lang/Object;"+(explicit?"Ljava/lang/Object;":"")+")Z";call.itf=false;changed=true;
                }else if(call.owner.equals(STACK)&&call.name.equals("streamTags")&&(call.desc.equals("()Ljava/util/stream/Stream;")||call.desc.equals("("+context+")Ljava/util/stream/Stream;"))){
                    boolean explicit=call.desc.equals("("+context+")Ljava/util/stream/Stream;");call.setOpcode(Opcodes.INVOKESTATIC);call.owner=ITEM_TAGS;call.desc="(L"+STACK+";"+(explicit?"Ljava/lang/Object;":"")+")Ljava/util/stream/Stream;";call.itf=false;changed=true;
                }else if((call.owner.equals(ITEM)||call.owner.equals(STACK))&&call.name.equals("getRegistryEntry")&&call.desc.equals("()L"+REFERENCE+";")){
                    call.setOpcode(Opcodes.INVOKESTATIC);call.owner=node.name;call.name="lb$stationItemRegistryEntry";call.desc="(Ljava/lang/Object;)L"+REFERENCE+";";call.itf=(node.access&Opcodes.ACC_INTERFACE)!=0;needsItemRegistryEntry=changed=true;
                }else if(call.owner.equals(API+"world/BlockStateView")&&call.name.equals("getBlockState")&&(call.desc.equals("(III)L"+STATE+";")||call.desc.equals("(Lnet/minecraft/core/world/chunk/ChunkPosition;)L"+STATE+";"))){
                    boolean position=call.desc.startsWith("(L");call.setOpcode(Opcodes.INVOKESTATIC);call.owner="com/legacybridge/bridge/LegacyStationWorldState";call.name=position?"getViewPosition":"getView";call.desc="(Ljava/lang/Object;"+(position?"Lnet/minecraft/core/world/chunk/ChunkPosition;":"III")+")Ljava/lang/Object;";call.itf=false;method.instructions.insert(call,new TypeInsnNode(Opcodes.CHECKCAST,STATE));changed=true;
                }else if(!node.name.startsWith("net/modificationstation/stationapi/")&&call.owner.equals("net/minecraft/core/world/chunk/Chunk")&&(call.name.equals("setBlockStateWithMetadata")||call.name.equals("setBlockState")||call.name.equals("setBlock"))&&call.desc.equals("(IIIL"+STATE+";I)L"+STATE+";")){
                    call.setOpcode(Opcodes.INVOKESTATIC);call.owner="com/legacybridge/bridge/LegacyStationWorldState";call.name="setChunkStateMeta";call.desc="(Lnet/minecraft/core/world/chunk/Chunk;IIILjava/lang/Object;I)Ljava/lang/Object;";call.itf=false;method.instructions.insert(call,new TypeInsnNode(Opcodes.CHECKCAST,STATE));changed=true;
                }else if(!node.name.startsWith("net/modificationstation/stationapi/")&&call.owner.equals("net/minecraft/core/world/chunk/Chunk")&&call.name.equals("setBlockState")&&call.desc.equals("(IIIL"+STATE+";)L"+STATE+";")){
                    call.setOpcode(Opcodes.INVOKESTATIC);call.owner="com/legacybridge/bridge/LegacyStationWorldState";call.name="setChunkState";call.desc="(Lnet/minecraft/core/world/chunk/Chunk;IIILjava/lang/Object;)Ljava/lang/Object;";call.itf=false;method.instructions.insert(call,new TypeInsnNode(Opcodes.CHECKCAST,STATE));changed=true;
                }else if(!node.name.startsWith("net/modificationstation/stationapi/")&&call.owner.equals("net/minecraft/core/world/chunk/Chunk")&&call.name.equals("getBlockState")&&call.desc.equals("(III)L"+STATE+";")){
                    call.setOpcode(Opcodes.INVOKESTATIC);call.owner="com/legacybridge/bridge/LegacyStationWorldState";call.name="getChunkState";call.desc="(Lnet/minecraft/core/world/chunk/Chunk;III)Ljava/lang/Object;";call.itf=false;method.instructions.insert(call,new TypeInsnNode(Opcodes.CHECKCAST,STATE));changed=true;
                }else if(call.owner.equals("net/minecraft/core/world/World")&&(call.name.equals("getBottomSectionCoord")||call.name.equals("getTopSectionCoord"))&&call.desc.equals("()I")){
                    call.setOpcode(Opcodes.INVOKESTATIC);call.owner="com/legacybridge/bridge/LegacyStationWorldState";call.name=call.name.equals("getBottomSectionCoord")?"bottomSection":"topSection";call.desc="(Lnet/minecraft/core/world/World;)I";call.itf=false;changed=true;
                }else if(call.owner.equals("net/minecraft/core/world/World")&&(call.name.equals("getBottomY")||call.name.equals("getTopY"))&&call.desc.equals("()I")){
                    call.setOpcode(Opcodes.INVOKESTATIC);call.owner="com/legacybridge/bridge/LegacyStationWorldState";call.name=call.name.equals("getBottomY")?"bottomY":"topY";call.desc="(Lnet/minecraft/core/world/World;)I";call.itf=false;changed=true;
                }else if(!node.name.equals(API+"item/ItemPlacementContext")&&call.owner.equals("net/minecraft/core/world/World")&&call.name.equals("getBlockState")&&call.desc.equals("(Lnet/minecraft/core/world/chunk/ChunkPosition;)L"+STATE+";")){
                    call.setOpcode(Opcodes.INVOKESTATIC);call.owner="com/legacybridge/bridge/LegacyStationWorldState";call.name="getPosition";call.desc="(Lnet/minecraft/core/world/World;Lnet/minecraft/core/world/chunk/ChunkPosition;)Ljava/lang/Object;";call.itf=false;method.instructions.insert(call,new TypeInsnNode(Opcodes.CHECKCAST,STATE));changed=true;
                }else if(call.owner.equals("net/minecraft/core/world/World")&&(call.name.equals("setBlockState")||call.name.equals("setBlockStateWithoutNotifyingNeighbors"))&&call.desc.equals("(Lnet/minecraft/core/world/chunk/ChunkPosition;L"+STATE+";)L"+STATE+";")){
                    boolean notify=call.name.equals("setBlockState");call.setOpcode(Opcodes.INVOKESTATIC);call.owner="com/legacybridge/bridge/LegacyStationWorldState";call.name=notify?"setPosition":"setPositionRaw";call.desc="(Lnet/minecraft/core/world/World;Lnet/minecraft/core/world/chunk/ChunkPosition;Ljava/lang/Object;)Ljava/lang/Object;";call.itf=false;method.instructions.insert(call,new TypeInsnNode(Opcodes.CHECKCAST,STATE));changed=true;
                }else if(call.owner.equals("net/minecraft/core/world/World")&&call.name.equals("getBlockState")&&call.desc.equals("(III)L"+STATE+";")){
                    call.setOpcode(Opcodes.INVOKESTATIC);call.owner=node.name;call.name="lb$stationWorldGet";call.desc="(Lnet/minecraft/core/world/World;III)L"+STATE+";";call.itf=(node.access&Opcodes.ACC_INTERFACE)!=0;needsWorldGet=changed=true;
                }else if(call.owner.equals("net/minecraft/core/world/World")&&call.name.equals("setBlockState")&&call.desc.equals("(IIIL"+STATE+";I)L"+STATE+";")){
                    call.setOpcode(Opcodes.INVOKESTATIC);call.owner="com/legacybridge/bridge/LegacyStationWorldState";call.name="setWithMeta";call.desc="(Lnet/minecraft/core/world/World;IIILjava/lang/Object;I)Ljava/lang/Object;";call.itf=false;method.instructions.insert(call,new TypeInsnNode(Opcodes.CHECKCAST,STATE));changed=true;
                }else if(call.owner.equals("net/minecraft/core/world/World")&&(call.name.equals("setBlockState")||call.name.equals("setBlockStateWithNotify")||call.name.equals("setBlockStateWithoutNotifyingNeighbors"))&&call.desc.equals("(IIIL"+STATE+";)L"+STATE+";")){
                    boolean notify=!call.name.equals("setBlockStateWithoutNotifyingNeighbors");call.setOpcode(Opcodes.INVOKESTATIC);call.owner=node.name;call.name=notify?"lb$stationWorldSet":"lb$stationWorldSetRaw";call.desc="(Lnet/minecraft/core/world/World;IIIL"+STATE+";)L"+STATE+";";call.itf=(node.access&Opcodes.ACC_INTERFACE)!=0;if(notify)needsWorldSet=true;else needsWorldSetRaw=true;changed=true;
                }else if(call.owner.equals("net/minecraft/core/world/chunk/ChunkPosition")&&call.name.equals("asLong")&&call.desc.equals("()J")){
                    call.setOpcode(Opcodes.INVOKESTATIC);call.owner=node.name;call.name="lb$stationPackedPosition";call.desc="(Lnet/minecraft/core/world/chunk/ChunkPosition;)J";call.itf=(node.access&Opcodes.ACC_INTERFACE)!=0;needsPackedPosition=changed=true;
                }else if(call.owner.equals(BLOCK)&&call.name.equals("getRegistryEntry")&&call.desc.equals("()L"+REFERENCE+";")){
                    if(node.name.equals(API+"block/AbstractBlockState")&&replaceRegistryTagCall(method,call))changed=true;
                    else {call.setOpcode(Opcodes.INVOKESTATIC);call.owner=node.name;call.name="lb$stationRegistryEntry";call.desc="(Ljava/lang/Object;)L"+REFERENCE+";";call.itf=(node.access&Opcodes.ACC_INTERFACE)!=0;needsRegistryEntry=changed=true;}
                }else if(call.name.equals("getDefaultState")&&call.desc.equals("()L"+STATE+";")&&!call.owner.equals(MANAGER)){
                    call.setOpcode(Opcodes.INVOKESTATIC);call.owner=node.name;call.name="lb$stationDefaultState";call.desc="(Ljava/lang/Object;)L"+STATE+";";call.itf=(node.access&Opcodes.ACC_INTERFACE)!=0;needsDefault=changed=true;
                }else if(call.name.equals("getStateManager")&&call.desc.equals("()L"+MANAGER+";")){
                    call.setOpcode(Opcodes.INVOKESTATIC);call.owner=node.name;call.name="lb$stationStateManager";call.desc="(Ljava/lang/Object;)L"+MANAGER+";";call.itf=(node.access&Opcodes.ACC_INTERFACE)!=0;needsManager=changed=true;
                }else if(call.name.equals("setDefaultState")&&call.desc.equals("(L"+STATE+";)V")){
                    call.setOpcode(Opcodes.INVOKESTATIC);call.owner=BRIDGE;call.desc="(Ljava/lang/Object;Ljava/lang/Object;)V";call.itf=false;changed=true;
                }else if(call.name.equals("setLuminance")&&call.desc.equals("(Ljava/util/function/ToIntFunction;)L"+BLOCK+";")){
                    call.setOpcode(Opcodes.INVOKESTATIC);call.owner=BRIDGE;call.desc="(Ljava/lang/Object;Ljava/util/function/ToIntFunction;)L"+BLOCK+";";call.itf=false;changed=true;
                }else if(node.name.equals(API+"block/AbstractBlockState")&&call.owner.equals("net/modificationstation/stationapi/impl/block/StationFlatteningBlockInternal")&&call.name.equals("stationapi_getLuminanceProvider")&&call.desc.equals("()Ljava/util/function/ToIntFunction;")){
                    AbstractInsnNode prior=call.getPrevious();while(prior!=null&&prior.getOpcode()<0)prior=prior.getPrevious();
                    if(prior instanceof TypeInsnNode cast&&cast.getOpcode()==Opcodes.CHECKCAST&&cast.desc.equals(call.owner)){
                        cast.desc=BLOCK;call.setOpcode(Opcodes.INVOKESTATIC);call.owner=BRIDGE;call.name="luminanceProvider";call.desc="(L"+BLOCK+";)Ljava/util/function/ToIntFunction;";call.itf=false;changed=true;
                    }
                }
            }else if(insn instanceof InvokeDynamicInsnNode indy&&node.name.equals(STATE)){
                for(int i=0;i<indy.bsmArgs.length;i++)if(indy.bsmArgs[i] instanceof Handle h&&h.getTag()==Opcodes.H_INVOKEINTERFACE&&h.getOwner().equals(API+"block/StationFlatteningBlock")&&h.getName().equals("getDefaultState")&&h.getDesc().equals("()L"+STATE+";")){
                    indy.bsmArgs[i]=new Handle(Opcodes.H_INVOKESTATIC,node.name,"lb$stationDefaultState","(Ljava/lang/Object;)L"+STATE+";",false);needsDefault=changed=true;
                }
            }
        }
        if(!changed)return bytes;
        if(needsItemRegistryEntry)add(node,"lb$stationItemRegistryEntry","registryEntry",REFERENCE,ITEM_TAGS);
        if(needsRegistryEntry)add(node,"lb$stationRegistryEntry","registryEntry",REFERENCE);
        if(needsDefault)add(node,"lb$stationDefaultState","defaultState",STATE);
        if(needsManager)add(node,"lb$stationStateManager","manager",MANAGER);
        if(needsWorldGet)addWorld(node,"lb$stationWorldGet",false,false);
        if(needsWorldSet)addWorld(node,"lb$stationWorldSet",true,true);
        if(needsWorldSetRaw)addWorld(node,"lb$stationWorldSetRaw",true,false);
        if(needsPackedPosition){
            String position="net/minecraft/core/world/chunk/ChunkPosition",desc="(L"+position+";)J",name="lb$stationPackedPosition";
            for(MethodNode original:node.methods)if(original.name.equals(name)&&original.desc.equals(desc))throw new IllegalStateException("Reserved Station position bridge method collision");
            MethodNode method=new MethodNode(Opcodes.ACC_PRIVATE|Opcodes.ACC_STATIC|Opcodes.ACC_SYNTHETIC,name,desc,null,null);
            for(String field:new String[]{"x","y","z"}){method.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));method.instructions.add(new FieldInsnNode(Opcodes.GETFIELD,position,field,"I"));}
            method.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,API+"util/math/StationBlockPos","asLong","(III)J",true));
            method.instructions.add(new InsnNode(Opcodes.LRETURN));node.methods.add(method);
        }
        ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);node.accept(writer);return writer.toByteArray();
    }
    private static boolean replaceRegistryTagCall(MethodNode method,MethodInsnNode getter){
        AbstractInsnNode n=getter.getNext();int loads=0;
        while(n!=null&&loads<3){
            if(n.getOpcode()<0){n=n.getNext();continue;}
            if(n instanceof VarInsnNode v&&v.getOpcode()==Opcodes.ALOAD){loads++;n=n.getNext();continue;}
            break;
        }
        if(!(n instanceof MethodInsnNode target))return false;
        String context="L"+API+"tag/context/TagEvaluationContext;";
        String name=null,desc=null;
        if(loads==2&&target.owner.equals(REFERENCE)&&target.name.equals("isIn")&&target.desc.equals("(L"+API+"tag/TagKey;"+context+")Z")){
            name="registryIsIn";desc="(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Z";
        }else if(loads==1&&target.owner.equals(API+"registry/RegistryEntryList")&&target.name.equals("contains")&&target.desc.equals("(L"+API+"registry/RegistryEntry;"+context+")Z")){
            name="registryListContains";desc="(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Z";
        }else if(loads==1&&target.owner.equals(REFERENCE)&&target.name.equals("streamTags")&&target.desc.equals("("+context+")Ljava/util/stream/Stream;")){
            name="registryStreamTags";desc="(Ljava/lang/Object;Ljava/lang/Object;)Ljava/util/stream/Stream;";
        }
        if(name==null)return false;
        method.instructions.remove(getter);target.setOpcode(Opcodes.INVOKESTATIC);target.owner=BRIDGE;target.name=name;target.desc=desc;target.itf=false;
        return true;
    }
    private static void addWorld(ClassNode node,String name,boolean set,boolean notify){
        String world="Lnet/minecraft/core/world/World;",desc="("+world+"III"+(set?"L"+STATE+";":"")+")L"+STATE+";";
        for(MethodNode original:node.methods)if(original.name.equals(name)&&original.desc.equals(desc))throw new IllegalStateException("Reserved Station world state bridge method collision");
        MethodNode method=new MethodNode(Opcodes.ACC_PRIVATE|Opcodes.ACC_STATIC|Opcodes.ACC_SYNTHETIC,name,desc,null,null);
        method.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));for(int i=1;i<=3;i++)method.instructions.add(new VarInsnNode(Opcodes.ILOAD,i));
        if(set){method.instructions.add(new VarInsnNode(Opcodes.ALOAD,4));method.instructions.add(new InsnNode(notify?Opcodes.ICONST_1:Opcodes.ICONST_0));}
        method.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/bridge/LegacyStationWorldState",set?"set":"get","("+world+"III"+(set?"Ljava/lang/Object;Z":"")+")Ljava/lang/Object;",false));
        method.instructions.add(new TypeInsnNode(Opcodes.CHECKCAST,STATE));method.instructions.add(new InsnNode(Opcodes.ARETURN));node.methods.add(method);
    }
    private static void add(ClassNode node,String name,String target,String result) {
        add(node,name,target,result,BRIDGE);
    }
    private static void add(ClassNode node,String name,String target,String result,String bridge) {
        String desc="(Ljava/lang/Object;)L"+result+";";
        for(MethodNode m:node.methods)if(m.name.equals(name)&&m.desc.equals(desc))throw new IllegalStateException("Reserved Station state bridge method collision");
        MethodNode m=new MethodNode(Opcodes.ACC_PRIVATE|Opcodes.ACC_STATIC|Opcodes.ACC_SYNTHETIC,name,desc,null,null);
        m.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));m.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,bridge,target,"(Ljava/lang/Object;)Ljava/lang/Object;",false));
        m.instructions.add(new TypeInsnNode(Opcodes.CHECKCAST,result));m.instructions.add(new InsnNode(Opcodes.ARETURN));node.methods.add(m);
    }
}
