package net.minecraft.client.render.model;

   
                                                               
                                                       
   
public class ModelCow extends ModelQuadruped {

    public Cube udders;
    public Cube horn1;
    public Cube horn2;

    public ModelCow() {
        super(12, 0.0F);
        head.setTextureOffset(0, 0);
        head.addBox(-4.0F, -4.0F, -6.0F, 8, 8, 6, 0.0F);
        head.setRotationPoint(0.0F, 6.0F, -8.0F);

        horn1 = new Cube(22, 0);
        horn1.addBox(-5.0F, -5.0F, -6.0F, 1, 3, 1, 0.0F);
        horn1.setRotationPoint(0.0F, 6.0F, -8.0F);

        horn2 = new Cube(22, 0);
        horn2.mirror = true;
        horn2.addBox(4.0F, -5.0F, -6.0F, 1, 3, 1, 0.0F);
        horn2.setRotationPoint(0.0F, 6.0F, -8.0F);

        udders = new Cube(52, 18);
        udders.addBox(-2.0F, -3.0F, 0.0F, 4, 6, 1, 0.0F);
    }

    @Override
    public void render(float f1, float f2, float f3, float f4, float f5, float f6) {
        super.render(f1, f2, f3, f4, f5, f6);
        horn1.render(f6);
        horn2.render(f6);
        udders.render(f6);
    }
}
