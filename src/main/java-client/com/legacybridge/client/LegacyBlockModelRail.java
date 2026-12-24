package com.legacybridge.client;

import net.minecraft.client.render.block.model.BlockModelStandard;
import net.minecraft.client.render.texture.stitcher.IconCoordinate;
import net.minecraft.client.render.texture.stitcher.TextureRegistry;
import net.minecraft.client.render.tessellator.TessellatorGeneral;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.BlockLogic;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.WorldSource;
import net.minecraft.core.world.pos.TilePosc;

import org.jetbrains.annotations.NotNull;

   
                                                                           
                                                                             
                                                                        
                                                                        
                                                                           
                                                                             
                                                                             
                                                           
  
                                                                               
                                                                               
                                                
   
public class LegacyBlockModelRail<T extends BlockLogic> extends BlockModelStandard<T> {

    private final String textureNsid;
    private final Object shimBlock;

    public LegacyBlockModelRail(Block<T> block, Object shimBlock, String textureNsid) {
        super(block);
        this.shimBlock = shimBlock;
        this.textureNsid = textureNsid;
    }

    @Override
    public boolean render(@NotNull TessellatorGeneral tessellator, @NotNull WorldSource source,
                          @NotNull TilePosc pos) {
        int data = source.getBlockData(pos) & 0xF;
        IconCoordinate icon = getBlockTextureFromSideAndMetadata(Side.BOTTOM, data);
        int meta = geometryMetadata(textureNsid, shimBlock.getClass().getName(), data);
        if (icon == null) return false;
        try {
            tessellator.setLightmapCoord1i((int) this.block.getLightIndex(source, pos));
        } catch (Throwable ignored) {
        }
        tessellator.setColorOpaque3f(1.0f, 1.0f, 1.0f);

        double minU = icon.getIconUMin();
        double maxU = icon.getIconUMax();
        double minV = icon.getIconVMin();
        double maxV = icon.getIconVMax();

                                                                      
        float x1 = pos.x() + 1, x2 = pos.x() + 1, x3 = pos.x(), x4 = pos.x();
        float z1 = pos.z(), z2 = pos.z() + 1, z3 = pos.z() + 1, z4 = pos.z();
        float h = 0.0625f;
        float y1 = pos.y() + h, y2 = y1, y3 = y1, y4 = y1;
        if (meta == 1 || meta == 2 || meta == 3 || meta == 7) {
                                                            
            x1 = x4 = pos.x() + 1;
            x2 = x3 = pos.x();
            z1 = z2 = pos.z() + 1;
            z3 = z4 = pos.z();
        } else if (meta == 8) {
            x1 = x2 = pos.x();
            x3 = x4 = pos.x() + 1;
            z1 = z4 = pos.z() + 1;
            z2 = z3 = pos.z();
        } else if (meta == 9) {
            x1 = x4 = pos.x();
            x2 = x3 = pos.x() + 1;
            z1 = z2 = pos.z();
            z3 = z4 = pos.z() + 1;
        }
        if (meta == 2 || meta == 4) {
            y1 += 1.0f;
            y4 += 1.0f;
        } else if (meta == 3 || meta == 5) {
            y2 += 1.0f;
            y3 += 1.0f;
        }
                                                          
        tessellator.addVertexWithUV(x1, y1, z1, maxU, minV);
        tessellator.addVertexWithUV(x2, y2, z2, maxU, maxV);
        tessellator.addVertexWithUV(x3, y3, z3, minU, maxV);
        tessellator.addVertexWithUV(x4, y4, z4, minU, minV);
        tessellator.addVertexWithUV(x4, y4, z4, minU, minV);
        tessellator.addVertexWithUV(x3, y3, z3, minU, maxV);
        tessellator.addVertexWithUV(x2, y2, z2, maxU, maxV);
        tessellator.addVertexWithUV(x1, y1, z1, maxU, minV);
        return true;
    }

                                                                             
                                                                        
                                                                               
                                                                                 
    public static int geometryMetadata(String namespace, String className, int data) {
        if (namespace.startsWith("train:") && ("BlockDetectorRailLoco".equals(className)
                || "BlockDetectorRailFreight".equals(className)
                || "BlockDetectorRailPassenger".equals(className))) return data & 7;
        return data & 15;
    }

                                                                                
    @Override
    public IconCoordinate getBlockTextureFromSideAndMetadata(@NotNull Side side, int data) {
                                                                             
                                                                            
                                                                          
        if (textureNsid.startsWith("train:") && ("BlockDetectorRailLoco".equals(shimBlock.getClass().getName())
                || "BlockDetectorRailPassenger".equals(shimBlock.getClass().getName())
                || "BlockDetectorRailFreight".equals(shimBlock.getClass().getName()))) {
            IconCoordinate icon = LegacyTextureLookup.find(textureNsid);
            if (icon != null) return icon;
        }
        IconCoordinate c = null;
        try {
            c = LegacyTextureLookup.find(textureNsid + "_m" + (data & 0xF) + "_north");
        } catch (Throwable ignored) {
        }
        if (c != null) return c;
        try {
            c = LegacyTextureLookup.find(textureNsid);
        } catch (Throwable ignored) {
        }
        if (c != null) return c;
        return super.getBlockTextureFromSideAndMetadata(side, data);
    }

    @Override
    public boolean shouldItemRender3d() {
        return false;
    }
}
