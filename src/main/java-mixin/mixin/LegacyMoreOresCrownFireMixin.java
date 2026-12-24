package com.legacybridge.mixin;
import com.legacybridge.LegacyMoreOresCrownCompat;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.player.Player;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value=Entity.class,remap=false)
public abstract class LegacyMoreOresCrownFireMixin {
    @Shadow protected boolean fireImmune;
                                                                         
                                                                             
    @Redirect(method={"baseTick()V","lavaHurt()V","fireHurt(Lnet/minecraft/core/block/Block;)V","burn(ILnet/minecraft/core/block/Block;)V","isOnFire()Z"},
        at=@At(value="FIELD",target="Lnet/minecraft/core/entity/Entity;fireImmune:Z",opcode=Opcodes.GETFIELD),require=5)
    private boolean lb$moreOresEffectiveFireImmune(Entity owner){
        return fireImmune || (owner instanceof Player p && LegacyMoreOresCrownCompat.fireImmune(p));
    }
}
