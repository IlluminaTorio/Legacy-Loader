package com.legacybridge.mixin;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.TickType;
import net.minecraft.client.Minecraft;
import net.minecraft.core.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value=World.class,remap=false)
public abstract class FutureWorldTickMixin {
    @Inject(method="tick()V",at=@At("HEAD"),require=1)
    private void ll$worldStart(CallbackInfo ci){ll$notifyWorld(true);}
    @Inject(method="tick()V",at=@At("RETURN"),require=1)
    private void ll$worldEnd(CallbackInfo ci){ll$notifyWorld(false);}
    private void ll$notifyWorld(boolean start){
        var fml=FMLCommonHandler.instance();
        if(!fml.hasTickHandlers())return;
        var game=Minecraft.getMinecraft();
        if(game==null || game.currentWorld!=(Object)this)return;
        if(start)fml.tick(TickType.GAME,true,game.timer.partialTicks);
        fml.tick(TickType.WORLD,start,(World)(Object)this);
        if(!start)fml.tick(TickType.GAME,false,game.timer.partialTicks);
    }
}
