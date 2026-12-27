package com.legacybridge;

import java.io.File;
import java.util.*;
import net.minecraft.core.world.World;
import net.minecraft.core.world.Dimension;
import net.minecraft.core.world.save.LevelStorage;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;




public final class LegacyMillenaireWorldScope implements Opcodes {
    private static final String SELF="com/legacybridge/LegacyMillenaireWorldScope", MOD="mod_Millenaire",
            GEN="MLWorldGenVillage", WORLD="net/minecraft/core/world/World", STORAGE="net/minecraft/core/world/save/LevelStorage";
    private static final Map<World,Vector<Integer>> TRIED=new WeakHashMap<>();
    private LegacyMillenaireWorldScope(){}

    public static synchronized Vector<Integer> tried(World world){return TRIED.computeIfAbsent(world,k->new Vector<>());}


    public static File registryDirectory(LevelStorage storage,World world){
        File root=net.minecraft.src.MillenaireBlocks.saveDirectory(storage);
        Dimension d=world.getDimension();return d==Dimension.OVERWORLD?root:new File(new File(root,"dimensions"),Integer.toString(d.id));
    }
    private static boolean verified(byte[] raw,String hash){return LegacyPortalOriginCompat.sourceClass(raw,hash);}
    static boolean sourceGenerator(byte[] raw){return verified(raw,"1939b2490244b2fd6b0aac1311c725ff3fcdd6ff8acdfd116197eacea0d37ad0")||verified(raw,"154815e55a2abd1aac5fd9165083c1595e30a595468af051f776a5101e767ac6");}
    static String source(byte[] raw){
        String name=new ClassReader(raw).getClassName();boolean ok=switch(name){
            case MOD->verified(raw,"fc2735dc8487c5240d621789509d146219e63c1219f1afb5321793bb5465e7ec")||verified(raw,"2457aa3ad781e3427758e944623b1298ee9c40209c72f38592e58a13e9ffb934");
            case "MLTileEntityBuilding"->verified(raw,"f3598aac3343dbb9de155f66f77275351329e19cfb009fcd973479ac9d33eefb")||verified(raw,"a265861932ed6235ba310e13d8664775391ae36e73d8fcd4f8cf003ec1dd79dc");
            default->false;
        };return ok?name:null;
    }
    private static AbstractInsnNode prior(AbstractInsnNode i){do{i=i.getPrevious();}while(i!=null&&i.getOpcode()<0);return i;}
    private static AbstractInsnNode next(AbstractInsnNode i){do{i=i.getNext();}while(i!=null&&i.getOpcode()<0);return i;}
    private static boolean call(AbstractInsnNode i,String owner,String name,String desc){return i instanceof MethodInsnNode m&&m.owner.equals(owner)&&m.name.equals(name)&&m.desc.equals(desc);}
    private static boolean aload(AbstractInsnNode i,int n){return i instanceof VarInsnNode v&&v.getOpcode()==ALOAD&&v.var==n;}



    static byte[] generator(byte[] bytes){
        ClassReader reader=new ClassReader(bytes);if(!reader.getClassName().equals(GEN))return bytes;ClassNode node=new ClassNode();reader.accept(node,0);
        for(MethodNode m:node.methods)if(m.name.equals("testLocation")&&m.desc.equals("(Lfd;Ljava/util/Random;IIIZZZILMLVillageType;Ljava/lang/String;)Z")){
            AbstractInsnNode flag=null,check=null;
            for(AbstractInsnNode i:m.instructions.toArray()){
                if(i instanceof FieldInsnNode f&&f.owner.equals("MLN")&&f.name.equals("generateVillages")&&f.getOpcode()==GETSTATIC){if(flag!=null)return bytes;flag=i;}
                if(call(i,MOD,"checkForNewWorld","(Lfd;)V")){if(check!=null)return bytes;check=i;}
            }
            if(flag==null||check==null||!aload(prior(check),1)||!(prior(flag) instanceof JumpInsnNode guard)||guard.getOpcode()!=IFEQ||
               !(prior(guard) instanceof FieldInsnNode loading)||!loading.owner.equals(MOD)||!loading.name.equals("loadingComplete"))return bytes;
            InsnList ensure=new InsnList();ensure.add(new VarInsnNode(ALOAD,1));ensure.add(new MethodInsnNode(INVOKESTATIC,MOD,"checkForNewWorld","(Lfd;)V",false));m.instructions.insertBefore(flag,ensure);m.instructions.remove(prior(check));m.instructions.remove(check);
            ClassWriter writer=new ClassWriter(reader,ClassWriter.COMPUTE_MAXS);node.accept(writer);Logger.info("[millenaire] exact original generator loads actual world configuration before generation decision");return writer.toByteArray();
        }
        return bytes;
    }
    private static void ensure(InsnList code,int var){code.add(new VarInsnNode(ALOAD,var));code.add(new MethodInsnNode(INVOKESTATIC,MOD,"checkForNewWorld","(L"+WORLD+";)V",false));}
    static byte[] mapped(byte[] bytes,String verified){
        if(verified==null)return bytes;ClassReader reader=new ClassReader(bytes);if(!reader.getClassName().equals(verified))return bytes;
        ClassNode node=new ClassNode();reader.accept(node,0);
        if(verified.equals(MOD)){
            int directories=0,registers=0,reset=0,tick=0;
            for(MethodNode m:node.methods){
                boolean register=(m.name.equals("registerVillageLocation")||m.name.equals("registerLoneBuildingsLocation"))&&m.desc.equals("(L"+WORLD+";LMLPoint;Ljava/lang/String;LMLVillageType;LMLCulture;Z)V");
                boolean worldCheck=m.name.equals("checkForNewWorld")&&m.desc.equals("(L"+WORLD+";)V");
                if(register||worldCheck){
                    for(AbstractInsnNode i:m.instructions.toArray())if(call(i,"net/minecraft/src/MillenaireBlocks","saveDirectory","(L"+STORAGE+";)Ljava/io/File;")){
                        m.instructions.insertBefore(i,new VarInsnNode(ALOAD,0));
                        m.instructions.set(i,new MethodInsnNode(INVOKESTATIC,SELF,"registryDirectory","(L"+STORAGE+";L"+WORLD+";)Ljava/io/File;",false));directories++;
                    }
                    if(register){InsnList guard=new InsnList();ensure(guard,0);m.instructions.insert(guard);registers++;}
                    if(worldCheck)for(AbstractInsnNode i:m.instructions.toArray())if(call(i,MOD,"loadWorldConfig","(L"+WORLD+";)V")){
                        if(!aload(prior(i),0)||reset!=0)return bytes;
                        InsnList code=new InsnList();


                        for(String f:new String[]{"loneBuildingsPos","loneBuildingsNames","loneBuildingsTypes","loneBuildingsCultures"}){
                            code.add(new TypeInsnNode(NEW,"java/util/Vector"));code.add(new InsnNode(DUP));code.add(new MethodInsnNode(INVOKESPECIAL,"java/util/Vector","<init>","()V",false));code.add(new FieldInsnNode(PUTSTATIC,MOD,f,"Ljava/util/Vector;"));
                        }
                        code.add(new VarInsnNode(ALOAD,0));code.add(new MethodInsnNode(INVOKESTATIC,SELF,"tried","(L"+WORLD+";)Ljava/util/Vector;",false));code.add(new FieldInsnNode(PUTSTATIC,GEN,"coordsTried","Ljava/util/Vector;"));
                        m.instructions.insertBefore(prior(i),code);reset++;
                    }
                }
                if(m.name.equals("OnTickInGame")&&m.desc.equals("(Lnet/minecraft/client/Minecraft;)Z")){
                    for(AbstractInsnNode i:m.instructions.toArray())if(call(i,"net/minecraft/client/Minecraft","isMultiplayerWorld","()Z")){
                        if(!(next(i) instanceof JumpInsnNode branch)||branch.getOpcode()!=IFEQ||tick!=0)return bytes;
                        AbstractInsnNode anchor=next(branch.label);
                        if(!call(anchor,"java/lang/System","currentTimeMillis","()J"))return bytes;


                        InsnList code=new InsnList();code.add(new VarInsnNode(ALOAD,1));code.add(new MethodInsnNode(INVOKESTATIC,"com/legacybridge/bridge/LegacyEngineBridge","getClientWorld","(Lnet/minecraft/client/Minecraft;)L"+WORLD+";",false));code.add(new MethodInsnNode(INVOKESTATIC,MOD,"checkForNewWorld","(L"+WORLD+";)V",false));m.instructions.insertBefore(anchor,code);tick++;
                    }
                }
            }
            if(directories!=9||registers!=2||reset!=1||tick!=1)return bytes;
        }else if(verified.equals("MLTileEntityBuilding")){
            int refs=0;
            for(MethodNode m:node.methods)if(m.name.equals("attemptMerchantMove")&&m.desc.equals("(Z)V")||m.name.equals("getImportsNeededbyOtherVillages")&&m.desc.equals("()Ljava/util/HashMap;")){
                for(AbstractInsnNode i:m.instructions.toArray())if(i instanceof FieldInsnNode f&&f.getOpcode()==GETSTATIC&&f.owner.equals(MOD)&&f.name.equals("villagesPos")){
                    InsnList code=new InsnList();code.add(new VarInsnNode(ALOAD,0));code.add(new MethodInsnNode(INVOKESTATIC,"com/legacybridge/bridge/LegacyEngineBridge","getTEWorld","(Lnet/minecraft/core/block/entity/TileEntity;)L"+WORLD+";",false));code.add(new MethodInsnNode(INVOKESTATIC,MOD,"checkForNewWorld","(L"+WORLD+";)V",false));m.instructions.insertBefore(i,code);refs++;
                }
            }
            if(refs!=2)return bytes;
        }else return bytes;
        ClassWriter writer=new ClassWriter(reader,ClassWriter.COMPUTE_MAXS);node.accept(writer);Logger.info("[millenaire] exact original "+verified+" native world ownership and dimension registry correction");return writer.toByteArray();
    }
}
