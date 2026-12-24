package com.legacybridge;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.util.HexFormat;
import java.security.MessageDigest;
                                                                            
                                                                                  
public final class LegacyAetherPaxelCompat{
 public static byte[] remapOriginal(byte[] b){
  ClassReader r=new ClassReader(b);if(!r.getClassName().equals("mod_PaxelAetherCompt"))return b;
  try{
   if(!HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b)).equals("a002a2720760acf929ac67a553ea6040e468d62fe4d85d8990e5eb177c45c9d4"))return b;
   ClassNode n=new ClassNode();r.accept(n,0);int count=0;
   for(MethodNode m:n.methods)if(m.name.equals("AddRenderer")&&m.desc.equals("(Ljava/util/Map;)V")){m.name="lb$registerPaxels";count++;}
   if(count!=1)return b;
   MethodNode m=new MethodNode(Opcodes.ACC_PUBLIC,"ModsLoaded","()V",null,null);InsnList l=m.instructions;
   l.add(new VarInsnNode(Opcodes.ALOAD,0));l.add(new TypeInsnNode(Opcodes.NEW,"java/util/HashMap"));l.add(new InsnNode(Opcodes.DUP));l.add(new MethodInsnNode(Opcodes.INVOKESPECIAL,"java/util/HashMap","<init>","()V",false));l.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL,n.name,"lb$registerPaxels","(Ljava/util/Map;)V",false));l.add(new InsnNode(Opcodes.RETURN));m.maxLocals=1;m.maxStack=3;n.methods.add(m);
   ClassWriter w=new ClassWriter(0);n.accept(w);Logger.info("[Aether Paxels] original nine item/recipe registrations moved before native registry freeze");return w.toByteArray();
  }catch(Exception e){Logger.warn("[Aether Paxels] source patch "+e);return b;}
 }
}
