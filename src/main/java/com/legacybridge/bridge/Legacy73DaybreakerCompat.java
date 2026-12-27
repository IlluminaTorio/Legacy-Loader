package com.legacybridge.bridge;

import java.io.File;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.HexFormat;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;




public final class Legacy73DaybreakerCompat implements Opcodes {
    private static final String HASH="e8e171bbb6c3142632d503e0f8fe2cc53bf93f087169ba40827a6412cf277412";
    private static final String MIXIN="gungun974/btadaybreaker/mixin/MinecraftServerMixin", RAW="333c597faf1f8c64d64ceeba4cd8f2a3541412163decd9be6ffb9c657ad5e093";
    private Legacy73DaybreakerCompat(){}
    private static String hash(byte[] b){try{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b));}catch(java.security.NoSuchAlgorithmException e){throw new AssertionError(e);}}
    static boolean matches(File file){try{return file.length()==821595&&HASH.equals(hash(Files.readAllBytes(file.toPath())));}catch(java.io.IOException e){return false;}}
    static byte[] rewrite(String n,byte[] raw){
        if(!n.equals(MIXIN+".class")||!hash(raw).equals(RAW))return raw;
        var cn=new ClassNode();new ClassReader(raw).accept(cn,0);int fields=0,keys=0,guards=0;
        for(var m:cn.methods){
            boolean traffic=m.name.equals("btadaybreaker$handlePlayerTraffic")&&m.desc.equals("()V");
            boolean tick=m.name.equals("doTickHandler")&&m.desc.equals("(Lorg/spongepowered/asm/mixin/injection/callback/CallbackInfo;)V");
            if(!traffic&&!tick)continue;
            LabelNode next=null;
            for(var i:m.instructions)if(i instanceof IincInsnNode counter&&counter.var==(traffic?3:7)&&counter.incr==1){for(var j=i.getPrevious();j!=null&&j.getOpcode()<0;j=j.getPrevious())if(j instanceof LabelNode l){next=l;break;}}
            if(next==null)throw new IllegalStateException("Daybreaker exact loop shape "+m.name);
            for(var i:m.instructions.toArray()){
                if(i instanceof FieldInsnNode f&&f.getOpcode()==GETSTATIC&&f.owner.equals("net/minecraft/core/world/Dimension")&&f.name.equals("PARADISE")){f.name="DRIFT";fields++;}
                else if(tick&&i instanceof LdcInsnNode constant&&"allow-paradise".equals(constant.cst)){constant.cst="allow-drift";keys++;}
                else if(i instanceof VarInsnNode store&&store.getOpcode()==ASTORE&&store.var==(traffic?5:9)&&store.getPrevious() instanceof MethodInsnNode call&&call.owner.equals(MIXIN)&&call.name.equals("getDimensionWorld")&&call.desc.equals("(I)Lnet/minecraft/server/world/WorldServer;")){



                    var guard=new InsnList();guard.add(new VarInsnNode(ALOAD,store.var));guard.add(new JumpInsnNode(IFNULL,next));m.instructions.insert(store,guard);guards++;
                }
            }
        }
        if(fields!=3||keys!=1||guards!=2)throw new IllegalStateException("Daybreaker exact source shape "+fields+"/"+keys+"/"+guards);
        var writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);cn.accept(writer);com.legacybridge.Logger.info("[bta73] exact Daybreaker source dimension ABI");return writer.toByteArray();
    }
}
