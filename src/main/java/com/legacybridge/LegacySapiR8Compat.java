package com.legacybridge;

import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.util.ArrayList;
import java.util.Map;
import java.security.MessageDigest;
import java.util.HexFormat;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.world.World;

                                                                          
                                                                            
                                                       
public final class LegacySapiR8Compat{
 private static final Map<String,String> EXACT=Map.of("SAPI","20129c2af90796a903c9e65a9fcf036b6a5ba7e112610381ccdba31bdd50d2d3","mod_SAPI","b4935847030a0f2e9e5fae07cd50090d4a85810646dc3895b765eba5dc713fe4");
 public static ArrayList<Object> bases(Player p){LegacyPlayerBases.initialize(p);return new ArrayList<>(LegacyPlayerBases.bases(p));}
 public static java.io.File save(World w){return net.minecraft.src.MillenaireBlocks.saveDirectory(w.getLevelStorage());}
 public static byte[] remapOriginal(byte[] b){
  ClassReader r=new ClassReader(b);String name=r.getClassName();String sha=EXACT.get(name);if(sha==null)return b;
  try{
   if(!HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b)).equals(sha))return b;
   ClassNode n=new ClassNode();r.accept(n,0);int fields=0,casts=0,other=0;
   for(MethodNode m:n.methods){
    if(name.equals("SAPI")&&m.name.startsWith("PAPI")){
     for(AbstractInsnNode i:m.instructions.toArray()){
      if(i instanceof TypeInsnNode t&&t.getOpcode()==Opcodes.CHECKCAST&&t.desc.equals("SAPIEntityPlayerSP")){t.desc="dc";casts++;}
      if(i instanceof FieldInsnNode f&&f.getOpcode()==Opcodes.GETFIELD&&f.owner.equals("SAPIEntityPlayerSP")&&f.name.equals("playerBases")&&f.desc.equals("Ljava/util/ArrayList;")){
       m.instructions.set(i,new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacySapiR8Compat","bases","(Lnet/minecraft/core/entity/player/Player;)Ljava/util/ArrayList;",false));fields++;
      }
      if(i instanceof FrameNode frame){
       if(frame.local!=null)java.util.Collections.replaceAll(frame.local,"SAPIEntityPlayerSP","dc");
       if(frame.stack!=null)java.util.Collections.replaceAll(frame.stack,"SAPIEntityPlayerSP","dc");
      }
     }
     if(m.name.equals("PAPIregisterPlayerBase")&&m.desc.equals("(Ljava/lang/Class;)V")){
      InsnList ins=new InsnList();ins.add(new VarInsnNode(Opcodes.ALOAD,0));ins.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyPlayerBases","register","(Ljava/lang/Class;)V",false));m.instructions.insert(ins);other++;
     }
    }
    if(name.equals("mod_SAPI")&&m.name.equals("tick")&&m.desc.equals("(Lnet/minecraft/client/Minecraft;)V")){
     m.instructions.clear();m.tryCatchBlocks.clear();if(m.localVariables!=null)m.localVariables.clear();
     m.instructions.add(new VarInsnNode(Opcodes.ALOAD,1));m.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"mod_SAPI","lockDifficulty","(Lnet/minecraft/client/Minecraft;)V",false));m.instructions.add(new InsnNode(Opcodes.RETURN));other++;
    }
    if(name.equals("mod_SAPI")&&m.name.equals("GetWorldSaveLocation")&&m.desc.equals("(Lfd;)Ljava/io/File;")){
     m.instructions.clear();m.tryCatchBlocks.clear();if(m.localVariables!=null)m.localVariables.clear();
     m.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));m.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacySapiR8Compat","save","(Lnet/minecraft/core/world/World;)Ljava/io/File;",false));m.instructions.add(new InsnNode(Opcodes.ARETURN));other++;
    }
   }
   if((name.equals("SAPI")&&(fields<20||fields!=casts||other!=1))||(name.equals("mod_SAPI")&&other!=2)){Logger.warn("[SAPI r8] unexpected source sites "+fields+"/"+casts+"/"+other);return b;}
   ClassWriter w=new ClassWriter(ClassWriter.COMPUTE_MAXS);n.accept(w);
   Logger.info("[SAPI r8] native PlayerAPI and persistent world; source sites "+fields+"/"+other);return w.toByteArray();
  }catch(Exception e){Logger.warn("[SAPI r8] exact patch rejected "+e);return b;}
 }
}
