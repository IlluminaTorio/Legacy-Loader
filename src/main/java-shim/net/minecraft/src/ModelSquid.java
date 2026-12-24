package net.minecraft.src;

import net.minecraft.client.model.ModelPart;

                         
public class ModelSquid extends ModelBase {
        public ModelPart squidBody;
        public ModelPart[] squidTentacles = new ModelPart[8];

        public ModelSquid() {
                squidBody = new ModelPart(0, 0);
                squidBody.addBox(-6F, -8F, -6F, 12, 16, 12, 0.0F);
                squidTentacles[0] = new ModelPart(48, 0);
                squidTentacles[0].addBox(-1F, 0.0F, -1F, 2, 18, 2, 0.0F);
                squidTentacles[1] = new ModelPart(48, 0);
                squidTentacles[1].addBox(-1F, 0.0F, -1F, 2, 18, 2, 0.0F);
                squidTentacles[2] = new ModelPart(48, 0);
                squidTentacles[2].addBox(-1F, 0.0F, -1F, 2, 18, 2, 0.0F);
                squidTentacles[3] = new ModelPart(48, 0);
                squidTentacles[3].addBox(-1F, 0.0F, -1F, 2, 18, 2, 0.0F);
                squidTentacles[4] = new ModelPart(48, 0);
                squidTentacles[4].addBox(-1F, 0.0F, -1F, 2, 18, 2, 0.0F);
                squidTentacles[5] = new ModelPart(48, 0);
                squidTentacles[5].addBox(-1F, 0.0F, -1F, 2, 18, 2, 0.0F);
                squidTentacles[6] = new ModelPart(48, 0);
                squidTentacles[6].addBox(-1F, 0.0F, -1F, 2, 18, 2, 0.0F);
                squidTentacles[7] = new ModelPart(48, 0);
                squidTentacles[7].addBox(-1F, 0.0F, -1F, 2, 18, 2, 0.0F);
        }

        @Override
        public void render(float f, float f1, float f2, float f3, float f4, float f5) {
                setRotationAngles(f, f1, f2, f3, f4, f5);
                squidBody.render(f5);
                for (int i = 0; i < squidTentacles.length; i++) {
                        squidTentacles[i].render(f5);
                }
        }

        @Override
        public void setRotationAngles(float f, float f1, float f2, float f3, float f4, float f5) {
                for (int i = 0; i < squidTentacles.length; i++) {
                        double d = i * 3.141592653589793D * 2.0D / squidTentacles.length;
                        squidTentacles[i].rotateAngleX = f2 + (float) Math.cos(d) * 1.2F * f1;
                        squidTentacles[i].rotateAngleZ = (float) Math.sin(d) * 1.2F * f1;
                        squidTentacles[i].rotationPointY = 8.0F;
                        squidTentacles[i].rotationPointX = (float) Math.cos(d) * 5.0F;
                        squidTentacles[i].rotationPointZ = (float) Math.sin(d) * 5.0F;
                }
        }
}
