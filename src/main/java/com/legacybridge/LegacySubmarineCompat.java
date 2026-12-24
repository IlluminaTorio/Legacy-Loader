package com.legacybridge;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.player.Player;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.util.Map;
                                                                                                                 
public final class LegacySubmarineCompat {
 private static final String SELF="com/legacybridge/LegacySubmarineCompat";
 private static final Map<String,String> HASHES=Map.of(
 "RenderSubmarine","2098e94a4dc31638f27a00b43695d4f83979f9d805ab31779490d05d27c3b855",
 "ItemSubmarine","a647bea81cc84fb1b2a40a91b0b03926de759d1b66da7f3c05e6a96178d889db",
 "mod_DivingHelm","f3f497c5716e986a9f756a452eb781a9fb6096421a8832bff81edef31eb4286b");
 private static boolean exact;
 public static boolean active(){if(!exact)return false;var m=BridgeRuntime.ownerOfClass("mod_DivingHelm");return m!=null&&"divinghelm".equals(m.id)&&m.active();}
 public static boolean renderer(Entity e,Object r){return active()&&e!=null&&r!=null&&e.getClass().getName().equals("EntitySubmarine")&&r.getClass().getName().equals("RenderSubmarine");}
 public static void activate(){exact=true;}
 public static void consume(net.minecraft.src.ItemStack stack,int remaining,Player p){if(p==null||p.getGamemode().hasBlockConsumption())stack.stackSize=remaining;}
 public static boolean clientTick(Object original){return com.legacybridge.client.LegacySubmarineClient.tick(original);}
 public static byte[] remapOriginal(byte[] data){
  ClassReader r=new ClassReader(data);String n=r.getClassName();String sha=HASHES.get(n);if(sha==null)return data;
  try{if(!sha.equals(java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(data))))return data;}catch(Exception e){return data;}
  if(n.equals("RenderSubmarine"))return data;
  ClassNode c=new ClassNode();r.accept(c,0);
  for(MethodNode m:c.methods){
   if(n.equals("mod_DivingHelm")&&m.name.equals("OnTickInGame")){m.instructions.clear();m.tryCatchBlocks.clear();m.localVariables=null;m.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));m.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"clientTick","(Ljava/lang/Object;)Z",false));m.instructions.add(new InsnNode(Opcodes.IRETURN));continue;}
   for(AbstractInsnNode i:m.instructions.toArray()){
    if(n.equals("mod_DivingHelm")&&m.name.equals("<init>")&&i.getOpcode()==Opcodes.RETURN)m.instructions.insertBefore(i,new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"activate","()V",false));
    if(n.equals("ItemSubmarine")&&m.name.equals("a")&&m.desc.equals("(Liz;Lfd;Lgs;)Liz;")&&i instanceof FieldInsnNode g&&g.getOpcode()==Opcodes.PUTFIELD&&g.owner.equals("iz")&&g.name.equals("a")&&g.desc.equals("I")){m.instructions.insertBefore(g,new VarInsnNode(Opcodes.ALOAD,3));m.instructions.set(g,new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"consume","(Liz;ILgs;)V",false));}
   }
  }
  ClassWriter w=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(w);return w.toByteArray();
 }
}
