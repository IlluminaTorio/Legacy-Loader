package com.legacybridge.bridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.io.File;
import java.io.IOException;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.zip.ZipFile;

public final class LegacyStationElapsedTimeTransform implements Opcodes {
    private static final String TRACKER="net/danygames2014/buildcraft/api/core/SafeTimeTracker";
    private static final String WORLD="net/minecraft/core/world/World";
    private static final String CLASS_HASH="2a10f157d3b528345918b05b9b2b9c8f3a84e30d0ff5ed2ec3c466fb02076b00";
    private LegacyStationElapsedTimeTransform(){}

    private static void verifyOriginal(File original) {
        if(!LegacyStationNativeInventory.verifiedBuildcraft(original))throw new IllegalStateException("Unverified original BuildCraft 1.8 Babric archive");
        try(ZipFile zip=new ZipFile(original)){
            var entry=zip.getEntry(TRACKER+".class");
            if(entry==null||entry.getSize()!=1757L)throw new IOException("Unexpected source SafeTimeTracker size");
            try(var in=zip.getInputStream(entry)){
                byte[] originalClass=in.readNBytes(1758);
                if(originalClass.length!=1757||!CLASS_HASH.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(originalClass))))
                    throw new IOException("Unexpected source SafeTimeTracker identity");
            }
        }catch(Exception failure){throw new IllegalStateException("Cannot verify actual original SafeTimeTracker codec",failure);}
    }

    public static byte[] transform(byte[] raw,File original){
        ClassReader reader=new ClassReader(raw);
        if(!TRACKER.equals(reader.getClassName()))return raw;
        verifyOriginal(original);
        ClassNode node=new ClassNode();reader.accept(node,0);
        int delay=0,mark=0;
        for(MethodNode method:node.methods)for(AbstractInsnNode insn:method.instructions.toArray())if(insn instanceof MethodInsnNode call&&WORLD.equals(call.owner)&&"()J".equals(call.desc)&&"getWorldTime".equals(call.name)){
            if(call.getOpcode()!=INVOKEVIRTUAL||call.itf)throw new IllegalStateException("Unexpected source SafeTimeTracker world invocation");
            if("markTimeIfDelay".equals(method.name)&&"(Lnet/minecraft/core/world/World;J)Z".equals(method.desc))delay++;
            else if("markTime".equals(method.name)&&"(Lnet/minecraft/core/world/World;)V".equals(method.desc))mark++;
            else throw new IllegalStateException("Unexpected source SafeTimeTracker elapsed callsite "+method.name+method.desc);
            call.name="getTotalWorldTime";
        }
        if(delay!=1||mark!=1)throw new IllegalStateException("Unreviewed source SafeTimeTracker elapsed/day call layout "+delay+"/"+mark);
        ClassWriter writer=new ClassWriter(0);node.accept(writer);return writer.toByteArray();
    }
}
