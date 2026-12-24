package com.legacybridge;
import org.objectweb.asm.*;import org.objectweb.asm.tree.*;import java.security.MessageDigest;import java.util.HexFormat;
                                                                       
                                                                               
public final class LegacyFloatingRuinsCompat {
 private LegacyFloatingRuinsCompat(){}
 public static byte[] remapOriginal(byte[] b){var r=new ClassReader(b);if(!r.getClassName().equals("mod_floatingRuins"))return b;
  try{if(!"1bc8150f7e31dd4e630b488dd4a916598afc91ac8b4c4cc51a27d829be753b43".equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b))))return b;
   ClassNode c=new ClassNode();r.accept(c,0);int edits=0;for(MethodNode m:c.methods)if(m.name.equals("getLowestGroundBlock")&&m.desc.equals("(Lfd;III)I")){
    var a=m.instructions.toArray();if(a.length!=46||!(a[4] instanceof JumpInsnNode guard)||guard.getOpcode()!=Opcodes.IFLE||!(a[35] instanceof JumpInsnNode exit)||exit.getOpcode()!=Opcodes.IF_ICMPNE||!(a[38] instanceof IincInsnNode dec)||dec.var!=3||dec.incr!=-1||a[44].getOpcode()!=Opcodes.IRETURN)throw new IllegalStateException("source loop layout changed");
    guard.label=exit.label;edits++;
   }if(edits!=1)throw new IllegalStateException("source loop not found");ClassWriter w=new ClassWriter(r,0);c.accept(w);Logger.info("[FloatingRuins] original ground scan bounded to world floor");return w.toByteArray();
  }catch(Exception e){Logger.warn("[FloatingRuins] patch rejected: "+e);return b;}}
}
