package com.legacybridge.mixin;
import net.minecraft.core.entity.*;
import net.minecraft.core.entity.player.Player;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import com.legacybridge.LegacyYatCCompat;
@Mixin(MobPathfinder.class)
public abstract class LegacyYatCPathMixin {
 @Shadow protected abstract Entity findPlayerToAttack();
 @Shadow protected abstract void attackEntity(Entity e,float distance);
 @Shadow protected abstract void attackBlockedEntity(Entity e,float distance);
 @Inject(method="updateAI",at=@At("HEAD"),require=1)
 private void lb$yatcTarget(CallbackInfo ci){LegacyYatCCompat.target((MobPathfinder)(Object)this);}
 @Redirect(method="updateAI",at=@At(value="INVOKE",target="Lnet/minecraft/core/entity/MobPathfinder;findPlayerToAttack()Lnet/minecraft/core/entity/Entity;"),require=1)
 private Entity lb$yatcFind(MobPathfinder self){return LegacyYatCCompat.nativeFriend(self)?null:findPlayerToAttack();}
 @Redirect(method="updateAI",at=@At(value="INVOKE",target="Lnet/minecraft/core/entity/MobPathfinder;attackEntity(Lnet/minecraft/core/entity/Entity;F)V"),require=1)
 private void lb$yatcAttack(MobPathfinder self,Entity e,float f){if(!LegacyYatCCompat.nativeFriend(self)||!(e instanceof Player))attackEntity(e,f);}
 @Redirect(method="updateAI",at=@At(value="INVOKE",target="Lnet/minecraft/core/entity/MobPathfinder;attackBlockedEntity(Lnet/minecraft/core/entity/Entity;F)V"),require=1)
 private void lb$yatcBlocked(MobPathfinder self,Entity e,float f){if(!LegacyYatCCompat.nativeFriend(self)||!(e instanceof Player))attackBlockedEntity(e,f);}
}
