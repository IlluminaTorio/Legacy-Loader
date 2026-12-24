package com.legacybridge;
import java.security.MessageDigest;
import java.util.HexFormat;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
                                                                           
                                                                     
final class LegacyPagamosCompat {
 static byte[] remapOriginal(byte[] b){try{
  ClassReader r=new ClassReader(b);String n=r.getClassName();if(!n.equals("mod_IceMod")&&!n.equals("BlockPortalIce"))return b;
  String hash=HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b));
  if(n.equals("mod_IceMod")&&!hash.equals("bf83e70a74c9e957d0dab9cf77838828b0201d0dc38f79c301abb07fdadb32cd")||n.equals("BlockPortalIce")&&!hash.equals("669e60a8f57b22cc86566a971254a346696ecedad40f183e0689b75ebd591636"))return b;
  ClassNode c=new ClassNode();r.accept(c,0);int count=0;
  for(MethodNode m:c.methods){
   if(n.equals("mod_IceMod")&&m.name.equals("getCurrentDimension")&&m.desc.equals("()I"))for(AbstractInsnNode i:m.instructions.toArray())if(i.getOpcode()==Opcodes.IRETURN){m.instructions.insertBefore(i,new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyPagamosDimension","logicalDimension","(I)I",false));count++;}
   if(n.equals("BlockPortalIce")&&m.name.equals("a")&&m.desc.equals("(Lfd;IIILsn;)V")){
                                                                          
                                                                         
    m.instructions.clear();m.tryCatchBlocks.clear();if(m.localVariables!=null)m.localVariables.clear();m.instructions.add(new InsnNode(Opcodes.RETURN));count++;
   }
  }
  if(count!=1)throw new IllegalStateException("Pagamos source method mismatch "+n+": "+count);
  ClassWriter w=new ClassWriter(0);c.accept(w);return w.toByteArray();
 }catch(Exception e){throw new IllegalStateException("Pagamos exact source bridge",e);}}
}
