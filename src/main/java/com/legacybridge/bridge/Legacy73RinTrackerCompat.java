package com.legacybridge.bridge;

import java.io.File;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Map;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;





public final class Legacy73RinTrackerCompat implements Opcodes {
    private static final String HASH="e5714d8787289d6a20f8d035a36b2d7a6d3b2830a5a84d040ec04f6ae896e37f", PREFIX="mizurin/shieldmod/entities/";
    private static final Map<String,String> CLASSES=Map.of(
        PREFIX+"NetFireEntry.class","8f14f3c6af43d96be6c361ee7e53c9a9d8f636f3e21c375202402915de317fb6",
        PREFIX+"NetShieldEntry.class","766ac6a96534242f41c5db60bac82db09e2a428164cb4c995d4bee35d666c698",
        PREFIX+"NetPotionEntry.class","bb48b4bb093ae42090c0e5ef494d75ba9eb282373ec40fd2e1230565f2913ef8",
        PREFIX+"NetWebEntry.class","807b1aeea54b7def4f659c3bf610eac6e675ff062e08d1bd5ef07615a6d59fa5");
    private static final String ROCK=PREFIX+"EntityRock.class", ROCK_HASH="2538b2a89197de521847ddd65adc92eeaf99b67d13e750a2206c72688a63e0b4", PEBBLE="net/minecraft/core/entity/projectile/ProjectilePebble", WORLD_CTOR="(Lnet/minecraft/core/world/World;)V";
    private Legacy73RinTrackerCompat(){}
    private static String hash(byte[] b){try{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b));}catch(java.security.NoSuchAlgorithmException e){throw new AssertionError(e);}}



    private static final String ROOT_READY_HASH="c6faf1ebd1ef366f5b0e9d25c742308af42899404c0b573d182cee33017a1665";
    static boolean matchesRootReady(File file){try{return file.length()==873667&&ROOT_READY_HASH.equals(hash(Files.readAllBytes(file.toPath())));}catch(java.io.IOException e){return false;}}
    static boolean matches(File file){try{return file.length()==876749&&HASH.equals(hash(Files.readAllBytes(file.toPath())))||matchesRootReady(file);}catch(java.io.IOException e){return false;}}
    static byte[] rewrite(String n,byte[] raw){
        if(n.equals(ROCK)&&hash(raw).equals(ROCK_HASH)){
            var rock=new ClassNode();new ClassReader(raw).accept(rock,0);
            if(!PEBBLE.equals(rock.superName)||rock.methods.stream().anyMatch(m->m.name.equals("<init>")&&m.desc.equals(WORLD_CTOR))||rock.methods.stream().noneMatch(m->m.name.equals("<init>")&&m.desc.equals("(Lnet/minecraft/core/world/World;Lnet/minecraft/core/entity/Mob;)V")))throw new IllegalStateException("Rin pebble exact source constructor shape");


            var ctor=new MethodNode(ACC_PUBLIC,"<init>",WORLD_CTOR,null,null);ctor.instructions.add(new VarInsnNode(ALOAD,0));ctor.instructions.add(new VarInsnNode(ALOAD,1));ctor.instructions.add(new MethodInsnNode(INVOKESPECIAL,PEBBLE,"<init>",WORLD_CTOR,false));ctor.instructions.add(new InsnNode(RETURN));rock.methods.add(ctor);
            var output=new ClassWriter(ClassWriter.COMPUTE_MAXS);rock.accept(output);com.legacybridge.Logger.info("[bta73] exact Rin source persisted pebble constructor");return output.toByteArray();
        }
        var expected=CLASSES.get(n);if(expected==null||!expected.equals(hash(raw)))return raw;
        var cn=new ClassNode();new ClassReader(raw).accept(cn,0);
        if(!cn.interfaces.contains("net/minecraft/core/net/entity/ITrackedEntry")||cn.methods.stream().noneMatch(m->m.name.equals("getPacketDelay")&&m.desc.equals("()I")&&(m.access&ACC_PUBLIC)!=0)||cn.methods.stream().anyMatch(m->m.name.equals("getMovementPacketDelay")&&m.desc.equals("()I")))throw new IllegalStateException("Rin tracker exact source shape "+n);
        var m=new MethodNode(ACC_PUBLIC,"getMovementPacketDelay","()I",null,null);
        m.instructions.add(new VarInsnNode(ALOAD,0));m.instructions.add(new MethodInsnNode(INVOKEVIRTUAL,cn.name,"getPacketDelay","()I",false));m.instructions.add(new InsnNode(IRETURN));cn.methods.add(m);
        var writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);cn.accept(writer);com.legacybridge.Logger.info("[bta73] exact Rin source tracking ABI "+n);return writer.toByteArray();
    }
}
