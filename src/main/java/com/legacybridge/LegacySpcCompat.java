package com.legacybridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.util.Map;
import java.security.MessageDigest;
import java.util.HexFormat;

                                                                           
                                                                          
                                          
public final class LegacySpcCompat {
 private static final Map<String,String> EXACT=Map.of("spc_PlayerBase","b758e17106de337be611ce0e75c8bf3c6b4f87a69bb4c50953695c957e755233","PlayerHelper","ee95bf3e1f00f842a5258d1508cbfffd937be3f2ca8e373204c052d3cbceb49c");
 public static java.io.File worldDirectory(net.minecraft.core.entity.player.Player p){
  if(p==null||p.world==null)throw new IllegalStateException("SPC has no active player world");
  return net.minecraft.src.MillenaireBlocks.saveDirectory(p.world.getLevelStorage());
 }
 public static byte[] remapOriginal(byte[] b){
  ClassReader r=new ClassReader(b);String name=r.getClassName();String sha=EXACT.get(name);if(sha==null)return b;
  try{
   if(!HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b)).equals(sha))return b;
   ClassNode n=new ClassNode();r.accept(n,0);int count=0;
   for(MethodNode m:n.methods){
    if(name.equals("spc_PlayerBase")&&m.name.equals("<init>"))for(AbstractInsnNode i:m.instructions.toArray())if(i instanceof FieldInsnNode f&&f.getOpcode()==Opcodes.GETFIELD&&f.owner.equals("dc")&&f.name.equals("b")&&f.desc.equals("Lnet/minecraft/client/Minecraft;")){
     m.instructions.insertBefore(i,new InsnNode(Opcodes.POP));m.instructions.set(i,new MethodInsnNode(Opcodes.INVOKESTATIC,"net/minecraft/client/Minecraft","getMinecraft","()Lnet/minecraft/client/Minecraft;",false));count++;
    }
    if(name.equals("PlayerHelper")&&m.name.equals("getWorldDir")&&m.desc.equals("()Ljava/io/File;")){
     m.instructions.clear();m.tryCatchBlocks.clear();if(m.localVariables!=null)m.localVariables.clear();
     m.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));m.instructions.add(new FieldInsnNode(Opcodes.GETFIELD,name,"ep","Ldc;"));
     m.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacySpcCompat","worldDirectory","(Lnet/minecraft/core/entity/player/Player;)Ljava/io/File;",false));m.instructions.add(new InsnNode(Opcodes.ARETURN));count++;
    }
   }
   if(count!=(name.equals("spc_PlayerBase")?2:1)){Logger.warn("[SPC] unexpected exact source sites "+name+" "+count);return b;}
   ClassWriter w=new ClassWriter(ClassWriter.COMPUTE_MAXS);n.accept(w);
   Logger.info("[SPC] native client/player save mapping "+name);return w.toByteArray();
  }catch(Exception e){Logger.warn("[SPC] exact source patch rejected "+e);return b;}
 }
}
