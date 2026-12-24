package com.legacybridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.security.MessageDigest;
import java.util.HexFormat;

                                                                            
                                                                                    
public final class LegacyToggleSneakCompat {
 private LegacyToggleSneakCompat(){}
 public static boolean tick(net.minecraft.client.Minecraft m,boolean toggled){
  if(m.thePlayer!=null&&m.thePlayer.input!=null){
   boolean physical=m.currentScreen==null&&net.minecraft.client.option.GameSettings.KEY_SNEAK.isPressed();
   m.thePlayer.input.sneak=physical^toggled;
  }
  return true;
 }
 public static byte[] remapOriginal(byte[] b){
  ClassReader r=new ClassReader(b);if(!r.getClassName().equals("mod_ToggleSneak"))return b;
  try{
   if(!HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b)).equals("eb9d54f3b7260356108ab1de90128003d067a0b20ee42074b3c3c024d434638b"))return b;
   ClassNode n=new ClassNode();r.accept(n,0);int count=0;
   for(MethodNode m:n.methods)if(m.name.equals("OnTickInGame")&&m.desc.equals("(Lnet/minecraft/client/Minecraft;)Z")){
    m.instructions.clear();m.tryCatchBlocks.clear();if(m.localVariables!=null)m.localVariables.clear();m.instructions.add(new VarInsnNode(Opcodes.ALOAD,1));m.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));m.instructions.add(new FieldInsnNode(Opcodes.GETFIELD,"mod_ToggleSneak","SneakToggled","Z"));m.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyToggleSneakCompat","tick","(Lnet/minecraft/client/Minecraft;Z)Z",false));m.instructions.add(new InsnNode(Opcodes.IRETURN));count++;
   }
   if(count!=1)return b;ClassWriter w=new ClassWriter(ClassWriter.COMPUTE_MAXS);n.accept(w);return w.toByteArray();
  }catch(Exception e){Logger.warn("[ToggleSneak] exact source patch rejected "+e);return b;}
 }
}
