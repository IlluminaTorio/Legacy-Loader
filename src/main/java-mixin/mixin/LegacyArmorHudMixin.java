package com.legacybridge.mixin;

import com.legacybridge.LegacyArmorHud;
import net.minecraft.client.gui.hud.component.HudComponentArmorBar;
import net.minecraft.client.render.texture.stitcher.TextureRegistry;
import net.minecraft.core.item.Item;
import net.minecraft.core.item.ItemStack;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(HudComponentArmorBar.class)
public abstract class LegacyArmorHudMixin {
    @Shadow private ItemStack getWornArmor(){throw new AssertionError();}
    @Inject(method="resolveItemIcon",at=@At("HEAD"),cancellable=true,require=1)
    private void legacy$variantArmorIcon(Item item,HudComponentArmorBar.ArmorState state,boolean flipped,CallbackInfoReturnable<String> ci){
        ItemStack stack=getWornArmor();
        if(stack==null||stack.getItem()!=item)return;
        String query=LegacyArmorHud.variantQuery(item,stack.getMetadata(),state.getRegistry(),flipped);
        if(query!=null&&TextureRegistry.hasSourceFile(query))ci.setReturnValue(query);
    }
}
