package com.legacybridge.mixin;

import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.world.chunk.Chunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

   
                                                  
                                                                             
  
                                                                         
                                                                       
                                                                         
                                                                           
                                                                              
                                                                             
                                                                           
                                                 
  
                                                                             
                                                                        
                                                                       
   
@Mixin(Chunk.class)
public class ChunkMixin {

           
                                                                     
                                                                              
                                                                               
                                                                             
                                                                     
           
        @Unique
        public int lb$chunkX() {
                return ((Chunk) (Object) this).pos.x;
        }

        @Unique
        public int lb$chunkZ() {
                return ((Chunk) (Object) this).pos.z;
        }

        @Unique
        private final List<TileEntity> legacybridge$deferredInvalidates = new ArrayList<TileEntity>();

        @Redirect(method = "onUnload",
                        at = @At(value = "INVOKE",
                                        target = "Lnet/minecraft/core/block/entity/TileEntity;invalidate()V"))
        private void legacybridge$deferInvalidate(TileEntity te) {
                this.legacybridge$deferredInvalidates.add(te);
        }

        @Inject(method = "onUnload", at = @At("RETURN"))
        private void legacybridge$runDeferredInvalidates(CallbackInfo ci) {
                if (this.legacybridge$deferredInvalidates.isEmpty()) return;
                for (TileEntity te : this.legacybridge$deferredInvalidates) {
                        try {
                                te.invalidate();
                        } catch (Throwable t) {
                                                                                      
                                com.legacybridge.Logger.debug("[chunk] deferred invalidate failed for "
                                                + (te == null ? "?" : te.getClass().getName()) + ": " + t);
                        }
                }
                this.legacybridge$deferredInvalidates.clear();
        }
}
