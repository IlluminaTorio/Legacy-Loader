package com.legacybridge.bridge;

import java.util.LinkedHashMap;
import java.util.Map;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;




public final class LegacyStationEffectTransform implements Opcodes {
    private static final String API="net/modificationstation/stationapi/api/";
    private static final String EFFECT=API+"effect/EntityEffect",TYPE="L"+API+"effect/EntityEffectType;";
    private static final String BRIDGE="com/legacybridge/bridge/LegacyStationEffects";
    private static final String NATIVE="net/minecraft/core/entity/";
    private static final String OLD_ACHIEVEMENT="net/minecraft/src/Achievement",NATIVE_ACHIEVEMENT="net/minecraft/core/achievement/Achievement",NATIVE_ACHIEVEMENTS="net/minecraft/core/achievement/Achievements";
    private static final String VANILLA_ACHIEVEMENTS="net/modificationstation/stationapi/impl/vanillafix/achievement/VanillaAchievementFixImpl";
    private static final Map<String,String> STOCK_ACHIEVEMENTS=Map.ofEntries(
            Map.entry("openInventory","OPEN_INVENTORY"),Map.entry("mineWood","MINE_WOOD"),
            Map.entry("buildWorkBench","BUILD_WORKBENCH"),Map.entry("buildPickaxe","BUILD_PICKAXE"),
            Map.entry("buildFurnace","BUILD_FURNACE"),Map.entry("acquireIron","ACQUIRE_IRON"),
            Map.entry("buildHoe","BUILD_HOE"),Map.entry("makeBread","MAKE_BREAD"),Map.entry("bakeCake","BAKE_CAKE"),
            Map.entry("buildBetterPickaxe","BUILD_BETTER_PICKAXE"),Map.entry("cookFish","COOK_FISH"),Map.entry("onARail","ON_A_RAIL"),
            Map.entry("buildSword","BUILD_SWORD"),Map.entry("killEnemy","KILL_ENEMY"),Map.entry("killCow","KILL_COW"),Map.entry("flyPig","FLY_PIG"));
    private LegacyStationEffectTransform(){}
    private record Key(String owner,String name,String descriptor){}
    private record Adapter(String name,String descriptor){}
    private static String bridgeDescriptor(String owner,String name,String descriptor){
        if(!owner.startsWith(NATIVE))return null;
        return switch(name){
            case "addEffect" -> descriptor.equals("("+TYPE+"I)V")?"(Ljava/lang/Object;Ljava/lang/Object;ILjava/lang/Class;)V":null;
            case "addInfiniteEffect","removeEffect" -> descriptor.equals("("+TYPE+")V")?"(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Class;)V":null;
            case "hasEffect" -> descriptor.equals("("+TYPE+")Z")?"(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Class;)Z":null;
            case "getEffect" -> descriptor.equals("("+TYPE+")L"+EFFECT+";")?"(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Class;)Ljava/lang/Object;":null;
            case "getEffects" -> descriptor.equals("()Ljava/util/Collection;")?"(Ljava/lang/Object;Ljava/lang/Class;)Ljava/util/Collection;":null;
            case "removeAllEffects" -> descriptor.equals("()V")?"(Ljava/lang/Object;Ljava/lang/Class;)V":null;
            default -> null;
        };
    }




    private static boolean rewriteStockAchievementRegistry(ClassNode node){
        String original="(Ljava/lang/String;L"+OLD_ACHIEVEMENT+";)V",nativeDesc="(Ljava/lang/String;L"+NATIVE_ACHIEVEMENT+";)V";
        int fields=0,calls=0,helper=0;
        for(MethodNode m:node.methods){
            if(m.name.equals("registerStats")&&m.desc.equals("(L"+API+"event/achievement/AchievementRegisterEvent;)V")){
                for(AbstractInsnNode insn:m.instructions.toArray()){
                    if(insn instanceof FieldInsnNode f&&f.getOpcode()==GETSTATIC&&f.owner.equals("net/minecraft/src/AchievementList")&&f.desc.equals("L"+OLD_ACHIEVEMENT+";")&&STOCK_ACHIEVEMENTS.containsKey(f.name)){
                        f.owner=NATIVE_ACHIEVEMENTS;f.name=STOCK_ACHIEVEMENTS.get(f.name);f.desc="L"+NATIVE_ACHIEVEMENT+";";fields++;
                    }else if(insn instanceof MethodInsnNode c&&c.getOpcode()==INVOKESTATIC&&c.owner.equals(node.name)&&c.name.equals("register")&&c.desc.equals(original)){
                        c.desc=nativeDesc;calls++;
                    }
                }
            }else if(m.name.equals("register")&&m.desc.equals(original)){
                m.desc=nativeDesc;if(m.localVariables!=null)for(var l:m.localVariables)if(l.desc.equals("L"+OLD_ACHIEVEMENT+";"))l.desc="L"+NATIVE_ACHIEVEMENT+";";




                InsnList holder=new InsnList();
                holder.add(new FieldInsnNode(GETSTATIC,API+"registry/StatRegistry","INSTANCE","L"+API+"registry/StatRegistry;"));
                holder.add(new VarInsnNode(ALOAD,1));
                holder.add(new MethodInsnNode(INVOKEVIRTUAL,API+"registry/StatRegistry","createEntry","(Ljava/lang/Object;)L"+API+"registry/RegistryEntry$Reference;",false));
                holder.add(new InsnNode(POP));m.instructions.insert(holder);

                for(AbstractInsnNode insn:m.instructions.toArray())if(insn instanceof MethodInsnNode c&&c.getOpcode()==INVOKESTATIC&&c.owner.equals("com/legacybridge/LegacyCompat")&&c.name.equals("achievementStatId")&&c.desc.equals("(Ljava/lang/Object;)I")){
                    AbstractInsnNode prior=c.getPrevious();while(prior!=null&&prior.getOpcode()<0)prior=prior.getPrevious();
                    if(!(prior instanceof VarInsnNode load)||load.getOpcode()!=ALOAD||load.var!=1)throw new IllegalStateException("Original source stock achievement ID argument mismatch");
                    load.var=0;c.owner="com/legacybridge/bridge/LegacyStationAfterContent";c.name="stockAchievementId";c.desc="(Ljava/lang/String;)I";helper++;
                }
            }
        }
        if(fields!=16||calls!=16||helper!=1)throw new IllegalStateException("Original source stock achievement registration ABI shape mismatch "+fields+"/"+calls+"/"+helper);
        return true;
    }
    private static Adapter adapter(Map<Key,Adapter> known,Key key){
        return known.computeIfAbsent(key,k->new Adapter("lb$stationEffect$"+known.size()+"$"+k.name,"(L"+k.owner+";"+k.descriptor.substring(1)));
    }
    public static byte[] transform(byte[] raw){
        ClassNode node=new ClassNode();new ClassReader(raw).accept(node,0);
        Map<Key,Adapter> known=new LinkedHashMap<>();boolean achievementList=false;
        if(node.name.equals(VANILLA_ACHIEVEMENTS))achievementList=rewriteStockAchievementRegistry(node);
        boolean ownerInterface=(node.access&ACC_INTERFACE)!=0;
        for(MethodNode method:node.methods)for(AbstractInsnNode insn:method.instructions.toArray()){
            if(node.name.equals("net/modificationstation/stationapi/impl/achievement/AchievementRegisterEventImpl")
                    &&method.name.equals("dispatchAchievementRegisterEvent")
                    &&method.desc.equals("(L"+API+"event/registry/AfterBlockAndItemRegisterEvent;)V")
                    &&insn instanceof FieldInsnNode field&&field.getOpcode()==GETSTATIC
                    &&field.owner.equals("net/minecraft/src/AchievementList")&&field.name.equals("achievementList")&&field.desc.equals("Ljava/util/List;")){



                field.owner="net/minecraft/core/achievement/Achievements";achievementList=true;
            }else if(insn instanceof MethodInsnNode call&&call.getOpcode()==INVOKEVIRTUAL&&bridgeDescriptor(call.owner,call.name,call.desc)!=null){
                Adapter a=adapter(known,new Key(call.owner,call.name,call.desc));
                call.setOpcode(INVOKESTATIC);call.owner=node.name;call.name=a.name;call.desc=a.descriptor;call.itf=ownerInterface;
            }else if(insn instanceof InvokeDynamicInsnNode indy){
                for(int i=0;i<indy.bsmArgs.length;i++)if(indy.bsmArgs[i] instanceof Handle h&&h.getTag()==H_INVOKEVIRTUAL&&bridgeDescriptor(h.getOwner(),h.getName(),h.getDesc())!=null){
                    Adapter a=adapter(known,new Key(h.getOwner(),h.getName(),h.getDesc()));
                    indy.bsmArgs[i]=new Handle(H_INVOKESTATIC,node.name,a.name,a.descriptor,ownerInterface);
                }
            }else if(insn instanceof LdcInsnNode ldc&&ldc.cst instanceof Handle h&&h.getTag()==H_INVOKEVIRTUAL&&bridgeDescriptor(h.getOwner(),h.getName(),h.getDesc())!=null){
                Adapter a=adapter(known,new Key(h.getOwner(),h.getName(),h.getDesc()));
                ldc.cst=new Handle(H_INVOKESTATIC,node.name,a.name,a.descriptor,ownerInterface);
            }
        }
        if(known.isEmpty()&&!achievementList)return raw;
        for(var entry:known.entrySet()){
            Key k=entry.getKey();Adapter a=entry.getValue();
            for(MethodNode m:node.methods)if(m.name.equals(a.name)&&m.desc.equals(a.descriptor))throw new IllegalStateException("Reserved Station effect ABI wrapper collision");
            MethodNode method=new MethodNode(ACC_PRIVATE|ACC_STATIC|ACC_SYNTHETIC,a.name,a.descriptor,null,null);
            int local=0;for(Type arg:Type.getArgumentTypes(a.descriptor)){method.instructions.add(new VarInsnNode(arg.getOpcode(ILOAD),local));local+=arg.getSize();}
            method.instructions.add(new LdcInsnNode(Type.getObjectType(node.name)));
            method.instructions.add(new MethodInsnNode(INVOKESTATIC,BRIDGE,k.name,bridgeDescriptor(k.owner,k.name,k.descriptor),false));
            Type result=Type.getReturnType(a.descriptor);if(result.getDescriptor().equals("L"+EFFECT+";"))method.instructions.add(new TypeInsnNode(CHECKCAST,EFFECT));
            method.instructions.add(new InsnNode(result.getOpcode(IRETURN)));node.methods.add(method);
        }
        ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);node.accept(writer);return writer.toByteArray();
    }
}
