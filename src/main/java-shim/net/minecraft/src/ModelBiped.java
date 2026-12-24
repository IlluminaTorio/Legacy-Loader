package net.minecraft.src;

import net.minecraft.client.model.ModelPart;

   
                                                                     
                                                                           
                                                                            
                                                                      
                                   
   
public class ModelBiped extends ModelBase {

        public ModelPart bipedHead;
        public ModelPart bipedHeadwear;
        public ModelPart bipedBody;
        public ModelPart bipedRightArm;
        public ModelPart bipedLeftArm;
        public ModelPart bipedRightLeg;
        public ModelPart bipedLeftLeg;
        public ModelPart bipedEars;
        public ModelPart bipedCloak;

                                                                         
        public int heldItemRight;
        public int heldItemLeft;
        public boolean aimedBow;
        public boolean isSneak;

        public ModelBiped() {
                this(0.0F);
        }

        public ModelBiped(float scale) {
                this(scale, 0.0F);
        }

        public ModelBiped(float scale, float yOffset) {
                bipedHead = new ModelPart(0, 0);
                bipedHead.addBox(-4.0F, -8.0F, -4.0F, 8, 8, 8, scale);
                bipedHead.setRotationPoint(0.0F, 0.0F + yOffset, 0.0F);

                bipedHeadwear = new ModelPart(32, 0);
                bipedHeadwear.addBox(-4.0F, -8.0F, -4.0F, 8, 8, 8, scale + 0.5F);
                bipedHeadwear.setRotationPoint(0.0F, 0.0F + yOffset, 0.0F);

                bipedBody = new ModelPart(16, 16);
                bipedBody.addBox(-4.0F, 0.0F, -2.0F, 8, 12, 4, scale);
                bipedBody.setRotationPoint(0.0F, 0.0F + yOffset, 0.0F);

                bipedRightArm = new ModelPart(40, 16);
                bipedRightArm.addBox(-3.0F, -2.0F, -2.0F, 4, 12, 4, scale);
                bipedRightArm.setRotationPoint(-5.0F, 2.0F + yOffset, 0.0F);

                bipedLeftArm = new ModelPart(40, 16);
                bipedLeftArm.mirror = true;
                bipedLeftArm.addBox(-1.0F, -2.0F, -2.0F, 4, 12, 4, scale);
                bipedLeftArm.setRotationPoint(5.0F, 2.0F + yOffset, 0.0F);

                bipedRightLeg = new ModelPart(0, 16);
                bipedRightLeg.addBox(-2.0F, 0.0F, -2.0F, 4, 12, 4, scale);
                bipedRightLeg.setRotationPoint(-2.0F, 12.0F + yOffset, 0.0F);

                bipedLeftLeg = new ModelPart(0, 16);
                bipedLeftLeg.mirror = true;
                bipedLeftLeg.addBox(-2.0F, 0.0F, -2.0F, 4, 12, 4, scale);
                bipedLeftLeg.setRotationPoint(2.0F, 12.0F + yOffset, 0.0F);
        }

        @Override
        public void render(float limbSwing, float limbSwingAmount, float ageInTicks,
                           float netHeadYaw, float headPitch, float scale) {
                setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale);
                bipedHead.render(scale);
                bipedBody.render(scale);
                bipedRightArm.render(scale);
                bipedLeftArm.render(scale);
                bipedRightLeg.render(scale);
                bipedLeftLeg.render(scale);
                bipedHeadwear.render(scale);
        }

                                                                     
        public void renderEars(float scale) {
                bipedEars.render(scale);
        }

                                         
        public void renderCloak(float scale) {
                bipedCloak.render(scale);
        }

        @Override
        public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks,
                                      float netHeadYaw, float headPitch, float scale) {
                bipedHead.rotateAngleY = netHeadYaw / (180.0F / (float) Math.PI);
                bipedHead.rotateAngleX = headPitch / (180.0F / (float) Math.PI);

                bipedRightArm.rotateAngleX = net.minecraft.core.util.helper.MathHelper
                        .cos(limbSwing * 0.6662F + (float) Math.PI) * 2.0F * limbSwingAmount * 0.5F;
                bipedLeftArm.rotateAngleX = net.minecraft.core.util.helper.MathHelper
                        .cos(limbSwing * 0.6662F) * 2.0F * limbSwingAmount * 0.5F;
                bipedRightArm.rotateAngleZ = 0.0F;
                bipedLeftArm.rotateAngleZ = 0.0F;
                bipedRightLeg.rotateAngleX = net.minecraft.core.util.helper.MathHelper
                        .cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
                bipedLeftLeg.rotateAngleX = net.minecraft.core.util.helper.MathHelper
                        .cos(limbSwing * 0.6662F + (float) Math.PI) * 1.4F * limbSwingAmount;
                bipedRightLeg.rotateAngleY = 0.0F;
                bipedLeftLeg.rotateAngleY = 0.0F;

                if (isRiding) {
                        bipedRightArm.rotateAngleX += -0.6F;
                        bipedLeftArm.rotateAngleX += -0.6F;
                        bipedRightLeg.rotateAngleX = -1.4F;
                        bipedLeftLeg.rotateAngleX = -1.4F;
                        bipedRightLeg.rotateAngleY = 0.3F;
                        bipedLeftLeg.rotateAngleY = -0.3F;
                }

                if (heldItemRight != 0) {
                        bipedRightArm.rotateAngleX = bipedRightArm.rotateAngleX * 0.5F
                                - ((float) Math.PI / 10.0F) * (float) heldItemRight;
                }
                if (heldItemLeft != 0) {
                        bipedLeftArm.rotateAngleX = bipedLeftArm.rotateAngleX * 0.5F
                                - ((float) Math.PI / 10.0F) * (float) heldItemLeft;
                }

                bipedRightArm.rotateAngleY = 0.0F;
                bipedLeftArm.rotateAngleY = 0.0F;

                if (onGround > 0.0F) {
                        float f6 = 1.0F - onGround;
                        float f7 = net.minecraft.core.util.helper.MathHelper.sin(f6 * (float) Math.PI);
                        float f8 = net.minecraft.core.util.helper.MathHelper.sin(onGround * (float) Math.PI)
                                * -(bipedHead.rotateAngleX - 0.7F) * 0.75F;
                        bipedRightArm.rotateAngleY = f7;
                        bipedLeftArm.rotateAngleY = -f7;
                        bipedRightArm.rotateAngleX += f8;
                        bipedLeftArm.rotateAngleX += f8;
                }

                bipedRightArm.rotateAngleZ += net.minecraft.core.util.helper.MathHelper
                        .cos(ageInTicks * 0.09F) * 0.05F + 0.05F;
                bipedLeftArm.rotateAngleZ -= net.minecraft.core.util.helper.MathHelper
                        .cos(ageInTicks * 0.09F) * 0.05F + 0.05F;
                bipedRightArm.rotateAngleX += net.minecraft.core.util.helper.MathHelper
                        .sin(ageInTicks * 0.067F) * 0.05F;
                bipedLeftArm.rotateAngleX -= net.minecraft.core.util.helper.MathHelper
                        .sin(ageInTicks * 0.067F) * 0.05F;

                if (isSneak) {
                        bipedBody.rotateAngleX = 0.5F;
                        bipedRightLeg.rotateAngleX += -0.5F;
                        bipedLeftLeg.rotateAngleX += -0.5F;
                        bipedRightArm.rotateAngleX += -0.4F;
                        bipedLeftArm.rotateAngleX += -0.4F;
                } else {
                        bipedBody.rotateAngleX = 0.0F;
                }
        }
}
