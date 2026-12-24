package com.legacybridge;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.zip.ZipFile;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.BlockLogic;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePosc;
                                                                          
                                                                        
                                                                               
public final class LegacyClimbVinesCompat {
 private static final String MOD="ae09c4ff4387a2754f4d5d496d2cdb4793ea4ce08d291917c2c91844a74f6eb8";
 private static final String VINE="a5490a55de5232fe7e2717ea9fdda7f6892d5050c9b2d715d3d166c15e2dc3a2";
 private static final String BASE="a2ffbf8e10ede9de773e9a6c604d980da1938a7e999ad405e9676a078f812599";
 private static volatile Block<?> climb;
 private LegacyClimbVinesCompat(){}
 private static String hash(byte[] b)throws Exception{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b));}
 private static boolean hash(ZipFile zip,String path,String expected)throws Exception{var e=zip.getEntry(path);if(e==null)return false;try(var in=zip.getInputStream(e)){return expected.equals(hash(in.readAllBytes()));}}
 public static byte[] remapOriginal(byte[] b){
  ClassReader r=new ClassReader(b);String name=r.getClassName();String expected=switch(name){case "BlockLianTop"->VINE;case "mod_Lians"->MOD;default->null;};if(expected==null)return b;
  try{if(!expected.equals(hash(b)))return b;}catch(Exception e){return b;}
  ClassNode c=new ClassNode();r.accept(c,0);
  if(name.equals("mod_Lians")){
   int count=0;for(MethodNode m:c.methods)if(m.name.equals("GenerateSurface")&&m.desc.equals("(Lfd;Ljava/util/Random;II)V"))for(var i:m.instructions.toArray())if(i instanceof IntInsnNode v&&v.getOpcode()==Opcodes.SIPUSH&&v.operand==128){InsnList replacement=new InsnList();replacement.add(new VarInsnNode(Opcodes.ALOAD,1));replacement.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL,"net/minecraft/core/world/World","getHeightBlocks","()I",false));m.instructions.insertBefore(i,replacement);m.instructions.remove(i);count++;}
   if(count!=1)return b;ClassWriter out=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(out);Logger.info("[ClimbVines] exact source worldgen now uses native world height (20 attempts unchanged)");return out.toByteArray();
  }
  String d="(Lfd;III)Leq;";
  for(MethodNode m:c.methods)if(m.name.equals("e")&&m.desc.equals(d))return b;
                                                                       
                                                                               
  MethodNode m=new MethodNode(Opcodes.ACC_PUBLIC|Opcodes.ACC_SYNTHETIC,"e",d,null,null);
  m.instructions.add(new VarInsnNode(Opcodes.ALOAD,0));m.instructions.add(new VarInsnNode(Opcodes.ALOAD,1));
  for(int i=2;i<=4;i++)m.instructions.add(new VarInsnNode(Opcodes.ILOAD,i));
  m.instructions.add(new MethodInsnNode(Opcodes.INVOKESPECIAL,"uu","e",d,false));
  m.instructions.add(new InsnNode(Opcodes.ARETURN));c.methods.add(m);
  ClassWriter out=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(out);Logger.info("[ClimbVines] exact original inherited narrow collision restored");return out.toByteArray();
 }
 public static boolean canClimb(BlockLogic logic,World w,TilePosc pos){
  if(logic==null||w==null||pos==null)return false;
  Object shim=logic instanceof net.minecraft.src.BlockLogicLegacy wrapped?wrapped.legacyBlock:logic;
  if(shim==null||!"BlockLianTop".equals(shim.getClass().getName()))return false;
  Block<?> nativeBlock=w.getBlockType(pos);
  if(nativeBlock==null||nativeBlock.id()!=logic.id()||!nativeBlock.namespaceId().toString().startsWith("lians:block/"))return false;
  if(climb==nativeBlock)return true;
  return verify(nativeBlock);
 }
 private static synchronized boolean verify(Block<?> nativeBlock){
  if(climb==nativeBlock)return true;
  for(var p:LegacyContentRegistry.blocks())if(p.registered&&"lians".equals(p.modId)&&p.btaBlock==nativeBlock&&p.shimBlock!=null&&"BlockLianTop".equals(p.shimBlock.getClass().getName())){
   for(var c:LegacyModManager.loaded())if(c.active()&&p.modId.equals(c.id)&&c.classLoader==p.shimBlock.getClass().getClassLoader()&&c.entryClasses.contains("mod_Lians"))try(var zip=new ZipFile(c.jar)){String root=c.classRoot==null?"":c.classRoot;if(hash(zip,root+"mod_Lians.class",MOD)&&hash(zip,root+"BlockLianTop.class",VINE)&&hash(zip,root+"ls.class",BASE)&&Class.forName("mod_Lians",false,c.classLoader).getField("liantop").get(null)==p.shimBlock){climb=nativeBlock;Logger.info("[ClimbVines] exact original ladder base predicate restored");return true;}}catch(Exception|LinkageError ignored){}
  }
  return false;
 }
}
