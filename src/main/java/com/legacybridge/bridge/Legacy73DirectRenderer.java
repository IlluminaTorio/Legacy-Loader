package com.legacybridge.bridge;

import net.minecraft.client.render.entity.MobRenderer;
import net.minecraft.client.render.entity.MobRendererBiped;
import net.minecraft.core.entity.Mob;
import org.useless.dragonfly.models.entity.StaticEntityModel;

                                                                                   
public final class Legacy73DirectRenderer {
    private Legacy73DirectRenderer() {}

    public static final class Basic extends MobRenderer<Mob> {
        public Basic(Object model, float shadow) {
            super(shadow);
            LegacyBTA73Bridge.attachModel(this, model);
        }

        @Override
        protected StaticEntityModel getAndSetupModelForLayer(Mob mob, float partialTick, float progress, int layer) {
            return LegacyBTA73Bridge.ClientRendering.legacyModelLayer(this, mob, partialTick, progress, layer);
        }
    }

    public static final class Biped extends MobRendererBiped<Mob> {
        public Biped(Object model, float shadow) {
            super(shadow);
            LegacyBTA73Bridge.attachModel(this, model);
        }

        @Override
        protected StaticEntityModel getActiveModel(Mob mob) {
            return LegacyBTA73Bridge.ClientRendering.legacyModelLayer(this, mob, 0F, 0F, 0);
        }

        @Override
        protected StaticEntityModel getAndSetupModelForLayer(Mob mob, float partialTick, float progress, int layer) {
            return LegacyBTA73Bridge.ClientRendering.legacyModelLayer(this, mob, partialTick, progress, layer);
        }
    }
}
