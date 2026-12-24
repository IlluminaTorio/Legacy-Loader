package com.legacybridge.bridge;

import java.lang.ref.WeakReference;
import java.util.*;
import com.mojang.nbt.tags.CompoundTag;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.Items;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.src.Block;

   
                                                                         
                                                                        
                                                                          
   
public final class TrainCouplings {
    private TrainCouplings() {}
    private static final String STATE="LegacyLoaderTrainCoupler";
    private static final double MAX_LINK=8.0, MAX_PATH=12.0, MAX_MOTION=.60;
    private static final int MAX_CONSIST=64;
    private static final Map<Entity,State> states=new WeakHashMap<>();
    private static final Map<World,Map<UUID,WeakReference<Entity>>> worlds=new WeakHashMap<>();
    private static final Map<Player,WeakReference<Entity>> selections=new WeakHashMap<>();

    private static final class State {
        UUID id=UUID.randomUUID();
        final LinkedHashMap<UUID,Double> links=new LinkedHashMap<>();
        long ticks;
    }

    private static boolean cart(Entity e) {
        return e!=null && e.world!=null && "EntityMinecartBis".equals(e.getClass().getName());
    }

    private static boolean authoritative(World w) {
        if(w==null || LegacyEngineBridge.spIsRemote(w))return false;
                                                                            
                                                                               
                                                                  
        if(w.isClientSide)try{
            Class<?> mc=Class.forName("net.minecraft.client.Minecraft");
            Object instance=mc.getMethod("getMinecraft").invoke(null);
            if(instance!=null && mc.getMethod("getSendQueue").invoke(instance)!=null)return false;
        }catch(ReflectiveOperationException | LinkageError ignored){}
        return true;
    }

    private static State state(Entity e) {
        State s=states.computeIfAbsent(e,k->new State());
        Map<UUID,WeakReference<Entity>> list=worlds.computeIfAbsent(e.world,k->new HashMap<>());
        WeakReference<Entity> existing=list.get(s.id);
        Entity other=existing==null?null:existing.get();
                                                                               
                                                                      
                                                                               
                                                                            
        if(other!=null&&other!=e&&!other.removed&&e.world.getLoadedEntityList().contains(other)) {
            s.id=UUID.randomUUID(); s.links.clear();
        }
        list.put(s.id,new WeakReference<>(e));
        return s;
    }

    private static Entity lookup(World w,UUID id) {
        Map<UUID,WeakReference<Entity>> list=worlds.get(w);
        if(list==null)return null;
        WeakReference<Entity> ref=list.get(id);
        Entity e=ref==null?null:ref.get();
        if(e==null){list.remove(id);return null;}
                                                                        
                                                                         
                                                                           
                                                                  
        return w.getLoadedEntityList().contains(e)?e:null;
    }

                                                                            
                                                                             
                                                                         
                                                                       
    public static synchronized boolean interact(Entity e,Player p) {
        if(!cart(e)||p==null||p.world!=e.world||!p.isSneaking()||e.removed)return false;
        var held=p.inventory.getCurrentItem();
        if(held==null||held.getItem()!=Items.STICK)return false;
        if(!authoritative(e.world))return true;
        if(e.distanceToSqr(p)>64.0)return true;
        State s=state(e);
        WeakReference<Entity> ref=selections.remove(p);
        Entity a=ref==null?null:ref.get();
        if(!cart(a)||a.removed||a.world!=e.world||!e.world.getLoadedEntityList().contains(a)){
            selections.put(p,new WeakReference<>(e));
            p.sendMessage("Coupler selected. Sneak-right-click another train cart with the stick.");
            return true;
        }
        if(a==e){
            for(UUID id:new ArrayList<>(s.links.keySet()))unlink(e,id);
            p.sendMessage("All couplers on this cart released.");
            return true;
        }
        State first=state(a);
        if(first.links.containsKey(s.id)||s.links.containsKey(first.id)){
            unlink(a,s.id);unlink(e,first.id);
            p.sendMessage("Train carts uncoupled.");
            return true;
        }
        String error=canLink(a,e);
        if(error!=null){p.sendMessage(error);return true;}
        Route route=between(a,e);
                                                                            
                                                                             
                                                         
        double rest=Math.max(2.0,Math.min(MAX_LINK,route.distance));
        first.links.put(s.id,rest);
        s.links.put(first.id,rest);
        p.sendMessage("Train carts coupled.");
        return true;
    }

    private static String canLink(Entity a,Entity b){
        State sa=state(a), sb=state(b);
        if(sa.links.size()>=2||sb.links.size()>=2)return "A cart can have at most two couplers.";
        if(a.distanceToSqr(b)>MAX_LINK*MAX_LINK)return "Carts are too far apart.";
        Route route=between(a,b);
        if(route==null||route.distance>MAX_LINK||route.distance<1.6)return "Align the carts on the same connected rail, at least two blocks apart.";
        Set<UUID> first=component(a),second=component(b);
        if(first==null||second==null)return "Load the full existing consist before coupling.";
        for(UUID id:first)if(second.contains(id))return "Cannot form a closed loop of carts.";
        if(first.size()+second.size()>MAX_CONSIST)return "Consist is too long.";
        return null;
    }

    private static Set<UUID> component(Entity start){
        Set<UUID> seen=new HashSet<>();
        ArrayDeque<Entity> queue=new ArrayDeque<>();queue.add(start);
        while(!queue.isEmpty()){
            Entity e=queue.remove();State s=state(e);
            if(!seen.add(s.id))continue;
            if(seen.size()>MAX_CONSIST)return null;
            for(UUID id:s.links.keySet()){
                Entity n=lookup(e.world,id);
                if(n==null||n.removed||!state(n).links.containsKey(s.id))return null;
                if(!seen.contains(id))queue.add(n);
            }
        }
        return seen;
    }

    private static void unlink(Entity e,UUID id){
        State s=state(e);s.links.remove(id);
        Entity n=lookup(e.world,id);
        if(cart(n)){
            State other=states.get(n);
            if(other!=null)other.links.remove(s.id);
        }
    }

                                                                             
                                                                            
    public static synchronized void destroyed(Entity e){
        if(!cart(e)||!authoritative(e.world))return;
        State s=states.get(e);
        if(s==null)return;
        for(UUID id:new ArrayList<>(s.links.keySet()))unlink(e,id);
    }

    public static synchronized boolean linked(Entity a,Entity b){
        if(!cart(a)||!cart(b)||a.world!=b.world)return false;
        State sa=states.get(a),sb=states.get(b);
        return sa!=null&&sb!=null&&sa.links.containsKey(sb.id)&&sb.links.containsKey(sa.id);
    }

                                                                            
                                                                             
    public static boolean suppressPush(Entity a,Entity b){
        return linked(a,b)&&authoritative(a.world);
    }

    private static int type(Entity e){
        try{return e.getClass().getField("minecartType").getInt(e);}
        catch(ReflectiveOperationException ex){return -1;}
    }
    private static boolean motor(int type){
        return type==2||type==3||type==5||type==7||type==12||type==13||type==14||type==15;
    }

                                                                              
                                                                              
                                                              
    public static synchronized void beforeTick(Entity e){
        if(!cart(e)||e.removed||!authoritative(e.world))return;
        State s=state(e);
        if(++s.ticks%512==0){
            Map<UUID,WeakReference<Entity>> list=worlds.get(e.world);
            if(list!=null)list.entrySet().removeIf(x->x.getValue().get()==null);
        }
        if(s.links.isEmpty())return;
        double dx=0,dz=0;
        boolean waiting=false;
        for(var link:new ArrayList<>(s.links.entrySet())){
            Entity n=lookup(e.world,link.getKey());
                                                                         
                                                                           
            if(n==null){waiting=true;continue;}
            if(n.removed||!cart(n)||!state(n).links.containsKey(s.id)){
                unlink(e,link.getKey());continue;
            }
            Route r=between(e,n);
            if(r==null||r.distance>MAX_PATH){
                waiting=true;continue;
            }
            double a=finite(e.xd)*r.ax+finite(e.zd)*r.az;
            double b=finite(n.xd)*r.bx+finite(n.zd)*r.bz;
            double error=r.distance-link.getValue();
            double weight=motor(type(e))?.40:motor(type(n))?.86:.68;
                                                                         
                                                                            
            if(Math.abs(error)<.035)error=0;
            double delta=clamp(weight*(.30*error-.74*(a+b)),-.34,.34);
            dx+=delta*r.ax; dz+=delta*r.az;
        }
        if(waiting){e.xd=finite(e.xd)*.2;e.zd=finite(e.zd)*.2;return;}
        double x=finite(e.xd)+dx,z=finite(e.zd)+dz,len=Math.hypot(x,z);
        if(len>MAX_MOTION){x*=MAX_MOTION/len;z*=MAX_MOTION/len;}
        e.xd=Math.abs(x)<.0001?0:x;e.zd=Math.abs(z)<.0001?0:z;
    }

    private static double finite(double d){return Double.isFinite(d)?d:0;}
    private static double clamp(double d,double lo,double hi){return Math.max(lo,Math.min(hi,d));}

    public static synchronized void save(Entity e,CompoundTag tag){
        if(!cart(e))return;
        State s=state(e);
        CompoundTag info=new CompoundTag();info.putString("Id",s.id.toString());
        int i=0;
        for(var link:s.links.entrySet()){
            info.putString("Link"+i,link.getKey().toString());
            info.putDouble("Distance"+i,link.getValue());i++;
        }
        tag.putCompound(STATE,info);
    }

    public static synchronized void load(Entity e,CompoundTag tag){
        if(!cart(e)||!tag.containsKey(STATE))return;
        State s=new State();
        CompoundTag info=tag.getCompound(STATE);
        if(info==null)return;
        try{s.id=UUID.fromString(info.getString("Id"));}catch(IllegalArgumentException ex){return;}
        for(int i=0;i<2;i++)try{
            UUID other=UUID.fromString(info.getString("Link"+i));
            double distance=info.getDouble("Distance"+i);
            if(!other.equals(s.id)&&Double.isFinite(distance)&&distance>=1.6&&distance<=MAX_LINK)s.links.put(other,distance);
        }catch(IllegalArgumentException ignored){}
        states.put(e,s);
        state(e);                                                         
    }

                                                                           
                                                                             
    private static final int[][][] RAIL = {
        {{0,0,-1},{0,0,1}},{{-1,0,0},{1,0,0}},
        {{-1,-1,0},{1,0,0}},{{-1,0,0},{1,-1,0}},
        {{0,0,-1},{0,-1,1}},{{0,-1,-1},{0,0,1}},
        {{0,0,1},{1,0,0}},{{0,0,1},{-1,0,0}},
        {{0,0,-1},{-1,0,0}},{{0,0,-1},{1,0,0}}
    };
    private record End(int x,int y,int z){}
    private record Segment(int x,int y,int z,int meta,End a,End b){
        End endpoint(int side){return side==0?a:b;}
        double length(){return Math.hypot(b.x-a.x,b.z-a.z)*.5;}
        double tx(){return (b.x-a.x)*.5/length();}
        double tz(){return (b.z-a.z)*.5/length();}
    }
    private record Point(Segment s,double along){}
    private record Route(double distance,double ax,double az,double bx,double bz){}
    private record Traversal(Segment s,int entry){}
    private record Next(Segment s,int entry){}

    private static Segment segment(World w,int x,int y,int z){
        if(y<0||y>=w.getHeightBlocks()||!w.isChunkLoaded(Math.floorDiv(x,16),Math.floorDiv(z,16)))return null;
        int id=LegacyEngineBridge.getBlockId(w,x,y,z);
        if(!Block.isRailBlock(id))return null;
        int meta=w.getBlockData(new TilePos(x,y,z));
        if(id!=66)meta&=7;
        if(meta<0||meta>=RAIL.length)return null;
        int[][] v=RAIL[meta];int slope=meta>=2&&meta<=5?1:0;
        End a=new End(2*x+1+v[0][0],y+slope+v[0][1],2*z+1+v[0][2]);
        End b=new End(2*x+1+v[1][0],y+slope+v[1][1],2*z+1+v[1][2]);
        return new Segment(x,y,z,meta,a,b);
    }

    private static Point point(Entity e){
        int x=(int)Math.floor(e.x),y=(int)Math.floor(e.y),z=(int)Math.floor(e.z);
        Segment s=segment(e.world,x,y-1,z);
        if(s==null)s=segment(e.world,x,y,z);
        if(s==null)return null;
        double along=(e.x-s.a.x*.5)*s.tx()+(e.z-s.a.z*.5)*s.tz();
        return new Point(s,clamp(along,0,s.length()));
    }

    private static Next next(World w,Segment s,int exit){
        int[] v=RAIL[s.meta][exit];
        End end=s.endpoint(exit);int x=s.x+v[0],z=s.z+v[2];
        for(int y=end.y;y>=end.y-1;y--){
            Segment candidate=segment(w,x,y,z);
            if(candidate==null)continue;
            if(candidate.a.equals(end))return new Next(candidate,0);
            if(candidate.b.equals(end))return new Next(candidate,1);
        }
        return null;
    }

    private static Route between(Entity a,Entity b){
        if(a.world!=b.world)return null;
        Point p=point(a),q=point(b);
        if(p==null||q==null)return null;
        Route best=null;
        if(p.s.equals(q.s)){
            int direction=q.along>=p.along?1:-1;
            return new Route(Math.abs(q.along-p.along),direction*p.s.tx(),direction*p.s.tz(),-direction*q.s.tx(),-direction*q.s.tz());
        }
        for(int exit=0;exit<2;exit++){
            double traveled=exit==0?p.along:p.s.length()-p.along;
            double initial=exit==0?-1:1;
            Segment current=p.s;
            int side=exit;
            Set<Traversal> visited=new HashSet<>();
            while(traveled<=MAX_PATH && visited.size()<24){
                Next next=next(a.world,current,side);
                if(next==null||!visited.add(new Traversal(next.s,next.entry)))break;
                if(next.s.equals(q.s)){
                    double distance=traveled+(next.entry==0?q.along:q.s.length()-q.along);
                    double finalDir=next.entry==0?-1:1;
                    Route r=new Route(distance,initial*p.s.tx(),initial*p.s.tz(),finalDir*q.s.tx(),finalDir*q.s.tz());
                    if(best==null||r.distance<best.distance)best=r;
                    break;
                }
                traveled+=next.s.length();current=next.s;side=1-next.entry;
            }
        }
        return best;
    }
}
