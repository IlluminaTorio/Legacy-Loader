package net.minecraft.src;

import net.minecraft.client.model.ModelPart;

   
                                                                      
                                                                           
                                                                         
                                                           
   
public class ModelQuadraped extends ModelBase {

        public ModelPart head;
        public ModelPart body;
        public ModelPart leg1;
        public ModelPart leg2;
        public ModelPart leg3;
        public ModelPart leg4;

        public ModelQuadraped(float scale, float yOffset) {
                head = new ModelPart(0, 0);
                head.addBox(-4.0F, -4.0F, -8.0F, 8, 8, 6, scale);
                head.setRotationPoint(0.0F, yOffset, -8.0F);

                leg1 = new ModelPart(0, 16);
                leg1.addBox(-2.0F, 0.0F, -2.0F, 4, 6, 4, scale);
                leg1.setRotationPoint(-3.0F, 18.0F + yOffset, 7.0F);

                leg2 = new ModelPart(0, 16);
                leg2.mirror = true;
                leg2.addBox(-2.0F, 0.0F, -2.0F, 4, 6, 4, scale);
                leg2.setRotationPoint(3.0F, 18.0F + yOffset, 7.0F);

                leg3 = new ModelPart(0, 16);
                leg3.addBox(-2.0F, 0.0F, -2.0F, 4, 6, 4, scale);
                leg3.setRotationPoint(-3.0F, 18.0F + yOffset, -5.0F);

                leg4 = new ModelPart(0, 16);
                leg4.mirror = true;
                leg4.addBox(-2.0F, 0.0F, -2.0F, 4, 6, 4, scale);
                leg4.setRotationPoint(3.0F, 18.0F + yOffset, -5.0F);

                body = new ModelPart(28, 8);
                body.addBox(-5.0F, -10.0F, -7.0F, 10, 16, 8, scale);
                body.setRotationPoint(0.0F, 17.0F + yOffset, 2.0F);
        }

        @Override
        public void render(float limbSwing, float limbSwingAmount, float ageInTicks,
                           float netHeadYaw, float headPitch, float scale) {
                setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale);
                head.render(scale);
                body.render(scale);
                leg1.render(scale);
                leg2.render(scale);
                leg3.render(scale);
                leg4.render(scale);
        }

        @Override
        public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks,
                                      float netHeadYaw, float headPitch, float scale) {
                head.rotateAngleX = headPitch / (180.0F / (float) Math.PI);
                head.rotateAngleY = netHeadYaw / (180.0F / (float) Math.PI);
                body.rotateAngleX = (float) Math.PI / 2.0F;

                leg1.rotateAngleX = net.minecraft.core.util.helper.MathHelper
                        .cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
                leg2.rotateAngleX = net.minecraft.core.util.helper.MathHelper
                        .cos(limbSwing * 0.6662F + (float) Math.PI) * 1.4F * limbSwingAmount;
                leg3.rotateAngleX = net.minecraft.core.util.helper.MathHelper
                        .cos(limbSwing * 0.6662F + (float) Math.PI) * 1.4F * limbSwingAmount;
                leg4.rotateAngleX = net.minecraft.core.util.helper.MathHelper
                        .cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
        }
}
