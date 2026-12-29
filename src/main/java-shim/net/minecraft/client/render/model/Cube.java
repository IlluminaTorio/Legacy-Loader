package net.minecraft.client.render.model;

import net.minecraft.client.model.ModelPart;
















public class Cube extends ModelPart {

    public Cube() {
        super();
    }

    public Cube(int textureOffsetX, int textureOffsetY) {
        super(textureOffsetX, textureOffsetY);
    }


    public Cube(int textureOffsetX, int textureOffsetY, int textureWidth, int textureHeight) {
        super(textureOffsetX, textureOffsetY);
        setTextureSize(textureWidth, textureHeight);
    }



    @Override protected boolean lb$replaceBoxes() { return false; }


    public void setRotationAngle(float x, float y, float z) {
        rotateAngleX = x;
        rotateAngleY = y;
        rotateAngleZ = z;
    }


    public void addBox(float x, float y, float z, int w, int h, int d, float extra, boolean mirrored) {
        boolean old = mirror;
        mirror = mirrored;
        try {
            addBox(x, y, z, w, h, d, extra);
        } finally {
            mirror = old;
        }
    }



    public void addBoxEarly(float x,float y,float z,int w,int h,int d){addBoxEarly(x,y,z,w,h,d,0,false);}
    public void addBoxEarly(float x,float y,float z,int w,int h,int d,float extra){addBoxEarly(x,y,z,w,h,d,extra,false);}
    public void addBoxEarly(float x,float y,float z,int w,int h,int d,float extra,boolean flipBottomUV){
        quads.clear();super.addBox(x,y,z,w,h,d,extra);
        if(flipBottomUV){var bottom=quads.get(3);var v=bottom.vertexPositions.clone();
            for(int i=0;i<4;i++)bottom.vertexPositions[i]=v[3-i].setTexturePosition(v[i].texturePositionX,v[i].texturePositionY);
            bottom.invertNormal=true;
        }
    }


    public void translateTo(float scale) {
        postRender(scale);
    }



    public void compile(float scale) {
    }
}
