package com.legacybridge;
import java.security.MessageDigest;
import java.lang.invoke.MethodHandles;
import java.util.*;
import java.util.zip.ZipFile;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
                                                                                 
                            
public final class LegacyIronCraftCompat{
 private static final String MOD_HASH="663e53d13fa4480648c5034fda11a682a4e213f002594e52228dc544a9ab3c3d";
 private static final String BLOCK_HASH="2b31168c1325c18e3129a6231bef9ebe00a0b5109dd50c29929f4df7169098e6";
 private static final IdentityHashMap<LegacyModContainer,Boolean> exactArchives=new IdentityHashMap<>();
 private static final IdentityHashMap<Object,Boolean> lamps=new IdentityHashMap<>();
 private static String hash(byte[] b)throws Exception{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b));}
 private static boolean hash(ZipFile zip,String name,String expected)throws Exception{var e=zip.getEntry(name);if(e==null)return false;try(var in=zip.getInputStream(e)){return expected.equals(hash(in.readAllBytes()));}}
 private static String root(LegacyModContainer c){return c.classRoot==null?"":c.classRoot;}
 private static synchronized boolean original(LegacyModContainer c){
  if(c==null||!"ironbars".equals(c.id))return false;
  if(exactArchives.containsKey(c))return true;
  try(var zip=new ZipFile(c.jar)){if(!hash(zip,root(c)+"mod_IronBars.class",MOD_HASH))return false;exactArchives.put(c,true);return true;}catch(Exception e){return false;}
 }
 public static synchronized boolean exactLamp(Object shim){
  if(shim==null||!"BlockLamp".equals(shim.getClass().getName()))return false;
  if(lamps.containsKey(shim))return true;
  var p=LegacyContentRegistry.blockOf(shim);if(p==null||!p.registered||!"ironbars".equals(p.modId))return false;
  for(var c:LegacyModManager.loaded())if(c.active()&&original(c)&&c.entryClasses.contains("mod_IronBars")&&c.classLoader==shim.getClass().getClassLoader()){
   try(var zip=new ZipFile(c.jar)){
    if(!hash(zip,root(c)+"BlockLamp.class",BLOCK_HASH))continue;
    Class<?> mod=Class.forName("mod_IronBars",false,c.classLoader);
    if(MethodHandles.publicLookup().findStaticGetter(mod,"lamp",net.minecraft.src.Block.class).invoke()!=shim)continue;
    lamps.put(shim,true);return true;
   }catch(Throwable ignored){}
  }
  return false;
 }
                                                                              
 public static net.minecraft.src.Block setResistanceExact(net.minecraft.src.Block shim,float value){
  shim.setResistance(value);if(!"BlockLamp".equals(shim.getClass().getName())||value!=1f)return shim;
  var c=BridgeRuntime.owner(shim.getClass().getClassLoader());if(!original(c)||c.classLoader!=shim.getClass().getClassLoader())return shim;
  try(var zip=new ZipFile(c.jar)){
   if(!hash(zip,root(c)+"BlockLamp.class",BLOCK_HASH))return shim;
   synchronized(LegacyIronCraftCompat.class){lamps.put(shim,true);}
   var nativeBlock=shim.lb$handleBlock();if(nativeBlock!=null)nativeBlock.withBlastResistance(value);
  }catch(Exception|LinkageError ignored){}
  return shim;
 }
 public static byte[] remapOriginal(byte[] b){
  ClassReader r=new ClassReader(b);if(!"mod_IronBars".equals(r.getClassName()))return b;
  try{if(!MOD_HASH.equals(hash(b)))return b;ClassNode n=new ClassNode();r.accept(n,0);int count=0;
   for(MethodNode m:n.methods)if(m.name.equals("<clinit>")&&m.desc.equals("()V"))for(AbstractInsnNode ins=m.instructions.getFirst();ins!=null;ins=ins.getNext()){
    if(!(ins instanceof MethodInsnNode call)||call.getOpcode()!=Opcodes.INVOKEVIRTUAL||!call.owner.equals("uu")||!call.name.equals("b")||!call.desc.equals("(F)Luu;"))continue;
    AbstractInsnNode prior=call.getPrevious();while(prior!=null&&prior.getOpcode()<0)prior=prior.getPrevious();
    if(prior==null||prior.getOpcode()!=Opcodes.FCONST_1)continue;
    call.setOpcode(Opcodes.INVOKESTATIC);call.owner="com/legacybridge/LegacyIronCraftCompat";call.name="setResistanceExact";call.desc="(Luu;F)Luu;";call.itf=false;count++;
   }
   if(count!=1)return b;ClassWriter w=new ClassWriter(0);n.accept(w);return w.toByteArray();
  }catch(Exception e){Logger.warn("[IronCraft] exact resistance patch rejected: "+e);return b;}
 }
}
