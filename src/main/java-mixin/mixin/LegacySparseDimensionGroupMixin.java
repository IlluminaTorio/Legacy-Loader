package com.legacybridge.mixin;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import net.minecraft.core.world.Dimension;
import net.minecraft.core.world.type.WorldTypeGroups;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

                                                                                      
                                                                                      
                                                                     
@Mixin(WorldTypeGroups.Group.class)
public abstract class LegacySparseDimensionGroupMixin {
 @Redirect(method="<init>",at=@At(value="INVOKE",target="Lit/unimi/dsi/fastutil/ints/Int2ObjectMap;get(I)Ljava/lang/Object;"),require=2,allow=2)
 private static Object lb$registeredDimensionAt(Int2ObjectMap<Dimension> dimensions,int ordinal){
  if(ordinal<0||ordinal>=dimensions.size())throw new IndexOutOfBoundsException("Dimension ordinal "+ordinal);
  var iterator=dimensions.values().iterator();
  for(int i=0;i<ordinal;i++)iterator.next();
  return iterator.next();
 }
}
