package com.legacybridge;

import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Set;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.zip.ZipFile;
import net.minecraft.core.block.Block;
import net.minecraft.core.item.Items;
import net.minecraft.core.item.tool.ItemToolPickaxe;




public final class LegacyOilCompat {
 private static final String ORIGINAL="d7519be51d009644aae38e841875525ced41d119ceeb17151ccfa8d0aaec6839";
 private static final String PICK="98df125f73f3496562ab3ebb9c289a6202952db3bc1c8c9bbbe795425e647d78";
 private static final String MOD="d58c00d55c82e32602694015d6d94294f298f41d3a25254dfbed369e99221caf";
 private static final String[] FIELDS={"fossilOil","plasticRed","plasticYellow","plasticBlue","plasticLightBlue","plasticGreen","plasticBrown","plasticOrange","plasticPurple","plasticGray","plasticPink","plasticLime","plasticMagenta","plasticLightGray","plasticCyan","plasticBlock"};
 private record Source(LegacyModContainer owner,Set<Block<?>> blocks){}
 private static volatile Source source;
 private static String hash(byte[] b)throws Exception{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b));}
 private static boolean hash(ZipFile zip,String path,String expected)throws Exception{var e=zip.getEntry(path);if(e==null)return false;try(var in=zip.getInputStream(e)){return expected.equals(hash(in.readAllBytes()));}}
 private static Source original(){
  var known=source;if(known!=null&&known.owner.active()&&LegacyModManager.loaded().contains(known.owner))return known;
  try{var owner=BridgeRuntime.ownerOfClass("mod_Oil");if(owner==null||!owner.active()||!"oil".equals(owner.id)||owner.jar==null)return null;
   if(!ORIGINAL.equals(hash(Files.readAllBytes(owner.jar.toPath()))))return null;
   try(var z=new ZipFile(owner.jar)){String root=owner.classRoot==null?"":owner.classRoot;if(!hash(z,root+"au.class",PICK)||!hash(z,root+"mod_Oil.class",MOD))return null;}
   var cls=Class.forName("mod_Oil",false,owner.classLoader);Set<Block<?>> blocks=Collections.newSetFromMap(new IdentityHashMap<>());
   for(String field:FIELDS){var shim=(net.minecraft.src.Block)cls.getField(field).get(null);var row=LegacyContentRegistry.blockOf(shim);if(row==null||!row.registered||!owner.id.equals(row.modId)||row.shimBlock!=shim||shim.getClass().getClassLoader()!=owner.classLoader||row.btaBlock!=shim.handle())return null;blocks.add(shim.handle());}
   if(blocks.size()!=16)return null;known=new Source(owner,blocks);source=known;Logger.info("[Oil] exact source iron-tier pickaxe requirement for 16 registered blocks");return known;
  }catch(Exception|LinkageError failure){return null;}
 }
 public static Boolean harvestDeclared(ItemToolPickaxe tool,Block<?> block){
  if(tool==null||block==null)return null;
  if(tool!=Items.TOOL_PICKAXE_WOOD&&tool!=Items.TOOL_PICKAXE_STONE&&tool!=Items.TOOL_PICKAXE_IRON&&tool!=Items.TOOL_PICKAXE_GOLD&&tool!=Items.TOOL_PICKAXE_DIAMOND)return null;
  if(!"oil".equals(block.namespaceId().namespace()))return null;var row=LegacyContentRegistry.blockOf(net.minecraft.src.Block.shimOf(block));if(row==null||!"oil".equals(row.modId))return null;
  var active=original();return active!=null&&active.blocks.contains(block)?tool.getMaterial().getMiningLevel()>=2:null;
 }
 public static boolean rejectsImproper(net.minecraft.src.Block shim){
  if(shim==null||!(shim.getClass().getClassLoader() instanceof LegacyClassLoader))return false;
  var block=shim.handle();if(block==null||!"oil".equals(block.namespaceId().namespace()))return false;
  var active=original();return active!=null&&active.blocks.contains(block);
 }
}
