package com.legacybridge;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Label;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

public final class LegacyMoreHealthCompat {
    private static final String HEART_SHA256 =
        "43022dd410433d0d99c546a5f5f9070d23f15aa38504be392dc2eef50f572e88";
    private static final int MAX_HEALTH_DATA = 30;
    private static final java.util.Map<net.minecraft.core.entity.player.Player,Integer> STARTS=
        java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>());
    private static Object originalMod(){
        for(Object mod:BridgeRuntime.REGISTERED_MODS)
            if(mod!=null&&"mod_moreHealth".equals(mod.getClass().getName()))try{
                if(mod.getClass().getField("lb$moreHealthNative").getBoolean(null))return mod;
            }catch(ReflectiveOperationException ignored){}
        return null;
    }
    public static boolean enabled(){return originalMod()!=null;}
    private record Limits(int start,int max){}
    private static Limits limits(){
        Object mod=originalMod();int start=10,max=20;
        if(mod!=null)try{
                                                                           
            Class<?> api=Class.forName("modoptionsapi.ModOptionsAPI",false,mod.getClass().getClassLoader());
            Object options=api.getMethod("getModOptions",String.class).invoke(null,"More Health");
            var read=options.getClass().getMethod("getSliderValue",String.class);
            start=((Number)read.invoke(options,"Starting Health")).intValue();
            max=((Number)read.invoke(options,"Max Health")).intValue();
        }catch(ReflectiveOperationException|LinkageError ignored){}
        max=Math.max(1,Math.min(20,max));start=Math.max(1,Math.min(max,start));
        return new Limits(start*2,max*2);
    }
    public static void define(net.minecraft.core.entity.player.Player p){
        if(!enabled())return;Limits l=limits();
        p.getEntityData().define(MAX_HEALTH_DATA,l.start(),Integer.class);STARTS.put(p,l.start());
    }
    public static int maximum(net.minecraft.core.entity.player.Player p,int stock){
        if(!enabled())return stock;
        try{return p.getEntityData().getInt(MAX_HEALTH_DATA);}
        catch(RuntimeException unavailable){return stock;}
    }
    private static void setMax(net.minecraft.core.entity.player.Player p,int value){
        p.getEntityData().set(MAX_HEALTH_DATA,value);
    }
    public static void tick(net.minecraft.core.entity.player.Player p){
        if(!enabled()||p.world.isClientSide)return;Limits l=limits();
        int old=STARTS.getOrDefault(p,l.start()),max=maximum(p,20);
        if(old!=l.start()){STARTS.put(p,l.start());setMax(p,l.start());p.setHealthRaw(l.start());}
        else if(max>l.max()){setMax(p,l.max());if(p.getHealth()>l.max())p.setHealthRaw(l.max());}
    }
    public static void save(net.minecraft.core.entity.player.Player p,com.mojang.nbt.tags.CompoundTag tag){
        if(!enabled())return;tag.putInt("LegacyMoreHealthMax",maximum(p,20));
        tag.putInt("LegacyMoreHealthStart",STARTS.getOrDefault(p,limits().start()));
    }
    public static void load(net.minecraft.core.entity.player.Player p,com.mojang.nbt.tags.CompoundTag tag){
        if(!enabled())return;Limits l=limits();
        int max=Math.max(2,Math.min(l.max(),tag.getIntegerOrDefault("LegacyMoreHealthMax",l.start())));
        setMax(p,max);STARTS.put(p,tag.getIntegerOrDefault("LegacyMoreHealthStart",l.start()));
    }
    public static void copyAfterRespawn(net.minecraft.core.entity.player.Player old,net.minecraft.core.entity.player.Player next){
        if(!enabled()||old==null||next==null||old==next)return;
        Limits l=limits();int max=Math.min(l.max(),maximum(old,l.start()));
        setMax(next,max);STARTS.put(next,STARTS.getOrDefault(old,l.start()));next.setHealthRaw(next.getMaxHealth());
    }
    public static net.minecraft.src.ItemStack use(net.minecraft.src.ItemStack stack,net.minecraft.core.world.World world,net.minecraft.core.entity.player.Player player){
        if(!enabled()||stack==null||stack.stackSize<=0||player==null||world==null||world.isClientSide)return stack;
        tick(player);Limits l=limits();int now=Math.min(l.max(),maximum(player,l.start())+2);
        setMax(player,now);player.setHealthRaw(player.getMaxHealth());
        if(player.getGamemode().hasBlockConsumption())stack.stackSize--;
        return stack;
    }
    private static net.minecraft.core.item.Item item(String field){
        Object mod=originalMod();if(mod==null)return null;
        try{return ((net.minecraft.src.Item)mod.getClass().getField(field).get(null)).toCore();}
        catch(ReflectiveOperationException ignored){return null;}
    }
    public static net.minecraft.core.item.ItemStack dungeonRoll(java.util.Random random,net.minecraft.core.item.ItemStack stock){
        if(!enabled())return stock;
        net.minecraft.core.item.Item heart=item("heartContainer");
        return heart!=null&&random.nextInt(11)==3?new net.minecraft.core.item.ItemStack(heart):stock;
    }
    public static void ensurePiece(net.minecraft.core.block.entity.TileEntityChest chest){
        if(!enabled())return;
        net.minecraft.core.item.Item piece=item("heartPiece");if(piece==null)return;
        int free=-1;
        for(int i=0;i<chest.getContainerSize();i++){var stack=chest.getItem(i);
            if(stack!=null&&stack.getItem()==piece)return;
            if(stack==null&&free<0)free=i;
        }
        if(free>=0)chest.setItem(free,new net.minecraft.core.item.ItemStack(piece));
    }

    private static final String ORIGINAL_SHA256 =
        "9479503399496654f48abd265a6d42a82ae7f02f0fc409984638169059fd3c1a";

    static byte[] remapOriginal(byte[] original) {
        ClassReader reader = new ClassReader(original);
        boolean mod="mod_moreHealth".equals(reader.getClassName()),heart="ItemHeart".equals(reader.getClassName());
        if (!mod&&!heart) return original;
        try {
            StringBuilder digest = new StringBuilder(64);
            for (byte b : MessageDigest.getInstance("SHA-256").digest(original)) {
                digest.append(Character.forDigit((b >>> 4) & 15, 16));
                digest.append(Character.forDigit(b & 15, 16));
            }
            if (!(mod?ORIGINAL_SHA256:HEART_SHA256).contentEquals(digest)) return original;
        } catch (NoSuchAlgorithmException unavailable) {
            return original;
        }
        org.objectweb.asm.tree.ClassNode node=new org.objectweb.asm.tree.ClassNode();
        reader.accept(node,0);
        if(mod){
            node.fields.add(new org.objectweb.asm.tree.FieldNode(Opcodes.ACC_PUBLIC|Opcodes.ACC_STATIC|Opcodes.ACC_FINAL,
                "lb$moreHealthNative","Z",null,1));
            for(var method:node.methods)if(("OnTickInGame".equals(method.name)&&"(Lnet/minecraft/client/Minecraft;)Z".equals(method.desc))
                    ||("Load".equals(method.name)&&"()V".equals(method.desc))){
                method.instructions.clear();method.tryCatchBlocks.clear();if(method.localVariables!=null)method.localVariables.clear();
                                                                                                
                if("OnTickInGame".equals(method.name)){method.instructions.add(new org.objectweb.asm.tree.InsnNode(Opcodes.ICONST_1));method.instructions.add(new org.objectweb.asm.tree.InsnNode(Opcodes.IRETURN));}
                else method.instructions.add(new org.objectweb.asm.tree.InsnNode(Opcodes.RETURN));
            }
        }else for(var method:node.methods)if("a".equals(method.name)&&"(Liz;Lfd;Lgs;)Liz;".equals(method.desc)){
            method.instructions.clear();method.tryCatchBlocks.clear();if(method.localVariables!=null)method.localVariables.clear();
            for(int i=1;i<=3;i++)method.instructions.add(new org.objectweb.asm.tree.VarInsnNode(Opcodes.ALOAD,i));
            method.instructions.add(new org.objectweb.asm.tree.MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyMoreHealthCompat","use","(Lnet/minecraft/src/ItemStack;Lnet/minecraft/core/world/World;Lnet/minecraft/core/entity/player/Player;)Lnet/minecraft/src/ItemStack;",false));
            method.instructions.add(new org.objectweb.asm.tree.InsnNode(Opcodes.ARETURN));
        }
        ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);node.accept(writer);return writer.toByteArray();
    }
}
