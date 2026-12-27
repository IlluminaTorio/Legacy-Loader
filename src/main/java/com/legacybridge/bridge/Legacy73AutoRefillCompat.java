package com.legacybridge.bridge;

import java.io.File;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.nio.charset.StandardCharsets;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;




public final class Legacy73AutoRefillCompat implements Opcodes {
    private static final String HASH="35843074c50d105369d261c58af7c59b7aa2a1bfa804bb7c3b94cfc3a2a55034", ROOT="pitaah/auto_refill/", MAIN=ROOT+"AutoRefill", REG=ROOT+"AutoRefillModSettingsRegister", OPT=ROOT+"IAutoRefillModOptions", PLAYER_MIX=ROOT+"mixin/EntityPlayerMixin", STACK_MIX=ROOT+"mixin/ItemStackMixin", CLIENT="com/legacybridge/client/Legacy73AutoRefillClientCompat";
    private static final String MAIN_HASH="a16dc45c95ff84db30080ebb2933f188211ca91070aa000bbc858129f7733dd8", REG_HASH="98975cbf898604463d8685aa02b00df1b2a0241c104ffe7d03bc3958caccdea2", PLAYER_HASH="3407e53e71009ec280f2195b267473e432213cc18b1a2e53ca4bc72008de9c7f", STACK_HASH="ca6fad6d7871c5cf3bdf7cc9344ffe7f9af2a06d0bb3344e1a241dbc20362d50";
    private static final String P="Lnet/minecraft/core/entity/player/Player;", E="Lnet/minecraft/core/entity/Entity;", W="Lnet/minecraft/core/world/World;", S="Lnet/minecraft/core/item/ItemStack;", MODELS="turniplabs/halplibe/util/ModelEntrypoint";
    private Legacy73AutoRefillCompat(){}
    private static String hash(byte[] b){try{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b));}catch(java.security.NoSuchAlgorithmException e){throw new AssertionError(e);}}
    static boolean matches(File file){try{return file.length()==554898&&HASH.equals(hash(Files.readAllBytes(file.toPath())));}catch(java.io.IOException e){return false;}}
    static byte[] resource(String n,byte[] raw){
        if(!n.equals("AutoRefill.mixins.json"))return raw;



        return ("{\"required\":true,\"minVersion\":\"0.8\",\"package\":\"pitaah.auto_refill.mixin\",\"compatibilityLevel\":\"JAVA_8\",\"mixins\":[],\"client\":[\"PlayerControllerMixin\",\"EntityPlayerMixin\",\"ItemStackMixin\"],\"injectors\":{\"defaultRequire\":1},\"refmap\":\"auto_refill-refmap.json\"}").getBytes(StandardCharsets.UTF_8);
    }
    private static void empty(MethodNode m){m.instructions.clear();m.tryCatchBlocks.clear();if(m.localVariables!=null)m.localVariables.clear();m.instructions.add(new InsnNode(RETURN));}
    private static void guard(MethodNode m,boolean stack,int entitySlot){var ok=new LabelNode();var list=new InsnList();if(stack){list.add(new VarInsnNode(ALOAD,0));list.add(new TypeInsnNode(CHECKCAST,"net/minecraft/core/item/ItemStack"));}list.add(new VarInsnNode(ALOAD,entitySlot));if(!stack)list.add(new TypeInsnNode(CHECKCAST,"net/minecraft/core/entity/Entity"));list.add(new MethodInsnNode(INVOKESTATIC,CLIENT,stack?"held":"local",stack?"("+S+E+")Z":"("+E+")Z",false));list.add(new JumpInsnNode(IFNE,ok));list.add(new InsnNode(RETURN));list.add(ok);list.add(new FrameNode(F_SAME,0,null,0,null));m.instructions.insert(list);}
    static byte[] rewrite(String n,byte[] raw,boolean server){
        boolean main=n.equals(MAIN+".class")&&hash(raw).equals(MAIN_HASH),reg=n.equals(REG+".class")&&hash(raw).equals(REG_HASH),player=n.equals(PLAYER_MIX+".class")&&hash(raw).equals(PLAYER_HASH),stack=n.equals(STACK_MIX+".class")&&hash(raw).equals(STACK_HASH);
        if(!main&&!reg&&!player&&!stack)return raw;if(server&&!main)return raw;
        var cn=new ClassNode();new ClassReader(raw).accept(cn,0);
        if(server){if(!cn.interfaces.remove(MODELS))throw new IllegalStateException("Auto Refill source server model shape");cn.methods.removeIf(m->m.desc.contains("Lnet/minecraft/client/")||m.name.startsWith("lambda$initItemModels"));for(var m:cn.methods)if(m.name.equals("afterGameStart")&&m.desc.equals("()V"))empty(m);}
        else if(reg){
            var m=cn.methods.stream().filter(x->x.name.equals("onLoad")&&x.desc.equals("()V")).findFirst().orElseThrow();AbstractInsnNode first=null;
            for(var i:m.instructions)if(i instanceof TypeInsnNode t&&t.getOpcode()==NEW&&t.desc.equals("net/minecraft/client/gui/options/data/OptionsPage")){first=i;break;}
            if(first==null)throw new IllegalStateException("Auto Refill source options page shape");while(m.instructions.getFirst()!=first)m.instructions.remove(m.instructions.getFirst());
            var list=new InsnList();list.add(new LdcInsnNode(Type.getObjectType(OPT)));list.add(new MethodInsnNode(INVOKESTATIC,CLIENT,"options","(Ljava/lang/Class;)Ljava/lang/Object;",false));list.add(new TypeInsnNode(CHECKCAST,OPT));list.add(new FieldInsnNode(PUTSTATIC,REG,"modSettings","L"+OPT+";"));m.instructions.insertBefore(first,list);
        }else if(player||stack){int count=0;for(var m:cn.methods){if(player&&m.name.equals("OndropCurrentItem")){guard(m,false,0);count++;}if(stack&&m.name.equals("OnConsumeItem")){guard(m,true,1);count++;}if(stack&&m.name.equals("OndamageItem")){guard(m,true,2);count++;}}if(count!=(player?1:2))throw new IllegalStateException("Auto Refill exact callback shape "+n);}
        else if(main){int slot=0,copy=0,commit=0;for(var m:cn.methods){
            if(m.name.equals("DoRefillCheck")){for(var i:m.instructions.toArray())if(i instanceof MethodInsnNode call){if(call.owner.equals("net/minecraft/core/player/inventory/container/ContainerInventory")&&call.name.equals("getCurrentItemIndex")&&call.desc.equals("()I")){call.name="getCurrentSlot";slot++;}else if(call.owner.equals("net/minecraft/core/item/ItemStack")&&call.name.equals("copyItemStack")&&call.desc.equals("("+S+")"+S)){m.instructions.remove(call);copy++;}}}
            if(m.name.equals("DoRefill")&&m.desc.equals("()V")){var ok=new LabelNode();var gate=new InsnList();gate.add(new FieldInsnNode(GETSTATIC,MAIN,"lastEntityPlayer",P));gate.add(new FieldInsnNode(GETSTATIC,MAIN,"lastWorld",W));gate.add(new FieldInsnNode(GETSTATIC,MAIN,"lastStackToGrab",S));gate.add(new FieldInsnNode(GETSTATIC,MAIN,"lastSlotIDToConsume","I"));gate.add(new FieldInsnNode(GETSTATIC,MAIN,"lastSlotIDToPlace","I"));gate.add(new MethodInsnNode(INVOKESTATIC,CLIENT,"canCommit","("+P+W+S+"II)Z",false));gate.add(new JumpInsnNode(IFNE,ok));gate.add(new MethodInsnNode(INVOKESTATIC,MAIN,"legacybridge$clearPending","()V",false));gate.add(new InsnNode(RETURN));gate.add(ok);gate.add(new FrameNode(F_SAME,0,null,0,null));m.instructions.insert(gate);for(var i:m.instructions.toArray())if(i.getOpcode()==RETURN&&i.getPrevious() instanceof FieldInsnNode f&&f.getOpcode()==PUTSTATIC&&f.name.equals("shouldRefill")){m.instructions.insertBefore(i,new MethodInsnNode(INVOKESTATIC,MAIN,"legacybridge$clearPending","()V",false));}commit++;}
        }if(slot!=1||copy!=1||commit!=1)throw new IllegalStateException("Auto Refill exact commit shape "+slot+"/"+copy+"/"+commit);
            var clear=new MethodNode(ACC_PRIVATE|ACC_STATIC,"legacybridge$clearPending","()V",null,null);clear.instructions.add(new InsnNode(ICONST_0));clear.instructions.add(new FieldInsnNode(PUTSTATIC,MAIN,"shouldRefill","Z"));for(String[] f:new String[][]{{"lastEntityPlayer",P},{"lastWorld",W},{"lastStackToGrab",S}}){clear.instructions.add(new InsnNode(ACONST_NULL));clear.instructions.add(new FieldInsnNode(PUTSTATIC,MAIN,f[0],f[1]));}clear.instructions.add(new InsnNode(RETURN));cn.methods.add(clear);
        }
        var writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);cn.accept(writer);com.legacybridge.Logger.info("[bta73] exact Auto Refill native ABI "+n);return writer.toByteArray();
    }
}
