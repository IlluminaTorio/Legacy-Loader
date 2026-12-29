package com.legacybridge.client;
import com.legacybridge.bridge.LegacyEarlyAchievementApi;
import com.legacybridge.bridge.LegacyEarlyAchievementPage;
import net.minecraft.client.gui.achievements.ScreenAchievements;
import net.minecraft.client.gui.achievements.data.AchievementPageRegistry;
import net.minecraft.client.gui.achievements.pages.AchievementPageOverworld;
import net.minecraft.client.render.block.model.BlockModelDispatcher;
import net.minecraft.client.render.texture.stitcher.IconCoordinate;
import net.minecraft.core.block.Block;
import net.minecraft.core.lang.I18n;
import net.minecraft.core.util.helper.Side;
import java.util.*;
public final class LegacyEarlyAchievementClient {
    private static final Set<LegacyEarlyAchievementPage> REGISTERED=Collections.newSetFromMap(new IdentityHashMap<>());
    private LegacyEarlyAchievementClient(){}
    public static synchronized void flush(){for(var old:LegacyEarlyAchievementApi.pages()){
        if(old.achievementList.isEmpty()||REGISTERED.contains(old))continue;
        AchievementPageRegistry.getInstance().register(new Page(old));REGISTERED.add(old);
    }}
    private static final class Page extends AchievementPageOverworld {
        private final LegacyEarlyAchievementPage source;
        private final Block<?> background;
        Page(LegacyEarlyAchievementPage source){super(source.key,source.achievementList.get(0).iconStack);this.source=source;this.background=source.legacyBackgroundBlock();
            for(var a:source.achievementList){var p=LegacyEarlyAchievementApi.position(a);if(p!=null)addAchievement(a,p.x(),p.y());}
        }
        @Override public String getName(){return source.title;}
        @Override public String getDescription(){return I18n.getInstance().translateKey(source.key+".desc");}
        @Override public AchievementEntry onOpenAchievement(){return getEntry(source.achievementList.get(0));}
        @Override public int backgroundLayers(){return background==null?super.backgroundLayers():1;}
        @Override public IconCoordinate getBackgroundTile(ScreenAchievements screen,int layer,Random random,int x,int y){
            if(background!=null){var model=BlockModelDispatcher.getInstance().getDispatch(background);if(model!=null)return model.getParticleTexture(Side.BOTTOM,0);}
            return super.getBackgroundTile(screen,layer,random,x,y);
        }
        @Override public void postProcessBackground(ScreenAchievements screen,Random random,ScreenAchievements.BGLayer layer,int x,int y){if(background==null)super.postProcessBackground(screen,random,layer,x,y);}
    }
}
