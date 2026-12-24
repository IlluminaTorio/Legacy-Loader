package net.minecraft.client.render.model;

   
                                                                      
                                                                       
        
  
                                                                     
   
public class ModelZombie extends ModelBiped {

    public ModelZombie() {
        this(0.0F);
    }

    public ModelZombie(float scale) {
        super(scale);
                                       
        armRight.rotateAngleX = -1.5707964F;
        armLeft.rotateAngleX = -1.5707964F;
    }

                                         
    public void parts(float f1, float f2) {
        armRight.rotateAngleX = -1.5707964F;
        armLeft.rotateAngleX = -1.5707964F;
    }

    @Override
    public void setupAnimation(float limbSwing, float limbSwingAmount, float ageInTicks,
                               float netHeadYaw, float headPitch, float scale) {
        super.setupAnimation(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale);
                                                                 
        parts(limbSwing, limbSwingAmount);
    }
}
