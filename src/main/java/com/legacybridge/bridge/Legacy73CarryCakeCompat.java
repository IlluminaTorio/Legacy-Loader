package com.legacybridge.bridge;

import java.io.File;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.HexFormat;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;





public final class Legacy73CarryCakeCompat implements Opcodes {
    private static final String HASH="2b8d4aa549dc051565c49a65f32a15b9cefdd3d6a078389f99555448bd2f1711";
    private static final String CAKE="rootenginear/carrycakeandpie/entity/TileEntityCake", PIE="rootenginear/carrycakeandpie/entity/TileEntityPiePumpkin";
    private static final String CAKE_HASH="be51ca320d1fa8480c3c774239b872157762fd65e299f1553ed80c217ca08dbd", PIE_HASH="48f453933491ea7d71c9a41c760aa7662642c34b72f37bf30b54fbabc43d402d";
    private static final String TE="net/minecraft/core/block/entity/TileEntity", SOURCE="net/minecraft/core/world/ICarrySource", PRED="(Lnet/minecraft/core/world/World;Lnet/minecraft/core/entity/Entity;)Z", PICK="(Lnet/minecraft/core/world/World;Lnet/minecraft/core/entity/Entity;Lnet/minecraft/core/world/pos/TilePosc;)Lnet/minecraft/core/world/ICarriable;";
    private Legacy73CarryCakeCompat(){}
    private static String hash(byte[] b){try{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b));}catch(java.security.NoSuchAlgorithmException e){throw new AssertionError(e);}}
    static boolean matches(File file){try{return file.length()==596407&&HASH.equals(hash(Files.readAllBytes(file.toPath())));}catch(java.io.IOException e){return false;}}
    static byte[] rewrite(String n,byte[] raw){
        if(!(n.equals(CAKE+".class")&&hash(raw).equals(CAKE_HASH)||n.equals(PIE+".class")&&hash(raw).equals(PIE_HASH)))return raw;
        var cn=new ClassNode();new ClassReader(raw).accept(cn,0);
        if(!TE.equals(cn.superName)||cn.interfaces.contains(SOURCE)||cn.methods.stream().noneMatch(m->m.name.equals("canBeCarried")&&m.desc.equals(PRED))||cn.methods.stream().anyMatch(m->m.name.equals("pickup")&&m.desc.equals(PICK)))throw new IllegalStateException("Carry Cake exact source class shape "+n);
        cn.interfaces.add(SOURCE);var m=new MethodNode(ACC_PUBLIC,"pickup",PICK,null,null);var yes=new LabelNode();
        m.instructions.add(new VarInsnNode(ALOAD,0));m.instructions.add(new VarInsnNode(ALOAD,1));m.instructions.add(new VarInsnNode(ALOAD,2));m.instructions.add(new MethodInsnNode(INVOKEVIRTUAL,cn.name,"canBeCarried",PRED,false));m.instructions.add(new JumpInsnNode(IFNE,yes));m.instructions.add(new InsnNode(ACONST_NULL));m.instructions.add(new InsnNode(ARETURN));m.instructions.add(yes);m.instructions.add(new FrameNode(F_SAME,0,null,0,null));m.instructions.add(new VarInsnNode(ALOAD,0));m.instructions.add(new VarInsnNode(ALOAD,1));m.instructions.add(new VarInsnNode(ALOAD,2));m.instructions.add(new VarInsnNode(ALOAD,3));m.instructions.add(new MethodInsnNode(INVOKESPECIAL,TE,"pickup",PICK,false));m.instructions.add(new InsnNode(ARETURN));cn.methods.add(m);




        for(String name:new String[]{"readAdditionalData","writeAdditionalData"}){
            String signature="(Lcom/mojang/nbt/tags/CompoundTag;)V";
            if(cn.methods.stream().anyMatch(old->old.name.equals(name)&&old.desc.equals(signature)))throw new IllegalStateException("Carry Cake exact source NBT shape "+n);
            var empty=new MethodNode(ACC_PUBLIC,name,signature,null,null);empty.instructions.add(new InsnNode(RETURN));cn.methods.add(empty);
        }
        var writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);cn.accept(writer);com.legacybridge.Logger.info("[bta73] exact Carry Cake pickup ABI "+n);return writer.toByteArray();
    }
}
