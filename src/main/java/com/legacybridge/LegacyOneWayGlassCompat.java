package com.legacybridge;

import java.security.MessageDigest;
import java.util.*;
import java.util.zip.ZipFile;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

                                                                          
                                                                               
public final class LegacyOneWayGlassCompat {
 private static final String MOD="20c7ded2518cdcfbcd9a184166399b1101fb1341f51202e6593da758396b009b";
 private static final Map<String,String> BLOCKS=Map.of(
    "BlockOneWayGlass_wood","6ac298d5dce4b6b8bdba9db17021e5b3c4792638326237d974ff09e57f41a29c",
    "BlockOneWayGlass_stone","31c2f44d5dab1d4119c295402453f4c120e5ac6af38790ce9bff640cada04fcb",
    "BlockOneWayGlass_cobblestone","b723735dedf87755f418b13ed5f478135711f6803dfd6a1402b4f5e48502c084");
 private static final IdentityHashMap<LegacyModContainer,Boolean> CHECKED=new IdentityHashMap<>();
 private static final IdentityHashMap<Object,Boolean> OWNED=new IdentityHashMap<>();
 private static String hash(byte[] b)throws Exception{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b));}
 private static boolean hash(ZipFile z,String n,String expected)throws Exception{var e=z.getEntry(n);return e!=null&&expected.equals(hash(LegacyArchiveLayout.readClass(z,e)));}
 private static synchronized boolean original(LegacyModContainer c){
  if(c==null||!"onewayglass".equals(c.id))return false;
  if(CHECKED.containsKey(c))return CHECKED.get(c);
  boolean exact=false;String root=c.classRoot==null?"":c.classRoot;
  try(var z=new ZipFile(c.jar)){exact=hash(z,root+"mod_OneWayGlass.class",MOD);for(var e:BLOCKS.entrySet())exact&=hash(z,root+e.getKey()+".class",e.getValue());}catch(Exception ignored){}
  CHECKED.put(c,exact);return exact;
 }
 public static synchronized boolean exactBlock(Object shim){
  if(shim==null||!BLOCKS.containsKey(shim.getClass().getName()))return false;
  if(OWNED.containsKey(shim))return true;
  var c=BridgeRuntime.owner(shim.getClass().getClassLoader());
  if(!original(c)||c.classLoader!=shim.getClass().getClassLoader())return false;
  OWNED.put(shim,true);return true;
 }
 public static net.minecraft.src.Block setResistanceExact(net.minecraft.src.Block shim,float value){
  shim.setResistance(value);
  if(value==10f&&exactBlock(shim)){var nativeBlock=shim.lb$handleBlock();if(nativeBlock!=null)nativeBlock.withBlastResistance(value);}
  return shim;
 }
 public static byte[] remapOriginal(byte[] b){
  ClassReader r=new ClassReader(b);if(!"mod_OneWayGlass".equals(r.getClassName()))return b;
  try{
   if(!MOD.equals(hash(b)))return b;ClassNode n=new ClassNode();r.accept(n,0);int count=0;
   for(MethodNode m:n.methods)if(m.name.equals("<clinit>")&&m.desc.equals("()V"))for(AbstractInsnNode ins=m.instructions.getFirst();ins!=null;ins=ins.getNext()){
     if(!(ins instanceof MethodInsnNode call)||call.getOpcode()!=Opcodes.INVOKEVIRTUAL||!call.owner.equals("uu")||!call.name.equals("b")||!call.desc.equals("(F)Luu;"))continue;
     AbstractInsnNode prior=call.getPrevious();while(prior!=null&&prior.getOpcode()<0)prior=prior.getPrevious();
     if(!(prior instanceof LdcInsnNode x)||!(x.cst instanceof Float v)||v!=10f)continue;
     call.setOpcode(Opcodes.INVOKESTATIC);call.owner="com/legacybridge/LegacyOneWayGlassCompat";call.name="setResistanceExact";call.desc="(Luu;F)Luu;";call.itf=false;count++;
   }
   if(count!=3)return b;ClassWriter out=new ClassWriter(0);n.accept(out);return out.toByteArray();
  }catch(Exception e){Logger.warn("[OneWayGlass] exact source resistance remap rejected: "+e);return b;}
 }
}
