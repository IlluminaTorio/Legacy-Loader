package com.legacybridge.client;

import net.minecraft.client.Minecraft;
import net.minecraft.core.entity.player.Player;
import java.net.URI;

                                                                            
                                                                         
public final class LegacySkinFixClient{
 private static boolean warned;
 private static boolean configured(String base){
  if(base==null||base.startsWith("http://resourceproxy.pymcl.net/"))return false;
  try{URI u=URI.create(base);return ("https".equalsIgnoreCase(u.getScheme())||("http".equalsIgnoreCase(u.getScheme())&&("127.0.0.1".equals(u.getHost())||"localhost".equals(u.getHost()))))&&u.getHost()!=null;}catch(IllegalArgumentException ex){return false;}
 }
 private static String append(String base,Player p,boolean name,boolean suffix){
  return base+(name?java.net.URLEncoder.encode(p.username,java.nio.charset.StandardCharsets.UTF_8)+(suffix?".png":""):"");
 }
 public static void update(Object mod,Player p){
  if(p==null||p.username==null)return;
  try{
   Class<?> c=mod.getClass();String skin=(String)c.getField("skinUrl").get(null),cape=(String)c.getField("capeUrl").get(null);
   if(configured(skin))p.skinURL=append(skin,p,true,c.getField("appendSkinPNG").getBoolean(null));
   if(configured(cape))p.capeURL=append(cape,p,c.getField("appendCapeUsername").getBoolean(null),c.getField("appendCapePNG").getBoolean(null));
  }catch(Exception e){if(!warned){warned=true;com.legacybridge.Logger.warn("[SkinFix] native player URLs "+e);}}
 }
 public static boolean tick(Object mod,Minecraft m){
  if(m.currentWorld==null)return true;
  update(mod,m.thePlayer);
  for(var entity:m.currentWorld.getLoadedEntityList())if(entity instanceof Player p&&p!=m.thePlayer)update(mod,p);
  return true;
 }
}
