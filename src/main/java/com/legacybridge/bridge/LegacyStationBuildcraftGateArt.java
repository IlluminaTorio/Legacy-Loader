package com.legacybridge.bridge;

import com.legacybridge.*;
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.item.Item;
import net.minecraft.core.item.ItemStack;
import javax.imageio.ImageIO;
import java.io.*;
import java.nio.ByteBuffer;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.*;
import java.util.zip.ZipFile;
import java.lang.reflect.Method;
import static com.legacybridge.bridge.LegacyStationBuildcraftRecipeAccess.*;

public final class LegacyStationBuildcraftGateArt {
    private static final String GATE=ROOT+"item.GateItem",EX=ROOT+"api.transport.gate.GateExpansion",EXREG=ROOT+"api.transport.gate.GateExpansions",GROOT=ROOT+"block.entity.pipe.gate.";
    private static final String PREFIX="assets/buildcraft/stationapi/textures/item/gate/";
    private static final List<String> AUTHORED=List.of("gate_logic_and","gate_logic_or","gate_material_redstone","gate_material_iron","gate_material_gold","gate_material_diamond","gate_material_emerald","gate_material_glowstone","gate_expansion_fader","gate_expansion_light_sensor","gate_expansion_pulsar","gate_expansion_timer");
    private static final Map<String,Layer> ASSETS=new LinkedHashMap<>();
    private static final Map<Item,Object> PHYSICAL=new IdentityHashMap<>();
    private static LegacyModContainer owner;
    private static Access access;
    private static boolean prepared;
    public record Layer(String sourcePath,String nativeKey,String firstFrameKey){}
    private record Access(Class<?> gate,Class<?> expansion,Class<?> baseExpansion,Method getMaterial,Method getLogic,Method materialTag,Method logicTag,Method installed,Method id,Method expansionLookup,Method tooltip){}
    private LegacyStationBuildcraftGateArt(){}

    public static synchronized void prepare(){
        if(FabricLoader.getInstance().getEnvironmentType()!=EnvType.CLIENT)return;
        if(!prepared){
            owner=owner(GATE);if(owner==null)return;
            try{
                if(!ASSETS.isEmpty())throw new IllegalStateException("Previous original gate asset map not cleared");
                export();
                prepared=true;
                Logger.info("[stationapi] Original BuildCraft GateItem layer assets prepared="+ASSETS.size());
            }catch(IOException|RuntimeException|LinkageError failure){ASSETS.clear();owner=null;Logger.warn("[stationapi] Original gate art unavailable: "+failure);}
        }else try{export();}catch(IOException|RuntimeException failure){Logger.warn("[stationapi] Original gate art re-export failed: "+failure);}
    }
    public static synchronized void release(ClassLoader loader){
        if(owner!=null&&owner.classLoader==loader){owner=null;access=null;prepared=false;ASSETS.clear();PHYSICAL.clear();}
    }
    public static synchronized boolean binds(Item nativeItem,Object shim){
        if(!prepared||owner==null||!owner.active()||nativeItem==null||shim==null||!"buildcraft".equals(LegacyContentRegistry.ownerOfItem(nativeItem)))return false;
        try{
            if(access==null){
                var gate=type(owner,GATE);var logic=type(owner,GROOT+"GateLogic");var mat=type(owner,GROOT+"GateMaterial");
                var ex=type(owner,EX);var reg=type(owner,EXREG);var base=type(owner,GROOT+"expansion.GateExpansionBuildcraft");var ids=idType(owner);
                access=new Access(gate,ex,base,gate.getMethod("getMaterial",net.minecraft.src.ItemStack.class),gate.getMethod("getLogic",net.minecraft.src.ItemStack.class),mat.getMethod("getTag"),logic.getMethod("getTag"),gate.getMethod("getInstalledExpansions",net.minecraft.src.ItemStack.class),base.getMethod("getIdentifier"),reg.getMethod("getExpansion",ids),gate.getMethod("getTooltip",net.minecraft.src.ItemStack.class,String.class));
            }
            if(shim.getClass()!=access.gate||!(shim instanceof net.minecraft.src.Item actual)||actual.toCore()!=nativeItem)return false;
            Map<String,Object> registered=entries(idType(owner),access.gate.getField("gateItems").get(null),64);
            if(!registered.containsValue(shim))return false;
            PHYSICAL.put(nativeItem,shim);
            return true;
        }catch(ReflectiveOperationException|RuntimeException|LinkageError failure){Logger.warn("[stationapi] Original GateItem model not bound: "+failure);return false;}
    }


    public static synchronized List<Layer> layers(ItemStack stack){
        if(stack==null||owner==null||!owner.active()||access==null||!PHYSICAL.containsKey(stack.getItem()))return List.of();
        try{
            var view=net.minecraft.src.ItemStack.of(stack.copy());
            if(view.getItem()!=PHYSICAL.get(stack.getItem()))return List.of();
            var logic=access.getLogic.invoke(null,view);var material=access.getMaterial.invoke(null,view);
            List<Layer> out=new ArrayList<>();
            out.add(require("gate_logic_"+access.logicTag.invoke(logic)));
            if(material!=null)out.add(require("gate_material_"+access.materialTag.invoke(material)));
            if(!(access.installed.invoke(null,view) instanceof Set<?> expansions)||expansions.size()>64)return List.of();
            for(Object expansion:expansions){
                if(expansion==null||!access.expansion.isInstance(expansion)||!access.baseExpansion.isInstance(expansion)||expansion.getClass().getClassLoader()!=owner.classLoader||BridgeRuntime.ownerOfClass(expansion.getClass().getName())!=owner)continue;
                Object raw=access.id.invoke(expansion);
                String name=id(idType(owner),raw);
                if(access.expansionLookup.invoke(null,raw)!=expansion)continue;
                Layer layer=ASSETS.get("gate_expansion_"+path(name));if(layer!=null)out.add(layer);
            }
            return List.copyOf(out);
        }catch(ReflectiveOperationException|RuntimeException|LinkageError malformed){return List.of();}
    }



    public static synchronized List<String> tooltip(ItemStack stack){
        if(stack==null||owner==null||!owner.active()||access==null||!PHYSICAL.containsKey(stack.getItem()))return List.of();
        try{
            var view=net.minecraft.src.ItemStack.of(stack.copy());Object source=PHYSICAL.get(stack.getItem());
            if(view.getItem()!=source)return List.of();
            String name=stack.getDisplayName();
            if(!(access.tooltip.invoke(source,view,name) instanceof String[] lines)||lines.length<1||lines.length>66||!Objects.equals(lines[0],name))return List.of();
            List<String> extra=new ArrayList<>();
            for(int i=1;i<lines.length;i++)if(lines[i]!=null&&!lines[i].isBlank()&&lines[i].length()<=2048)extra.add(lines[i]);
            return List.copyOf(extra);
        }catch(ReflectiveOperationException|RuntimeException|LinkageError malformed){return List.of();}
    }
    private static Layer require(String name){Layer found=ASSETS.get(name);if(found==null)throw new IllegalArgumentException("Unregistered source gate layer "+name);return found;}
    private static void export()throws IOException {
        Map<String,Layer> projected=new LinkedHashMap<>();
        try(ZipFile zip=new ZipFile(owner.jar)){
            for(String name:AUTHORED){
                String file=PREFIX+name+".png";byte[] png=read(zip,file,65536),meta=zip.getEntry(file+".mcmeta")==null?null:read(zip,file+".mcmeta",4096);
                if(png.length<24||ByteBuffer.wrap(png).getLong()!=0x89504e470d0a1a0aL||ByteBuffer.wrap(png).getInt(12)!=0x49484452)throw new IOException("Malformed original gate PNG "+file);
                int w=ByteBuffer.wrap(png).getInt(16),h=ByteBuffer.wrap(png).getInt(20);
                if((w!=16&&w!=32)||h<w||h%w!=0||h/w>64||h>w&&meta==null)throw new IOException("Unsupported original gate strip "+file);
                String digest;
                try{MessageDigest sha=MessageDigest.getInstance("SHA-256");sha.update(png);if(meta!=null)sha.update(meta);digest=HexFormat.of().formatHex(sha.digest()).substring(0,16);}
                catch(java.security.NoSuchAlgorithmException impossible){throw new AssertionError(impossible);}
                String path="station_gate/"+name+"_"+digest;
                write(path+".png",png);if(meta!=null)write(path+".png.mcmeta",meta);
                String key="legacybridge:item/"+path,first=key;
                if(h>w){
                    var image=ImageIO.read(new ByteArrayInputStream(png));if(image==null||image.getWidth()!=w||image.getHeight()!=h)throw new IOException("Invalid original gate animation");
                    var buffer=new ByteArrayOutputStream();if(!ImageIO.write(image.getSubimage(0,0,w,w),"png",buffer))throw new IOException("PNG encoder absent");
                    write(path+"_static.png",buffer.toByteArray());first=key+"_static";
                }
                projected.put(name,new Layer(file,key,first));
            }
        }
        ASSETS.clear();ASSETS.putAll(projected);
    }
    private static byte[] read(ZipFile z,String path,int bound)throws IOException{
        var e=z.getEntry(path);if(e==null||e.isDirectory()||e.getSize()<0||e.getSize()>bound)throw new IOException("Missing/oversized original gate layer "+path);
        try(var in=z.getInputStream(e)){byte[] b=in.readNBytes(bound+1);if(b.length!=e.getSize()||b.length>bound)throw new IOException("Invalid original gate layer "+path);return b;}
    }
    private static void write(String path,byte[] bytes)throws IOException{
        Path root=FabricPaths.gameDir().resolve("legacybridge/assets/legacybridge/textures/item").toAbsolutePath().normalize();
        Path dst=root.resolve(path).normalize();if(!dst.startsWith(root))throw new IOException("Invalid source gate alias");
        Files.createDirectories(dst.getParent());
        if(Files.exists(dst,LinkOption.NOFOLLOW_LINKS)){
            if(!Files.isRegularFile(dst,LinkOption.NOFOLLOW_LINKS)||Files.size(dst)!=bytes.length||!Arrays.equals(Files.readAllBytes(dst),bytes))throw new IOException("Conflicting source gate alias");
        }else Files.write(dst,bytes,StandardOpenOption.CREATE_NEW,StandardOpenOption.WRITE);
    }
}
