package net.minecraft.client.render.model;
public class ModelBoat extends ModelBase {
    public Cube[] boatSides = new Cube[5];
    public ModelBoat() {
        boatSides[0]=new Cube(0,8);
        boatSides[0].addBox(-12,-8,-3,24,16,4,0);
        boatSides[0].setRotationPoint(0,4,0);
        boatSides[0].setRotationAngle((float)(Math.PI/2),0,0);
        for(int i=1;i<5;i++){
            boatSides[i]=new Cube(0,0);
            boatSides[i].addBox(-10,-7,-1,20,6,2,0);
        }
        boatSides[1].setRotationPoint(-11,4,0);
        boatSides[1].setRotationAngle(0,(float)(Math.PI*1.5),0);
        boatSides[2].setRotationPoint(11,4,0);
        boatSides[2].setRotationAngle(0,(float)(Math.PI/2),0);
        boatSides[3].setRotationPoint(0,4,-9);
        boatSides[3].setRotationAngle(0,(float)Math.PI,0);
        boatSides[4].setRotationPoint(0,4,9);
    }
    @Override public void render(float f1,float f2,float f3,float f4,float f5,float f6){
        for(Cube side:boatSides)side.render(f6);
    }
}
