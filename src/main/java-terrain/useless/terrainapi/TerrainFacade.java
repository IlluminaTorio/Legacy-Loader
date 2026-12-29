package useless.terrainapi;
import java.util.*;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.metadata.ModOrigin;
import useless.terrainapi.api.TerrainAPI;
import useless.terrainapi.generation.overworld.api.ChunkDecoratorOverworldAPI;
import com.legacybridge.Logger;



public final class TerrainFacade {
    private static final Set<String> seen=new HashSet<>();
    private TerrainFacade(){}
    public static synchronized void dispatch(){
        var loader=FabricLoader.getInstance();var selected=loader.getModContainer("terrain-api").orElse(null);
        if(selected==null||selected.getOrigin().getKind()!=ModOrigin.Kind.NESTED||!"legacybridge".equals(selected.getOrigin().getParentModId())||!"META-INF/jars/ll-terrain-facade.jar".equals(selected.getOrigin().getParentSubLocation()))return;
        for(var container:loader.getEntrypointContainers("terrain-api",TerrainAPI.class)){
            String owner=container.getProvider().getMetadata().getId();
            if("terrain-api".equals(owner))continue;
            String key=owner+"\0"+container.getDefinition();if(!seen.add(key))continue;
            try{TerrainAPI entry=container.getEntrypoint();if(!owner.equals(entry.getModID()))throw new IllegalStateException("Provider owner mismatch");entry.onInitialize();Logger.info("[terrain-facade] original provider initialized: "+owner+" "+container.getDefinition());}
            catch(Throwable failure){Logger.warn("[terrain-facade] provider failed without replacing native terrain: "+owner+" "+failure);}
        }
        ChunkDecoratorOverworldAPI.oreFeatures.config.save();
    }
    public static synchronized boolean dispatchInbox(String owner,String name,ClassLoader loader){
        String key=owner+"\0"+name;if(!seen.add(key))return false;
        try{Object entry=Class.forName(name,true,loader).getDeclaredConstructor().newInstance();if(!(entry instanceof TerrainAPI api)||!owner.equals(api.getModID()))throw new IllegalStateException("Provider mismatch");api.onInitialize();Logger.info("[terrain-facade] original inbox provider initialized: "+owner+" "+name);return true;}
        catch(Throwable failure){Logger.warn("[terrain-facade] inbox provider failed: "+owner+" "+failure);return false;}
        finally{ChunkDecoratorOverworldAPI.oreFeatures.config.save();}
    }
}
