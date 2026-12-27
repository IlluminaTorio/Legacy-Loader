package com.legacybridge.client;

import com.legacybridge.LegacyGuiBridge;
import com.legacybridge.LegacyMillenaireMaterials;
import com.legacybridge.Logger;
import net.minecraft.src.GuiContainer;
import net.minecraft.src.Slot;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.ItemStack;
import java.lang.reflect.*;
import java.util.*;



public final class LegacyMillenaireMaterialTrade {
 private static final Map<GuiContainer,Page> pages=new WeakHashMap<>();
 private static final class Page {boolean nativePage,warned; final Map<Slot,Integer> hidden=new IdentityHashMap<>(); List<LegacyMillenaireMaterials.Offer> offers=List.of(); String feedback="";long until;}
 private LegacyMillenaireMaterialTrade(){}
 private static Object field(Object o,String n)throws ReflectiveOperationException {for(Class<?> c=o.getClass();c!=null;c=c.getSuperclass())try{Field f=c.getDeclaredField(n);f.setAccessible(true);return f.get(o);}catch(NoSuchFieldException ignored){}throw new NoSuchFieldException(n);}
 private static Page page(GuiContainer gui){return pages.computeIfAbsent(gui,k->new Page());}
 private static void restore(Page p){p.hidden.forEach((s,x)->s.xDisplayPosition=x);p.hidden.clear();}
 private static void warn(Page p,Exception e){if(!p.warned){p.warned=true;Logger.warn("[millenaire-materials] Trade page disabled: "+e);}restore(p);p.nativePage=false;}
 private static int left(GuiContainer gui){return (gui.width-gui.a)/2;}private static int top(GuiContainer gui){return (gui.height-gui.i)/2;}
 private static boolean hit(int x,int y,int x1,int y1,int x2,int y2){return x>=x1&&x<x2&&y>=y1&&y<y2;}
 private static void rect(int x,int y,int right,int bottom,int color){LegacyGuiBridge.drawRect(x,y,right,bottom,color);}
 private static void text(String s,int x,int y,int color,boolean center){LegacyGuiBridge.drawString(s,x,y,color,center,false);}
 public static void beforeDraw(Object o){if(!(o instanceof GuiContainer gui))return;Page p=page(gui);try{
  if(p.warned)return;Object building=field(o,"building");if(building==null){restore(p);p.nativePage=false;return;}
  p.offers=LegacyMillenaireMaterials.offers(building,(Player)field(o,"player"));if(p.offers.isEmpty()){restore(p);p.nativePage=false;return;}
  if(p.nativePage&&gui.inventorySlots!=null){for(Slot s:gui.inventorySlots.slots){if(s.getClass().getName().equals("MLCraftingInventoryTrade$TradeSlot")&&!Boolean.TRUE.equals(field(s,"sellingSlot"))){p.hidden.putIfAbsent(s,s.xDisplayPosition);s.xDisplayPosition=-2048;}}}else restore(p);
 }catch(Exception e){warn(p,e);}}
 public static void draw(Object o,int mx,int my){if(!(o instanceof GuiContainer gui))return;Page p=page(gui);if(p.offers.isEmpty()||p.warned)return;try{
  int l=left(gui),t=top(gui),bx=l+154,by=t+70;boolean hovering=hit(mx,my,bx,by,l+240,t+84);
  rect(bx,by,l+240,t+84,0xff444444);rect(bx+1,by+1,l+239,t+83,hovering?0xffeee6bf:0xffb7b7b7);text(p.nativePage?"Original goods":"BTA materials",bx+43,by+3,0xff303030,true);
  if(!p.nativePage)return;
  LegacyMillenaireMaterials.Offer hover=null;int index=0;
  for(var offer:p.offers){int x=l+8+18*index++,y=t+86;int amount=Math.min(offer.owned(),offer.needed());ItemStack nativeStack=new ItemStack(offer.block().asItem(),Math.max(1,Math.min(64,amount)),0);LegacyGuiBridge.drawItemStack(nativeStack,x,y);
   if(amount<=0)rect(x,y,x+16,y+16,0x80000000);if(hit(mx,my,x-1,y-1,x+17,y+17)){rect(x,y,x+16,y+16,0x80ffffff);hover=offer;}}
  rect(l+7,t+103,l+241,t+122,0xffc6c6c6);text("For current village construction only.",l+9,t+104,0xff404040,false);
  String status=System.currentTimeMillis()<p.until?p.feedback:"Click to sell 1 • Right-click to sell up to 64";text(status,l+9,t+113,0xff404040,false);
  if(hover!=null){String title=new ItemStack(hover.block().asItem(),1,0).getDisplayName();String price=hover.price()+" deniers each";String need="Needed: "+hover.needed()+"  In inventory: "+hover.owned();int w=Math.max(gui.g.stringWidth(title),Math.max(gui.g.stringWidth(price),gui.g.stringWidth(need)))+8;
   int x=Math.max(2,Math.min(gui.width-w-2,mx+10)),y=Math.max(2,Math.min(gui.height-36,my-33));rect(x,y,x+w,y+32,0xdd100e18);text(title,x+4,y+3,0xffffffff,false);text(price,x+4,y+13,0xffe6d49c,false);text(need,x+4,y+23,0xffdddddd,false);
  }
 }catch(Exception e){warn(p,e);}}
 public static boolean click(Object o,int mx,int my,int button){if(!(o instanceof GuiContainer gui))return false;Page p=page(gui);if(p.offers.isEmpty()||p.warned)return false;try{
  int l=left(gui),t=top(gui);if(hit(mx,my,l+154,t+70,l+240,t+84)){if(button==0){p.nativePage=!p.nativePage;if(!p.nativePage)restore(p);}return true;}
  if(!p.nativePage)return false;
  if(hit(mx,my,l+7,t+85,l+242,t+123)){int index=(mx-l-7)/18;int n=0;if(my<t+103&&index>=0&&index<p.offers.size()&&(button==0||button==1)){var offer=p.offers.get(index);n=LegacyMillenaireMaterials.sellNative(field(o,"building"),(Player)field(o,"player"),offer.block(),button==1?64:1);p.offers=LegacyMillenaireMaterials.offers(field(o,"building"),(Player)field(o,"player"));p.feedback=n>0?"Sold "+n+" for "+(n*offer.price())+" deniers.":"No sale: no need, stock, or storage space.";p.until=System.currentTimeMillis()+2500;}return true;}
  return false;
 }catch(Exception e){warn(p,e);return true;}}
}
