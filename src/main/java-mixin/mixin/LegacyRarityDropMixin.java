package com.legacybridge.mixin;
import com.legacybridge.LegacyRarityCompat;
import net.minecraft.core.entity.*;
import net.minecraft.core.util.helper.DamageType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
@Mixin(EntityItem.class)
public abstract class LegacyRarityDropMixin {
 @Inject(method="tick",at=@At("HEAD"),require=1)
 private void legacy$rarityLifetime(CallbackInfo ci){
  EntityItem e=(EntityItem)(Object)this;
  if(!LegacyRarityCompat.active()||e.item==null)return;
  if(LegacyRarityCompat.level(e.item)>0)e.lifetime=-1;
 }
 @Inject(method="tick",at=@At("TAIL"),require=1)
 private void legacy$rarityCommonDespawn(CallbackInfo ci){
  EntityItem e=(EntityItem)(Object)this;
  if(LegacyRarityCompat.active()&&e.item!=null&&LegacyRarityCompat.level(e.item)==0&&e.age>=6000&&e.lifetime>=0&&!e.item.getItem().hasTag(net.minecraft.core.item.tag.ItemTags.IS_PERSISTENT))e.remove();
 }
 @Inject(method="hurt",at=@At("HEAD"),cancellable=true,require=1)
 private void legacy$rarityDamage(Entity attacker,int amount,DamageType type,CallbackInfoReturnable<Boolean> ci){
  EntityItem e=(EntityItem)(Object)this;
  if(!LegacyRarityCompat.active()||e.item==null||e.item.stackSize<=0||e.y< -128)return;
  int rarity=LegacyRarityCompat.level(e.item);
  if(rarity>=2||(rarity>=1&&e.age>=6000))ci.setReturnValue(false);
 }
}
