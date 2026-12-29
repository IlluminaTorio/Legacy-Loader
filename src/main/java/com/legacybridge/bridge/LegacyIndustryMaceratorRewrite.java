package com.legacybridge.bridge;

import java.util.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;



final class LegacyIndustryMaceratorRewrite implements Opcodes {
    private static final String BASIC="baboon/industry/block/machines/basic/entity/TileEntityMachineMacerator",
            ADV="baboon/industry/block/machines/advanced/entity/TileEntityAdvancedMacerator",
            STACK="net/minecraft/core/item/ItemStack", ITEM="net/minecraft/core/item/Item",
            TABLE="baboon/industry/recipe/RecipesMacerator",
            H="com/legacybridge/bridge/LegacyIndustryMaceratorBridge";
    private static final String HASH="a8a665db681ae591faa8dd309a84d73d93420e07c7c93c8982694a597ef79f85";
    private LegacyIndustryMaceratorRewrite(){}
    static boolean matches(java.io.File file){
        try(var in=java.nio.file.Files.newInputStream(file.toPath())){
            var digest=java.security.MessageDigest.getInstance("SHA-256");byte[] b=new byte[32768];
            for(int n;(n=in.read(b))!=-1;)digest.update(b,0,n);
            return HASH.equals(java.util.HexFormat.of().formatHex(digest.digest()));
        }catch(java.io.IOException|java.security.GeneralSecurityException ex){return false;}
    }
    static byte[] rewrite(String n,byte[] raw){
        boolean basic=n.equals(BASIC+".class"),advanced=n.equals(ADV+".class");
        if(!basic&&!advanced)return raw;
        try{
            String actual=java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(raw));
            if(!actual.equals(basic?"687a1419aa58c6988a91ca7c31d718d6a93142f197f46bf54a4b93cf0f2c0082":"fa93e8d55fc9e94304f4a89bd34bf5eb6a420a7c8388dc156636628c70ec614e"))return raw;
        }catch(java.security.NoSuchAlgorithmException ex){throw new AssertionError(ex);}
        var c=new ClassNode();new ClassReader(raw).accept(c,0);
        int contains=0,results=0,outputChecks=0,constructed=0;Set<String> methods=new HashSet<>();
        for(var m:c.methods){
            List<AbstractInsnNode> code=new ArrayList<>();
            for(var i:m.instructions.toArray())if(i.getOpcode()>=0)code.add(i);
            for(int i=2;i<code.size();i++){
                if(!(code.get(i) instanceof MethodInsnNode call)||call.getOpcode()!=INVOKEVIRTUAL)continue;
                boolean has=call.owner.equals("java/util/HashMap")&&call.name.equals("containsKey")&&call.desc.equals("(Ljava/lang/Object;)Z");
                boolean get=call.owner.equals(TABLE)&&call.name.equals("getRecipeResult")&&call.desc.equals("(I)L"+STACK+";");
                if(!has&&!get)continue;
                int shift=has?3:2;if(i<shift)continue;
                var item=code.get(i-shift);var id=code.get(i-shift+1);
                if(!(item instanceof MethodInsnNode a)||!a.owner.equals(STACK)||!a.name.equals("getItem")||!a.desc.equals("()L"+ITEM+";")
                        ||!(id instanceof FieldInsnNode b)||b.getOpcode()!=GETFIELD||!b.owner.equals(ITEM)||!b.name.equals("id")||!b.desc.equals("I"))continue;
                if(has&&(!(code.get(i-1) instanceof MethodInsnNode box)||!box.owner.equals("java/lang/Integer")||!box.name.equals("valueOf")||!box.desc.equals("(I)Ljava/lang/Integer;")))continue;
                if(has&&!m.name.equals("isProducible")||get&&!Set.of("canProduce","produceItem","produceFirstItem","produceSecondItem").contains(m.name))continue;
                m.instructions.remove(item);m.instructions.remove(id);
                if(has)m.instructions.remove(code.get(i-1));
                m.instructions.set(call,new MethodInsnNode(INVOKESTATIC,H,has?"contains":"result",
                        has?"(Ljava/util/Map;L"+STACK+";)Z":"(Ljava/lang/Object;L"+STACK+";)L"+STACK+";",false));
                if(has)contains++;else results++;methods.add(m.name);
            }
            if(m.name.equals("<init>")&&m.desc.equals("()V")){
                for(var insn:m.instructions.toArray())if(insn.getOpcode()==RETURN){
                    m.instructions.insertBefore(insn,new MethodInsnNode(INVOKESTATIC,H,"markTableReady","()V",false));constructed++;
                }
            }
            if(m.name.equals("canProduce")&&m.desc.equals(basic?"()Z":"(L"+STACK+";L"+STACK+";)Z")){



                var recipesField=code.stream().filter(i->i instanceof FieldInsnNode f&&f.getOpcode()==GETFIELD&&f.name.equals("recipes")&&f.desc.equals("L"+TABLE+";")).map(i->(FieldInsnNode)i).findFirst().orElseThrow();
                FieldInsnNode contents=basic?code.stream().filter(i->i instanceof FieldInsnNode f&&f.getOpcode()==GETFIELD&&f.name.equals("contents")&&f.desc.equals("[L"+STACK+";")).map(i->(FieldInsnNode)i).findFirst().orElseThrow():null;
                for(var insn:m.instructions.toArray())if(insn.getOpcode()==IRETURN){
                    var hook=new InsnList();hook.add(new VarInsnNode(ALOAD,0));
                    hook.add(new FieldInsnNode(GETFIELD,recipesField.owner,recipesField.name,recipesField.desc));
                    if(basic){
                        for(int slot:new int[]{2,3}){
                            hook.add(new VarInsnNode(ALOAD,0));hook.add(new FieldInsnNode(GETFIELD,contents.owner,contents.name,contents.desc));
                            hook.add(new InsnNode(slot==2?ICONST_2:ICONST_3));hook.add(new InsnNode(AALOAD));
                        }
                    }else{hook.add(new VarInsnNode(ALOAD,1));hook.add(new VarInsnNode(ALOAD,2));}
                    hook.add(new MethodInsnNode(INVOKESTATIC,H,"outputAllowed","(ZLjava/lang/Object;L"+STACK+";L"+STACK+";)Z",false));
                    m.instructions.insertBefore(insn,hook);outputChecks++;
                }
            }
        }
        if(constructed!=1||outputChecks<1||contains!=1||results!=(basic?2:3)||methods.size()!=(basic?3:4))throw new IllegalStateException("Authenticated Industry macerator lookup shape changed "+n+" "+contains+"/"+results+" "+methods);
        var writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(writer);return writer.toByteArray();
    }
}
