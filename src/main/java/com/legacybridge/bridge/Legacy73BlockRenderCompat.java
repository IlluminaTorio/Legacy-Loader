package com.legacybridge.bridge;
import net.minecraft.client.render.block.model.BlockModelStandard;
import net.minecraft.client.render.block.model.RenderBlocks;
import net.minecraft.client.render.tessellator.TessellatorGeneral;
import net.minecraft.core.world.WorldSource;
import org.joml.primitives.AABBd;
public final class Legacy73BlockRenderCompat {
    private Legacy73BlockRenderCompat(){}
    public static boolean renderStandardBlock(BlockModelStandard<?> model,TessellatorGeneral t,AABBd bounds,int x,int y,int z,float red,float green,float blue,WorldSource world,RenderBlocks renderer){
        return renderer.renderStandardBlock(t,world,model,bounds,x,y,z,red,green,blue);
    }
    public static boolean renderStandardBlock(BlockModelStandard<?> model,TessellatorGeneral t,AABBd bounds,int x,int y,int z,WorldSource world,RenderBlocks renderer){
        return renderer.renderStandardBlock(t,world,model,bounds,x,y,z);
    }
    public static int setBlocklightValue(int packed,int block){return (packed&0xffff0000)|(block<<4);}
    public static int setSkylightValue(int packed,int sky){return (packed&0xffff)|(sky<<20);}
    public static void renderTorchAtAngle(net.minecraft.client.render.block.model.generic.BlockModelGenericTorch<?> model,
            TessellatorGeneral t,double x,double y,double z,double dx,double dz){
        var tex=model.getParticleTexture(net.minecraft.core.util.helper.Side.BOTTOM,0);
        if(Legacy73Compat.sharedRenderBlocks() instanceof RenderBlocks r&&r.overrideBlockTexture!=null)
            tex=r.overrideBlockTexture;
        double u0=tex.getIconUMin(),u1=tex.getIconUMax(),v0=tex.getIconVMin(),v1=tex.getIconVMax();
        double ut0=tex.getSubIconU(.4375),ut1=tex.getSubIconU(.5625);
        double vt0=tex.getSubIconV(.375),vt1=tex.getSubIconV(.5),vb0=tex.getSubIconV(.875);
        double cx=x+.5,cz=z+.5,r=.0625,h=.625;
        double bx=cx+dx,bz=cz+dz,tx=cx+dx*(1-h),tz=cz+dz*(1-h);


        t.addVertexWithUV(bx-r,y,bz+r,ut0,v1);
        t.addVertexWithUV(bx-r,y,bz-r,ut0,vb0);
        t.addVertexWithUV(bx+r,y,bz-r,ut1,vb0);
        t.addVertexWithUV(bx+r,y,bz+r,ut1,v1);
        t.addVertexWithUV(tx-r,y+h,tz-r,ut0,vt0);
        t.addVertexWithUV(tx-r,y+h,tz+r,ut0,vt1);
        t.addVertexWithUV(tx+r,y+h,tz+r,ut1,vt1);
        t.addVertexWithUV(tx+r,y+h,tz-r,ut1,vt0);
        t.addVertexWithUV(cx-r,y+1,z,u0,v0);
        t.addVertexWithUV(bx-r,y,z+dz,u0,v1);
        t.addVertexWithUV(bx-r,y,z+1+dz,u1,v1);
        t.addVertexWithUV(cx-r,y+1,z+1,u1,v0);
        t.addVertexWithUV(cx+r,y+1,z+1,u0,v0);
        t.addVertexWithUV(bx+r,y,z+1+dz,u0,v1);
        t.addVertexWithUV(bx+r,y,z+dz,u1,v1);
        t.addVertexWithUV(cx+r,y+1,z,u1,v0);
        t.addVertexWithUV(x,y+1,cz+r,u0,v0);
        t.addVertexWithUV(x+dx,y,bz+r,u0,v1);
        t.addVertexWithUV(x+1+dx,y,bz+r,u1,v1);
        t.addVertexWithUV(x+1,y+1,cz+r,u1,v0);
        t.addVertexWithUV(x+1,y+1,cz-r,u0,v0);
        t.addVertexWithUV(x+1+dx,y,bz-r,u0,v1);
        t.addVertexWithUV(x+dx,y,bz-r,u1,v1);
        t.addVertexWithUV(x,y+1,cz-r,u1,v0);
    }
}
