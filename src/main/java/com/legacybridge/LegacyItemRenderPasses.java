package com.legacybridge;

import java.awt.image.BufferedImage;
import java.io.File;
import java.util.*;
import javax.imageio.ImageIO;




public final class LegacyItemRenderPasses {
 private LegacyItemRenderPasses(){}
 public record Plan(net.minecraft.src.Item item,String namespace,String prefix,int count){
  public String iconId(int index){return index>=0&&index<count?namespace+":item/"+prefix+index:null;}
  public int passes(net.minecraft.core.item.ItemStack stack){return Math.max(1,Math.min(8,item.getRenderPasses(stack==null?0:stack.getMetadata())));}
  public int icon(net.minecraft.core.item.ItemStack stack,int pass){return item.getIconFromDamageForRenderPass(stack==null?0:stack.getMetadata(),pass);}
  public int color(net.minecraft.core.item.ItemStack stack,int pass){return 0xff000000|(item.getColorFromDamage(stack==null?0:stack.getMetadata(),pass)&0xffffff);}
 }
 private static final Map<Object,Plan> PLANS=new IdentityHashMap<>();
 private static final Map<String,BufferedImage> SHEETS=new LinkedHashMap<>();
 public static Plan plan(Object nativeItem){return PLANS.get(nativeItem);}


 public static void prepare(LegacyContentRegistry.PendingItem pending,String textureFile){
  if(pending==null||!pending.registered||!(pending.shimItem instanceof net.minecraft.src.Item item)||textureFile==null||textureFile.isBlank())return;
  var owner=BridgeRuntime.ownerOfClass(item.getClass().getName());
  if(owner==null||owner.future==null||!owner.id.equals(pending.modId))return;
  try{
   if(!item.requiresMultipleRenderPasses())return;
   String path=textureFile.startsWith("/")?textureFile:"/"+textureFile;
   var img=BridgeRuntime.textures().loadImageForModStrict(owner.id,path);
   if(img==null||img.getWidth()%16!=0||img.getHeight()%16!=0)return;
   int count=(img.getWidth()/16)*(img.getHeight()/16);
   if(count<=0||count>4096)return;
   String token=java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(path.getBytes(java.nio.charset.StandardCharsets.UTF_8))).substring(0,16);
   String prefix="legacy_pass_"+token+"_";
   PLANS.put(pending.btaItem,new Plan(item,owner.id,prefix,count));
   SHEETS.putIfAbsent(owner.id+":"+prefix,img);
  }catch(Exception|LinkageError ignored){}
 }
 public static int export(File root){
  int n=0;
  for(var entry:SHEETS.entrySet()){
   int colon=entry.getKey().indexOf(':');String ns=entry.getKey().substring(0,colon),prefix=entry.getKey().substring(colon+1);
   var image=entry.getValue();int cols=image.getWidth()/16,rows=image.getHeight()/16;
   for(int i=0;i<cols*rows;i++)try{
    var out=new File(root,ns+"/textures/item/"+prefix+i+".png");out.getParentFile().mkdirs();
    if(!out.exists()&&ImageIO.write(image.getSubimage(i%cols*16,i/cols*16,16,16),"png",out))n++;
   }catch(java.io.IOException|RuntimeException ignored){}
  }
  return n;
 }
}
