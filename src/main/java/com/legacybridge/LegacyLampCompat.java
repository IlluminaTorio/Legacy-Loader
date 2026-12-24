package com.legacybridge;

import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.IdentityHashMap;
import java.util.Set;
import java.util.Map;
import java.nio.file.Files;
import java.util.zip.ZipFile;
import org.joml.primitives.AABBd;
import org.joml.primitives.AABBdc;

                                                                                
                                                                              
                                                                              
                                                                             
public final class LegacyLampCompat {
 private static final Set<String> ARCHIVES=Set.of("687c7b1183fe50747810781611e3ce3b87475cbaab172a7e7aa31a28634c567d","a13a2844a372cfc516850b76ec5e0495ed4be1c61d0aece55a43fe2ddd23fd58");
 private static final Map<String,String> CLASSES=Map.of("mod_Lamp","b7a1e6b36f1fa84715ee9ec9194188691c6b460ed3deb82b06686ab3a04711d8","BlockLampTorch","a6814b181fcc1074d8b7a3ac31e07d7e3dc5ddd950477853200f2df261f0aa94","BlockLampUp","72be43852ed5bd724bf248ee99b969afffa2227081b973a4a8bba2db8c50477c");
 private static final IdentityHashMap<LegacyModContainer,Boolean> verified=new IdentityHashMap<>();
 private static final IdentityHashMap<Object,Integer> exact=new IdentityHashMap<>();
 private LegacyLampCompat(){}
 private static String hash(byte[] bytes)throws Exception{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));}
 private static boolean original(LegacyModContainer c){if(c==null||!"lamp".equals(c.id))return false;var prior=verified.get(c);if(prior!=null)return prior;boolean result=false;try(var zip=new ZipFile(c.jar)){if(ARCHIVES.contains(hash(Files.readAllBytes(c.jar.toPath())))){result=true;for(var e:CLASSES.entrySet()){var ent=zip.getEntry((c.classRoot==null?"":c.classRoot)+e.getKey()+".class");if(ent==null){result=false;break;}try(var in=zip.getInputStream(ent)){if(!e.getValue().equals(hash(in.readAllBytes()))){result=false;break;}}}}}catch(Exception ignored){}verified.put(c,result);return result;}
                                                          
 public static synchronized int kind(Object shim){if(shim==null)return 0;String name=shim.getClass().getName();int type="BlockLampTorch".equals(name)?1:"BlockLampUp".equals(name)?2:0;if(type==0)return 0;Integer prior=exact.get(shim);if(prior!=null)return prior;var p=LegacyContentRegistry.blockOf(shim);if(p==null||!p.registered||!"lamp".equals(p.modId))return 0;var c=BridgeRuntime.owner(shim.getClass().getClassLoader());if(!original(c)||c.classLoader!=shim.getClass().getClassLoader())return 0;try{Object field=Class.forName("mod_Lamp",false,c.classLoader).getField(type==1?"lamp":"lampUp").get(null);if(field!=shim)return 0;exact.put(shim,type);return type;}catch(Throwable ignored){return 0;}}
 public static AABBdc bounds(int kind,int data){float f=.15f;return switch(data&7){case 1->new AABBd(0,.2f,.5f-f,f*2,.8f,.5f+f);case 2->new AABBd(1-f*2,.2f,.5f-f,1,.8f,.5f+f);case 3->new AABBd(.5f-f,.2f,0,.5f+f,.8f,f*2);case 4->new AABBd(.5f-f,.2f,1-f*2,.5f+f,.8f,1);default->new AABBd(0,kind==2?.25:0,0,1,1,1);};}
}
