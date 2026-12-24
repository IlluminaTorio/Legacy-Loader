package com.legacybridge.client;

import com.legacybridge.BridgeRuntime;
import com.legacybridge.LegacyClassLoader;
import com.legacybridge.Logger;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.EntityRendererDispatcher;
import net.minecraft.client.render.renderer.*;
import net.minecraft.client.render.tessellator.TessellatorGeneral;
import net.minecraft.core.entity.*;
import net.minecraft.core.entity.animal.MobAnimal;
import java.lang.reflect.Field;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.zip.ZipFile;

                                                                            
                                                                       
public final class LegacyPetsOverlay {
    private static Class<?> mod;
    private static boolean checked,warned;
    private static Field team,orders,state,maxhealth,kills;
    private LegacyPetsOverlay(){}
    private static boolean ready(){
        if(checked)return mod!=null;
        var owner=BridgeRuntime.ownerOfClass("mod_Pets");
        if(owner==null)return false;
        checked=true;
        try(var z=new ZipFile(owner.jar)){
            String root=owner.classRoot==null?"":owner.classRoot;
            if(!hash(z,root+"mod_Pets.class","0083f8110ac40141fce1bac68b1a1d90991e88136d7204c60565d506b4d306e0")||
                !hash(z,root+"gv.class","99857c6b7e4b3990a8e042d90db7d45ee2ecd53855572a66e45b1edfe9f9c1e1"))return false;
            mod=Class.forName("mod_Pets",false,LegacyClassLoader.sharedOrNull());
            team=Mob.class.getField("team");orders=Mob.class.getField("orders");state=Mob.class.getField("state");maxhealth=Mob.class.getField("maxhealth");kills=Mob.class.getField("kills");
            Logger.info("[Pets] exact optional original health/order overlay enabled");
        }catch(Exception|LinkageError failure){mod=null;Logger.warn("[Pets] optional overlay setup "+failure);}
        return mod!=null;
    }
    private static boolean hash(ZipFile z,String n,String h)throws Exception{
        var e=z.getEntry(n);if(e==null)return false;try(var in=z.getInputStream(e)){return h.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(in.readAllBytes())));}
    }
    private static boolean setting(String n)throws Exception{
        Object o=mod.getField(n).get(null);return o!=null&&Boolean.TRUE.equals(o.getClass().getMethod("get").invoke(o));
    }
    private static int palette(String n,int index)throws Exception{
        int[] colors=(int[])mod.getField(n).get(null);return index>=0&&index<colors.length?colors[index]:0;
    }
    private static void quad(TessellatorGeneral t,double x0,double y0,double x1,double y1,float r,float g,float b,float a){
        t.startDrawingQuads();t.setColor4f(r,g,b,a);t.addVertex(x0,y0,0);t.addVertex(x0,y1,0);t.addVertex(x1,y1,0);t.addVertex(x1,y0,0);t.draw();
    }
    private static void colorQuad(TessellatorGeneral t,double x0,double y0,double x1,double y1,int rgb){
        quad(t,x0,y0,x1,y1,((rgb>>16)&255)/255f,((rgb>>8)&255)/255f,(rgb&255)/255f,1);
    }
    public static void render(EntityRendererDispatcher d,TessellatorGeneral t,Entity e,double x,double y,double z){
        if(!(e instanceof MobPathfinder m)||!ready()||!m.isAlive())return;
        try{
            int tm=team.getInt(m);
            if(tm!=1&&!mod.getField("allHealthBars").getBoolean(null))return;
            var player=Minecraft.getMinecraft().thePlayer;
            if(player==null||(setting("healthBarsLOS")&&!m.canEntityBeSeen(player)))return;
            int health=m.getHealth(),maximum=Math.max(1,Math.max(health,maxhealth.getInt(m)));
            boolean order=setting("showOrders"),showKills=tm==1&&!(m instanceof MobAnimal)&&setting("showKills")&&m.distanceTo(player)<=8;
            GLRenderer.pushFrame();
            try{
                GLRenderer.modelM4f().translate((float)x,(float)y+2.3f,(float)z)
                    .rotateY((float)Math.toRadians(-d.viewLerpYaw)).rotateX((float)Math.toRadians(d.viewLerpPitch)).scale(.05f,.03f,.05f);
                GLRenderer.globalSetLightEnabled(false);GLRenderer.setDepthMask(false);GLRenderer.disableState(State.DEPTH_TEST);
                GLRenderer.enableState(State.BLEND);GLRenderer.setBlendFunc(BlendFactor.SRC_ALPHA,BlendFactor.ONE_MINUS_SRC_ALPHA);
                GLRenderer.disableState(State.CULL_FACE);GLRenderer.setShader(Shaders.COLOR);
                quad(t,-10,-1,10,4,1,0,0,.6f);
                quad(t,-10,-1,-10+20.0*health/maximum,4,0,1,0,1);
                if(order){colorQuad(t,-4,-4,10,-1,palette("idToOrderColor",orders.getInt(m)));colorQuad(t,-10,-4,-4,-1,palette("idToStateColor",state.getInt(m)));}
            }finally{
                GLRenderer.enableState(State.DEPTH_TEST);GLRenderer.setDepthMask(true);GLRenderer.globalSetLightEnabled(true);
                GLRenderer.enableState(State.CULL_FACE);GLRenderer.disableState(State.BLEND);GLRenderer.popFrame();
            }
            if(showKills){
                GLRenderer.pushFrame();try{
                    GLRenderer.modelM4f().translate((float)x,(float)y+2.15f,(float)z).rotateY((float)Math.toRadians(-d.viewLerpYaw))
                        .rotateX((float)Math.toRadians(d.viewLerpPitch)).scale(-.026666667f,-.026666667f,.026666667f);
                    GLRenderer.globalSetLightEnabled(false);String msg="Kills: "+kills.getInt(m);d.font.render(msg,-d.font.stringWidth(msg)/2,0).setColor(0xFFFFFF).call();
                }finally{GLRenderer.globalSetLightEnabled(true);GLRenderer.popFrame();}
            }
        }catch(Throwable failure){if(!warned){warned=true;Logger.warn("[Pets] optional native overlay render "+failure);}}
    }
}
