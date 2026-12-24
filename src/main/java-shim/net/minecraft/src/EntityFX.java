package net.minecraft.src;

import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.src.hook.EntityHook;

                                                                       
                                                                            
                                                                                 
public class EntityFX extends EntityHook {
    protected int b;                    
    protected float c,d;             
    protected int e,f;                 
    protected float g,h,i,j,k;                                    
    public static double l,m,n;                                            
    protected final java.util.Random bs = new java.util.Random();
    protected boolean bq;                   
    public final World particleWorld;
    public boolean particleDead;

    public EntityFX(World world,double x,double y,double z,double vx,double vy,double vz) {
        super(world);particleWorld=world;
        setSize(.2f,.2f);setPos(x,y,z);xo=x;yo=y;zo=z;
        i=j=k=1;
        xd=vx+(Math.random()*2-1)*.4;yd=vy+(Math.random()*2-1)*.4;zd=vz+(Math.random()*2-1)*.4;
        float speed=(float)(Math.random()+Math.random()+1)*.15f;
        double length=Math.sqrt(xd*xd+yd*yd+zd*zd);
        if(length>0){xd=xd/length*speed*.4;yd=yd/length*speed*.4+.1;zd=zd/length*speed*.4;}
        c=bs.nextFloat()*3;d=bs.nextFloat()*3;g=(bs.nextFloat()*.5f+.5f)*2;
        f=(int)(4/(bs.nextFloat()*.9f+.1f));
    }
    public int getFXLayer(){return 0;}
    public int particleAge(){return e;}
    public int particleLifetime(){return f;}
    public EntityFX multiplyVelocity(float factor){xd*=factor;yd=(yd-.1)*factor+.1;zd*=factor;return this;}
    public EntityFX multipleParticleScaleBy(float factor){setSize(.2f*factor,.2f*factor);g*=factor;return this;}
    @Override public void remove(){particleDead=true;super.remove();}
    @Override public void onUpdate(){xo=x;yo=y;zo=z;if(e++>=f)remove();yd-=.04*h;moveParticle(xd,yd,zd);xd*=.98;yd*=.98;zd*=.98;if(onGround){xd*=.7;zd*=.7;}}
    protected void moveParticle(double dx,double dy,double dz){if(bq)setPos(x+dx,y+dy,z+dz);else move(dx,dy,dz);}
                                                                           
                                                                                 
    public float particleBrightness(float pt){if(particleWorld==null)return 1;return particleWorld.getLightBrightness(new TilePos((int)Math.floor(x),(int)Math.floor(y),(int)Math.floor(z)));}
    public void renderParticle(Tessellator tess,float pt,float qx,float qy,float qz,float px,float pz){
        float u0=(b%16)/16f,u1=u0+.0624375f,v0=(b/16)/16f,v1=v0+.0624375f,s=.1f*g;
        double cx=xo+(x-xo)*pt-l,cy=yo+(y-yo)*pt-m,cz=zo+(z-zo)*pt-n;
                                                                             
                                                                                 
        tess.setColorOpaque_F(i,j,k);
        tess.addVertexWithUV(cx-qx*s-px*s,cy-qy*s,cz-qz*s-pz*s,u1,v1);
        tess.addVertexWithUV(cx-qx*s+px*s,cy+qy*s,cz-qz*s+pz*s,u1,v0);
        tess.addVertexWithUV(cx+qx*s+px*s,cy+qy*s,cz+qz*s+pz*s,u0,v0);
        tess.addVertexWithUV(cx+qx*s-px*s,cy-qy*s,cz+qz*s-pz*s,u0,v1);
    }
}
