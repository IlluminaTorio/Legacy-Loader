package com.legacybridge.mixin;
import com.legacybridge.LegacyMoreOresLavaCompat;
import net.minecraft.core.block.BlockLogic;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.enums.EnumDropCause;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePosc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value=BlockLogic.class,remap=false)
public abstract class LegacyMoreOresLavaHarvestMixin {
    @Redirect(method="dropWithCause(Lnet/minecraft/core/world/World;Lnet/minecraft/core/enums/EnumDropCause;Lnet/minecraft/core/world/pos/TilePosc;ILnet/minecraft/core/block/entity/TileEntity;Lnet/minecraft/core/entity/player/Player;)V",
      at=@At(value="INVOKE",target="Lnet/minecraft/core/block/BlockLogic;getBreakResult(Lnet/minecraft/core/world/World;Lnet/minecraft/core/enums/EnumDropCause;Lnet/minecraft/core/world/pos/TilePosc;ILnet/minecraft/core/block/entity/TileEntity;)[Lnet/minecraft/core/item/ItemStack;"),require=1)
    private ItemStack[] lb$moreOresLavaDrop(BlockLogic logic,World world,EnumDropCause cause,TilePosc pos,int data,TileEntity te,
        World methodWorld,EnumDropCause methodCause,TilePosc methodPos,int methodData,TileEntity methodTe,Player player){
        var result=LegacyMoreOresLavaCompat.drops(logic,world,cause,player);
        return result==null?logic.getBreakResult(world,cause,pos,data,te):result;
    }
}
