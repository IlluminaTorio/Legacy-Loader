package com.legacybridge.client;
import net.minecraft.client.render.font.FontRenderer;
public final class LegacyFontApi73 {
    private LegacyFontApi73(){}
    public static int width(FontRenderer renderer,String text){return text==null?0:renderer.stringWidth(text);}
    public static int height(FontRenderer renderer){return renderer.getFont().fontHeight();}
    public static int draw(FontRenderer renderer,String text,int x,int y,int color,boolean shadow){
        if(text==null)return 0;
        var call=renderer.render(text,x,y).setColor((color&0xFF000000)==0?color|0xFF000000:color);
        if(shadow)call.setShadow();
        call.call();
        return renderer.getLastEndingX()+(shadow?1:0);
    }
    public static void plain(FontRenderer renderer,String text,int x,int y,int color){draw(renderer,text,x,y,color,false);}
    public static void shadow(FontRenderer renderer,String text,int x,int y,int color){draw(renderer,text,x,y,color,true);}
}
