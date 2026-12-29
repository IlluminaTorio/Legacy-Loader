package com.legacybridge.client;

import com.legacybridge.BridgeRuntime;
import com.legacybridge.LegacyShapeRegistry;
import com.legacybridge.Logger;
import java.awt.image.BufferedImage;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;
import net.minecraft.src.Block;
import net.minecraft.src.ItemStack;
import net.minecraft.src.RenderBlocks;

public final class FutureModelIcons {
    private static final int SIZE=32;
    private FutureModelIcons(){}

    public static Map<Integer,BufferedImage> bake(String namespace,Block block,Map<String,BufferedImage> sheets){
        var owner=BridgeRuntime.ownerOfClass(block.getClass().getName());
        if(owner==null||owner.future==null||!namespace.equals(owner.id))return Map.of();
        var result=new TreeMap<Integer,BufferedImage>();
        double minX=block.minX,minY=block.minY,minZ=block.minZ,maxX=block.maxX,maxY=block.maxY,maxZ=block.maxZ;
        BridgeRuntime.pushOwner(owner);
        try{
            int modelId=block.getRenderType();
            Object mod=LegacyShapeRegistry.customModelMod(modelId);
            if(mod==null||!LegacyShapeRegistry.customModelItem3D(modelId)||BridgeRuntime.ownerOfClass(mod.getClass().getName())!=owner)return Map.of();
            Method renderer=null;
            for(Method method:mod.getClass().getMethods()){
                if(method.getName().equalsIgnoreCase("renderInvBlock")&&method.getReturnType()==Void.TYPE&&method.getDeclaringClass().getClassLoader()==owner.classLoader&&Arrays.equals(method.getParameterTypes(),new Class[]{RenderBlocks.class,Block.class,Integer.TYPE,Integer.TYPE})){
                    renderer=method;break;
                }
            }
            if(renderer==null)return Map.of();
            Method callback=renderer;
            var metadata=new TreeSet<Integer>();
            try{
                var items=new ArrayList<>();
                block.getClass().getMethod("addCreativeItems",ArrayList.class).invoke(block,items);
                for(Object item:items)if(item instanceof ItemStack stack&&stack.itemID==block.legacyId&&stack.getItemDamage()>=0&&stack.getItemDamage()<16)metadata.add(stack.getItemDamage());
            }catch(ReflectiveOperationException ignored){}
            if(metadata.isEmpty())metadata.add(0);
            for(int meta:metadata){
                try{
                    var faces=LegacyBuildCraftEngineArt.captureOwned(namespace,()->callback.invoke(mod,new RenderBlocks(),block,meta,modelId));
                    BufferedImage image=project(faces,sheets);
                    if(image!=null)result.put(meta,image);
                }catch(Exception|LinkageError failure){
                    if(result.isEmpty())Logger.warn("[future model] "+namespace+" "+block.legacyId+"/"+meta+" "+failure);
                }finally{block.lb$restoreSharedBounds(minX,minY,minZ,maxX,maxY,maxZ);}
            }
        }catch(RuntimeException|LinkageError failure){
            Logger.warn("[future model] skipped "+namespace+" "+block.legacyId+" "+failure);
        }finally{
            block.lb$restoreSharedBounds(minX,minY,minZ,maxX,maxY,maxZ);
            BridgeRuntime.popOwner();
        }
        return result;
    }

    private static BufferedImage project(List<LegacyBuildCraftEngineArt.Face> faces,Map<String,BufferedImage> sheets){
        if(faces.isEmpty()||faces.size()>2048)return null;
        double minX=Double.POSITIVE_INFINITY,minY=minX,maxX=-minX,maxY=-minY;
        for(var face:faces){
            if(!sheets.containsKey(face.sheet()))return null;
            for(var vertex:face.vertices()){
                Point p=new Point(vertex);
                minX=Math.min(minX,p.x);maxX=Math.max(maxX,p.x);
                minY=Math.min(minY,p.y);maxY=Math.max(maxY,p.y);
            }
        }
        double scale=30.0/Math.max(maxX-minX,maxY-minY);
        if(!Double.isFinite(scale)||scale<=0)return null;
        BufferedImage image=new BufferedImage(SIZE,SIZE,BufferedImage.TYPE_INT_ARGB);
        double[] depth=new double[SIZE*SIZE];Arrays.fill(depth,Double.NEGATIVE_INFINITY);
        int drawn=0;
        for(var face:faces){
            BufferedImage tex=sheets.get(face.sheet());
            Point[] p=new Point[4];
            for(int i=0;i<4;i++)p[i]=new Point(face.vertices().get(i)).fit((minX+maxX)*0.5,(minY+maxY)*0.5,scale);
            double shade=Math.min(1.0,0.7+0.3*Math.abs(face.ny())+0.14*Math.abs(face.nz()));
            drawn+=triangle(p[0],p[1],p[2],shade,tex,image,depth);
            drawn+=triangle(p[0],p[2],p[3],shade,tex,image,depth);
        }
        return drawn>0?image:null;
    }

    private static int triangle(Point a,Point b,Point c,double shade,BufferedImage tex,BufferedImage image,double[] depth){
        double area=(b.y-c.y)*(a.x-c.x)+(c.x-b.x)*(a.y-c.y);
        if(Math.abs(area)<1.0E-8)return 0;
        int drawn=0;
        int minX=Math.max(0,(int)Math.min(a.x,Math.min(b.x,c.x))),maxX=Math.min(SIZE-1,(int)Math.max(a.x,Math.max(b.x,c.x)));
        int minY=Math.max(0,(int)Math.min(a.y,Math.min(b.y,c.y))),maxY=Math.min(SIZE-1,(int)Math.max(a.y,Math.max(b.y,c.y)));
        for(int y=minY;y<=maxY;y++)for(int x=minX;x<=maxX;x++){
            double dx=x+0.5-c.x,dy=y+0.5-c.y;
            double wa=((b.y-c.y)*dx+(c.x-b.x)*dy)/area;
            double wb=((c.y-a.y)*dx+(a.x-c.x)*dy)/area;
            double wc=1.0-wa-wb;
            if(wa<-1.0E-6||wb<-1.0E-6||wc<-1.0E-6)continue;
            double z=wa*a.depth+wb*b.depth+wc*c.depth;
            int index=y*SIZE+x;
            if(z<depth[index]-1.0E-7)continue;
            int u=sample(a.u*wa+b.u*wb+c.u*wc,tex.getWidth()),v=sample(a.v*wa+b.v*wb+c.v*wc,tex.getHeight());
            int argb=tex.getRGB(u,v);
            if(argb>>>24<8)continue;
            int red=(int)((argb>>16&255)*shade),green=(int)((argb>>8&255)*shade),blue=(int)((argb&255)*shade);
            image.setRGB(x,y,argb&0xff000000|red<<16|green<<8|blue);
            depth[index]=z;++drawn;
        }
        return drawn;
    }

    private static int sample(double uv,int size){return Math.max(0,Math.min(size-1,(int)(uv*size)));}

    private record Point(double x,double y,double depth,double u,double v){
        Point(LegacyBuildCraftEngineArt.V v){
            this(0.8660254*v.x()-0.5*v.z(),-0.8660254*v.y()+0.25*v.x()+0.4330127*v.z(),0.4330127*v.x()+0.5*v.y()+0.75*v.z(),v.u(),v.v());
        }
        Point fit(double centerX,double centerY,double scale){return new Point((x-centerX)*scale+16.0,(y-centerY)*scale+16.0,depth,u,v);}
    }
}
