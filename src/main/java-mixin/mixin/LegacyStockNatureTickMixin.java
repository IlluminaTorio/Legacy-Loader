package com.legacybridge.mixin;
import java.util.Random;
import net.minecraft.core.block.BlockLogic;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePosc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(BlockLogic.class)
public abstract class LegacyStockNatureTickMixin{
 @Inject(method="updateTick(Lnet/minecraft/core/world/World;Lnet/minecraft/core/world/pos/TilePosc;Ljava/util/Random;Z)V",at=@At("HEAD"),require=1)
 private void lb$sourceInfection(World w,TilePosc p,Random random,boolean flag,CallbackInfo ci){com.legacybridge.LegacyNetherInfection.tick(w,p,random);com.legacybridge.LegacyNatureOverhaul.tick(w,p,random);}
 @Inject(method="onHarvest",at=@At("TAIL"),require=1)
 private void lb$lumberjack(World w,net.minecraft.core.entity.player.Player p,TilePosc pos,int data,net.minecraft.core.block.entity.TileEntity tile,CallbackInfo ci){
   if((Object)this instanceof net.minecraft.core.block.BlockLogicLog)com.legacybridge.LegacyNatureOverhaul.harvested(w,pos,p);
 }
}
