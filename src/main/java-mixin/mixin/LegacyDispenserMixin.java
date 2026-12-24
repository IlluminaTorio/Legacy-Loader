package com.legacybridge.mixin;
import net.minecraft.core.block.BlockLogicDispenser;
import net.minecraft.core.block.entity.TileEntityDispenser;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.util.helper.Direction;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePosc;
import org.joml.Vector3dc;
import java.util.Random;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;
                                                                          
                                                                              
@Mixin(value=BlockLogicDispenser.class,remap=false)
public abstract class LegacyDispenserMixin {
 @Inject(method="dispenseItem",at=@At(value="INVOKE",target="Lnet/minecraft/core/item/ItemStack;getItem()Lnet/minecraft/core/item/Item;"),locals=LocalCapture.CAPTURE_FAILHARD,cancellable=true,require=1)
 private void lb$legacyDispense(World world,TilePosc tilePos,Random random,CallbackInfo ci,Direction direction,int xOffset,int yOffset,int zOffset,TileEntityDispenser tileEntity,int stackIndex,ItemStack itemStack,Vector3dc pos){
  if(world.isClientSide||itemStack==null||itemStack.stackSize<=0||yOffset!=0)return;
  ItemStack one=itemStack.copy();one.stackSize=1;
  boolean handled=false;try{handled=net.minecraft.src.ModLoader.DispenseEntity(world,pos.x(),pos.y(),pos.z(),xOffset,zOffset,net.minecraft.src.ItemStack.of(one));}
  catch(RuntimeException|LinkageError failure){com.legacybridge.Logger.warn("[ModLoader] native dispense callback "+failure);}
  if(!handled)return;
  itemStack.consumeItem(null);
  if(itemStack.stackSize<=0)tileEntity.setItem(stackIndex,null);
  world.playBlockEvent(tilePos,1002,0);world.playBlockEvent(tilePos,2000,direction.id);ci.cancel();
 }
}
