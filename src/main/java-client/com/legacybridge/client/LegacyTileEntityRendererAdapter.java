package com.legacybridge.client;

import java.lang.reflect.Method;

import com.legacybridge.Logger;
import com.legacybridge.bridge.LegacyEntityBridge;
import com.legacybridge.gl.LegacyGL11;

import net.minecraft.client.render.tessellator.TessellatorGeneral;
import net.minecraft.client.render.tileentity.TileEntityRenderer;
import net.minecraft.core.block.entity.TileEntity;













public class LegacyTileEntityRendererAdapter extends TileEntityRenderer {

    private final Object specialRenderer;
    private boolean warned;
    private final ClassValue<java.util.Optional<Method>> renderers = new ClassValue<java.util.Optional<Method>>() {
        @Override
        protected java.util.Optional<Method> computeValue(Class<?> actualTile) {
            try {
                return java.util.Optional.ofNullable(selectRenderer(specialRenderer.getClass(), actualTile));
            } catch (RuntimeException | LinkageError incompatibleRenderer) {
                return java.util.Optional.empty();
            }
        }
    };

    public LegacyTileEntityRendererAdapter(Object specialRenderer) {
        this.specialRenderer = specialRenderer;
    }


    public static boolean ownsFutureTile(TileEntity tile,String namespace){
        var r=net.minecraft.client.render.TileEntityRenderDispatcher.instance.getRenderer(tile);
        if(!(r instanceof LegacyTileEntityRendererAdapter adapter))return false;
        var owner=com.legacybridge.BridgeRuntime.ownerOfClass(adapter.specialRenderer.getClass().getName());
        return owner!=null&&owner.future!=null&&namespace.equals(owner.id)
             &&adapter.renderers.get(tile.getClass()).isPresent();
    }


    static Method selectRenderer(Class<?> renderer, Class<?> actualTile) {
        Method best = null;
        for (Method method : renderer.getMethods()) {
            String name = method.getName();
            if ((!name.equals("renderTileEntityAt") && !name.equals("a")) ||
                    method.getReturnType() != Void.TYPE || java.lang.reflect.Modifier.isStatic(method.getModifiers())) continue;
            Class<?>[] params = method.getParameterTypes();
            if (params.length != 5 || !params[0].isAssignableFrom(actualTile) ||
                    (!TileEntity.class.isAssignableFrom(params[0]) && !name.equals("renderTileEntityAt")) ||
                    params[1] != Double.TYPE || params[2] != Double.TYPE || params[3] != Double.TYPE ||
                    params[4] != Float.TYPE) continue;
            if (best == null || prefer(method, params[0], best)) best = method;
        }
        if (best != null) best.setAccessible(true);
        return best;
    }

    private static boolean prefer(Method next, Class<?> argument, Method best) {
        Class<?> prior = best.getParameterTypes()[0];
        if (prior != argument) {
            if (prior.isAssignableFrom(argument)) return true;
            if (argument.isAssignableFrom(prior)) return false;
        }
        if (next.isBridge() != best.isBridge()) return !next.isBridge();
        Class<?> nextOwner = next.getDeclaringClass(), priorOwner = best.getDeclaringClass();
        if (priorOwner != nextOwner) {
            if (priorOwner.isAssignableFrom(nextOwner)) return true;
            if (nextOwner.isAssignableFrom(priorOwner)) return false;
        }
        if (!next.getName().equals(best.getName())) return next.getName().equals("renderTileEntityAt");
        return next.toGenericString().compareTo(best.toGenericString()) < 0;
    }

    @Override
    public void doRender(TessellatorGeneral tess, TileEntity tile, double x, double y, double z, float partialTick) {
        if (tile == null) return;
        if (LegacyWirelessClient.render(this.specialRenderer,tile,x,y,z)) return;
        if (LegacySdkClient.renderPlaque(this.specialRenderer,tile,tess,x,y,z,partialTick)) return;
        if (LegacyLabyrinthClient.renderReward(this.specialRenderer,tile,tess,x,y,z,partialTick)) return;
        Method m = renderers.get(tile.getClass()).orElse(null);
        if (m == null) {
            if (!this.warned) {
                this.warned = true;
                Logger.warn("[client] tile special renderer has no renderTileEntityAt: "
                                + this.specialRenderer.getClass().getName());
            }
            return;
        }
        var owner=com.legacybridge.BridgeRuntime.ownerOfClass(specialRenderer.getClass().getName());
        boolean future=owner!=null&&owner.future!=null;
        if(future)com.legacybridge.BridgeRuntime.pushOwner(owner);
        int[] depth = LegacyGL11.markDepth();
        try {
            try {
                m.invoke(this.specialRenderer, tile, Double.valueOf(x), Double.valueOf(y),
                                Double.valueOf(z), Float.valueOf(partialTick));
            } catch (java.lang.reflect.InvocationTargetException failure) {
                Throwable cause = failure.getCause();
                if (cause instanceof VirtualMachineError) throw (VirtualMachineError) cause;
                if (cause instanceof ThreadDeath) throw (ThreadDeath) cause;
                warnFailure(cause == null ? failure : cause);
            } catch (ReflectiveOperationException | IllegalArgumentException failure) {
                warnFailure(failure);
            }
        } finally {
            try{LegacyGL11.restoreDepth(depth);}finally{if(future)com.legacybridge.BridgeRuntime.popOwner();}
        }
    }

    private void warnFailure(Throwable failure) {
        if (!this.warned) {
            this.warned = true;
            Logger.warn("[client] tile special renderer failed: "
                            + this.specialRenderer.getClass().getName() + ": " + failure);
        }
    }


    public static void installAll() {
        try {
            Class<?> dispCls = Class.forName("net.minecraft.client.render.TileEntityRenderDispatcher");
            Object disp = null;
            try {
                disp = dispCls.getField("instance").get(null);
            } catch (Throwable t) {
                try {
                    disp = dispCls.getField("INSTANCE").get(null);
                } catch (Throwable t2) {
                    try {
                        disp = dispCls.getMethod("getInstance").invoke(null);
                    } catch (Throwable t3) {
                        disp = null;
                    }
                }
            }
            if (disp == null) return;
            Method assign = null;
            for (Method m : dispCls.getMethods()) {
                if (m.getName().equals("assignRenderer") && m.getParameterCount() == 2) {
                    assign = m;
                    break;
                }
            }
            if (assign == null) {
                Logger.warn("[client] TileEntityRenderDispatcher.assignRenderer not found");
                return;
            }
            Method getRenderer = null;
            for (Method m : dispCls.getMethods()) {
                if (m.getName().equals("getRenderer") && m.getParameterCount() == 1
                                && m.getParameterTypes()[0] == Class.class) {
                    getRenderer = m;
                    break;
                }
            }
            java.util.Map.Entry<Class<?>, Object>[] entries = LegacyEntityBridge.tileSpecialRenderersSnapshot();
            int installed = 0;
            for (java.util.Map.Entry<Class<?>, Object> e : entries) {
                try {
                    Object existing = null;
                    if (getRenderer != null) {
                        existing = getRenderer.invoke(disp, e.getKey());
                    }
                    if (existing instanceof LegacyTileEntityRendererAdapter) continue;
                    if (!TileEntity.class.isAssignableFrom(e.getKey())) continue;
                    assign.invoke(disp, e.getKey(), new LegacyTileEntityRendererAdapter(e.getValue()));
                    installed++;
                } catch (Throwable t) {
                    Logger.warn("[client] tile renderer install failed for " + e.getKey().getName() + ": " + t);
                }
            }
            if (installed > 0) {
                Logger.info("[client] installed " + installed
                                + " mod TileEntitySpecialRenderer adapter(s) into the engine dispatcher");
            }
        } catch (Throwable t) {
            Logger.warn("[client] tile renderer dispatcher wiring failed: " + t);
        }
    }
}
