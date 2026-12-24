package com.legacybridge;
import java.lang.invoke.MethodHandles;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.IdentityHashMap;
import java.util.zip.ZipFile;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
                                                                            
                                                                          
                                                                             
public final class LegacyCctvCompat {
 private static final String MOD_HASH="edd06a809b1b8cf91df6aa58993a50d6a2fc4402f269f4e6bc0ade2f988b722e";
 private static final String BLOCK_HASH="5e2bdc404052b018426d2c66db855db96eb8c72dd1b6eb4ddd5643ee5f5d829c";
 private static final IdentityHashMap<Object,Boolean> cameras=new IdentityHashMap<>();
 private static boolean warned;
 private LegacyCctvCompat(){}
 public static synchronized void warnUnavailableFeed(){
  if(!warned){warned=true;Logger.warn("[CCTV] original Beta framebuffer renderer is unavailable in BTA; camera/monitor registration and selection remain active, live video feed is not implemented");}
 }
 private static String hash(byte[] bytes)throws Exception{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));}
 private static boolean hash(ZipFile zip,String name,String expected)throws Exception{var e=zip.getEntry(name);if(e==null)return false;try(var in=zip.getInputStream(e)){return expected.equals(hash(in.readAllBytes()));}}
 public static synchronized boolean originalCamera(String namespace,Object shim){
  if(!"cctv".equals(namespace)||shim==null||!"BlockCCTVCamera".equals(shim.getClass().getName()))return false;
  if(cameras.containsKey(shim))return true;
  var p=LegacyContentRegistry.blockOf(shim);
  if(p==null||!p.registered||!namespace.equals(p.modId))return false;
  for(var c:LegacyModManager.loaded()){
   if(!c.active()||!namespace.equals(c.id)||!c.entryClasses.contains("mod_CCTV")||c.classLoader!=shim.getClass().getClassLoader())continue;
   try(var zip=new ZipFile(c.jar)){
    String root=c.classRoot==null?"":c.classRoot;
    if(!hash(zip,root+"mod_CCTV.class",MOD_HASH)||!hash(zip,root+"BlockCCTVCamera.class",BLOCK_HASH))continue;
    Class<?> mod=Class.forName("mod_CCTV",false,c.classLoader);
    Object actual=MethodHandles.publicLookup().findStaticGetter(mod,"cctvCamera",net.minecraft.src.Block.class).invoke();
    if(actual==shim){cameras.put(shim,true);return true;}
   }catch(Throwable ignored){}
  }
  return false;
 }
 public static byte[] remapOriginal(byte[] b){
  ClassReader r=new ClassReader(b);if(!"mod_CCTV".equals(r.getClassName()))return b;
  try{
   if(!MOD_HASH.equals(hash(b)))return b;
   ClassNode n=new ClassNode();r.accept(n,0);int count=0;
   for(MethodNode m:n.methods)if(m.name.equals("OnTickInGame")&&m.desc.equals("(Lnet/minecraft/client/Minecraft;)Z")){
                                                                            
                                                                             
                                                                 
    AbstractInsnNode first=m.instructions.getFirst();while(first!=null&&first.getOpcode()<0)first=first.getNext();
    if(!(first instanceof FieldInsnNode f)||f.getOpcode()!=Opcodes.GETSTATIC||!f.owner.equals("mod_CCTV")||!f.name.equals("rendererReplaced"))return b;
    InsnList ins=new InsnList();ins.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"com/legacybridge/LegacyCctvCompat","warnUnavailableFeed","()V",false));ins.add(new InsnNode(Opcodes.ICONST_1));ins.add(new FieldInsnNode(Opcodes.PUTSTATIC,"mod_CCTV","rendererReplaced","Z"));
    m.instructions.insertBefore(first,ins);count++;
   }
   if(count!=1)return b;ClassWriter w=new ClassWriter(ClassWriter.COMPUTE_MAXS);n.accept(w);return w.toByteArray();
  }catch(Exception e){Logger.warn("[CCTV] exact-source fail-safe rejected: "+e);return b;}
 }
}
