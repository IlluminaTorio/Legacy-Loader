package net.minecraft.client.render.model;

   
                                                     
                                            
   
public class ModelChicken extends ModelBase {

    public Cube head;
    public Cube body;
    public Cube rightLeg;
    public Cube leftLeg;
    public Cube rightWing;
    public Cube leftWing;
    public Cube bill;
    public Cube chin;

    public ModelChicken() {
        head = new Cube(0, 0);
        head.addBox(-2.0F, -6.0F, -2.0F, 4, 6, 3, 0.0F);
        head.setRotationPoint(0.0F, 15.0F, -4.0F);

        bill = new Cube(14, 0);
        bill.addBox(-2.0F, -4.0F, -4.0F, 4, 2, 2, 0.0F);
        bill.setRotationPoint(0.0F, 15.0F, -4.0F);

        chin = new Cube(14, 0);
        chin.addBox(-1.0F, -2.0F, -3.0F, 2, 2, 1, 0.0F);
        chin.setRotationPoint(0.0F, 15.0F, -4.0F);

        body = new Cube(0, 9);
        body.addBox(-3.0F, -4.0F, -3.0F, 6, 8, 6, 0.0F);
        body.setRotationPoint(0.0F, 16.0F, 0.0F);

        rightLeg = new Cube(26, 0);
        rightLeg.addBox(-1.0F, 0.0F, -3.0F, 3, 5, 3, 0.0F);
        rightLeg.setRotationPoint(-2.0F, 19.0F, 1.0F);

        leftLeg = new Cube(26, 0);
        leftLeg.mirror = true;
        leftLeg.addBox(-1.0F, 0.0F, -3.0F, 3, 5, 3, 0.0F);
        leftLeg.setRotationPoint(1.0F, 19.0F, 1.0F);

        rightWing = new Cube(24, 13);
        rightWing.addBox(-1.0F, 0.0F, -3.0F, 1, 4, 6, 0.0F);
        rightWing.setRotationPoint(-3.0F, 15.0F, 0.0F);

        leftWing = new Cube(24, 13);
        leftWing.mirror = true;
        leftWing.addBox(0.0F, 0.0F, -3.0F, 1, 4, 6, 0.0F);
        leftWing.setRotationPoint(3.0F, 15.0F, 0.0F);
    }

    @Override
    public void render(float f1, float f2, float f3, float f4, float f5, float f6) {
        setupAnimation(f1, f2, f3, f4, f5, f6);
        head.render(f6);
        bill.render(f6);
        chin.render(f6);
        body.render(f6);
        rightLeg.render(f6);
        leftLeg.render(f6);
        rightWing.render(f6);
        leftWing.render(f6);
    }

    @Override
    public void setupAnimation(float limbSwing, float limbSwingAmount, float age,
                               float netHeadYaw, float headPitch, float f6) {
        head.rotateAngleY = netHeadYaw / (180.0F / (float) Math.PI);
        head.rotateAngleX = headPitch / (180.0F / (float) Math.PI);
        bill.rotateAngleY = head.rotateAngleY;
        bill.rotateAngleX = head.rotateAngleX;
        chin.rotateAngleY = head.rotateAngleY;
        chin.rotateAngleX = head.rotateAngleX;
        rightLeg.rotateAngleX = (float) Math.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
        leftLeg.rotateAngleX = (float) Math.cos(limbSwing * 0.6662F + (float) Math.PI) * 1.4F
                        * limbSwingAmount;
        rightWing.rotateAngleZ = age;
        leftWing.rotateAngleZ = -age;
    }
}
