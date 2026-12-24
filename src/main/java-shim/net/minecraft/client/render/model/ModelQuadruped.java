package net.minecraft.client.render.model;

   
                                                                   
                                                                       
  
                                                  
                                                          
                                              
  
                                                                         
                                                                          
   
public class ModelQuadruped extends ModelBase {

    public Cube head;
    public Cube body;
    public Cube leg1;
    public Cube leg2;
    public Cube leg3;
    public Cube leg4;

                                                                     
    public ModelQuadruped(int legThickness, float scale) {
        head = new Cube(0, 0);
        head.addBox(-4.0F, -4.0F, -8.0F, 8, 8, 8, scale);
        head.setRotationPoint(0.0F, 18 - legThickness, -6.0F);

        body = new Cube(28, 8);
        body.addBox(-5.0F, -10.0F, -7.0F, 10, 16, 8, scale);
        body.setRotationPoint(0.0F, 17 - legThickness, 2.0F);

        leg1 = new Cube(0, 16);
        leg1.addBox(-2.0F, 0.0F, -2.0F, 4, legThickness, 4, scale);
        leg1.setRotationPoint(-3.0F, 24 - legThickness, 6.0F);

        leg2 = new Cube(0, 16);
        leg2.addBox(-2.0F, 0.0F, -2.0F, 4, legThickness, 4, scale);
        leg2.setRotationPoint(3.0F, 24 - legThickness, 6.0F);

        leg3 = new Cube(0, 16);
        leg3.addBox(-2.0F, 0.0F, -2.0F, 4, legThickness, 4, scale);
        leg3.setRotationPoint(-3.0F, 24 - legThickness, -4.0F);

        leg4 = new Cube(0, 16);
        leg4.addBox(-2.0F, 0.0F, -2.0F, 4, legThickness, 4, scale);
        leg4.setRotationPoint(3.0F, 24 - legThickness, -4.0F);
    }

    @Override
    public void render(float limbSwing, float limbSwingAmount, float ageInTicks,
                       float netHeadYaw, float headPitch, float scale) {
        setupAnimation(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale);
        head.render(scale);
        body.render(scale);
        leg1.render(scale);
        leg2.render(scale);
        leg3.render(scale);
        leg4.render(scale);
    }

    @Override
    public void setupAnimation(float limbSwing, float limbSwingAmount, float ageInTicks,
                               float netHeadYaw, float headPitch, float scale) {
                                                                           
                                                                           
                                                                          
                                                     
                                                             
                                                                  
        head.rotateAngleY = netHeadYaw / (180.0F / (float) Math.PI);
        head.rotateAngleX = headPitch / (180.0F / (float) Math.PI);
        body.rotateAngleX = (float) Math.PI / 2.0F;
        leg1.rotateAngleX = (float) Math.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
        leg2.rotateAngleX = (float) Math.cos(limbSwing * 0.6662F + (float) Math.PI) * 1.4F
                        * limbSwingAmount;
        leg3.rotateAngleX = (float) Math.cos(limbSwing * 0.6662F + (float) Math.PI) * 1.4F
                        * limbSwingAmount;
        leg4.rotateAngleX = (float) Math.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
    }
}
