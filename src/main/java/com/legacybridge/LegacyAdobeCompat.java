package com.legacybridge;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.IdentityHashMap;
import java.util.zip.ZipFile;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
                                                                           
                                                                                   
public final class LegacyAdobeCompat {
 private static final String ADOBE_MOD="118142d75b48d8a9bb38caff878a6967377c40c5ccfab4c979e33efaae1ec7b3";
 private static final String GREY_MOD="dd6fee912dee8e29fb7f24d0492de18e1a751d93ab0078065480c25de5bb09fa";
 private static final String ADOBE_BLOCK="f76435acf2e72d7aba6a284334b9160eae6ca4dc8c6e8e64b647c96dd93c2f8f";
 private static final String GREY_BLOCK="d8902c3e46793dae6022ae86dee9c134654b469b715d5d79024682335fb49337";
 private static final IdentityHashMap<Object,Boolean> originals=new IdentityHashMap<>();
 private LegacyAdobeCompat(){}
 private static String hash(byte[] b)throws Exception{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b));}
 private static boolean hash(ZipFile zip,String path,String expected)throws Exception{var e=zip.getEntry(path);if(e==null)return false;try(var in=zip.getInputStream(e)){return expected.equals(hash(in.readAllBytes()));}}
 private static String mod(String block){return switch(block){case "BlockAdobeBricks"->"mod_Adobe";case "BlockGreyBricks"->"mod_GreyBrick";default->null;};}
 private static String modHash(String block){return "BlockAdobeBricks".equals(block)?ADOBE_MOD:GREY_MOD;}
 private static String blockHash(String block){return "BlockAdobeBricks".equals(block)?ADOBE_BLOCK:GREY_BLOCK;}
 private static float resistance(String block){return "BlockAdobeBricks".equals(block)?5f:10f;}
 private static String field(String block){return "BlockAdobeBricks".equals(block)?"AdobeBricks":"GreyBricks";}
 private static boolean ownerId(String id,String name){return "adobe".equals(id)||("greybrick".equals(id)&&"BlockGreyBricks".equals(name));}
 private static boolean source(LegacyModContainer c,Object shim){if(c==null||shim==null||!ownerId(c.id,shim.getClass().getName())||c.classLoader!=shim.getClass().getClassLoader())return false;String name=shim.getClass().getName(),entry=mod(name);if(entry==null)return false;
  try(var zip=new ZipFile(c.jar)){String root=c.classRoot==null?"":c.classRoot;return hash(zip,root+entry+".class",modHash(name))&&hash(zip,root+name+".class",blockHash(name));}catch(Exception|LinkageError ignored){return false;}
 }
 public static synchronized boolean exactBrickBlock(Object shim){
  if(shim==null||mod(shim.getClass().getName())==null)return false;if(originals.containsKey(shim))return true;
  var p=LegacyContentRegistry.blockOf(shim);if(p==null||!p.registered||!ownerId(p.modId,shim.getClass().getName()))return false;
  for(var c:LegacyModManager.loaded())if(c.active()&&source(c,shim))try{if(Class.forName(mod(shim.getClass().getName()),false,c.classLoader).getField(field(shim.getClass().getName())).get(null)==shim){originals.put(shim,true);return true;}}catch(Exception|LinkageError ignored){}
  return false;
 }
 public static net.minecraft.src.Block setResistanceExact(net.minecraft.src.Block shim,float value){
  shim.setResistance(value);String name=shim.getClass().getName();if(mod(name)==null||value!=resistance(name))return shim;
  var c=BridgeRuntime.owner(shim.getClass().getClassLoader());
  if(!source(c,shim)){Logger.warn("[Adobe] exact resistance source check failed "+name+" owner="+(c==null?"null":c.id+" classloader="+(c.classLoader==shim.getClass().getClassLoader())+" entries="+c.entryClasses));return shim;}
  Logger.info("[Adobe] exact source raw resistance "+name+"="+(value*3));
  synchronized(LegacyAdobeCompat.class){originals.put(shim,true);}
  var nativeBlock=shim.lb$handleBlock();if(nativeBlock!=null)nativeBlock.withBlastResistance(value);return shim;
 }
 public static byte[] remapOriginal(byte[] b){
  ClassReader r=new ClassReader(b);String name=r.getClassName();String expected=switch(name){case "mod_Adobe"->ADOBE_MOD;case "mod_GreyBrick"->GREY_MOD;default->null;};if(expected==null)return b;
  try{if(!expected.equals(hash(b)))return b;}catch(Exception e){return b;}
  float value=name.equals("mod_Adobe")?5f:10f;
  ClassNode c=new ClassNode();r.accept(c,0);int count=0;
  for(MethodNode m:c.methods)if(m.name.equals("<clinit>")&&m.desc.equals("()V"))for(var i:m.instructions.toArray())if(i instanceof MethodInsnNode call&&call.getOpcode()==Opcodes.INVOKEVIRTUAL&&call.owner.equals("uu")&&call.name.equals("b")&&call.desc.equals("(F)Luu;")){
   var prior=call.getPrevious();while(prior!=null&&prior.getOpcode()<0)prior=prior.getPrevious();if(!(prior instanceof LdcInsnNode x)||!(x.cst instanceof Float v)||v!=value)continue;
   call.setOpcode(Opcodes.INVOKESTATIC);call.owner="com/legacybridge/LegacyAdobeCompat";call.name="setResistanceExact";call.desc="(Luu;F)Luu;";call.itf=false;count++;
  }
  if(count!=1)return b;ClassWriter out=new ClassWriter(0);c.accept(out);Logger.info("[Adobe] exact original "+name+" resistance source argument "+value);return out.toByteArray();
 }
}
