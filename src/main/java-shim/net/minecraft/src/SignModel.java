package net.minecraft.src;

import net.minecraft.client.model.ModelPart;

                              
public class SignModel extends ModelBase {
        public ModelPart signBoard = new ModelPart(0, 0);
        public ModelPart signStick = new ModelPart(0, 14);

        public SignModel() {
                signBoard.addBox(-12F, -14F, -1F, 24, 12, 2, 0.0F);
                signStick.addBox(-1F, -2F, -1F, 2, 14, 2, 0.0F);
        }

        @Override
        public void render(float f, float f1, float f2, float f3, float f4, float f5) {
                signBoard.render(f5);
                signStick.render(f5);
        }

        @Override
        public void setRotationAngles(float f, float f1, float f2, float f3, float f4, float f5) {
        }
}
