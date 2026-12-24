package com.legacybridge.client;

import com.legacybridge.*;
import net.minecraft.client.gui.*;
import net.minecraft.client.gui.options.ScreenOptions;
import net.minecraft.client.gui.options.data.OptionsPages;
import net.minecraft.client.render.renderer.*;
import net.minecraft.client.render.texture.TextureBuffered;
import net.minecraft.client.util.helper.FileOpener;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.*;

                                                                            
                                                                                 
public final class LegacyModMenuScreen extends Screen {
 private final List<Entry> entries;
 private int page, pages, rows, left, panel,id;
 private static Class<?> core(){
  for(Object mod:BridgeRuntime.REGISTERED_MODS)if(mod.getClass().getName().equals("mod_ModMenu"))try{
   Class<?> c=Class.forName("net.mine_diver.modmenu.Core",false,mod.getClass().getClassLoader());
   if(Boolean.TRUE.equals(c.getMethod("lb$nativeModMenu").invoke(null)))return c;
  }catch(ReflectiveOperationException|LinkageError ignored){}
  return null;
 }
 public static boolean available(){return core()!=null;}
 public static LegacyModMenuScreen open(Screen parent){return new LegacyModMenuScreen(parent,read());}
 private LegacyModMenuScreen(Screen parent,List<Entry> items){super(parent);entries=items;}
 public int entryCount(){return entries.size();}
 private static List<Entry> read(){
  List<Entry> result=new ArrayList<>();
  try{
   Class<?> c=core();if(c==null)return result;Object inst=c.getField("INSTANCE").get(null);
   Object list=c.getField("modList").get(inst);if(list==null)return result;
   list.getClass().getMethod("updateLoadedMods").invoke(list);
   for(Object o:(List<?>)list.getClass().getMethod("loadedMods").invoke(list)){
    Class<?> type=o.getClass();BufferedImage img=null;
    for(Class<?> k=type;k!=null;k=k.getSuperclass())try{var f=k.getDeclaredField("modThumbnail");f.setAccessible(true);img=(BufferedImage)f.get(o);break;}catch(NoSuchFieldException ignored){}
    if(img==null)try{
      LegacyModContainer owner=BridgeRuntime.ownerOfClass("net.mine_diver.modmenu.Core");
      if(owner!=null)img=BridgeRuntime.textures().loadImageForMod(owner.id,"/gui/background.png");
    }catch(Exception ignored){}
    result.add(new Entry(String.valueOf(type.getField("name").get(o)),String.valueOf(type.getField("description").get(o)),String.valueOf(type.getField("version").get(o)),img));
   }
  }catch(Exception|LinkageError e){Logger.warn("[ModMenu] original list unavailable "+e);}
  return result;
 }
 @Override public void init(){
  super.init();buttons.clear();id=200;panel=Math.min(340,width-12);left=(width-panel)/2;
  rows=Math.max(1,(height-78)/36);pages=Math.max(1,(entries.size()+rows-1)/rows);page=Math.max(0,Math.min(pages-1,page));
  int y=height-48;
  button(left,y,panel/2-2,"Open mod folder",()->FileOpener.open(new File(LegacyCompat.getMinecraftDir(),"mods")));
  button(left+panel/2+2,y,panel/2-2,"Texture Packs",()->LegacyGuiApiScreen.display(this,new ScreenOptions(this,OptionsPages.ASSET_PACKS)));
  button(left,height-24,42,"<",()->{page--;init();}).enabled=page>0;
  button(left+44,height-24,42,">",()->{page++;init();}).enabled=page+1<pages;
  button(left+panel-62,height-24,62,"Done",()->LegacyGuiApiScreen.display(this,getParentScreen()));
 }
 private ButtonElement button(int x,int y,int w,String label,Runnable cb){return add(new ButtonElement(id++,x,y,w,20,label).setListener(ignored->cb.run()));}
 @Override public void render(int mx,int my,float delta){
  renderBackground();drawStringCenteredShadow(fontRenderer,"Select Mod",width/2,11,0xffffff);
  for(int i=page*rows;i<Math.min(entries.size(),(page+1)*rows);i++){
   Entry e=entries.get(i);int y=29+(i%rows)*36;
   drawRect(left,y,left+panel,y+34,0xa0111111);
   if(e.image!=null){
    if(e.texture==null)e.texture=new TextureBuffered(e.image,false,false,false);
    GLRenderer.pushFrame();try{GLRenderer.setColor4f(1,1,1,1);e.texture.bind();var t=GLRenderer.getTessellator();t.startDrawingQuads();
      t.addVertexWithUV(left+2,y+33,0,0,1);t.addVertexWithUV(left+34,y+33,0,1,1);t.addVertexWithUV(left+34,y+1,0,1,0);t.addVertexWithUV(left+2,y+1,0,0,0);t.draw();}finally{GLRenderer.popFrame();}
   }
   drawStringNoShadow(fontRenderer,fit(e.name,panel-40),left+38,y+2,0xffffff);
   drawStringNoShadow(fontRenderer,fit(e.description,panel-40),left+38,y+13,0xaaaaaa);
   drawStringNoShadow(fontRenderer,fit(e.version,panel-40),left+38,y+24,0xaaaaaa);
  }
  drawStringCenteredShadow(fontRenderer,(page+1)+" / "+pages+" ("+entries.size()+")",width/2,height-18,0xffffff);
  super.render(mx,my,delta);
 }
 private String fit(String s,int w){while(s.length()>3&&fontRenderer.stringWidth(s)>w)s=s.substring(0,s.length()-4)+"...";return s;}
 private static final class Entry{final String name,description,version;final BufferedImage image;TextureBuffered texture;Entry(String n,String d,String v,BufferedImage i){name=n;description=d;version=v;image=i;}}
}
