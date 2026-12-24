package com.legacybridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.security.MessageDigest;
import java.util.HexFormat;

                                                                           
                                                                            
                                                       
public final class LegacyRunescapeTreesCompat {
 public static byte[] remapOriginal(byte[] b){
  ClassReader r=new ClassReader(b);if(!r.getClassName().equals("mod_RunescapeTrees"))return b;
  try{
   if(!HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b)).equals("737208622fdd1018fd7306f06db0b177373f13f61eebeb0a9f416709abfda282"))return b;
   ClassNode n=new ClassNode();r.accept(n,0);int fields=0,ctor=0;
   for(MethodNode m:n.methods)for(AbstractInsnNode i:m.instructions.toArray()){
    if(i instanceof FieldInsnNode f&&f.owner.equals("gm")&&f.name.equals("Oakbow")&&f.desc.equals("Lgm;")){f.owner=n.name;fields++;}
    if(m.name.equals("<clinit>")&&i instanceof IntInsnNode id&&id.operand==906){
     AbstractInsnNode d=i.getPrevious();while(d!=null&&d.getOpcode()<0)d=d.getPrevious();
     AbstractInsnNode a=d==null?null:d.getPrevious();while(a!=null&&a.getOpcode()<0)a=a.getPrevious();
     AbstractInsnNode next=i.getNext();while(next!=null&&next.getOpcode()<0)next=next.getNext();
     if(d!=null&&d.getOpcode()==Opcodes.DUP&&a instanceof TypeInsnNode t&&t.getOpcode()==Opcodes.NEW&&t.desc.equals("gm")&&next instanceof MethodInsnNode c&&c.owner.equals("gm")&&c.name.equals("<init>")&&c.desc.equals("(I)V")){t.desc="ItemOakbow";c.owner="ItemOakbow";ctor++;}
    }
   }
   if(fields!=3||ctor!=1){Logger.warn("[RuneScapeTrees] unexpected source sites "+fields+"/"+ctor);return b;}
   ClassWriter w=new ClassWriter(ClassWriter.COMPUTE_MAXS);n.accept(w);
   Logger.info("[RuneScapeTrees] real original Oakbow and 3 references restored");return w.toByteArray();
  }catch(Exception e){Logger.warn("[RuneScapeTrees] exact patch rejected "+e);return b;}
 }
}
