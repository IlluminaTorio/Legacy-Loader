package com.legacybridge;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.security.MessageDigest;
import java.util.HexFormat;
public final class LegacyRadioCompat{
 public static byte[] remapOriginal(byte[] b){
  ClassReader r=new ClassReader(b);if(!r.getClassName().equals("radioBlock/BlockRadio"))return b;
  try{
   if(!HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b)).equals("341495f54038603d400fe7832a78fdbbcd4a53a341a814c000f5c34f50f0fabf"))return b;
   ClassNode n=new ClassNode();r.accept(n,0);int count=0;
   String helper="com/legacybridge/client/LegacyRadioAudio";
   for(MethodNode m:n.methods){
    InsnList l=new InsnList();
    if(m.name.equals("loadSongs")&&m.desc.equals("()V")){
     l.add(new VarInsnNode(Opcodes.ALOAD,0));l.add(new FieldInsnNode(Opcodes.GETFIELD,n.name,"songs","Ljava/util/ArrayList;"));
     l.add(new MethodInsnNode(Opcodes.INVOKESTATIC,helper,"tracks","()Ljava/util/List;",false));l.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL,"java/util/ArrayList","addAll","(Ljava/util/Collection;)Z",false));l.add(new InsnNode(Opcodes.POP));
    }else if(m.name.equals("setVolume")&&m.desc.equals("(I)V")){
     l.add(new VarInsnNode(Opcodes.ILOAD,1));l.add(new MethodInsnNode(Opcodes.INVOKESTATIC,helper,"volume","(I)V",false));
    }else if(m.name.equals("playMusic")&&m.desc.equals("(Ljava/lang/String;III)V")){
     for(int i=1;i<=4;i++)l.add(new VarInsnNode(i==1?Opcodes.ALOAD:Opcodes.ILOAD,i));
     l.add(new MethodInsnNode(Opcodes.INVOKESTATIC,helper,"play","(Ljava/lang/String;III)V",false));
     l.add(new VarInsnNode(Opcodes.ALOAD,0));l.add(new VarInsnNode(Opcodes.ALOAD,0));l.add(new FieldInsnNode(Opcodes.GETFIELD,n.name,"game","Lnet/minecraft/client/Minecraft;"));l.add(new FieldInsnNode(Opcodes.GETFIELD,"net/minecraft/client/Minecraft","f","Lfd;"));
     for(int i=2;i<=4;i++)l.add(new VarInsnNode(Opcodes.ILOAD,i));
     l.add(new MethodInsnNode(Opcodes.INVOKESPECIAL,n.name,"updateVolume","(Lfd;III)V",false));
    }else continue;
    l.add(new InsnNode(Opcodes.RETURN));m.instructions=l;m.tryCatchBlocks.clear();m.localVariables=null;m.visibleLocalVariableAnnotations=null;m.invisibleLocalVariableAnnotations=null;count++;
   }
   if(count!=3)return b;
   ClassWriter w=new ClassWriter(ClassWriter.COMPUTE_MAXS);n.accept(w);Logger.info("[Radio] exact portable local playlist and native streaming source");return w.toByteArray();
  }catch(Exception e){Logger.warn("[Radio] source patch "+e);return b;}
 }
}
