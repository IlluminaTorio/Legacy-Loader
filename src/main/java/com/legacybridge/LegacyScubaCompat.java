package com.legacybridge;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.security.MessageDigest;
import java.util.HexFormat;
                                                                             
                                                                            
                                                     
public final class LegacyScubaCompat{
 public static byte[] remapOriginal(byte[] b){
  ClassReader r=new ClassReader(b);if(!r.getClassName().equals("mod_Az_Scuba"))return b;
  try{
   if(!HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b)).equals("f476c75e4beedbc6cdd0746962d00aade5ffa566d5113ef5e3bdad975962e495"))return b;
   ClassNode n=new ClassNode();r.accept(n,0);int count=0;
   for(MethodNode m:n.methods)if(m.name.equals("DrawGameOverlay")&&m.desc.equals("(Lnet/minecraft/client/Minecraft;)V")){
    m.instructions.clear();m.tryCatchBlocks.clear();if(m.localVariables!=null)m.localVariables.clear();
    m.instructions.add(new InsnNode(Opcodes.RETURN));count++;
   }
   if(count!=1)return b;
   MethodNode marker=new MethodNode(Opcodes.ACC_PUBLIC|Opcodes.ACC_STATIC,"lb$nativeScubaHud","()Z",null,null);marker.instructions.add(new InsnNode(Opcodes.ICONST_1));marker.instructions.add(new InsnNode(Opcodes.IRETURN));marker.maxStack=1;n.methods.add(marker);
   ClassWriter w=new ClassWriter(ClassWriter.COMPUTE_MAXS);n.accept(w);
   Logger.info("[Scuba] native overlay owns original mask texture, native HUD retained");return w.toByteArray();
  }catch(Exception e){Logger.warn("[Scuba] exact source patch rejected "+e);return b;}
 }
}
