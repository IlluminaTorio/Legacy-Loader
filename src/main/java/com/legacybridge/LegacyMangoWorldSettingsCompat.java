package com.legacybridge;

import java.nio.file.*;
import java.util.*;
import java.util.zip.ZipFile;
import java.security.MessageDigest;
import net.minecraft.core.world.World;




public final class LegacyMangoWorldSettingsCompat {
 private static volatile boolean active;
 private static final Map<Path,Properties> cache=new HashMap<>();
 private LegacyMangoWorldSettingsCompat(){}
 public static boolean activate(LegacyModContainer c){
  if(c==null||c.jar==null||!"worldgeneratoroverrides".equals(c.id))return false;
  try(var z=new ZipFile(c.jar)){
   if(!exact(z,"mod_WorldSettings.class","d69234b7f42b1e5c6029a5a3fd18976bb07e545c792a5a90fdef32375a8e7dd8")||
      !exact(z,"mod_WorldGeneratorOverrides.class","ababd78823efa65ec5bb5459ca91128ca5f16d179115c95be6e2eb36e40a5197")||
      !exact(z,"MangoWorldSettings.class","f375ac2e8f11b7a999286b483bdb9efc18180fde29ea2f00532dee4a3d8b1c1f"))return false;
   active=true;c.version="1.0.2 (Mango native world settings)";
   c.skipped.put("old WorldSettings UI","Native BTA world types and per-world mango-worldgen.properties, no LWJGL2 or Java 6 private reflection");
   Logger.info("[Mango WorldSettings] source-specific per-world generation controls installed; default all original generation enabled");
   return true;
  }catch(Exception|LinkageError err){return false;}
 }
 private static boolean exact(ZipFile z,String name,String sha)throws Exception{
  var e=z.getEntry(name);return e!=null&&sha.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(LegacyArchiveLayout.readClass(z,e))));
 }
 private static Properties defaults(){
  var p=new Properties();
  for(Object mod:BridgeRuntime.REGISTERED_MODS){
   if(mod==null)continue;
   try{for(var m:mod.getClass().getDeclaredMethods()){
    if(m.getName().equals("GenerateSurface"))p.setProperty("surface."+mod.getClass().getName(),"true");
    if(m.getName().equals("GenerateNether"))p.setProperty("nether."+mod.getClass().getName(),"true");
   }}catch(LinkageError|RuntimeException ex){ }
  }
  return p;
 }
 public static synchronized boolean enabled(World w,Object mod,boolean nether){
  if(!active||w==null||mod==null)return true;
  try{
   var data=w.getLevelStorage().getDataFile("mango-worldgen");
   if(data==null)return true;
   Path file=data.toPath().toAbsolutePath().normalize().resolveSibling("mango-worldgen.properties");
   Properties p=cache.get(file);
   if(p==null){
    p=defaults();boolean exists=Files.isRegularFile(file);
    if(exists)try(var in=Files.newBufferedReader(file)){p.load(in);}
    else{
     Files.createDirectories(file.getParent());
     try(var out=Files.newBufferedWriter(file,StandardOpenOption.CREATE_NEW)){p.store(out,"MangoPack per-world generation toggles. All original generators are enabled by default. Change only with this world closed.");}
    }
    cache.put(file,p);
   }
   String value=p.getProperty((nether?"nether.":"surface.")+mod.getClass().getName(),"true");
   return !"false".equalsIgnoreCase(value.trim());
  }catch(Exception|LinkageError ex){return true;}
 }
}
