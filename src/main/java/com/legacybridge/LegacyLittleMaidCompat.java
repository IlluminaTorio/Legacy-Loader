package com.legacybridge;

import java.security.MessageDigest;
import java.util.HexFormat;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;





public final class LegacyLittleMaidCompat implements Opcodes {
    private static final String ENTITY="EntityLittleMaid", BRIDGE="com/legacybridge/bridge/LegacyEntityBridge";
    private LegacyLittleMaidCompat(){}
    static boolean matches(byte[] raw){
        try{return new ClassReader(raw).getClassName().equals(ENTITY)&&"fcc4f7b1a741f3679a34b6624fd8184c9170707eb974dcce11b4971553b344a0".equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(raw)));}
        catch(java.security.NoSuchAlgorithmException e){throw new AssertionError(e);}
    }




    public static net.minecraft.src.ItemStack heldItem(net.minecraft.core.entity.player.Player player){
        var inventory=com.legacybridge.bridge.LegacyEngineBridge.getInventoryPlayer(player);
        return inventory==null?null:inventory.getCurrentItem();
    }
    public static boolean randomTexture(String configured){return configured==null||configured.isEmpty();}



    public static void selectMaidHotbar(net.minecraft.src.InventoryPlayer inventory,int item,boolean ignored){
        for(int i=0;i<inventory.mainInventory.length;i++){var stack=inventory.mainInventory[i];if(stack!=null&&stack.itemID==item){if(i<9)inventory.currentItem=i;return;}}
    }
    static boolean matchesIff(byte[] raw){
        try{return new ClassReader(raw).getClassName().equals("GuiLittleMaidIFF")&&"8ff87b8fb6e6cac4066607addfa5d94da35e54b479c490ef1771277579de845a".equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(raw)));}
        catch(java.security.NoSuchAlgorithmException e){throw new AssertionError(e);}
    }



    static byte[] remapIff(byte[] bytes){
        var c=new ClassNode();new ClassReader(bytes).accept(c,0);
        if(!c.name.equals("GuiLittleMaidIFF"))throw new IllegalStateException("Exact Maid IFF source class changed");
        int sites=0;
        for(var m:c.methods)if(m.name.equals("<init>")&&m.desc.equals("(Lnet/minecraft/core/world/World;)V"))for(var i:m.instructions.toArray())if(i instanceof MethodInsnNode call&&call.owner.equals("net/minecraft/src/ModLoader")&&call.name.equals("getPrivateValue")&&call.desc.equals("(Ljava/lang/Class;Ljava/lang/Object;I)Ljava/lang/Object;")){
            var index=prior(i);var instance=prior(index);var klass=prior(instance);
            if(index.getOpcode()!=ICONST_0||instance.getOpcode()!=ACONST_NULL||!(klass instanceof LdcInsnNode literal)||!Type.getObjectType("net/minecraft/core/entity/EntityDispatcher").equals(literal.cst))throw new IllegalStateException("Exact Maid IFF registry source shape changed");
            m.instructions.remove(index);m.instructions.remove(instance);m.instructions.remove(klass);
            call.owner="com/legacybridge/LegacyEntityNameMap";call.name="view";call.desc="()Ljava/util/Map;";sites++;
        }
        if(sites!=1)throw new IllegalStateException("Exact Maid IFF registry source site missing");
        var w=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(w);return w.toByteArray();
    }
    static boolean matchesInventory(byte[] raw){
        try{return new ClassReader(raw).getClassName().equals("InventoryLittleMaid")&&"b164e1044705849b6170355bf908be723a1e179bbe028fd18f04f0b2631a9d69".equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(raw)));}
        catch(java.security.NoSuchAlgorithmException e){throw new AssertionError(e);}
    }



    static byte[] remapInventory(byte[] bytes){
        var c=new ClassNode();new ClassReader(bytes).accept(c,0);
        if(!c.name.equals("InventoryLittleMaid"))throw new IllegalStateException("Exact Maid inventory source class changed");
        int main=0,armor=0;
        for(var m:c.methods)if(m.name.equals("<init>")||m.name.equals("readFromNBT"))for(var i:m.instructions.toArray())if(i.getOpcode()==POP2){
            var allocate=prior(i);var size=prior(allocate);var receiver=prior(size);
            if(!(allocate instanceof TypeInsnNode t)||t.getOpcode()!=ANEWARRAY||!t.desc.equals("net/minecraft/src/ItemStack")||!(receiver instanceof VarInsnNode v)||v.getOpcode()!=ALOAD||v.var!=0)continue;
            String field;
            if(size instanceof IntInsnNode n&&n.getOpcode()==BIPUSH&&n.operand==18){field="mainInventory";main++;}
            else if(size.getOpcode()==ICONST_4&&m.name.equals("readFromNBT")){field="armorInventory";armor++;}
            else continue;
            m.instructions.set(i,new FieldInsnNode(PUTFIELD,"net/minecraft/src/InventoryPlayer",field,"[Lnet/minecraft/src/ItemStack;"));
        }
        if(main!=2||armor!=1)throw new IllegalStateException("Exact Maid detached array allocation shape changed");
        var w=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(w);return w.toByteArray();
    }
    static boolean matchesAvatar(byte[] raw){
        try{return new ClassReader(raw).getClassName().equals("EntityLittleMaidAvatar")&&"121975d4408fbf719ed20f3103f73810ec321848ba6bf9ffb26401db9deea7a2".equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(raw)));}
        catch(java.security.NoSuchAlgorithmException e){throw new AssertionError(e);}
    }
    static byte[] remapAvatar(byte[] bytes){
        var c=new ClassNode();new ClassReader(bytes).accept(c,0);
        if(!c.name.equals("EntityLittleMaidAvatar"))throw new IllegalStateException("Exact Maid avatar source class changed");
        int sites=0;
        for(var m:c.methods)if(m.name.equals("<init>")&&m.desc.equals("(Lnet/minecraft/core/world/World;LEntityLittleMaid;)V"))for(var i:m.instructions.toArray())if(i.getOpcode()==POP2){
            var field=prior(i);var maid=prior(field);var avatar=prior(maid);
            if(field instanceof FieldInsnNode f&&f.getOpcode()==GETFIELD&&f.owner.equals(ENTITY)&&f.name.equals("maidInventory")&&f.desc.equals("LInventoryLittleMaid;")&&maid instanceof VarInsnNode v&&v.getOpcode()==ALOAD&&v.var==2&&avatar instanceof VarInsnNode a&&a.getOpcode()==ALOAD&&a.var==0){
                m.instructions.set(i,new MethodInsnNode(INVOKESTATIC,"com/legacybridge/bridge/LegacyEngineBridge","registerDetachedMaidInventory","(Lnet/minecraft/core/entity/player/Player;Lnet/minecraft/src/InventoryPlayer;)V",false));sites++;
            }
        }
        if(sites!=1)throw new IllegalStateException("Exact Maid avatar shared inventory source shape changed");
        var w=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(w);return w.toByteArray();
    }
    private static AbstractInsnNode prior(AbstractInsnNode n){do{n=n.getPrevious();}while(n!=null&&n.getOpcode()<0);return n;}
    static byte[] remapMapped(byte[] bytes){
        var c=new ClassNode();new ClassReader(bytes).accept(c,0);
        if(!c.name.equals(ENTITY))throw new IllegalStateException("Exact Little Maid class shape changed");
        int sites=0,inventorySites=0,textureSites=0;
        for(var m:c.methods)if(m.name.equals("defineSynchedData")&&m.desc.equals("()V"))for(var i:m.instructions.toArray())if(i instanceof MethodInsnNode call&&call.owner.equals(BRIDGE)&&call.name.equals("legacyMobHealth")&&call.desc.equals("(Lnet/minecraft/core/entity/Mob;)I")){
            var receiver=prior(i);if(!(receiver instanceof VarInsnNode v)||v.getOpcode()!=ALOAD||v.var!=0)throw new IllegalStateException("Exact Little Maid watcher receiver shape changed");
            m.instructions.remove(receiver);m.instructions.set(i,new InsnNode(ICONST_0));sites++;
        }
        for(var m:c.methods)if(m.name.equals("<init>")&&m.desc.equals("(Lnet/minecraft/core/world/World;)V"))for(var i:m.instructions.toArray())if(i instanceof MethodInsnNode call&&call.owner.equals("InventoryLittleMaid")&&call.name.equals("setCurrentItem")&&call.desc.equals("(IZ)V")){
            call.setOpcode(INVOKESTATIC);call.owner="com/legacybridge/LegacyLittleMaidCompat";call.name="selectMaidHotbar";call.desc="(Lnet/minecraft/src/InventoryPlayer;IZ)V";call.itf=false;inventorySites++;
        }
        for(var m:c.methods)if(m.name.equals("<init>"))for(var i:m.instructions.toArray())if(i instanceof JumpInsnNode jump&&jump.getOpcode()==IF_ACMPNE){
            var empty=prior(i);var configured=empty==null?null:prior(empty);
            if(empty instanceof LdcInsnNode literal&&"".equals(literal.cst)&&configured instanceof FieldInsnNode field&&field.owner.equals("mod_littleMaidMob")&&field.name.equals("defaultTexture")&&field.desc.equals("Ljava/lang/String;")){
                m.instructions.set(empty,new MethodInsnNode(INVOKESTATIC,"com/legacybridge/LegacyLittleMaidCompat","randomTexture","(Ljava/lang/String;)Z",false));
                jump.setOpcode(IFEQ);textureSites++;
            }
        }
        int heldSites=0;
        for(var m:c.methods)if(m.name.equals("interact")&&m.desc.equals("(Lnet/minecraft/core/entity/player/Player;)Z"))for(var i:m.instructions.toArray())if(i instanceof MethodInsnNode call&&call.owner.equals("com/legacybridge/bridge/LegacyEngineBridge")&&call.name.equals("getCurrentEquippedItemView")&&call.desc.equals("(Lnet/minecraft/core/entity/player/Player;)Lnet/minecraft/src/ItemStack;")){
            call.owner="com/legacybridge/LegacyLittleMaidCompat";call.name="heldItem";heldSites++;
        }
        if(heldSites!=1)throw new IllegalStateException("Exact Little Maid held item source shape changed");
        if(textureSites!=1)throw new IllegalStateException("Exact Little Maid texture preference source shape changed");
        if(inventorySites!=1)throw new IllegalStateException("Exact Little Maid inventory selector shape changed");
        if(sites!=1)throw new IllegalStateException("Exact Little Maid initial watcher shape changed");



        if(c.methods.stream().anyMatch(m->m.name.equals("getMaxHealth")&&m.desc.equals("()I")))throw new IllegalStateException("Exact Maid maximum health source shape changed");
        var maximum=new MethodNode(ACC_PUBLIC,"getMaxHealth","()I",null,null);
        maximum.instructions.add(new IntInsnNode(BIPUSH,20));
        maximum.instructions.add(new InsnNode(IRETURN));
        c.methods.add(maximum);
        var w=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(w);return w.toByteArray();
    }
}
