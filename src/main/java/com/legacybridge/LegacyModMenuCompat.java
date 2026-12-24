package com.legacybridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.util.*;
import java.security.MessageDigest;

                                                                                  
                                                                               
                                                                      
public final class LegacyModMenuCompat {
 private LegacyModMenuCompat(){}
 public static byte[] remapOriginal(byte[] b){
  ClassReader r=new ClassReader(b);if(!r.getClassName().equals("net/mine_diver/modmenu/Core"))return b;
  try{
   String sha=HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b));
   if(!Set.of("e71da5dd064495870b7ada5ed1b72add038005ab007e020a9773575a3203efbe","5a50313341556a7d9a61d875ab8813feb3a6e95a5b5bf47ddd9ab058b2ddb4e2").contains(sha))return b;
   ClassNode n=new ClassNode();r.accept(n,0);int count=0;
   for(MethodNode m:n.methods)if(m.name.equals("init")&&m.desc.equals("()V"))for(AbstractInsnNode i:m.instructions.toArray())if(i instanceof MethodInsnNode c&&c.owner.equals("overrideapi/OverrideAPI")&&c.name.equals("registerButtonHandler")){
    AbstractInsnNode ctor=previous(i),dup=previous(ctor),create=previous(dup);
    if(!(ctor instanceof MethodInsnNode q)||!q.owner.equals("net/mine_diver/modmenu/gui/GuiEventsHandler")||!q.name.equals("<init>")||dup.getOpcode()!=Opcodes.DUP||!(create instanceof TypeInsnNode t)||!t.desc.equals(q.owner)||t.getOpcode()!=Opcodes.NEW)return b;
    for(AbstractInsnNode a:new AbstractInsnNode[]{create,dup,ctor,i})m.instructions.remove(a);
    count++;
   }
   if(count!=1){Logger.warn("[ModMenu] unexpected registration sites "+count);return b;}
   MethodNode marker=new MethodNode(Opcodes.ACC_PUBLIC|Opcodes.ACC_STATIC,"lb$nativeModMenu","()Z",null,null);marker.instructions.add(new InsnNode(Opcodes.ICONST_1));marker.instructions.add(new InsnNode(Opcodes.IRETURN));marker.maxStack=1;n.methods.add(marker);
   ClassWriter w=new ClassWriter(0);n.accept(w);
   Logger.info("[ModMenu] preserve original list/config and route actual button to BTA Asset Packs options");return w.toByteArray();
  }catch(Exception e){Logger.warn("[ModMenu] exact patch rejected "+e);return b;}
 }
 private static AbstractInsnNode previous(AbstractInsnNode i){if(i==null)return null;i=i.getPrevious();while(i!=null&&i.getOpcode()<0)i=i.getPrevious();return i;}
}
