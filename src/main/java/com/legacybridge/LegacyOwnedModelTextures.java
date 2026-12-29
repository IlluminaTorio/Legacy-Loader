package com.legacybridge;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.*;
import javax.imageio.ImageIO;

public final class LegacyOwnedModelTextures{
 private LegacyOwnedModelTextures(){}
 private static final Map<String,Map<String,String>> ICONS=new HashMap<>();
 private static final Map<String,BufferedImage> sheets=new HashMap<>();
 public static boolean has(String namespace){return ICONS.containsKey(namespace);}
 public static String iconId(String namespace,String path){var m=ICONS.get(namespace);return m==null||path==null?null:m.get(path.startsWith("/")?path:"/"+path);}
 static void prepare(){
  ICONS.clear();sheets.clear();
  Set<String> wanted=new HashSet<>();
  for(var p:LegacyContentRegistry.blocks())if(p.registered&&p.shimBlock instanceof net.minecraft.src.Block b){
   var o=BridgeRuntime.ownerOfClass(b.getClass().getName());if(o!=null&&o.future!=null&&p.modId.equals(o.id)){
    int id=b.getRenderType();if(LegacyShapeRegistry.isCustomModelId(id)&&LegacyShapeRegistry.customModelItem3D(id))wanted.add(o.id);}}
  for(var owner:LegacyModManager.loaded())if(owner.future!=null&&wanted.contains(owner.id)){
   try(var z=new java.util.zip.ZipFile(owner.future.original().toFile())){
    boolean protocol=false;
    for(var e:Collections.list(z.entries()))if(e.getName().endsWith(".class")&&!e.isDirectory())try(var in=z.getInputStream(e)){
      var node=new org.objectweb.asm.tree.ClassNode();
      new org.objectweb.asm.ClassReader(in).accept(node,org.objectweb.asm.ClassReader.SKIP_DEBUG|org.objectweb.asm.ClassReader.SKIP_FRAMES);
      if(node.methods.stream().anyMatch(m->m.name.equals("inventoryRender")&&m.desc.equals("(DDDFF)V"))){protocol=true;break;}
    }
    if(!protocol)continue;
    var paths=new LinkedHashMap<String,String>();
    for(var e:Collections.list(z.entries()))if(!e.isDirectory()&&e.getName().endsWith(".png")&&e.getSize()>24&&e.getSize()<1048576){
     String name=e.getName();if(name.startsWith("/")||name.contains(".."))continue;
     try(var in=z.getInputStream(e)){byte[] header=in.readNBytes(24);if(header.length!=24)continue;var b=java.nio.ByteBuffer.wrap(header);
      int width=b.getInt(16),height=b.getInt(20);if(width!=height*2||width<32||width>512)continue;}
     String full="/"+name;
     BufferedImage img=BridgeRuntime.textures().loadImageForModStrict(owner.id,full);
     if(img==null)continue;
     String hash=java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(full.getBytes(java.nio.charset.StandardCharsets.UTF_8))).substring(0,20);
     String key=owner.id+":block/legacy_owned_model_"+hash;
     sheets.put(key,img);paths.put(full,key);
    }
    if(!paths.isEmpty())ICONS.put(owner.id,Map.copyOf(paths));
   }catch(Exception|LinkageError failure){Logger.warn("[future model art] "+owner.id+": "+failure);}
  }
 }
 static Map<Integer,BufferedImage> preview(String namespace,net.minecraft.src.Block block){
  if(!has(namespace))return Map.of();
  return com.legacybridge.client.FutureModelIcons.bake(namespace,block,sheets);
 }
 public static int export(File root){
  int n=0;
  try{
   for(var entry:sheets.entrySet()){
    String key=entry.getKey();File path=new File(root,key.replace(":","/textures/")+".png");path.getParentFile().mkdirs();
    try{if(!path.exists()&&ImageIO.write(entry.getValue(),"png",path))n++;}
    catch(IOException failure){Logger.warn("[future model art] "+key+": "+failure);}
   }
   return n;
  }finally{sheets.clear();}
 }
}
