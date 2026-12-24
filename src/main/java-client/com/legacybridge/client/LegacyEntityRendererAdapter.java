package com.legacybridge.client;

import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.tessellator.TessellatorGeneral;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.Mob;
import net.minecraft.core.util.helper.MathHelper;
import net.minecraft.core.world.World;

   
                                                                    
                                                                        
                                                                            
                     
   
public final class LegacyEntityRendererAdapter extends EntityRenderer {

    private final net.minecraft.src.Render legacy;

                                                                       
    public static final java.util.concurrent.atomic.AtomicLong RENDER_CALLS =
            new java.util.concurrent.atomic.AtomicLong();
    public static volatile String lastRenderedEntity = "-";

                                                                               
                                                                           
                                                                           
                                                                           
                                                                         
                                          
    public static volatile int suppressDraws = 0;

    private LegacyEntityRendererAdapter(net.minecraft.src.Render legacy, float shadowSize) {
        super(shadowSize);
        this.legacy = legacy;
    }

                                                                                      
    public static LegacyEntityRendererAdapter create(Class<?> entityClass, Object legacyRender) {
        if (!(legacyRender instanceof net.minecraft.src.Render)) return null;
        net.minecraft.src.Render legacy = (net.minecraft.src.Render) legacyRender;
        float shadow = legacy.shadowSize;
        if (shadow <= 0.0F) shadow = 0.5F;
        return new LegacyEntityRendererAdapter(legacy, shadow);
    }

    @Override
    public void render(TessellatorGeneral tessellator, Entity entity, double x, double y, double z,
                       float yaw, float partialTick) {
        if (entity == null) return;
        long n = RENDER_CALLS.incrementAndGet();
        lastRenderedEntity = entity.getClass().getSimpleName();
        if (n <= 20) {
            com.legacybridge.Logger.info("[entity] adapter render " + entity.getClass().getSimpleName()
                    + " offset=" + String.format("%.1f", x) + "/" + String.format("%.1f", y)
                    + "/" + String.format("%.1f", z) + " yaw=" + yaw + " pt=" + partialTick);
                                                                                 
                                                                                  
                                                                              
                                                                
            try {
                java.lang.reflect.Method m = legacy.getClass().getMethod("doRender",
                                net.minecraft.core.entity.Entity.class,
                                double.class, double.class, double.class,
                                float.class, float.class);
                String declaredBy = m.getDeclaringClass().getName();
                if (declaredBy.equals("net.minecraft.src.Render")) {
                    com.legacybridge.Logger.warn("[entity] DO-RENDER NOT OVERRIDDEN: "
                            + legacy.getClass().getName() + " uses base no-op from " + declaredBy
                            + " - obf override rename failed (magenta/invisible model)");
                }
            } catch (NoSuchMethodException noSuch) {
                com.legacybridge.Logger.warn("[entity] no doRender method on " + legacy.getClass().getName());
            }
        }
        if (Boolean.getBoolean("legacybridge.norender")) return;
        final boolean millenaireLabel=legacy.getClass().getName().equals("MLRenderVillager");
        if(millenaireLabel)LegacyMillenaireLabels.clear();                   
        if(LegacyUsefulTntClient.render(tessellator,entity,legacy,x,y,z,partialTick))return;
        if (suppressDraws > 0) {
            suppressDraws--;
            return;                                            
        }
                                                                              
                                                                            
                                                                              
                                                                              
                                                                          
                                                                    
        byte entityLight = 15;
        try {
            entityLight = entity.getLightIndex(partialTick);
        } catch (Throwable t) {
            try {
                if (entity.world != null) {
                    entityLight = entity.world.getLightIndex(new net.minecraft.core.world.pos.TilePos(entity), 0);
                }
            } catch (RuntimeException | LinkageError ignored) {
            }
        }
                                                                            
                                                                                
        entityLight=com.legacybridge.LegacyYatCCompat.light(entity,entityLight);
        com.legacybridge.gl.LegacyGL11.beginEntityDraw(tessellator, entityLight);
        net.minecraft.client.render.renderer.State cull = net.minecraft.client.render.renderer.State.CULL_FACE;
        Boolean wasCulling = null;
        try {
            wasCulling = net.minecraft.client.render.renderer.GLRenderer.isStateEnabled(cull);
            if(com.legacybridge.LegacySubmarineCompat.renderer(entity,legacy))net.minecraft.client.render.renderer.GLRenderer.enableState(cull);else net.minecraft.client.render.renderer.GLRenderer.disableState(cull);
        } catch (RuntimeException | LinkageError ignored) {
        }
                                                                                
                                                                             
                                                                             
        if (ENT_DEBUG && n <= 60 && Math.abs(x) < 40 && Math.abs(y) < 40 && Math.abs(z) < 40
                        && java.util.concurrent.atomic.AtomicLong.class != null) {
            try {
                com.legacybridge.gl.LegacyGL11.entDebugQuad(x, y, z);
            } catch (Throwable t) {
                com.legacybridge.Logger.warn("[entity] debug quad failed: " + t);
            }
        }
        try {
                                                                               
                                                                          
                                                                          
                                                        
                                                                           
                                                                               
                                                                                
                                                                       
                                                                               
                                                                   
            try {
                net.minecraft.src.RenderManager rm = legacy.renderManager!=null?legacy.renderManager:net.minecraft.src.RenderManager.instance;
                                                                        
                                                                      
                var nativeMc=net.minecraft.client.Minecraft.getMinecraft();
                rm.lb$bindClient(nativeMc);
                double camX = entity.x - x, camY = entity.y - y, camZ = entity.z - z;
                float viewX = -yaw, viewY = yaw;
                try {
                    Object mc = net.minecraft.client.Minecraft.getMinecraft();
                    Object camera = mc.getClass().getField("activeCamera").get(mc);
                    if (camera != null) {
                        camX = (Double) camera.getClass().getMethod("getX", float.class).invoke(camera, (float) partialTick);
                        camY = (Double) camera.getClass().getMethod("getY", float.class).invoke(camera, (float) partialTick);
                        camZ = (Double) camera.getClass().getMethod("getZ", float.class).invoke(camera, (float) partialTick);
                        double xRot = (Double) camera.getClass().getMethod("getXRot", float.class).invoke(camera, (float) partialTick);
                        double yRot = (Double) camera.getClass().getMethod("getYRot", float.class).invoke(camera, (float) partialTick);
                        viewX = (float) -xRot;                                       
                        viewY = (float) yRot;                
                    }
                } catch (Throwable ignored) {
                }
                rm.renderPosX = camX;
                rm.renderPosY = camY;
                rm.renderPosZ = camZ;
                rm.playerViewX = viewX;
                rm.playerViewY = viewY;
                if (rm.options == null) {
                    net.minecraft.src.GameSettings gs = new net.minecraft.src.GameSettings();
                    try {
                        Object opt = Class.forName("net.minecraft.client.option.GameSettings")
                                        .getField("THIRD_PERSON_VIEW").get(null);
                        int mode = ((Number) opt.getClass().getField("value").get(opt)).intValue();
                        gs.thirdPersonView = mode != 0;
                    } catch (Throwable ignored) {
                    }
                    rm.options = gs;
                } else {
                    try {
                        Object opt = Class.forName("net.minecraft.client.option.GameSettings")
                                        .getField("THIRD_PERSON_VIEW").get(null);
                        int mode = ((Number) opt.getClass().getField("value").get(opt)).intValue();
                        rm.options.thirdPersonView = mode != 0;
                    } catch (Throwable ignored) {
                    }
                }
                if (legacy.renderManager == null) legacy.renderManager = rm;
            } catch (Throwable ignored) {
            }
                                                                         
                                                                             
                                                                              
                                                                           
            int[] depthMark = com.legacybridge.gl.LegacyGL11.markDepth();
            var textureOwner=com.legacybridge.BridgeRuntime.ownerOfClass(legacy.getClass().getName());
            if(textureOwner==null)textureOwner=com.legacybridge.BridgeRuntime.ownerOfClass(entity.getClass().getName());
            if(textureOwner!=null)com.legacybridge.BridgeRuntime.pushOwner(textureOwner);
            try {
                float yawSafe = com.legacybridge.LegacyAngles.rendererYaw(entity.yRotO, entity.yRot, partialTick, yaw);
                legacy.doRender(entity, x, y, z, yawSafe, partialTick);
            } finally {
                if(textureOwner!=null)com.legacybridge.BridgeRuntime.popOwner();
                com.legacybridge.gl.LegacyGL11.restoreDepth(depthMark);
            }
        } catch (Throwable t) {
            com.legacybridge.Logger.warn("[entity] legacy doRender failed for "
                    + entity.getClass().getName() + ": " + t);
        } finally {
            try {
                com.legacybridge.gl.LegacyGL11.endEntityDraw();
            } finally {
                if (wasCulling != null) {
                    try {
                        if (wasCulling) net.minecraft.client.render.renderer.GLRenderer.enableState(cull);
                        else net.minecraft.client.render.renderer.GLRenderer.disableState(cull);
                    } catch (RuntimeException | LinkageError ignored) {
                    }
                }
            }
        }
        if(millenaireLabel)try{
            LegacyMillenaireLabels.draw(tessellator,renderDispatcher,getFont());
        }catch(RuntimeException|LinkageError failure){com.legacybridge.Logger.warn("[millenaire] label render "+failure);}
                                                                                
                                                                               
        if(entity.getClass().getName().equals("EntityVillager")&&legacy.getClass().getName().equals("RenderVillager")&&com.legacybridge.bridge.LegacyClientBridge.legacyGuiVisible())try{
            Object label=entity.getClass().getField("name").get(entity);
            if(label instanceof String name&&!name.isBlank())renderLivingLabel(tessellator,entity,name,x,y,z,64,false);
        }catch(ReflectiveOperationException|RuntimeException failure){com.legacybridge.Logger.warn("[villagermob] name label "+failure);}
    }

                                                                                  
    public static final boolean ENT_DEBUG = Boolean.getBoolean("legacybridge.entdebug");

    @Override
    public void renderPreview(TessellatorGeneral tessellator, Entity entity, double x, double y, double z,
                              float yaw, float partialTick) {
        render(tessellator, entity, x, y, z, yaw, partialTick);
    }
}
