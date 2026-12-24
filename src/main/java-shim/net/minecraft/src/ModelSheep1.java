package net.minecraft.src;

import net.minecraft.client.model.ModelPart;

                                                                               
public class ModelSheep1 extends ModelBase {
        public ModelPart head;
        public ModelPart body;
        public ModelPart leg1;
        public ModelPart leg2;
        public ModelPart leg3;
        public ModelPart leg4;

        public ModelSheep1() {
                head = new ModelPart(0, 0);
                head.addBox(-3F, -4F, -6F, 6, 6, 8, 0.0F);
                head.setRotationPoint(0.0F, 6F, -8F);
                body = new ModelPart(28, 8);
                body.addBox(-4F, -6F, -7F, 8, 16, 6, 0.0F);
                body.setRotationPoint(0.0F, 11F, 5F);
                leg1 = new ModelPart(0, 16);
                leg1.addBox(-2F, 0.0F, -2F, 4, 12, 4, 0.0F);
                leg1.setRotationPoint(-3F, 14F, 7F);
                leg2 = new ModelPart(0, 16);
                leg2.addBox(-2F, 0.0F, -2F, 4, 12, 4, 0.0F);
                leg2.mirror = true;
                leg2.setRotationPoint(3F, 14F, 7F);
                leg3 = new ModelPart(0, 16);
                leg3.addBox(-2F, 0.0F, -2F, 4, 12, 4, 0.0F);
                leg3.setRotationPoint(-3F, 14F, -5F);
                leg4 = new ModelPart(0, 16);
                leg4.addBox(-2F, 0.0F, -2F, 4, 12, 4, 0.0F);
                leg4.mirror = true;
                leg4.setRotationPoint(3F, 14F, -5F);
        }

        @Override
        public void render(float f, float f1, float f2, float f3, float f4, float f5) {
                setRotationAngles(f, f1, f2, f3, f4, f5);
                head.render(f5);
                body.render(f5);
                leg1.render(f5);
                leg2.render(f5);
                leg3.render(f5);
                leg4.render(f5);
        }

        @Override
        public void setRotationAngles(float f, float f1, float f2, float f3, float f4, float f5) {
                head.rotateAngleX = f4 / (180F / (float) Math.PI);
                head.rotateAngleY = f3 / (180F / (float) Math.PI);
                body.rotateAngleX = 1.570796F;
                leg1.rotateAngleX = net.minecraft.core.util.helper.MathHelper.cos(f * 0.6662F) * 1.4F * f1;
                leg2.rotateAngleX = net.minecraft.core.util.helper.MathHelper.cos(f * 0.6662F + 3.141593F) * 1.4F * f1;
                leg3.rotateAngleX = net.minecraft.core.util.helper.MathHelper.cos(f * 0.6662F + 3.141593F) * 1.4F * f1;
                leg4.rotateAngleX = net.minecraft.core.util.helper.MathHelper.cos(f * 0.6662F) * 1.4F * f1;
        }
}
