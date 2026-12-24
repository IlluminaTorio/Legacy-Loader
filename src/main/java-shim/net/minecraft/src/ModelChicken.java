package net.minecraft.src;

import net.minecraft.client.model.ModelPart;

                                    
public class ModelChicken extends ModelBase {
        public ModelPart head;
        public ModelPart body;
        public ModelPart wing1;
        public ModelPart wing2;
        public ModelPart leg1;
        public ModelPart leg2;
        public ModelPart beak;
        public ModelPart wattle;

        public ModelChicken() {
                byte byte0 = 16;
                head = new ModelPart(0, 0);
                head.addBox(-2.0F, -6.0F, -2.0F, 4, 6, 3, 0.0F);
                head.setRotationPoint(0.0F, 15 + -byte0, -4.0F);
                beak = new ModelPart(14, 0);
                beak.addBox(-2.0F, -4.0F, -4.0F, 4, 2, 2, 0.0F);
                beak.setRotationPoint(0.0F, 15 + -byte0, -4.0F);
                wattle = new ModelPart(14, 0);
                wattle.addBox(-1.0F, -2.0F, -3.0F, 2, 2, 2, 0.0F);
                wattle.setRotationPoint(0.0F, 15 + -byte0, -4.0F);
                body = new ModelPart(0, 9);
                body.addBox(-3.0F, -4.0F, -3.0F, 6, 8, 6, 0.0F);
                body.setRotationPoint(0.0F, 16 + -byte0, 0.0F);
                wing1 = new ModelPart(24, 13);
                wing1.addBox(0.0F, 0.0F, -3.0F, 1, 4, 6, 0.0F);
                wing1.setRotationPoint(-4.0F, 13 + -byte0, 0.0F);
                wing1.mirror = true;
                wing2 = new ModelPart(24, 13);
                wing2.addBox(-1.0F, 0.0F, -3.0F, 1, 4, 6, 0.0F);
                wing2.setRotationPoint(4.0F, 13 + -byte0, 0.0F);
                leg1 = new ModelPart(26, 0);
                leg1.addBox(-1.0F, 0.0F, -3.0F, 3, 5, 3, 0.0F);
                leg1.setRotationPoint(-2.0F, 19 + -byte0, 1.0F);
                leg2 = new ModelPart(26, 0);
                leg2.addBox(-1.0F, 0.0F, -3.0F, 3, 5, 3, 0.0F);
                leg2.setRotationPoint(1.0F, 19 + -byte0, 1.0F);
                leg2.mirror = true;
        }

        @Override
        public void render(float f, float f1, float f2, float f3, float f4, float f5) {
                setRotationAngles(f, f1, f2, f3, f4, f5);
                head.render(f5);
                beak.render(f5);
                wattle.render(f5);
                body.render(f5);
                wing1.render(f5);
                wing2.render(f5);
                leg1.render(f5);
                leg2.render(f5);
        }

        @Override
        public void setRotationAngles(float f, float f1, float f2, float f3, float f4, float f5) {
                head.rotateAngleZ = f2 * 0.3F;
                head.rotateAngleX = f4 / (180F / (float) Math.PI);
                head.rotateAngleY = f3 / (180F / (float) Math.PI);
                wing1.rotateAngleX = f2 * 3.141593F * 0.9F;
                wing2.rotateAngleX = f2 * 3.141593F * 0.9F;
                wing1.rotateAngleZ = 0.0F;
                wing2.rotateAngleZ = 0.0F;
                leg1.rotateAngleX = net.minecraft.core.util.helper.MathHelper.cos(f * 0.6662F) * 1.4F * f1;
                leg2.rotateAngleX = net.minecraft.core.util.helper.MathHelper.cos(f * 0.6662F + 3.141593F) * 1.4F * f1;
        }
}
