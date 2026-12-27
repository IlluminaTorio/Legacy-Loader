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
                spiderNeck = new ModelPart(0, 0);
                spiderNeck.addBox(-3F, -3F, -3F, 6, 6, 6, f);
                spiderNeck.setRotationPoint(0.0F, i, 0.0F);
                spiderBody = new ModelPart(0, 12);
                spiderBody.addBox(-5F, -4F, -6F, 10, 8, 12, f);
                spiderBody.setRotationPoint(0.0F, i, 9F);
                leg1 = new ModelPart(18, 0);
                leg1.addBox(-15F, -1F, -1F, 16, 2, 2, f);
                leg1.setRotationPoint(-4F, i, 2.0F);
                leg2 = new ModelPart(18, 0);
                leg2.addBox(-1F, -1F, -1F, 16, 2, 2, f);
                leg2.setRotationPoint(4F, i, 2.0F);
                leg3 = new ModelPart(18, 0);
                leg3.addBox(-15F, -1F, -1F, 16, 2, 2, f);
                leg3.setRotationPoint(-4F, i, 1.0F);
                leg4 = new ModelPart(18, 0);
                leg4.addBox(-1F, -1F, -1F, 16, 2, 2, f);
                leg4.setRotationPoint(4F, i, 1.0F);
                leg5 = new ModelPart(18, 0);
                leg5.addBox(-15F, -1F, -1F, 16, 2, 2, f);
                leg5.setRotationPoint(-4F, i, 0.0F);
                leg6 = new ModelPart(18, 0);
                leg6.addBox(-1F, -1F, -1F, 16, 2, 2, f);
                leg6.setRotationPoint(4F, i, 0.0F);
                leg7 = new ModelPart(18, 0);
                leg7.addBox(-15F, -1F, -1F, 16, 2, 2, f);
                leg7.setRotationPoint(-4F, i, -1.0F);
                leg8 = new ModelPart(18, 0);
                leg8.addBox(-1F, -1F, -1F, 16, 2, 2, f);
                leg8.setRotationPoint(4F, i, -1.0F);
        }

        @Override
        public void render(float f, float f1, float f2, float f3, float f4, float f5) {
                setRotationAngles(f, f1, f2, f3, f4, f5);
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
                spiderHead.rotateAngleY = f3 / 57.295776F;
                spiderHead.rotateAngleX = f4 / 57.295776F;
                float spread=0.7853982F, yaw=0.3926991F;
                leg1.rotateAngleZ=-spread; leg2.rotateAngleZ=spread;
                leg3.rotateAngleZ=-spread*.74F; leg4.rotateAngleZ=spread*.74F;
                leg5.rotateAngleZ=-spread*.74F; leg6.rotateAngleZ=spread*.74F;
                leg7.rotateAngleZ=-spread; leg8.rotateAngleZ=spread;
                leg1.rotateAngleY=yaw*2F; leg2.rotateAngleY=-yaw*2F;
                leg3.rotateAngleY=yaw; leg4.rotateAngleY=-yaw;
                leg5.rotateAngleY=-yaw; leg6.rotateAngleY=yaw;
                leg7.rotateAngleY=-yaw*2F; leg8.rotateAngleY=yaw*2F;
                animatePair(leg1,leg2,f,f1,0F);
                animatePair(leg3,leg4,f,f1,(float)Math.PI);
                animatePair(leg5,leg6,f,f1,1.5707964F);
                animatePair(leg7,leg8,f,f1,4.712389F);
        }
        private static void animatePair(ModelPart left,ModelPart right,float swing,float amount,float phase){
                float dy=-(net.minecraft.core.util.helper.MathHelper.cos(swing*0.6662F*2F+phase)*0.4F)*amount;
                float dz=Math.abs(net.minecraft.core.util.helper.MathHelper.sin(swing*0.6662F+phase)*0.4F)*amount;
                left.rotateAngleY+=dy; right.rotateAngleY-=dy;
                left.rotateAngleZ+=dz; right.rotateAngleZ-=dz;
        }
}
