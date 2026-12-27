package com.legacybridge.client;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.EntityRendererDispatcher;
public interface LegacyRendererShadowAccess73 {
    float legacybridge$getShadowSize73();
    void legacybridge$setShadowSize73(float size);
    void legacybridge$setDispatcher73(EntityRendererDispatcher dispatcher);
    static void setDispatcher(EntityRenderer<?> renderer,EntityRendererDispatcher dispatcher){((LegacyRendererShadowAccess73)renderer).legacybridge$setDispatcher73(dispatcher);}
    static float readShadow(EntityRenderer<?> renderer){return ((LegacyRendererShadowAccess73)renderer).legacybridge$getShadowSize73();}
    static void writeShadow(EntityRenderer<?> renderer,float value){((LegacyRendererShadowAccess73)renderer).legacybridge$setShadowSize73(value);}
}
