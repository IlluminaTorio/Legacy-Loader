package com.legacybridge.client;

import net.minecraft.client.render.block.model.BlockModelStandard;
import net.minecraft.client.render.tessellator.TessellatorGeneral;
import net.minecraft.client.render.texture.stitcher.IconCoordinate;
import net.minecraft.core.world.WorldSource;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.core.util.helper.Side;



public final class LegacyFluidRenderer {
    private LegacyFluidRenderer(){}
    private static boolean oil(net.minecraft.src.Block b){String n=b.getClass().getName();return n.equals("buildcraft.energy.BlockOilStill")||n.equals("buildcraft.energy.BlockOilFlowing");}
    private static String family(net.minecraft.core.block.Block<?> b){
        if(b==null)return "";String n=b.namespaceId().toString();


        if(n.matches("buildcraftenergy:block/oil_\\d+"))return "buildcraftenergy:block/oil";
        return n.replaceFirst("(?i)(?:_?flowing|_?moving|_?still|_?stationary)(?:_\\d+)?$","");
    }
    private static boolean matches(net.minecraft.core.block.Block<?> a,net.minecraft.core.block.Block<?> b){
        return a==b || b!=null&&a.getMaterial()==b.getMaterial()&&family(a).equals(family(b));
    }
    private static boolean matches(WorldSource w,net.minecraft.core.block.Block<?> b,int x,int y,int z){return matches(b,w.getBlockType(new TilePos(x,y,z)));}
    private static double height(WorldSource w,net.minecraft.core.block.Block<?> b,int x,int y,int z){
        double sum=0;int weights=0;
        for(int i=0;i<4;i++){
            int px=x-(i&1),pz=z-((i>>1)&1);
            if(matches(w,b,px,y+1,pz))return 1;
            TilePos p=new TilePos(px,y,pz);
            if(matches(b,w.getBlockType(p))){int m=w.getBlockData(p);double air=((m>=8?0:m)+1)/9.0;int weight=(m==0||m>=8)?11:1;sum+=air*weight;weights+=weight;}
            else if(!w.getBlockType(p).getMaterial().isSolid()){sum+=1;weights++;}
        }
        return weights==0?0:1-sum/weights;
    }
    private static int decay(WorldSource w,net.minecraft.core.block.Block<?> b,int x,int y,int z){if(!matches(w,b,x,y,z))return -1;int m=w.getBlockData(new TilePos(x,y,z));return m>=8?0:m;}
    private static double angle(WorldSource w,net.minecraft.core.block.Block<?> b,int x,int y,int z){
        int here=decay(w,b,x,y,z);if(here<0)return Double.NaN;double vx=0,vz=0;
        for(int[] d:new int[][]{{-1,0},{1,0},{0,-1},{0,1}}){int nx=x+d[0],nz=z+d[1],other=decay(w,b,nx,y,nz),delta=0;
            if(other<0){if(!w.getBlockType(new TilePos(nx,y,nz)).getMaterial().isSolid()){int below=decay(w,b,nx,y-1,nz);if(below>=0)delta=below-(here-8);}}
            else delta=other-here;
            vx+=d[0]*delta;vz+=d[1]*delta;
        }
        return vx==0&&vz==0?Double.NaN:Math.atan2(vz,vx)-Math.PI/2;
    }
    private static boolean face(WorldSource w,net.minecraft.core.block.Block<?> b,int x,int y,int z,Side side){
        TilePos p=new TilePos(x,y,z);if(matches(b,w.getBlockType(p)))return false;
        return side==Side.TOP||!w.isBlockOpaqueCube(p);
    }
    private static void color(TessellatorGeneral t,net.minecraft.core.block.Block<?> b,WorldSource w,TilePos p,float scale,int rgb){
        t.setLightmapCoord1i(b.getLightIndex(w,p)&255);t.setColorOpaque3f(((rgb>>16)&255)/255f*scale,((rgb>>8)&255)/255f*scale,(rgb&255)/255f*scale);
    }
    private static void v(TessellatorGeneral t,IconCoordinate tex,double x,double y,double z,double u,double v){t.addVertexWithUV(x,y,z,tex.getSubIconU(u),tex.getSubIconV(v));}
    public static boolean render(net.minecraft.src.Block legacy,TessellatorGeneral t,WorldSource w,TilePos p,BlockModelStandard<?> model){
        net.minecraft.core.block.Block<?> b=w.getBlockType(p);if(b==null)return false;
        boolean oil=oil(legacy);IconCoordinate still=oil?LegacyTextureLookup.find("buildcraftenergy:block/legacy_oil_still"):model.getBlockTexture(w,p,Side.TOP);
        IconCoordinate flow=oil?LegacyTextureLookup.find("buildcraftenergy:block/legacy_oil_flow"):model.getBlockTexture(w,p,Side.NORTH);
        if(still==null||flow==null||still.getArea()<=0||flow.getArea()<=0)return false;


        double flowScale=oil?.5:1.0;
        int x=p.x(),y=p.y(),z=p.z();double[] h={height(w,b,x,y,z),height(w,b,x,y,z+1),height(w,b,x+1,y,z+1),height(w,b,x+1,y,z)};
        int rgb=legacy.colorMultiplier(new com.legacybridge.LegacyWorldSourceAccess(w),x,y,z);
        boolean rendered=false;
        if(face(w,b,x,y+1,z,Side.TOP)){
            color(t,b,w,p,1,rgb);t.setNormal(0,1,0);double a=angle(w,b,x,y,z);
            IconCoordinate tex=Double.isNaN(a)?still:flow;
            double[][] uv={{0,0},{0,1},{1,1},{1,0}};
            if(!Double.isNaN(a)){double c=Math.cos(a),s=Math.sin(a),radius=oil?.25:.35;
                double[][] q={{-1,-1},{-1,1},{1,1},{1,-1}};for(int i=0;i<4;i++){uv[i][0]=.5+radius*(q[i][0]*c-q[i][1]*s);uv[i][1]=.5+radius*(q[i][0]*s+q[i][1]*c);}}
            double[][] pt={{x,y+h[0]-.001,z},{x,y+h[1]-.001,z+1},{x+1,y+h[2]-.001,z+1},{x+1,y+h[3]-.001,z}};
            for(int i=0;i<4;i++)v(t,tex,pt[i][0],pt[i][1],pt[i][2],uv[i][0],uv[i][1]);rendered=true;
        }
        if(face(w,b,x,y-1,z,Side.BOTTOM)){
            color(t,b,w,new TilePos(x,y-1,z),.5f,rgb);t.setNormal(0,-1,0);
            v(t,still,x,y+.001,z,0,0);v(t,still,x+1,y+.001,z,1,0);v(t,still,x+1,y+.001,z+1,1,1);v(t,still,x,y+.001,z+1,0,1);rendered=true;
        }
        int[][] coords={{0,0,1,0,0,3,0,-1},{1,1,0,1,2,1,0,1},{0,1,0,0,1,0,-1,0},{1,0,1,1,3,2,1,0}};
        Side[] sides={Side.NORTH,Side.SOUTH,Side.WEST,Side.EAST};
        for(int i=0;i<4;i++){
            int[] d=coords[i];if(!face(w,b,x+d[6],y,z+d[7],sides[i]))continue;
            color(t,b,w,new TilePos(x+d[6],y,z+d[7]),i<2?.8f:.6f,rgb);t.setNormal(d[6],0,d[7]);
            double dx=-d[6]*.001,dz=-d[7]*.001;
            v(t,flow,x+d[0]+dx,y+h[d[4]]-.001,z+d[1]+dz,0,(1-h[d[4]])*flowScale);
            v(t,flow,x+d[2]+dx,y+h[d[5]]-.001,z+d[3]+dz,flowScale,(1-h[d[5]])*flowScale);
            v(t,flow,x+d[2]+dx,y+.001,z+d[3]+dz,flowScale,flowScale);
            v(t,flow,x+d[0]+dx,y+.001,z+d[1]+dz,0,flowScale);rendered=true;
        }
        return rendered;
    }
}
