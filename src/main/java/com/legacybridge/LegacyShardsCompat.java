package com.legacybridge;
import net.minecraft.core.item.Item;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.block.Block;
import net.minecraft.core.world.World;
import net.minecraft.core.enums.EnumDropCause;
                                                                           
                                                                            
public final class LegacyShardsCompat {
 private static volatile Item glass,ice;
 private static volatile boolean scanned,recyclingGlass;
 private LegacyShardsCompat(){}
 private static boolean source(LegacyModContainer c,String className,String expected){
  if(c==null||!c.active()||!"shards".equals(c.id))return false;
  try(var z=new java.util.zip.ZipFile(c.jar)){String root=c.classRoot==null?"":c.classRoot;var e=z.getEntry(root+className+".class");
   return e!=null&&expected.equals(java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(LegacyArchiveLayout.readClass(z,e))));
  }catch(Exception|LinkageError err){return false;}
 }
 private static synchronized void resolve(){
  if(scanned)return;
  for(var c:LegacyModManager.loaded())for(var m:c.baseMods){
   try{
    if(m.getClass().getName().equals("mod_Shards")){
     var g=LegacyContentRegistry.itemOf(m.getClass().getField("GlassShard").get(null));
     var i=LegacyContentRegistry.itemOf(m.getClass().getField("IceShard").get(null));
     if(!source(c,"mod_Shards","abf245f28264b745ef89dfc15b442b546127da1aa96636a2797dc1622da4bcfa"))continue;
     if(g!=null&&g.registered&&source(c,"fk","ce5d1259739809b5bf9ee8177131d0ff4822114d869d0e1f95602f18221bb98c")){glass=(Item)g.btaItem;recyclingGlass=false;}
     if(i!=null&&i.registered&&source(c,"nk","407380d506e475517ce2c72924664f7fcec31f9dbd89b7a7f09349c71a98daae"))ice=(Item)i.btaItem;
    }else if(m.getClass().getName().equals("mod_Recycling")){
     var g=LegacyContentRegistry.itemOf(m.getClass().getField("oldGlassItem").get(null));
     if(g!=null&&g.registered&&c.id.equals(g.modId)&&LegacyRecyclingCompat.hasGlassEdit(c)){glass=(Item)g.btaItem;recyclingGlass=true;}
    }
   }catch(ReflectiveOperationException e){Logger.warn("[Shards] source item lookup failed: "+e);}
  }
 }
 public static synchronized void initialize(){resolve();scanned=true;}
 public static boolean stockIce(Object logic){var b=VanillaBlocks.byLegacyId(79);return b instanceof Block<?> block&&block.getLogic()==logic;}
 public static boolean stockGlass(Object logic){var b=VanillaBlocks.byLegacyId(20);return b instanceof Block<?> block&&block.getLogic()==logic;}
 public static ItemStack[] drops(Object logic,World w,EnumDropCause cause){
  if(cause==EnumDropCause.SILK_TOUCH||cause==EnumDropCause.PICK_BLOCK)return null;
  if(!stockGlass(logic)&&!stockIce(logic))return null;if(!scanned)resolve();
  Item item=stockGlass(logic)?glass:ice;if(item==null)return null;return new ItemStack[]{new ItemStack(item,item==glass&&!recyclingGlass?2+w.rand.nextInt(3):1,0)};
 }
 public static ItemStack melt(Object logic){if(!stockIce(logic))return null;if(!scanned)resolve();return ice==null?null:new ItemStack(ice,1,0);}
}
