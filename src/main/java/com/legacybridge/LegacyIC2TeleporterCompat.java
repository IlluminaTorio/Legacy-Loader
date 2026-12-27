package com.legacybridge;

import java.lang.ref.WeakReference;
import java.util.*;
import net.minecraft.src.ItemStack;
import net.minecraft.core.world.World;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.entity.player.Player;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;




public final class LegacyIC2TeleporterCompat implements Opcodes {
    private static final String BLOCK="ic2/BlockMachine2", TILE="ic2/TileEntityTeleporter";
    private static final String B_HASH="1e52589b0894783359511773f2036ea01bc4aabebd75f2aef5fd7b70aba4d5a7";
    private static final String T_HASH="4f83ae150ed5ac6feecf19abee6cb3e9ce9f69eaedde358e4f5a5a53549b4c8f";
    private static final String HELPER="com/legacybridge/LegacyIC2TeleporterCompat", NATIVE_TILE="Lnet/minecraft/core/block/entity/TileEntity;",
        PLAYER="Lnet/minecraft/core/entity/player/Player;", STACK="Lnet/minecraft/src/ItemStack;",
        WORLD="Lnet/minecraft/core/world/World;", POS="net/minecraft/core/world/pos/TilePosc";
    private static final ThreadLocal<Player> ACTOR=new ThreadLocal<>();
    private static final Map<World,Map<Integer,WeakReference<TileEntity>>> WORLDS=new WeakHashMap<>();
    private LegacyIC2TeleporterCompat(){}
    static boolean matches(byte[] bytes){
        String name=new ClassReader(bytes).getClassName();
        return (name.equals(BLOCK)&&LegacyPortalOriginCompat.sourceClass(bytes,B_HASH))
              ||(name.equals(TILE)&&LegacyPortalOriginCompat.sourceClass(bytes,T_HASH));
    }
    private static MethodInsnNode call(String name,String desc){return new MethodInsnNode(INVOKESTATIC,HELPER,name,desc,false);}
    private static void replaceBody(MethodNode m,String name,String desc,int opcode){
        m.instructions.clear();m.tryCatchBlocks.clear();if(m.localVariables!=null)m.localVariables.clear();
        m.instructions.add(new VarInsnNode(m.desc.startsWith("(I")?ILOAD:ALOAD,0));
        m.instructions.add(call(name,desc));m.instructions.add(new InsnNode(opcode));m.maxLocals=1;
    }

    static byte[] remapMapped(byte[] bytes){
        var node=new ClassNode();new ClassReader(bytes).accept(node,0);
        int changes=0;
        if(node.name.equals(BLOCK)){
            for(var m:node.methods)if(m.name.equals("onBlockClicked")||m.name.equals("blockActivated")){
                for(var i:m.instructions.toArray())if(i instanceof MethodInsnNode x&&x.owner.equals(TILE)&&
                    (x.name.equals("getFrequency")||x.name.equals("setFrequency"))){
                    m.instructions.insertBefore(x,new VarInsnNode(ALOAD,5));
                    m.instructions.set(x,call(x.name,"("+NATIVE_TILE+STACK+PLAYER+")"+(x.name.equals("setFrequency")?"Z":"V")));changes++;
                }
            }
            var m=new MethodNode(ACC_PUBLIC,"onAttacked","("+WORLD+"L"+POS+";"+PLAYER+"Lnet/minecraft/core/util/helper/Side;DD)V",null,null);
            m.instructions.add(new VarInsnNode(ALOAD,0));m.instructions.add(new VarInsnNode(ALOAD,1));
            for(String axis:List.of("x","y","z")){
                m.instructions.add(new VarInsnNode(ALOAD,2));
                m.instructions.add(new MethodInsnNode(INVOKEINTERFACE,POS,axis,"()I",true));
            }
            m.instructions.add(new VarInsnNode(ALOAD,3));
            m.instructions.add(new MethodInsnNode(INVOKEVIRTUAL,BLOCK,"onBlockClicked","("+WORLD+"III"+PLAYER+")V",false));
            m.instructions.add(new InsnNode(RETURN));m.maxLocals=9;node.methods.add(m);changes++;
            if(changes!=3)throw new IllegalStateException("IC2 Teleporter block callback shape "+changes);
        }else if(node.name.equals(TILE)){
            for(var m:node.methods){
                if(m.name.equals("register")&&m.desc.equals("(L"+TILE+";)Z")){replaceBody(m,"register","("+NATIVE_TILE+")Z",IRETURN);changes++;}
                else if(m.name.equals("remove")&&m.desc.equals("(L"+TILE+";)V")){replaceBody(m,"remove","("+NATIVE_TILE+")V",RETURN);changes++;}
                else if(m.name.equals("getCoords")&&m.desc.equals("(I)[I")){replaceBody(m,"uniqueCoords","(I)[I",ARETURN);changes++;}
                else if(m.name.equals("tick")){
                    for(var i:m.instructions.toArray())if(i instanceof FieldInsnNode f&&f.getOpcode()==GETFIELD&&f.owner.equals(TILE)&&f.name.equals("registered")&&f.desc.equals("Z")){
                        m.instructions.set(f,call("isRegistered","("+NATIVE_TILE+")Z"));changes++;
                    }else if(i instanceof MethodInsnNode x&&x.owner.equals(TILE)&&x.name.equals("getCoords")&&x.desc.equals("(I)[I")){
                        m.instructions.insertBefore(x,new VarInsnNode(ALOAD,0));
                        m.instructions.set(x,call("coords","(I"+NATIVE_TILE+")[I"));changes++;
                    }
                }else if(m.name.equals("setFrequency")||m.name.equals("getFrequency")){
                    int sites=0;
                    for(var i:m.instructions.toArray())if(i instanceof MethodInsnNode x){
                        if(x.owner.equals("net/minecraft/src/ModLoader")&&x.name.equals("getMinecraftInstance")){m.instructions.remove(x);sites++;}
                        else if(x.owner.equals("com/legacybridge/bridge/MinecraftFieldBridge")&&x.name.equals("ingameGUI")){m.instructions.remove(x);sites++;}
                        else if(x.owner.equals("net/minecraft/src/GuiIngame")&&x.name.equals("addChatMessage")){
                            m.instructions.set(x,call("speak","(Ljava/lang/String;)V"));sites++;
                        }
                    }
                    if(sites!=3)throw new IllegalStateException("IC2 Teleporter chat shape "+m.name+" "+sites);
                    changes++;
                }
            }
            if(changes!=7)throw new IllegalStateException("IC2 Teleporter tile shape "+changes);
        }else throw new IllegalStateException(node.name);
        ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);node.accept(writer);
        Logger.info("[IC2] "+node.name+" exact world-local frequency transmitter compat");return writer.toByteArray();
    }
    private static Object invoke(TileEntity tile,String method,ItemStack stack){
        if(tile==null)return null;
        try{return tile.getClass().getMethod(method,ItemStack.class).invoke(tile,stack);}
        catch(ReflectiveOperationException e){throw new IllegalStateException("IC2 frequency source "+method,e);}
    }
    public static void getFrequency(TileEntity tile,ItemStack stack,Player player){
        Player prior=ACTOR.get();ACTOR.set(player);
        try{invoke(tile,"getFrequency",stack);}finally{restore(prior);}
    }
    public static boolean setFrequency(TileEntity tile,ItemStack stack,Player player){
        Player prior=ACTOR.get();ACTOR.set(player);
        try{
            boolean changed=Boolean.TRUE.equals(invoke(tile,"setFrequency",stack));
            if(changed&&tile.worldObj!=null&&!tile.worldObj.isClientSide)tile.setChanged();
            return changed;
        }finally{restore(prior);}
    }
    private static void restore(Player prior){if(prior==null)ACTOR.remove();else ACTOR.set(prior);}
    public static void speak(String message){Player player=ACTOR.get();if(player!=null&&player.world!=null&&!player.world.isClientSide)player.sendMessage(message);}
    private static int freq(TileEntity tile){
        try{return tile.getClass().getField("ownFreq").getInt(tile);}
        catch(ReflectiveOperationException e){throw new IllegalStateException("IC2 own frequency",e);}
    }
    private static boolean valid(TileEntity tile){
        if(tile==null||tile.worldObj==null||tile.tilePos==null||tile.isInvalid())return false;
        var w=tile.worldObj;var p=tile.tilePos;
        return !w.isClientSide&&w.isChunkLoaded(Math.floorDiv(p.x(),16),Math.floorDiv(p.z(),16))&&w.getTileEntity(p)==tile;
    }
    public static synchronized boolean isRegistered(TileEntity tile){
        if(tile==null||tile.worldObj==null)return false;
        if(tile.worldObj.isClientSide){try{return tile.getClass().getField("registered").getBoolean(tile);}catch(ReflectiveOperationException e){throw new IllegalStateException(e);}}
        var entries=WORLDS.get(tile.worldObj);if(entries==null)return false;
        var ref=entries.get(freq(tile));return ref!=null&&ref.get()==tile;
    }
    public static synchronized boolean register(TileEntity tile){
        if(tile==null||tile.worldObj==null)return false;

        if(tile.worldObj.isClientSide)return true;
        if(!valid(tile))return false;
        var entries=WORLDS.computeIfAbsent(tile.worldObj,w->new HashMap<>());
        entries.values().removeIf(ref->!valid(ref.get()));
        int key=freq(tile);var prior=entries.get(key);
        if(prior!=null&&prior.get()!=tile)return false;
        entries.put(key,new WeakReference<>(tile));return true;
    }
    public static synchronized void remove(TileEntity tile){
        if(tile==null||tile.worldObj==null)return;
        var entries=WORLDS.get(tile.worldObj);if(entries==null)return;
        entries.values().removeIf(ref->ref.get()==tile||!valid(ref.get()));
        if(entries.isEmpty())WORLDS.remove(tile.worldObj);
    }
    private static int[] coord(Map<Integer,WeakReference<TileEntity>> entries,int key){
        if(entries==null)return null;
        var ref=entries.get(key);var tile=ref==null?null:ref.get();
        if(!valid(tile)){entries.remove(key);return null;}
        var p=tile.tilePos;return new int[]{p.x(),p.y(),p.z()};
    }
    public static synchronized int[] coords(int key,TileEntity source){
        if(!valid(source))return null;
        return coord(WORLDS.get(source.worldObj),key);
    }

    public static synchronized int[] uniqueCoords(int key){
        int[] found=null;
        for(var entries:WORLDS.values()){
            var next=coord(entries,key);if(next!=null){if(found!=null)return null;found=next;}
        }
        return found;
    }
}
