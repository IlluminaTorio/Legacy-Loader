package com.legacybridge.bridge;

import com.legacybridge.BridgeRuntime;
import com.legacybridge.LegacyClassLoader;
import com.legacybridge.LegacyModContainer;
import java.io.IOException;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.src.EnumToolMaterial;




public final class LegacyStationToolMaterials {
    private static final String API="net.modificationstation.stationapi.api.item.tool.";
    private static final String MODULE="station-tools-api-v1";
    private static final String SHA="7b6051795fcac12402bcb50a01603ef8d53f50aa90ffbc77131240890c6f32e3";
    private static final long LENGTH=243583L;
    private static final class Session {
        final Class<?> level;
        final Map<EnumToolMaterial,Object> levels=new IdentityHashMap<>();
        Session(Class<?> level){this.level=level;}
    }
    private static final Map<ClassLoader,Session> sessions=new IdentityHashMap<>();
    private LegacyStationToolMaterials(){}

    private static boolean verified(LegacyModContainer owner,ClassLoader loader){
        if(owner==null||owner.classLoader!=loader||!MODULE.equals(owner.id)||!"babric".equals(owner.kind)
                ||owner.jar==null||owner.jar.length()!=LENGTH)return false;
        try(var in=Files.newInputStream(owner.jar.toPath())){
            var digest=MessageDigest.getInstance("SHA-256");byte[] b=new byte[32768];long count=0;
            for(int n;(n=in.read(b))!=-1;){count+=n;if(count>LENGTH)return false;digest.update(b,0,n);}
            return count==LENGTH&&SHA.equals(HexFormat.of().formatHex(digest.digest()));
        }catch(IOException e){return false;}catch(NoSuchAlgorithmException e){throw new AssertionError(e);}
    }



    private static synchronized Session session(Class<?> caller){
        ClassLoader source=caller.getClassLoader();
        if(!(source instanceof LegacyClassLoader))throw new IllegalArgumentException("Not an original StationAPI source caller");
        Session s=sessions.get(source);if(s!=null)return s;
        try{
            Class<?> level=Class.forName(API+"ToolLevel",false,source);
            LegacyModContainer owner=BridgeRuntime.ownerOfClass(level.getName());
            if(level.getClassLoader()!=source||level.isInterface()||!verified(owner,source))
                throw new IllegalStateException("No reviewed original StationAPI alpha.6.5 tools module");
            s=new Session(level);sessions.put(source,s);return s;
        }catch(ReflectiveOperationException e){throw new IllegalStateException("Original StationAPI ToolLevel unavailable",e);}
    }



    public static EnumToolMaterial create(String name,int ordinal,int level,int uses,float speed,int damage,Class<?> sourceFactory){
        if(!sourceFactory.getName().equals(API+"ToolMaterialFactory"))throw new IllegalArgumentException("Unexpected source material factory");
        session(sourceFactory);
        return new EnumToolMaterial(name,ordinal,level,uses,speed,damage);
    }
    public static synchronized EnumToolMaterial set(EnumToolMaterial material,Object level,Class<?> caller){
        java.util.Objects.requireNonNull(material);Session s=session(caller);
        if(level!=null&&!s.level.isInstance(level))throw new IllegalArgumentException("Foreign StationAPI ToolLevel");
        if(level==null)s.levels.remove(material);else s.levels.put(material,level);
        return material;
    }
    public static synchronized Object get(EnumToolMaterial material,Class<?> caller){
        java.util.Objects.requireNonNull(material);return session(caller).levels.get(material);
    }
    public static synchronized void release(ClassLoader source){sessions.remove(source);}
}
