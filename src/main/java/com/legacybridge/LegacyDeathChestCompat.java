package com.legacybridge;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.util.HexFormat;
import java.security.MessageDigest;
                                                                         
                                                                            
public final class LegacyDeathChestCompat{
 public static byte[] remapOriginal(byte[] b){
  ClassReader r=new ClassReader(b);if(!r.getClassName().equals("mod_DeathChestRewrite$1"))return b;
  try{
   if(!HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b)).equals("24bee0c1f8e9443da9ef1f4c2b890f27abedb4107dbbd132446535c376888379"))return b;
   ClassNode n=new ClassNode();r.accept(n,0);int count=0;
   for(MethodNode m:n.methods)if(m.name.equals("dropAllItems"))for(AbstractInsnNode i:m.instructions.toArray())if(i instanceof FieldInsnNode f&&f.getOpcode()==Opcodes.GETFIELD&&f.owner.equals("gs")&&f.name.equals("aN")&&f.desc.equals("D")){
    InsnList l=new InsnList();l.add(new LdcInsnNode(1.62d));l.add(new InsnNode(Opcodes.DADD));m.instructions.insert(i,l);count++;
   }
   if(count!=1)return b;ClassWriter w=new ClassWriter(ClassWriter.COMPUTE_MAXS);n.accept(w);return w.toByteArray();
  }catch(Exception e){Logger.warn("[DeathChest] source patch "+e);return b;}
 }
}
