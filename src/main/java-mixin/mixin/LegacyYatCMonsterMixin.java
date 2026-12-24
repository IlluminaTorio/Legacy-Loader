package com.legacybridge.mixin;
import net.minecraft.core.entity.monster.MobMonster;
import com.mojang.nbt.tags.CompoundTag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(MobMonster.class)
public abstract class LegacyYatCMonsterMixin {
 @Inject(method="addAdditionalSaveData",at=@At("TAIL"),require=1) private void lb$yatcWrite(CompoundTag n,CallbackInfo ci){com.legacybridge.LegacyYatCCompat.writeFriend((MobMonster)(Object)this,n);}
 @Inject(method="readAdditionalSaveData",at=@At("TAIL"),require=1) private void lb$yatcRead(CompoundTag n,CallbackInfo ci){com.legacybridge.LegacyYatCCompat.readFriend((MobMonster)(Object)this,n);}
}
