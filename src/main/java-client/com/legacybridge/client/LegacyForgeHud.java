package com.legacybridge.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.render.Lighting;
import net.minecraft.client.render.item.model.ItemModelDispatcher;
import net.minecraft.client.render.renderer.GLRenderer;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.util.helper.LightIndexHelper;
import net.minecraft.src.GuiIngame;



public final class LegacyForgeHud {
    private static final ThreadLocal<Minecraft> CURRENT=new ThreadLocal<>();
    private LegacyForgeHud(){}
    public static boolean drawing(){return CURRENT.get()!=null;}
    public static void futureFrame(Minecraft game,boolean start){
        var previous=CURRENT.get();
        int[] mark=com.legacybridge.gl.LegacyGL11.markDepth();
        GLRenderer.pushFrame();
        try{
            CURRENT.set(game);
            FutureClientTicks.frame(game,start,game.timer.partialTicks);
        }finally{
            if(previous==null)CURRENT.remove();else CURRENT.set(previous);
            try{com.legacybridge.gl.LegacyGL11.restoreDepth(mark);}
            finally{GLRenderer.popFrame();}
        }
    }
    public static void render(Minecraft m,float partial,boolean flag,int mouseX,int mouseY,boolean pre){
        if(!forge.MinecraftForge.hasHudHandlers()||m.thePlayer==null)return;
        GuiIngame gui=com.legacybridge.bridge.MinecraftFieldBridge.ingameGUI(m);
        int w=m.resolution.getScaledWidthScreenCoords(),h=m.resolution.getScaledHeightScreenCoords();
        gui.setWorldAndResolution(m,w,h);gui.zLevel=-90;
        GLRenderer.pushFrame();CURRENT.set(m);
        try{if(pre)forge.MinecraftForge.RenderGameOverlayPre(gui,partial,flag,mouseX,mouseY,w,h);
        else forge.MinecraftForge.RenderGameOverlayPost(gui,partial,flag,mouseX,mouseY,w,h);}
        finally{CURRENT.remove();GLRenderer.popFrame();}
    }
    public static void rect(net.minecraft.src.GuiScreen gui,int x,int y,int u,int v,int w,int h){
        var t=GLRenderer.getTessellator();double z=gui.zLevel; t.startDrawingQuads();
        t.addVertexWithUV(x,y+h,z,u/256d,(v+h)/256d);t.addVertexWithUV(x+w,y+h,z,(u+w)/256d,(v+h)/256d);
        t.addVertexWithUV(x+w,y,z,(u+w)/256d,v/256d);t.addVertexWithUV(x,y,z,u/256d,v/256d);t.draw();
    }
    public static void stack(ItemStack s,int x,int y){
        Minecraft m=CURRENT.get();if(m==null||s==null||s.getItem()==null)return;
        var model=ItemModelDispatcher.getInstance().getDispatch(s.getItem());var t=GLRenderer.getTessellator();
        Lighting.enableInventoryLight();try{model.renderGui(t,m.thePlayer,s,x,y,LightIndexHelper.lightIndex2i(15,15),1f);
        model.renderItemOverlayIntoGUI(t,m.font,m.textureManager,s,x,y,null,1f);}finally{Lighting.disable();}
    }
}
