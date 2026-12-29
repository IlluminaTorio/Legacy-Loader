package com.legacybridge.bridge;

import com.legacybridge.FabricPaths;
import com.legacybridge.LegacyBabricFabricContainer;
import com.legacybridge.LegacyClassLoader;
import com.legacybridge.Logger;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.block.Block;
import java.io.IOException;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.nio.ByteBuffer;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.*;

public final class LegacyNyaFluidVisuals {
    private static final String P="net.danygames2014.nyalib.";
    private static final String API="net.modificationstation.stationapi.api.";
    private static final Map<Block<?>,Visual> VISUALS=new IdentityHashMap<>();
    private static final Map<String,Asset> ASSETS=new LinkedHashMap<>();
    private static final long MAX_ASSET_BYTES=16L*1024*1024;
    private static ClassLoader active;
    private static long assetBytes;
    private static final Set<ClassLoader> ATTEMPTED=Collections.newSetFromMap(new WeakHashMap<>());
    private static final int MAX_FILE=2*1024*1024,MAX_META=4096,MAX_TEXTURE_SIZE=64,MAX_FRAMES=64;
    public record Visual(String sourceFluid,String sourceStill,String sourceFlow,String stillKey,String flowKey,String staticStillKey,String staticFlowKey) {}
    private record Asset(String id,String key,byte[] png,byte[] meta,Path relative){}
    private LegacyNyaFluidVisuals(){}
    public static synchronized Visual of(Block<?> block){return VISUALS.get(block);}
    public static synchronized void release(ClassLoader source){
        if(active==source){active=null;VISUALS.clear();ASSETS.clear();assetBytes=0;}
        ATTEMPTED.remove(source);
    }


    public static synchronized void reexport(){
        if(FabricLoader.getInstance().getEnvironmentType()!=EnvType.CLIENT)return;
        for(Asset a:ASSETS.values())try{export(a);}catch(IOException failure){Logger.warn("[stationapi] Original source fluid alias re-export failed: "+a.id+" "+failure);}
    }



    public static synchronized String nativeAlias(String sourceId){return alias(sourceId,false);}
    public static synchronized String staticAlias(String sourceId){return alias(sourceId,true);}
    private static String alias(String sourceId,boolean firstFrame){
        if(sourceId==null)return null;
        String found=null;
        for(Visual v:VISUALS.values()){
            String key=sourceId.equals(v.sourceStill)?(firstFrame?v.staticStillKey:v.stillKey):sourceId.equals(v.sourceFlow)?(firstFrame?v.staticFlowKey:v.flowKey):null;
            if(key!=null){if(found!=null&&!found.equals(key))return null;found=key;}
        }
        return found;
    }
    public static synchronized void prepare(){
        if(FabricLoader.getInstance().getEnvironmentType()!=EnvType.CLIENT)return;
        ClassLoader source=LegacyClassLoader.sharedOrNull();
        if(source==null||!LegacyNyaFluidLifecycle.verified(source)||!ATTEMPTED.add(source))return;
        if(active!=source){VISUALS.clear();ASSETS.clear();assetBytes=0;active=source;}
        try{
            Class<?> manager=Class.forName(P+"block.FluidBlockManager",true,source);
            Class<?> fluid=Class.forName(P+"fluid.Fluid",true,source);
            Class<?> entryType=Class.forName(P+"block.FluidBlockManager$FluidBlockEntry",false,source);
            Class<?> idType=Class.forName(API+"util.Identifier",false,source);
            for(Class<?> c:List.of(manager,fluid,entryType,idType))if(c.getClassLoader()!=source)throw new IllegalStateException("Foreign original Nya source visual registration");
            var field=manager.getDeclaredField("fluidBlocks");field.setAccessible(true);
            if(!(field.get(null) instanceof Map<?,?> declared)||declared.size()>64)throw new IllegalStateException("Invalid original source fluid visual registry");
            var getStill=fluid.getMethod("getStillBlock");
            var still=entryType.getDeclaredField("stillTexture");still.setAccessible(true);
            var flowing=entryType.getDeclaredField("flowingTexture");flowing.setAccessible(true);
            int pairs=0;
            for(var row:declared.entrySet()){
                Object f=row.getKey(),entry=row.getValue();
                if(!fluid.isInstance(f)||!entryType.isInstance(entry)||!(getStill.invoke(f) instanceof net.minecraft.src.Block b)||b.handle()==null)continue;
                LegacyNyaFluidPairs.Pair pair=LegacyNyaFluidPairs.at(b.handle());
                if(pair==null||pair.source!=f||!pair.ready()||pair.stillShim!=b)continue;
                try{
                    Object s=still.get(entry),m=flowing.get(entry);
                    if(!idType.isInstance(s)||!idType.isInstance(m))throw new IOException("Missing original fluid texture identifiers");
                    Asset sa=asset(s.toString(),source),ma=asset(m.toString(),source);
                    Asset sf=firstFrame(sa),mf=firstFrame(ma);
                    Map<String,Asset> wanted=new TreeMap<>();
                    for(Asset a:List.of(sa,ma,sf,mf))wanted.putIfAbsent(a.key,a);
                    long extra=wanted.values().stream().filter(a->!ASSETS.containsKey(a.key)).mapToLong(LegacyNyaFluidVisuals::size).sum();
                    if(assetBytes+extra>MAX_ASSET_BYTES)throw new IOException("Total original source fluid visual assets exceed budget");
                    for(Asset a:wanted.values())export(a);
                    for(Asset a:wanted.values())if(ASSETS.putIfAbsent(a.key,a)==null)assetBytes+=size(a);
                    Visual v=new Visual(pair.id,sa.id,ma.id,sa.key,ma.key,sf.key,mf.key);
                    if(VISUALS.containsKey(pair.still)||VISUALS.containsKey(pair.flowing))throw new IllegalStateException("Duplicate original source fluid visual binding");
                    VISUALS.put(pair.still,v);VISUALS.put(pair.flowing,v);
                    pairs++;
                    Logger.info("[stationapi] Original animated fluid assets "+pair.id+" -> "+sa.id+", "+ma.id);
                }catch(IOException|RuntimeException failure){Logger.warn("[stationapi] Original source fluid visuals unavailable for "+pair.id+": "+failure);}
            }
            Logger.info("[stationapi] Exact native source fluid visual pairs prepared="+pairs);
        }catch(ReflectiveOperationException|RuntimeException|LinkageError failure){Logger.error("[stationapi] Original Nya fluid source visuals unavailable",failure);}
    }
    private static Asset asset(String id,ClassLoader source)throws IOException{
        int colon=id.indexOf(':');if(colon<1||colon!=id.lastIndexOf(':'))throw new IOException("Invalid original fluid texture identifier");
        String namespace=id.substring(0,colon),path=id.substring(colon+1);
        if(!namespace.matches("[a-z0-9_.-]+")||!path.matches("block/[a-z0-9_./-]+")||path.length()>160||Arrays.stream(path.split("/",-1)).anyMatch(p->p.isEmpty()||p.equals(".")||p.equals("..")))throw new IOException("Invalid original fluid asset path "+id);
        var provider=FabricLoader.getInstance().getModContainer(namespace).orElse(null);
        if(!(provider instanceof LegacyBabricFabricContainer c)||!c.legacyContainer().active()||c.legacyContainer().classLoader!=source)throw new IOException("Foreign/unavailable source fluid asset "+id);
        String res="assets/"+namespace+"/stationapi/textures/"+path+".png";
        Path png=c.findPath(res).orElseThrow(()->new IOException("Missing authored fluid texture "+id));
        byte[] image=read(png,MAX_FILE);
        if(image.length<24||ByteBuffer.wrap(image).getLong()!=0x89504e470d0a1a0aL||ByteBuffer.wrap(image).getInt(12)!=0x49484452)throw new IOException("Not an original PNG "+id);
        int width=ByteBuffer.wrap(image).getInt(16),height=ByteBuffer.wrap(image).getInt(20);
        if(width<1||width>MAX_TEXTURE_SIZE||height<width||height%width!=0||height/width>MAX_FRAMES)throw new IOException("Unsupported original fluid strip size "+id);
        Path metadata=c.findPath(res+".mcmeta").orElse(null);byte[] meta=metadata==null?null:read(metadata,MAX_META);
        if(height>width&&meta==null)throw new IOException("Animated fluid strip missing authored metadata "+id);
        if(meta!=null){
            try{
                JsonObject root=JsonParser.parseString(new String(meta,java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject();
                if(!root.keySet().equals(Set.of("animation")))throw new IllegalArgumentException("Unsupported source texture metadata keys");
                JsonObject animation=root.getAsJsonObject("animation");
                if(!Set.of("frametime").containsAll(animation.keySet())||animation.has("frametime")&&(!animation.get("frametime").isJsonPrimitive()||!animation.get("frametime").getAsJsonPrimitive().isNumber()||!animation.get("frametime").getAsString().matches("[1-9][0-9]{0,2}")))throw new IllegalArgumentException("Unsupported source animation timing");
            }catch(RuntimeException malformed){throw new IOException("Unsupported authored fluid animation "+id,malformed);}
        }
        String digest;
        try{MessageDigest hash=MessageDigest.getInstance("SHA-256");hash.update(image);if(meta!=null)hash.update(meta);digest=HexFormat.of().formatHex(hash.digest());}catch(java.security.NoSuchAlgorithmException e){throw new AssertionError(e);}
        Path relative=Path.of("legacybridge","textures","block","station_fluids",namespace,path+"_"+digest.substring(0,16)+".png");
        String key="legacybridge:block/station_fluids/"+namespace+"/"+path+"_"+digest.substring(0,16);
        return new Asset(id,key,image,meta,relative);
    }



    private static Asset firstFrame(Asset source)throws IOException{
        int width=ByteBuffer.wrap(source.png).getInt(16),height=ByteBuffer.wrap(source.png).getInt(20);
        if(width==height)return source;
        try(var in=new ByteArrayInputStream(source.png);var out=new ByteArrayOutputStream()){
            BufferedImage image=ImageIO.read(in);
            if(image==null||image.getWidth()!=width||image.getHeight()!=height)throw new IOException("Invalid source animation image");
            if(!ImageIO.write(image.getSubimage(0,0,width,width),"png",out))throw new IOException("Native original first frame encoder unavailable");
            String file=source.relative.getFileName().toString();
            Path path=source.relative.resolveSibling(file.substring(0,file.length()-4)+"_static.png");
            return new Asset(source.id,source.key+"_static",out.toByteArray(),null,path);
        }
    }
    private static long size(Asset asset){return (long)asset.png.length+(asset.meta==null?0:asset.meta.length);}
    private static byte[] read(Path p,int limit)throws IOException{
        if(!Files.isRegularFile(p)||Files.size(p)>limit)throw new IOException("Invalid source fluid asset size");
        try(var in=Files.newInputStream(p)){byte[] b=in.readNBytes(limit+1);if(b.length>limit)throw new IOException("Source fluid asset exceeds bound");return b;}
    }
    private static void export(Asset a)throws IOException{
        Path root=FabricPaths.gameDir().resolve("legacybridge/assets").toAbsolutePath().normalize();
        Path dst=root.resolve(a.relative).normalize();if(!dst.startsWith(root))throw new IOException("Invalid generated source fluid asset path");
        Files.createDirectories(dst.getParent());install(dst,a.png);
        if(a.meta!=null)install(dst.resolveSibling(dst.getFileName()+".mcmeta"),a.meta);
    }
    private static void install(Path p,byte[] b)throws IOException{
        if(Files.exists(p,LinkOption.NOFOLLOW_LINKS)){if(!Files.isRegularFile(p,LinkOption.NOFOLLOW_LINKS)||!Arrays.equals(read(p,MAX_FILE),b))throw new IOException("Generated source fluid asset conflict");return;}
        Files.write(p,b,StandardOpenOption.CREATE_NEW,StandardOpenOption.WRITE);
    }
}
