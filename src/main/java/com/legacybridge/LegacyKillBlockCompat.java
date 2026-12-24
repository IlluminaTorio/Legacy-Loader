package com.legacybridge;
import java.security.MessageDigest;import java.util.HexFormat;import org.objectweb.asm.*;import org.objectweb.asm.tree.*;
                                                                             
                                                                                  
public final class LegacyKillBlockCompat {
 public static boolean isCreature(net.minecraft.core.entity.Entity e){return e instanceof net.minecraft.core.entity.MobPathfinder||e instanceof net.minecraft.src.EntityCreature;}
 static byte[] remapOriginal(byte[] b){try{ClassReader r=new ClassReader(b);if(!r.getClassName().equals("KB_BlockKill")||!HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b)).equals("bc4faf1d3b1adcc5a3c653cfb1ed65651fe5bb32a702dc56aa274de3995b5cd1"))return b;
  ClassNode c=new ClassNode();r.accept(c,0);int count=0;for(MethodNode m:c.methods)if(m.name.equals("kill"))for(AbstractInsnNode i:m.instructions.toArray())if(i instanceof TypeInsnNode t&&t.getOpcode()==Opcodes.INSTANCEOF&&t.desc.equals("ii")){m.instructions.set(i,new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyKillBlockCompat","isCreature","(Lsn;)Z",false));count++;}
  if(count!=1)throw new IllegalStateException("KillBlock original type test mismatch "+count);ClassWriter w=new ClassWriter(0);c.accept(w);return w.toByteArray();
 }catch(Exception e){throw new IllegalStateException("KillBlock source creature bridge",e);}}
}
