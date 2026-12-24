package com.legacybridge.mixin;

import com.legacybridge.LegacyBetaTweaksCompat;
import net.minecraft.core.block.BlockLogic;
import net.minecraft.core.block.BlockLogicTNT;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.Item;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePosc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

                                                                                                           
@Mixin(BlockLogic.class)
public class LegacyBetaTweaksTntMixin {
    @Unique private boolean legacybridge$nativeBetaTnt(World world,Player player){
        return (Object)this==Blocks.TNT.getLogic() && !world.isClientSide && player.getGamemode().hasItemDrops() && LegacyBetaTweaksCompat.stockTntEnabled();
    }
    @Inject(method="onDestroyedByPlayer",at=@At("HEAD"),require=1)
    private void legacybridge$igniteBetaTnt(World world,TilePosc pos,Side side,int data,Player player,Item item,CallbackInfo ci){
        if(legacybridge$nativeBetaTnt(world,player))((BlockLogicTNT)(Object)this).ignite(world,pos,true);
    }
    @Inject(method="onHarvest",at=@At("HEAD"),cancellable=true,require=1)
    private void legacybridge$noDuplicateTntDrop(World world,Player player,TilePosc pos,int data,TileEntity tile,CallbackInfo ci){
        if(legacybridge$nativeBetaTnt(world,player)){
            player.addStat(Blocks.TNT.getStat("stat_mined"),1);
            ci.cancel();
        }
    }
}
