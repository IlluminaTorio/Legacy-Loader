package com.legacybridge.client;

import com.legacybridge.*;
import com.legacybridge.bridge.*;
import com.legacybridge.gl.LegacyGL11;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.renderer.*;
import net.minecraft.client.render.tessellator.TessellatorGeneral;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.player.Player;
import net.minecraft.src.Item;
import net.minecraft.src.ItemStack;
import org.useless.dragonfly.models.entity.StaticEntityModel;
import java.nio.IntBuffer;
import java.util.*;

                                                                          
                                                                         
                                                                           
                                                                     
                                                                              
   
public final class LegacyAether101Visuals {
    private LegacyAether101Visuals(){}
    private static final Set<String> logged=new HashSet<>();
    private record Part(String bone, ModelPart model){}
    private static Part box(String bone,int u,int v,float x,float y,float z,int w,int h,int d,float inflate,boolean mirror){
        ModelPart part=new ModelPart(u,v);part.mirror=mirror;part.addBox(x,y,z,w,h,d,inflate);
        return new Part(bone,part);
    }
    private static final Part PENDANT=box("torso",16,16,-4,0,-2,8,12,4,.6f,false);
    private static final Part GLOVE_R=box("rightArm",40,16,-3,-2,-2,4,12,4,.6f,false);
    private static final Part GLOVE_L=box("leftArm",40,16,-1,-2,-2,4,12,4,.6f,true);
    private static final Part CAPE=box("cape",0,0,-5,0,-1,10,16,1,0,false);
    private static final Part[] SHIELD={
        box("head",0,0,-4,-8,-4,8,8,8,1.25f,false),
        box("head",32,0,-4,-8,-4,8,8,8,1.75f,false),
        box("torso",16,16,-4,0,-2,8,12,4,1.25f,false),
        box("rightArm",40,16,-3,-2,-2,4,12,4,1.25f,false),
        box("leftArm",40,16,-1,-2,-2,4,12,4,1.25f,true),
        box("rightLeg",0,16,-2,0,-2,4,12,4,1.25f,false),
        box("leftLeg",0,16,-2,0,-2,4,12,4,1.25f,true)
    };
    public static boolean supported(Entity e){
        return e instanceof Player && e instanceof LegacyAether101State.Access && e.getClass().getName().equals("EntityPlayerAether");
    }
    private static ItemStack slot(Player p,int index){
        if(!supported(p))return null;
        var i=((LegacyAether101State.Access)p).lb$aetherInventory();
        if(i==null||index>=i.armorInventory.length)return null;
        return i.armorInventory[index];
    }
    private static boolean sameOriginal(ItemStack stack,Player p,String field){
        if(stack==null)return false;
        try{
            Object obj=Class.forName("AetherItems",false,p.getClass().getClassLoader()).getField(field).get(null);
            return obj instanceof Item item&&stack.itemID==item.shiftedIndex;
        }catch(ReflectiveOperationException error){warn("original accessory "+field,error);return false;}
    }
    public static boolean invisible(Entity e){
        return supported(e)&&!((Player)e).isSwinging&&sameOriginal(slot((Player)e,5),(Player)e,"InvisibilityCloak");
    }
    private static String texture(ItemStack stack)throws ReflectiveOperationException {
        if(stack==null||stack.getItem()==null)return null;
        Object result=stack.getItem().getClass().getField("texture").get(stack.getItem());
        return result instanceof String path&&!path.isEmpty()?path:null;
    }
    private static void color(ItemStack stack,Player p,float pt)throws ReflectiveOperationException{
        Item item=stack.getItem();
        int rgb=item.getColorFromDamage(0);
        boolean tint=item.getClass().getField("colouriseRender").getBoolean(item);
        float b=p.getBrightness(pt);
        LegacyGL11.glColor4f(tint?b*((rgb>>>16)&255)/255f:b,tint?b*((rgb>>>8)&255)/255f:b,tint?b*(rgb&255)/255f:b,1);
    }
    private static void draw(StaticEntityModel model,Part part,float capeTilt){
                                                                          
                                                                              
        GLRenderer.pushFrame();
        int[] mark=LegacyGL11.markDepth();
        try{
            model.translateToBone(part.bone());
            if(capeTilt!=0)GLRenderer.modelM4f().rotateX((float)Math.toRadians(-capeTilt));
                                                                     
            GLRenderer.modelM4f().scale(1,-1,1);
            part.model().render(1.0f);
        }finally{LegacyGL11.restoreDepth(mark);GLRenderer.popFrame();}
    }
    private static void part(StaticEntityModel model,Part part,ItemStack stack,Player p,float pt)throws ReflectiveOperationException{
        String path=texture(stack);if(path==null)return;
        LegacyEntityBridge.bindModTexture(path);
        color(stack,p,pt);
        draw(model,part,0);
        noted(part.bone(),path);
    }
    public static void thirdPerson(TessellatorGeneral tess,Player p,StaticEntityModel model,float pt){
        if(!supported(p)||model==null||invisible(p))return;
        ItemStack pendant=slot(p,4),cape=slot(p,5),shield=slot(p,6),glove=slot(p,10);
        if(pendant==null&&cape==null&&glove==null&&shield==null)return;
        drawScoped(tess,p,pt,()->{
            part(model,PENDANT,pendant,p,pt);
            part(model,GLOVE_R,glove,p,pt);part(model,GLOVE_L,glove,p,pt);
            String capeTexture=texture(cape);
            if(capeTexture!=null&&!sameOriginal(cape,p,"RepShield")&&!sameOriginal(cape,p,"InvisibilityCloak")){
                                                                           
                                                                               
                                                                            
                float tilt=6f+Math.min(45f,(float)Math.hypot(p.xd,p.zd)*100f)+(p.isSneaking()?25f:0f);
                LegacyEntityBridge.bindModTexture(capeTexture);LegacyGL11.glColor4f(1,1,1,1);draw(model,CAPE,tilt);
                noted("cape",capeTexture);
            }
            if(sameOriginal(shield,p,"RepShield")){
                Entity rider=LegacyEntityBridge.getRidingEntity(p);
                boolean glow=(p.onGround||(rider!=null&&rider.onGround))
                        &&LegacyEntityBridge.moveForward(p)==0&&LegacyEntityBridge.moveStrafing(p)==0;
                String path=glow?"/aether/mobs/energyGlow.png":"/aether/mobs/energyNotGlow.png";
                LegacyEntityBridge.bindModTexture(path);LegacyGL11.glColor4f(1,1,1,1);
                GLRenderer.setDepthMask(false);
                for(Part piece:SHIELD)draw(model,piece,0);
                noted("shield",path);
            }
        });
    }
    public static void hand(TessellatorGeneral tess,Player p,StaticEntityModel model,boolean left){
        if(!supported(p)||model==null||invisible(p))return;
        ItemStack glove=slot(p,10);if(glove==null)return;
        drawScoped(tess,p,1,()->part(model,left?GLOVE_L:GLOVE_R,glove,p,1));
    }
    interface Draw{void run()throws ReflectiveOperationException;}
    private static void drawScoped(TessellatorGeneral tess,Player p,float pt,Draw draw){
        drawModScoped(tess,p,pt,BridgeRuntime.ownerOfClass("RenderPlayerAether"),draw);
    }
    static void drawModScoped(TessellatorGeneral tess,Player p,float pt,LegacyModContainer owner,Draw draw){
        var oldShader=GLRenderer.getShader();int oldColor=GLRenderer.getColor();
                                                                            
                                                                            
                                                                            
        int oldUnit=org.lwjgl.opengl.GL11.glGetInteger(org.lwjgl.opengl.GL13.GL_ACTIVE_TEXTURE);
        int[] units={org.lwjgl.opengl.GL13.GL_TEXTURE0,org.lwjgl.opengl.GL13.GL_TEXTURE2,org.lwjgl.opengl.GL13.GL_TEXTURE3};
        int[] oldTextures=new int[units.length];
        for(int i=0;i<units.length;i++){org.lwjgl.opengl.GL13.glActiveTexture(units[i]);oldTextures[i]=org.lwjgl.opengl.GL11.glGetInteger(org.lwjgl.opengl.GL11.GL_TEXTURE_BINDING_2D);}
        org.lwjgl.opengl.GL13.glActiveTexture(org.lwjgl.opengl.GL13.GL_TEXTURE0);

        var oldS=GLRenderer.getBlendSFactor();var oldD=GLRenderer.getBlendDFactor();
        boolean blend=GLRenderer.isStateEnabled(State.BLEND),cull=GLRenderer.isStateEnabled(State.CULL_FACE),depth=GLRenderer.getDepthMask();
        float alpha=GLRenderer.getAlphaTest();
        boolean legacyBlend=LegacyGL11.glIsEnabled(LegacyGL11.GL_BLEND),legacyAlpha=LegacyGL11.glIsEnabled(LegacyGL11.GL_ALPHA_TEST),legacyTexture=LegacyGL11.glIsEnabled(LegacyGL11.GL_TEXTURE_2D);
        IntBuffer matrix=IntBuffer.allocate(1);LegacyGL11.glGetInteger(LegacyGL11.GL_MATRIX_MODE,matrix);int oldMatrix=matrix.get(0);
        int[] mark=LegacyGL11.markDepth();
        if(owner!=null)BridgeRuntime.pushOwner(owner);
        try{
            LegacyGL11.glMatrixMode(LegacyGL11.GL_MODELVIEW);LegacyGL11.beginEntityDraw(tess,p.getLightIndex(pt));
            LegacyGL11.glEnable(LegacyGL11.GL_TEXTURE_2D);LegacyGL11.glEnable(LegacyGL11.GL_BLEND);
            LegacyGL11.glBlendFunc(LegacyGL11.GL_SRC_ALPHA,LegacyGL11.GL_ONE_MINUS_SRC_ALPHA);
            LegacyGL11.glEnable(LegacyGL11.GL_ALPHA_TEST);
            GLRenderer.disableState(State.CULL_FACE);
            draw.run();
        }catch(Throwable failure){warn("native accessory layer",failure);}
        finally{
            try{
                LegacyGL11.restoreDepth(mark);LegacyGL11.endEntityDraw();
                LegacyGL11.glMatrixMode(oldMatrix);
                if(legacyBlend)LegacyGL11.glEnable(LegacyGL11.GL_BLEND);else LegacyGL11.glDisable(LegacyGL11.GL_BLEND);
                if(legacyAlpha)LegacyGL11.glEnable(LegacyGL11.GL_ALPHA_TEST);else LegacyGL11.glDisable(LegacyGL11.GL_ALPHA_TEST);
                if(legacyTexture)LegacyGL11.glEnable(LegacyGL11.GL_TEXTURE_2D);else LegacyGL11.glDisable(LegacyGL11.GL_TEXTURE_2D);
                if(blend)GLRenderer.enableState(State.BLEND);else GLRenderer.disableState(State.BLEND);
                GLRenderer.setBlendFunc(oldS,oldD);GLRenderer.setDepthMask(depth);GLRenderer.setAlphaTest(alpha);
                if(cull)GLRenderer.enableState(State.CULL_FACE);else GLRenderer.disableState(State.CULL_FACE);
                LegacyGL11.glColor4f(1,1,1,1);GLRenderer.setColor1i(oldColor);
                if(oldShader!=null){GLRenderer.setShader(oldShader);GLRenderer.globalSetUniforms(oldShader);}
                for(int i=0;i<units.length;i++){org.lwjgl.opengl.GL13.glActiveTexture(units[i]);org.lwjgl.opengl.GL11.glBindTexture(org.lwjgl.opengl.GL11.GL_TEXTURE_2D,oldTextures[i]);}
                org.lwjgl.opengl.GL13.glActiveTexture(oldUnit);

            }finally{if(owner!=null)BridgeRuntime.popOwner();}
        }
    }
    private static void noted(String part,String path){if(logged.add(part+":"+path))Logger.info("[Aether101 visual] original accessory geometry submitted "+part+" texture "+path);}
    private static void warn(String label,Throwable t){if(logged.add("error:"+label+":"+t.getClass().getName())){Logger.warn("[Aether101 visual] "+label+" failed: "+t);t.printStackTrace();}}
}
