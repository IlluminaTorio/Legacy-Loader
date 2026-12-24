package net.minecraft.client.render.model;

   
                                                    
                                            
                                                                
   
public class ModelSlime extends ModelBase {

    public Cube slimeBodies;
    public Cube slimeRightEye;
    public Cube slimeLeftEye;
    public Cube slimeMouth;

    public ModelSlime(int numberOfSlices) {
        slimeBodies = new Cube(0, 0);
        slimeBodies.addBox(-4.0F, 16.0F, -4.0F, 8, 8, 8, 0.0F);
        slimeBodies.setRotationPoint(0.0F, 0.0F, 0.0F);

        slimeRightEye = new Cube(32, 0);
        slimeRightEye.addBox(1.0F, 18.0F, -4.0F, 2, 2, 2, 0.0F);
        slimeRightEye.setRotationPoint(0.0F, 0.0F, 0.0F);

        slimeLeftEye = new Cube(32, 4);
        slimeLeftEye.addBox(-3.0F, 18.0F, -4.0F, 2, 2, 2, 0.0F);
        slimeLeftEye.setRotationPoint(0.0F, 0.0F, 0.0F);

        slimeMouth = new Cube(32, 8);
        slimeMouth.addBox(-2.0F, 21.0F, -4.0F, 4, 1, 1, 0.0F);
        slimeMouth.setRotationPoint(0.0F, 0.0F, 0.0F);
    }

    @Override
    public void render(float f1, float f2, float f3, float f4, float f5, float f6) {
        setupAnimation(f1, f2, f3, f4, f5, f6);
        slimeBodies.render(f6);
        slimeRightEye.render(f6);
        slimeLeftEye.render(f6);
        slimeMouth.render(f6);
    }

    @Override
    public void setupAnimation(float f1, float f2, float f3, float f4, float f5, float f6) {
        slimeRightEye.rotateAngleY = f4 / (180.0F / (float) Math.PI);
        slimeLeftEye.rotateAngleY = f4 / (180.0F / (float) Math.PI);
    }
}
