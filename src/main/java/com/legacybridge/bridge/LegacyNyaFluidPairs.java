package com.legacybridge.bridge;

import com.legacybridge.Logger;
import java.lang.reflect.Method;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.BlockLogic;
import net.minecraft.core.block.BlockLogicFluid;
import net.minecraft.core.block.BlockLogicFluidStill;
import net.minecraft.core.block.BlockLogicFluidFlowing;
import net.minecraft.core.block.Fluid;
import net.minecraft.core.block.FluidWater;
import net.minecraft.core.block.material.Material;
import net.minecraft.core.item.Item;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.Mob;
import org.joml.primitives.AABBd;
import net.minecraft.core.util.helper.MathHelper;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.core.world.pos.TilePosc;

public final class LegacyNyaFluidPairs {
    private static final String P="net.danygames2014.nyalib.",FLUID=P+"fluid.Fluid";
    private static final Map<Block<?>,Binding> BINDINGS=new IdentityHashMap<>();
    private static final Map<net.minecraft.src.Block,Pair> PAIRS=new IdentityHashMap<>();
    private static final Map<Item,Pair> BUCKETS=new IdentityHashMap<>();
    private record Binding(Object source,net.minecraft.src.Block shim){}
    private static ClassLoader active;
    private LegacyNyaFluidPairs(){}
    static final class Pair {
        final String id;final Object source;final net.minecraft.src.Block stillShim,flowShim;final Block<?> still,flowing;
        final Method tick,spread,interactions,bucket,bucketFluid,placeable,fillSound,emptySound,swim,movement,drown;
        final Adapter adapter;volatile boolean failed;
        Pair(String id,Object source,net.minecraft.src.Block stillShim,net.minecraft.src.Block flowShim,Class<?> type)throws ReflectiveOperationException{
            this.id=id;this.source=source;this.stillShim=stillShim;this.flowShim=flowShim;still=stillShim.handle();flowing=flowShim.handle();
            tick=type.getMethod("getTickRate");spread=type.getMethod("getSpreadPriority",type,net.minecraft.src.Block.class);
            interactions=type.getMethod("checkBlockInteractions",net.minecraft.src.Block.class,World.class,int.class,int.class,int.class);
            bucket=type.getMethod("getBucketItem");bucketFluid=type.getMethod("getBucketFluid");placeable=type.getMethod("isPlaceableInWorld");
            fillSound=type.getMethod("getFillSound");emptySound=type.getMethod("getEmptySound");
            swim=type.getMethod("canSwim",Entity.class);movement=type.getMethod("getMovementSpeedMultiplier",Mob.class);drown=type.getMethod("willDrown",Mob.class);adapter=new Adapter(this);
        }
        boolean ready(){return !failed&&still.getLogic() instanceof BlockLogicFluidStill sl&&flowing.getLogic() instanceof BlockLogicFluidFlowing fl&&sl.fluid==adapter&&fl.fluid==adapter&&sl.blockFlowing==flowing&&fl.blockStill==still;}
        Item bucket(){Object actual=invoke(bucket);return actual instanceof net.minecraft.src.Item shim?shim.toCore():null;}
        Object invoke(Method m,Object... params){try{return m.invoke(source,params);}catch(ReflectiveOperationException|RuntimeException|LinkageError failure){fail(failure);return null;}}
        void fail(Throwable error){Throwable e=error;while((e instanceof java.lang.reflect.InvocationTargetException||e instanceof ExceptionInInitializerError)&&e.getCause()!=null&&e.getCause()!=e)e=e.getCause();if(e instanceof VirtualMachineError v)throw v;if(e instanceof ThreadDeath d)throw d;if(e instanceof InterruptedException)Thread.currentThread().interrupt();synchronized(this){if(!failed){failed=true;Logger.error("[stationapi] Original NyaLib physical fluid "+id+" adapter incomplete",e);}}}
    }
    static synchronized void register(ClassLoader source,Map<?,?> registry)throws ReflectiveOperationException{
        if(!LegacyNyaFluidLifecycle.verified(source))return;
        if(active!=source){active=source;BINDINGS.clear();PAIRS.clear();BUCKETS.clear();}
        Class<?> type=Class.forName(FLUID,false,source),stillType=Class.forName(P+"block.StillFluidBlock",false,source),flowType=Class.forName(P+"block.FlowingFluidBlock",false,source);
        if(type.getClassLoader()!=source||stillType.getClassLoader()!=source||flowType.getClassLoader()!=source||registry.size()>128)throw new IllegalStateException("Foreign or oversized original NyaLib fluid pair registry");
        Method getId=type.getMethod("getIdentifier"),getStill=type.getMethod("getStillBlock"),getFlow=type.getMethod("getFlowingBlock");
        for(var entry:registry.entrySet()){
            Object f=entry.getValue();if(!type.isInstance(f)||f.getClass().getClassLoader()!=source)continue;
            Object identifier=getId.invoke(f);if(identifier==null||!identifier.equals(entry.getKey())||registry.get(identifier)!=f)continue;String id=identifier.toString();
            Object rawStill=getStill.invoke(f),rawFlow=getFlow.invoke(f);
            if(!(rawStill instanceof net.minecraft.src.Block s)||!(rawFlow instanceof net.minecraft.src.Block m))continue;


            if(("minecraft:water".equals(id)||"minecraft:lava".equals(id))&&s.vanillaStatic&&m.vanillaStatic){
                int stillId="minecraft:water".equals(id)?9:11,flowId=stillId-1;
                if(s.legacyId!=stillId||m.legacyId!=flowId)continue;
                Object ss=com.legacybridge.VanillaBlocks.byLegacyId(stillId),ff=com.legacybridge.VanillaBlocks.byLegacyId(flowId);
                if(ss instanceof Block<?> sb&&ff instanceof Block<?> fb){BINDINGS.put(sb,new Binding(f,s));BINDINGS.put(fb,new Binding(f,m));}continue;
            }


            if(s.getClass()!=stillType||m.getClass()!=flowType||s.vanillaStatic||m.vanillaStatic||s==m||s.handle()==null||m.handle()==null||s.handle()==m.handle()||stillType.getField("fluid").get(s)!=f||flowType.getField("fluid").get(m)!=f)continue;
            if(!String.valueOf(id+"_still").equals(LegacyStationContent.namedIdentifier(s))||!String.valueOf(id+"_flowing").equals(LegacyStationContent.namedIdentifier(m)))continue;
            if(s.blockMaterial==null||s.blockMaterial!=m.blockMaterial||!s.blockMaterial.isLiquid()||s.blockMaterial.isSolid()||s.blockMaterial.blocksMotion())continue;
            if(PAIRS.containsKey(s)||PAIRS.containsKey(m)||BINDINGS.containsKey(s.handle())||BINDINGS.containsKey(m.handle()))throw new IllegalStateException("Duplicate original NyaLib fluid pair "+id);
            Pair pair=new Pair(id,f,s,m,type);PAIRS.put(s,pair);PAIRS.put(m,pair);BINDINGS.put(pair.still,new Binding(f,s));BINDINGS.put(pair.flowing,new Binding(f,m));
            Logger.info("[stationapi] Original NyaLib native fluid pair prepared "+id);
        }
    }
    public static synchronized BlockLogic logicFor(Block<?> block,net.minecraft.src.Block shim){
        Pair pair=PAIRS.get(shim);if(pair==null)return null;
        if(block==pair.still&&shim==pair.stillShim)return new Still(pair);
        if(block==pair.flowing&&shim==pair.flowShim)return new Flowing(pair);
        throw new IllegalStateException("Original NyaLib native pair identity mismatch "+pair.id);
    }
    public static synchronized boolean sourceRenderView(net.minecraft.src.Block shim){
        Pair p=PAIRS.get(shim);return p!=null&&p.ready()&&(p.stillShim==shim||p.flowShim==shim);
    }
    static synchronized Pair at(Block<?> block){Binding binding=BINDINGS.get(block);return binding==null?null:PAIRS.get(binding.shim);}
    static synchronized Pair bucket(Item item){
        Pair p=BUCKETS.get(item);if(p!=null&&p.bucket()==item)return p;
        if(item==null||item.getClass().getClassLoader()!=active)return null;
        for(Pair candidate:PAIRS.values())if(candidate.bucket()==item){BUCKETS.put(item,candidate);return candidate;}return null;
    }
    public static synchronized void completeNative(){
        Set<Pair> distinct=java.util.Collections.newSetFromMap(new IdentityHashMap<>());distinct.addAll(PAIRS.values());
        for(Pair p:distinct){if(p.ready()){Logger.info("[stationapi] Original NyaLib native fluid pair installed "+p.id);publishSourceFluidName(p);}else p.fail(new IllegalStateException("Native source pair suppliers did not install exact still/flowing logic"));}
    }



    private static void publishSourceFluidName(Pair pair){
        if(active==null||pair.source.getClass().getClassLoader()!=active||!pair.ready()||!LegacyNyaFluidLifecycle.verified(active))return;
        try{
            Class<?> type=Class.forName(FLUID,false,active);if(type.getClassLoader()!=active||!type.isInstance(pair.source))return;
            Object key=type.getMethod("getTranslationKey").invoke(pair.source);
            if(!(key instanceof String sourceKey)||sourceKey.length()>256)return;
            var table=net.minecraft.src.StringTranslate.getInstance().getTranslations();String label=table.getProperty(sourceKey);
            if(label==null||label.isBlank()||label.length()>4096)return;
            int count=0;
            for(Block<?> block:java.util.List.of(pair.still,pair.flowing)){
                String nativeKey=block.getLanguageKey(0);if(nativeKey==null||!nativeKey.startsWith("tile.")||nativeKey.length()>256)continue;
                String explicit=table.getProperty(nativeKey),prior=com.legacybridge.LegacyContentRegistry.pendingTranslationExact(nativeKey);
                if((explicit!=null&&!explicit.equals(label))||(prior!=null&&!prior.equals(label)))continue;
                com.legacybridge.LegacyContentRegistry.putTranslation(nativeKey,label);count++;
            }
            if(count>0)Logger.info("[stationapi] Original Nya source fluid name "+sourceKey+" -> "+count+" actual native language keys");
        }catch(ReflectiveOperationException|RuntimeException|LinkageError failure){Logger.warn("[stationapi] Original source fluid name unavailable: "+pair.id+" "+failure);}
    }
    static synchronized boolean any(){return !PAIRS.isEmpty();}
    private static synchronized Binding binding(Block<?> block){return BINDINGS.get(block);}
    public static boolean swim(Entity entity,boolean addVelocity){
        if(!any()||entity.world==null)return false;
        World world=entity.world;
        AABBd box=new AABBd(entity.bb.minX()+.001,entity.bb.minY()+.001,entity.bb.minZ()+.001,entity.bb.maxX()-.001,entity.bb.maxY()-.001,entity.bb.maxZ()-.001);
        if(box.minY>=box.maxY)return false;
        int x0=MathHelper.floor(box.minX()),x1=MathHelper.floor(box.maxX()+1),y0=MathHelper.floor(box.minY()),y1=MathHelper.floor(box.maxY()+1),z0=MathHelper.floor(box.minZ()),z1=MathHelper.floor(box.maxZ()+1);
        if(!world.areBlocksLoaded(x0,y0,z0,x1,y1,z1))return false;
        Set<Pair> scanned=java.util.Collections.newSetFromMap(new IdentityHashMap<>());
        TilePos pos=new TilePos();
        for(int x=x0;x<x1;x++)for(int y=y0;y<y1;y++)for(int z=z0;z<z1;z++){
            Pair p=at(world.getBlockType(pos.set(x,y,z)));
            if(p==null||!p.ready()||!scanned.add(p)||!Boolean.TRUE.equals(p.invoke(p.swim,entity)))continue;
            if(world.handleMaterialAcceleration(box,p.still.getMaterial(),entity,addVelocity))return true;
        }
        return false;
    }
    public static double movement(Mob entity,double nativeMultiplier){
        if(!any()||entity.world==null)return nativeMultiplier;
        Pair p=at(entity.world.getBlockType(new TilePos(MathHelper.floor(entity.x),MathHelper.floor(entity.bb.minY()),MathHelper.floor(entity.z))));
        if(p==null||!p.ready())return nativeMultiplier;
        Object result=p.invoke(p.movement,entity);
        if(result instanceof Number n){double v=n.doubleValue();if(Double.isFinite(v)&&v>=0&&v<=16&&v!=1.0)return v;}
        return nativeMultiplier;
    }
    public static boolean drowning(Mob entity){
        if(!any()||entity.world==null)return false;
        Pair p=at(entity.world.getBlockType(new TilePos(MathHelper.floor(entity.x),MathHelper.floor(entity.y+entity.getHeadHeight()),MathHelper.floor(entity.z))));
        return p!=null&&p.ready()&&Boolean.TRUE.equals(p.invoke(p.drown,entity))&&entity.isUnderLiquid(p.still.getMaterial());
    }
    public static Boolean stockSpreads(BlockLogicFluid from,World world,TilePosc pos){
        if(!any()||from==null||world==null)return null;
        Pair to=at(world.getBlockType(pos));
        if(to==null||!to.ready())return null;
        Binding source=binding(from.block),other=binding(world.getBlockType(pos));
        if(source==null||other==null||source.source==other.source)return null;
        if(at(from.block)!=null)return null;
        try{Object a=to.spread.invoke(source.source,other.source,other.shim),b=to.spread.invoke(other.source,source.source,source.shim);
            return a instanceof Number x&&b instanceof Number y&&x.intValue()>y.intValue();}
        catch(ReflectiveOperationException|RuntimeException|LinkageError failure){to.fail(failure);return false;}
    }
    private static final class Scope {boolean called;}
    private static final class Adapter implements Fluid {
        private final Pair pair;private final ThreadLocal<Scope> activeCheck=new ThreadLocal<>();
        private final FluidWater replaceNonLava=new FluidWater();
        Adapter(Pair pair){this.pair=pair;}
        void within(Runnable action){Scope prior=activeCheck.get();activeCheck.set(new Scope());try{action.run();}finally{if(prior==null)activeCheck.remove();else activeCheck.set(prior);}}
        @Override public int tickDelay(){if(pair.failed)return Integer.MAX_VALUE;Object rate=pair.invoke(pair.tick);if(rate instanceof Number n&&n.intValue()>=0&&!pair.failed)return n.intValue();if(!pair.failed)pair.fail(new IllegalStateException("Invalid authored source fluid tick rate"));return Integer.MAX_VALUE;}


        @Override public boolean shouldTick(){return false;}
        @Override public void animationTick(BlockLogicFluid logic,World world,TilePosc pos,Random random){}
        @Override public void updateTickStill(BlockLogicFluid logic,World world,TilePosc pos,Random random){}
        @Override public byte getFlowDecayMod(BlockLogicFluid logic,World world,TilePosc pos){return 1;}
        @Override public boolean canBecomeSource(BlockLogicFluid logic,World world,TilePosc pos,Random random){return false;}
        @Override public boolean checkForHarden(BlockLogicFluid logic,World world,TilePosc pos,Material neighbor){
            if(pair.failed)return false;Scope check=activeCheck.get();if(check!=null&&check.called)return false;if(check!=null)check.called=true;
            net.minecraft.src.Block sourceBlock=logic.block==pair.still?pair.stillShim:pair.flowShim;
            return Boolean.TRUE.equals(pair.invoke(pair.interactions,sourceBlock,world,pos.x(),pos.y(),pos.z()));
        }
        @Override public void onFlowIntoBlock(BlockLogicFluid logic,World world,TilePos pos,int data){if(!pair.failed)replaceNonLava.onFlowIntoBlock(logic,world,pos,data);}
        @Override public boolean canSpreadTo(BlockLogicFluid logic,World world,TilePos pos,Material material){
            if(pair.failed)return false;Binding other=binding(world.getBlockType(pos));
            if(other==null)return material!=null&&!material.isLiquid();if(other.source==pair.source)return false;
            net.minecraft.src.Block sourceBlock=logic.block==pair.still?pair.stillShim:pair.flowShim;
            try{Object a=pair.spread.invoke(pair.source,other.source,other.shim),b=pair.spread.invoke(other.source,pair.source,sourceBlock);return a instanceof Number x&&b instanceof Number y&&x.intValue()>y.intValue();}
            catch(ReflectiveOperationException|RuntimeException|LinkageError failure){pair.fail(failure);return false;}
        }
    }
    private static final class Still extends BlockLogicFluidStill {
        private final Pair pair;
        Still(Pair p){super(p.still,net.minecraft.src.Material.engineMaterial(p.stillShim.blockMaterial),p.adapter,p.flowing);pair=p;}
        @Override public void onPlacedByWorld(World w,TilePosc p){pair.adapter.within(()->super.onPlacedByWorld(w,p));}
        @Override public void onNeighborChanged(World w,TilePosc p,Block<?> b){if(!pair.failed)pair.adapter.within(()->super.onNeighborChanged(w,p,b));}
    }
    private static final class Flowing extends BlockLogicFluidFlowing {
        private final Pair pair;
        Flowing(Pair p){super(p.flowing,net.minecraft.src.Material.engineMaterial(p.flowShim.blockMaterial),p.adapter,p.still);pair=p;}
        @Override public void onPlacedByWorld(World w,TilePosc p){if(!pair.failed)pair.adapter.within(()->super.onPlacedByWorld(w,p));}
        @Override public void onNeighborChanged(World w,TilePosc p,Block<?> b){if(!pair.failed)pair.adapter.within(()->super.onNeighborChanged(w,p,b));}
        @Override public void updateTick(World w,TilePosc p,Random random,boolean scheduled){if(!pair.failed)pair.adapter.within(()->super.updateTick(w,p,random,scheduled));}
    }
}
