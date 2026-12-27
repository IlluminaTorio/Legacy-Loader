package com.legacybridge;

import java.security.MessageDigest;
import java.util.HexFormat;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;



public final class LegacyMillenaireGroundFill {
    private static final String ORIGINAL =
            "a4c6b0e925f38e3de99aa53ae6c0dc842a8ed263827328481409c97a31a4458e";

    private LegacyMillenaireGroundFill() {}

    public static int copyableGround(int legacyBlockId) {
        return legacyBlockId == 7 ? 0 : legacyBlockId;
    }

    static byte[] remapOriginal(byte[] source) {
        try {
            ClassReader reader=new ClassReader(source);
            if(!"MLBuildingPlan$BuildingBlock".equals(reader.getClassName())
                    ||!ORIGINAL.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(source))))return source;
            ClassNode type=new ClassNode();
            reader.accept(type,0);
            for(MethodNode method:type.methods){
                if(!"build".equals(method.name)||!"(Lfd;Z)V".equals(method.desc))continue;
                int groundTests=0;
                MethodInsnNode scan=null;
                for(AbstractInsnNode insn:method.instructions){
                    if(insn instanceof MethodInsnNode call&&call.getOpcode()==Opcodes.INVOKESTATIC
                       &&"MLHelper".equals(call.owner)&&"isBlockIdValidGround".equals(call.name)&&"(I)Z".equals(call.desc)){
                        if(++groundTests==2)scan=call;
                    }
                }
                if(groundTests!=2||scan==null)return source;
                method.instructions.insertBefore(scan,new MethodInsnNode(Opcodes.INVOKESTATIC,
                        "com/legacybridge/LegacyMillenaireGroundFill","copyableGround","(I)I",false));
                ClassWriter writer=new ClassWriter(0);
                type.accept(writer);
                Logger.info("[millenaire] original terrain fill no longer copies bedrock upward");
                return writer.toByteArray();
            }
        }catch(Exception|LinkageError failure){
            Logger.warn("[millenaire] terrain fill patch rejected: "+failure);
        }
        return source;
    }
}
