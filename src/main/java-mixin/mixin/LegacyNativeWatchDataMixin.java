package com.legacybridge.mixin;
import com.legacybridge.bridge.LegacyNativeWatchData;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import net.minecraft.core.world.data.SynchedEntityData;
import org.spongepowered.asm.mixin.*;
@Mixin(value=SynchedEntityData.class,remap=false)
public abstract class LegacyNativeWatchDataMixin implements LegacyNativeWatchData {
 @Shadow @Final private Int2ObjectMap<SynchedEntityData.DataItem<?>> itemsById;
 @Override public Object legacybridge$getWatchedValue(int id){
  SynchedEntityData.DataItem<?> item=itemsById.get(id);
  return item==null?null:item.getValue();
 }
}
