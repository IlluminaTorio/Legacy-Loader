package com.legacybridge.client;

import com.legacybridge.BridgeRuntime;
import net.minecraft.client.model.ModelPart;
import net.minecraft.core.entity.player.Player;
import net.minecraft.src.ModelBase;
import org.useless.dragonfly.models.entity.BoneTransform;
import org.useless.dragonfly.models.entity.StaticEntityModel;

                                                                                                
public final class LegacyPlayerModelTweaks {
    private static Class<?> config, source;
    private static ModelBase pose;
    private static boolean warned;
    private static boolean load() throws Exception {
        if(pose!=null)return true;
        for(Object mod:BridgeRuntime.REGISTERED_MODS){
            if(!mod.getClass().getName().equals("mod_playerModelTweak"))continue;
            config=mod.getClass();
            source=Class.forName("LegacyPlayerModelPose",true,config.getClassLoader());
            pose=(ModelBase)source.getConstructor().newInstance();
            return true;
        }
        return false;
    }
    private static ModelPart part(String n)throws Exception{return (ModelPart)source.getField("lb$pose$"+n).get(pose);}
    private static void bone(StaticEntityModel model,String n,ModelPart part,double baseX,double baseY,double baseZ){
        BoneTransform t=model.getTransform(n);if(t==null)return;
                                                                                                  
        t.rotX=-part.rotateAngleX;t.rotY=part.rotateAngleY;t.rotZ=-part.rotateAngleZ;
        t.posX=part.rotationPointX-baseX;
        t.posY=baseY-part.rotationPointY;
        t.posZ=part.rotationPointZ-baseZ;
    }
    public static void apply(Player p,StaticEntityModel model,float pt){
        if(model==null)return;
        try{
            if(!load())return;
            int preset=config.getField("Preset").getInt(null);
            source.getMethod("applySettings",int.class).invoke(null,preset);
            pose.onGround=p.getSwingProgress(pt);
            pose.isRiding=p.vehicle!=null;
            source.getField("lb$pose$j").setBoolean(pose,false);
            source.getField("lb$pose$k").setBoolean(pose,p.getHeldObject()!=null);
            source.getField("lb$pose$l").setBoolean(pose,p.isSneaking());
            float walk=p.walkAnimPos-p.walkAnimSpeed*(1-pt);
            float amp=Math.min(1,p.walkAnimSpeedO+(p.walkAnimSpeed-p.walkAnimSpeedO)*pt);
            float yaw=(p.yRotO+(p.yRot-p.yRotO)*pt)-(p.yBodyRotO+(p.yBodyRot-p.yBodyRotO)*pt);
            float pitch=p.xRotO+(p.xRot-p.xRotO)*pt;
            pose.setRotationAngles(walk,amp,p.tickCount+pt,yaw,pitch,0.0625f);
                                                                                                 
            ModelPart torso=part("c"),right=part("d"),left=part("e");
            bone(model,"torso",torso,0,0,0);
            bone(model,"head",part("a"),0,0,0);
            bone(model,"rightArm",right,-5,2,0);
            bone(model,"leftArm",left,5,2,0);
            bone(model,"rightLeg",part("f"),-2,12,0);
            bone(model,"leftLeg",part("g"),2,12,0);
            for(String n:new String[]{"rightArm","leftArm"}){
                BoneTransform arm=model.getTransform(n),body=model.getTransform("torso");
                if(arm!=null&&body!=null){arm.rotX-=body.rotX;arm.rotY-=body.rotY;arm.rotZ-=body.rotZ;arm.posX-=body.posX;arm.posY-=body.posY;arm.posZ-=body.posZ;}
            }
        }catch(Throwable failure){if(!warned){warned=true;com.legacybridge.Logger.warn("[PlayerModelTweaks] Original pose unavailable: "+failure);}}
    }
}
