package com.legacybridge.mixin;
import com.legacybridge.LegacyAetherDimension;
import net.minecraft.core.world.PortalHandler;
import net.minecraft.core.world.World;
import net.minecraft.core.world.Dimension;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.util.helper.DyeColor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(value=PortalHandler.class,remap=false)
public abstract class LegacyAetherPortalHandlerMixin{
    @Inject(method="teleportEntity",at=@At("HEAD"),cancellable=true)
    private void aetherPortal(World w,Entity e,DyeColor color,Dimension old,Dimension target,CallbackInfo ci){
        if(com.legacybridge.bridge.LegacyNfcCheeseland.teleport(w,e,old,target)||com.legacybridge.LegacyMangoTwilightDimension.teleport(w,e,old,target)||com.legacybridge.LegacyLabyrinthDimension.teleport(w,e,old,target)||com.legacybridge.LegacyNamekDimension.teleport(w,e,old,target)||LegacyAetherDimension.teleport(w,e,old,target)||com.legacybridge.LegacyBiosphereDimension.teleport(w,e,old,target)||com.legacybridge.LegacyFlatLandDimension.teleport(w,e,old,target)||com.legacybridge.LegacyPagamosDimension.teleport(w,e,old,target)||com.legacybridge.LegacyMoonDimension.teleport(w,e,old,target))ci.cancel();
    }
}
