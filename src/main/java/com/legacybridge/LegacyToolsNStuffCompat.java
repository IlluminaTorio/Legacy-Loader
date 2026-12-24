package com.legacybridge;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.zip.ZipFile;
import java.security.MessageDigest;
import javax.imageio.ImageIO;
                                                                          
                                                                       
                                                                        
public final class LegacyToolsNStuffCompat {
 private static final String SHA="0e65ecdcfbfadca07f10abfbfa67c066b1c9fefa542b6cb967df8702417158ae";
 private static final String BODY="ffd24fccd8cc69a50b61acfbce0701507d10ce3eb4a3ecce947d54d7b366eb1e";
 private static String hash(byte[] bytes)throws Exception{return java.util.HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));}
 private static byte[] read(ZipFile zip,String path)throws IOException{var e=zip.getEntry(path);if(e==null||e.getSize()>65536)return null;try(var in=zip.getInputStream(e)){return in.readNBytes(65537);}}
 public static BufferedImage missingIcon(LegacyModContainer mod,String target,String texture){
  if(mod==null||!"armor".equals(mod.id)||!"/gui/items.png".equals(target)||!"/tools/lapisBody.png".equals(texture))return null;
  try(ZipFile zip=new ZipFile(mod.jar)){
   byte[] cls=read(zip,"mod_Armor.class"),body=read(zip,"tools/rubyBody.png");
   if(cls==null||body==null||!SHA.equals(hash(cls))||!BODY.equals(hash(body))||zip.getEntry("tools/lapisBody.png")!=null)return null;
   var source=ImageIO.read(new ByteArrayInputStream(body));if(source==null||source.getWidth()!=16||source.getHeight()!=16)return null;
   var out=new BufferedImage(16,16,BufferedImage.TYPE_INT_ARGB);
   for(int y=0;y<16;y++)for(int x=0;x<16;x++){int pixel=source.getRGB(x,y);
    int recolour=switch(pixel){case 0xFFFF0000->0xFF070FFF;case 0xFFFF2C28->0xFF2348FF;case 0xFFFF2419->0xFF2119FF;case 0xFF7F0000->0xFF00137F;case 0xFFFFFFFF,0->pixel;default->throw new IOException("unexpected original chest pixel");};
    out.setRGB(x,y,recolour);
   }
   Logger.info("[toolsnstuff] reconstructed omitted chestplate icon from sibling geometry + original lapis palette");return out;
  }catch(Exception e){Logger.warn("[toolsnstuff] missing chestplate icon reconstruction refused: "+e);return null;}
 }
 private static final String ORE_SHA="13c3a09673bda0e15e921f6efdf6cd74c6e0f66780c03916ab7a29c1963fd956";
 private static volatile net.minecraft.core.block.Block<?> exactEmerald;
 private static volatile boolean checkedEmerald;
 public static boolean singleEmerald(net.minecraft.core.block.Block<?> target){
  if(!checkedEmerald){
   synchronized(LegacyToolsNStuffCompat.class){if(!checkedEmerald){
    var owner=BridgeRuntime.ownerOfClass("mod_Ore");
    if(owner!=null&&"armor".equals(owner.id))try(ZipFile zip=new ZipFile(owner.jar)){
     byte[] cls=read(zip,"mod_Ore.class");if(cls!=null&&ORE_SHA.equals(hash(cls))){
      var c=Class.forName("mod_Ore",false,owner.classLoader);var p=LegacyContentRegistry.blockOf(c.getField("emeraldOre").get(null));
      if(p!=null&&p.btaBlock instanceof net.minecraft.core.block.Block<?> b)exactEmerald=b;
     }
    }catch(Exception|LinkageError failure){Logger.warn("[toolsnstuff] single emerald check "+failure);}
    checkedEmerald=true;
   }}
  }
  return target!=null&&target==exactEmerald;
 }
 public static byte[] remapOriginal(byte[] bytes){
  var reader=new org.objectweb.asm.ClassReader(bytes);String type=reader.getClassName();
  String expected=switch(type){case "mod_Ore"->ORE_SHA;case "BlockGreenOre"->"b3f1ed51bb9b711d1f5979d88020f220ffa47d4e837fee32d9bbeee44cf55611";default->null;};
  if(expected==null)return bytes;try{if(!expected.equals(hash(bytes)))return bytes;}catch(Exception e){return bytes;}
  var c=new org.objectweb.asm.tree.ClassNode();reader.accept(c,0);
  int changed=0;
  if(type.equals("mod_Ore")){
   for(var m:c.methods)if(m.name.equals("<init>"))for(var i:m.instructions.toArray())if(i instanceof org.objectweb.asm.tree.FieldInsnNode f&&f.getOpcode()==org.objectweb.asm.Opcodes.GETSTATIC&&f.owner.equals("uu")&&f.name.equals("w")&&f.desc.equals("Luu;")){
    f.owner="mod_Ore";f.name="emeraldBlock";changed++;
   }
   if(changed!=1)return bytes;
  }else{
                                                                        
                                                                
   for(var m:c.methods)if(m.name.equals("a")&&m.desc.equals("(ILjava/util/Random;)I"))for(var i:m.instructions.toArray())if(i instanceof org.objectweb.asm.tree.FieldInsnNode f){
    if(f.getOpcode()==org.objectweb.asm.Opcodes.GETSTATIC&&f.owner.equals("mod_Ore")&&f.name.equals("emeraldOre")&&f.desc.equals("Luu;")){f.name="emerald";f.desc="Lgm;";changed++;}
    if(f.getOpcode()==org.objectweb.asm.Opcodes.GETFIELD&&f.name.equals("bn")&&f.desc.equals("I")){f.owner="gm";f.name="bf";changed++;}
   }
   if(changed!=2)return bytes;
  }
  var writer=new org.objectweb.asm.ClassWriter(0);c.accept(writer);return writer.toByteArray();
 }
}
