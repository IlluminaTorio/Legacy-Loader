package com.legacybridge.client;
import net.minecraft.client.render.entity.MobRendererSlime;
import net.minecraft.core.entity.EntityDispatcher;
import net.minecraft.core.entity.monster.MobSlime;
import org.useless.dragonfly.data.entity.mojang.EntityGeometryMojangData;
import org.useless.dragonfly.models.entity.StaticEntityModel;
public final class LegacyStandardSlimeRenderer73 extends MobRendererSlime {
    private StaticEntityModel legacyMain;
    public LegacyStandardSlimeRenderer73(float shadowSize){super(shadowSize);}
    @Override protected StaticEntityModel getModel(String layer){
        if(!"main".equals(layer))return super.getModel(layer);
        if(legacyMain==null){
            var stock=EntityDispatcher.getInstance().entryForClass(MobSlime.class);
            if(stock==null)return super.getModel(layer);
            legacyMain=EntityGeometryMojangData.Cache.getModelForEntity(stock.namespaceID,layer);
        }
        return legacyMain;
    }
}
