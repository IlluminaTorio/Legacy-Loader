package com.legacybridge.client;

import com.legacybridge.Logger;
import com.legacybridge.LegacyContentRegistry;
import java.lang.reflect.Method;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.hud.component.HudComponentInfoOverlay;
import net.minecraft.client.gui.hud.component.HudComponents;
import net.minecraft.client.input.InputDevice;
import net.minecraft.client.option.GameSettings;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.core.enums.VerticalTextAlignment;
import net.minecraft.client.render.renderer.GLRenderer;
import net.minecraft.core.world.World;
import net.minecraft.src.ScaledResolution;




public final class LegacyMinecartRecorderHud {
    private LegacyMinecartRecorderHud() {}
    private static Object gui;
    private static Method draw;
    private static boolean list,blink,warned;
    private static World world;
    private static long clock;
    private static ScaledResolution size;
    private static KeyBinding recordKey;
    private static void registerKey(){
        if(recordKey!=null)return;
        String id="key.minecartspeedrecorder.record";
        recordKey=GameSettings.getKeyBinding(id);
        if(recordKey==null){
            java.util.Set<Integer> used=new java.util.HashSet<>();
            for(KeyBinding k:GameSettings.getAllKeys())if(k.getInputDevice()==InputDevice.keyboard)used.add(k.getKeyCode());
            int code=19;for(int candidate:new int[]{19,50,36,37,47,45,24,25,22,21,67,68,87,88})if(!used.contains(candidate)){code=candidate;break;}
            recordKey=GameSettings.register(new KeyBinding(id).setDefault(InputDevice.keyboard,code));
        }
        LegacyContentRegistry.putTranslation(id,"Minecart: Record speed");
        LegacyContentRegistry.putTranslation(id+".name","Minecart: Record speed");LegacyContentRegistry.applyTranslationsPublic();
    }



    public static boolean recordInput(Object ignored){
        Minecraft mc=Minecraft.getMinecraft();if(mc==null||mc.currentScreen!=null)return false;
        registerKey();return recordKey.isPressed();
    }
    private static int topMargin(int width,int height){
        HudComponentInfoOverlay info=HudComponents.INFO_OVERLAY;
        if(!info.isVisible()||!(info instanceof LegacyInfoHudBounds bounds))return 0;
        int count=bounds.legacybridge$lineCount();if(count<=0)return 0;
        int y=info.getLayout().getComponentY(info,height);
        float align=((VerticalTextAlignment)GameSettings.VERTICAL_INFO_TEXT_ALIGNMENT.value).multiplier;
        int localStart=2+(int)((info.getBaseYSize()-4-count*10)*align);
        int start=y+(int)Math.floor(localStart*info.getScale()),end=y+(int)Math.ceil((localStart+count*10)*info.getScale());


        if(start>=44||end<=0)return 0;
        return Math.max(0,Math.min(end+4,height-60));
    }
    public static void schedule(Object original,ScaledResolution ignored,boolean showList,boolean shouldBlink){
        Minecraft mc=Minecraft.getMinecraft();if(mc==null||mc.currentWorld==null||original==null)return;
        if(gui!=original){gui=original;draw=null;warned=false;}registerKey();
        world=mc.currentWorld;clock=world.getWorldTime();list=showList;blink=shouldBlink;
    }
    public static void render(Minecraft mc){
        if(gui==null)return;
        if(mc==null||mc.currentWorld==null||mc.currentWorld!=world){gui=null;draw=null;world=null;size=null;return;}
        if(mc.thePlayer==null||mc.currentScreen!=null||!GameSettings.IMMERSIVE_MODE.drawOverlays()||(Boolean)GameSettings.SHOW_DEBUG_SCREEN.value||Math.abs(world.getWorldTime()-clock)>1)return;
        try{
            if(draw==null)draw=gui.getClass().getMethod("drawOverlay",ScaledResolution.class,boolean.class,boolean.class);
            if(size==null)size=new ScaledResolution(null,1,1);
            size.scaledWidth=mc.resolution.getScaledWidthScreenCoords();int screenHeight=mc.resolution.getScaledHeightScreenCoords(),offset=topMargin(size.scaledWidth,screenHeight);size.scaledHeight=Math.max(1,screenHeight-offset);
            size.scaledWidthD=size.scaledWidth;size.scaledHeightD=size.scaledHeight;size.scale=1;
            GLRenderer.pushFrame();try{GLRenderer.modelM4f().translate(0,offset,0);draw.invoke(gui,size,list,blink);}finally{GLRenderer.popFrame();}
        }catch(ReflectiveOperationException|RuntimeException|LinkageError failure){if(!warned){warned=true;Logger.warn("[minecart recorder] original HUD drawing failed: "+failure);}}
    }
}
