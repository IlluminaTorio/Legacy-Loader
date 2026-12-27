package com.legacybridge;

import java.security.MessageDigest;
import java.util.HexFormat;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;






final class LegacyMillenaireChildCompat implements Opcodes {
    private static final String BASE_SHA="a5b2a145f8f0f79f4f593253408db176188f955815883422a9bf440994045466";
    private LegacyMillenaireChildCompat() {}

    static boolean isStableCodeHash(String bytes) {
        return "bd7de07c9ecafa9caf61b2faaf0a5189673f767dfd40c03f41bbddc7b740955a".equals(bytes);
    }
    static boolean verified(java.io.File code,java.io.File distribution) {
        try {
            return code!=null&&distribution!=null&&distribution.length()==2869407
                &&"3f28455927674251414b799ad23572c1512f24fd6bc3ac160cc51697d6e49f29".equals(LegacyArchiveCache.fingerprint(distribution.toPath()))
                &&isStableCodeHash(LegacyArchiveCache.fingerprint(code.toPath()));
        }catch(java.io.IOException e){return false;}
    }
    static byte[] remapOriginal(byte[] original) {
        ClassReader reader=new ClassReader(original);
        if(!"MLGoalChildGoPlay".equals(reader.getClassName())) return original;
        try {
            if(!BASE_SHA.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(original)))) return original;
        } catch(java.security.NoSuchAlgorithmException e){throw new IllegalStateException(e);}
        ClassNode node=new ClassNode();
        reader.accept(node,0);
        MethodNode perform=null,valid=null;
        for(MethodNode m:node.methods) if("(LMLEntityVillager;)Z".equals(m.desc)){
            if("performAction".equals(m.name))perform=m;
            if("isStillValid".equals(m.name))valid=m;
        }
        if(perform==null||valid==null)return original;
        reset(perform);perform.instructions.add(new InsnNode(ICONST_1));perform.instructions.add(new InsnNode(IRETURN));
        perform.maxStack=1;perform.maxLocals=2;
        reset(valid);valid.exceptions.add("java/lang/Exception");


        LabelNode loop=new LabelNode(),next=new LabelNode(),dest=new LabelNode(),empty=new LabelNode(),result=new LabelNode();
        InsnList i=valid.instructions;
        i.add(new VarInsnNode(ALOAD,0));i.add(new FieldInsnNode(GETFIELD,"MLGoalChildGoPlay","leasure","Z"));
        i.add(new JumpInsnNode(IFEQ,dest));
        i.add(new VarInsnNode(ALOAD,1));i.add(new MethodInsnNode(INVOKEVIRTUAL,"MLEntityVillager","getGoals","()[LMLGoal;",false));
        i.add(new VarInsnNode(ASTORE,2));i.add(new VarInsnNode(ALOAD,2));i.add(new InsnNode(ARRAYLENGTH));i.add(new VarInsnNode(ISTORE,3));
        i.add(new InsnNode(ICONST_0));i.add(new VarInsnNode(ISTORE,4));
        i.add(loop);i.add(new FrameNode(F_APPEND,3,new Object[]{"[LMLGoal;",INTEGER,INTEGER},0,null));
        i.add(new VarInsnNode(ILOAD,4));i.add(new VarInsnNode(ILOAD,3));i.add(new JumpInsnNode(IF_ICMPGE,dest));
        i.add(new VarInsnNode(ALOAD,2));i.add(new VarInsnNode(ILOAD,4));i.add(new InsnNode(AALOAD));i.add(new VarInsnNode(ASTORE,5));
        i.add(new VarInsnNode(ALOAD,5));i.add(new FieldInsnNode(GETFIELD,"MLGoal","leasure","Z"));i.add(new JumpInsnNode(IFNE,next));
        i.add(new VarInsnNode(ALOAD,5));i.add(new VarInsnNode(ALOAD,1));i.add(new MethodInsnNode(INVOKEVIRTUAL,"MLGoal","isPossible","(LMLEntityVillager;)Z",false));
        i.add(new JumpInsnNode(IFEQ,next));i.add(new InsnNode(ICONST_0));i.add(new InsnNode(IRETURN));
        i.add(next);i.add(new FrameNode(F_SAME,0,null,0,null));i.add(new IincInsnNode(4,1));i.add(new JumpInsnNode(GOTO,loop));
        i.add(dest);i.add(new FrameNode(F_CHOP,3,null,0,null));i.add(new VarInsnNode(ALOAD,1));i.add(new FieldInsnNode(GETFIELD,"MLEntityVillager","destPoint","LMLPoint;"));
        i.add(new JumpInsnNode(IFNULL,empty));i.add(new InsnNode(ICONST_1));i.add(new JumpInsnNode(GOTO,result));
        i.add(empty);i.add(new FrameNode(F_SAME,0,null,0,null));i.add(new InsnNode(ICONST_0));
        i.add(result);i.add(new FrameNode(F_SAME1,0,null,1,new Object[]{INTEGER}));i.add(new InsnNode(IRETURN));
        valid.maxStack=2;valid.maxLocals=6;
        ClassWriter writer=new ClassWriter(reader,ClassWriter.COMPUTE_MAXS);node.accept(writer);
        Logger.info("[millenaire] exact 1.4.4 stable child leisure uses original official 1.4.4b interruption semantics");
        return writer.toByteArray();
    }
    private static void reset(MethodNode m){
        m.instructions.clear();m.tryCatchBlocks.clear();
        if(m.localVariables!=null)m.localVariables.clear();
    }
}
