package com.legacybridge.bridge;

import java.io.File;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;




public final class Legacy73EdibleMossCompat implements Opcodes {
    private static final String HASH="f2cdbb29decd5f3e2fa476365859bff597dd7639121978db33b86f27e2501a6e", RAW="390f52e6182a66db882f5efead1abc64ff42f28c668098eb854b31a9f43cd1b2";
    private static final String MIXIN="camoweed/ediblemoss/mixin/EatMossyMixin", INJECT="Lorg/spongepowered/asm/mixin/injection/Inject;", H="com/legacybridge/bridge/Legacy73EdibleMossCompat", W="Lnet/minecraft/core/world/World;", POS="net/minecraft/core/world/pos/TilePosc", PLAYER="Lnet/minecraft/core/entity/player/Player;", SIDE="Lnet/minecraft/core/util/helper/Side;", CI="Lorg/spongepowered/asm/mixin/injection/callback/CallbackInfoReturnable;";
    private static final String OLD="("+W+"III"+PLAYER+SIDE+"DD"+CI+")V", NEW="("+W+"L"+POS+";"+PLAYER+SIDE+"DD"+CI+")V";
    private Legacy73EdibleMossCompat(){}
    private static String hash(byte[] b){try{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b));}catch(java.security.NoSuchAlgorithmException e){throw new AssertionError(e);}}
    static boolean matches(File file){try{return file.length()==670887&&HASH.equals(hash(Files.readAllBytes(file.toPath())));}catch(java.io.IOException e){return false;}}
    static byte[] rewrite(String n,byte[] raw){
        if(!n.equals(MIXIN+".class")||!hash(raw).equals(RAW))return raw;
        var cn=new ClassNode();new ClassReader(raw).accept(cn,0);var m=cn.methods.stream().filter(old->old.name.equals("onUse")&&old.desc.equals(OLD)).findFirst().orElseThrow();
        var injection=m.visibleAnnotations.stream().filter(a->a.desc.equals(INJECT)).findFirst().orElseThrow();m.visibleAnnotations.remove(injection);
        for(int i=0;i<injection.values.size();i+=2)if("method".equals(injection.values.get(i)))injection.values.set(i+1,new ArrayList<>(List.of("onInteracted("+W+"L"+POS+";"+PLAYER+SIDE+"DD)Z")));
        injection.values.add("remap");injection.values.add(false);
        if(m.invisibleAnnotations==null)m.invisibleAnnotations=new ArrayList<>();m.invisibleAnnotations.add(new AnnotationNode("Lorg/spongepowered/asm/mixin/Unique;"));
        int gets=0,sets=0;
        for(var i:m.instructions)if(i instanceof MethodInsnNode call&&call.owner.equals("net/minecraft/core/world/World")&&call.getOpcode()==INVOKEVIRTUAL){
            if(call.name.equals("getBlockId")&&call.desc.equals("(III)I")){call.setOpcode(INVOKESTATIC);call.owner=H;call.name="physicalId";call.desc="("+W+"III)I";gets++;}
            else if(call.name.equals("setBlockWithNotify")&&call.desc.equals("(IIII)Z")){call.setOpcode(INVOKESTATIC);call.owner=H;call.name="setPhysical";call.desc="("+W+"IIII)Z";sets++;}
        }
        if(gets!=7||sets!=7)throw new IllegalStateException("Edible Moss exact source shape "+gets+"/"+sets);
        var f=new MethodNode(ACC_PRIVATE,"legacybridge$edibleMossUse",NEW,null,null);f.visibleAnnotations=new ArrayList<>();f.visibleAnnotations.add(injection);
        f.instructions.add(new VarInsnNode(ALOAD,0));f.instructions.add(new VarInsnNode(ALOAD,1));
        for(String coordinate:new String[]{"x","y","z"}){f.instructions.add(new VarInsnNode(ALOAD,2));f.instructions.add(new MethodInsnNode(INVOKEINTERFACE,POS,coordinate,"()I",true));}
        f.instructions.add(new VarInsnNode(ALOAD,3));f.instructions.add(new VarInsnNode(ALOAD,4));f.instructions.add(new VarInsnNode(DLOAD,5));f.instructions.add(new VarInsnNode(DLOAD,7));f.instructions.add(new VarInsnNode(ALOAD,9));f.instructions.add(new MethodInsnNode(INVOKESPECIAL,MIXIN,"onUse",OLD,false));f.instructions.add(new InsnNode(RETURN));cn.methods.add(f);
        var writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);cn.accept(writer);com.legacybridge.Logger.info("[bta73] exact Edible Moss positional interaction ABI");return writer.toByteArray();
    }
    public static int physicalId(World world,int x,int y,int z){return world.getBlockType(new TilePos(x,y,z)).id();}
    public static boolean setPhysical(World world,int x,int y,int z,int id){var block=Blocks.getBlock(id);return block!=null&&world.setBlockTypeNotify(new TilePos(x,y,z),block);}
}
