package com.legacybridge.client;

import com.legacybridge.LegacyGuiBridge;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Screen;
import net.minecraft.client.gui.container.ScreenContainerAbstract;
import net.minecraft.client.render.renderer.GLRenderer;
import net.minecraft.src.GuiButton;

                                                                             
                                                                             
                                                                          
public final class LegacyNativeGuiOverlay {
    private LegacyNativeGuiOverlay(){}
    private static Screen pressedScreen;
    private static Host host;
    public static final class Host extends Screen {
        public void lbDrawString(String s,int x,int y,int c,boolean centered,boolean shadow){
            if(centered){if(shadow)drawStringCenteredShadow(fontRenderer,s,x,y,c);else drawStringCenteredNoShadow(fontRenderer,s,x,y,c);}
            else {if(shadow)drawStringShadow(fontRenderer,s,x,y,c);else drawStringNoShadow(fontRenderer,s,x,y,c);}
        }
        public void lbDrawRect(int x,int y,int w,int h,int color){drawRect(x,y,w,h,color);}
        public int lbStringWidth(String text){int sum=0;try{var method=fontRenderer.getClass().getMethod("charWidth",char.class);for(int i=0;i<text.length();i++)sum+=((Number)method.invoke(fontRenderer,text.charAt(i))).intValue();return sum;}catch(ReflectiveOperationException ex){return text.length()*6;}}
    }
    private static LegacyInvTweaksViews.NativeGui facade(ScreenContainerAbstract screen){
        var mc=Minecraft.getMinecraft();if(mc==null||mc.currentScreen!=screen)return null;
        return LegacyInvTweaksViews.nativeFacade(screen);
    }
    public static void render(ScreenContainerAbstract screen,int x,int y,float partial){
        var gui=facade(screen);if(gui==null||gui.controlList.isEmpty())return;
        if(host==null)host=new Host();host.fontRenderer=screen.fontRenderer;
        GLRenderer.pushFrame();LegacyGuiBridge.setActive(host);try{for(Object value:java.util.List.copyOf(gui.controlList))if(value instanceof GuiButton b)b.drawButton(Minecraft.getMinecraft(),x,y);}finally{LegacyGuiBridge.clearActive(host);GLRenderer.popFrame();}
    }
    public static boolean click(ScreenContainerAbstract screen,int x,int y,int button){
        var gui=facade(screen);if(gui==null||button!=0)return false;
        for(Object value:java.util.List.copyOf(gui.controlList))if(value instanceof GuiButton b&&b.enabled&&b.enabled2&&x>=b.xPosition&&x<b.xPosition+b.width&&y>=b.yPosition&&y<b.yPosition+b.height){
            gui.mouseClicked(x,y,button);pressedScreen=screen;return true;
        }
        return false;
    }
    public static boolean release(ScreenContainerAbstract screen,int x,int y,int button){
        if(button!=0||pressedScreen!=screen)return false;pressedScreen=null;var gui=facade(screen);if(gui!=null)gui.mouseMovedOrUp(x,y,button);return true;
    }
}
