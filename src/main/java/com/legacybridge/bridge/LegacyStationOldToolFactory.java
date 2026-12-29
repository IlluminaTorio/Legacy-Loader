package com.legacybridge.bridge;

import com.legacybridge.BridgeRuntime;
import com.legacybridge.LegacyClassLoader;
import com.legacybridge.LegacyModContainer;
import net.minecraft.src.EnumToolMaterial;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.*;




public final class LegacyStationOldToolFactory {
    private static final String API="net.modificationstation.stationapi.api.item.tool.";
    private static final String SHA="d9124fee5378830800cc6bd915734362ebe04bc8d11d3c197a224254b76afed7";
    private static final long LENGTH=237450L;
    private static final Map<ClassLoader,List<EnumToolMaterial>> sessions=new IdentityHashMap<>();
    private LegacyStationOldToolFactory(){}
    private static boolean verified(LegacyModContainer owner,ClassLoader source){
        if(owner==null||owner.classLoader!=source||!"station-tools-api-v1".equals(owner.id)||!"babric".equals(owner.kind)
                ||owner.jar==null||owner.jar.length()!=LENGTH)return false;
        try(var in=Files.newInputStream(owner.jar.toPath())) {
            var digest=MessageDigest.getInstance("SHA-256");byte[] b=new byte[32768];long count=0;
            for(int n;(n=in.read(b))!=-1;){count+=n;if(count>LENGTH)return false;digest.update(b,0,n);}
            return count==LENGTH&&SHA.equals(HexFormat.of().formatHex(digest.digest()));
        }catch(java.io.IOException e){return false;}catch(java.security.NoSuchAlgorithmException e){throw new AssertionError(e);}
    }
    private static List<EnumToolMaterial> table(Class<?> caller){
        ClassLoader source=caller.getClassLoader();if(!(source instanceof LegacyClassLoader))throw new IllegalArgumentException("Not a StationAPI source caller");
        var materialTable=sessions.get(source);if(materialTable!=null)return materialTable;
        try{
            Class<?> type=Class.forName(API+"ToolMaterialFactory",false,source);
            if(type.getClassLoader()!=source||!verified(BridgeRuntime.ownerOfClass(type.getName()),source))
                throw new IllegalStateException("No reviewed original StationAPI alpha.1.1 tools module");


            materialTable=new ArrayList<>(Arrays.asList(EnumToolMaterial.values()));sessions.put(source,materialTable);return materialTable;
        }catch(ReflectiveOperationException e){throw new IllegalStateException("Original alpha.1.1 material factory unavailable",e);}
    }
    public static synchronized EnumToolMaterial create(String name,int level,int uses,float speed,int damage,Class<?> sourceFactory){
        if(!sourceFactory.getName().equals(API+"ToolMaterialFactory"))throw new IllegalArgumentException("Unexpected source material factory");
        List<EnumToolMaterial> t=table(sourceFactory);
        var material=new EnumToolMaterial(name,t.size(),level,uses,speed,damage);
        t.add(material);return material;
    }
    public static synchronized EnumToolMaterial[] values(Class<?> caller){return table(caller).toArray(EnumToolMaterial[]::new);}
    public static synchronized EnumToolMaterial valueOf(String name,Class<?> caller){
        Objects.requireNonNull(name,"Name is null");var t=table(caller);


        for(int i=t.size()-1;i>=0;i--)if(name.equals(t.get(i).name()))return t.get(i);
        throw new IllegalArgumentException("No enum constant "+EnumToolMaterial.class.getName()+"."+name);
    }
    public static synchronized void release(ClassLoader source){sessions.remove(source);}
}
