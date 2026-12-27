package com.legacybridge;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import net.minecraft.core.block.Block;
import net.minecraft.core.item.Item;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.util.phys.BoundingVolume;
import net.minecraft.core.util.phys.HitResult;
import net.minecraft.core.world.World;
import net.minecraft.core.world.WorldSource;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.core.world.pos.TilePosc;
import org.joml.Vector3d;
import org.joml.Vector3dc;
import org.joml.primitives.AABBd;
import org.joml.primitives.AABBdc;







public final class LegacyIc2CableCompat {
    private static final String ARCHIVE="c6653359f6e6dbbb3d5a49945f25d27abed30c08a58b03b1fae5dca6198e682d";
    private static final int[][] DIRS={{1,0,0},{-1,0,0},{0,1,0},{0,-1,0},{0,0,1},{0,0,-1}};
    private record Exact(Block<?> block,Item item,Class<?> cable,Class<?> sink,Class<?> source,Class<?> conductor,Method connects,int[] widths){}
    private static final IdentityHashMap<Object,Exact> EXACT=new IdentityHashMap<>();

    private static final Shape[][] SHAPES=new Shape[17][64];
    private LegacyIc2CableCompat(){}

    private static synchronized Exact resolve(Object shim){
        if(shim==null||!shim.getClass().getName().equals("ic2.BlockCable"))return null;
        if(EXACT.containsKey(shim))return EXACT.get(shim);
        var pending=LegacyContentRegistry.blockOf(shim);
        if(pending==null||!pending.registered||!"ic2".equals(pending.modId)||!(pending.btaBlock instanceof Block<?> block))return null;
        for(var c:LegacyModManager.loaded()){
            if(!c.active()||!"ic2".equals(c.id)||c.classLoader!=shim.getClass().getClassLoader()||!c.entryClasses.contains("mod_IC2"))continue;
            try{
                if(c.jar==null||c.jar.length()!=371783L||!ARCHIVE.equals(LegacyArchiveCache.fingerprint(c.jar.toPath()))){EXACT.put(shim,null);return null;}
                ClassLoader l=c.classLoader;Class<?> mod=Class.forName("mod_IC2",false,l);
                if(mod.getField("blockCable").get(null)!=shim)return null;
                Object original=mod.getField("itemCable").get(null);var row=LegacyContentRegistry.itemOf(original);
                if(original==null||original.getClass()!=Class.forName("ic2.ItemCable",false,l)||row==null||!row.registered||!"ic2".equals(row.modId)||!(row.btaItem instanceof Item item)||Item.getItem(item.id)!=item)return null;
                Class<?> cable=Class.forName("ic2.TileEntityCable",false,l),sink=Class.forName("ic2.IEnergySink",false,l),source=Class.forName("ic2.IEnergySource",false,l),conductor=Class.forName("ic2.IEnergyConductor",false,l);
                Method connect=cable.getMethod("canInteractWithCable",cable),thickness=shim.getClass().getMethod("getCableThickness",int.class);
                int[] widths=new int[16];for(int i=0;i<16;i++){
                    float f=((Number)thickness.invoke(shim,i)).floatValue();int pixels=Math.round(f*16);
                    if(pixels<1||pixels>15||f!=pixels/16f)return null;widths[i]=pixels;
                }
                Exact e=new Exact(block,item,cable,sink,source,conductor,connect,widths);EXACT.put(shim,e);
                Logger.info("[ic2] exact 1.00 cable centre/arm outline, ray, collision and ItemCable pick metadata enabled");return e;
            }catch(ReflectiveOperationException|java.io.IOException|LinkageError bad){Logger.warn("[ic2] original cable geometry unavailable: "+bad);return null;}
        }
        return null;
    }



    private static boolean connects(Exact e,Object own,Object other){
        if(other==null)return false;
        try{
            if(e.cable.isInstance(other))return Boolean.TRUE.equals(e.connects.invoke(own,other));
            return e.sink.isInstance(other)||e.source.isInstance(other)||e.conductor.isInstance(other);
        }catch(ReflectiveOperationException|LinkageError ignored){return false;}
    }
    public static Shape shape(Object shim,WorldSource world,TilePosc pos){
        if(shim==null||!shim.getClass().getName().equals("ic2.BlockCable")||world==null||pos==null)return null;
        Exact e=resolve(shim);if(e==null||world.getBlockType(pos)!=e.block)return null;
        int meta=world.getBlockData(pos);if(meta<0||meta>=e.widths.length)return null;
        Object own=world.getTileEntity(pos);int mask=0;
        if(e.cable.isInstance(own))for(int i=0;i<6;i++){
            int[] d=DIRS[i];TilePos n=new TilePos(pos.x()+d[0],pos.y()+d[1],pos.z()+d[2]);
            if(world instanceof World w&&!w.isBlockLoaded(n))continue;
            if(connects(e,own,world.getTileEntity(n)))mask|=1<<i;
        }
        return shape(e.widths[meta],mask);
    }
    private static synchronized Shape shape(int width,int mask){
        Shape s=SHAPES[width][mask];if(s==null)SHAPES[width][mask]=s=new Shape(width,mask);return s;
    }



    public static ItemStack[] pick(Object shim,int meta){
        if(meta<0||meta>10)return null;Exact e=resolve(shim);
        return e==null?null:new ItemStack[]{new ItemStack(e.item,1,meta)};
    }



    public static boolean invalidCatalogStack(ItemStack stack){
        if(stack==null||stack.getItem()==null||stack.getMetadata()>=0&&stack.getMetadata()<=10
                ||!stack.getItem().getClass().getName().equals("ic2.ItemCable"))return false;
        for(var p:LegacyContentRegistry.blocks()){
            if(!"ic2".equals(p.modId)||p.shimBlock==null||!p.shimBlock.getClass().getName().equals("ic2.BlockCable"))continue;
            Exact e=resolve(p.shimBlock);
            if(e!=null&&stack.getItem()==e.item)return true;
        }
        return false;
    }

    public static final class Shape {
        final int width,mask;private final AABBdc[] boxes;private final AABBd union;private BoundingVolume volume;
        Shape(int pixels,int arms){
            width=pixels;mask=arms;double min=(16-pixels)/32.0,max=1-min;
            List<AABBdc> b=new ArrayList<>(7);b.add(new AABBd(min,min,min,max,max,max));
            if((mask&1)!=0)b.add(new AABBd(max,min,min,1,max,max));
            if((mask&2)!=0)b.add(new AABBd(0,min,min,min,max,max));
            if((mask&4)!=0)b.add(new AABBd(min,max,min,max,1,max));
            if((mask&8)!=0)b.add(new AABBd(min,0,min,max,min,max));
            if((mask&16)!=0)b.add(new AABBd(min,min,max,max,max,1));
            if((mask&32)!=0)b.add(new AABBd(min,min,0,max,max,min));
            boxes=b.toArray(new AABBdc[0]);union=new AABBd((mask&2)!=0?0:min,(mask&8)!=0?0:min,(mask&32)!=0?0:min,(mask&1)!=0?1:max,(mask&4)!=0?1:max,(mask&16)!=0?1:max);
        }
        public int widthPixels(){return width;}public int connectionMask(){return mask;}

        public AABBdc[] boxes(){AABBdc[] copy=new AABBdc[boxes.length];for(int i=0;i<boxes.length;i++)copy[i]=new AABBd(boxes[i]);return copy;}
        public AABBd envelope(){return new AABBd(union);}
        public AABBd worldEnvelope(TilePosc p){return translate(union,p);}
        private static AABBd translate(AABBdc b,TilePosc p){return new AABBd(b.minX()+p.x(),b.minY()+p.y(),b.minZ()+p.z(),b.maxX()+p.x(),b.maxY()+p.y(),b.maxZ()+p.z());}
        public void collisions(TilePosc p,AABBdc query,List<AABBdc> out){
            for(var b:boxes)net.minecraft.src.Block.lb$appendCollision(translate(b,p),query,out);
        }





        public synchronized BoundingVolume outline(){
            if(volume==null){
                volume=BoundingVolume.bakeFromBlockSpaceAabbs(boxes);
                if((width&1)!=0){
                    float min=(16-width)/32f,max=1-min;float lo=(float)Math.floor(min*16)/16,hi=(float)Math.ceil(max*16)/16;
                    Float[] lines=volume.getBakedLineCoords();
                    for(int i=0;i<lines.length;i++){float v=lines[i];if(v==lo)lines[i]=min;else if(v==hi)lines[i]=max;}
                }
            }
            return volume;
        }
        private record Interval(double in,double out,Side entry,Side exit){}
        private static final Side[] MIN={Side.WEST,Side.BOTTOM,Side.NORTH},MAX={Side.EAST,Side.TOP,Side.SOUTH};
        private static Interval intersect(AABBdc b,double[] start,double[] delta){
            double[] lo={b.minX(),b.minY(),b.minZ()},hi={b.maxX(),b.maxY(),b.maxZ()};double in=Double.NEGATIVE_INFINITY,out=Double.POSITIVE_INFINITY;Side entry=null,exit=null;
            for(int i=0;i<3;i++){
                if(delta[i]==0){if(start[i]<lo[i]||start[i]>hi[i])return null;continue;}
                double a=(lo[i]-start[i])/delta[i],z=(hi[i]-start[i])/delta[i];Side aSide=MIN[i],zSide=MAX[i];
                if(a>z){double q=a;a=z;z=q;Side r=aSide;aSide=zSide;zSide=r;}
                if(a>in){in=a;entry=aSide;}if(z<out){out=z;exit=zSide;}
                if(in>out)return null;
            }
            return out<0||in>1?null:new Interval(in,out,entry,exit);
        }


        public HitResult ray(TilePosc p,Vector3dc start,Vector3dc end){
            double[] origin={start.x()-p.x(),start.y()-p.y(),start.z()-p.z()},delta={end.x()-start.x(),end.y()-start.y(),end.z()-start.z()};
            if(!Double.isFinite(origin[0])||!Double.isFinite(origin[1])||!Double.isFinite(origin[2])||!Double.isFinite(delta[0])||!Double.isFinite(delta[1])||!Double.isFinite(delta[2])||(delta[0]==0&&delta[1]==0&&delta[2]==0))return null;
            List<Interval> list=new ArrayList<>(boxes.length);for(var b:boxes){Interval i=intersect(b,origin,delta);if(i!=null)list.add(i);}
            if(list.isEmpty())return null;list.sort(java.util.Comparator.comparingDouble(Interval::in));Interval first=list.get(0);
            for(int i=1;i<list.size();i++){Interval next=list.get(i);if(next.in>first.out+1e-12)break;if(next.out>first.out)first=new Interval(first.in,next.out,first.entry,next.exit);}
            double t=first.in>=0?first.in:first.out;Side side=first.in>=0?first.entry:first.exit;if(t<0||t>1||side==null)return null;
            return new HitResult.Tile(new TilePos(p.x(),p.y(),p.z()),side,new Vector3d(start.x()+delta[0]*t,start.y()+delta[1]*t,start.z()+delta[2]*t));
        }
    }
}
