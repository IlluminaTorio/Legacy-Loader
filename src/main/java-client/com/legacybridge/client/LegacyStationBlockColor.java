package com.legacybridge.client;
import net.minecraft.client.render.block.color.BlockColor;
import net.minecraft.core.world.WorldSource;
import net.minecraft.core.world.pos.TilePosc;
import com.legacybridge.bridge.LegacyStationBlockColors;
public final class LegacyStationBlockColor extends BlockColor {
    private final net.minecraft.src.Block source;
    public LegacyStationBlockColor(net.minecraft.src.Block source){this.source=source;}
    @Override public int getWorldColor(WorldSource world,TilePosc pos,int tintIndex){return LegacyStationBlockColors.color(source,world,pos,tintIndex,0);}
    @Override public int getFallbackColor(int meta,int tintIndex){return LegacyStationBlockColors.color(source,null,null,tintIndex,meta);}
}
