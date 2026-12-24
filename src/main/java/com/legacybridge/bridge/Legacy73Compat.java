package com.legacybridge.bridge;

import java.lang.reflect.Field;

   
                                                                           
                                                                          
                                                                            
                                                                           
   
public final class Legacy73Compat {

    private Legacy73Compat() {
    }

                                                                         
                                                            
                                                                          
                                                                             
                                                                             
                                                         
    public static float getBlockBrightness(Object modelReceiver,
                    net.minecraft.core.world.WorldSource source, int x, int y, int z) {
        try {
            Object renderBlocks = sharedRenderBlocks();
            if (renderBlocks != null) {
                Object out = renderBlocks.getClass()
                        .getMethod("getBlockBrightness",
                                        net.minecraft.core.world.WorldSource.class,
                                        net.minecraft.core.world.pos.TilePosc.class)
                        .invoke(renderBlocks, source,
                                        (net.minecraft.core.world.pos.TilePosc) new net.minecraft.core.world.pos.TilePos(x, y, z));
                return out instanceof Float ? (Float) out : 1.0f;
            }
        } catch (Throwable t) {
            com.legacybridge.Logger.warn("[bta73-compat] getBlockBrightness failed: " + t);
        }
        return 1.0f;
    }

                                                                        
                                                                       
                                                                         
                                                                        
                                          
    public static boolean isLightmapEnabled() {
        return false;
    }

                                                                           
                                                                          
                                                                           
                                                                   
    public static net.minecraft.core.util.phys.AABB getBlockBoundsFromState(
                    Object blockReceiver, net.minecraft.core.world.WorldSource source, int x, int y, int z) {
        try {
            if (blockReceiver instanceof net.minecraft.core.block.Block) {
                org.joml.primitives.AABBdc r = ((net.minecraft.core.block.Block) blockReceiver)
                                .getBoundsFromState(source, new net.minecraft.core.world.pos.TilePos(x, y, z));
                return net.minecraft.core.util.phys.AABB.getPermanentBB(
                                r.minX(), r.minY(), r.minZ(), r.maxX(), r.maxY(), r.maxZ());
            }
        } catch (Throwable t) {
            com.legacybridge.Logger.warn("[bta73-compat] getBlockBoundsFromState failed: " + t);
        }
        return net.minecraft.core.util.phys.AABB.getPermanentBB(0, 0, 0, 1, 1, 1);
    }

                                                                         
                                                                   
    public static net.minecraft.core.block.Block blockFromId(int id) {
        try {
            if (id <= 0 || id >= net.minecraft.core.block.Blocks.blocksList.length) return null;
            return net.minecraft.core.block.Blocks.blocksList[id];
        } catch (Throwable t) {
            return null;
        }
    }

                                                                       
                                              
    public static boolean isLightmapEnabledS() {
        return isLightmapEnabled();
    }

                                                                              
                                                                           
                                                                       
                                                                           
                                                                  
                                                                         
                                                                          
                                                                         
                                                                    
                                                                            
                                                                          
                                                                        

    public static void tessSetColorOpaqueF(Object tessellator, float r, float g, float b) {
        try {
            if (r > 1.0F || g > 1.0F || b > 1.0F) { r /= 255.0F; g /= 255.0F; b /= 255.0F; }
            if (r < 0.0F) r = 0.0F; if (r > 1.0F) r = 1.0F;
            if (g < 0.0F) g = 0.0F; if (g > 1.0F) g = 1.0F;
            if (b < 0.0F) b = 0.0F; if (b > 1.0F) b = 1.0F;
            ((net.minecraft.client.render.tessellator.TessellatorGeneral) tessellator)
                            .setColorOpaque3f(r, g, b);
        } catch (Throwable t) {
            com.legacybridge.Logger.warn("[bta73-compat] setColorOpaque_F failed: " + t);
        }
    }

    public static void tessSetColorRGBAF(Object tessellator, float r, float g, float b, float a) {
        try {
            if (r > 1.0F || g > 1.0F || b > 1.0F || a > 1.0F) {
                r /= 255.0F; g /= 255.0F; b /= 255.0F; a /= 255.0F;
            }
            if (r < 0.0F) r = 0.0F; if (r > 1.0F) r = 1.0F;
            if (g < 0.0F) g = 0.0F; if (g > 1.0F) g = 1.0F;
            if (b < 0.0F) b = 0.0F; if (b > 1.0F) b = 1.0F;
            if (a < 0.0F) a = 0.0F; if (a > 1.0F) a = 1.0F;
            ((net.minecraft.client.render.tessellator.TessellatorGeneral) tessellator)
                            .setColor4f(r, g, b, a);
        } catch (Throwable t) {
            com.legacybridge.Logger.warn("[bta73-compat] setColorRGBA_F failed: " + t);
        }
    }

                                                                               
                                                         
                                                                            
                                                           
                                                                        
                                                                           
                                                                            
                                                                           
                                                                           
                        

                                                                      
                                                 
    private static int flowerGenDepth;

    public static void enterFlowerGen() { flowerGenDepth++; }

    public static void exitFlowerGen() { if (flowerGenDepth > 0) flowerGenDepth--; }

                                                                      
                                                                       
                                         
    public static void resetFlowerGen() { flowerGenDepth = 0; }

                                                                     
                                                                         
                                       
    public static net.minecraft.core.block.Block blockOrAir(int id) {
        net.minecraft.core.block.Block b = blockFromId(id);
        if (b != null) return b;
        try {
            return net.minecraft.core.block.Blocks.AIR;
        } catch (Throwable t) {
            return null;
        }
    }

                                                                         
                               
                                                                          
                                                                           
                                         
                                                                           
                                                                        
                                                                        
                                                                         
                                                                        
                                           
    public static boolean flowerCanStay(Object logic, net.minecraft.core.world.World w,
                    net.minecraft.core.world.pos.TilePosc pos) {
        try {
            if (w == null || pos == null) return true;
            if (flowerGenDepth > 0 && w.canBlockSeeSky(pos)) return false;
            net.minecraft.core.world.pos.TilePos tmp = new net.minecraft.core.world.pos.TilePos();
            net.minecraft.core.block.Block below = w.getBlockType(pos.down(tmp));
            java.lang.reflect.Method m = mayPlaceOnMethod(logic.getClass());
            Object r = m == null ? null : m.invoke(logic, below);
            return !(r instanceof Boolean) || (Boolean) r;
        } catch (Throwable t) {
            return true;                                                
        }
    }

    private static final java.util.Map<Class<?>, java.lang.reflect.Method> MAY_PLACE_ON_CACHE =
                    new java.util.concurrent.ConcurrentHashMap<Class<?>, java.lang.reflect.Method>();

    private static java.lang.reflect.Method mayPlaceOnMethod(Class<?> cls) {
        java.lang.reflect.Method m = MAY_PLACE_ON_CACHE.get(cls);
        if (m != null) return m;
        try {
            m = cls.getMethod("mayPlaceOn", net.minecraft.core.block.Block.class);
            m.setAccessible(true);
        } catch (Throwable t) {
            m = null;
        }
        MAY_PLACE_ON_CACHE.put(cls, m);
        return m;
    }

                                                                               
                                                                      
                                                                        
                                                                     
                                                                       
                                                                   
                                                                        
                                                                         

    public static void renderTopFace(Object receiver, Object tess, Object bounds,
                    double x, double y, double z, Object tex) {
        face("renderTopFace", tess, bounds, x, y, z, tex);
    }

    public static void renderBottomFace(Object receiver, Object tess, Object bounds,
                    double x, double y, double z, Object tex) {
        face("renderBottomFace", tess, bounds, x, y, z, tex);
    }

    public static void renderNorthFace(Object receiver, Object tess, Object bounds,
                    double x, double y, double z, Object tex) {
        face("renderNorthFace", tess, bounds, x, y, z, tex);
    }

    public static void renderSouthFace(Object receiver, Object tess, Object bounds,
                    double x, double y, double z, Object tex) {
        face("renderSouthFace", tess, bounds, x, y, z, tex);
    }

    public static void renderWestFace(Object receiver, Object tess, Object bounds,
                    double x, double y, double z, Object tex) {
        face("renderWestFace", tess, bounds, x, y, z, tex);
    }

    public static void renderEastFace(Object receiver, Object tess, Object bounds,
                    double x, double y, double z, Object tex) {
        face("renderEastFace", tess, bounds, x, y, z, tex);
    }

    private static void face(String name, Object tess, Object bounds,
                    double x, double y, double z, Object tex) {
        try {
            Object rb = sharedRenderBlocks();
            if (rb == null) return;
            org.joml.primitives.AABBdc b = toAabbdc(bounds);
            rb.getClass().getMethod(name,
                            net.minecraft.client.render.tessellator.TessellatorGeneral.class,
                            org.joml.primitives.AABBdc.class,
                            double.class, double.class, double.class,
                            net.minecraft.client.render.texture.stitcher.IconCoordinate.class)
                            .invoke(rb, tess, b, x, y, z, tex);
        } catch (Throwable t) {
            com.legacybridge.Logger.warn("[bta73-compat] " + name + " failed: " + t);
        }
    }

                                                              
    private static org.joml.primitives.AABBdc toAabbdc(Object aabb) {
        if (aabb == null) return null;
        if (aabb instanceof org.joml.primitives.AABBdc) return (org.joml.primitives.AABBdc) aabb;
        try {
            Class<?> c = aabb.getClass();
            double minX = c.getField("minX").getDouble(aabb);
            double minY = c.getField("minY").getDouble(aabb);
            double minZ = c.getField("minZ").getDouble(aabb);
            double maxX = c.getField("maxX").getDouble(aabb);
            double maxY = c.getField("maxY").getDouble(aabb);
            double maxZ = c.getField("maxZ").getDouble(aabb);
            return new org.joml.primitives.AABBd(minX, minY, minZ, maxX, maxY, maxZ);
        } catch (Throwable t) {
            return new org.joml.primitives.AABBd(0, 0, 0, 1, 1, 1);
        }
    }

                                                                           
                                                                             
    public static int getLightmapCoord(Object blockReceiver,
                    net.minecraft.core.world.WorldSource source, int x, int y, int z) {
        return 0;
    }

    private static Object sharedRenderBlocks;
    private static boolean renderBlocksResolved;

                                                                             
                                                                      
    private static Object sharedRenderBlocks() {
        if (renderBlocksResolved) return sharedRenderBlocks;
        renderBlocksResolved = true;
        try {
            Class<?> std = Class.forName("net.minecraft.client.render.block.model.BlockModelStandard");
            for (Class<?> k = std; k != null; k = k.getSuperclass()) {
                try {
                    Field f = k.getDeclaredField("renderBlocks");
                    f.setAccessible(true);
                    sharedRenderBlocks = f.get(null);
                    return sharedRenderBlocks;
                } catch (NoSuchFieldException ignored) {
                }
            }
        } catch (Throwable t) {
            com.legacybridge.Logger.warn("[bta73-compat] renderBlocks lookup failed: " + t);
        }
        return null;
    }

                                                                              
                                                                            
                                                                       
                                                                             
                                                                     
                                                       
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void createEntity(Class entityClass,
                    net.minecraft.core.util.collection.NamespaceID id, String legacyGuidebookKey) {
        try {
            Object dispatcher = Class.forName("net.minecraft.core.entity.EntityDispatcher")
                            .getMethod("getInstance").invoke(null);
            Class<?> factoryCls = Class.forName("net.minecraft.core.entity.factories.EntityFactory");
                                                                           
                                                                     
            Object factory = java.lang.reflect.Proxy.newProxyInstance(
                            Legacy73Compat.class.getClassLoader(),
                            new Class<?>[]{factoryCls},
                            (proxy, method, args) -> {
                                if ("createEntity".equals(method.getName())) {
                                    Object world = args != null && args.length > 0 ? args[0] : null;
                                    return entityClass.getConstructor(
                                                    net.minecraft.core.world.World.class).newInstance(world);
                                }
                                if ("toString".equals(method.getName())) return "Legacy73CompatEntityFactory";
                                if ("hashCode".equals(method.getName())) return System.identityHashCode(proxy);
                                if ("equals".equals(method.getName())) return proxy == args[0];
                                return null;
                            });
            dispatcher.getClass()
                            .getMethod("addMapping", Class.class,
                                            net.minecraft.core.util.collection.NamespaceID.class, factoryCls,
                                            String.class)
                            .invoke(dispatcher, entityClass, id, factory, legacyGuidebookKey);
        } catch (Throwable t) {
            com.legacybridge.Logger.warn("[bta73-compat] createEntity(" + entityClass + ") failed: " + t);
        }
    }

                                                                           
                                                                         
                                                                             
                                                                              
                                   
                                                            
                                                                            
                                                                               
    public static org.joml.primitives.AABBdc wrapAABB(net.minecraft.core.util.phys.AABB r) {
        if (r == null) return null;
        try {
            double x0 = Math.min(r.minX, r.maxX), x1 = Math.max(r.minX, r.maxX);
            double y0 = Math.min(r.minY, r.maxY), y1 = Math.max(r.minY, r.maxY);
            double z0 = Math.min(r.minZ, r.maxZ), z1 = Math.max(r.minZ, r.maxZ);
            return new org.joml.primitives.AABBd(x0, y0, z0, x1, y1, z1);
        } catch (Throwable t) {
            return null;
        }
    }

                                                                              
                                                                              
                                                                         
                                                                        
                                                                           
                                                                        
                                                              
    public static volatile int SETBLOCK73_CALLS = 0;
    public static volatile int LAST_SETBLOCK73_ID = -1;
    public static volatile int LAST_SETBLOCK73_X = Integer.MIN_VALUE;

    public static boolean setBlock73(Object world, int x, int y, int z, int id) {
        SETBLOCK73_CALLS++;
        LAST_SETBLOCK73_ID = id;
        LAST_SETBLOCK73_X = x;
        if (world instanceof net.minecraft.core.world.World) {
            return LegacyEngineBridge.setBlock((net.minecraft.core.world.World) world, x, y, z, id);
        }
        return false;
    }

                                                 
    public static boolean setBlockAndMeta73(Object world, int x, int y, int z, int id, int meta) {
        if (world instanceof net.minecraft.core.world.World) {
            return LegacyEngineBridge.setBlockAndMetadata((net.minecraft.core.world.World) world, x, y, z, id, meta);
        }
        return false;
    }

                                             
    public static boolean setBlockMeta73(Object world, int x, int y, int z, int meta) {
        if (world instanceof net.minecraft.core.world.World) {
            return LegacyWorldBridge.setBlockMetadata((net.minecraft.core.world.World) world, x, y, z, meta);
        }
        return false;
    }

                                                       
    public static void setBlockMetaNotify73(Object world, int x, int y, int z, int meta) {
        if (world instanceof net.minecraft.core.world.World) {
            LegacyWorldBridge.setBlockMetadata((net.minecraft.core.world.World) world, x, y, z, meta);
        }
    }

                                                                         
                                                                              
                                                                            
                                                                        
                                                                            
                                                                           
                                                        
                                                                       
                                                                         
                                                                         
                              
    private static Object waterTagCache;
    private static java.lang.reflect.Method hasTagMethod;
    private static boolean dripleafReflectReady;

    private static boolean isWaterSourceBelow(net.minecraft.core.world.World w, int x, int y, int z) {
        if (!dripleafReflectReady) {
            dripleafReflectReady = true;
            try {
                waterTagCache = Class.forName("net.minecraft.core.block.tag.BlockTags")
                                .getField("IS_WATER").get(null);
                hasTagMethod = Class.forName("net.minecraft.core.block.Blocks")
                                .getMethod("hasTag", int.class,
                                                Class.forName("net.minecraft.core.data.tag.Tag"));
            } catch (Throwable ignored) {
            }
        }
        if (waterTagCache == null || hasTagMethod == null) return false;
        int belowId = w.getBlockId(x, y - 1, z);
        boolean isWater;
        try {
            isWater = (Boolean) hasTagMethod.invoke(null, belowId, waterTagCache);
        } catch (Throwable t) {
            return false;
        }
        if (!isWater) return false;
        int belowData = w.getBlockData(new net.minecraft.core.world.pos.TilePos(x, y - 1, z));
        return belowData == 0;
    }

    public static boolean dripleafBigCanPlaceAt(Object logic,
                    net.minecraft.core.world.World w, int x, int y, int z) {
                                                                           
        try {
            if (w.getBlockId(x, y, z) == 0
                            && isWaterSourceBelow(w, x, y, z)) return true;
        } catch (Throwable ignored) {
        }
                                                              
        try {
            if (w.getBlockId(x, y, z) != 0) return false;
            int below = w.getBlockId(x, y - 1, z);
            net.minecraft.core.block.Block b = net.minecraft.core.block.Blocks.blocksList[below];
            if (b == null) return false;
            if (b == net.minecraft.core.block.Blocks.DIRT
                            || b == net.minecraft.core.block.Blocks.GRASS
                            || b == net.minecraft.core.block.Blocks.PATH_DIRT
                            || b == net.minecraft.core.block.Blocks.MUD
                            || b == net.minecraft.core.block.Blocks.PERMAFROST) return true;
                                                                           
            String key = String.valueOf(b.getKey());
            if (key.contains("dirt_rooted") || key.contains(":moss")) return true;
            return false;
        } catch (Throwable t) {
            return false;
        }
    }
}
