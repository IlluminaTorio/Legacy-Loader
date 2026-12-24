package com.legacybridge.mixin;
import net.minecraft.core.item.*;
import net.minecraft.core.world.World;
import net.minecraft.core.entity.player.Player;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import com.legacybridge.LegacyBetterFoodCompat;
@Mixin(ItemSoup.class)
public abstract class LegacyBetterFoodSoupMixin{
 @Unique private static final ThreadLocal<java.util.ArrayDeque<Integer>> ll$stack=new ThreadLocal<>();
 @Inject(method="onUse",at=@At("HEAD"),require=1)
 private void ll$before(ItemStack stack,World world,Player player,CallbackInfoReturnable<ItemStack> cir){
  if(!LegacyBetterFoodCompat.soup(stack))return;var q=ll$stack.get();if(q==null){q=new java.util.ArrayDeque<>();ll$stack.set(q);}q.push(stack.stackSize);
 }
 @Inject(method="onUse",at=@At("RETURN"),require=1)
 private void ll$after(ItemStack stack,World world,Player player,CallbackInfoReturnable<ItemStack> cir){
  if(!LegacyBetterFoodCompat.soup(stack))return;var q=ll$stack.get();if(q==null||q.isEmpty())return;int before=q.pop();if(q.isEmpty())ll$stack.remove();LegacyBetterFoodCompat.bowlForRemaining(world,player,cir.getReturnValue(),before);
 }
}
