package com.legacybridge.client;

import net.minecraft.client.render.block.color.BlockColor;
import net.minecraft.core.world.WorldSource;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.core.world.pos.TilePosc;

   
                                                                             
                      
  
                                                                             
                                                                              
                                                                         
                                                                             
                                                                           
                                                                         
                                                                      
                                                                         
  
                                                                          
                                                                   
                                                                           
                                                                          
  
                                                                            
                                                 
   
public final class LegacyBlockColor extends BlockColor {

    private final net.minecraft.src.Block shim;
    private boolean warned;

    public LegacyBlockColor(net.minecraft.src.Block shim) {
        this.shim = shim;
    }

    @Override
    public int getWorldColor(WorldSource source, TilePosc pos, int tintIndex) {
        if (source == null || pos == null) return 0xffffff;
        int x = xOf(pos), y = yOf(pos), z = zOf(pos);
        try {
                                                                                 
                                                                              
                                                          
                                                                          
                                                                       
            net.minecraft.src.IBlockAccess access=source instanceof net.minecraft.src.IBlockAccess a?a:
                    (shim.getClass().getName().equals("BlockColor")||com.legacybridge.LegacyPremiumWoodCompat.leaves("betterwood",shim))?new LegacyBlockAccessView(source):null;
            if (access != null) {
                int biome = shim.colorMultiplier(access, x, y, z);
                if (biome != 0xffffff) return biome;
            }
                                                                 
            int meta = metaOf(source, pos);
            int fixed = shim.getRenderColor(meta);
            if (fixed != 0xffffff) return fixed;
        } catch (Throwable t) {
            if (!warned) {
                warned = true;
                com.legacybridge.Logger.warn("[tint] color hook failed for "
                        + shim.getClass().getName() + ": " + t);
            }
        }
        return 0xffffff;
    }

                                                                                  
    @Override
    public int getFallbackColor(int meta, int tintIndex) {
        try {
            int fixed = shim.getRenderColor(meta);
            if (fixed != 0xffffff) return fixed;
        } catch (Throwable ignored) {
        }
        return 0xffffff;
    }

    private static int xOf(TilePosc pos) {
        if (pos instanceof TilePos) return ((TilePos) pos).x;
        return (int) reflectCoordinate(pos, "x");
    }

    private static int yOf(TilePosc pos) {
        if (pos instanceof TilePos) return ((TilePos) pos).y;
        return (int) reflectCoordinate(pos, "y");
    }

    private static int zOf(TilePosc pos) {
        if (pos instanceof TilePos) return ((TilePos) pos).z;
        return (int) reflectCoordinate(pos, "z");
    }

    private static double reflectCoordinate(TilePosc pos, String name) {
        try {
            Object r = pos.getClass().getMethod(name).invoke(pos);
            return ((Number) r).doubleValue();
        } catch (Throwable t) {
            return 0;
        }
    }

    private static int metaOf(WorldSource source, TilePosc pos) {
        try {
            return source.getBlockData(pos);
        } catch (Throwable t) {
            return 0;
        }
    }
}
