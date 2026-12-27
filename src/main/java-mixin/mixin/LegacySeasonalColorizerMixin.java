package com.legacybridge.mixin;

import java.util.List;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.colorizer.ColorMap;
import net.minecraft.client.render.colorizer.Colorizer;
import net.minecraft.client.render.colorizer.Colorizers;
import net.minecraft.client.render.texturepack.TexturePack;
import net.minecraft.client.render.texturepack.TexturePackDefault;
import net.minecraft.core.world.season.Season;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Colorizer.class)
public abstract class LegacySeasonalColorizerMixin {
    @Shadow @Final public String name;
    @Shadow private ColorMap defaultColor;
    @Shadow private TexturePack texturePack;

    @Inject(method="setup",at=@At("TAIL"))
    private void legacybridge$seasonalDefault(Minecraft minecraft,List<Season> seasons,CallbackInfo ci){
        if(!(texturePack instanceof TexturePackDefault)||defaultColor==null
                ||Set.of("grass","water","sky","stars","fog","oak","birch","pine","cherry","shrub","eucalyptus","cacao","thorn","palm").contains(name))return;
        if(!com.legacybridge.bridge.LegacyBTA73Bridge.hasLegacySeasonalColormap(name))return;
        for(int rgb:defaultColor.buffer)if((rgb&0xffffff)!=0xffffff)return;
        try{
            ColorMap summer=Colorizers.loadColorData(texturePack,"/assets/minecraft/textures/colormap/"+name+"/overworld_summer.png");
            if(summer==null)return;
            boolean nonGray=false;
            for(int rgb:summer.buffer){
                int r=(rgb>>16)&255,g=(rgb>>8)&255,b=rgb&255;
                if(r!=g||g!=b){nonGray=true;break;}
            }
            if(nonGray){
                defaultColor=summer;
                com.legacybridge.Logger.info("[bta73] legacy seasonal colormap "+name+": authored summer fallback");
            }
        }catch(RuntimeException|LinkageError failure){
            com.legacybridge.Logger.warn("[bta73] legacy seasonal colormap fallback unavailable for "+name+": "+failure);
        }
    }
}
