package com.legacybridge.client;

import com.legacybridge.*;
import com.legacybridge.bridge.LegacyEntityBridge;
import com.legacybridge.gl.LegacyGL11;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.renderer.GLRenderer;
import net.minecraft.client.render.tessellator.TessellatorGeneral;
import net.minecraft.core.entity.player.Player;
import org.useless.dragonfly.models.entity.StaticEntityModel;

                                                                            
                                                                   
public final class LegacyE22Visuals {
    private static final java.util.Set<String> reported=new java.util.HashSet<>();
    private static final ModelPart CAPE=new ModelPart(0,0);
    static{CAPE.addBox(-5,0,-1,10,16,1,0);}
    private LegacyE22Visuals(){}
                                                                             
                                                                               
                                                                                       
    public static void slingPose(Player player,net.minecraft.core.item.ItemStack stack){
        if(!LegacyE22Compat.active()||player==null||stack==null)return;
        try{
            var legacy=net.minecraft.src.ItemStack.of(stack).getItem();
            if(legacy==null||!legacy.getClass().getName().equals("E22_ItemSling")||BridgeRuntime.ownerOfClass("E22_ItemSling")!=BridgeRuntime.ownerOfClass("mod_2by2"))return;
            var type=legacy.getClass();
            float angle=((Number)type.getMethod("onRenderTick").invoke(null)).floatValue();
            float lift=type.getField("fireProgress_sin").getFloat(null)*.32f;
            GLRenderer.modelM4f().rotateX((float)Math.toRadians(-angle)).translate(0,lift,0);
            net.minecraft.src.InventoryPlayer.viewOf(player).syncFromCore();
        }catch(ReflectiveOperationException|RuntimeException|LinkageError e){if(reported.add("sling error"))Logger.warn("[E22] original sling render tick "+e);}
    }
    public static void thirdPerson(TessellatorGeneral t,Player p,StaticEntityModel model,float pt){
        if(!LegacyE22Compat.active()||model==null||!(p instanceof LegacyE22Compat.Access a)||a.lb$e22Inventory()==null)return;
        var back=a.lb$e22Inventory().specialInventory[0];
        var shield=a.lb$e22Inventory().specialInventory[2];
        boolean chute=false;try{chute=p.getClass().getField("isUsingParachute").getBoolean(p);}catch(ReflectiveOperationException ignored){}
        if((back==null||back.getItem()==null)&&(shield==null||shield.getItem()==null)&&!chute)return;
        final boolean parachute=chute;
        var owner=BridgeRuntime.ownerOfClass("mod_ExpandInv");if(owner==null)return;
        LegacyAether101Visuals.drawModScoped(t,p,pt,owner,()->{
            var l=LegacyClassLoader.sharedOrNull();var item=back==null?null:back.getItem();
            if(parachute)drawChute(model);
            if(shield!=null&&shield.getItem()!=null)drawShield(model,p,shield,pt,false);
            var packClass=Class.forName("EI_ItemPack",false,l);
            if(packClass.isInstance(item)){
                Object pack=packClass.getField("modelPack").get(item);
                if(pack!=null){
                    var pc=pack.getClass();String path=(String)pc.getMethod("getTextureSheet").invoke(pack);
                    if(LegacyEntityBridge.resolveModTexture(path)!=null){
                        LegacyEntityBridge.bindModTexture(path);
                        float b=p.getBrightness(pt);LegacyGL11.glColor4f(b,b,b,1);
                        pc.getField("isSneak").setBoolean(pack,p.isSneaking());
                        GLRenderer.pushFrame();int[] mark=LegacyGL11.markDepth();
                        try{model.translateToBone("torso");GLRenderer.modelM4f().scale(.65f,-.65f,.65f);
                            pc.getMethod("render",float.class).invoke(pack,1f);}
                        finally{LegacyGL11.restoreDepth(mark);GLRenderer.popFrame();}
                        if(reported.add(item.getClass().getName()))Logger.info("[E22 visuals] original pack mesh "+item.getClass().getName()+" "+path);
                    }
                }
            }
            var cloakClass=Class.forName("EI_ItemCloak",false,l);
            var cloakPackClass=Class.forName("EI_ItemPackCloak",false,l);
            if(cloakClass.isInstance(item)||cloakPackClass.isInstance(item)){
                String path=(String)cloakClass.getMethod("getTextureFromDamage",int.class).invoke(null,back.getItemDamage());
                if(LegacyEntityBridge.resolveModTexture(path)==null)return;
                LegacyEntityBridge.bindModTexture(path);LegacyGL11.glColor4f(1,1,1,1);
                GLRenderer.pushFrame();int[] mark=LegacyGL11.markDepth();
                try{model.translateToBone("cape");
                    float tilt=6f+Math.min(45f,(float)Math.hypot(p.xd,p.zd)*100f)+(p.isSneaking()?25f:0f);
                    GLRenderer.modelM4f().rotateX((float)Math.toRadians(-tilt));GLRenderer.modelM4f().scale(1,-1,1);CAPE.render(1f);}
                finally{LegacyGL11.restoreDepth(mark);GLRenderer.popFrame();}
                if(reported.add(path))Logger.info("[E22 visuals] original cloak "+path);
            }
        });
    }
    private static void drawChute(StaticEntityModel model){
        String path="/INVENTORY/chute.png";
        if(LegacyEntityBridge.resolveModTexture(path)==null)return;
        LegacyEntityBridge.bindModTexture(path);LegacyGL11.glColor4f(1,1,1,1);
        GLRenderer.pushFrame();int[] mark=LegacyGL11.markDepth();
        try{
            model.translateToBone("torso");GLRenderer.modelM4f().scale(16,-16,16);
            var t=net.minecraft.src.Tessellator.instance;
            quad(t,0,.25,0,1,new double[][]{{.5,-2.2,1},{-.5,-2.2,1},{-.5,-2.2,-1},{.5,-2.2,-1}});
            quad(t,0,.25,0,1,new double[][]{{-1.5,-1.8,-1},{-.5,-2.2,-1},{-.5,-2.2,1},{-1.5,-1.8,1}});
            quad(t,0,.25,0,1,new double[][]{{.5,-2.2,-1},{1.5,-1.8,-1},{1.5,-1.8,1},{.5,-2.2,1}});
            LegacyGL11.glDisable(LegacyGL11.GL_TEXTURE_2D);
            for(double[][] line:new double[][][]{{{1.5,-1.8,-1},{.16,0,.15}},{{-1.5,-1.8,-1},{-.16,0,.15}},{{-1.5,-1.8,1},{-.16,.4,.25}},{{1.5,-1.8,1},{.16,.4,.25}}}){
                t.startDrawing(LegacyGL11.GL_LINES);t.setColorOpaque_I(0x777777);for(double[] v:line)t.addVertex(v[0],v[1],v[2]);t.draw();
            }
            LegacyGL11.glEnable(LegacyGL11.GL_TEXTURE_2D);
        }finally{LegacyGL11.restoreDepth(mark);GLRenderer.popFrame();}
        if(reported.add(path))Logger.info("[E22 visuals] original parachute canopy "+path);
    }
    private static void quad(net.minecraft.src.Tessellator t,double u0,double u1,double v0,double v1,double[][] vertices){
        t.startDrawingQuads();
        double[][] uv={{u0,v0},{u1,v0},{u1,v1},{u0,v1}};
        for(int i=0;i<4;i++){var p=vertices[i];t.addVertexWithUV(p[0],p[1],p[2],uv[i][0],uv[i][1]);}t.draw();
    }
    private static void drawShield(StaticEntityModel model,Player p,net.minecraft.src.ItemStack st,float pt,boolean first)throws ReflectiveOperationException{
        var item=st.getItem();var type=Class.forName("E22_ItemShield",false,LegacyClassLoader.sharedOrNull());
        if(!type.isInstance(item)||!Boolean.TRUE.equals(type.getMethod("IsShieldEnabled",Player.class).invoke(null,p)))return;
        String path=(String)type.getMethod("getTextureFile").invoke(item);
        if(LegacyEntityBridge.resolveModTexture(path)==null)return;
        LegacyEntityBridge.bindModTexture(path);float b=p.getBrightness(pt);LegacyGL11.glColor4f(b,b,b,1);
        GLRenderer.pushFrame();int[] mark=LegacyGL11.markDepth();
        try{
            model.translateToBone("leftArm");GLRenderer.modelM4f().scale(16,-16,16);
                                                                             
            LegacyGL11.glTranslatef(-.0625f,.4375f,.0625f);
            LegacyGL11.glTranslatef(.5f,.1875f,-.1875f);
            LegacyGL11.glScalef(.375f,.375f,.375f);
            LegacyGL11.glRotatef(60,0,0,1);LegacyGL11.glRotatef(-90,1,0,0);LegacyGL11.glRotatef(20,0,0,1);
            LegacyGL11.glRotatef(45,0,0,1);LegacyGL11.glScalef(1.5f,1.5f,1.5f);LegacyGL11.glTranslatef(0,-.2f,.05f);
            LegacyGL11.glTranslatef(0,-.3f,0);LegacyGL11.glScalef(1.5f,1.5f,1.5f);
            LegacyGL11.glRotatef(50,0,1,0);LegacyGL11.glRotatef(335,0,0,1);LegacyGL11.glTranslatef(-.9375f,-.0625f,0);
            shieldMesh(st.getIconIndex(),false);
        }finally{LegacyGL11.restoreDepth(mark);GLRenderer.popFrame();}
        if(reported.add("shield:"+st.getIconIndex()))Logger.info("[E22 visuals] original shield icon "+st.getIconIndex()+" both sides");
    }
    public static void firstPerson(TessellatorGeneral t,Player p,float pt,float equip){
        if(!LegacyE22Compat.active()||!(p instanceof LegacyE22Compat.Access a)||a.lb$e22Inventory()==null)return;
        var st=a.lb$e22Inventory().specialInventory[2];if(st==null||st.getItem()==null)return;
        var owner=BridgeRuntime.ownerOfClass("mod_ExpandInv");if(owner==null)return;
        LegacyAether101Visuals.drawModScoped(t,p,pt,owner,()->{
            var type=Class.forName("E22_ItemShield",false,LegacyClassLoader.sharedOrNull());
            if(!type.isInstance(st.getItem())||!Boolean.TRUE.equals(type.getMethod("IsShieldEnabled",Player.class).invoke(null,p)))return;
            String path=(String)type.getMethod("getTextureFile").invoke(st.getItem());if(LegacyEntityBridge.resolveModTexture(path)==null)return;
            LegacyEntityBridge.bindModTexture(path);float b=p.getBrightness(pt);LegacyGL11.glColor4f(b,b,b,1);
            GLRenderer.pushFrame();int[] mark=LegacyGL11.markDepth();
            try{
                float swing=p.getSwingProgress(pt),f7=(float)Math.sin(swing*Math.PI),f9=(float)Math.sin(Math.sqrt(swing)*Math.PI);
                LegacyGL11.glTranslatef(-f9*.9f-.9f,(float)Math.sin(Math.sqrt(swing)*Math.PI*2)*.2f-.2f,-f7);
                LegacyGL11.glTranslatef(1,-.65f*.8f-(1-equip)*.6f,-.9f*.8f);
                LegacyGL11.glRotatef(60*f7,0,1,0);
                if(p.isSneaking()){LegacyGL11.glTranslatef(.05f,.7f,.15f);LegacyGL11.glRotatef(45,.1f,.1f,1);}
                else LegacyGL11.glTranslatef(-.2f,0,.01f);
                LegacyGL11.glScalef(.8f,.8f,.8f);
                LegacyGL11.glTranslatef(0,-.3f,0);LegacyGL11.glScalef(1.5f,1.5f,1.5f);LegacyGL11.glTranslatef(-.9375f,-.0625f,0);
                shieldMesh(st.getIconIndex(),true);
            }finally{LegacyGL11.restoreDepth(mark);GLRenderer.popFrame();}
            if(reported.add("first-shield:"+st.getIconIndex()))Logger.info("[E22 visuals] original first-person shield "+st.getIconIndex());
        });
    }
    private static void shieldMesh(int icon,boolean first){
        var t=net.minecraft.src.Tessellator.instance;
        int front=first?icon+16:icon,back=first?icon:icon+16;
        double u=front%16/16d,v=front/16/16d,U=u+15.99/256,V=v+15.99/256;
        quad(t,U,u,V,v,new double[][]{{0,0,0},{1,0,0},{1,1,0},{0,1,0}});
        u=back%16/16d;v=back/16/16d;U=u+15.99/256;V=v+15.99/256;
        quad(t,U,u,v,V,new double[][]{{0,1,-.0625},{1,1,-.0625},{1,0,-.0625},{0,0,-.0625}});
                                                                           
                                                                           
        u=icon%16/16d;v=icon/16/16d;U=u+15.99/256;V=v+15.99/256;
        for(int n=0;n<16;n++){double x=n/16d,xx=x+1/16d,us=U+(u-U)*x-.001953125,vs=V+(v-V)*x-.001953125;
            quad(t,us,us,V,v,new double[][]{{x,0,-.0625},{x,0,0},{x,1,0},{x,1,-.0625}});
            quad(t,us,us,v,V,new double[][]{{xx,1,-.0625},{xx,1,0},{xx,0,0},{xx,0,-.0625}});
            quad(t,U,u,vs,vs,new double[][]{{0,xx,0},{1,xx,0},{1,xx,-.0625},{0,xx,-.0625}});
            quad(t,u,U,vs,vs,new double[][]{{1,x,0},{0,x,0},{0,x,-.0625},{1,x,-.0625}});
        }
    }
}
