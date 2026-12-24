package com.legacybridge.mixin;

import com.legacybridge.client.BlockRenderCommand;
import com.legacybridge.Logger;
import net.minecraft.client.entity.player.PlayerLocal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

   
                                                               
                                                                          
                                                                        
                           
   
@Mixin(PlayerLocal.class)
public class PlayerLocalMixin {

    @Inject(method = "sendChatMessage", at = @At("HEAD"), cancellable = true)
    private void lb$blockRender(String s, CallbackInfo ci) {
        try {
            if (s != null && s.trim().toLowerCase().startsWith("/blockrender")) {
                if (BlockRenderCommand.tryHandle(s, (PlayerLocal) (Object) this)) {
                    ci.cancel();
                }
            }
        } catch (Throwable t) {
            Logger.warn("[blockrender] chat intercept failed: " + t);
        }
    }
}
