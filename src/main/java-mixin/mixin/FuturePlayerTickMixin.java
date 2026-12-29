package com.legacybridge.mixin;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.TickType;
import net.minecraft.client.Minecraft;
import net.minecraft.core.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value=Player.class,remap=false)
public abstract class FuturePlayerTickMixin {
    @Inject(method="tick()V",at=@At("HEAD"),require=1)
    private void ll$playerStart(CallbackInfo ci){ll$notifyPlayer(true);}
    @Inject(method="tick()V",at=@At("RETURN"),require=1)
    private void ll$playerEnd(CallbackInfo ci){ll$notifyPlayer(false);}
    private void ll$notifyPlayer(boolean start){
        var fml=FMLCommonHandler.instance();
        if(!fml.hasTickHandlers())return;
        var game=Minecraft.getMinecraft();
        if(game!=null && game.thePlayer==(Object)this)fml.tick(TickType.PLAYER,start,(Player)(Object)this);
    }
}
