package com.legacybridge;
import java.security.MessageDigest;import java.util.HexFormat;import org.objectweb.asm.*;import org.objectweb.asm.tree.*;
                                                                  
                                                                          
                                                                           
                                                                  
public final class LegacyNummyNomsCompat{
 public static byte[] remapOriginal(byte[] b){try{
 var r=new ClassReader(b);if(!r.getClassName().equals("mod_NummyNoms")||!HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b)).equals("ee57398b7f01509079222a3142340b2ab4cc0033f285a2db32064cca26b97752"))return b;
 var c=new ClassNode();r.accept(c,0);int off=0,stages=0;
 for(var m:c.methods)if(m.name.equals("<clinit>"))for(var i:m.instructions.toArray()){
  if(i instanceof FieldInsnNode f&&f.getOpcode()==Opcodes.PUTSTATIC&&f.owner.equals("mod_NummyNoms")&&f.name.equals("itemOff")&&i.getPrevious() instanceof IntInsnNode v&&v.operand==256){m.instructions.set(v,new InsnNode(Opcodes.ICONST_0));off++;}
  if(i instanceof TypeInsnNode t&&t.getOpcode()==Opcodes.NEW&&t.desc.equals("ItemAppleJuice")){
   AbstractInsnNode q=i.getNext();while(q!=null&&!(q instanceof IntInsnNode))q=q.getNext();if(!(q instanceof IntInsnNode v)||v.operand<545||v.operand>547)continue;
   String target="ItemAppleJuice"+(v.operand-543);t.desc=target;
   for(q=q.getNext();q!=null;q=q.getNext())if(q instanceof MethodInsnNode call&&call.getOpcode()==Opcodes.INVOKESPECIAL&&call.owner.equals("ItemAppleJuice")&&call.name.equals("<init>")){call.owner=target;stages++;for(var after=q.getNext();after!=null;after=after.getNext()){if(after instanceof FieldInsnNode put&&put.getOpcode()==Opcodes.PUTSTATIC)break;if(after instanceof MethodInsnNode use&&use.owner.equals("ItemAppleJuice"))use.owner=target;}break;}
  }
 }
 if(off!=1||stages!=3){Logger.warn("[NummyNoms] source ID/stage mismatch "+off+"/"+stages);return b;}var w=new ClassWriter(0);c.accept(w);return w.toByteArray();
 }catch(Exception e){Logger.warn("[NummyNoms] exact source patch "+e);return b;}}
}
