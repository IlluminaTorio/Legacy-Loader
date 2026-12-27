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
    public void registerWorldGenerator(IWorldGenerator gen) {
        if(gen!=null)generators.add(new Registration<>(BridgeRuntime.owner(null),gen));
    }
    public void registerTickHandler(ITickHandler tick) {
        if(tick!=null)ticks.add(new Registration<>(BridgeRuntime.owner(null),tick));
    }
    private void run(Registration<?> r,Runnable action) {
        if(broken.contains(r.instance) || r.owner!=null&&!r.owner.active())return;
        if(r.owner!=null)BridgeRuntime.pushOwner(r.owner);
        try {action.run();}
        catch(RuntimeException|LinkageError failure){
            broken.add(r.instance);
            if(r.owner!=null){r.owner.status="partial";r.owner.failures.put("FML "+r.instance.getClass().getName(),failure.toString());}
            Logger.warn("[FML] disabled callback "+r.instance.getClass().getName()+": "+failure);
        } finally {if(r.owner!=null)BridgeRuntime.popOwner();}
    }
    public void generateWorld(Random rand,int x,int z,Object world) {
        for(var r:generators)run(r,()->r.instance.generate(rand,x,z,world,null,null));
    }
    public void tick(TickType type,boolean start,Object... args) {
        for(var r:ticks)run(r,()->{
            var requested=r.instance.ticks();
            if(requested==null || !requested.contains(type))return;
            if(start)r.instance.tickStart(EnumSet.of(type),args);
            else r.instance.tickEnd(EnumSet.of(type),args);
        });
    }
}
