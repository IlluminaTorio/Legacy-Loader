package com.legacybridge.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.render.ItemRenderer;
import net.minecraft.client.render.item.model.ItemModelStandard;
import net.minecraft.client.render.item.model.ItemModelDispatcher;
import net.minecraft.client.render.renderer.GLRenderer;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.item.ItemStack;
import org.joml.Matrix4f;
import org.useless.dragonfly.DisplayPos;

public final class LegacyHeldItemPose73 {
    private LegacyHeldItemPose73(){}
    public interface AuthoredFirst {void heldTransformFirstPerson(ItemRenderer renderer,Entity entity,ItemStack stack);}
    public interface AuthoredThird {void heldTransformThirdPerson(ItemRenderer renderer,Entity entity,ItemStack stack);}
    private record Hooks(boolean first,boolean third){}
    private static final ClassValue<Hooks> HOOKS=new ClassValue<>(){
        private boolean safe(Class<?> type,String name,Class<?> marker){
            try{
                var method=type.getMethod(name,ItemRenderer.class,Entity.class,ItemStack.class);
                for(Class<?> iface:method.getDeclaringClass().getInterfaces())if(iface==marker)return true;
            }catch(NoSuchMethodException unavailable){}
            return false;
        }
        @Override protected Hooks computeValue(Class<?> type){return new Hooks(safe(type,"heldTransformFirstPerson",AuthoredFirst.class),safe(type,"heldTransformThirdPerson",AuthoredThird.class));}
    };
    private static final ThreadLocal<Matrix4f> CAPTURE=new ThreadLocal<>();
    private static final DisplayPos IDENTITY=new DisplayPos(0,0,0,0,0,0,1,1,1);
    private static float rad(float angle){return (float)Math.toRadians(angle);}
    public static void glTranslatef(float x,float y,float z){Matrix4f m=CAPTURE.get();if(m!=null)m.translate(x,y,z);else com.legacybridge.gl.LegacyGL11.glTranslatef(x,y,z);}
    public static void glScalef(float x,float y,float z){Matrix4f m=CAPTURE.get();if(m!=null)m.scale(x,y,z);else com.legacybridge.gl.LegacyGL11.glScalef(x,y,z);}
    public static void glRotatef(float angle,float x,float y,float z){Matrix4f m=CAPTURE.get();if(m==null){com.legacybridge.gl.LegacyGL11.glRotatef(angle,x,y,z);return;}
        double norm=Math.sqrt((double)x*x+(double)y*y+(double)z*z);if(norm>0&&Double.isFinite(norm))m.rotate(rad(angle),(float)(x/norm),(float)(y/norm),(float)(z/norm));}
    private static Matrix4f oldGeometry(Matrix4f m){
        return m.translate(0,-.3f,0).scale(1.5f).rotateY(rad(50)).rotateZ(rad(335)).translate(-.9375f,-.0625f,0)
                .translate(.5f,.5f,-.03125f).rotateY(rad(180));
    }
    private static Matrix4f thirdAnchor(){
        Matrix4f old=oldGeometry(new Matrix4f().translate(0,.1875f,0).scale(.625f,-.625f,.625f).rotateX(rad(-100)).rotateY(rad(45)));
        DisplayPos p=ItemModelDispatcher.HANDHELD_THIRD_PERSON_RIGHT_HAND;
        return new Matrix4f().translate(p.tx,p.ty,p.tz).rotateX(rad(p.rx)).rotateY(rad(p.ry)).rotateZ(rad(p.rz))
                .scale(p.sx,p.sy,p.sz).mul(old.invert());
    }
    public static DisplayPos apply(ItemModelStandard model,String position,Entity holder,ItemStack stack,boolean mirror){
        if(!(model instanceof AuthoredFirst)&&!(model instanceof AuthoredThird)||holder==null||stack==null)return model.getDisplayPos(position);
        boolean first=DisplayPos.FIRST_PERSON_RIGHT_HAND.equals(position)||DisplayPos.FIRST_PERSON_LEFT_HAND.equals(position);
        boolean third=DisplayPos.THIRD_PERSON_RIGHT_HAND.equals(position)||DisplayPos.THIRD_PERSON_LEFT_HAND.equals(position);
        Hooks hooks=HOOKS.get(model.getClass());
        if(!(first&&hooks.first||third&&hooks.third))return model.getDisplayPos(position);
        var mc=Minecraft.getMinecraft();
        if(mc==null||mc.worldRenderer==null)return model.getDisplayPos(position);
        Matrix4f pose=new Matrix4f();
        Matrix4f prior=CAPTURE.get();
        CAPTURE.set(pose);
        try{
            if(first)((AuthoredFirst)model).heldTransformFirstPerson(mc.worldRenderer.itemRenderer,holder,stack);
            else ((AuthoredThird)model).heldTransformThirdPerson(mc.worldRenderer.itemRenderer,holder,stack);
        }catch(RuntimeException|LinkageError failure){
            return model.getDisplayPos(position);
        }finally{if(prior==null)CAPTURE.remove();else CAPTURE.set(prior);}
        if(!pose.isFinite())return model.getDisplayPos(position);
        Matrix4f adapted=first?new Matrix4f().rotateY(rad(45)).scale(.4f):thirdAnchor();
        oldGeometry(adapted.mul(pose));
        if(mirror)adapted=new Matrix4f().scale(-1f,1f,1f).mul(adapted).scale(-1f,1f,1f);
        GLRenderer.modelM4f().mul(adapted);
        return IDENTITY;
    }
}
