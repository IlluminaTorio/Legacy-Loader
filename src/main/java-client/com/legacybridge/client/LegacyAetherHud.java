package com.legacybridge.client;

import com.legacybridge.*;
import com.legacybridge.gl.LegacyGL11;
import java.lang.reflect.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.renderer.GLRenderer;
import net.minecraft.core.world.World;

                                                                          
                                                                          
public final class LegacyAetherHud{
    private static Object mod;
    private static LegacyModContainer owner,extendedOwner;
    private static Object extended,extendedBossMarked;
    private static Method extendedJumps,extendedBoss,extendedRect;
    private static Method hearts,jumps,boss,shield,cure,poison,rect;
    private static Field poisonTime;
    private static World shieldWorld;
    private static boolean initialized, warned;
    private static final ThreadLocal<Minecraft> drawing=new ThreadLocal<>();
    private static final ThreadLocal<Integer> bossOffset=new ThreadLocal<>();
    public static int bossYOffset(){Integer y=bossOffset.get();return y==null?0:y;}
    public static boolean drawingBoss(){return bossOffset.get()!=null;}
    private static int toastClearance(Minecraft m,int halfWidth){
        int sw=m.resolution.getScaledWidthScreenCoords(),sh=m.resolution.getScaledHeightScreenCoords();
        if(m.guiToasts==null||sw/2+halfWidth<=sw-160)return 0;
        try{
            Field entries=m.guiToasts.getClass().getDeclaredField("activeEntries");entries.setAccessible(true);
            int count=((java.util.List<?>)entries.get(m.guiToasts)).size();
            return count==0?0:Math.min(count*32+2,Math.max(0,sh-67));
        }catch(ReflectiveOperationException ignored){return 0;}
    }
    public static void bossStack(net.minecraft.core.item.ItemStack stack,int x,int y){
        Minecraft m=drawing.get();if(m==null||stack==null||stack.getItem()==null)return;
        var model=net.minecraft.client.render.item.model.ItemModelDispatcher.getInstance().getDispatch(stack.getItem());
        var tess=GLRenderer.getTessellator();GLRenderer.pushFrame();
        net.minecraft.client.render.Lighting.enableInventoryLight();
        try{model.renderGui(tess,m.thePlayer,stack,x,y+bossYOffset(),net.minecraft.core.util.helper.LightIndexHelper.lightIndex2i(15,15),1f);}
        finally{net.minecraft.client.render.Lighting.disable();GLRenderer.popFrame();}
    }
    public static boolean drawing(){return drawing.get()!=null;}
    private LegacyAetherHud(){}
    public static void beginTick(){shieldWorld=null;}
    public static void beginExtendedTick(){extendedBossMarked=null;}
    public static void markExtendedBoss(Object self){extendedBossMarked=self;}
    public static void markShield(Object self,Minecraft m){if(m!=null)shieldWorld=m.currentWorld;}
    private static Method optional(Class<?> c,String n,Class<?>... p){
        try{Method m=c.getDeclaredMethod(n,p);m.setAccessible(true);return m;}
        catch(NoSuchMethodException absent){return null;}
    }
    private static boolean resolve(){
        if(initialized)return mod!=null;
        if(!LegacyAetherDimension.active())return false;
        initialized=true;
        try{
            for(var c:LegacyModManager.loaded())for(Object v:c.baseMods){
                if(v.getClass().getName().equals("mod_Aether")){mod=v;owner=c;}
                if(v.getClass().getName().equals("mod_AetherExtended")){extended=v;extendedOwner=c;}
            }
            if(mod==null)return false;
            Class<?> type=mod.getClass(),p=Class.forName("AetherPoison",false,type.getClassLoader());
            hearts=optional(type,"renderHearts");jumps=optional(type,"renderJumps");boss=optional(type,"renderBossHP");shield=optional(type,"renderShieldEffect",Minecraft.class);
            rect=optional(type,"drawTexturedModalRect",int.class,int.class,int.class,int.class,int.class,int.class);
            if(extended!=null){
                Class<?> ext=extended.getClass();
                extendedJumps=optional(ext,"renderJumps");
                extendedBoss=optional(ext,"renderBossHearts");
                extendedRect=optional(ext,"drawTexturedModalRect",int.class,int.class,int.class,int.class,int.class,int.class);
            }
            cure=optional(p,"displayCureEffect");poison=optional(p,"displayPoisonEffect",int.class);poisonTime=p.getField("poisonTime");
            return true;
        }catch(ReflectiveOperationException|LinkageError failure){warn(failure);mod=null;return false;}
    }
    private static void warn(Throwable failure){if(!warned){warned=true;Logger.warn("[aether] original HUD render "+failure);}}
    private static void invoke(Method m,Object target,Object... args)throws ReflectiveOperationException{if(m!=null)m.invoke(target,args);}
    private static void render(Minecraft m,boolean effects){
        if(!resolve()||m.currentWorld==null||m.thePlayer==null||!m.thePlayer.isAlive())return;
        if(effects&&shieldWorld!=m.currentWorld&&currentPoison()==0)return;
        if(!effects&&m.currentScreen!=null)return;
                                                                                     
        boolean lsBlend=LegacyGL11.glIsEnabled(LegacyGL11.GL_BLEND),lsAlpha=LegacyGL11.glIsEnabled(LegacyGL11.GL_ALPHA_TEST),lsTexture=LegacyGL11.glIsEnabled(LegacyGL11.GL_TEXTURE_2D);
        var nativeColor=GLRenderer.getColor();var nativeShader=GLRenderer.getShader();int oldUnit=org.lwjgl.opengl.GL11.glGetInteger(org.lwjgl.opengl.GL13.GL_ACTIVE_TEXTURE);
        org.lwjgl.opengl.GL13.glActiveTexture(org.lwjgl.opengl.GL13.GL_TEXTURE0);
        int oldNativeTexture=org.lwjgl.opengl.GL11.glGetInteger(org.lwjgl.opengl.GL11.GL_TEXTURE_BINDING_2D);
        java.nio.IntBuffer tex=java.nio.IntBuffer.allocate(1);LegacyGL11.glGetInteger(LegacyGL11.GL_TEXTURE_BINDING_2D,tex);int oldLegacyTexture=tex.get(0);
        GLRenderer.pushFrame();if(owner!=null)BridgeRuntime.pushOwner(owner);drawing.set(m);
        try{
            LegacyGL11.glColor4f(1,1,1,1);
            LegacyGL11.glDisable(LegacyGL11.GL_DEPTH_TEST);LegacyGL11.glDepthMask(false);
            if(effects){
                if(shieldWorld==m.currentWorld)invoke(shield,mod,m);
                int p=currentPoison();if(p<0)invoke(cure,null);else if(p>0)invoke(poison,null,p%50);
            }else{
                if(!m.currentWorld.isClientSide&&!(Boolean)net.minecraft.client.option.GameSettings.HIDE_HEALTH_BAR.value&&net.minecraft.client.option.GameSettings.IMMERSIVE_MODE.drawHotbar())invoke(hearts,mod);
                if(net.minecraft.client.option.GameSettings.IMMERSIVE_MODE.drawHotbar()){
                    if(extendedJumps!=null)invokeExtended(extendedJumps);else invoke(jumps,mod);
                }
                LegacyAetherDimension.clearStaleBoss(m.currentWorld);
                boolean useExtended=extendedBoss!=null&&extendedBossMarked==extended;
                bossOffset.set(toastClearance(m,useExtended?106:128));
                try{if(useExtended)invokeExtended(extendedBoss);else invoke(boss,mod);}
                finally{bossOffset.remove();}
            }
        }catch(ReflectiveOperationException|LinkageError failure){warn(failure);}
        finally{
            try{
                LegacyGL11.glColor4f(1,1,1,1);
                if(lsBlend)LegacyGL11.glEnable(LegacyGL11.GL_BLEND);else LegacyGL11.glDisable(LegacyGL11.GL_BLEND);
                if(lsAlpha)LegacyGL11.glEnable(LegacyGL11.GL_ALPHA_TEST);else LegacyGL11.glDisable(LegacyGL11.GL_ALPHA_TEST);
                if(lsTexture)LegacyGL11.glEnable(LegacyGL11.GL_TEXTURE_2D);else LegacyGL11.glDisable(LegacyGL11.GL_TEXTURE_2D);
                LegacyGL11.glBindTexture(LegacyGL11.GL_TEXTURE_2D,oldLegacyTexture);
                GLRenderer.popFrame();GLRenderer.setColor1i(nativeColor);
                if(nativeShader!=null){GLRenderer.setShader(nativeShader);GLRenderer.globalSetUniforms(nativeShader);}
                org.lwjgl.opengl.GL13.glActiveTexture(org.lwjgl.opengl.GL13.GL_TEXTURE0);
                org.lwjgl.opengl.GL11.glBindTexture(org.lwjgl.opengl.GL11.GL_TEXTURE_2D,oldNativeTexture);
                org.lwjgl.opengl.GL13.glActiveTexture(oldUnit);
            }finally{drawing.remove();if(owner!=null)BridgeRuntime.popOwner();}
        }
    }
    private static void invokeExtended(Method method)throws ReflectiveOperationException{
        if(extendedOwner!=null)BridgeRuntime.pushOwner(extendedOwner);
        try{invoke(method,extended);}finally{if(extendedOwner!=null)BridgeRuntime.popOwner();}
    }
                                                                             
                                                                               
    public static void drawMountSafeRect(Object target,int x,int y,int u,int v,int w,int h){
        Minecraft m=drawing.get();
        if(m!=null&&m.thePlayer.vehicle instanceof net.minecraft.core.entity.Mob mob){
            int sw=m.resolution.getScaledWidthScreenCoords(),sh=m.resolution.getScaledHeightScreenCoords();
            for(var component:net.minecraft.client.gui.hud.component.HudComponents.INSTANCE.getComponents()){
                if(!(component instanceof net.minecraft.client.gui.hud.component.HudComponentVehicleHealthBar)||!component.isVisible())continue;
                int vx=component.getLayout().getComponentX(component,sw),vy=component.getLayout().getComponentY(component,sh);
                int n=(mob.getMaxHealth()+1)/2;float scale=component.getScale();
                boolean vertical=(Boolean)net.minecraft.client.option.GameSettings.VERTICAL_VEHICLE_BAR.value,flipped=(Boolean)net.minecraft.client.option.GameSettings.FLIP_VEHICLE_BAR.value;
                int low=flipped?Math.min(0,(10-n)*8):0,high=flipped?9*8+9:Math.max(0,n-1)*8+9;
                int left=vertical?vx:vx+Math.round(low*scale),right=vertical?vx+Math.round(9*scale):vx+Math.round(high*scale);
                int top=vertical?vy+Math.round(low*scale):vy,bottom=vertical?vy+Math.round(high*scale):vy+Math.round(9*scale);
                                                                                              
                if(y<bottom&&y+h>top&&right>sw/2-92&&left<sw/2+92)y=top-h-2;
            }
        }
        try{invoke(target==extended?extendedRect:rect,target,x,y,u,v,w,h);}catch(ReflectiveOperationException error){warn(error);}
    }
                                                                         
                                                                    
    public static void drawBossSafeRect(Object target,int x,int y,int u,int v,int w,int h){
        try{invoke(target==extended?extendedRect:rect,target,x,y+bossYOffset(),u,v,w,h);}
        catch(ReflectiveOperationException error){warn(error);}
    }
    private static int currentPoison(){try{return poisonTime==null?0:poisonTime.getInt(null);}catch(IllegalAccessException error){warn(error);return 0;}}
    public static void effects(Minecraft m){render(m,true);}
    public static void overlay(Minecraft m){render(m,false);}
}
