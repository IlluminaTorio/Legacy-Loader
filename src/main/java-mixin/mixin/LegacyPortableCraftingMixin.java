package com.legacybridge.mixin;

import com.legacybridge.LegacyPortableWorkbench;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.Item;
import net.minecraft.core.player.inventory.container.ContainerInventory;
import net.minecraft.core.player.inventory.menu.MenuCrafting;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePosc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MenuCrafting.class)
public abstract class LegacyPortableCraftingMixin {
    @Unique private Item legacybridge$portableKit;
    @Unique private World legacybridge$portableWorld;
    @Inject(method="<init>",at=@At("TAIL"))
    private void legacybridge$onOpen(ContainerInventory inventory,World world,TilePosc pos,CallbackInfo ci){
        Item kit=LegacyPortableWorkbench.openingItem();
        if(kit!=null){legacybridge$portableKit=kit;legacybridge$portableWorld=world;}
    }
    @Inject(method="stillValid",at=@At("HEAD"),cancellable=true)
    private void legacybridge$valid(Player player,CallbackInfoReturnable<Boolean> cir){
        if(legacybridge$portableKit==null)return;
        boolean present=false;
        if(player!=null&&player.world==legacybridge$portableWorld&&!player.isRemoved())
            for(int i=0;i<36;i++){var stack=player.inventory.getItem(i);if(stack!=null&&stack.stackSize>0&&stack.getItem()==legacybridge$portableKit){present=true;break;}}
        cir.setReturnValue(present);
    }
}
