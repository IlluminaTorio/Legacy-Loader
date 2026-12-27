package com.legacybridge.bridge;

import java.io.File;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.core.item.ItemBucket;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.entity.player.Player;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;





public final class Legacy73BitByBitCompat implements Opcodes {
    private static final String HASH="bbd9557adb0a3641fd90005eff7f8f5a7e496286cdfe0352d1948ca5c05d194b", ROOT="rootenginear/bitbybit/mixin/", FOOD=ROOT+"ItemFoodOverride", BUCKET=ROOT+"ItemBucketIceCreamOverride", ACCESS=ROOT+"adapter/ItemAccessor", HELPER="com/legacybridge/bridge/Legacy73BitByBitCompat";
    private static final String FOOD_HASH="026e2fac39a99cb42ed2f409032b59bc3d530be0c3d96f11c2cdaf91bfa02ed4", BUCKET_HASH="4863d8c435a247480afe2e499f7c183f13f786cade58a41d81ab598d983db6b3";
    private static final String ITEM="Lnet/minecraft/core/item/Item;", S="Lnet/minecraft/core/item/ItemStack;", P="Lnet/minecraft/core/entity/player/Player;", W="Lnet/minecraft/core/world/World;", B="net/minecraft/core/item/ItemBucket", CI="org/spongepowered/asm/mixin/injection/callback/CallbackInfoReturnable", USE="("+S+W+P+")"+S, COUNT="("+S+P+")Z";
    private static final String BITES="LegacyBitByBitIceCreamBites", CHARGES="LegacyBitByBitIceCreamCharges";
    private Legacy73BitByBitCompat(){}
    private static String hash(byte[] b){try{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b));}catch(java.security.NoSuchAlgorithmException e){throw new AssertionError(e);}}
    static boolean matches(File file){try{return file.length()==11702&&HASH.equals(hash(Files.readAllBytes(file.toPath())));}catch(java.io.IOException e){return false;}}
    static byte[] resource(String n,byte[] raw){
        if(!n.equals("bitbybit.mixins.json"))return raw;


        return ("{\"required\":true,\"minVersion\":\"0.8\",\"package\":\"rootenginear.bitbybit.mixin\",\"compatibilityLevel\":\"JAVA_8\",\"mixins\":[\"ItemBucketIceCreamOverride\",\"ItemFoodOverride\"],\"client\":[],\"injectors\":{\"defaultRequire\":1},\"refmap\":\"bitbybit-refmap.json\"}").getBytes(StandardCharsets.UTF_8);
    }
    private static void clear(MethodNode m){m.instructions.clear();m.tryCatchBlocks.clear();if(m.localVariables!=null)m.localVariables.clear();m.visibleParameterAnnotations=null;m.invisibleParameterAnnotations=null;m.parameters=null;m.signature=null;}
    private static void load(InsnList l,int i){l.add(new VarInsnNode(ALOAD,i));}
    private static void frame(InsnList l,LabelNode node){l.add(node);l.add(new FrameNode(F_SAME,0,null,0,null));}
    private static void amount(InsnList l){load(l,0);l.add(new FieldInsnNode(GETFIELD,FOOD,"healAmount","I"));}
    private static AnnotationNode inject(String name,String at){var a=new AnnotationNode("Lorg/spongepowered/asm/mixin/injection/Inject;");var point=new AnnotationNode("Lorg/spongepowered/asm/mixin/injection/At;");point.values=new ArrayList<>(List.of("value",at));a.values=new ArrayList<>(List.of("method",new ArrayList<>(List.of(name)),"at",new ArrayList<>(List.of(point)),"cancellable",true,"remap",false));return a;}
    static byte[] rewrite(String n,byte[] raw){
        boolean food=n.equals(FOOD+".class")&&hash(raw).equals(FOOD_HASH),bucket=n.equals(BUCKET+".class")&&hash(raw).equals(BUCKET_HASH);if(!food&&!bucket)return raw;
        var cn=new ClassNode();new ClassReader(raw).accept(cn,0);
        if(food){
            var f=cn.fields.stream().filter(x->x.name.equals("healAmount")&&x.desc.equals("I")).findFirst().orElseThrow();f.access=ACC_PRIVATE|ACC_FINAL;if(f.visibleAnnotations==null)f.visibleAnnotations=new ArrayList<>();f.visibleAnnotations.add(new AnnotationNode("Lorg/spongepowered/asm/mixin/Final;"));
            int methods=0;
            for(var m:cn.methods){
                if(m.name.equals("init")){clear(m);var l=m.instructions;var done=new LabelNode();load(l,0);l.add(new TypeInsnNode(INSTANCEOF,B));l.add(new JumpInsnNode(IFNE,done));amount(l);l.add(new JumpInsnNode(IFLE,done));load(l,0);amount(l);l.add(new MethodInsnNode(INVOKEVIRTUAL,"net/minecraft/core/item/Item","setMaxDamage","(I)"+ITEM,false));l.add(new InsnNode(POP));load(l,0);l.add(new InsnNode(ICONST_1));l.add(new MethodInsnNode(INVOKEVIRTUAL,"net/minecraft/core/item/Item","setMaxStackSize","(I)"+ITEM,false));l.add(new InsnNode(POP));frame(l,done);l.add(new InsnNode(RETURN));methods++;}
                else if(m.name.equals("consumeFood")){clear(m);m.desc=COUNT;var l=m.instructions;load(l,1);load(l,2);amount(l);l.add(new MethodInsnNode(INVOKESTATIC,HELPER,"consumeFood","("+S+P+"I)Z",false));l.add(new InsnNode(IRETURN));methods++;}
                else if(m.name.equals("onItemRightClick")){clear(m);m.name="onUse";m.desc=USE;var l=m.instructions;var end=new LabelNode();load(l,3);l.add(new MethodInsnNode(INVOKEVIRTUAL,"net/minecraft/core/entity/player/Player","getHealth","()I",false));l.add(new IntInsnNode(BIPUSH,20));l.add(new JumpInsnNode(IF_ICMPGE,end));load(l,0);load(l,1);load(l,3);l.add(new MethodInsnNode(INVOKEVIRTUAL,FOOD,"consumeFood",COUNT,false));l.add(new JumpInsnNode(IFEQ,end));load(l,3);l.add(new InsnNode(ICONST_1));l.add(new MethodInsnNode(INVOKEVIRTUAL,"net/minecraft/core/entity/player/Player","heal","(I)V",false));frame(l,end);load(l,1);l.add(new InsnNode(ARETURN));methods++;}
                else if(m.name.equals("getHealAmount")){clear(m);m.desc="("+S+")I";var l=m.instructions;load(l,1);amount(l);l.add(new MethodInsnNode(INVOKESTATIC,HELPER,"remainingFood","("+S+"I)I",false));l.add(new InsnNode(IRETURN));methods++;}
            }
            if(methods!=4)throw new IllegalStateException("Bit by Bit exact source food shape");
        }else{
            var mixin=cn.invisibleAnnotations.stream().filter(a->a.desc.equals("Lorg/spongepowered/asm/mixin/Mixin;")).findFirst().orElseThrow();for(int i=0;i<mixin.values.size();i+=2)if("value".equals(mixin.values.get(i)))mixin.values.set(i+1,new ArrayList<>(List.of(Type.getObjectType(B))));
            cn.fields.clear();cn.methods.removeIf(m->!m.name.equals("<init>"));
            var bite=new MethodNode(ACC_PRIVATE,"legacybridge$iceBite","("+S+W+P+"L"+CI+";)V",null,null);bite.visibleAnnotations=new ArrayList<>();bite.visibleAnnotations.add(inject("handleEdibleConsumption"+USE,"HEAD"));var l=bite.instructions;var end=new LabelNode();load(l,1);l.add(new MethodInsnNode(INVOKESTATIC,HELPER,"iceCream","("+S+")Z",false));l.add(new JumpInsnNode(IFEQ,end));load(l,4);load(l,0);l.add(new TypeInsnNode(CHECKCAST,B));load(l,1);load(l,3);l.add(new MethodInsnNode(INVOKESTATIC,HELPER,"biteIceCream","(L"+B+";"+S+P+")"+S,false));l.add(new MethodInsnNode(INVOKEVIRTUAL,CI,"setReturnValue","(Ljava/lang/Object;)V",false));frame(l,end);l.add(new InsnNode(RETURN));cn.methods.add(bite);
            var getter=new MethodNode(ACC_PRIVATE,"legacybridge$iceRemaining","("+S+"L"+CI+";)V",null,null);getter.visibleAnnotations=new ArrayList<>();getter.visibleAnnotations.add(inject("getHealAmount("+S+")I","RETURN"));l=getter.instructions;end=new LabelNode();load(l,1);l.add(new MethodInsnNode(INVOKESTATIC,HELPER,"iceCream","("+S+")Z",false));l.add(new JumpInsnNode(IFEQ,end));load(l,2);load(l,1);load(l,2);l.add(new MethodInsnNode(INVOKEVIRTUAL,CI,"getReturnValueI","()I",false));l.add(new MethodInsnNode(INVOKESTATIC,HELPER,"remainingIceCream","("+S+"I)I",false));l.add(new MethodInsnNode(INVOKESTATIC,"java/lang/Integer","valueOf","(I)Ljava/lang/Integer;",false));l.add(new MethodInsnNode(INVOKEVIRTUAL,CI,"setReturnValue","(Ljava/lang/Object;)V",false));frame(l,end);l.add(new InsnNode(RETURN));cn.methods.add(getter);
        }
        var writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);cn.accept(writer);com.legacybridge.Logger.info("[bta-early] exact Bit by Bit source native ABI "+n);return writer.toByteArray();
    }
    public static boolean consumeFood(ItemStack stack,Player player,int capacity){
        if(stack==null||stack.stackSize<=0||capacity<=0||stack.getMetadata()<0||stack.getMetadata()>=capacity)return false;
        if(player.getGamemode().hasBlockConsumption()){



            stack.damageItem(1,player);if(stack.getMetadata()==capacity){



                stack.consumeItem(player);if(stack.stackSize>0)stack.setMetadata(0);
            }
        }return true;
    }
    public static int remainingFood(ItemStack stack,int capacity){return stack==null?capacity:Math.max(0,capacity-Math.max(0,stack.getMetadata()));}
    public static boolean iceCream(ItemStack s){return s!=null&&s.getItem() instanceof ItemBucket&&ItemBucket.STATE_ICECREAM.equals(ItemBucket.getState(s));}
    private static int used(ItemStack s,int capacity){var tag=s.getData();int charges=ItemBucket.getCharges(s);if(tag.getIntegerOrDefault(CHARGES,0)!=charges)return 0;int used=tag.getIntegerOrDefault(BITES,0);return used<0||used>=capacity?0:used;}
    public static int remainingIceCream(ItemStack s,int capacity){return Math.max(0,capacity-used(s,capacity));}
    public static ItemStack biteIceCream(ItemBucket bucket,ItemStack s,Player player){
        int charges=ItemBucket.getCharges(s),capacity=ItemBucket.getBucketState(ItemBucket.STATE_ICECREAM).healAmount();
        if(s.stackSize!=1||charges<=0||charges>bucket.maxCharges||capacity<=0||player.getHealth()>=20)return s;
        if(!player.getGamemode().hasBlockConsumption()){player.heal(1);return s;}
        int next=used(s,capacity)+1;player.heal(1);
        if(next>=capacity){var out=bucket.getContainerItemStack(s);var data=(Map<?,?>)out.getData().getValue();data.remove(BITES);data.remove(CHARGES);return out;}
        var tag=s.getData();tag.putInt(BITES,next);tag.putInt(CHARGES,charges);return s;
    }
}
