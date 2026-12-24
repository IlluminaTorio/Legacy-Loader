package com.legacybridge.mixin;
import com.legacybridge.client.LegacyMultiMineClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.controller.PlayerController;
import net.minecraft.core.world.pos.TilePosc;
import net.minecraft.core.world.World;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.block.Block;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
@Mixin(PlayerController.class)
public abstract class LegacyMultiMineControllerMixin{
 @Shadow protected float destroyProgress;
 @Shadow protected float oDestroyProgress;
 @Shadow protected TilePosc mining;
 @Inject(method="startDestroyBlock",at=@At("HEAD"),require=1)
 private void lb$start(TilePosc p,Side side,double x,double y,boolean repeat,CallbackInfo ci){var m=Minecraft.getMinecraft();if(!repeat&&LegacyMultiMineClient.active(m)&&mining!=null&&!mining.equals(p)){LegacyMultiMineClient.save(m,mining,destroyProgress);destroyProgress=oDestroyProgress=0;}}
 @Inject(method="continueDestroyBlock",at=@At("HEAD"),require=1)
 private void lb$continue(TilePosc p,Side side,double x,double y,CallbackInfo ci){var m=Minecraft.getMinecraft();if(LegacyMultiMineClient.active(m)&&mining!=null&&!mining.equals(p))LegacyMultiMineClient.save(m,mining,destroyProgress);}
 @Inject(method="setMineBlock",at=@At("TAIL"),require=1)
 private void lb$restore(TilePosc p,CallbackInfo ci){var m=Minecraft.getMinecraft();if(p==null||!LegacyMultiMineClient.active(m))return;float value=LegacyMultiMineClient.restore(m,p);if(value>destroyProgress)destroyProgress=oDestroyProgress=value;}
 @Inject(method="stopDestroyBlock",at=@At("HEAD"),require=1)
 private void lb$stop(CallbackInfo ci){var m=Minecraft.getMinecraft();if(LegacyMultiMineClient.active(m))LegacyMultiMineClient.save(m,mining,destroyProgress);}
 @Inject(method="useOrPlaceItemStackOnTile",at=@At("HEAD"),require=1)
 private void lb$right(Player p,World w,ItemStack s,TilePosc pos,Side side,double x,double y,CallbackInfoReturnable<Boolean> ci){LegacyMultiMineClient.remove(Minecraft.getMinecraft(),pos);}
 @Redirect(method="continueDestroyBlock",at=@At(value="INVOKE",target="Lnet/minecraft/core/block/Block;getStrength(Lnet/minecraft/core/world/World;Lnet/minecraft/core/world/pos/TilePosc;Lnet/minecraft/core/util/helper/Side;Lnet/minecraft/core/entity/player/Player;)F"),require=1)
 private float lb$mineSpeed(Block<?> b,World w,TilePosc p,Side side,Player player){return LegacyMultiMineClient.mineStrength(Minecraft.getMinecraft(),b.getStrength(w,p,side,player));}
}
