package com.legacybridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.security.MessageDigest;
import java.util.HexFormat;
import net.minecraft.core.item.Item;

                                                                        
                                                                       
                                                                              
public final class LegacySunDialerCompat {
 private static Item applied;
 public static void ensureClock(){
  Object o=VanillaItems.byLegacyId(347);if(!(o instanceof Item it)||it==applied)return;
  try{var f=Item.class.getDeclaredField("maxDamage");f.setAccessible(true);f.setInt(it,336);it.setMaxStackSize(1);applied=it;Logger.info("[SunDialer] original native clock durability336 and stack limit1");}catch(Exception e){Logger.warn("[SunDialer] actual stock clock config "+e);}
 }
 public static byte[] remapOriginal(byte[] b){
  ClassReader r=new ClassReader(b);if(!r.getClassName().equals("mod_SunDialer"))return b;
  try{
   if(!HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b)).equals("92bec3c6338568faf8c18891a8fdb22c816cf008bb174733d0b13d2823a4ff89"))return b;
   ClassNode n=new ClassNode();r.accept(n,0);int count=0;
   for(MethodNode m:n.methods)if(m.name.equals("OnTickInGame")&&m.desc.equals("(Lnet/minecraft/client/Minecraft;)Z")){m.instructions.insert(new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacySunDialerCompat","ensureClock","()V",false));count++;}
   if(count!=1){Logger.warn("[SunDialer] unexpected source tick sites "+count);return b;}
   ClassWriter w=new ClassWriter(ClassWriter.COMPUTE_MAXS);n.accept(w);return w.toByteArray();
  }catch(Exception e){Logger.warn("[SunDialer] source patch rejected "+e);return b;}
 }
}
