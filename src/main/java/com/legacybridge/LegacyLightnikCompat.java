package com.legacybridge;
import java.security.MessageDigest;import java.util.HexFormat;import org.objectweb.asm.*;import org.objectweb.asm.tree.*;
                                                                           
                                                                                   
final class LegacyLightnikCompat {
 static byte[] remapOriginal(byte[] b){try{var r=new ClassReader(b);if(!r.getClassName().equals("GuiLightnik")||!HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b)).equals("7ac749d23a4a00325abd8c5f820549aa0309d73e77166cb429db21e0"))return b;
  var c=new ClassNode();r.accept(c,0);int count=0;for(var m:c.methods)if(m.name.equals("applySetting")&&m.desc.equals("()V"))for(var i:m.instructions.toArray())if(i.getOpcode()==Opcodes.RETURN){InsnList f=new InsnList();f.add(new VarInsnNode(Opcodes.ALOAD,0));f.add(new FieldInsnNode(Opcodes.GETFIELD,c.name,"lightSetting","F"));f.add(new VarInsnNode(Opcodes.ALOAD,0));f.add(new FieldInsnNode(Opcodes.GETFIELD,c.name,"lightOn","Z"));f.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/client/LegacyLightnikRender","publish","(FZ)V",false));m.instructions.insertBefore(i,f);m.maxStack=Math.max(m.maxStack,2);count++;}
  if(count!=1)throw new IllegalStateException("Lightnik source setting method mismatch "+count);var w=new ClassWriter(0);c.accept(w);return w.toByteArray();
 }catch(Exception e){throw new IllegalStateException("Lightnik exact source render bridge",e);}}
}
