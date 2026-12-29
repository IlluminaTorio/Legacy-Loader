package com.legacybridge.bridge;
import com.legacybridge.*;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.item.Item;
import java.util.*;
import java.util.zip.*;
import java.security.*;
import java.io.*;



public final class LegacyClassicBuildCraftText {
 private static final String TYPE="buildcraft.builders.ItemTemplate";
 private static final String SHA="f01ab7237427afa615e32dfaf04850c3d5cb7a703a6d518b6ec2abd6c4301272";
 private static final String KEY="legacybridge.hardcoded.classicbuildcraft.template";
 private static final String DESCRIPTION="A numbered template for recording and rebuilding structures.";
 private static final Map<LegacyModContainer,Boolean> OWNERS=Collections.synchronizedMap(new WeakHashMap<>());
 private LegacyClassicBuildCraftText(){}
 private static boolean verified(LegacyModContainer owner){
   if(owner==null||!"buildcraftbuilders".equals(owner.id)||owner.jar==null)return false;
   return OWNERS.computeIfAbsent(owner,c->{
    try(ZipFile z=new ZipFile(c.jar)){
      var e=z.getEntry(TYPE.replace('.','/')+".class");if(e==null||e.getSize()<0||e.getSize()>65536)return false;
      try(var in=z.getInputStream(e)){return SHA.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(in.readAllBytes())));}
    }catch(IOException|GeneralSecurityException|RuntimeException ex){return false;}
   });
 }
 public static String templateName(ItemStack stack){
   if(stack==null||stack.getMetadata()<=0)return null;
   Item item=stack.getItem();if(item==null||!TYPE.equals(item.getClass().getName())||
       Item.getItem(item.id)!=item||!"buildcraftbuilders".equals(LegacyContentRegistry.ownerOfItem(item)))return null;
   LegacyModContainer c=BridgeRuntime.ownerOfClass(TYPE);
   if(c==null||c.classLoader!=item.getClass().getClassLoader()||!verified(c))return null;
   int id=stack.getMetadata();
   String format=LegacyContentRegistry.localizedExternalKey(KEY,"Template #%d");
   try{return String.format(Locale.ROOT,format,id);}catch(IllegalFormatException badPack){return "Template #"+id;}
 }

 public static String templateDescription(String mod,String cls,int meta,String fallback){
   if(meta<=0||!"buildcraftbuilders".equals(mod)||!TYPE.equals(cls)||
       !"A blank template for recording structures.".equals(fallback)||!verified(BridgeRuntime.ownerOfClass(TYPE)))return fallback;
   return LegacyContentRegistry.localizedExternalKey(KEY+".desc",DESCRIPTION);
 }
}
