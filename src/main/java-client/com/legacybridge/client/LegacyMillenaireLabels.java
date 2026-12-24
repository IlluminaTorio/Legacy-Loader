package com.legacybridge.client;

import net.minecraft.client.render.EntityRendererDispatcher;
import net.minecraft.client.render.font.FontRenderer;
import net.minecraft.client.render.renderer.BlendFactor;
import net.minecraft.client.render.renderer.GLRenderer;
import net.minecraft.client.render.renderer.Shaders;
import net.minecraft.client.render.renderer.State;
import net.minecraft.client.render.tessellator.TessellatorGeneral;
import java.util.ArrayList;
import java.util.List;

                                                                          
                                                                            
                                                                           
                                                                            
public final class LegacyMillenaireLabels {
    private LegacyMillenaireLabels(){}
    private record Label(String text,float scale,int color,float x,float y,float z){}
    private static final ThreadLocal<List<Label>> pending=ThreadLocal.withInitial(ArrayList::new);
    private static long drawn;
    public static long drawn(){return drawn;}
    public static void clear(){pending.get().clear();}
    public static void queue(String text,float scale,int color,float x,float y,float z){
        if(text!=null&&!text.isBlank())pending.get().add(new Label(text,scale,color,x,y,z));
    }
    public static void draw(TessellatorGeneral t,EntityRendererDispatcher dispatcher,FontRenderer font){
        List<Label> labels=pending.get();if(labels.isEmpty())return;
        try{
            if(!com.legacybridge.bridge.LegacyClientBridge.legacyGuiVisible())return;
            for(Label l:labels){
                GLRenderer.pushFrame();
                try{
                    GLRenderer.modelM4f().translate(l.x,l.y,l.z);
                    GLRenderer.modelM4f().rotateY((float)Math.toRadians(-dispatcher.viewLerpYaw));
                    GLRenderer.modelM4f().rotateX((float)Math.toRadians(dispatcher.viewLerpPitch));
                    GLRenderer.modelM4f().scale(-l.scale,-l.scale,l.scale);
                    GLRenderer.globalSetLightEnabled(false);
                    GLRenderer.setDepthMask(false);
                    GLRenderer.disableState(State.DEPTH_TEST);
                    GLRenderer.enableState(State.BLEND);
                    GLRenderer.setBlendFunc(BlendFactor.SRC_ALPHA,BlendFactor.ONE_MINUS_SRC_ALPHA);
                    int half=font.stringWidth(l.text)/2;
                    GLRenderer.pushFrame();
                    try{
                        GLRenderer.setShader(Shaders.COLOR);
                        t.startDrawingQuads();
                        t.setColor4f(0,0,0,.5f);
                        t.addVertex(-half-1,-1,0);t.addVertex(-half-1,8,0);
                        t.addVertex(half+1,8,0);t.addVertex(half+1,-1,0);
                        t.draw();
                    }finally{GLRenderer.popFrame();}
                    font.render(l.text,-half,0).setColor(l.color).call();
                    drawn++;
                }finally{
                    GLRenderer.enableState(State.DEPTH_TEST);GLRenderer.setDepthMask(true);
                    GLRenderer.globalSetLightEnabled(true);GLRenderer.disableState(State.BLEND);
                    GLRenderer.popFrame();
                }
            }
        }finally{labels.clear();}
    }
}
