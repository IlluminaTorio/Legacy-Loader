package com.legacybridge.client;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.EntityRendererDispatcher;
import net.minecraft.client.render.Lighting;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.renderer.*;
import net.minecraft.core.entity.player.Player;
import net.minecraft.src.GuiContainer;

                                                                            
                                                                               
public final class LegacyE22PlayerPreview {
    private LegacyE22PlayerPreview(){}
    public static void render(GuiContainer gui,float partial,int x,int y,float mouseX,float mouseY){
        Minecraft m=Minecraft.getMinecraft();Player p=m.thePlayer;if(p==null)return;
        float body=p.yBodyRot,bodyOld=p.yBodyRotO,yaw=p.yRot,yawOld=p.yRotO,pitch=p.xRot,pitchOld=p.xRotO;
        float prevView=EntityRendererDispatcher.instance.viewLerpYaw;boolean prevShadow=EntityRenderer.renderShadows;
        GLRenderer.pushFrame();try{
            GLRenderer.setShader(Shaders.WORLD);GLRenderer.getFogState().disable();GLRenderer.enableState(State.DEPTH_TEST);
            GLRenderer.modelM4f().translate(x+51f,y+75f,50f).scale(-30f,30f,30f).rotateZ((float)Math.PI);
            float dx=x+51-mouseX,dy=y+25-mouseY;
            GLRenderer.modelM4f().rotateY((float)Math.toRadians(135));Lighting.enableLight();GLRenderer.setLightMapStrength(0f);GLRenderer.modelM4f().rotateY((float)Math.toRadians(-135));
            GLRenderer.modelM4f().rotateX((float)Math.toRadians(-Math.atan(dy/40f)*20));
            p.yBodyRotO=p.yBodyRot=(float)Math.atan(dx/40f)*20;p.yRotO=p.yRot=(float)Math.atan(dx/40f)*40;p.xRotO=p.xRot=-(float)Math.atan(dy/40f)*20;
            GLRenderer.modelM4f().translate(0,p.heightOffset,0);EntityRendererDispatcher.instance.viewLerpYaw=180;EntityRenderer.renderShadows=false;
            GLRenderer.globalGetNormalTransformMatrix().scale(1,-1,1);GLRenderer.setLightmapCoord2i(15,15);
            EntityRendererDispatcher.instance.renderEntityPreviewWithPosYaw(GLRenderer.getTessellator(),p,0,0,0,0,partial);
        }finally{EntityRenderer.renderShadows=prevShadow;EntityRendererDispatcher.instance.viewLerpYaw=prevView;p.yBodyRot=body;p.yBodyRotO=bodyOld;p.yRot=yaw;p.yRotO=yawOld;p.xRot=pitch;p.xRotO=pitchOld;GLRenderer.popFrame();Lighting.disable();}
    }
}
