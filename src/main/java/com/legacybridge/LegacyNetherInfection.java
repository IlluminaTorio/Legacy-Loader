package com.legacybridge;
import java.security.MessageDigest;
import java.util.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import net.minecraft.core.world.World;
import net.minecraft.core.world.Dimension;
import net.minecraft.core.world.pos.TilePosc;
import net.minecraft.core.block.Block;
import net.minecraft.src.*;
                                                                           
                                                                      
                                                                                 
public final class LegacyNetherInfection {
 private static java.lang.reflect.Method infect;
 private static LegacyModContainer owner;
 private static boolean verified;
 private static final String SELF="com/legacybridge/LegacyNetherInfection";
 public static byte[] remapOriginal(byte[] b){try{
  var r=new ClassReader(b);if(!r.getClassName().equals("mod_NetherInfection")||!HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b)).equals("34f46b16a6734e1e0299ae4e18916f7e909c2e32fa562eec14bb17b9037db794"))return b;
  var c=new ClassNode();r.accept(c,0);int count=0;
  for(var m:c.methods){if(m.name.equals("infect")&&m.desc.equals("(Lfd;III)V"))for(var i:m.instructions.toArray())if(i instanceof TypeInsnNode t&&t.getOpcode()==Opcodes.INSTANCEOF){
   String method=switch(t.desc){case "vg"->"log";case "wb"->"flower";case "nr"->"leaves";case "rp"->"fluid";case "ak"->"portal";default->null;};
   if(method!=null){m.instructions.set(t,new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,method,"(Ljava/lang/Object;)Z",false));count++;}
  }
                                                                             
                                                                            
  if(m.name.equals("<init>")&&m.desc.equals("()V")){
   m.instructions.clear();m.tryCatchBlocks.clear();if(m.localVariables!=null)m.localVariables.clear();
   m.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));m.instructions.add(new MethodInsnNode(Opcodes.INVOKESPECIAL,"BaseMod","<init>","()V",false));m.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));m.instructions.add(new InsnNode(Opcodes.ICONST_1));m.instructions.add(new InsnNode(Opcodes.ICONST_0));m.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"ModLoader","SetInGameHook","(LBaseMod;ZZ)V",false));m.instructions.add(new InsnNode(Opcodes.RETURN));
  }}
  if(count!=6){Logger.warn("[NetherInfection] expected 6 source type checks, got "+count);return b;}verified=true;
  var w=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(w);return w.toByteArray();
 }catch(Exception e){Logger.warn("[NetherInfection] source remap "+e);return b;}}
 private static int id(Object obj){return obj instanceof net.minecraft.src.Block b?b.legacyId:-1;}
 private static String kind(Object obj){if(obj instanceof net.minecraft.src.Block b&&b.handle()!=null&&b.handle().getLogic()!=null)return b.handle().getLogic().getClass().getSimpleName();return "";}
 public static boolean log(Object b){return id(b)==17||kind(b).contains("Log");}
 public static boolean flower(Object b){return Set.of(6,31,32,37,38,39,40,59).contains(id(b))||kind(b).contains("Flower")||kind(b).contains("Sapling")||kind(b).contains("Mushroom");}
 public static boolean leaves(Object b){return id(b)==18||kind(b).contains("Leaves");}
 public static boolean fluid(Object b){return id(b)>=8&&id(b)<=11||kind(b).contains("Fluid");}
 public static boolean portal(Object b){return id(b)==90||kind(b).contains("Portal");}
 public static void register(){if(!verified)return;
  for(var c:LegacyModManager.loaded())for(var m:c.baseMods)if(m.getClass().getName().equals("mod_NetherInfection"))try{
   infect=m.getClass().getMethod("infect",World.class,int.class,int.class,int.class);owner=c;
   for(int id:new int[]{87,88,90})if(VanillaBlocks.byLegacyId(id) instanceof Block<?> b)b.setTicking(true);
   Logger.info("[NetherInfection] original infection on real stock block random ticks");return;
  }catch(Exception e){Logger.warn("[NetherInfection] source callback "+e);}
 }
 public static void tick(World w,TilePosc pos,Random random){
  if(infect==null||w==null||w.getDimension()==Dimension.NETHER||w.isClientSide)return;
  var b=w.getBlockType(pos);int radius=b==VanillaBlocks.byLegacyId(90)?10:b==VanillaBlocks.byLegacyId(88)?5:b==VanillaBlocks.byLegacyId(87)?1:-1;
  if(radius<0||radius<10&&random.nextInt(4)!=0)return;
  BridgeRuntime.pushOwner(owner);try{
   for(int x=pos.x()-radius;x<=pos.x()+radius;x++)for(int z=pos.z()-radius;z<=pos.z()+radius;z++){
    if(!w.isChunkLoaded(Math.floorDiv(x,16),Math.floorDiv(z,16)))continue;
    for(int y=Math.min(w.getHeightBlocks()-2,pos.y()+radius);y>=Math.max(1,pos.y()-radius);y--)infect.invoke(null,w,x,y,z);
   }
  }catch(ReflectiveOperationException e){Logger.warn("[NetherInfection] original infect callback "+e);}finally{BridgeRuntime.popOwner();}
 }
}
