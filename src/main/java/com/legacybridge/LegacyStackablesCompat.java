package com.legacybridge;
import net.minecraft.core.item.*;
import java.util.*;
import java.nio.file.Files;
import java.security.MessageDigest;
                                                                         
                                                                          
                                                                             
public final class LegacyStackablesCompat{
 private static volatile boolean active,allowStackedFood;
 private LegacyStackablesCompat(){}
 public static void apply(LegacyModContainer c,Object mod){
  if(!mod.getClass().getName().equals("mod_Stackables"))return;
  try{
   if(!HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(c.jar.toPath()))).equals("f4e08dfa939d22d23db9595ae293b5be7c8593431760da66550aa4a746a75139"))return;
   var type=mod.getClass();String[] keys={"minecarts","boats","doors","signs","saddles","food"};
   int[] caps=new int[6];for(int i=0;i<6;i++)caps[i]=Math.max(1,Math.min(64,type.getField(keys[i]).getInt(null)));
   int n=0;for(Item it:Item.itemsList){
    if(it==null)continue;int i=it instanceof ItemMinecart?0:it instanceof ItemBoat?1:it instanceof ItemDoor?2:it instanceof ItemSign?3:it instanceof ItemSaddle?4:it instanceof ItemFood||it instanceof net.minecraft.src.ItemFood?5:-1;
    if(i>=0){it.setMaxStackSize(caps[i]);n++;}
   }
   allowStackedFood=type.getField("useStackedFood").getBoolean(null);active=true;Logger.info("[Stackables] actual native stack limits on "+n+" items; stacked food="+allowStackedFood);
  }catch(Exception e){Logger.warn("[Stackables] original stack configuration not applied "+e);}
 }
 public static boolean blockedFood(ItemStack stack){
   return active&&!allowStackedFood&&stack!=null&&stack.stackSize>1&&stack.getItem()!=VanillaItems.byLegacyId(357);
 }
}
