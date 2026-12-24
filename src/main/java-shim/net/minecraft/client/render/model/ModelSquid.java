package net.minecraft.client.render.model;

   
                                                   
                                            
                                        
   
public class ModelSquid extends ModelBase {

    public Cube squidBody;
    public Cube[] squidTentacles = new Cube[8];

    public ModelSquid() {
        squidBody = new Cube(0, 0);
        squidBody.addBox(-6.0F, -8.0F, -6.0F, 12, 16, 12, 0.0F);
        squidBody.setRotationPoint(0.0F, 6.0F, 0.0F);
        for (int i = 0; i < squidTentacles.length; i++) {
            squidTentacles[i] = new Cube(48, 0);
            double d = i * Math.PI * 2.0D / squidTentacles.length;
            squidTentacles[i].setRotationPoint(
                            (float) Math.cos(d) * 5.0F,
                            16.0F,
                            (float) Math.sin(d) * 5.0F);
            squidTentacles[i].addBox(-1.0F, 0.0F, -1.0F, 2, 18, 2, 0.0F);
            squidTentacles[i].rotateAngleX = 0.6F;
        }
    }

    @Override
    public void render(float f1, float f2, float f3, float f4, float f5, float f6) {
        setupAnimation(f1, f2, f3, f4, f5, f6);
        squidBody.render(f6);
        for (Cube t : squidTentacles) t.render(f6);
    }

    @Override
    public void setupAnimation(float f1, float f2, float f3, float f4, float f5, float f6) {
        for (int i = 0; i < squidTentacles.length; i++) {
            squidTentacles[i].rotateAngleY = (float) (i * Math.PI * 2.0D / squidTentacles.length)
                            + f3 * 0.12F * (i % 2 == 0 ? 1 : -1);
            squidTentacles[i].rotateAngleX = 0.6F + f2 * 0.1F * (i % 3 == 0 ? 1 : -1);
        }
    }
}
