package com.legacybridge.bridge;
import java.util.*;
import org.objectweb.asm.*;import org.objectweb.asm.commons.*;import org.objectweb.asm.tree.*;
final class LegacyEarlyHalplibe31Rewrite implements Opcodes {
    private static final String OLD="turniplabs/halplibe/util/",NOW="com/legacybridge/compat/halplibe31/",ENTRY=OLD+"RecipeEntrypoint",BRIDGE="com/legacybridge/bridge/LegacyBTA73Bridge";
    static byte[] rewrite(byte[] raw,String owner){
        ClassNode c=new ClassNode();new ClassReader(raw).accept(c,0);boolean changed=false;
        if(c.interfaces.contains(ENTRY)&&c.methods.stream().anyMatch(m->m.name.equals("onRecipesReady")&&m.desc.equals("()V"))&&!c.methods.stream().anyMatch(m->m.name.equals("initNamespaces")&&m.desc.equals("()V"))){

            MethodNode method=new MethodNode(ACC_PUBLIC,"initNamespaces","()V",null,null);method.instructions.add(new InsnNode(RETURN));c.methods.add(method);changed=true;
        }


        for(MethodNode m:c.methods)for(AbstractInsnNode insn:m.instructions.toArray())
            if(insn instanceof MethodInsnNode call&&call.getOpcode()==INVOKESTATIC&&
                    call.owner.equals("net/minecraft/core/data/DataLoader")&&call.name.equals("loadRecipes")&&
                    call.desc.equals("(Ljava/lang/String;)V")){
                m.instructions.insertBefore(call,new LdcInsnNode(owner));
                call.owner="com/legacybridge/LegacyJsonRecipes";call.name="loadLegacyRecipeFile";
                call.desc="(Ljava/lang/String;Ljava/lang/String;)V";call.itf=false;changed=true;
            }
        String blast="net/minecraft/core/data/registry/recipe/entry/RecipeEntryBlastFurnace", symbol="net/minecraft/core/data/registry/recipe/RecipeSymbol", stack="net/minecraft/core/item/ItemStack";
        for(MethodNode m:c.methods)for(AbstractInsnNode insn:m.instructions.toArray()){
            if(!(insn instanceof MethodInsnNode get)||get.getOpcode()!=INVOKEVIRTUAL||!get.owner.equals(blast)||!get.name.equals("getInput")||!get.desc.equals("()Ljava/lang/Object;"))continue;
            AbstractInsnNode cast=insn.getNext(), arg=cast==null?null:cast.getNext(), match=arg==null?null:arg.getNext();
            if(!(cast instanceof TypeInsnNode type)||type.getOpcode()!=CHECKCAST||!type.desc.equals(symbol)||!(arg instanceof VarInsnNode v)||v.getOpcode()!=ALOAD||!(match instanceof MethodInsnNode call)||call.getOpcode()!=INVOKEVIRTUAL||!call.owner.equals(symbol)||!call.name.equals("matches")||!call.desc.equals("(L"+stack+";)Z"))continue;
            m.instructions.remove(get);m.instructions.remove(cast);call.setOpcode(INVOKESTATIC);call.owner="com/legacybridge/bridge/LegacyEarlyBlastRecipeCompat";call.name="matchesSingle";call.desc="(L"+blast+";L"+stack+";)Z";call.itf=false;changed=true;
        }
        String pool=new String(raw,java.nio.charset.StandardCharsets.ISO_8859_1);
        if(!changed&&!pool.contains(OLD+"TomlConfigHandler")&&!pool.contains(OLD+"ConfigUpdater")&&!pool.contains(OLD+"toml/"))return raw;
        ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(new ClassRemapper(writer,new Remapper(){@Override public String map(String n){if(n.equals(OLD+"TomlConfigHandler")||n.equals(OLD+"ConfigUpdater")||n.startsWith(OLD+"toml/"))return NOW+n.substring(OLD.length());return n;}}));return writer.toByteArray();
    }
}
