package net.minecraft.client.render.model;

   
                                                                   
                       
   
public class ModelBoat extends ModelBase {

    public Cube[] boatSides = new Cube[5];

    public ModelBoat() {
        boatSides[0] = new Cube(0, 0);          
        boatSides[0].addBox(-14.0F, 4.0F, -4.0F, 28, 3, 8, 0.0F);
        boatSides[0].setRotationPoint(0.0F, 3.0F, 0.0F);

        boatSides[1] = new Cube(0, 11);        
        boatSides[1].addBox(-14.0F, 4.0F, -3.0F, 28, 6, 3, 0.0F);
        boatSides[1].setRotationPoint(0.0F, 3.0F, -5.0F);

        boatSides[2] = new Cube(0, 11);         
        boatSides[2].mirror = true;
        boatSides[2].addBox(-14.0F, 4.0F, -3.0F, 28, 6, 3, 0.0F);
        boatSides[2].setRotationPoint(0.0F, 3.0F, 5.0F);

        boatSides[3] = new Cube(0, 20);        
        boatSides[3].addBox(-3.0F, 4.0F, -3.0F, 3, 6, 8, 0.0F);
        boatSides[3].setRotationPoint(-15.0F, 3.0F, 0.0F);

        boatSides[4] = new Cube(0, 20);         
        boatSides[4].addBox(-3.0F, 4.0F, -3.0F, 3, 6, 8, 0.0F);
        boatSides[4].setRotationPoint(15.0F, 3.0F, 0.0F);
    }

    @Override
    public void render(float f1, float f2, float f3, float f4, float f5, float f6) {
        for (Cube c : boatSides) c.render(f6);
    }
}
