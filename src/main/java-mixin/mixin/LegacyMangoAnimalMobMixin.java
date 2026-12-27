package com.legacybridge.mixin;
import com.legacybridge.LegacyMangoAnimalCompat;
import net.minecraft.core.entity.*;
import net.minecraft.core.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
@Mixin(value=Mob.class,remap=false)public abstract class LegacyMangoAnimalMobMixin {
 @Inject(method="interact(Lnet/minecraft/core/entity/player/Player;)Z",at=@At("HEAD"),cancellable=true,require=1)
 private void ll$mangoMilk(Player p,CallbackInfoReturnable<Boolean> ci){if(LegacyMangoAnimalCompat.milking((Mob)(Object)this,p))ci.setReturnValue(true);}
 @Inject(method="tick()V",at=@At("HEAD"),require=1)
 private void ll$mangoGlide(CallbackInfo ci){LegacyMangoAnimalCompat.tick((Mob)(Object)this);}
 @Inject(method="knockBack(Lnet/minecraft/core/entity/Entity;IDD)V",at=@At("HEAD"),require=1)
 private void ll$mangoKnock(Entity e,int dmg,double x,double z,CallbackInfo ci){LegacyMangoAnimalCompat.knock((Mob)(Object)this,e);}
 @Inject(method="getEntityTexture()Ljava/lang/String;",at=@At("HEAD"),cancellable=true,require=1)
 private void ll$mangoHeldTexture(CallbackInfoReturnable<String> ci){if(LegacyMangoAnimalCompat.held((Mob)(Object)this))ci.setReturnValue("/assets/legacybridge/textures/entity/mango_glider/chickenheld.png");}
}
