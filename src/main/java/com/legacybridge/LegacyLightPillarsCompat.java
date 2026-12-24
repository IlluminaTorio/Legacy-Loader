package com.legacybridge;
import java.security.MessageDigest;
import java.lang.invoke.MethodHandles;
import java.util.*;
import java.util.zip.ZipFile;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
                                                                           
                                                                            
                                                            
public final class LegacyLightPillarsCompat {
 private static final String MOD_HASH="11a6037b07d0a1c01990188eebf46f7ad6063688126f84395a5e537679a73d59";
 private static final Map<String,String> HASHES=Map.of("BlockLightPillar","d2dbfca16cde55af3d649a19e3cc41f277e4401333240205523614d8b0a82063","BlockPillarLight","6ae9d8cb640a87e7853d53ac53bed545f1ed5d0a3a1473f7b7f6db1b87a787a5");
 private static final IdentityHashMap<LegacyModContainer,Boolean> archives=new IdentityHashMap<>();
 private static final IdentityHashMap<Object,Boolean> blocks=new IdentityHashMap<>();
 private static String hash(byte[] b)throws Exception{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b));}
 private static boolean hash(ZipFile zip,String name,String expected)throws Exception{var e=zip.getEntry(name);if(e==null)return false;try(var in=zip.getInputStream(e)){return expected.equals(hash(in.readAllBytes()));}}
 private static String root(LegacyModContainer c){return c.classRoot==null?"":c.classRoot;}
 private static synchronized boolean original(LegacyModContainer c){
  if(c==null||!"lightpillars".equals(c.id))return false;
  if(archives.containsKey(c))return true;
  try(var zip=new ZipFile(c.jar)){if(!hash(zip,root(c)+"mod_LightPillars.class",MOD_HASH))return false;archives.put(c,true);return true;}catch(Exception e){return false;}
 }
 public static synchronized boolean exactBlock(Object shim){
  if(shim==null||!HASHES.containsKey(shim.getClass().getName()))return false;
  if(blocks.containsKey(shim))return true;
  var p=LegacyContentRegistry.blockOf(shim);
  if(p==null||!p.registered||!"lightpillars".equals(p.modId))return false;
  String name=shim.getClass().getName(),field=name.equals("BlockLightPillar")?"lightPillar":"pillarLight";
  for(var c:LegacyModManager.loaded())if(c.active()&&original(c)&&c.entryClasses.contains("mod_LightPillars")&&c.classLoader==shim.getClass().getClassLoader()){
   try(var zip=new ZipFile(c.jar)){
    if(!hash(zip,root(c)+name+".class",HASHES.get(name)))continue;
    Class<?> mod=Class.forName("mod_LightPillars",false,c.classLoader);
    if(MethodHandles.publicLookup().findStaticGetter(mod,field,net.minecraft.src.Block.class).invoke()!=shim)continue;
    blocks.put(shim,true);return true;
   }catch(Throwable ignored){}
  }
  return false;
 }
 public static boolean exactBase(String mod,Object shim){return "lightpillars".equals(mod)&&shim!=null&&"BlockLightPillar".equals(shim.getClass().getName())&&exactBlock(shim);}
 public static boolean powerNeighbor(Object shim,net.minecraft.core.block.Block<?> neighbor){
  return neighbor!=null&&exactBase("lightpillars",shim)&&neighbor.isSignalSource();
 }
 public static boolean recipeWildcard(String id,Object input,net.minecraft.core.item.ItemStack stack){
  if(!"lightpillars".equals(id)||input!=net.minecraft.src.Block.glass||stack==null)return false;
  for(var c:LegacyModManager.loaded())if(c.active()&&c.entryClasses.contains("mod_LightPillars")&&original(c))return true;
  return false;
 }
                                                                          
                                                                             
 public static net.minecraft.src.Block setResistanceExact(net.minecraft.src.Block shim,float value){
  shim.setResistance(value);String name=shim.getClass().getName();
  if(!HASHES.containsKey(name)||(name.equals("BlockLightPillar")?value!=1f:value!=.1f))return shim;
  var c=BridgeRuntime.owner(shim.getClass().getClassLoader());
  if(!original(c)||c.classLoader!=shim.getClass().getClassLoader())return shim;
  try(var zip=new ZipFile(c.jar)){
   if(!hash(zip,root(c)+name+".class",HASHES.get(name)))return shim;
   synchronized(LegacyLightPillarsCompat.class){blocks.put(shim,true);}
   var nativeBlock=shim.lb$handleBlock();if(nativeBlock!=null)nativeBlock.withBlastResistance(value);
  }catch(Exception|LinkageError ignored){}
  return shim;
 }
 public static byte[] remapOriginal(byte[] b){
  ClassReader r=new ClassReader(b);if(!"mod_LightPillars".equals(r.getClassName()))return b;
  try{if(!MOD_HASH.equals(hash(b)))return b;ClassNode n=new ClassNode();r.accept(n,0);int count=0;
   for(MethodNode m:n.methods)if(m.name.equals("<clinit>")&&m.desc.equals("()V"))for(AbstractInsnNode ins=m.instructions.getFirst();ins!=null;ins=ins.getNext()){
    if(!(ins instanceof MethodInsnNode call)||call.getOpcode()!=Opcodes.INVOKEVIRTUAL||!call.owner.equals("uu")||!call.name.equals("b")||!call.desc.equals("(F)Luu;"))continue;
    call.setOpcode(Opcodes.INVOKESTATIC);call.owner="com/legacybridge/LegacyLightPillarsCompat";call.name="setResistanceExact";call.desc="(Luu;F)Luu;";call.itf=false;count++;
   }
   if(count!=2)return b;ClassWriter w=new ClassWriter(0);n.accept(w);return w.toByteArray();
  }catch(Exception e){Logger.warn("[LightPillars] exact resistance patch rejected: "+e);return b;}
 }
}
