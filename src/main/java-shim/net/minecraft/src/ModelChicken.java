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
        public ModelPart rightLeg, leftLeg, rightWing, leftWing, bill, chin;

        public ModelChicken() {

                head = new ModelPart(0, 0);
                head.addBox(-2.0F, -6.0F, -2.0F, 4, 6, 3, 0.0F);
                head.setRotationPoint(0.0F, 15F, -4.0F);
                bill = beak = new ModelPart(14, 0);
                beak.addBox(-2.0F, -4.0F, -4.0F, 4, 2, 2, 0.0F);
                beak.setRotationPoint(0.0F, 15F, -4.0F);
                chin = wattle = new ModelPart(14, 4);
                wattle.addBox(-1.0F, -2.0F, -3.0F, 2, 2, 2, 0.0F);
                wattle.setRotationPoint(0.0F, 15F, -4.0F);
                body = new ModelPart(0, 9);
                body.addBox(-3.0F, -4.0F, -3.0F, 6, 8, 6, 0.0F);
                body.setRotationPoint(0.0F, 16F, 0.0F);
                rightWing = wing1 = new ModelPart(24, 13);
                wing1.addBox(0.0F, 0.0F, -3.0F, 1, 4, 6, 0.0F);
                wing1.setRotationPoint(-4.0F, 13F, 0.0F);
                leftWing = wing2 = new ModelPart(24, 13);
                wing2.addBox(-1.0F, 0.0F, -3.0F, 1, 4, 6, 0.0F);
                wing2.setRotationPoint(4.0F, 13F, 0.0F);
                rightLeg = leg1 = new ModelPart(26, 0);
                leg1.addBox(-1.0F, 0.0F, -3.0F, 3, 5, 3, 0.0F);
                leg1.setRotationPoint(-2.0F, 19F, 1.0F);
                leftLeg = leg2 = new ModelPart(26, 0);
                leg2.addBox(-1.0F, 0.0F, -3.0F, 3, 5, 3, 0.0F);
                leg2.setRotationPoint(1.0F, 19F, 1.0F);
        }

        @Override
        public void render(float f, float f1, float f2, float f3, float f4, float f5) {
                setRotationAngles(f, f1, f2, f3, f4, f5);
                head.render(f5);
                bill.render(f5);
                chin.render(f5);
                body.render(f5);
                rightLeg.render(f5);
                leftLeg.render(f5);
                rightWing.render(f5);
                leftWing.render(f5);
        }

        @Override
        public void setRotationAngles(float f, float f1, float f2, float f3, float f4, float f5) {
                head.rotateAngleX = -(f4 / 57.295776F);
                head.rotateAngleY = f3 / 57.295776F;
                bill.rotateAngleX = chin.rotateAngleX = head.rotateAngleX;
                bill.rotateAngleY = chin.rotateAngleY = head.rotateAngleY;
                body.rotateAngleX = 1.5707964F;
                rightLeg.rotateAngleX = net.minecraft.core.util.helper.MathHelper.cos(f * 0.6662F) * 1.4F * f1;
                leftLeg.rotateAngleX = net.minecraft.core.util.helper.MathHelper.cos(f * 0.6662F + 3.1415927F) * 1.4F * f1;
                rightWing.rotateAngleZ = f2;
                leftWing.rotateAngleZ = -f2;
        }
}
