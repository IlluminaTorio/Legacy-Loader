package cpw.mods.fml.common;

import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import com.legacybridge.*;

public final class FMLCommonHandler {
    private static final FMLCommonHandler INSTANCE=new FMLCommonHandler();
    private record Registration<T>(LegacyModContainer owner,T instance) {}
    private final List<Registration<IWorldGenerator>> generators=new CopyOnWriteArrayList<>();
    private final List<Registration<ITickHandler>> ticks=new CopyOnWriteArrayList<>();
    private final Set<Object> broken=Collections.synchronizedSet(Collections.newSetFromMap(new IdentityHashMap<>()));
    public static FMLCommonHandler instance(){return INSTANCE;}
    public java.util.logging.Logger getFMLLogger(){return net.minecraft.src.ModLoader.getLogger();}
    public synchronized void registerWorldGenerator(IWorldGenerator gen) {
        if(gen==null)return;
        for(var old:generators)if(old.instance==gen)return;
        generators.add(new Registration<>(BridgeRuntime.owner(null),gen));
    }
    public boolean hasWorldGenerators(){return !generators.isEmpty();}
    public synchronized void registerTickHandler(ITickHandler tick) {
        if(tick==null)return;
        for(var old:ticks)if(old.instance==tick)return;
        ticks.add(new Registration<>(BridgeRuntime.owner(null),tick));
    }
    public boolean hasTickHandlers() { return !ticks.isEmpty(); }
    private void run(Registration<?> r,Runnable action) {
        if(broken.contains(r.instance) || r.owner!=null&&!r.owner.active())return;
        var thread=Thread.currentThread();
        var loader=thread.getContextClassLoader();
        if(r.owner!=null)BridgeRuntime.pushOwner(r.owner);
        try {
            if(r.owner!=null && r.owner.classLoader!=null)thread.setContextClassLoader(r.owner.classLoader);
            action.run();
        }
        catch(RuntimeException|LinkageError failure){
            broken.add(r.instance);
            ticks.removeIf(registered->registered.instance==r.instance);
            if(r.owner!=null){r.owner.status="partial";r.owner.failures.put("FML "+r.instance.getClass().getName(),failure.toString());}
            Logger.warn("[FML] disabled callback "+r.instance.getClass().getName()+": "+failure);
        } finally {
            if(r.owner!=null)BridgeRuntime.popOwner();
            if(thread.getContextClassLoader()!=loader)thread.setContextClassLoader(loader);
        }
    }
    public void generateWorld(Random rand,int x,int z,Object world) {
        generateWorld(rand,x,z,world,null);
    }
    public void generateWorld(Random rand,int x,int z,Object world,net.minecraft.core.world.chunk.Chunk current) {
        if(generators.isEmpty() || !(world instanceof net.minecraft.core.world.World w))return;
        var provider=new FutureChunks.Decoration(w,current);
        for(var r:generators)run(r,()->r.instance.generate(rand,x,z,w,provider,provider));
    }
    public void tick(TickType type,boolean start,Object... args) {
        for(var r:ticks)run(r,()->{
            var requested=r.instance.ticks();
            if(requested==null || !requested.contains(type))return;
            if(start)r.instance.tickStart(EnumSet.of(type),args.clone());
            else r.instance.tickEnd(EnumSet.of(type),args.clone());
        });
    }
}
