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

                                                                  
    public void translateTo(float scale) {
        postRender(scale);
    }

                                                                        
                                                              
    public void compile(float scale) {
    }
}
