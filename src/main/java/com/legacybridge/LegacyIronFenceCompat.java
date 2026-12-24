package com.legacybridge;
import java.security.MessageDigest;
import java.lang.invoke.MethodHandles;
import java.util.*;
import java.util.zip.ZipFile;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
                                                                        
                                                                           
public final class LegacyIronFenceCompat{
 private static final String MOD_HASH="b29b8fc41467831351dc5b0189825778dfbe3a8a0a9b73d1d28df6029e779299";
 private static final String BLOCK_HASH="2b94bb07a9c80c0790f054e0ba4c06f3eba88f780b3b5e830d4a8f5487dac7a9";
 private static final IdentityHashMap<LegacyModContainer,Boolean> exactArchives=new IdentityHashMap<>();
 private static final IdentityHashMap<Object,Boolean> fences=new IdentityHashMap<>();
 private static String hash(byte[] b)throws Exception{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b));}
 private static boolean hash(ZipFile zip,String name,String expected)throws Exception{var e=zip.getEntry(name);if(e==null)return false;try(var in=zip.getInputStream(e)){return expected.equals(hash(in.readAllBytes()));}}
 private static String root(LegacyModContainer c){return c.classRoot==null?"":c.classRoot;}
 private static synchronized boolean original(LegacyModContainer c){
  if(c==null||!"ironfence".equals(c.id))return false;
  if(exactArchives.containsKey(c))return true;
  try(var zip=new ZipFile(c.jar)){if(!hash(zip,root(c)+"mod_IronFence.class",MOD_HASH))return false;exactArchives.put(c,true);return true;}catch(Exception e){return false;}
 }
 public static synchronized boolean exactFence(Object shim){
  if(shim==null||!"BlockFenceIron".equals(shim.getClass().getName()))return false;
  if(fences.containsKey(shim))return true;
  var p=LegacyContentRegistry.blockOf(shim);if(p==null||!p.registered||!"ironfence".equals(p.modId))return false;
  for(var c:LegacyModManager.loaded())if(c.active()&&original(c)&&c.entryClasses.contains("mod_IronFence")&&c.classLoader==shim.getClass().getClassLoader()){
   try(var zip=new ZipFile(c.jar)){
    if(!hash(zip,root(c)+"BlockFenceIron.class",BLOCK_HASH))continue;
    Class<?> mod=Class.forName("mod_IronFence",false,c.classLoader);
    if(MethodHandles.publicLookup().findStaticGetter(mod,"ironfence",net.minecraft.src.Block.class).invoke()!=shim)continue;
    fences.put(shim,true);return true;
   }catch(Throwable ignored){}
  }
  return false;
 }
                                                                              
 public static net.minecraft.src.Block setResistanceExact(net.minecraft.src.Block shim,float value){
  shim.setResistance(value);if(!"BlockFenceIron".equals(shim.getClass().getName())||value!=10f)return shim;
  var c=BridgeRuntime.owner(shim.getClass().getClassLoader());if(!original(c)||c.classLoader!=shim.getClass().getClassLoader())return shim;
  try(var zip=new ZipFile(c.jar)){
   if(!hash(zip,root(c)+"BlockFenceIron.class",BLOCK_HASH))return shim;
   synchronized(LegacyIronFenceCompat.class){fences.put(shim,true);}
   var nativeBlock=shim.lb$handleBlock();if(nativeBlock!=null)nativeBlock.withBlastResistance(value);
  }catch(Exception|LinkageError ignored){}
  return shim;
 }
 public static byte[] remapOriginal(byte[] b){
  ClassReader r=new ClassReader(b);if(!"mod_IronFence".equals(r.getClassName()))return b;
  try{if(!MOD_HASH.equals(hash(b)))return b;ClassNode n=new ClassNode();r.accept(n,0);int count=0;
   for(MethodNode m:n.methods)if(m.name.equals("<clinit>")&&m.desc.equals("()V"))for(AbstractInsnNode ins=m.instructions.getFirst();ins!=null;ins=ins.getNext()){
    if(!(ins instanceof MethodInsnNode call)||call.getOpcode()!=Opcodes.INVOKEVIRTUAL||!call.owner.equals("uu")||!call.name.equals("b")||!call.desc.equals("(F)Luu;"))continue;
    AbstractInsnNode prior=call.getPrevious();while(prior!=null&&prior.getOpcode()<0)prior=prior.getPrevious();
    if(!(prior instanceof LdcInsnNode x)||!(x.cst instanceof Float v)||v!=10f)continue;
    call.setOpcode(Opcodes.INVOKESTATIC);call.owner="com/legacybridge/LegacyIronFenceCompat";call.name="setResistanceExact";call.desc="(Luu;F)Luu;";call.itf=false;count++;
   }
   if(count!=1)return b;ClassWriter w=new ClassWriter(0);n.accept(w);return w.toByteArray();
  }catch(Exception e){Logger.warn("[IronFence] exact resistance patch rejected: "+e);return b;}
 }
}
