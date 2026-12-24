package com.legacybridge.client;

import net.minecraft.client.render.block.model.BlockModelStandard;
import net.minecraft.client.render.texture.stitcher.IconCoordinate;
import net.minecraft.client.render.texture.stitcher.TextureRegistry;
import net.minecraft.client.render.tessellator.TessellatorGeneral;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.BlockLogic;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.WorldSource;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.core.world.pos.TilePosc;
import org.jetbrains.annotations.NotNull;
import org.joml.primitives.AABBdc;

   
                                                                            
                                                 
  
                                                                    
                                                                         
                                                                          
                                            
                                                                             
                                     
  
                                                       
                                                                         
                                                                           
                                                                    
                                                                           
                                                                          
                                                                         
                                                                           
                                         
   
public class LegacyBlockModelDoor<T extends BlockLogic> extends BlockModelStandard<T> {

    private final String textureNsid;
    private final String[] metaTextureNsids;

    public LegacyBlockModelDoor(Block<T> block) {
        this(block, block.namespaceId().toString(), null);
    }

    public LegacyBlockModelDoor(Block<T> block, String textureNsid, String[] metaTextureNsids) {
        super(block);
        this.textureNsid = textureNsid;
        this.metaTextureNsids = metaTextureNsids;
    }

    @Override
    public IconCoordinate getBlockTextureFromSideAndMetadata(Side side, int meta) {
                                                                       
                                                                   
        String face = side == Side.BOTTOM ? "down" : side == Side.TOP ? "up" :
                side == Side.NORTH ? "north" : side == Side.SOUTH ? "south" :
                side == Side.WEST ? "west" : "east";
        String model = metaTextureNsids == null ? null : metaTextureNsids[meta & 15];
        if (model == null && metaTextureNsids != null) model = metaTextureNsids[0];
        if (model != null) {
            IconCoordinate variant = LegacyTextureLookup.find(model + "_" + face);
            if(variant!=null)return variant;
        }
        IconCoordinate tex = LegacyTextureLookup.find(textureNsid + "_" + face);
        if(tex==null)tex=LegacyTextureLookup.find(textureNsid);
        if (tex != null) return tex;
        return super.getBlockTextureFromSideAndMetadata(side, meta);
    }

    @Override
    public boolean render(@NotNull TessellatorGeneral tessellator, @NotNull WorldSource worldSource, @NotNull TilePosc tilePos) {
        tessellator.setLightmapCoord2i(15, 15);
        tessellator.setColorOpaque3f(1.0f, 1.0f, 1.0f);
        AABBdc bounds = this.block.getBoundsFromState(worldSource, tilePos);
        TilePos queryPos = new TilePos();
        boolean aboveIsDoor = worldSource.getBlockType((TilePosc) tilePos.up(queryPos)) == this.block;
        boolean belowIsDoor = worldSource.getBlockType((TilePosc) tilePos.down(queryPos)) == this.block;
        int meta = worldSource.getBlockData(tilePos);
        if (!belowIsDoor) {
            renderBlocks.renderBottomFace(tessellator, bounds, tilePos,
                    this.getBlockTextureFromSideAndMetadata(Side.BOTTOM, meta));
        }
        if (!aboveIsDoor) {
            renderBlocks.renderTopFace(tessellator, bounds, tilePos,
                    this.getBlockTextureFromSideAndMetadata(Side.TOP, meta));
        }
        LegacyBlockModelDoor.renderBlocks.flipTexture = this.shouldFlipTexture(Side.NORTH, meta);
        IconCoordinate texture = this.getBlockTextureFromSideAndMetadata(Side.NORTH, meta);
        renderBlocks.renderNorthFace(tessellator, bounds, tilePos, texture);
        LegacyBlockModelDoor.renderBlocks.flipTexture = false;
        LegacyBlockModelDoor.renderBlocks.flipTexture = this.shouldFlipTexture(Side.SOUTH, meta);
        texture = this.getBlockTextureFromSideAndMetadata(Side.SOUTH, meta);
        renderBlocks.renderSouthFace(tessellator, bounds, tilePos, texture);
        LegacyBlockModelDoor.renderBlocks.flipTexture = false;
        LegacyBlockModelDoor.renderBlocks.flipTexture = this.shouldFlipTexture(Side.WEST, meta);
        texture = this.getBlockTextureFromSideAndMetadata(Side.WEST, meta);
        renderBlocks.renderWestFace(tessellator, bounds, tilePos, texture);
        LegacyBlockModelDoor.renderBlocks.flipTexture = false;
        LegacyBlockModelDoor.renderBlocks.flipTexture = this.shouldFlipTexture(Side.EAST, meta);
        texture = this.getBlockTextureFromSideAndMetadata(Side.EAST, meta);
        renderBlocks.renderEastFace(tessellator, bounds, tilePos, texture);
        LegacyBlockModelDoor.renderBlocks.flipTexture = false;
        return true;
    }

    @Override
    public boolean shouldItemRender3d() {
        return false;
    }

                                                                 
                                                                            
    protected int rotationOf(int meta) {
        int facing = meta & 3;
        boolean open = (meta & 4) != 0;
                                                                            
                                                                               
        return open ? facing : (facing + 3) & 3;
    }

    protected boolean shouldFlipTexture(@NotNull Side side, int meta) {
        if (side == Side.TOP || side == Side.BOTTOM) {
            return false;
        }
        int state = this.rotationOf(meta);
        int l = state / 2 + (side.id & 1 ^ state);
        if ((state == 0 || state == 2) ^ side.id <= 3) {
            return false;
        }
        return ((l += (meta & 4) / 4) & 1) != 0;
    }
}
