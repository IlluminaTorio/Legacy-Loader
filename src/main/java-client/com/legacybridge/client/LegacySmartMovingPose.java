package com.legacybridge.client;

import com.legacybridge.LegacyPlayerBases;
import com.legacybridge.LegacyPlayerAPIMovement;
import com.legacybridge.Logger;
import java.lang.reflect.Field;
import net.minecraft.client.model.ModelPart;
import net.minecraft.core.entity.player.Player;
import net.minecraft.src.ModelBiped;
import net.minecraft.src.Render;
import net.minecraft.src.RenderManager;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.useless.dragonfly.data.entity.mojang.Bone;
import org.useless.dragonfly.models.entity.BoneTransform;
import org.useless.dragonfly.models.entity.StaticEntityModel;
import org.useless.dragonfly.models.entity.mojang.StaticEntityModelMojang;




public final class LegacySmartMovingPose {
    private LegacySmartMovingPose() {}
    private static volatile ModelBiped sourcePose;
    private static volatile boolean warned;
    private static final String[] BONES={"waist","body","torso","head","rightArm","leftArm","rightLeg","leftLeg"};
    private static final String[] PARENTS={null,"waist","body","body","torso","torso","body","body"};
    private static final Matrix4f C=new Matrix4f().translate(0,24,0).scale(1,-1,1);
    private static final Matrix4f INV_C=new Matrix4f(C).invert();
    private static final float PIXEL_WORLD=0.062539086f*0.9375f;
    private static final ClassValue<java.util.Map<String,Field>> FIELDS=new ClassValue<>(){
        @Override protected java.util.Map<String,Field> computeValue(Class<?> type){
            var out=new java.util.HashMap<String,Field>();
            for(Class<?> c=type;c!=null;c=c.getSuperclass())for(Field f:c.getDeclaredFields()){
                if(!out.containsKey(f.getName())){f.setAccessible(true);out.put(f.getName(),f);}
            }
            return out;
        }
    };
    private static Field field(Object target,String n)throws NoSuchFieldException{
        Field f=FIELDS.get(target.getClass()).get(n);if(f==null)throw new NoSuchFieldException(target.getClass().getName()+"."+n);return f;
    }
    private static boolean bool(Object p,String n)throws ReflectiveOperationException{return field(p,n).getBoolean(p);}
    private static float num(Object p,String n)throws ReflectiveOperationException{return field(p,n).getFloat(p);}
    private static int integer(Object p,String n)throws ReflectiveOperationException{return field(p,n).getInt(p);}
    private static void set(Object p,String n,boolean v)throws ReflectiveOperationException{field(p,n).setBoolean(p,v);}
    private static void set(Object p,String n,float v)throws ReflectiveOperationException{field(p,n).setFloat(p,v);}
    private static void set(Object p,String n,int v)throws ReflectiveOperationException{field(p,n).setInt(p,v);}



    public static boolean register(Object renderer){
        if(!(renderer instanceof Render legacy)||!renderer.getClass().getName().equals("net.minecraft.move.RenderPlayer"))return false;
        try{
            Object original=field(renderer,"render").get(renderer);
            Object model=field(original,"modelBipedMain").get(original);
            if(!(model instanceof ModelBiped pose)||!pose.getClass().getName().equals("net.minecraft.move.ModelPlayer"))return false;
            legacy.setRenderManager(RenderManager.instance);
            sourcePose=pose;
            Logger.info("[SmartMoving] registered original ModelPlayer pose on native renderer");
            return true;
        }catch(ReflectiveOperationException|LinkageError failure){Logger.warn("[SmartMoving] source pose registration failed: "+failure);return false;}
    }

    private static Object moving(Player p)throws ReflectiveOperationException{
        for(Object base:LegacyPlayerBases.bases(p))if(base.getClass().getName().equals("net.minecraft.move.SmartMovingPlayerBase"))return field(base,"moving").get(base);
        return null;
    }
    private static boolean authenticSkeleton(StaticEntityModelMojang model){
        for(int i=0;i<BONES.length;i++){
            Bone bone=model.data.bones.get(BONES[i]);if(bone==null||!java.util.Objects.equals(bone.parent,PARENTS[i])||!model.transformMap.containsKey(BONES[i]))return false;
            if(bone.rotation[0]!=0||bone.rotation[1]!=0||bone.rotation[2]!=0)return false;
        }
        return true;
    }
    private static float interpolation(Object source,String previous,String current,float pt)throws ReflectiveOperationException{
        float a=num(source,previous),b=num(source,current);return Math.min(1f,a+(b-a)*pt);
    }
    private static void reset(BoneTransform t){boolean visible=t.visible;t.reset();t.visible=visible;}

    public static void apply(Player p,StaticEntityModel nativeModel,float pt){
        ModelBiped pose=sourcePose;if(pose==null||!(nativeModel instanceof StaticEntityModelMojang model)||!LegacyPlayerAPIMovement.active(p)||!authenticSkeleton(model))return;
        try{
            Object m=moving(p);if(m==null)return;
            boolean climb=bool(m,"isClimbing"),crawl=bool(m,"isCrawling"),crawlClimb=bool(m,"isCrawlClimbing"),swim=bool(m,"isSwimming")&&!bool(m,"isDipping"),dive=bool(m,"isDiving");
            if(!climb&&!crawl&&!crawlClimb&&!swim&&!dive)return;
            boolean both=crawlClimb||(climb&&crawl);
            set(pose,"isClimb",climb&&!crawl&&!crawlClimb);set(pose,"handsClimbType",integer(m,"actualHandsClimbType"));set(pose,"feetClimbType",integer(m,"actualFeetClimbType"));
            set(pose,"isSwim",swim);set(pose,"isDive",dive);set(pose,"isCrawl",crawl&&!climb);set(pose,"isCrawlClimb",both);
            set(pose,"crawlClimbHeight",both?((Number)m.getClass().getMethod("getCenterCrawlClimbHeight").invoke(m)).floatValue():0f);
            set(pose,"isJump",Boolean.TRUE.equals(m.getClass().getMethod("isJumping").invoke(m)));
            set(pose,"totalVerticalDistance",num(m,"field_703_S_vertical")-num(m,"field_704_R_vertical")*(1-pt));
            set(pose,"currentVerticalSpeed",interpolation(m,"field_705_Q_vertical","field_704_R_vertical",pt));
            set(pose,"totalDistance",num(m,"field_703_S_all")-num(m,"field_704_R_all")*(1-pt));
            set(pose,"currentSpeed",interpolation(m,"field_705_Q_all","field_704_R_all",pt));set(pose,"setVerticalRotation",-1f);
            pose.onGround=p.getSwingProgress(pt);pose.isRiding=p.vehicle!=null;pose.isSneak=p.isSneaking();set(pose,"aimedBow",p.getHeldObject()!=null);set(pose,"heldItemLeft",false);
            float walk=p.walkAnimPos-p.walkAnimSpeed*(1-pt),amp=Math.min(1f,p.walkAnimSpeedO+(p.walkAnimSpeed-p.walkAnimSpeedO)*pt);
            float yaw=(p.yRotO+(p.yRot-p.yRotO)*pt)-(p.yBodyRotO+(p.yBodyRot-p.yBodyRotO)*pt),pitch=p.xRotO+(p.xRot-p.xRotO)*pt;

            pose.setRotationAngles(walk,amp,p.tickCount+pt,yaw,pitch,0.0625f);
            float offset=num(m,"heightOffset")/PIXEL_WORLD;
            Matrix4f body=global(pose.bipedBody,null,0,0,0,offset);
            Matrix4f head=global(pose.bipedHead,pose.bipedBody,0,0,0,offset);
            Matrix4f rightArm=global(pose.bipedRightArm,pose.bipedBody,-5,2,0,offset);
            Matrix4f leftArm=global(pose.bipedLeftArm,pose.bipedBody,5,2,0,offset);
            Matrix4f rightLeg=global(pose.bipedRightLeg,pose.bipedBody,-2,12,0,offset);
            Matrix4f leftLeg=global(pose.bipedLeftLeg,pose.bipedBody,2,12,0,offset);
            for(String n:BONES)reset(model.getTransform(n));
            applyBone(model,"body",body,new Matrix4f());
            applyBone(model,"head",head,body);applyBone(model,"rightArm",rightArm,body);applyBone(model,"leftArm",leftArm,body);
            applyBone(model,"rightLeg",rightLeg,body);applyBone(model,"leftLeg",leftLeg,body);
        }catch(Throwable failure){if(!warned){warned=true;Logger.warn("[SmartMoving] original pose transfer failed: "+failure);}}
    }



    private static void append(Matrix4f out,ModelPart part,Object child)throws ReflectiveOperationException{
        float x=part.rotateAngleX,y=part.rotateAngleY,z=part.rotateAngleZ,px=part.rotationPointX,py=part.rotationPointY,pz=part.rotationPointZ;
        if(x==0&&y==0&&z==0&&px==0&&py==0&&pz==0)return;
        if(child!=null){if(bool(child,"ignoreBaseRotationX"))x=0;if(bool(child,"ignoreBaseRotationY"))y=0;if(bool(child,"ignoreBaseRotationZ"))z=0;}
        out.translate(px,py,pz);
        switch(integer(part,"rotationOrder")){
            case 1 -> out.rotateY(y).rotateZ(z).rotateX(x);
            case 2 -> out.rotateZ(z).rotateX(x).rotateY(y);
            case 3 -> out.rotateX(x).rotateZ(z).rotateY(y);
            case 4 -> out.rotateY(y).rotateX(x).rotateZ(z);
            case 5 -> out.rotateX(x).rotateY(y).rotateZ(z);
            default -> out.rotateZ(z).rotateY(y).rotateX(x);
        }
        out.scale(num(part,"scaleX"),num(part,"scaleY"),num(part,"scaleZ"));
        out.translate(16*num(part,"offsetX"),16*num(part,"offsetY"),16*num(part,"offsetZ"));
    }
    private static Matrix4f global(ModelPart part,ModelPart parent,float baseX,float baseY,float baseZ,float rootOffset)throws ReflectiveOperationException{
        Matrix4f old=new Matrix4f();if(parent!=null&&!bool(part,"ignoreBase"))append(old,parent,part);append(old,part,null);

        return new Matrix4f().translate(0,rootOffset,0).mul(C).mul(old).translate(-baseX,-baseY,-baseZ).mul(INV_C);
    }
    private static void applyBone(StaticEntityModelMojang model,String name,Matrix4f wanted,Matrix4f parent){
        Matrix4f local=new Matrix4f(parent).invert().mul(wanted);Vector3f scale=local.getScale(new Vector3f());
        Quaternionf rotation=local.getUnnormalizedRotation(new Quaternionf()).normalize();Vector3f angles=rotation.getEulerAnglesZYX(new Vector3f());
        Bone bone=model.data.bones.get(name);Vector3f pivot=new Vector3f((float)bone.pivot[0],(float)bone.pivot[1],(float)bone.pivot[2]);
        Vector3f position=local.getTranslation(new Vector3f()).sub(pivot).add(rotation.transform(new Vector3f(pivot)));
        BoneTransform t=model.getTransform(name);t.posX=position.x;t.posY=position.y;t.posZ=position.z;

        t.rotX=-angles.x;t.rotY=angles.y;t.rotZ=-angles.z;t.scaleX=scale.x;t.scaleY=scale.y;t.scaleZ=scale.z;
    }
}
