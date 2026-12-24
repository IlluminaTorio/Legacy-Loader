package com.legacybridge;
import java.nio.file.Files;import java.security.MessageDigest;import java.util.HexFormat;import java.util.IdentityHashMap;import java.util.Map;import java.util.zip.ZipFile;
                                                                          
                                                                           
                                                                             
public final class LegacyLightSensorCompat {
 private static final String ORIGINAL="beec0f097828ef8d02ebcd8a9fb5bc0502858f16e3cb4c12147b10b603ce75b3";
 private static final Map<String,String> CLASSES=Map.of("mod_LightSensor","29577172345cd5832136f6f2f49c25e914320911244808ff298dd7269d605d77","BlockLightSensor","46df1fb2faa914393e02b7740987bda85e3a26218158cbb3cbc9573edd0b9c8c");
 private static final IdentityHashMap<LegacyModContainer,Boolean> verified=new IdentityHashMap<>();private static final IdentityHashMap<Object,Boolean> exactBlocks=new IdentityHashMap<>();private LegacyLightSensorCompat(){}
 private static String hash(byte[] bytes)throws Exception{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));}
 private static synchronized boolean original(LegacyModContainer c){if(c==null||!"lightsensor".equals(c.id))return false;var prior=verified.get(c);if(prior!=null)return prior;boolean result=false;try(var zip=new ZipFile(c.jar)){if(Files.size(c.jar.toPath())==2537&&ORIGINAL.equals(hash(Files.readAllBytes(c.jar.toPath())))){result=true;for(var e:CLASSES.entrySet()){var ent=zip.getEntry((c.classRoot==null?"":c.classRoot)+e.getKey()+".class");if(ent==null){result=false;break;}try(var in=zip.getInputStream(ent)){if(!e.getValue().equals(hash(in.readAllBytes()))){result=false;break;}}}}}catch(Exception ignored){}verified.put(c,result);return result;}
 public static synchronized boolean exactBlock(Object shim){if(shim==null||!"BlockLightSensor".equals(shim.getClass().getName()))return false;if(exactBlocks.containsKey(shim))return true;var p=LegacyContentRegistry.blockOf(shim);if(p==null||!p.registered||!"lightsensor".equals(p.modId))return false;var c=BridgeRuntime.owner(shim.getClass().getClassLoader());if(!original(c)||c.classLoader!=shim.getClass().getClassLoader())return false;try{Object field=Class.forName("mod_LightSensor",false,c.classLoader).getField("lightsensor").get(null);if(field!=shim)return false;exactBlocks.put(shim,true);return true;}catch(Throwable ignored){return false;}}
}
