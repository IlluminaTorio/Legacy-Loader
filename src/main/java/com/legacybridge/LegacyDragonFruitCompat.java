package com.legacybridge;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.zip.ZipFile;
import net.minecraft.core.block.BlockLogic;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.enums.EnumDropCause;
import net.minecraft.core.item.Item;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.world.World;
                                                                         
                                                                          
                                                                               
public final class LegacyDragonFruitCompat {
 private static final String MOD="63b2843947019ae8fac8413bef560445415be7c98b659b7284ecc2780f7af614";
 private static final String CACTUS="a278edb2c7c3645b15f6168ddc709ff0cec7f4957145e3e1684f6fb4a35b59a6";
 private static volatile Item fruit;
 private LegacyDragonFruitCompat(){}
 private static boolean hash(ZipFile zip,String path,String expected)throws Exception{
  var e=zip.getEntry(path);if(e==null)return false;
  try(var in=zip.getInputStream(e)){return expected.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(in.readAllBytes())));}
 }
 private static synchronized Item fruit(){
  if(fruit!=null)return fruit;
  for(var c:LegacyModManager.loaded()){
   if(!c.active()||!"dragonfruit".equals(c.id)||!c.entryClasses.contains("mod_DragonFruit"))continue;
   try(var zip=new ZipFile(c.jar)){String root=c.classRoot==null?"":c.classRoot;
    if(!hash(zip,root+"mod_DragonFruit.class",MOD)||!hash(zip,root+"or.class",CACTUS))continue;
    var source=Class.forName("mod_DragonFruit",false,c.classLoader).getField("ItemDragonFruit").get(null);
    var entry=LegacyContentRegistry.itemOf(source);if(entry!=null&&entry.registered&&c.id.equals(entry.modId)&&entry.btaItem instanceof Item it){fruit=it;Logger.info("[DragonFruit] exact original cactus base drop restored");return fruit;}
   }catch(Exception|LinkageError ignored){}
  }
  return null;
 }
 public static ItemStack[] drops(BlockLogic logic,World w,EnumDropCause cause,ItemStack[] stock){
  if(logic==null||w==null||logic.id()!=Blocks.CACTUS.id()||cause==EnumDropCause.IMPROPER_TOOL||cause==EnumDropCause.PICK_BLOCK||cause==EnumDropCause.SILK_TOUCH
      ||stock==null||stock.length!=1||stock[0]==null||stock[0].getItem()!=Blocks.CACTUS.asItem()||stock[0].stackSize!=1)return null;
  Item item=fruit();if(item==null||w.rand.nextInt(10)!=0)return null;
  return new ItemStack[]{new ItemStack(item,1,0)};
 }
}
