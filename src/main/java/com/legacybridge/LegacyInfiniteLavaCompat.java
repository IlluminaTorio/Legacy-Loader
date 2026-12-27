package com.legacybridge;

import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.HexFormat;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.core.world.pos.TilePosc;





public final class LegacyInfiniteLavaCompat {
 private static final String ORIGINAL="8eb8657403c8830a00bc69be48ffa1a1c3538442e6fe27fabb0b0b4ec15bca2e";
 private static volatile boolean enabled;
 private LegacyInfiniteLavaCompat(){}
 public static boolean activate(LegacyModContainer c){
  if(c==null||!"jarmod".equals(c.kind)||c.jar==null)return false;
  try{if(Files.size(c.jar.toPath())!=4247||!ORIGINAL.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(c.jar.toPath())))))return false;
   if(c.displayName==null)c.displayName="arms' Infinite Lava Source";
   if(c.description==null)c.description="Creates new lava sources between two existing ones on solid ground.";
   if(c.version==null||"?".equals(c.version))c.version="Beta 1.7.3";
   enabled=true;Logger.info("[Infinite Lava Source] exact original two-neighbor lava source on solid floor");return true;
  }catch(Exception e){Logger.warn("[Infinite Lava Source] exact source gate rejected: "+e);return false;}
 }
 public static boolean mayForm(World w, TilePosc p){return enabled&&w!=null&&p!=null&&w.getBlockMaterial(new TilePos(p.x(),p.y()-1,p.z())).isSolid();}
}
