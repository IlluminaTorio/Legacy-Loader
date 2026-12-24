package net.minecraft.src;

import net.minecraft.client.model.ModelPart;

                                                                 
public class ModelSpider extends ModelBase {
        public ModelPart spiderHead;
        public ModelPart spiderNeck;
        public ModelPart spiderBody;
        public ModelPart leg1;
        public ModelPart leg2;
        public ModelPart leg3;
        public ModelPart leg4;
        public ModelPart leg5;
        public ModelPart leg6;
        public ModelPart leg7;
        public ModelPart leg8;
        private static final int NUM_LEGS = 8;

        public ModelSpider() {
                float f = 0.0F;
                int i = 15;
                spiderHead = new ModelPart(32, 4);
                spiderHead.addBox(-4F, -4F, -8F, 8, 8, 8, f);
                spiderHead.setRotationPoint(0.0F, i, -3F);
                spiderNeck = new ModelPart(0, 12);
                spiderNeck.addBox(-3F, -3F, -3F, 6, 6, 6, f);
                spiderNeck.setRotationPoint(0.0F, i, 0.0F);
                spiderBody = new ModelPart(0, 18);
                spiderBody.addBox(-5F, -4F, -6F, 10, 8, 12, f);
                spiderBody.setRotationPoint(0.0F, i, 9F);
                leg1 = new ModelPart(18, 0);
                leg1.addBox(-15F, -1F, -1F, 16, 2, 2, f);
                leg1.setRotationPoint(-3F, i, 2.0F);
                leg2 = new ModelPart(18, 0);
                leg2.addBox(-1F, -1F, -1F, 16, 2, 2, f);
                leg2.setRotationPoint(3F, i, 2.0F);
                leg3 = new ModelPart(18, 0);
                leg3.addBox(-15F, -1F, -1F, 16, 2, 2, f);
                leg3.setRotationPoint(-3.5F, i, 1.0F);
                leg4 = new ModelPart(18, 0);
                leg4.addBox(-1F, -1F, -1F, 16, 2, 2, f);
                leg4.setRotationPoint(3.5F, i, 1.0F);
                leg5 = new ModelPart(18, 0);
                leg5.addBox(-15F, -1F, -1F, 16, 2, 2, f);
                leg5.setRotationPoint(-3F, i, 0.0F);
                leg6 = new ModelPart(18, 0);
                leg6.addBox(-1F, -1F, -1F, 16, 2, 2, f);
                leg6.setRotationPoint(3F, i, 0.0F);
                leg7 = new ModelPart(18, 0);
                leg7.addBox(-14F, -1F, -1F, 15, 2, 2, f);
                leg7.setRotationPoint(-2F, i, -1.0F);
                leg8 = new ModelPart(18, 0);
                leg8.addBox(-1F, -1F, -1F, 15, 2, 2, f);
                leg8.setRotationPoint(2F, i, -1.0F);
        }

        @Override
        public void render(float f, float f1, float f2, float f3, float f4, float f5) {
                setRotationAngles(f, f1, f2, f3, f4, f5);
                float f6 = ((float) (0 % 3) * 3.141593F * 2.0F) / 3.0F;
                float f7 = ((float) (1 % 3) * 3.141593F * 2.0F) / 3.0F;
                spiderHead.render(f5);
                spiderNeck.render(f5);
                spiderBody.render(f5);
                leg1.render(f5);
                leg2.render(f5);
                leg3.render(f5);
                leg4.render(f5);
                leg5.render(f5);
                leg6.render(f5);
                leg7.render(f5);
                leg8.render(f5);
        }

        @Override
        public void setRotationAngles(float f, float f1, float f2, float f3, float f4, float f5) {
                spiderHead.rotateAngleY = f3 / (180F / (float) Math.PI);
                spiderHead.rotateAngleX = f4 / (180F / (float) Math.PI);
                float f6 = ((float) (0 % 3) * 3.141593F * 2.0F) / 3.0F;
                leg1.rotateAngleZ = f2 * 3.141593F * 0.25F;
                leg2.rotateAngleZ = -f2 * 3.141593F * 0.25F;
                leg3.rotateAngleZ = f2 * 3.141593F * 0.25F;
                leg4.rotateAngleZ = -f2 * 3.141593F * 0.25F;
                leg5.rotateAngleZ = f2 * 3.141593F * 0.25F;
                leg6.rotateAngleZ = -f2 * 3.141593F * 0.25F;
                leg7.rotateAngleZ = f2 * 3.141593F * 0.25F;
                leg8.rotateAngleZ = -f2 * 3.141593F * 0.25F;
                leg1.rotateAngleY = f6;
                leg2.rotateAngleY = -f6;
                leg3.rotateAngleY = f6 + 3.141593F;
                leg4.rotateAngleY = -f6 + 3.141593F;
                leg5.rotateAngleY = f6;
                leg6.rotateAngleY = -f6;
                leg7.rotateAngleY = f6 + 3.141593F;
                leg8.rotateAngleY = -f6 + 3.141593F;
        }
}
