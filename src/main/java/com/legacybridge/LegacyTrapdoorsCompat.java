package com.legacybridge;
import java.util.IdentityHashMap;
import java.util.HexFormat;
import java.security.MessageDigest;
import java.util.zip.ZipFile;
import java.lang.reflect.Method;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePosc;

                                                                         
                                                                        
                                                                      
public final class LegacyTrapdoorsCompat {
 private static final IdentityHashMap<Object,Method> originals=new IdentityHashMap<>();
 private LegacyTrapdoorsCompat(){}
 private static boolean hash(ZipFile zip,String path,String expected)throws Exception {
  var e=zip.getEntry(path);if(e==null)return false;
  try(var in=zip.getInputStream(e)){return expected.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(in.readAllBytes())));}
 }
 private static synchronized Method method(Object block){
  var m=originals.get(block);if(m!=null)return m;
  var type=block.getClass();String name=type.getName();
  String sha=switch(name){case "BlockIronTrapdoor"->"35bfc721dc964fbf5387ec36bd780fb54c58e0ed3325bd17cdd2a45c4c271ad2";
   case "BlockObsidianTrapdoor"->"2a4ea862b5279493519c719f83e352e6cf0fc382e7467362ad9e344e2d7fa071";default->null;};
  if(sha==null)return null;
  var pending=LegacyContentRegistry.blockOf(block);if(pending==null||!pending.registered)return null;
  for(var c:LegacyModManager.loaded()){
   if(!c.active()||!c.entryClasses.contains("mod_Trapdoors")||c.classLoader!=type.getClassLoader()||!c.id.equals(pending.modId))continue;
   try(var zip=new ZipFile(c.jar)){
    String root=c.classRoot==null?"":c.classRoot;
    if(!hash(zip,root+"mod_Trapdoors.class","72dd2e9f35571519399d452f66a0c48fe4ce1fc77e3729bbcacc4832bdb02054")||!hash(zip,root+name+".class",sha))continue;
    for(Object instance:c.baseMods){
      if(!"mod_Trapdoors".equals(instance.getClass().getName()))continue;
      if(instance.getClass().getField(name.equals("BlockIronTrapdoor")?"ironTrapdoor":"obsidianTrapdoor").get(instance)!=block)continue;
      m=type.getMethod("onPoweredBlockChange",World.class,int.class,int.class,int.class,boolean.class);
      originals.put(block,m);return m;
    }
   }catch(Exception|LinkageError ignored){}
  }
  return null;
 }
 public static boolean dropDamageZero(Object block){
  if(block==null)return false;
  String name=block.getClass().getName();
  return ("BlockIronTrapdoor".equals(name)||"BlockObsidianTrapdoor".equals(name))&&method(block)!=null;
 }
 public static void update(Object block,World world,TilePosc pos){
  if(block==null||world==null||world.isClientSide)return;
  String name=block.getClass().getName();if(!"BlockIronTrapdoor".equals(name)&&!"BlockObsidianTrapdoor".equals(name))return;
  Method m=method(block);if(m==null)return;
  var pending=LegacyContentRegistry.blockOf(block);
  if(pending==null||pending.btaBlock!=world.getBlockType(pos))return;
  boolean powered=world.hasNeighborSignal(pos),opened=(world.getBlockData(pos)&4)!=0;
  if(powered==opened)return;
  try{m.invoke(block,world,pos.x(),pos.y(),pos.z(),powered);}
  catch(ReflectiveOperationException|LinkageError e){Logger.warn("[trapdoors] original powered callback failed: "+e);}
 }
}
