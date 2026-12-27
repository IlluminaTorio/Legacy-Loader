package com.legacybridge;

import java.security.MessageDigest;
import java.util.HexFormat;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;





public final class LegacyBuildCraftApiProxyCompat {
 private static final String PROXY="buildcraft/api/APIProxy";
 private static final String BRIDGE="com/legacybridge/bridge/LegacyBuildCraftCompat";
 public static byte[] remapOriginal(byte[] b){
  ClassReader r=new ClassReader(b);if(!PROXY.equals(r.getClassName()))return b;
  try{
   if(!"bcd8d6ad12d9c717485813bb9a231036563ded29bed97d805973c7eeb9cab5d3".equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b))))return b;
   var n=new ClassNode();r.accept(n,0);int count=0;
   for(var m:n.methods){
    String operation=null;int args=0,ret=Opcodes.RETURN;
    if(m.name.equals("isClient")&&m.desc.equals("(Lfd;)Z")){operation="worldIsRemote";args=1;ret=Opcodes.IRETURN;}
    else if(m.name.equals("getEntity")&&m.desc.equals("(Lfd;I)Lsn;")){operation="getProxyEntity";args=2;ret=Opcodes.ARETURN;}
    else if(m.name.equals("storeEntity")&&m.desc.equals("(Lfd;Lsn;)V")){operation="storeProxyEntity";args=2;}
    else if(m.name.equals("removeEntity")&&m.desc.equals("(Lsn;)V")){operation="removeProxyEntity";args=1;}
    if(operation==null)continue;if((m.access&Opcodes.ACC_STATIC)==0||!m.tryCatchBlocks.isEmpty())return b;
    int checks=0,casts=0;
    for(var i:m.instructions)if(i instanceof TypeInsnNode t&&t.desc.equals("mm")){
     if(t.getOpcode()==Opcodes.INSTANCEOF)checks++;else if(t.getOpcode()==Opcodes.CHECKCAST)casts++;
    }
    if(checks!=1||casts!=(operation.equals("worldIsRemote")?0:1))return b;
    m.instructions.clear();m.localVariables=null;
    m.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));if(args==2)m.instructions.add(new VarInsnNode(ret==Opcodes.ARETURN?Opcodes.ILOAD:Opcodes.ALOAD,1));
    m.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,BRIDGE,operation,m.desc,false));m.instructions.add(new InsnNode(ret));m.maxStack=args;m.maxLocals=args;count++;
   }
   if(count!=4)return b;var cw=new ClassWriter(0);n.accept(cw);
   Logger.info("[BuildCraft] exact APIProxy restores native world-side/entity-table adapters without client linkage");return cw.toByteArray();
  }catch(Exception e){Logger.warn("[BuildCraft] exact APIProxy adaptation refused: "+e);return b;}
 }
}
