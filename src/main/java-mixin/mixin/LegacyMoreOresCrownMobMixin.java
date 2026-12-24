package com.legacybridge.mixin;
import com.legacybridge.LegacyMoreOresCrownCompat;
import com.legacybridge.bridge.LegacyEntityBridge;
import net.minecraft.core.entity.Mob;
import net.minecraft.core.entity.player.Player;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
@Mixin(value=Mob.class,remap=false)
public abstract class LegacyMoreOresCrownMobMixin {
    @Redirect(method="baseTick()V",
        at=@At(value="FIELD",target="Lnet/minecraft/core/entity/Mob;fireImmune:Z",opcode=Opcodes.GETFIELD),require=1)
    private boolean lb$moreOresMobFireImmune(Mob owner){
        return LegacyEntityBridge.fireImmune(owner)||(owner instanceof Player p&&LegacyMoreOresCrownCompat.fireImmune(p));
    }
}
