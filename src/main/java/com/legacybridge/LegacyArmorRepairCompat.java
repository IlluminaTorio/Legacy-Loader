package com.legacybridge;
import java.security.MessageDigest;import java.util.HexFormat;import java.util.WeakHashMap;import java.util.zip.ZipFile;import java.util.Objects;
import net.minecraft.core.item.*;import net.minecraft.core.player.inventory.container.ContainerCrafting;import net.minecraft.core.data.registry.recipe.RecipeSymbol;import net.minecraft.core.data.registry.recipe.entry.RecipeEntryCraftingShaped;
                                                                         
                                                                                
                                                                                   
public final class LegacyArmorRepairCompat {
 private LegacyArmorRepairCompat(){}
 private static final WeakHashMap<LegacyModContainer,Boolean> exact=new WeakHashMap<>();
 private static synchronized boolean original(LegacyModContainer c){return c!=null&&"armorrepair".equals(c.id)&&exact.computeIfAbsent(c,m->{try(var zip=new ZipFile(m.jar)){String root=m.classRoot==null?"":m.classRoot;var e=zip.getEntry(root+"mod_ArmorRepair.class");return e!=null&&"b7051a19135895849cf5e382373d0d744dfd0cb4eb419cd77888ab05d1d580a8".equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(LegacyArchiveLayout.readClass(zip,e))));}catch(Exception|LinkageError e){return false;}});}
 public static RecipeEntryCraftingShaped entry(String mod,int w,int h,RecipeSymbol[] grid,ItemStack out,boolean mirror){
  if(!"armorrepair".equals(mod)||w!=3||h!=1||grid==null||grid.length!=3||out==null||out.stackSize!=1||out.getMetadata()!=0||!(out.getItem() instanceof IArmorItem))return null;
  boolean verified=false;for(var c:LegacyModManager.loaded())if(c.active()&&original(c)){verified=true;break;}if(!verified)return null;
  if(out.getItem().namespaceID==null||!"minecraft".equals(out.getItem().namespaceID.namespace()))return null;
  String id=out.getItem().namespaceID.value();if(!(id.startsWith("item/armor_")&&(id.endsWith("_leather")||id.endsWith("_iron")||id.endsWith("_gold")||id.endsWith("_diamond"))))return null;
  return new Repair(w,h,grid,out,mirror);
 }
 private static boolean tagged(ItemStack s){return s!=null&&s.getData()!=null&&!s.getData().getValue().isEmpty();}
 private static class Repair extends RecipeEntryCraftingShaped {
  final Item repaired;
  Repair(int w,int h,RecipeSymbol[] grid,ItemStack out,boolean mirror){super(w,h,grid,out,false,mirror);repaired=out.getItem();}
  private boolean safe(ContainerCrafting grid){
   Object data=null;
   for(int i=0;i<grid.getContainerSize();i++){
    var s=grid.getItem(i);if(!tagged(s))continue;
    if(s.getItem()!=repaired)return false;                                                                  
    Object next=s.getData().getValue();if(data!=null&&!Objects.equals(data,next))return false;data=next;
   }
   return true;
  }
  @Override public boolean matches(ContainerCrafting grid){return super.matches(grid)&&safe(grid);}
  @Override public ItemStack getCraftingResult(ContainerCrafting grid){
   if(!matches(grid))return null;
   for(int i=0;i<grid.getContainerSize();i++){var s=grid.getItem(i);if(tagged(s)&&s.getItem()==repaired){var out=s.copy();out.stackSize=1;out.setMetadata(0);return out;}}
   return super.getCraftingResult(grid);
  }
 }
}
