package com.legacybridge.client;

import java.util.*;
import com.legacybridge.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.ParticleEngine;
import net.minecraft.client.render.particle.Particle;
import net.minecraft.client.render.tessellator.TessellatorParticle;
import net.minecraft.client.render.texture.stitcher.TextureRegistry;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.core.util.helper.Side;
import net.minecraft.src.EntityFX;
import net.minecraft.src.Tessellator;




public final class LegacyModParticle extends Particle {
    private static final Set<String> warned=Collections.synchronizedSet(new HashSet<>());
    private final EntityFX source;
    private final String owner;
    private final Capture capture=new Capture();
    private static ParticleEngine engine(){var mc=Minecraft.getMinecraft();return mc==null?null:mc.particleEngine;}
    public static String statistics(){var e=engine();return e==null?"0":Integer.toString(e.countParticles());}
    public static void unsupported(Entity entity){String type=entity.getClass().getName();if(warned.add(type))Logger.warn("[particle] legacy emitter uses unsupported flattened particle base: "+type);}
    public static void enqueue(EntityFX source){
        var mc=Minecraft.getMinecraft();if(mc==null||mc.particleEngine==null||mc.currentWorld==null||source.particleWorld!=mc.currentWorld||source.particleDead)return;
        try{mc.particleEngine.add(new LegacyModParticle(source));}catch(Throwable t){warn(source,"enqueue",t);}
    }
    public static void destroy(int x,int y,int z){var mc=Minecraft.getMinecraft();if(mc==null||mc.currentWorld==null||mc.particleEngine==null)return;var pos=new TilePos(x,y,z);var b=mc.currentWorld.getBlockType(pos);if(b!=null&&b.id()>0)mc.particleEngine.destroy(pos,b.id(),mc.currentWorld.getBlockData(pos));}
    public static void crack(int x,int y,int z,int side){var e=engine();if(e!=null&&side>=0&&side<6)e.crack(new TilePos(x,y,z),Side.fromId(side));}
    private static void warn(EntityFX source,String stage,Throwable t){String k=source.getClass().getName()+":"+stage;if(warned.add(k))Logger.warn("[particle] "+k+": "+t);}
    private LegacyModParticle(EntityFX source){super(source.particleWorld,source.x,source.y,source.z,0,0,0);this.source=source;var c=BridgeRuntime.ownerOfClass(source.getClass().getName());owner=c==null?"":c.id;copy();}
    private void copy(){x=source.x;y=source.y;z=source.z;xo=source.xo;yo=source.yo;zo=source.zo;xd=source.xd;yd=source.yd;zd=source.zd;}
    @Override public void tick(){try{source.onUpdate();copy();cachedLightmapCoord=calcLightIndex(1);if(source.particleDead)remove();}catch(Throwable t){warn(source,"tick",t);remove();}}



    @Override public void render(TessellatorParticle tess,float pt){
        try{
            int layer=source.getFXLayer();if(layer<0||layer>2){warn(source,"layer",new IllegalArgumentException("unsupported layer "+layer));return;}
            capture.reset();EntityFX.l=EntityFX.m=EntityFX.n=0;


            LegacyParticleCapture.begin();
            int[] mark=com.legacybridge.gl.LegacyGL11.markDepth();
            com.legacybridge.gl.LegacyGL11.glPushAttrib(0x000fffff);
            try{source.renderParticle(capture,pt,1,1,0,0,0);}
            finally{
                try{
                    com.legacybridge.gl.LegacyGL11.glPopAttrib();
                    com.legacybridge.gl.LegacyGL11.restoreDepth(mark);
                }finally{LegacyParticleCapture.end();}
            }
            for(Quad q:capture.quads){
                double u0=q.uMin(),v0=q.vMin(),u1=q.uMax(),v1=q.vMax();
                String id;double relU,relV,relW,relH;
                String path=q.texture==null?null:(q.texture.startsWith("/")?q.texture:"/"+q.texture);
                int sheetLayer=path==null?layer:switch(path){case "/particles.png"->0;case "/terrain.png"->1;case "/gui/items.png"->2;default->-1;};
                if(sheetLayer<0){
                    id=LegacyParticleAssets.customSprite(owner,path);
                    if(id==null||u0<0||v0<0||u1>1||v1>1){warn(source,"custom texture",new IllegalArgumentException(path));continue;}
                    relU=u0;relV=v0;relW=u1-u0;relH=v1-v0;
                }else {
                    int ux=(int)Math.floor(u0*16+1e-5),vy=(int)Math.floor(v0*16+1e-5);
                    if(ux<0||ux>=16||vy<0||vy>=16||u1>(ux+1)/16.0+1e-6||v1>(vy+1)/16.0+1e-6){warn(source,"uv",new IllegalArgumentException("quad spans multiple original atlas tiles"));continue;}
                    id=LegacyParticleAssets.sprite(owner,sheetLayer,vy*16+ux);
                    relU=u0*16-ux;relV=v0*16-vy;relW=(u1-u0)*16;relH=(v1-v0)*16;
                }
                var icon=LegacyTextureLookup.find(id);if(icon==null)continue;
                double u=icon.getIconUMin()+relU*icon.getIconUSize(),v=icon.getIconVMin()+relV*icon.getIconVSize();
                double du=relW*icon.getIconUSize(),dv=relH*icon.getIconVSize();

                if(q.a.u<q.c.u){u+=du;du=-du;}if(q.a.v<q.c.v){v+=dv;dv=-dv;}
                tess.setLightmapCoord1i(q.light>=0?q.light:getLightIndex(pt)&255);tess.setColor4f(q.r,q.g,q.b,q.alpha);
                tess.addParticle(q.cx(),q.cy(),q.cz(),q.halfSize(),u,v,du,dv);
            }
        }catch(Throwable t){warn(source,"render",t);remove();}
    }
    private record Vertex(double x,double y,double z,double u,double v){}
    private record Quad(Vertex a,Vertex b0,Vertex c,Vertex d,float r,float g,float b,float alpha,String texture,int light){
        double cx(){return(a.x+b0.x+c.x+d.x)*.25;}double cy(){return(a.y+b0.y+c.y+d.y)*.25;}double cz(){return(a.z+b0.z+c.z+d.z)*.25;}
        double uMin(){return Math.min(Math.min(a.u,b0.u),Math.min(c.u,d.u));}double uMax(){return Math.max(Math.max(a.u,b0.u),Math.max(c.u,d.u));}
        double vMin(){return Math.min(Math.min(a.v,b0.v),Math.min(c.v,d.v));}double vMax(){return Math.max(Math.max(a.v,b0.v),Math.max(c.v,d.v));}
        float halfSize(){double dx=a.x-b0.x,dy=a.y-b0.y,dz=a.z-b0.z;return(float)(Math.sqrt(dx*dx+dy*dy+dz*dz)*.5);}
    }
    private static class Capture extends Tessellator {
        final ArrayList<Quad> quads=new ArrayList<>(4);final Vertex[] vertices=new Vertex[4];int count,light=-1;float r=1,g=1,b=1,a=1;double u,v;
        void reset(){quads.clear();count=0;light=-1;r=g=b=a=1;u=v=0;}
        @Override public void startDrawing(int mode){count=0;}
        @Override public void startDrawingQuads(){count=0;}
        @Override public void draw(){}


        @Override public void setBrightness(int packed){light=((packed>>>20)&15)*16+((packed>>>4)&15);}
        @Override public void setTextureUV(double u,double v){this.u=u;this.v=v;}
        @Override public void setColorOpaque_F(float r,float g,float b){setColorRGBA_F(r,g,b,1);}
        @Override public void setColorRGBA_F(float r,float g,float b,float a){this.r=r;this.g=g;this.b=b;this.a=a;}
        @Override public void setColorRGBA(int r,int g,int b,int a){setColorRGBA_F(r/255f,g/255f,b/255f,a/255f);}
        @Override public void setColorOpaque(int r,int g,int b){setColorRGBA(r,g,b,255);}
        @Override public void addVertex(double x,double y,double z){addVertexWithUV(x,y,z,u,v);}
        @Override public void addVertexWithUV(double x,double y,double z,double u,double v){if(quads.size()>=128)return;vertices[count++]=new Vertex(x,y,z,u,v);if(count==4){quads.add(new Quad(vertices[0],vertices[1],vertices[2],vertices[3],r,g,b,a,LegacyParticleCapture.path(),light));count=0;}}
    }
}
