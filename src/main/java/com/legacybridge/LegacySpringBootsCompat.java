package com.legacybridge;

import net.minecraft.core.entity.player.Player;
import net.minecraft.core.enums.HumanArmorShape;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.security.MessageDigest;
import java.util.HexFormat;

                                                                              
                                                                           
public final class LegacySpringBootsCompat {
 private static final String HASH="85cb726e59d2320860b3ea8a2eae61471926317bf7bd7f016825f20413cbb900";
 private static boolean scanned,active;
 public static byte[] remapOriginal(byte[] b){
  ClassReader r=new ClassReader(b);if(!r.getClassName().equals("mod_SpringBoots"))return b;
  try{
   if(!HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b)).equals(HASH))return b;
   ClassNode n=new ClassNode();r.accept(n,0);int count=0;
   for(MethodNode m:n.methods)if(m.name.equals("OnTickInGame")&&m.desc.equals("(Lnet/minecraft/client/Minecraft;)Z")){
    m.instructions.clear();m.tryCatchBlocks.clear();if(m.localVariables!=null)m.localVariables.clear();m.instructions.add(new VarInsnNode(Opcodes.ALOAD,1));
    m.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/client/LegacySpringBootsClient","tick",m.desc,false));m.instructions.add(new InsnNode(Opcodes.IRETURN));count++;
   }
   if(count!=1){Logger.warn("[SpringBoots] unexpected original hook count "+count);return b;}
   ClassWriter w=new ClassWriter(ClassWriter.COMPUTE_MAXS);n.accept(w);return w.toByteArray();
  }catch(Exception e){Logger.warn("[SpringBoots] exact source patch rejected "+e);return b;}
 }
 public static int boots(Player p){if(p==null||p.world==null||p.world.isClientSide)return 0;var s=p.inventory.armorItemInSlot(HumanArmorShape.BOOTS);if(s==null)return 0;var i=s.getItem();if(i==VanillaItems.byLegacyId(313))return 313;if(i==VanillaItems.byLegacyId(317))return 317;return 0;}
                                                                     
 public static boolean noFall(Player p){
  if(boots(p)!=313)return false;if(!scanned){scanned=true;for(var c:LegacyModManager.loaded())for(var m:c.baseMods)if(m.getClass().getName().equals("mod_SpringBoots"))try(var z=new java.util.zip.ZipFile(c.jar)){
   var entry=z.getEntry("mod_SpringBoots.class");if(entry!=null&&HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(LegacyArchiveLayout.readClass(z,entry))).equals(HASH))active=true;
  }catch(Exception ignored){}}
  return active;
 }
}
