package com.legacybridge.bridge;

import com.legacybridge.Logger;
import java.io.File;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Map;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;




final class Legacy73NoFoodStackCompat implements Opcodes {
    private static final String HASH="292c6f8b35b7fa325bf8819288fcee4f8ff0b90cb75a911f44c71e60973ea0eb", RAW="5d68cac932cb013863042f75c232ef4ee782c611e7170a8eb401245a4e06fe34";
    private static final String CLASS="aurailus/nofoodstack/NoFoodStack.class", ITEM="net/minecraft/core/item/Item", ITEMS="net/minecraft/core/item/Items";
    private static final Map<String,String> FIELDS=Map.ofEntries(
        Map.entry("foodApple","FOOD_APPLE"),Map.entry("foodStewMushroom","FOOD_STEW_MUSHROOM"),Map.entry("foodBread","FOOD_BREAD"),Map.entry("foodPorkchopRaw","FOOD_PORKCHOP_RAW"),Map.entry("foodPorkchopCooked","FOOD_PORKCHOP_COOKED"),Map.entry("foodAppleGold","FOOD_APPLE_GOLD"),Map.entry("foodFishRaw","FOOD_FISH_RAW"),Map.entry("foodFishCooked","FOOD_FISH_COOKED"),Map.entry("foodCookie","FOOD_COOKIE"),Map.entry("foodCherry","FOOD_CHERRY"),Map.entry("foodPumpkinPie","FOOD_PUMPKIN_PIE"),Map.entry("foodCake","FOOD_CAKE"));
    private Legacy73NoFoodStackCompat(){}
    private static String hash(byte[] b){try{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b));}catch(java.security.NoSuchAlgorithmException e){throw new AssertionError(e);}}
    static boolean matches(File f){try{return f.length()==544167&&HASH.equals(hash(Files.readAllBytes(f.toPath())));}catch(java.io.IOException e){return false;}}
    private static AbstractInsnNode next(AbstractInsnNode n){do{n=n.getNext();}while(n!=null&&n.getOpcode()<0);return n;}
    static byte[] rewrite(String n,byte[] raw){
        if(!CLASS.equals(n)||!RAW.equals(hash(raw)))return raw;
        ClassNode cn=new ClassNode();new ClassReader(raw).accept(cn,0);int fields=0,ice=0;
        for(MethodNode m:cn.methods)if(m.name.equals("afterGameStart")&&m.desc.equals("()V"))for(AbstractInsnNode i:m.instructions.toArray()){
            if(!(i instanceof FieldInsnNode f)||f.getOpcode()!=GETSTATIC||!f.owner.equals(ITEM)||!f.desc.equals("L"+ITEM+";"))continue;
            if(FIELDS.containsKey(f.name)){f.owner=ITEMS;f.name=FIELDS.get(f.name);fields++;}
            else if(f.name.equals("bucketIcecream")){
                AbstractInsnNode one=next(f),call=next(one),pop=next(call);
                if(one.getOpcode()!=ICONST_1||!(call instanceof MethodInsnNode c)||c.getOpcode()!=INVOKEVIRTUAL||!c.owner.equals(ITEM)||!c.name.equals("setMaxStackSize")||!c.desc.equals("(I)L"+ITEM+";")||pop.getOpcode()!=POP)throw new IllegalStateException("No Food Stack exact icecream source shape");


                m.instructions.remove(f);m.instructions.remove(one);m.instructions.remove(call);m.instructions.remove(pop);ice++;
            }
        }
        if(fields!=12||ice!=1)throw new IllegalStateException("No Food Stack exact source shape "+fields+"/"+ice);
        var writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);cn.accept(writer);Logger.info("[bta73] exact No Food Stack source item fields + existing icecream stack state");return writer.toByteArray();
    }
}
