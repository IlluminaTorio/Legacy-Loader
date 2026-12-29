package com.legacybridge.mixin;
import java.util.Map;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.world.chunk.Chunk;
import net.minecraft.core.world.pos.ChunkTilePosc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
@Mixin(value=Chunk.class,remap=false)public abstract class LegacyNyaBlockEntityInitMixin{
 @Redirect(method="setTileEntity(Lnet/minecraft/core/world/pos/ChunkTilePosc;Lnet/minecraft/core/block/entity/TileEntity;)Z",at=@At(value="INVOKE",target="Ljava/util/Map;put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;"),require=1)
 private Object ll$originalSourceTileInit(Map<Object,Object> map,Object key,Object value){
  Object prior=map.put(key,value);
  if(prior!=value&&key instanceof ChunkTilePosc local&&value instanceof TileEntity tile)
   com.legacybridge.bridge.LegacyNyaBlockEntityInit.inserted((Chunk)(Object)this,local,tile);
  return prior;
 }
}
