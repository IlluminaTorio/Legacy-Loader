package com.legacybridge.mixin;
import com.legacybridge.LegacyMoreOresCrownCompat;
import net.minecraft.core.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.objectweb.asm.Opcodes;
import com.legacybridge.bridge.LegacyEntityBridge;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value=Player.class,remap=false)
public abstract class LegacyMoreOresCrownPlayerMixin {
                                                                             
    @Redirect(method={"lavaHurt()V","fireHurt()V"},
        at=@At(value="FIELD",target="Lnet/minecraft/core/entity/player/Player;fireImmune:Z",opcode=Opcodes.GETFIELD),require=2)
    private boolean lb$moreOresPlayerFireImmune(Player owner){
        return LegacyEntityBridge.fireImmune(owner)||LegacyMoreOresCrownCompat.fireImmune(owner);
    }

    @Inject(method="tick()V",at=@At("TAIL"),require=1)
    private void lb$moreOresCrownTick(CallbackInfo ci){
        LegacyMoreOresCrownCompat.tick((Player)(Object)this);
    }
}
