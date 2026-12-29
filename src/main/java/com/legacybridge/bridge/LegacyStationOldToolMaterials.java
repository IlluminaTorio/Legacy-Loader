package com.legacybridge.bridge;

import com.legacybridge.BridgeRuntime;
import com.legacybridge.LegacyClassLoader;
import com.legacybridge.LegacyModContainer;
import net.minecraft.src.EnumToolMaterial;
import java.lang.reflect.*;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.*;



public final class LegacyStationOldToolMaterials {
    private static final String API="net.modificationstation.stationapi.api.";
    private static final String FAST="it.unimi.dsi.fastutil.objects.";
    private static final String SHA="d9124fee5378830800cc6bd915734362ebe04bc8d11d3c197a224254b76afed7";
    private static final long LENGTH=237450L;
    private static final Map<ClassLoader,Session> sessions=new IdentityHashMap<>();
    private LegacyStationOldToolMaterials(){}
    private static boolean verified(LegacyModContainer owner,ClassLoader source){
        if(owner==null||owner.classLoader!=source||!"station-tools-api-v1".equals(owner.id)||!"babric".equals(owner.kind)
                ||owner.jar==null||owner.jar.length()!=LENGTH)return false;
        try(var in=Files.newInputStream(owner.jar.toPath())) {
            var digest=MessageDigest.getInstance("SHA-256");byte[] b=new byte[32768];long count=0;
            for(int n;(n=in.read(b))!=-1;){count+=n;if(count>LENGTH)return false;digest.update(b,0,n);}
            return count==LENGTH&&SHA.equals(HexFormat.of().formatHex(digest.digest()));
        }catch(java.io.IOException e){return false;}catch(java.security.NoSuchAlgorithmException e){throw new AssertionError(e);}
    }
    private static final class Material {
        final Set<EnumToolMaterial> parents;
        final Object view;
        Object tag;
        @SuppressWarnings("unchecked") Material(Session s) throws ReflectiveOperationException {
            parents=(Set<EnumToolMaterial>)s.referenceSet.newInstance();
            view=s.unmodifiable.invoke(null,parents);
        }
    }
    private static final class Session {
        final Constructor<?> referenceSet;
        final Method unmodifiable,tagOf,registryKey;
        final Object registry;
        final Class<?> identifier;
        final Set<Object> allTags;
        final Map<EnumToolMaterial,Material> materials=new IdentityHashMap<>();
        @SuppressWarnings("unchecked") Session(ClassLoader source, Class<?> materialApi) throws ReflectiveOperationException {
            Class<?> reference=Class.forName(FAST+"ReferenceSet",false,source);
            referenceSet=Class.forName(FAST+"ReferenceOpenHashSet",true,source).getConstructor();
            unmodifiable=Class.forName(FAST+"ReferenceSets",true,source).getMethod("unmodifiable",reference);
            identifier=Class.forName(API+"util.Identifier",false,source);
            var registryType=Class.forName(API+"registry.BlockRegistry",true,source);
            var tag=Class.forName(API+"tag.TagKey",false,source);
            var key=Class.forName(API+"registry.RegistryKey",false,source);
            if(identifier.getClassLoader()!=source||registryType.getClassLoader()!=source||tag.getClassLoader()!=source)
                throw new IllegalStateException("Foreign alpha.1.1 source types");
            registry=registryType.getField("INSTANCE").get(null);registryKey=registryType.getMethod("getKey");
            tagOf=tag.getMethod("of",key,identifier);
            allTags=(Set<Object>)materialApi.getField("ALL_TOOL_MATERIAL_TAGS").get(null);
        }
        Material material(EnumToolMaterial m) {
            Objects.requireNonNull(m);var a=materials.get(m);if(a!=null)return a;
            try{a=new Material(this);materials.put(m,a);return a;}catch(ReflectiveOperationException e){throw fail(e);}
        }

    }
    private static RuntimeException fail(ReflectiveOperationException e){
        if(e instanceof InvocationTargetException x){Throwable cause=x.getCause();if(cause instanceof RuntimeException r)return r;if(cause instanceof Error error)throw error;}
        return new IllegalStateException("Original alpha.1.1 material API unavailable",e);
    }
    private static synchronized Session session(Class<?> caller){
        ClassLoader source=caller.getClassLoader();if(!(source instanceof LegacyClassLoader))throw new IllegalArgumentException("Not a StationAPI source caller");
        Session s=sessions.get(source);if(s!=null)return s;
        try{
            Class<?> api=Class.forName(API+"item.tool.StationToolMaterial",false,source);
            if(api.getClassLoader()!=source||!verified(BridgeRuntime.ownerOfClass(api.getName()),source))
                throw new IllegalStateException("No reviewed original StationAPI alpha.1.1 tools module");
            s=new Session(source,api);sessions.put(source,s);return s;
        }catch(ReflectiveOperationException e){throw fail(e);}
    }
    public static synchronized EnumToolMaterial inherit(EnumToolMaterial m,EnumToolMaterial[] parents,Class<?> caller){
        Collections.addAll(session(caller).material(m).parents,parents);return m;
    }
    public static synchronized EnumToolMaterial requireTag(EnumToolMaterial m,Object id,Class<?> caller){
        Session s=session(caller);Material a=s.material(m);
        if(id!=null&&!s.identifier.isInstance(id))throw new IllegalArgumentException("Foreign Station tag identifier");
        try{
            if(a.tag!=null)s.allTags.remove(a.tag);
            a.tag=s.tagOf.invoke(null,s.registryKey.invoke(s.registry),id);
            s.allTags.add(a.tag);return m;
        }catch(ReflectiveOperationException e){throw fail(e);}
    }
    public static synchronized Object parents(EnumToolMaterial m,Class<?> caller){return session(caller).material(m).view;}
    public static synchronized Object tag(EnumToolMaterial m,Class<?> caller){return session(caller).material(m).tag;}
    public static synchronized boolean matches(EnumToolMaterial m,Object state,Class<?> caller){
        Session s=session(caller);s.material(m);
        try{
            ClassLoader source=caller.getClassLoader();if(!LegacyStationOldRegistry.verifiedRegistry(source))throw new IllegalStateException("No reviewed old tag registry");
            Class<?> type=Class.forName(API+"block.BlockState",false,source),tag=Class.forName(API+"tag.TagKey",false,source);
            if(!type.isInstance(state))throw new IllegalArgumentException("Foreign Station block state");
            Method in=type.getMethod("isIn",tag);boolean restricted=false;
            for(Object t:s.allTags)if(Boolean.TRUE.equals(in.invoke(state,t))){restricted=true;break;}
            return !restricted||matches0(s,m,state,in,Collections.newSetFromMap(new IdentityHashMap<>()));
        }catch(ReflectiveOperationException e){throw fail(e);}
    }


    private static boolean matches0(Session s,EnumToolMaterial m,Object state,Method in,Set<EnumToolMaterial> visiting)throws ReflectiveOperationException{
        Material a=s.material(m);if(a.tag==null)return false;if(Boolean.TRUE.equals(in.invoke(state,a.tag)))return true;
        if(!visiting.add(m))throw new IllegalStateException("Cyclic Station tool material inheritance");
        try{for(var p:a.parents)if(matches0(s,p,state,in,visiting))return true;return false;}finally{visiting.remove(m);}
    }
    public static synchronized void release(ClassLoader source){sessions.remove(source);}
}
