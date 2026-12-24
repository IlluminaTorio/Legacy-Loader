package com.legacybridge;
import java.security.MessageDigest;import java.util.HexFormat;import org.objectweb.asm.*;import org.objectweb.asm.tree.*;
                                                                          
                                                                     
public final class LegacyGarageCompat {
 private LegacyGarageCompat(){}
 public static byte[] remapOriginal(byte[] b){var r=new ClassReader(b);if(!r.getClassName().equals("BlockGarage"))return b;
  try{if(!"ef8c013a7346509445826678052041e20234c7f2acd75175fef38e30b3e202dc".equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b))))return b;
   ClassNode c=new ClassNode();r.accept(c,0);int edits=0;for(MethodNode m:c.methods)if(m.name.equals("a")&&m.desc.equals("(Lfd;IIILls;)V")){var a=m.instructions.toArray();if(a.length!=66||!(a[41] instanceof JumpInsnNode exit)||exit.getOpcode()!=Opcodes.IFNE||!(a[59] instanceof IincInsnNode dec)||dec.var!=7||dec.incr!=-1||a[64].getOpcode()!=Opcodes.RETURN)throw new IllegalStateException("source placement shape");InsnList guard=new InsnList();guard.add(new VarInsnNode(Opcodes.ILOAD,7));guard.add(new JumpInsnNode(Opcodes.IFLE,exit.label));m.instructions.insertBefore(a[34],guard);edits++;}
   if(edits!=1)throw new IllegalStateException("original placement loop not found");ClassWriter w=new ClassWriter(r,ClassWriter.COMPUTE_MAXS);c.accept(w);return w.toByteArray();
  }catch(Exception e){Logger.warn("[Garage] patch rejected: "+e);return b;}}
}
