package com.legacybridge.mixin;
import com.legacybridge.LegacyRarityCompat;
import net.minecraft.core.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(ItemStack.class)
public abstract class LegacyRarityItemNameMixin{
 @Inject(method="getDisplayName()Ljava/lang/String;",at=@At("RETURN"),cancellable=true,require=1)
 private void legacy$rarityName(CallbackInfoReturnable<String> ci){
  if(com.legacybridge.LegacySandCastlesCompat.active()){ItemStack s=(ItemStack)(Object)this;var sand=com.legacybridge.LegacySandCastlesCompat.block();if(sand!=null&&s.getItem()==sand.asItem()&&com.legacybridge.LegacySandCastlesCompat.wet(s.getMetadata()))ci.setReturnValue("Wet Sand");}
  if(LegacyRarityCompat.active())ci.setReturnValue(LegacyRarityCompat.colored((ItemStack)(Object)this,ci.getReturnValue()));
 }
}
