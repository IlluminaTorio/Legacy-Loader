package net.minecraft.client.render.model;

   
                                                     
                                            
   
public class ModelSpider extends ModelBase {

    public Cube spiderHead;
    public Cube spiderNeck;
    public Cube spiderBody;
    public Cube spiderLeg1;
    public Cube spiderLeg2;
    public Cube spiderLeg3;
    public Cube spiderLeg4;
    public Cube spiderLeg5;
    public Cube spiderLeg6;
    public Cube spiderLeg7;
    public Cube spiderLeg8;

    public ModelSpider(float scale) {
        spiderHead = new Cube(32, 4);
        spiderHead.addBox(-4.0F, -4.0F, -8.0F, 8, 8, 8, scale);
        spiderHead.setRotationPoint(-3.0F, 15.0F, 12.0F);
        spiderNeck = new Cube(0, 12);
        spiderNeck.addBox(-3.0F, -5.0F, -6.0F, 6, 10, 6, scale);
        spiderNeck.setRotationPoint(-3.0F, 15.0F, 6.0F);
        spiderBody = new Cube(0, 0);
        spiderBody.addBox(-9.0F, -4.0F, -6.0F, 18, 8, 6, scale);
        spiderBody.setRotationPoint(-3.0F, 15.0F, 0.0F);

        Cube[] legs = {spiderLeg1 = new Cube(18, 0), spiderLeg2 = new Cube(18, 0),
                spiderLeg3 = new Cube(18, 0), spiderLeg4 = new Cube(18, 0),
                spiderLeg5 = new Cube(18, 0), spiderLeg6 = new Cube(18, 0),
                spiderLeg7 = new Cube(18, 0), spiderLeg8 = new Cube(18, 0)};
        float[][] pos = {{-19.0F, 15.0F, 4.0F}, {-17.0F, 15.0F, -4.0F},
                {-15.0F, 15.0F, 4.0F}, {-13.0F, 15.0F, -4.0F},
                {9.0F, 15.0F, 4.0F}, {7.0F, 15.0F, -4.0F},
                {5.0F, 15.0F, 4.0F}, {3.0F, 15.0F, -4.0F}};
        for (int i = 0; i < legs.length; i++) {
            legs[i].addBox(-15.0F, -1.5F, -1.5F, 30, 3, 3, scale);
            legs[i].setRotationPoint(pos[i][0], pos[i][1], pos[i][2]);
        }
    }

    @Override
    public void render(float f1, float f2, float f3, float f4, float f5, float f6) {
        setupAnimation(f1, f2, f3, f4, f5, f6);
        spiderHead.render(f6);
        spiderNeck.render(f6);
        spiderBody.render(f6);
        spiderLeg1.render(f6);
        spiderLeg2.render(f6);
        spiderLeg3.render(f6);
        spiderLeg4.render(f6);
        spiderLeg5.render(f6);
        spiderLeg6.render(f6);
        spiderLeg7.render(f6);
        spiderLeg8.render(f6);
    }

    @Override
    public void setupAnimation(float limbSwing, float limbSwingAmount, float f3,
                               float netHeadYaw, float headPitch, float f6) {
        spiderHead.rotateAngleY = netHeadYaw / (180.0F / (float) Math.PI);
        spiderHead.rotateAngleX = headPitch / (180.0F / (float) Math.PI);
        float a = (float) Math.cos(limbSwing * 0.6662F) * limbSwingAmount;
        float b = (float) Math.cos(limbSwing * 0.6662F + 0.7854F) * limbSwingAmount;
        float c = (float) Math.cos(limbSwing * 0.6662F + 1.5708F) * limbSwingAmount;
        float d = (float) Math.cos(limbSwing * 0.6662F + 2.3562F) * limbSwingAmount;
        spiderLeg1.rotateAngleZ = -a * 1.2F;
        spiderLeg2.rotateAngleZ = a * 1.2F;
        spiderLeg3.rotateAngleZ = -b * 1.2F;
        spiderLeg4.rotateAngleZ = b * 1.2F;
        spiderLeg5.rotateAngleZ = -c * 1.2F;
        spiderLeg6.rotateAngleZ = c * 1.2F;
        spiderLeg7.rotateAngleZ = -d * 1.2F;
        spiderLeg8.rotateAngleZ = d * 1.2F;
    }
}
