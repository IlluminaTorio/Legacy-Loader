package com.legacybridge.mixin;
import com.legacybridge.bridge.LegacyNfcCraving;
import com.mojang.nbt.tags.CompoundTag;
import net.minecraft.core.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(value=Player.class,remap=false)
public abstract class LegacyNfcPlayerMixin implements LegacyNfcCraving.Access {
    @Unique private Object ll$nfcCravingState,ll$nfcInventoryState;
    public Object ll$nfcCraving(){return ll$nfcCravingState;}
    public void ll$nfcCraving(Object state){ll$nfcCravingState=state;}
    public Object ll$nfcInventory(){return ll$nfcInventoryState;}
    public void ll$nfcInventory(Object state){ll$nfcInventoryState=state;}
    @Inject(method="tick",at=@At("HEAD"),require=1)private void ll$nfcTick(CallbackInfo ci){LegacyNfcCraving.tick((Player)(Object)this);}
    @Inject(method="readAdditionalSaveData",at=@At("HEAD"),require=1)private void ll$nfcRead(CompoundTag n,CallbackInfo ci){LegacyNfcCraving.read((Player)(Object)this,n);}
    @Inject(method="addAdditionalSaveData",at=@At("TAIL"),require=1)private void ll$nfcWrite(CompoundTag n,CallbackInfo ci){LegacyNfcCraving.write((Player)(Object)this,n);}
}
