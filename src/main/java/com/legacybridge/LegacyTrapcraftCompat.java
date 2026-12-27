package com.legacybridge;

import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Random;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;





public final class LegacyTrapcraftCompat implements Opcodes {
    private static final String SOURCE="BlockStickyGravel", BASE="net/minecraft/src/Block", FALLING="net/minecraft/src/BlockLegacyFalling";
    private LegacyTrapcraftCompat(){}
    static boolean matches(byte[] raw){
        try{return new ClassReader(raw).getClassName().equals(SOURCE)&&"0af2e43d2016e041258ea4d70382cf3ee46d54a9a569a456b85f561c6ade33e8".equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(raw)));}
        catch(java.security.NoSuchAlgorithmException e){throw new AssertionError(e);}
    }
    static byte[] remapMapped(byte[] bytes){
        var c=new ClassNode();new ClassReader(bytes).accept(c,0);
        if(!c.name.equals(SOURCE)||!c.superName.equals(BASE))throw new IllegalStateException("Exact Sticky Gravel parent shape changed");
        int ctors=0;boolean drop=false;
        for(var m:c.methods){
            if(m.name.equals("idDropped")&&m.desc.equals("(ILjava/util/Random;)I"))drop=true;
            if(m.name.equals("<init>")&&m.desc.equals("(II)V"))for(var i:m.instructions.toArray())if(i instanceof MethodInsnNode call&&call.getOpcode()==INVOKESPECIAL&&call.owner.equals(BASE)&&call.name.equals("<init>")&&call.desc.equals("(II)V")){call.owner=FALLING;ctors++;}
        }
        if(ctors!=1||drop)throw new IllegalStateException("Exact Sticky Gravel source ctor/drop shape changed");
        c.superName=FALLING;
        var m=new MethodNode(ACC_PUBLIC,"idDropped","(ILjava/util/Random;)I",null,null);
        m.instructions.add(new VarInsnNode(ALOAD,0));m.instructions.add(new VarInsnNode(ALOAD,2));
        m.instructions.add(new MethodInsnNode(INVOKESTATIC,"com/legacybridge/LegacyTrapcraftCompat","gravelDrop","(L"+BASE+";Ljava/util/Random;)I",false));
        m.instructions.add(new InsnNode(IRETURN));c.methods.add(m);
        var writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(writer);return writer.toByteArray();
    }


    public static int gravelDrop(net.minecraft.src.Block gravel,Random random){
        return random.nextInt(10)==0?LegacyDropProvenance.itemId(net.minecraft.src.Item.flint):LegacyDropProvenance.blockId(gravel);
    }
}
