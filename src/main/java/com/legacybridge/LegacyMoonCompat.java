package com.legacybridge;
import org.objectweb.asm.*;import org.objectweb.asm.tree.*;import java.util.*;import java.security.MessageDigest;
public final class LegacyMoonCompat{
 public static byte[] remapOriginal(byte[] b){try{
  var r=new ClassReader(b);String n=r.getClassName();if(!n.equals("BlockMoonPortal")&&!n.equals("mod_MoonDimension"))return b;
  if(!HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b)).equals(n.equals("BlockMoonPortal")?"1cb601415e084b902e2e0c46d2380eb0cf51e4e7a90aabbaf423a5c813828c54":"5e0a65281bfdd2e1dc7d20023f8493fe125bfde3c8678be2eb7c8bf39c2e255a"))return b;
  var c=new ClassNode();r.accept(c,0);int count=0;for(var m:c.methods)if(n.equals("BlockMoonPortal")&&m.name.equals("a")&&m.desc.equals("(Lfd;IIILsn;)V")||n.equals("mod_MoonDimension")&&m.name.equals("OnTickInGame")&&m.desc.equals("(Lnet/minecraft/client/Minecraft;)Z")){
   m.instructions.clear();m.tryCatchBlocks.clear();if(m.localVariables!=null)m.localVariables.clear();if(n.equals("mod_MoonDimension")){m.instructions.add(new InsnNode(Opcodes.ICONST_1));m.instructions.add(new InsnNode(Opcodes.IRETURN));}else m.instructions.add(new InsnNode(Opcodes.RETURN));count++;
  }
  if(count!=1){Logger.warn("[Moon] original portal collision not found");return b;}
  var w=new ClassWriter(0);c.accept(w);return w.toByteArray();
 }catch(Exception e){Logger.warn("[Moon] source portal patch failed "+e);return b;}}
}
