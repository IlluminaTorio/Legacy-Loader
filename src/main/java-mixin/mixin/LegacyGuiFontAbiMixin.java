package com.legacybridge.mixin;

import net.minecraft.client.gui.Gui;
import net.minecraft.client.render.font.FontRenderer;
import org.spongepowered.asm.mixin.Mixin;




@Mixin(value=Gui.class,remap=false)
public abstract class LegacyGuiFontAbiMixin {
    public void drawString(FontRenderer font,String text,int x,int y,int color){
        if(font!=null&&text!=null)((Gui)(Object)this).drawStringShadow(font,text,x,y,color);
    }
    public void drawCenteredString(FontRenderer font,String text,int x,int y,int color){
        if(font!=null&&text!=null)((Gui)(Object)this).drawStringCenteredShadow(font,text,x,y,color);
    }
}
