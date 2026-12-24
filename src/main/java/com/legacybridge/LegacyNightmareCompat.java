package com.legacybridge;
import java.util.*;import java.security.MessageDigest;import org.objectweb.asm.*;import org.objectweb.asm.tree.*;
import net.minecraft.core.entity.Entity;
public final class LegacyNightmareCompat{
 private static final String SELF="com/legacybridge/LegacyNightmareCompat";
 private static final Map<String,String> HASHES=Map.of("ModSettings","71a9e96cf392d785e1748d5aabc285a4e33c24bd3814161f18c9fb52c798fc5c","GuiModScreen","d4f7c28d59653e63bf6a2753fef54b1de92d267c45cada4355381a21e5a81d9b","mod_NMMode","1e7ce15f645192c3e0bed19f33e32827a5288e11feaf41595ef783ac4fa8d60b","mod_AITools","5b5e855e6284c0c870d0c961ab274701c86bc6203740a8900787eaa73f1fbcb3");
 public static byte[] remapOriginal(byte[] b){try{
 var r=new ClassReader(b);String n=r.getClassName();String sha=HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b));
 if(!Objects.equals(HASHES.get(n),sha)&&!(n.equals("ModSettings")&&sha.equals("4560066d800cef2618d11862cfc862049b8b54cf04a619ec365d4976359dabf8"))&&!(n.equals("GuiModScreen")&&sha.equals("bffc53b9f221c63f9212bddba95c2a26e6f859aedcdfdaa693c56359813e1077")))return b;
 var c=new ClassNode();r.accept(c,0);int count=0;for(var m:c.methods){
  if(n.equals("ModSettings")&&m.name.equals("getMcinst")&&m.desc.equals("()Lnet/minecraft/client/Minecraft;")){
   clear(m);m.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"net/minecraft/client/Minecraft","getMinecraft","()Lnet/minecraft/client/Minecraft;",false));m.instructions.add(new InsnNode(Opcodes.ARETURN));count++;
  }else if(n.equals("GuiModScreen")&&m.name.equals("clicksound")&&m.desc.equals("()V")){
   clear(m);m.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"clickSound","()V",false));m.instructions.add(new InsnNode(Opcodes.RETURN));count++;
  }else if(n.equals("mod_AITools")&&m.name.equals("notMoving")&&m.desc.equals("(Lii;F)Z")){
   m.desc="(Lnet/minecraft/core/entity/Entity;F)Z";clear(m);
   m.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));m.instructions.add(new VarInsnNode(Opcodes.FLOAD,1));m.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"notMoving","(Lnet/minecraft/core/entity/Entity;F)Z",false));m.instructions.add(new InsnNode(Opcodes.IRETURN));count++;
  }else if(n.equals("mod_NMMode"))for(var i:m.instructions.toArray())if(i instanceof MethodInsnNode x&&x.owner.equals("mod_AITools")&&x.name.equals("notMoving")&&x.desc.equals("(Lii;F)Z")){
   m.instructions.set(i,new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"notMoving","(Lnet/minecraft/core/entity/Entity;F)Z",false));count++;
  }
 }
 if(count==0)return b;var w=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(w);return w.toByteArray();
 }catch(Exception e){Logger.warn("[Nightmare] source callback "+e);return b;}}
 private static void clear(MethodNode m){m.instructions.clear();m.tryCatchBlocks.clear();if(m.localVariables!=null)m.localVariables.clear();}
 public static boolean notMoving(Entity e,float tolerance){double dx=e.xo-e.x,dz=e.zo-e.z;return (float)Math.sqrt(dx*dx+dz*dz)<tolerance;}
 public static void clickSound(){
                                                                        
                                                                              
  BridgeRuntime.shimPlaySoundFX("random.click",1f,1f);
 }
}
