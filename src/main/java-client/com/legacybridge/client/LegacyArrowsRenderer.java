package com.legacybridge.client;

import net.minecraft.core.entity.Entity;
import net.minecraft.src.Render;
import net.minecraft.src.Tessellator;
import com.legacybridge.gl.LegacyGL11;

                                                                          
                                                            
public final class LegacyArrowsRenderer extends Render {
    public LegacyArrowsRenderer(){shadowSize=0;}
    @Override public void doRender(Entity entity,double x,double y,double z,float yaw,float frame){
        LegacyGL11.glPushMatrix();
        try{
            LegacyGL11.glTranslatef((float)x,(float)y,(float)z);
            LegacyGL11.glRotatef(entity.yRotO+(entity.yRot-entity.yRotO)*frame-90,0,1,0);
            LegacyGL11.glRotatef(entity.xRotO+(entity.xRot-entity.xRotO)*frame,0,0,1);
            loadTexture("/item/arrows.png");
            float shake=0;try{shake=entity.getClass().getField("lb$arrow$b").getInt(entity)-frame;}catch(ReflectiveOperationException ignored){}
            if(shake>0)LegacyGL11.glRotatef(-(float)Math.sin(shake*3)*shake,0,0,1);
            LegacyGL11.glRotatef(45,1,0,0);LegacyGL11.glScalef(.05625f,.05625f,.05625f);LegacyGL11.glTranslatef(-4,0,0);
            Tessellator t=Tessellator.instance;
            for(int side=0;side<2;side++){
                t.startDrawingQuads();t.setNormal(side==0?1:-1,0,0);
                if(side==0){t.addVertexWithUV(-7,-2,-2,0,5/32d);t.addVertexWithUV(-7,-2,2,5/32d,5/32d);t.addVertexWithUV(-7,2,2,5/32d,10/32d);t.addVertexWithUV(-7,2,-2,0,10/32d);}
                else{t.addVertexWithUV(-7,2,-2,0,5/32d);t.addVertexWithUV(-7,2,2,5/32d,5/32d);t.addVertexWithUV(-7,-2,2,5/32d,10/32d);t.addVertexWithUV(-7,-2,-2,0,10/32d);}t.draw();
            }
            for(int i=0;i<4;i++){LegacyGL11.glRotatef(90,1,0,0);t.startDrawingQuads();t.setNormal(0,0,1);t.addVertexWithUV(-8,-2,0,0,0);t.addVertexWithUV(8,-2,0,.5,0);t.addVertexWithUV(8,2,0,.5,5/32d);t.addVertexWithUV(-8,2,0,0,5/32d);t.draw();}
        }finally{LegacyGL11.glPopMatrix();}
    }
}
