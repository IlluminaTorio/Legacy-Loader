package net.minecraft.src;

import net.minecraft.client.model.ModelPart;

                                                                            
                                                                          
public class ModelMinecart extends ModelBase {
    public ModelPart[] sideModels = new ModelPart[7];
    public ModelMinecart() {
        sideModels[0] = new ModelPart(0,10);
        sideModels[1] = new ModelPart(0,0);
        sideModels[2] = new ModelPart(0,0);
        sideModels[3] = new ModelPart(0,0);
        sideModels[4] = new ModelPart(0,0);
        sideModels[5] = new ModelPart(44,10);
        sideModels[0].addBox(-10F,-8F,-1F,20,16,2,0F);
        point(sideModels[0],0F,4F,0F);
        sideModels[5].addBox(-9F,-7F,-1F,18,14,1,0F);
        point(sideModels[5],0F,4F,0F);
        for(int i=1;i<=4;i++)sideModels[i].addBox(-8F,-9F,-1F,16,8,2,0F);
        point(sideModels[1],-9F,4F,0F);point(sideModels[2],9F,4F,0F);
        point(sideModels[3],0F,4F,-7F);point(sideModels[4],0F,4F,7F);
        sideModels[0].rotateAngleX=1.5707964F;
        sideModels[1].rotateAngleY=4.712389F;
        sideModels[2].rotateAngleY=1.5707964F;
        sideModels[3].rotateAngleY=(float)Math.PI;
        sideModels[5].rotateAngleX=-1.5707964F;
    }
    private static void point(ModelPart part,float x,float y,float z){part.rotationPointX=x;part.rotationPointY=y;part.rotationPointZ=z;}
    @Override public void render(float f,float f1,float f2,float f3,float f4,float f5){
        sideModels[5].rotationPointY=4F-f2;
        for(int i=0;i<6;i++)sideModels[i].render(f5);
    }
    @Override public void setRotationAngles(float f,float f1,float f2,float f3,float f4,float f5){}
}
