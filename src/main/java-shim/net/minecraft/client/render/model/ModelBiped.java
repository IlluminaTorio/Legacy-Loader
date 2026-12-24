package net.minecraft.client.render.model;

   
                                                                           
  
                                                                           
                                                                           
                                                                            
                                            
  
                                                  
                                                                        
                    
   
public class ModelBiped extends ModelBase {

    public Cube head;
    public Cube hair;
    public Cube body;
    public Cube armRight;
    public Cube armLeft;
    public Cube legRight;
    public Cube legLeft;
    public Cube ear;
    public Cube cloak;

    public boolean holdingLeftHand;
    public boolean holdingRightHand;
    public boolean holdingLarge;
    public boolean sneaking;

    public ModelBiped() {
        this(0.0F);
    }

    public ModelBiped(float scale) {
        this(scale, 0.0F);
    }

    public ModelBiped(float scale, float yOffset) {
        head = new Cube(0, 0);
        head.addBox(-4.0F, -8.0F, -4.0F, 8, 8, 8, scale);
        head.setRotationPoint(0.0F, 0.0F + yOffset, 0.0F);

        hair = new Cube(32, 0);
        hair.addBox(-4.0F, -8.0F, -4.0F, 8, 8, 8, scale + 0.5F);
        hair.setRotationPoint(0.0F, 0.0F + yOffset, 0.0F);

        body = new Cube(16, 16);
        body.addBox(-4.0F, 0.0F, -2.0F, 8, 12, 4, scale);
        body.setRotationPoint(0.0F, 0.0F + yOffset, 0.0F);

        armRight = new Cube(40, 16);
        armRight.addBox(-3.0F, -2.0F, -2.0F, 4, 12, 4, scale);
        armRight.setRotationPoint(-5.0F, 2.0F + yOffset, 0.0F);

        armLeft = new Cube(40, 16);
        armLeft.mirror = true;
        armLeft.addBox(-1.0F, -2.0F, -2.0F, 4, 12, 4, scale);
        armLeft.setRotationPoint(5.0F, 2.0F + yOffset, 0.0F);

        legRight = new Cube(0, 16);
        legRight.addBox(-2.0F, 0.0F, -2.0F, 4, 12, 4, scale);
        legRight.setRotationPoint(-2.0F, 12.0F + yOffset, 0.0F);

        legLeft = new Cube(0, 16);
        legLeft.mirror = true;
        legLeft.addBox(-2.0F, 0.0F, -2.0F, 4, 12, 4, scale);
        legLeft.setRotationPoint(2.0F, 12.0F + yOffset, 0.0F);

        ear = new Cube(24, 0);
        ear.addBox(-3F, -6F, -1F, 6, 6, 1, scale);
        cloak = new Cube(0, 0);
        cloak.addBox(-5F, 0F, -1F, 10, 16, 1, scale);
    }

    @Override
    public void render(float limbSwing, float limbSwingAmount, float ageInTicks,
                       float netHeadYaw, float headPitch, float scale) {
        setupAnimation(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale);
        head.render(scale);
        body.render(scale);
        armRight.render(scale);
        armLeft.render(scale);
        legRight.render(scale);
        legLeft.render(scale);
        hair.render(scale);

    }

                                                                               
    @Override
    public void setupAnimation(float limbSwing, float limbSwingAmount, float ageInTicks,
                               float netHeadYaw, float headPitch, float scale) {
        head.rotateAngleY = netHeadYaw / (180.0F / (float) Math.PI);
        head.rotateAngleX = headPitch / (180.0F / (float) Math.PI);
        hair.rotateAngleY = head.rotateAngleY;
        hair.rotateAngleX = head.rotateAngleX;

        armRight.rotateAngleX = (float) Math.cos(limbSwing * 0.6662F + (float) Math.PI) * 2.0F
                        * limbSwingAmount * 0.5F;
        armLeft.rotateAngleX = (float) Math.cos(limbSwing * 0.6662F) * 2.0F
                        * limbSwingAmount * 0.5F;
        armRight.rotateAngleZ = 0.0F;
        armLeft.rotateAngleZ = 0.0F;
        legRight.rotateAngleX = (float) Math.cos(limbSwing * 0.6662F) * 1.4F
                        * limbSwingAmount;
        legLeft.rotateAngleX = (float) Math.cos(limbSwing * 0.6662F + (float) Math.PI) * 1.4F
                        * limbSwingAmount;
        legRight.rotateAngleY = 0.0F;
        legLeft.rotateAngleY = 0.0F;

        if (isRiding) {
            armRight.rotateAngleX += -0.6283185F;
            armLeft.rotateAngleX += -0.6283185F;
            legRight.rotateAngleX = -1.5707964F;
            legLeft.rotateAngleX = -1.5707964F;
            legRight.rotateAngleY = 0.31415927F;
            legLeft.rotateAngleY = -0.31415927F;
        }

        if (holdingLeftHand) armLeft.rotateAngleX = armLeft.rotateAngleX * 0.5F - 0.3141593F;
        if (holdingRightHand) armRight.rotateAngleX = armRight.rotateAngleX * 0.5F - 0.3141593F;
        if (holdingLarge) {
            armRight.rotateAngleX = -1.0F;
            armLeft.rotateAngleX = -1.0F;
        }
        body.rotateAngleX = sneaking ? 0.5F : 0F;
        if (sneaking) {
            armRight.rotateAngleX += 0.4F;
            armLeft.rotateAngleX += 0.4F;
        }
    }

                          
    public void renderCloak(float scale) {
        cloak.render(scale);
    }
}
