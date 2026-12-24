package com.legacybridge.mixin;
import com.legacybridge.LegacyDeathChestBaseCompat;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(Player.class)
public abstract class LegacyDeathChestBaseMixin{
 @Inject(method="onDeath",at=@At(value="INVOKE",target="Lnet/minecraft/core/player/inventory/container/ContainerInventory;dropAllItems()V"),require=1)
 private void lb$deathChestOriginal(Entity killer,CallbackInfo ci){LegacyDeathChestBaseCompat.beforeDrop((Player)(Object)this);}
}
