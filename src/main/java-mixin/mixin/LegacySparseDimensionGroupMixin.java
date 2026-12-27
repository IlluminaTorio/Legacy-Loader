package com.legacybridge.mixin;

import net.minecraft.core.world.Dimension;
import net.minecraft.core.world.type.WorldTypeGroups;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;




@Mixin(WorldTypeGroups.Group.class)
public abstract class LegacySparseDimensionGroupMixin {
 @ModifyArg(method="<init>",at=@At(value="INVOKE",target="Lit/unimi/dsi/fastutil/ints/Int2ObjectMap;get(I)Ljava/lang/Object;"),index=0,require=2,allow=2)
 private static int lb$registeredDimensionKeyAt(int ordinal){

  var dimensions=Dimension.getDimensionList();
  if(ordinal<0||ordinal>=dimensions.size())throw new IndexOutOfBoundsException("Dimension ordinal "+ordinal);
  var iterator=dimensions.keySet().iterator();
  for(int i=0;i<ordinal;i++)iterator.nextInt();
  return iterator.nextInt();
 }
}
