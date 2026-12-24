package com.legacybridge.bridge;

import java.lang.reflect.Field;

   
                                                                               
                                                                             
                                                         
  
                                                                           
                                                                          
                                                                           
                                                            
   
public final class MinecraftFieldBridge {
                                                                          
    public static boolean legacyAmbientOcclusion(){return Boolean.TRUE.equals(net.minecraft.client.option.GameSettings.AMBIENT_OCCLUSION.value);}


    private MinecraftFieldBridge() {
    }

    private static Object f(net.minecraft.client.Minecraft mc, String name) {
        try {
            Class<?> c = mc.getClass();
            while (c != null) {
                try {
                    Field fl = c.getDeclaredField(name);
                    fl.setAccessible(true);
                    return fl.get(mc);
                } catch (NoSuchFieldException e) {
                    c = c.getSuperclass();
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

                                                                            
    public static net.minecraft.core.world.World theWorld(net.minecraft.client.Minecraft mc) {
        return (net.minecraft.core.world.World) f(mc, "currentWorld");
    }

                                                                             
    public static net.minecraft.core.entity.Mob renderViewEntity(net.minecraft.client.Minecraft mc) {
        return (net.minecraft.core.entity.Mob) f(mc, "thePlayer");
    }

                                
    public static long prevFrameTime(net.minecraft.client.Minecraft mc) {
        return System.currentTimeMillis();
    }

                                      
    public static long frameTime(net.minecraft.client.Minecraft mc) {
        return System.currentTimeMillis();
    }

    public static int displayWidth(net.minecraft.client.Minecraft mc) {
        if (mc == null) return 0;
        if (mc.resolution != null) return mc.resolution.getWidthScreenCoords();
        return mc.gameWindow == null ? 0 : mc.gameWindow.getWidthScreenCoords();
    }

    public static int displayHeight(net.minecraft.client.Minecraft mc) {
        if (mc == null) return 0;
        if (mc.resolution != null) return mc.resolution.getHeightScreenCoords();
        return mc.gameWindow == null ? 0 : mc.gameWindow.getHeightScreenCoords();
    }

    private static net.minecraft.src.RenderGlobal renderGlobalInstance;
    private static net.minecraft.src.GuiAchievement achievementInstance;
    private static net.minecraft.src.StatFileWriter statsInstance;
    private static net.minecraft.src.SoundManager soundInstance;

    public static synchronized net.minecraft.src.RenderGlobal renderGlobal(net.minecraft.client.Minecraft mc) {
        if (renderGlobalInstance == null) renderGlobalInstance = new net.minecraft.src.RenderGlobal(mc, renderEngine(mc));
        return renderGlobalInstance;
    }

                                                                               
    private static net.minecraft.src.EffectRenderer effectRendererInstance;

    public static net.minecraft.src.EffectRenderer effectRenderer(net.minecraft.client.Minecraft mc) {
        synchronized (MinecraftFieldBridge.class) {
            if (effectRendererInstance == null) {
                effectRendererInstance = new net.minecraft.src.EffectRenderer(
                                (net.minecraft.core.world.World) f(mc, "currentWorld"), renderEngine(mc));
            }
        }
        return effectRendererInstance;
    }

    public static net.minecraft.src.RenderEngine renderEngine(net.minecraft.client.Minecraft mc) {
        return com.legacybridge.LegacyGuiBridge.getRenderEngine(mc);
    }

    private static net.minecraft.src.GameSettings gameSettingsInstance;

    public static net.minecraft.src.GameSettings gameSettings(net.minecraft.client.Minecraft mc) {
                                                                                
                                                                                
        synchronized (MinecraftFieldBridge.class) {
            if (gameSettingsInstance == null) {
                gameSettingsInstance = new net.minecraft.src.GameSettings();
            }
            if (mc != null && mc.resolution != null) gameSettingsInstance.guiScale = mc.resolution.getScale();
            gameSettingsInstance.showDebugInfo=LegacyClientBridge.legacyDebugVisible();
            if(mc!=null){gameSettingsInstance.soundVolume=net.minecraft.client.sound.SoundCategoryHelper.getEffectiveVolume(net.minecraft.core.sound.SoundCategory.WORLD_SOUNDS);gameSettingsInstance.musicVolume=net.minecraft.client.sound.SoundCategoryHelper.getVolume(net.minecraft.core.sound.SoundCategory.MUSIC);}
        }
        return gameSettingsInstance;
    }

                                                                              
                                                                             
                                                                   
    public static net.minecraft.src.GameSettings gameSettings(Object anyReceiver) {
        return gameSettings((net.minecraft.client.Minecraft) null);
    }

    public static synchronized net.minecraft.src.SoundManager sndManager(net.minecraft.client.Minecraft mc) {
        if (soundInstance == null) soundInstance = new net.minecraft.src.SoundManager();
        return soundInstance;
    }

    private static net.minecraft.src.GuiIngame ingameGuiInstance;

    public static net.minecraft.src.GuiIngame ingameGUI(net.minecraft.client.Minecraft mc) {
                                                                                
                                                                              
        synchronized (MinecraftFieldBridge.class) {
            if (ingameGuiInstance == null) {
                ingameGuiInstance = new net.minecraft.src.GuiIngame(mc);
            }
        }
        return ingameGuiInstance;
    }

    public static synchronized net.minecraft.src.GuiAchievement guiAchievement(net.minecraft.client.Minecraft mc) {
        if (achievementInstance == null) achievementInstance = new net.minecraft.src.GuiAchievement(mc);
        return achievementInstance;
    }

    public static net.minecraft.src.GuiScreen currentScreen(net.minecraft.client.Minecraft mc) {
        return com.legacybridge.LegacyGuiBridge.getCurrentScreen(mc);
    }

    public static net.minecraft.src.ModelBiped field_9242_w(net.minecraft.client.Minecraft mc) {
        return null;
    }

    public static synchronized net.minecraft.src.StatFileWriter statFileWriter(net.minecraft.client.Minecraft mc) {
        if (statsInstance == null) statsInstance = new net.minecraft.src.StatFileWriter();
        return statsInstance;
    }

    public static net.minecraft.src.MouseHelper mouseHelper(net.minecraft.client.Minecraft mc) {
        return null;
    }

    public static net.minecraft.src.MovingObjectPosition objectMouseOver(net.minecraft.client.Minecraft mc) {
        return mc == null ? null : LegacyWorldBridge.toMop(mc.objectMouseOver);
    }
}
