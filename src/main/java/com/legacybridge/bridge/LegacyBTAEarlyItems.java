package com.legacybridge.bridge;
import java.io.*;import java.nio.charset.StandardCharsets;import java.util.*;import org.objectweb.asm.*;import org.objectweb.asm.tree.*;



final class LegacyBTAEarlyItems {
    private static final String API="com/legacybridge/bridge/LegacyEarlyItemApi";
    private static final String ITEM="net/minecraft/core/item/Item";
    private static final String BUILDER="turniplabs/halplibe/helper/ItemBuilder";
    private static final String BUILDER_API="com/legacybridge/bridge/LegacyEarlyBuilderApi";
    private static final String BLOCK="net/minecraft/core/block/Block";
    private static final Map<String,String> CTORS=load();
    private static final Map<String,String> FIELDS=Map.of("dustGlowstone","DUST_GLOWSTONE","ingotSteel","INGOT_STEEL","diamond","DIAMOND","dustRedstone","DUST_REDSTONE","rope","ROPE","ammoSnowball","AMMO_SNOWBALL");
    private static Map<String,String> load(){Map<String,String> out=new HashMap<>();try(InputStream in=LegacyBTAEarlyItems.class.getResourceAsStream("/assets/legacybridge/mappings/early-bta-item-constructors.tsv")){if(in==null)return Map.of();try(BufferedReader r=new BufferedReader(new InputStreamReader(in,StandardCharsets.UTF_8))){for(String row;(row=r.readLine())!=null;){String[] s=row.split("\\t",3);if(s.length==3)out.put(s[0]+"\t"+s[1],s[2]);}}}catch(IOException e){return Map.of();}return Map.copyOf(out);}
    private static boolean itemSubclass(String owner,Map<String,String> supers,boolean historicalCatalyst){for(int i=0;i<32&&owner!=null;i++){if(owner.equals(ITEM))return true;


        if(historicalCatalyst&&(owner.equals("sunsetsatellite/catalyst/energy/impl/ItemEnergyContainer")||owner.equals("com/legacybridge/compat/catalyst1/energy/impl/ItemEnergyContainer")))return true;for(String key:CTORS.keySet())if(key.startsWith(owner+"\t"))return true;owner=supers.get(owner);}return false;}



    private static boolean recipeOnly(MethodNode m){
        if(!m.desc.equals("()V")||(m.access&Opcodes.ACC_PRIVATE)==0||(m.access&Opcodes.ACC_STATIC)!=0)return false;
        boolean recipe=false;
        for(AbstractInsnNode insn:m.instructions){
            if(insn instanceof FieldInsnNode f&&(f.getOpcode()==Opcodes.PUTFIELD||f.getOpcode()==Opcodes.PUTSTATIC))return false;
            if(insn instanceof InvokeDynamicInsnNode)return false;
            if(insn instanceof MethodInsnNode call){
                if(call.owner.equals("turniplabs/halplibe/helper/RecipeHelper$Crafting")&&call.name.equals("createRecipe")&&call.desc.equals("(Lnet/minecraft/core/item/ItemStack;[Ljava/lang/Object;)V")){recipe=true;continue;}
                if(call.owner.equals("net/minecraft/core/item/ItemStack")&&call.name.equals("<init>"))continue;
                if(call.owner.equals("java/lang/Character")&&call.name.equals("valueOf")&&call.desc.equals("(C)Ljava/lang/Character;"))continue;
                return false;
            }
        }return recipe;
    }



    private static boolean rewriteStockBounds(String owner,MethodNode method){
        final String old="net/minecraft/core/block/BlockRope",desc="(Lnet/minecraft/core/world/WorldSource;III)V";
        TypeInsnNode cast=null;MethodInsnNode call=null;int uses=0;
        for(AbstractInsnNode insn:method.instructions){
            if(insn instanceof TypeInsnNode ty&&ty.desc.equals(old)){if(ty.getOpcode()!=Opcodes.CHECKCAST||cast!=null)return false;cast=ty;}
            if(insn instanceof MethodInsnNode mi&&mi.owner.equals(old)){if(mi.getOpcode()!=Opcodes.INVOKEVIRTUAL||!mi.name.equals("setBlockBoundsBasedOnState")||!mi.desc.equals(desc)||call!=null)return false;call=mi;}
            if(insn instanceof FieldInsnNode f&&f.owner.equals(old))return false;
        }
        if(cast==null||call==null)return false;
        AbstractInsnNode prev=cast.getPrevious();while(prev!=null&&prev.getOpcode()<0)prev=prev.getPrevious();
        if(!(prev instanceof FieldInsnNode f)||f.getOpcode()!=Opcodes.GETSTATIC||!f.owner.equals(BLOCK)||!f.name.equals("rope")||!f.desc.equals("L"+BLOCK+";"))return false;
        AbstractInsnNode after=cast.getNext();while(after!=null&&after.getOpcode()<0)after=after.getNext();
        if(!(after instanceof VarInsnNode store)||store.getOpcode()!=Opcodes.ASTORE)return false;
        for(AbstractInsnNode insn:method.instructions)if(insn instanceof VarInsnNode v&&v.var==store.var){if(v.getOpcode()==Opcodes.ALOAD)uses++;else if(v!=store)return false;}
        if(uses!=1)return false;
        try{var frames=new org.objectweb.asm.tree.analysis.Analyzer<org.objectweb.asm.tree.analysis.SourceValue>(new org.objectweb.asm.tree.analysis.SourceInterpreter()).analyze(owner,method);
            var frame=frames[method.instructions.indexOf(call)];if(frame==null||frame.getStackSize()<5)return false;
            var value=frame.getStack(frame.getStackSize()-5);if(value.insns.size()!=1||!(value.insns.iterator().next() instanceof VarInsnNode load)||load.getOpcode()!=Opcodes.ALOAD||load.var!=store.var)return false;
        }catch(org.objectweb.asm.tree.analysis.AnalyzerException malformed){return false;}
        cast.desc=BLOCK;call.setOpcode(Opcodes.INVOKESTATIC);call.owner=BUILDER_API;call.name="refreshStockBounds";call.desc="(L"+BLOCK+";"+desc.substring(1);call.itf=false;
        if(method.localVariables!=null)for(var v:method.localVariables)if(v.index==store.var&&v.desc.equals("L"+old+";")){v.desc="L"+BLOCK+";";if(v.signature!=null)v.signature=v.signature.replace(old,BLOCK);}
        for(AbstractInsnNode insn:method.instructions)if(insn instanceof FrameNode frame){if(frame.local!=null)frame.local.replaceAll(v->old.equals(v)?BLOCK:v);if(frame.stack!=null)frame.stack.replaceAll(v->old.equals(v)?BLOCK:v);}
        return true;
    }
    private static final String OLD_RENDERER="net/minecraft/client/render/entity/EntityRenderer";
    private static boolean rendererSubclass(String owner,Map<String,String> supers){for(int i=0;i<32&&owner!=null;i++){if(owner.equals(OLD_RENDERER)||owner.equals("net/minecraft/client/render/entity/LivingRenderer")||owner.equals("net/minecraft/client/render/entity/MobRenderer"))return true;owner=supers.get(owner);}return false;}
    private static boolean clientModel(String owner,Map<String,String> supers){
        for(int i=0;i<32&&owner!=null;i++){if(owner.equals("net/minecraft/client/render/model/ModelBase")||owner.equals("org/useless/dragonfly/model/entity/BenchEntityModel"))return true;owner=supers.get(owner);}return false;
    }
    private static boolean sourceRendererFactory(MethodNode m,String owner,Map<String,String> supers){
        if((m.access&(Opcodes.ACC_PRIVATE|Opcodes.ACC_STATIC|Opcodes.ACC_SYNTHETIC))!=(Opcodes.ACC_PRIVATE|Opcodes.ACC_STATIC|Opcodes.ACC_SYNTHETIC)||!m.desc.equals("()L"+OLD_RENDERER+";")||!m.tryCatchBlocks.isEmpty())return false;
        List<AbstractInsnNode> code=new ArrayList<>();for(var i:m.instructions)if(i.getOpcode()>=0)code.add(i);
        if(code.size()<4||!(code.get(0) instanceof TypeInsnNode alloc)||alloc.getOpcode()!=Opcodes.NEW||!rendererSubclass(alloc.desc,supers)||code.get(1).getOpcode()!=Opcodes.DUP||code.get(code.size()-1).getOpcode()!=Opcodes.ARETURN||!(code.get(code.size()-2) instanceof MethodInsnNode ctor)||ctor.getOpcode()!=Opcodes.INVOKESPECIAL||!ctor.owner.equals(alloc.desc)||!ctor.name.equals("<init>")||!ctor.desc.endsWith(")V"))return false;




        for(int i=2;i<code.size()-2;i++){
            var n=code.get(i);int op=n.getOpcode();
            if(n instanceof FieldInsnNode f&&op==Opcodes.GETSTATIC&&(f.owner.equals(owner)||(Type.getType(f.desc).getSort()==Type.OBJECT&&clientModel(Type.getType(f.desc).getInternalName(),supers))))continue;
            if(n instanceof TypeInsnNode t&&op==Opcodes.NEW&&clientModel(t.desc,supers))continue;
            if(n instanceof MethodInsnNode c&&op==Opcodes.INVOKESPECIAL&&c.name.equals("<init>")&&c.desc.endsWith(")V")&&clientModel(c.owner,supers))continue;
            if(n instanceof LdcInsnNode l&&(l.cst instanceof Number||l.cst instanceof String))continue;
            if(op==Opcodes.DUP||op==Opcodes.ACONST_NULL||(op>=Opcodes.ICONST_M1&&op<=Opcodes.DCONST_1)||op==Opcodes.BIPUSH||op==Opcodes.SIPUSH)continue;
            return false;
        }
        try{new org.objectweb.asm.tree.analysis.Analyzer<>(new org.objectweb.asm.tree.analysis.BasicInterpreter()).analyze(owner,m);}catch(org.objectweb.asm.tree.analysis.AnalyzerException invalid){return false;}
        return true;
    }



    private static boolean omitServerGuidebookOnly(ClassNode cn){
        if(net.fabricmc.loader.api.FabricLoader.getInstance().getEnvironmentType()!=net.fabricmc.api.EnvType.SERVER)return false;
        final String reg="net/minecraft/client/gui/guidebook/mobs/MobInfoRegistry",drop=reg+"$MobDrop";
        boolean changed=false;
        for(var m:cn.methods){
            if(!m.name.equals("afterGameStart")||!m.desc.equals("()V")||!m.tryCatchBlocks.isEmpty())continue;
            boolean safe=true;int calls=0;
            for(var n:m.instructions){int op=n.getOpcode();
                if(op<0||op==Opcodes.RETURN||op==Opcodes.DUP||op==Opcodes.AASTORE||(op>=Opcodes.ICONST_M1&&op<=Opcodes.DCONST_1)||op==Opcodes.BIPUSH||op==Opcodes.SIPUSH)continue;
                if(n instanceof LdcInsnNode l&&(l.cst instanceof String||l.cst instanceof Number||l.cst instanceof Type))continue;
                if(n instanceof TypeInsnNode t&&(op==Opcodes.NEW||op==Opcodes.ANEWARRAY)&&t.desc.equals(drop))continue;
                if(n instanceof FieldInsnNode f&&op==Opcodes.GETSTATIC&&f.desc.equals("Lnet/minecraft/core/item/Item;"))continue;
                if(n instanceof MethodInsnNode c){
                    if(op==Opcodes.INVOKESTATIC&&c.owner.equals(reg)&&c.name.equals("register")&&c.desc.equals("(Ljava/lang/Class;Ljava/lang/String;Ljava/lang/String;II[L"+drop+";)V")){calls++;continue;}
                    if(op==Opcodes.INVOKESPECIAL&&c.owner.equals(drop)&&c.name.equals("<init>")&&c.desc.equals("(Lnet/minecraft/core/item/ItemStack;FII)V"))continue;
                    if(op==Opcodes.INVOKEVIRTUAL&&c.owner.equals("net/minecraft/core/item/Item")&&c.name.equals("getDefaultStack")&&c.desc.equals("()Lnet/minecraft/core/item/ItemStack;"))continue;
                }
                safe=false;break;
            }
            if(safe&&calls>0){m.instructions.clear();m.instructions.add(new InsnNode(Opcodes.RETURN));if(m.localVariables!=null)m.localVariables.clear();m.visibleLocalVariableAnnotations=null;m.invisibleLocalVariableAnnotations=null;changed=true;}
        }return changed;
    }
    private static boolean handleReferences(Object v,Handle h){return v instanceof Handle a&&a.getOwner().equals(h.getOwner())&&a.getName().equals(h.getName())&&a.getDesc().equals(h.getDesc())||v instanceof ConstantDynamic c&&constantReferences(c,h);}
    private static boolean constantReferences(ConstantDynamic c,Handle h){if(handleReferences(c.getBootstrapMethod(),h))return true;for(int i=0;i<c.getBootstrapMethodArgumentCount();i++)if(handleReferences(c.getBootstrapMethodArgument(i),h))return true;return false;}
    private static boolean omitServerRendererSuppliers(ClassNode cn,Map<String,String> supers){
        if(net.fabricmc.loader.api.FabricLoader.getInstance().getEnvironmentType()!=net.fabricmc.api.EnvType.SERVER||cn.version>Opcodes.V1_8)return false;
        Map<MethodNode,InvokeDynamicInsnNode> removable=new LinkedHashMap<>();Map<InvokeDynamicInsnNode,MethodNode> containing=new IdentityHashMap<>();
        for(var method:cn.methods)for(var i:method.instructions){if(!(i instanceof InvokeDynamicInsnNode indy)||!indy.name.equals("get")||!indy.desc.equals("()Ljava/util/function/Supplier;")||!indy.bsm.getOwner().equals("java/lang/invoke/LambdaMetafactory")||!indy.bsm.getName().equals("metafactory")||indy.bsmArgs.length!=3||!(indy.bsmArgs[1] instanceof Handle h)||h.getTag()!=Opcodes.H_INVOKESTATIC||!h.getOwner().equals(cn.name)||!h.getDesc().equals("()L"+OLD_RENDERER+";")||!Type.getMethodType("()Ljava/lang/Object;").equals(indy.bsmArgs[0])||!Type.getMethodType(h.getDesc()).equals(indy.bsmArgs[2]))continue;
            AbstractInsnNode next=indy.getNext();while(next!=null&&next.getOpcode()<0)next=next.getNext();
            if(!(next instanceof MethodInsnNode call)||call.getOpcode()!=Opcodes.INVOKESTATIC||!call.owner.equals("turniplabs/halplibe/helper/EntityHelper")||!call.name.equals("createEntity")||!call.desc.equals("(Ljava/lang/Class;ILjava/lang/String;Ljava/util/function/Supplier;)V"))continue;
            MethodNode factory=null;for(var candidate:cn.methods)if(candidate.name.equals(h.getName())&&candidate.desc.equals(h.getDesc())&&sourceRendererFactory(candidate,cn.name,supers)){factory=candidate;break;}if(factory==null)continue;
            int refs=0;boolean other=false;for(var m:cn.methods)for(var insn:m.instructions){if(insn instanceof MethodInsnNode c&&c.owner.equals(h.getOwner())&&c.name.equals(h.getName())&&c.desc.equals(h.getDesc()))other=true;if(insn instanceof LdcInsnNode l&&handleReferences(l.cst,h))other=true;if(insn instanceof InvokeDynamicInsnNode d){if(handleReferences(d.bsm,h))other=true;for(Object v:d.bsmArgs)if(handleReferences(v,h))refs++;}}
            if(other||refs!=1)continue;removable.put(factory,indy);containing.put(indy,method);
        }
        for(var entry:removable.entrySet()){containing.get(entry.getValue()).instructions.set(entry.getValue(),new InsnNode(Opcodes.ACONST_NULL));cn.methods.remove(entry.getKey());}
        return !removable.isEmpty();
    }



    private static boolean omitServerBlockModels(ClassNode cn){
        if(net.fabricmc.loader.api.FabricLoader.getInstance().getEnvironmentType()!=net.fabricmc.api.EnvType.SERVER||cn.version>Opcodes.V1_8)return false;
        final String builder="com/legacybridge/bridge/LegacyEarlyBlockApi$Builder";
        Map<MethodNode,InvokeDynamicInsnNode> removable=new LinkedHashMap<>();Map<InvokeDynamicInsnNode,MethodNode> containing=new IdentityHashMap<>();
        for(var method:cn.methods)for(var i:method.instructions){
            if(!(i instanceof InvokeDynamicInsnNode indy)||!indy.name.equals("apply")||!indy.desc.equals("()Ljava/util/function/Function;")||!indy.bsm.getOwner().equals("java/lang/invoke/LambdaMetafactory")||!indy.bsm.getName().equals("metafactory")||indy.bsmArgs.length!=3||!(indy.bsmArgs[1] instanceof Handle h)||h.getTag()!=Opcodes.H_INVOKESTATIC||!h.getOwner().equals(cn.name)||!Type.getMethodType("(Ljava/lang/Object;)Ljava/lang/Object;").equals(indy.bsmArgs[0])||!Type.getMethodType(h.getDesc()).equals(indy.bsmArgs[2]))continue;
            AbstractInsnNode next=indy.getNext();while(next!=null&&next.getOpcode()<0)next=next.getNext();
            if(!(next instanceof MethodInsnNode call)||call.getOpcode()!=Opcodes.INVOKEVIRTUAL||!call.owner.equals(builder)||!call.desc.equals("(Ljava/util/function/Function;)L"+builder+";"))continue;
            String descriptor=switch(call.name){case "setBlockModel"->"(Lnet/minecraft/core/block/Block;)Lnet/minecraft/client/render/block/model/BlockModel;";case "setItemModel"->"(Lnet/minecraft/core/item/block/ItemBlock;)Lnet/minecraft/client/render/item/model/ItemModel;";default->null;};
            if(!h.getDesc().equals(descriptor))continue;
            MethodNode factory=null;for(var candidate:cn.methods)if(candidate.name.equals(h.getName())&&candidate.desc.equals(h.getDesc())&&(candidate.access&(Opcodes.ACC_PRIVATE|Opcodes.ACC_STATIC|Opcodes.ACC_SYNTHETIC))==(Opcodes.ACC_PRIVATE|Opcodes.ACC_STATIC|Opcodes.ACC_SYNTHETIC)){factory=candidate;break;}if(factory==null)continue;
            int refs=0;boolean other=false;for(var m:cn.methods)for(var insn:m.instructions){if(insn instanceof MethodInsnNode c&&c.owner.equals(h.getOwner())&&c.name.equals(h.getName())&&c.desc.equals(h.getDesc()))other=true;if(insn instanceof LdcInsnNode l&&handleReferences(l.cst,h))other=true;if(insn instanceof InvokeDynamicInsnNode d){if(handleReferences(d.bsm,h))other=true;for(Object v:d.bsmArgs)if(handleReferences(v,h))refs++;}}
            if(other||refs!=1)continue;removable.put(factory,indy);containing.put(indy,method);
        }
        for(var entry:removable.entrySet()){containing.get(entry.getValue()).instructions.set(entry.getValue(),new InsnNode(Opcodes.ACONST_NULL));cn.methods.remove(entry.getKey());}
        return !removable.isEmpty();
    }
    static byte[] rewrite(byte[] raw,String mod,Map<String,String> supers,boolean namespacedLanguage,boolean historicalCatalyst){
        ClassNode cn=new ClassNode();new ClassReader(raw).accept(cn,0);boolean changed=omitServerRendererSuppliers(cn,supers);changed|=omitServerGuidebookOnly(cn);changed|=omitServerBlockModels(cn);
        List<MethodNode> added=new ArrayList<>();
        Set<String> deferredMethods=new HashSet<>();
        for(MethodNode method:cn.methods)if(recipeOnly(method))deferredMethods.add(method.name);
        for(MethodNode m:cn.methods){
            changed|=rewriteStockBounds(cn.name,m);
            for(AbstractInsnNode insn:m.instructions.toArray()){
                if(insn instanceof MethodInsnNode call){
                    if(call.owner.equals(cn.name)&&call.desc.equals("()V")&&deferredMethods.contains(call.name)&&call.getOpcode()!=Opcodes.INVOKESTATIC){
                        InsnList fix=new InsnList();fix.add(new LdcInsnNode(Type.getObjectType(cn.name)));fix.add(new LdcInsnNode(call.name));m.instructions.insertBefore(call,fix);
                        call.setOpcode(Opcodes.INVOKESTATIC);call.owner=API;call.name="deferRecipeMethod";call.desc="(Ljava/lang/Object;Ljava/lang/Class;Ljava/lang/String;)V";call.itf=false;changed=true;continue;
                    }
                    if(call.getOpcode()==Opcodes.INVOKESTATIC&&call.owner.equals("turniplabs/halplibe/helper/EntityHelper")&&call.name.equals("createEntity")&&call.desc.equals("(Ljava/lang/Class;ILjava/lang/String;Ljava/util/function/Supplier;)V")){
                        m.instructions.insertBefore(call,new LdcInsnNode(mod));call.owner=BUILDER_API;call.desc="(Ljava/lang/Class;ILjava/lang/String;Ljava/util/function/Supplier;Ljava/lang/String;)V";call.itf=false;changed=true;continue;
                    }
                    if(call.owner.equals(BUILDER)&&call.getOpcode()==Opcodes.INVOKEVIRTUAL){
                        String builderType="L"+BUILDER+";";
                        if(call.name.equals("setIcon")&&call.desc.equals("(Ljava/lang/String;)"+builderType)){
                            call.setOpcode(Opcodes.INVOKESTATIC);call.owner=BUILDER_API;call.desc="("+builderType+"Ljava/lang/String;)"+builderType;call.itf=false;changed=true;continue;
                        }
                        if(call.name.equals("build")&&call.desc.equals("(L"+ITEM+";)L"+ITEM+";")){
                            call.setOpcode(Opcodes.INVOKESTATIC);call.owner=BUILDER_API;call.desc="("+builderType+"L"+ITEM+";)L"+ITEM+";";call.itf=false;changed=true;continue;
                        }
                        if(Type.getReturnType(call.desc).getDescriptor().equals(builderType)){
                            Type[] args=Type.getArgumentTypes(call.desc);int[] slots=new int[args.length];for(int i=0;i<args.length;i++){slots[i]=m.maxLocals;m.maxLocals+=args[i].getSize();}
                            int receiver=m.maxLocals++;InsnList save=new InsnList();for(int i=args.length-1;i>=0;i--)save.add(new VarInsnNode(args[i].getOpcode(Opcodes.ISTORE),slots[i]));
                            save.add(new VarInsnNode(Opcodes.ASTORE,receiver));save.add(new VarInsnNode(Opcodes.ALOAD,receiver));for(int i=0;i<args.length;i++)save.add(new VarInsnNode(args[i].getOpcode(Opcodes.ILOAD),slots[i]));m.instructions.insertBefore(call,save);
                            InsnList carry=new InsnList();carry.add(new VarInsnNode(Opcodes.ALOAD,receiver));carry.add(new MethodInsnNode(Opcodes.INVOKESTATIC,BUILDER_API,"carry","("+builderType+builderType+")"+builderType,false));m.instructions.insert(call,carry);changed=true;continue;
                        }
                    }
                    String target=call.getOpcode()==Opcodes.INVOKESPECIAL&&call.name.equals("<init>")?CTORS.get(call.owner+"\t"+call.desc):null;
                    if(target!=null){
                        Type[] args=Type.getArgumentTypes(call.desc);int[] slots=new int[args.length];for(int i=0;i<args.length;i++){slots[i]=m.maxLocals;m.maxLocals+=args[i].getSize();}
                        InsnList fix=new InsnList();for(int i=args.length-1;i>=0;i--)fix.add(new VarInsnNode(args[i].getOpcode(Opcodes.ISTORE),slots[i]));
                        if(namespacedLanguage){fix.add(new LdcInsnNode(mod));fix.add(new VarInsnNode(Opcodes.ALOAD,slots[0]));fix.add(new MethodInsnNode(Opcodes.INVOKESTATIC,API,"languageKey","(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;",false));}else fix.add(new VarInsnNode(Opcodes.ALOAD,slots[0]));
                        fix.add(new LdcInsnNode(mod));fix.add(new VarInsnNode(Opcodes.ALOAD,slots[0]));fix.add(new MethodInsnNode(Opcodes.INVOKESTATIC,API,"namespaceKey","(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;",false));
                        for(int i=1;i<args.length;i++)fix.add(new VarInsnNode(args[i].getOpcode(Opcodes.ILOAD),slots[i]));m.instructions.insertBefore(call,fix);call.desc=target;changed=true;
                    }else if(call.getOpcode()==Opcodes.INVOKESTATIC&&call.owner.equals("turniplabs/halplibe/helper/ItemHelper")&&call.name.equals("createItem")&&(call.desc.equals("(Ljava/lang/String;L"+ITEM+";)L"+ITEM+";")||call.desc.equals("(Ljava/lang/String;L"+ITEM+";Ljava/lang/String;)L"+ITEM+";"))){call.owner=API;call.itf=false;changed=true;
                    }else if(call.getOpcode()==Opcodes.INVOKESTATIC&&call.owner.equals("turniplabs/halplibe/helper/RecipeHelper$Crafting")&&call.name.equals("createRecipe")&&call.desc.equals("(Lnet/minecraft/core/item/ItemStack;[Ljava/lang/Object;)V")){m.instructions.insertBefore(call,new LdcInsnNode(mod));call.owner=API;call.desc="(Lnet/minecraft/core/item/ItemStack;[Ljava/lang/Object;Ljava/lang/String;)V";call.itf=false;changed=true;}
                }else if(insn instanceof FieldInsnNode numeric&&numeric.getOpcode()==Opcodes.GETFIELD&&numeric.owner.equals(BLOCK)&&numeric.name.equals("id")&&numeric.desc.equals("I")){
                    m.instructions.set(numeric,new MethodInsnNode(Opcodes.INVOKEVIRTUAL,BLOCK,"id","()I",false));changed=true;
                }else if(insn instanceof FieldInsnNode field&&field.getOpcode()==Opcodes.GETSTATIC){
                    if(field.owner.equals("net/minecraft/core/player/gamemode/Gamemode")&&field.name.equals("creative")&&field.desc.equals("Lnet/minecraft/core/player/gamemode/Gamemode;")){field.owner="net/minecraft/core/player/gamemode/Gamemodes";field.name="CREATIVE";changed=true;}
                    else if(field.owner.equals(ITEM)&&field.desc.equals("L"+ITEM+";")&&FIELDS.containsKey(field.name)){field.owner="net/minecraft/core/item/Items";field.name=FIELDS.get(field.name);changed=true;}
                    else if(field.owner.equals(BLOCK)&&field.desc.equals("L"+BLOCK+";")&&(field.name.equals("lampIdle")||field.name.equals("rope"))){field.owner="net/minecraft/core/block/Blocks";field.name=field.name.equals("rope")?"ROPE":"LAMP_IDLE";changed=true;}
                }
            }
            String old="(L"+BLOCK+";)Z", modern="(Lnet/minecraft/core/item/ItemStack;Lnet/minecraft/core/entity/Mob;L"+BLOCK+";)Z";
            if(m.name.equals("canHarvestBlock")&&m.desc.equals(old)&&(m.access&(Opcodes.ACC_STATIC|Opcodes.ACC_PRIVATE|Opcodes.ACC_ABSTRACT))==0&&itemSubclass(cn.superName,supers,historicalCatalyst)&&cn.methods.stream().noneMatch(n->n.name.equals("canHarvestBlock")&&n.desc.equals(modern))){
                MethodNode delegate=new MethodNode(Opcodes.ACC_PUBLIC,"canHarvestBlock",modern,null,null);delegate.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));delegate.instructions.add(new VarInsnNode(Opcodes.ALOAD,3));delegate.instructions.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL,cn.name,m.name,old,false));delegate.instructions.add(new InsnNode(Opcodes.IRETURN));added.add(delegate);changed=true;
            }
        }
        cn.methods.addAll(added);if(!changed)return raw;ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);cn.accept(writer);return writer.toByteArray();
    }
}
