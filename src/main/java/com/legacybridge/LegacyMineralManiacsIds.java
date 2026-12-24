package com.legacybridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.util.ArrayList;
import java.security.MessageDigest;
import java.util.HexFormat;

                                                                              
                                                                                 
public final class LegacyMineralManiacsIds {
 private LegacyMineralManiacsIds(){}
 public static byte[] remapOriginal(byte[] b){
  ClassReader r=new ClassReader(b);if(!r.getClassName().equals("mod_MineralManiacs"))return b;
  try{
   if(!HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b)).equals("d6a2ae5c217af55ccf2c62cb7ee5ab455798d432d0f7f4b649654dcc37f26442"))return b;
   ClassNode n=new ClassNode();r.accept(n,0);ArrayList<IntInsnNode> sites=new ArrayList<>();
   for(MethodNode m:n.methods)if(m.name.equals("<clinit>"))for(AbstractInsnNode i:m.instructions.toArray())if(i instanceof IntInsnNode v&&(v.operand>=104&&v.operand<=118||v.operand>=200&&v.operand<=207)){
     AbstractInsnNode d=i.getPrevious();while(d!=null&&d.getOpcode()<0)d=d.getPrevious();
     if(d==null||d.getOpcode()!=Opcodes.DUP)continue;
     AbstractInsnNode a=d.getPrevious();while(a!=null&&a.getOpcode()<0)a=a.getPrevious();
     if(a instanceof TypeInsnNode t&&t.getOpcode()==Opcodes.NEW&&java.util.Set.of("gm","wa").contains(t.desc))sites.add(v);
   }
   if(sites.size()!=23){Logger.warn("[MineralManiacs] unexpected constructor count "+sites.size());return b;}
   for(MethodNode m:n.methods)if(m.name.equals("<clinit>"))for(IntInsnNode v:sites)m.instructions.set(v,new IntInsnNode(Opcodes.SIPUSH,v.operand+256));
   ClassWriter w=new ClassWriter(0);n.accept(w);
   Logger.info("[MineralManiacs] restored all 23 original shifted item IDs");return w.toByteArray();
  }catch(Exception e){Logger.warn("[MineralManiacs] exact ID patch rejected "+e);return b;}
 }
}
