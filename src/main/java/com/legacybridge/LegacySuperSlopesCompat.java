package com.legacybridge;

import java.util.IdentityHashMap;
import java.util.HexFormat;
import java.security.MessageDigest;
import java.nio.file.Files;
import net.minecraft.core.block.Block;
import net.minecraft.core.item.ItemStack;

                                                                         
                                                                        
                                                                      
                                                                            
public final class LegacySuperSlopesCompat {
 private static final String MOD="kaevator_corners";
 private static final String ARCHIVE="0460d5d32fcd1e7b4decbc2f01cdef0625edf8b6c170c7e535a7cbfcebbcaa7d";
 private static final IdentityHashMap<LegacyModContainer,Boolean> verified=new IdentityHashMap<>();
 private static final IdentityHashMap<Object,Block<?>> checked=new IdentityHashMap<>();
 private LegacySuperSlopesCompat(){}
 private static boolean verified(LegacyModContainer c){
  var old=verified.get(c);if(old!=null)return old;boolean yes=false;
  try(var in=Files.newInputStream(c.jar.toPath())){
   var digest=MessageDigest.getInstance("SHA-256");byte[] b=new byte[8192];for(int n;(n=in.read(b))!=-1;)digest.update(b,0,n);
   yes=ARCHIVE.equals(HexFormat.of().formatHex(digest.digest()));
  }catch(Exception ignored){}
  verified.put(c,yes);return yes;
 }
 private static synchronized Block<?> resolve(Object shim){
  if(shim==null)return null;String name=shim.getClass().getName();
  String type=switch(name){case "BlockCorners_Kaevator"->"Corners";case "BlockIntCorners_Kaevator"->"IntCorners";case "BlockSlopes_Kaevator"->"Slopes";default->null;};
  if(type==null)return null;var cached=checked.get(shim);if(cached!=null)return cached;
  var p=LegacyContentRegistry.blockOf(shim);
  if(p==null||!p.registered||!MOD.equals(p.modId)||!(p.btaBlock instanceof Block<?> b)||b.asItem()==null)return null;
  for(var c:LegacyModManager.loaded()){
   if(!c.active()||!MOD.equals(c.id)||c.classLoader!=shim.getClass().getClassLoader()||!c.entryClasses.contains("mod_Kaevator_"+type)||!verified(c))continue;
   try{
    Class<?> mod=Class.forName("mod_Kaevator_"+type,false,c.classLoader);
    for(var f:mod.getFields()){
     String field=f.getName();if(!field.startsWith("BlockKaev")||!field.endsWith(type)||!java.lang.reflect.Modifier.isStatic(f.getModifiers())||f.get(null)!=shim)continue;
     Object item=mod.getField("Item"+field.substring("Block".length())).get(null);
     if(LegacyContentRegistry.originalBlockItem(b)!=item)continue;
     checked.put(shim,b);return b;
    }
   }catch(Exception|LinkageError ignored){}
  }
  return null;
 }
 public static ItemStack[] rotatedPick(Object shim,int meta){
  if(meta<0||meta>15)return null;var b=resolve(shim);
  return b==null?null:new ItemStack[]{new ItemStack(b,1,meta&12)};
 }
 public static boolean recipeWildcard(String mod,Object ingredient,ItemStack resolved){
  if(!MOD.equals(mod)||resolved==null)return false;var b=resolve(ingredient);return b!=null&&b.asItem()==resolved.getItem();
 }
}
