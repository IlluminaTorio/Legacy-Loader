package net.minecraft.client.render.model;

   
                                          
                                                              
   
public class ModelCreeper extends ModelBase {

    public Cube head;
    public Cube hair;
    public Cube body;
    public Cube leg1;
    public Cube leg2;
    public Cube leg3;
    public Cube leg4;

    public ModelCreeper() {
        this(0.0F);
    }

    public ModelCreeper(float scale) {
        head = new Cube(0, 0);
        head.addBox(-4.0F, -8.0F, -4.0F, 8, 8, 8, scale);
        head.setRotationPoint(0.0F, 6.0F, 0.0F);

        hair = new Cube(32, 0);
        hair.addBox(-4.0F, -8.0F, -4.0F, 8, 8, 8, scale + 0.5F);
        hair.setRotationPoint(0.0F, 6.0F, 0.0F);

        body = new Cube(16, 16);
        body.addBox(-4.0F, 0.0F, -2.0F, 8, 12, 4, scale);
        body.setRotationPoint(0.0F, 6.0F, 0.0F);

        leg1 = new Cube(0, 16);
        leg1.addBox(-2.0F, 0.0F, -2.0F, 4, 6, 4, scale);
        leg1.setRotationPoint(-2.0F, 18.0F, 4.0F);

        leg2 = new Cube(0, 16);
        leg2.addBox(-2.0F, 0.0F, -2.0F, 4, 6, 4, scale);
        leg2.setRotationPoint(2.0F, 18.0F, 4.0F);

        leg3 = new Cube(0, 16);
        leg3.addBox(-2.0F, 0.0F, -2.0F, 4, 6, 4, scale);
        leg3.setRotationPoint(-2.0F, 18.0F, -4.0F);

        leg4 = new Cube(0, 16);
        leg4.addBox(-2.0F, 0.0F, -2.0F, 4, 6, 4, scale);
        leg4.setRotationPoint(2.0F, 18.0F, -4.0F);
    }

    @Override
    public void render(float f1, float f2, float f3, float f4, float f5, float f6) {
        setupAnimation(f1, f2, f3, f4, f5, f6);
        head.render(f6);
        hair.render(f6);
        body.render(f6);
        leg1.render(f6);
        leg2.render(f6);
        leg3.render(f6);
        leg4.render(f6);
    }

    @Override
    public void setupAnimation(float limbSwing, float limbSwingAmount, float age,
                               float netHeadYaw, float headPitch, float f6) {
        head.rotateAngleY = netHeadYaw / (180.0F / (float) Math.PI);
        head.rotateAngleX = headPitch / (180.0F / (float) Math.PI);
        hair.rotateAngleY = head.rotateAngleY;
        hair.rotateAngleX = head.rotateAngleX;
        leg1.rotateAngleX = (float) Math.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
        leg2.rotateAngleX = (float) Math.cos(limbSwing * 0.6662F + (float) Math.PI) * 1.4F
                        * limbSwingAmount;
        leg3.rotateAngleX = (float) Math.cos(limbSwing * 0.6662F + (float) Math.PI) * 1.4F
                        * limbSwingAmount;
        leg4.rotateAngleX = (float) Math.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
    }
}
