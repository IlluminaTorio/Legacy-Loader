package com.legacybridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.security.MessageDigest;
import java.util.HexFormat;

                                                                             
public final class LegacyReiMinimapCompat {
 private static final String CLIENT="com/legacybridge/client/LegacyReiMinimapClient";
 public static byte[] remapOriginal(byte[] b){
  ClassReader r=new ClassReader(b);if(!r.getClassName().equals("reifnsk/minimap/ReiMinimap"))return b;
  try{
   String hash=HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b));if(!hash.equals("4861564fe1e93b0e25882a4d74e8eda50b01295593bdb6b5023cb8c8171eebdf")&&!hash.equals("ec8152bd55e416373b87da1a2a0e8772611a5aaf7f434e8c46590943e6de9fd3"))return b;
   ClassNode n=new ClassNode();r.accept(n,0);int count=0,fields=0;
   for(MethodNode m:n.methods){
    if(m.name.equals("onTickInGame"))for(AbstractInsnNode i:m.instructions.toArray())if(i instanceof TypeInsnNode t&&t.getOpcode()==Opcodes.INSTANCEOF&&t.desc.equals("tk")){
     m.instructions.set(i,new MethodInsnNode(Opcodes.INVOKESTATIC,CLIENT,"multiplayer","(Ljava/lang/Object;)Z",false));count++;
    }
    if(m.name.equals("getField")&&m.desc.equals("(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/Object;")){
     LabelNode fallback=new LabelNode();InsnList ins=new InsnList();ins.add(new VarInsnNode(Opcodes.ALOAD,0));ins.add(new VarInsnNode(Opcodes.ALOAD,1));ins.add(new MethodInsnNode(Opcodes.INVOKESTATIC,CLIENT,"field","(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/Object;",false));ins.add(new InsnNode(Opcodes.DUP));ins.add(new JumpInsnNode(Opcodes.IFNULL,fallback));ins.add(new InsnNode(Opcodes.ARETURN));ins.add(fallback);ins.add(new FrameNode(Opcodes.F_SAME1,0,null,1,new Object[]{"java/lang/Object"}));ins.add(new InsnNode(Opcodes.POP));m.instructions.insert(ins);fields++;
    }
   }
   if(count!=1||fields!=1){Logger.warn("[Rei] unexpected exact source patch sites "+count+"/"+fields);return b;}
   MethodNode marker=new MethodNode(Opcodes.ACC_PUBLIC|Opcodes.ACC_STATIC,"lb$nativeReiHud","()Z",null,null);marker.instructions.add(new InsnNode(Opcodes.ICONST_1));marker.instructions.add(new InsnNode(Opcodes.IRETURN));marker.maxStack=1;n.methods.add(marker);
   ClassWriter w=new ClassWriter(ClassWriter.COMPUTE_MAXS);
   n.accept(w);Logger.info("[Rei] native world identity and dimension lookup restored");return w.toByteArray();
  }catch(Exception e){Logger.warn("[Rei] exact patch rejected "+e);return b;}
 }
}
