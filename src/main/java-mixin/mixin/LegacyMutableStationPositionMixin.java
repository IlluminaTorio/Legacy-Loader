package com.legacybridge.mixin;
import com.legacybridge.bridge.LegacyMutableStationPosition;
import com.legacybridge.bridge.LegacyStationPositionMath;
import net.minecraft.core.world.chunk.ChunkPosition;
import org.spongepowered.asm.mixin.*;
@Mixin(value=ChunkPosition.class,remap=false)
public abstract class LegacyMutableStationPositionMixin implements LegacyMutableStationPosition {
 @Shadow @Final @Mutable public int x;
 @Shadow @Final @Mutable public int y;
 @Shadow @Final @Mutable public int z;
 @Override public void legacybridge$setAxis(int axis,int value){
    if(!LegacyStationPositionMath.isSourceMutable((ChunkPosition)(Object)this))throw new UnsupportedOperationException("Immutable native position");
    switch(axis){case 0->x=value;case 1->y=value;case 2->z=value;default->throw new IllegalArgumentException("Invalid position axis");}
 }
}
