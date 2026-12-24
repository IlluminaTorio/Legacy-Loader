package com.legacybridge;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.util.*;
import java.security.MessageDigest;
                                                                                
                                                                                    
                                                                                      
public final class LegacyMowerCompat{
 private static final Set<String> HASHES=Set.of("fc8842fd82d2a7f3d16b860ff5b140ccef237d218b5116bd4d8feb0c807b10a3","fbac33b81de0b90d4a08839a718695ac9f1ad26497f91d6da443199b2b9dc44e","08514f8962702d4736a074b1f468672b2fe8db60b08833971023b8383de95f0f");
 public static byte[] remapOriginal(byte[] b){
  ClassReader r=new ClassReader(b);if(!r.getClassName().startsWith("lawnMower/"))return b;
  try{
   if(!HASHES.contains(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b))))return b;
   ClassNode n=new ClassNode();r.accept(n,0);int count=0;
   for(FieldNode f:n.fields)if(f.name.equals("speed")&&f.desc.equals("D")){f.name="lb$mowerSpeed";count++;}
   for(MethodNode m:n.methods)for(AbstractInsnNode i:m.instructions.toArray()){
    if(i instanceof FieldInsnNode f&&f.owner.equals("lawnMower/core/EntityLawnMower")&&f.name.equals("speed")&&f.desc.equals("D")){f.name="lb$mowerSpeed";count++;}
    if(n.name.equals("lawnMower/core/EntityLawnMower")&&m.name.equals("a")&&m.desc.equals("(Lgs;)Z")&&i instanceof FieldInsnNode f&&f.getOpcode()==Opcodes.PUTFIELD&&f.owner.equals("iz")&&f.name.equals("a")&&f.desc.equals("I")){
     m.instructions.set(i,new MethodInsnNode(Opcodes.INVOKEVIRTUAL,"iz","lb$setLiveCount","(I)V",false));count++;
    }
    if(n.name.equals("lawnMower/gui/InventoryLawnMower")&&m.name.equals("addFuel")&&i.getOpcode()==Opcodes.AASTORE){
     InsnList l=new InsnList();l.add(new VarInsnNode(Opcodes.ALOAD,0));l.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL,n.name,"y_","()V",false));m.instructions.insert(i,l);count++;
    }
   }
   if(count==0)return b;
   ClassWriter w=new ClassWriter(ClassWriter.COMPUTE_MAXS);n.accept(w);Logger.info("[Mower] original own speed and first cargo fuel synchronization: "+n.name+" "+count);return w.toByteArray();
  }catch(Exception e){Logger.warn("[Mower] source patch "+e);return b;}
 }
}
