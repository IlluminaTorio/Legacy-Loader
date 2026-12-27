package com.legacybridge.client;
import net.minecraft.client.render.renderer.GLRenderer;
import net.minecraft.core.entity.EntityItem;
import net.minecraft.core.world.World;
public final class LegacySyntheticItemPreview73 extends EntityItem {
    public LegacySyntheticItemPreview73(World world){super(world);}
    @Override public byte getLightIndex(float partial){
        return world==null?GLRenderer.getLightIndex():super.getLightIndex(partial);
    }
}
