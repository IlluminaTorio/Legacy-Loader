package com.legacybridge;

import java.util.IdentityHashMap;
import java.util.HexFormat;
import java.security.MessageDigest;
import java.util.zip.ZipFile;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.block.Block;

                                                                               
                                                                          
                                                                             
                                                                       
public final class LegacyFancyPackCompat {
 private record Group(Block<?> base,int offset){}
 private static final IdentityHashMap<Object,Group> groups=new IdentityHashMap<>();
 private LegacyFancyPackCompat(){}
 private static boolean hash(ZipFile zip,String path,String expected)throws Exception {
  var entry=zip.getEntry(path);if(entry==null)return false;
  try(var in=zip.getInputStream(entry)){return expected.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(in.readAllBytes())));}
 }
 private static synchronized Group resolve(Object shim){
  var cached=groups.get(shim);if(cached!=null)return cached;
  var pending=LegacyContentRegistry.blockOf(shim);
  if(pending==null||!pending.registered||!"BlockFurnitureRotate".equals(shim.getClass().getName()))return null;
  for(var c:LegacyModManager.loaded()){
   if(!c.active()||!c.entryClasses.contains("mod_FancyPack")||c.classLoader!=shim.getClass().getClassLoader()||!c.id.equals(pending.modId))continue;
   try(var zip=new ZipFile(c.jar)){
    String root=c.classRoot==null?"":c.classRoot;
    if(!hash(zip,root+"mod_FancyPack.class","30dd0b8f7d8602bf170b8bb6a0b437aebb5ea243ea2167e42e2cc2a87d192f81")
    ||!hash(zip,root+"BlockFurnitureRotate.class","bb019d101466cb4123d725648ef51a6957425767062e530fb3c0a05250387595")
    ||!hash(zip,root+"ItemDecRot.class","f32c1e015b0e7905ef927e0dc06650c5a37a215e8d38ce985d1fb0a7895deb98"))continue;
    Class<?> mod=Class.forName("mod_FancyPack",false,c.classLoader);
    for(String type:new String[]{"Chair","Wall"}){
     Object first=mod.getField("Block"+type).get(null);
     var base=LegacyContentRegistry.blockOf(first);
     if(base==null||!base.registered||!c.id.equals(base.modId)||!(base.btaBlock instanceof Block<?> b)||b.asItem()==null)continue;
     Object item=mod.getField("Item"+type).get(null);
     if(LegacyContentRegistry.originalBlockItem(b)!=item)continue;
     for(int i=0;i<4;i++){Object part=mod.getField("Block"+type+(i==0?"":Integer.toString(i+1))).get(null);
      var registered=LegacyContentRegistry.blockOf(part);
      if(registered!=null&&registered.registered&&c.id.equals(registered.modId))groups.put(part,new Group(b,i*4));}
    }
    return groups.get(shim);
   }catch(Exception|LinkageError ignored){}
  }
  return null;
 }
 public static ItemStack[] rotatedPick(Object shim,int meta){
  if(meta<0||meta>15||shim==null||!"BlockFurnitureRotate".equals(shim.getClass().getName()))return null;
  var g=resolve(shim);
  return g==null?null:new ItemStack[]{new ItemStack(g.base(),1,g.offset()+((meta>>2)&3))};
 }
}
