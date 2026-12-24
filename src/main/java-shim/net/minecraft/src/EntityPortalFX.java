package net.minecraft.src;
import net.minecraft.core.world.World;
                                                                           
                                                                                 
public class EntityPortalFX extends EntityFX {
    private final float initialScale;
    private final double originX,originY,originZ;
    public EntityPortalFX(World world,double x,double y,double z,double vx,double vy,double vz){
        super(world,x,y,z,vx,vy,vz);xd=vx;yd=vy;zd=vz;originX=x;originY=y;originZ=z;
        float shade=bs.nextFloat()*.6f+.4f;initialScale=g=bs.nextFloat()*.2f+.5f;
        i=shade*.9f;j=shade*.3f;k=shade;f=40+(int)(Math.random()*10);bq=true;b=(int)(Math.random()*8);
    }
    @Override public void renderParticle(Tessellator t,float pt,float qx,float qy,float qz,float px,float pz){float phase=1-(e+pt)/f;g=initialScale*(1-phase*phase);super.renderParticle(t,pt,qx,qy,qz,px,pz);}
    @Override public float particleBrightness(float pt){float b=super.particleBrightness(pt),p=(float)e/f;p*=p;p*=p;return b*(1-p)+p;}
    @Override public void onUpdate(){xo=x;yo=y;zo=z;float p=(float)e/f,curve=1-(-p+2*p*p);setPos(originX+xd*curve,originY+yd*curve+(1-p),originZ+zd*curve);if(e++>=f)remove();}
}
