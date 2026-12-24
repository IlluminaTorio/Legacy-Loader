package com.legacybridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.util.ArrayList;
import java.util.Set;
import java.util.HexFormat;
import java.security.MessageDigest;

                                                                      
                                                                          
public final class LegacyMinerHelmetCompat {
 private LegacyMinerHelmetCompat(){}
 public static byte[] remapOriginal(byte[] b){
  ClassReader r=new ClassReader(b);if(!Set.of("mod_MinerHelmet_Dynamic","mod_MinerHelmet").contains(r.getClassName()))return b;
  try{
   String hash=HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b));
   if(!Set.of("45e282fac85701e24cd571f74a942a36d2354db5d732f481a5b79e8fbe4ec241","456adb70a3e8b86cf93e4b2cd4a47b0911c3c17396ac45facd049f0b9e6ace87").contains(hash))return b;
   ClassNode n=new ClassNode();r.accept(n,0);ArrayList<IntInsnNode> sites=new ArrayList<>();MethodNode overlay=null;
   for(MethodNode m:n.methods){
    if(m.name.equals("overlay")&&m.desc.equals("(Lnet/minecraft/client/Minecraft;Ljava/lang/String;)V"))overlay=m;
    if(!m.name.equals("<clinit>"))continue;
    for(AbstractInsnNode i:m.instructions.toArray())if(i instanceof IntInsnNode v&&(v.operand>=1500&&v.operand<=1506||v.operand==1999||v.operand==6744)){
       AbstractInsnNode d=i.getPrevious();while(d!=null&&d.getOpcode()<0)d=d.getPrevious();
       if(d==null||d.getOpcode()!=Opcodes.DUP)continue;
       AbstractInsnNode a=d.getPrevious();while(a!=null&&a.getOpcode()<0)a=a.getPrevious();
       if(a instanceof TypeInsnNode t&&t.getOpcode()==Opcodes.NEW&&Set.of("gm","wa").contains(t.desc))sites.add(v);
    }
   }
   if(sites.size()!=9||overlay==null){Logger.warn("[MinerHelmet] unexpected exact source layout "+sites.size());return b;}
   for(IntInsnNode v:sites)v.operand+=256;
   overlay.instructions.clear();overlay.instructions.add(new InsnNode(Opcodes.RETURN));overlay.tryCatchBlocks.clear();overlay.localVariables=null;overlay.maxStack=0;
   MethodNode marker=new MethodNode(Opcodes.ACC_PUBLIC|Opcodes.ACC_STATIC,"lb$nativeMinerHud","()Z",null,null);marker.instructions.add(new InsnNode(Opcodes.ICONST_1));marker.instructions.add(new InsnNode(Opcodes.IRETURN));marker.maxStack=1;n.methods.add(marker);
   ClassWriter w=new ClassWriter(0);n.accept(w);
   Logger.info("[MinerHelmet] exact nine shifted IDs and original native HUD handoff");return w.toByteArray();
  }catch(Exception e){Logger.warn("[MinerHelmet] source patch rejected: "+e);return b;}
 }
}
