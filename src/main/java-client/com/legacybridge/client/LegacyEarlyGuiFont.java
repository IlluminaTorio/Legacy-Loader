package com.legacybridge.client;
import net.minecraft.client.render.font.FontRenderer;
public final class LegacyEarlyGuiFont {
    private LegacyEarlyGuiFont(){}
    public static int charWidth(FontRenderer renderer,char ch){
        if(ch=='\u00a7')return -1;
        return renderer.getFont().charWidth(ch);
    }
}
