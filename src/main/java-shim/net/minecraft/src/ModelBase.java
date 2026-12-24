package net.minecraft.src;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.model.ModelPart;

   
                                                                        
                                                                 
   
public class ModelBase {
                                                                                
        public float onGround;
                                                
        public boolean isRiding;

                                                                           
        public final List<ModelPart> boxList = new ArrayList<ModelPart>();

        public void setLivingAnimations(net.minecraft.core.entity.Mob mob, float limbSwing,
                                        float limbYaw, float partialTick) {
        }

                                                                                
        public void render(float f1, float f2, float f3, float f4, float f5, float f6) {
                setRotationAngles(f1, f2, f3, f4, f5, f6);
                for (ModelPart part : boxList) {
                        part.render(0.0625F);
                }
        }

                                                                           
        public void setRotationAngles(float f1, float f2, float f3, float f4, float f5, float f6) {
        }

                                                                
        public net.minecraft.client.model.ModelPart bipedRightArm;
}
