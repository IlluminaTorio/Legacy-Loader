package com.legacybridge;

import net.minecraft.core.entity.EntityPainting;
import net.minecraft.core.enums.ArtType;




public final class LegacyPaintingCompat {
 private LegacyPaintingCompat(){}
 public static void setArt(EntityPainting painting,Object original){
  if(original==null){painting.art=ArtType.Kebab;return;}
  if(original instanceof Enum<?> art){
   try{Object actual=ArtType.class.getField(art.name()).get(null);if(actual instanceof ArtType value){painting.art=value;return;}}
   catch(ReflectiveOperationException ignored){}
  }
  throw new IllegalArgumentException("Unmapped original painting type "+original);
 }
 public static Object getArt(EntityPainting painting){
  try{
   Class<?> original=Class.forName("net.minecraft.src.EnumArt");
   Object[] constants=original.getEnumConstants();
   for(Object c:constants)if(c instanceof Enum<?> e){
    try{if(ArtType.class.getField(e.name()).get(null)==painting.art)return c;}
    catch(ReflectiveOperationException ignored){}
   }

   return original.getField("Kebab").get(null);
  }catch(ReflectiveOperationException e){throw new IllegalStateException("Pinned original painting enum unavailable",e);}
 }
}
