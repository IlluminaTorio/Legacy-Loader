package com.legacybridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.security.MessageDigest;
import java.util.HexFormat;

                                                                             
                                                                  
public final class LegacySkinFixCompat {
 public static byte[] remapOriginal(byte[] b){
  ClassReader r=new ClassReader(b);if(!r.getClassName().equals("mod_SkinFix"))return b;
  try{
   if(!HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b)).equals("33f2e5a2a97c616d62996994908ae2751b13afe667dc728f9faa95340c4d68d7"))return b;
   ClassNode n=new ClassNode();r.accept(n,0);int count=0;
   for(MethodNode m:n.methods){
    if(m.name.equals("<init>")&&m.desc.equals("()V")){
     m.instructions.clear();m.tryCatchBlocks.clear();if(m.localVariables!=null)m.localVariables.clear();
     m.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));m.instructions.add(new MethodInsnNode(Opcodes.INVOKESPECIAL,"BaseMod","<init>","()V",false));
     m.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));m.instructions.add(new InsnNode(Opcodes.ICONST_1));m.instructions.add(new InsnNode(Opcodes.ICONST_0));
     m.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"ModLoader","SetInGameHook","(LBaseMod;ZZ)V",false));m.instructions.add(new InsnNode(Opcodes.RETURN));count++;
    }
    if(m.name.equals("OnTickInGame")&&m.desc.equals("(Lnet/minecraft/client/Minecraft;)Z")){
     m.instructions.clear();m.tryCatchBlocks.clear();if(m.localVariables!=null)m.localVariables.clear();
     m.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));m.instructions.add(new VarInsnNode(Opcodes.ALOAD,1));m.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/client/LegacySkinFixClient","tick","(Ljava/lang/Object;Lnet/minecraft/client/Minecraft;)Z",false));m.instructions.add(new InsnNode(Opcodes.IRETURN));count++;
    }
    if(m.name.equals("updateSkinAndCape")&&m.desc.equals("(Lgs;)V")){
     m.instructions.clear();m.tryCatchBlocks.clear();if(m.localVariables!=null)m.localVariables.clear();
     m.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));m.instructions.add(new VarInsnNode(Opcodes.ALOAD,1));m.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/client/LegacySkinFixClient","update","(Ljava/lang/Object;Lnet/minecraft/core/entity/player/Player;)V",false));m.instructions.add(new InsnNode(Opcodes.RETURN));count++;
    }
   }
   if(count!=3){Logger.warn("[SkinFix] exact source sites "+count);return b;}
   ClassWriter w=new ClassWriter(ClassWriter.COMPUTE_MAXS);n.accept(w);
   Logger.info("[SkinFix] native client skin/cape URL mapping; historical default preserves native skin");return w.toByteArray();
  }catch(Exception e){Logger.warn("[SkinFix] exact source patch rejected "+e);return b;}
 }
}
