package net.minecraft.client.render.model;

   
                                                               
                                                              
   
public class ModelPig extends ModelQuadruped {

    public Cube nose;

    public ModelPig() {
        this(0.0F);
    }

    public ModelPig(float scale) {
        super(6, scale);
        head.setTextureOffset(16, 16);
        nose = new Cube(16, 32);
        nose.addBox(-2.0F, 0.0F, -9.0F, 4, 3, 1, scale);
        nose.setRotationPoint(0.0F, 12.0F, -6.0F);
    }

    @Override
    public void render(float f1, float f2, float f3, float f4, float f5, float f6) {
        super.render(f1, f2, f3, f4, f5, f6);
        nose.render(f6);
    }
}
