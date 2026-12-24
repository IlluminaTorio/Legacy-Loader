package com.legacybridge;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import javax.imageio.ImageIO;
                                                                        
                                                                       
                                                                        
public final class LegacyOldStorageCompat{
 private static boolean active;
 public static boolean active(){return active;}
 public static void writeAssets(Path assets){
  for(var c:LegacyModManager.loaded())for(var m:c.baseMods)if(m.getClass().getName().equals("mod_OldStorageBlocks"))try{
   if(c.jar==null||!"44c16cc77099a961c53ad9ac1348f2a5ea6b92dc4cd05ca6cf0071e985c7b5a1".equals(LegacyArchiveCache.fingerprint(c.jar.toPath())))continue;
   var dir=assets.resolve("legacybridge/textures/block");Files.createDirectories(dir);
   BufferedImage sheet;try(var in=LegacyOldStorageCompat.class.getResourceAsStream("/b173assets/terrain.png")){if(in==null)throw new IllegalStateException("missing original stock Beta atlas");sheet=ImageIO.read(in);}
   String[] names={"steel","gold","diamond"};for(int i=0;i<names.length;i++){
    String n=names[i];int tile=22+i;var top=sheet.getSubimage((tile%16)*16,(tile/16)*16,16,16);ImageIO.write(top,"png",dir.resolve("oldstorage_"+n+"_top.png").toFile());
    for(String face:new String[]{"Side","Bottom"}){var image=LegacyTextureBridge.loadImage(c,null,"oldStorageBlocks/"+n+face+".png",false);if(image==null)throw new IllegalStateException("missing original storage "+n+face);ImageIO.write(image,"png",dir.resolve("oldstorage_"+n+"_"+face.toLowerCase(java.util.Locale.ROOT)+".png").toFile());}
   }
   active=true;Logger.info("[OldStorageBlocks] six original authored faces and three exact Beta tops");return;
  }catch(Exception e){Logger.warn("[OldStorageBlocks] original assets "+e);}
 }
}
