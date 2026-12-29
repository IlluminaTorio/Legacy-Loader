package useless.terrainapi.config;
import java.nio.file.*;
import java.util.*;
import java.io.IOException;
import com.google.gson.*;
import net.minecraft.core.block.Block;
import net.fabricmc.loader.api.FabricLoader;



public final class OreConfig {
    public final HashMap<String,Integer> clusterSize=new HashMap<>(),chancesPerChunk=new HashMap<>();
    public final HashMap<String,Float> verticalStartingRange=new HashMap<>(),verticalEndingRange=new HashMap<>();
    private JsonObject root=new JsonObject();
    private Path file;
    private boolean loaded,dirty,override;
    public synchronized void load(){
        if(loaded)return;
        file=FabricLoader.getInstance().getConfigDir().resolve("terrain-api").resolve("overworld.json");
        try{
            if(Files.isRegularFile(file)){root=JsonParser.parseString(Files.readString(file)).getAsJsonObject();}
            override=root.has("Override Default Values")&&root.get("Override Default Values").getAsBoolean();
            ints("Ore Cluster Size",clusterSize);ints("Chances Per Chunk",chancesPerChunk);
            floats("Vertical Starting Range",verticalStartingRange);floats("Vertical Ending Range",verticalEndingRange);
            loaded=true;
        }catch(IOException|RuntimeException e){throw new IllegalStateException("Cannot safely read managed ore config "+file,e);}
    }
    private void ints(String key,Map<String,Integer> map){if(root.has(key))for(var e:root.getAsJsonObject(key).entrySet())map.put(e.getKey(),e.getValue().getAsInt());}
    private void floats(String key,Map<String,Float> map){if(root.has(key))for(var e:root.getAsJsonObject(key).entrySet())map.put(e.getKey(),e.getValue().getAsFloat());}
    public synchronized boolean getConfigOverride(){load();return override;}
    public synchronized void setOreValues(String owner,Block<?> b,int size,int chances,float range){setOreValues(owner,b,size,chances,0f,range);}
    public synchronized void setOreValues(String owner,Block<?> b,int size,int chances,float start,float end){
        load();if(b==null||b.namespaceId()==null||!owner.equals(b.namespaceId().namespace()))throw new IllegalArgumentException("Foreign managed ore "+owner+" "+b);
        String k=b.getKey();
        if(override&&clusterSize.containsKey(k)){
            size=clusterSize.get(k);chances=chancesPerChunk.getOrDefault(k,chances);start=verticalStartingRange.getOrDefault(k,start);end=verticalEndingRange.getOrDefault(k,end);
        }
        if(size<1||chances<0||!Float.isFinite(start)||!Float.isFinite(end)||start<0f||end<start||end>1f)throw new IllegalArgumentException("Invalid managed ore settings "+k);
        dirty|=!Objects.equals(clusterSize.put(k,size),size)|!Objects.equals(chancesPerChunk.put(k,chances),chances)
            |!Objects.equals(verticalStartingRange.put(k,start),start)|!Objects.equals(verticalEndingRange.put(k,end),end);
    }
    public synchronized void save(){
        if(!dirty)return;
        update("Ore Cluster Size",clusterSize);update("Chances Per Chunk",chancesPerChunk);update("Vertical Starting Range",verticalStartingRange);update("Vertical Ending Range",verticalEndingRange);
        if(!root.has("Override Default Values"))root.addProperty("Override Default Values",false);
        Path temporary=null;
        try{
            Files.createDirectories(file.getParent());temporary=Files.createTempFile(file.getParent(),"ll-managed-ore-config",".tmp");
            Files.writeString(temporary,new GsonBuilder().setPrettyPrinting().create().toJson(root));
            try{Files.move(temporary,file,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);}
            catch(AtomicMoveNotSupportedException ignored){Files.move(temporary,file,StandardCopyOption.REPLACE_EXISTING);}
            dirty=false;
        }catch(IOException e){throw new IllegalStateException("Cannot save managed ore config "+file,e);}
        finally{if(temporary!=null)try{Files.deleteIfExists(temporary);}catch(IOException ignored){}}
    }
    private void update(String key,Map<String,? extends Number> map){JsonObject data=root.has(key)?root.getAsJsonObject(key):new JsonObject();for(var e:map.entrySet())data.addProperty(e.getKey(),e.getValue());root.add(key,data);}
}
