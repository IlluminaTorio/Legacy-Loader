package net.minecraft.src;

import net.minecraft.core.world.pathfinder.Path;
import net.minecraft.core.world.pathfinder.Node;


public class PathEntity {
    private boolean lb$millenaireWorkPath;
    public void lb$markMillenaireWorkPath(){lb$millenaireWorkPath=true;}
    public boolean lb$isMillenaireWorkPath(){return lb$millenaireWorkPath;}

    private final PathPoint[] points;
    public final int pathLength;
    private int pathIndex;
    private final Path core;
    public PathEntity(PathPoint... points) {
        this.points=points.clone();
        pathLength=points.length;
        Node[] nodes=new Node[points.length];
        for(int i=0;i<points.length;i++){
            PathPoint p=points[i];nodes[i]=new Node(p.xCoord,p.yCoord,p.zCoord);
        }
        core=new Path(nodes);
    }
    public PathEntity(Path path) {
        core=path;
        if(path==null){points=new PathPoint[0];pathLength=0;return;}
        try{
            var f=Path.class.getDeclaredField("nodes");f.setAccessible(true);
            Node[] nodes=(Node[])f.get(path);
            points=new PathPoint[nodes.length];
            for(int i=0;i<nodes.length;i++)points[i]=new PathPoint(nodes[i].x,nodes[i].y,nodes[i].z);
            pathLength=points.length;
            var index=Path.class.getDeclaredField("index");index.setAccessible(true);pathIndex=index.getInt(path);
        }catch(ReflectiveOperationException e){throw new IllegalStateException("Cannot read BTA path",e);}
    }
    public Path corePath(){return core;}

    public PathPoint lb$pointRelative(int offset){
        int i=pathIndex+offset;
        return i>=0&&i<pathLength?points[i]:null;
    }
    public void incrementPathIndex(){++pathIndex;if(core!=null)core.next();}
    public boolean isFinished(){return core!=null?core.isDone():pathIndex>=pathLength;}
    public PathPoint func_22328_c(){return pathLength>0?points[pathLength-1]:null;}
    public Vec3D getPosition(net.minecraft.core.entity.Entity e){
        if(core==null||isFinished())return null;

        if(pathIndex>=pathLength)return null;
        PathPoint p=points[pathIndex];
        double d=(int)(e.bbWidth+1.0F)*0.5;
        return new Vec3D(p.xCoord+d,p.yCoord,p.zCoord+d);
    }
}
