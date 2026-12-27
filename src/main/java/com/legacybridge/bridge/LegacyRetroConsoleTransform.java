package com.legacybridge.bridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.io.File;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Map;
import java.util.Set;



public final class LegacyRetroConsoleTransform {
    private static final String ORIGINAL="b82604ed559bdd6c910206ab377e108330295c9841b58eaa0043c08f1aa5c99f";
    private static final String SHARED="com/matthewperiut/retrocommands/util/SharedCommandSource";
    private static final String MOBS="com/matthewperiut/retrocommands/command/extra/Mobs";
    private static final String TRAILING="lb$sendTrailingEntityLine";
    private static final String NATIVE="net/minecraft/core/net/command/CommandSource";
    private static final String PLAYER="net/minecraft/core/entity/player/Player";
    private static final Set<String> OLD=Set.of("getPlayerClient()L"+PLAYER+";","getPlayerServer()L"+PLAYER+";",
            "getNameClient()Ljava/lang/String;","getNameServer()Ljava/lang/String;","sendClientFeedback(Ljava/lang/String;)V","sendServerFeedback(Ljava/lang/String;)V");
    private static final Map<String,String> BRIDGE=Map.of("sendFeedback(Ljava/lang/String;)V","sendMessage", "getName()Ljava/lang/String;","getName",
            "getPlayer()L"+PLAYER+";","getSender","isClient()Z","");
    private LegacyRetroConsoleTransform(){}
    public static boolean verified(File original){
        if(original==null||!original.isFile()||original.length()!=145824)return false;
        try{return ORIGINAL.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(original.toPath()))));}
        catch(Exception failure){return false;}
    }
    public static byte[] transform(byte[] mapped){
        ClassReader reader=new ClassReader(mapped);
        if(MOBS.equals(reader.getClassName()))return patchMobsTail(reader);
        if(!SHARED.equals(reader.getClassName()))return mapped;
        ClassNode node=new ClassNode();reader.accept(node,0);
        if(node.fields.stream().noneMatch(f->f.name.equals("actualSource")&&f.desc.equals("Ljava/lang/Object;"))||
                !node.methods.stream().map(m->m.name+m.desc).collect(java.util.stream.Collectors.toSet()).containsAll(OLD)||
                !node.methods.stream().map(m->m.name+m.desc).collect(java.util.stream.Collectors.toSet()).containsAll(BRIDGE.keySet()))
            throw new IllegalStateException("Unexpected exact RetroCommands source adapter ABI");
        node.methods.removeIf(m->OLD.contains(m.name+m.desc)&&(m.access&Opcodes.ACC_PRIVATE)!=0);
        for(MethodNode m:node.methods){String nativeName=BRIDGE.get(m.name+m.desc);if(nativeName==null)continue;
            m.instructions.clear();m.tryCatchBlocks.clear();m.localVariables=null;
            m.visibleLocalVariableAnnotations=null;m.invisibleLocalVariableAnnotations=null;
            if(m.name.equals("isClient")){
                m.instructions.add(new InsnNode(Opcodes.ICONST_0));m.instructions.add(new InsnNode(Opcodes.IRETURN));continue;
            }
            m.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));
            m.instructions.add(new FieldInsnNode(Opcodes.GETFIELD,SHARED,"actualSource","Ljava/lang/Object;"));
            m.instructions.add(new TypeInsnNode(Opcodes.CHECKCAST,NATIVE));
            if(m.name.equals("sendFeedback"))m.instructions.add(new VarInsnNode(Opcodes.ALOAD,1));
            m.instructions.add(new MethodInsnNode(Opcodes.INVOKEINTERFACE,NATIVE,nativeName,m.desc,true));
            m.instructions.add(new InsnNode(m.name.equals("sendFeedback")?Opcodes.RETURN:Opcodes.ARETURN));
        }



        MethodNode trailing=new MethodNode(Opcodes.ACC_PUBLIC|Opcodes.ACC_SYNTHETIC,TRAILING,"(Ljava/lang/String;)V",null,null);
        LabelNode done=new LabelNode();
        trailing.instructions.add(new VarInsnNode(Opcodes.ALOAD,1));
        trailing.instructions.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL,"java/lang/String","length","()I",false));
        trailing.instructions.add(new InsnNode(Opcodes.ICONST_2));
        trailing.instructions.add(new JumpInsnNode(Opcodes.IF_ICMPLE,done));
        trailing.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));trailing.instructions.add(new VarInsnNode(Opcodes.ALOAD,1));
        trailing.instructions.add(new InsnNode(Opcodes.ICONST_0));trailing.instructions.add(new VarInsnNode(Opcodes.ALOAD,1));
        trailing.instructions.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL,"java/lang/String","length","()I",false));
        trailing.instructions.add(new InsnNode(Opcodes.ICONST_2));trailing.instructions.add(new InsnNode(Opcodes.ISUB));
        trailing.instructions.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL,"java/lang/String","substring","(II)Ljava/lang/String;",false));
        trailing.instructions.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL,SHARED,"sendFeedback","(Ljava/lang/String;)V",false));
        trailing.instructions.add(done);trailing.instructions.add(new FrameNode(Opcodes.F_SAME,0,null,0,null));trailing.instructions.add(new InsnNode(Opcodes.RETURN));
        node.methods.add(trailing);
        ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);node.accept(writer);return writer.toByteArray();
    }
    private static byte[] patchMobsTail(ClassReader reader){
        ClassNode node=new ClassNode();reader.accept(node,0);int patched=0;
        for(MethodNode m:node.methods)if(m.name.equals("command")&&m.desc.equals("(L"+SHARED+";[Ljava/lang/String;)V")){
            for(AbstractInsnNode insn:m.instructions.toArray()){
                if(!(insn instanceof MethodInsnNode sub)||!sub.owner.equals("java/lang/String")||!sub.name.equals("substring")||!sub.desc.equals("(II)Ljava/lang/String;"))continue;
                AbstractInsnNode next=opcode(sub.getNext(),true),minus=opcode(sub.getPrevious(),false),two=opcode(minus==null?null:minus.getPrevious(),false),len=opcode(two==null?null:two.getPrevious(),false),arg=opcode(len==null?null:len.getPrevious(),false),zero=opcode(arg==null?null:arg.getPrevious(),false);
                if(!(next instanceof MethodInsnNode feedback)||!feedback.owner.equals(SHARED)||!feedback.name.equals("sendFeedback")||!feedback.desc.equals("(Ljava/lang/String;)V")||
                        minus==null||minus.getOpcode()!=Opcodes.ISUB||two==null||two.getOpcode()!=Opcodes.ICONST_2||
                        !(len instanceof MethodInsnNode length)||!length.owner.equals("java/lang/String")||!length.name.equals("length")||!length.desc.equals("()I")||
                        !(arg instanceof VarInsnNode loaded)||loaded.getOpcode()!=Opcodes.ALOAD||loaded.var!=4||zero==null||zero.getOpcode()!=Opcodes.ICONST_0)
                    throw new IllegalStateException("Unexpected exact RetroCommands Mobs tail");

                for(AbstractInsnNode remove:new AbstractInsnNode[]{minus,two,len,arg,zero,sub})m.instructions.remove(remove);
                feedback.name=TRAILING;patched++;
            }
        }
        if(patched!=1)throw new IllegalStateException("Missing exact RetroCommands Mobs trailing output");
        ClassWriter writer=new ClassWriter(ClassWriter.COMPUTE_MAXS);node.accept(writer);return writer.toByteArray();
    }
    private static AbstractInsnNode opcode(AbstractInsnNode node,boolean forward){
        while(node!=null&&node.getOpcode()<0)node=forward?node.getNext():node.getPrevious();return node;
    }
}
