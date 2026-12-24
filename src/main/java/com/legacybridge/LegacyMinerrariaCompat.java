package com.legacybridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.util.*;
import java.security.MessageDigest;
import net.minecraft.core.world.World;

                                                                           
                                                                             
                                                                               
public final class LegacyMinerrariaCompat {
 private LegacyMinerrariaCompat(){}
 private static final Set<World> STARTED=Collections.newSetFromMap(new WeakHashMap<>());
 private static final Set<World> STARTING_INVENTORY=Collections.newSetFromMap(new WeakHashMap<>());
 public static synchronized boolean grantStarter(World world){
  return world!=null && world.isNewWorld && STARTED.add(world);
 }
 public static synchronized boolean grantStartingInventory(World world){return world!=null&&world.isNewWorld&&STARTING_INVENTORY.add(world);}
 public static byte[] remapOriginal(byte[] b){
  ClassReader r=new ClassReader(b);boolean starting=r.getClassName().equals("mod_startingInventory");if(!starting&&!r.getClassName().equals("mod_minerraria"))return b;
  try{
   if(!HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b)).equals(starting?"29a39c40921a79f1038fcedd841235735a9dcbaf95563cfd62e73925e18d55bd":"12c677c81bb37733d202926da6851f2b66afd996994183a9745daab0a8c090c6"))return b;
   ClassNode n=new ClassNode();r.accept(n,0);int count=0;
   for(MethodNode m:n.methods)if(m.name.equals("OnTickInGame"))for(AbstractInsnNode i:m.instructions.toArray())if(i instanceof FieldInsnNode f&&f.getOpcode()==Opcodes.GETFIELD&&f.owner.equals("fd")&&f.name.equals("s")&&f.desc.equals("Z")){
    m.instructions.set(f,new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyMinerrariaCompat",starting?"grantStartingInventory":"grantStarter","(Lnet/minecraft/core/world/World;)Z",false));count++;
   }
   if(count!=1){Logger.warn("[Minerraria] unexpected new-world read count "+count);return b;}
   ClassWriter w=new ClassWriter(0);n.accept(w);
   Logger.info(starting?"[StartingInventory] one original starter gift per newly created world":"[Minerraria] one-time original starter grant, persistent accessory tick");return w.toByteArray();
  }catch(Exception e){Logger.warn("[Minerraria] original tick patch rejected "+e);return b;}
 }
}
