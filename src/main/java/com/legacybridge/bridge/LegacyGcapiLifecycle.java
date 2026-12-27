package com.legacybridge.bridge;

import com.legacybridge.LegacyBabricFabricContainer;
import com.legacybridge.Logger;
import net.fabricmc.loader.api.ModContainer;

import java.io.InputStream;
import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;




public final class LegacyGcapiLifecycle {
    private static final String CORE="net.glasslauncher.mods.gcapi3.impl.GCCore";
    private static final String SHA="521fd621dd3aede2132fa06572e3493cd2dc99e453cc5a1fde79aee9f37c639f";
    private LegacyGcapiLifecycle() {}

    public static void initialize(ClassLoader shared,List<BabricBridge.BabricMod> ordered,
            Map<BabricBridge.BabricMod,? extends ModContainer> providers) {
        if(shared==null)return;
        initializeOld(shared,ordered,providers);
        for(var m:ordered) {
            if(!"gcapi3".equals(m.id)||!m.entrypoints.getOrDefault("preLaunch",List.of()).contains(CORE)
                    ||!(providers.get(m) instanceof LegacyBabricFabricContainer provider))continue;
            ClassLoader previous=Thread.currentThread().getContextClassLoader();
            Thread.currentThread().setContextClassLoader(shared);
            try {
                if(!verified(m)||!provider.ownsClass(CORE)) {
                    Logger.warn("[gcapi3] Unknown GCAPI3 preLaunch build; original late hook not run");
                    return;
                }
                Class<?> core=Class.forName(CORE,true,shared);
                if(core.getClassLoader()!=shared)throw new IllegalStateException("GCAPI3 core outside shared loader");
                Field loaded=core.getDeclaredField("loaded");loaded.setAccessible(true);
                if(loaded.getBoolean(null))return;
                Object actual=core.getDeclaredConstructor().newInstance();
                core.getMethod("onPreLaunch").invoke(actual);
                if(!loaded.getBoolean(null))throw new IllegalStateException("Original GCAPI3 loadConfigs did not finish");

                @SuppressWarnings("unchecked")
                Class<? extends Annotation> root=(Class<? extends Annotation>)Class.forName(
                        "net.glasslauncher.mods.gcapi3.api.ConfigRoot",false,shared);
                Map<?,?> configs=(Map<?,?>)core.getField("MOD_CONFIGS").get(null);
                Class<?> rootEntry=Class.forName("net.glasslauncher.mods.gcapi3.impl.ConfigRootEntry",false,shared);
                var handler=rootEntry.getMethod("configCategoryHandler");
                var container=rootEntry.getMethod("modContainer");
                handler.setAccessible(true);container.setAccessible(true);
                for(var entry:LegacyBabricEntrypoints.declarations(shared)){
                    boolean alias=entry.gcapi3Alias();
                    if((!gcapiKey(entry.key)&&!alias)||entry.instance()==null)continue;
                    if(entry.key.equals("gcapi3")||alias) {
                        int roots=0;boolean ok=true;
                        for(Field f:entry.instance().getClass().getDeclaredFields()) {
                            Annotation annotation=f.getAnnotation(root);
                            if(annotation==null)continue;
                            roots++;
                            String key=entry.mod.id+":"+root.getMethod("value").invoke(annotation);
                            Object config=configs.get(key);
                            if(config==null||container.invoke(config)!=entry.provider||handler.invoke(config)==null) {
                                ok=false;entry.mod.fail("gcapi3:"+entry.name,"Original config root not initialized: "+key);
                            }
                        }
                        if(!ok||roots==0)continue;
                    }
                    entry.mod.successful.add(entry.key+":"+entry.name);
                }
                for(var owner:ordered)for(String key:List.of("gcapi","gcapi3","gcapi3:factory_provider","gcapi3:presave","gcapi3:postload")){
                    List<String> expected=owner.entrypoints.get(key);
                    if(expected!=null&&!expected.isEmpty()&&expected.stream().allMatch(name->owner.successful.contains(key+":"+name))
                            &&"Custom entrypoint provider unavailable".equals(owner.unsupported.get("entrypoint:"+key)))
                        owner.unsupported.remove("entrypoint:"+key);
                }
                m.successful.add(CORE);
                if(m.entrypoints.get("preLaunch").size()==1
                        &&"Custom entrypoint provider unavailable".equals(m.unsupported.get("entrypoint:preLaunch")))
                    m.unsupported.remove("entrypoint:preLaunch");
                Logger.info("[gcapi3] Original configuration lifecycle complete: "+configs.size()+" roots");
            } catch(Throwable t) {
                Throwable cause=t instanceof InvocationTargetException&&t.getCause()!=null?t.getCause():t;
                if(cause instanceof VirtualMachineError v)throw v;
                if(cause instanceof ThreadDeath d)throw d;
                m.fail("gcapi3:preLaunch",String.valueOf(cause));
                Logger.error("[gcapi3] Original configuration lifecycle failed: "+cause,cause);
            }finally{Thread.currentThread().setContextClassLoader(previous);}
            return;
        }
    }

    static void initializeOld(ClassLoader shared,List<BabricBridge.BabricMod> ordered,
            Map<BabricBridge.BabricMod,? extends ModContainer> providers) {
        if(!LegacyStationOldFields.verifiedStation(ordered))return;
        final String old="net.glasslauncher.mods.api.gcapi.impl.GCCore";
        for(var m:ordered){
            if(!"gcapi".equals(m.id)||!m.entrypoints.getOrDefault("preLaunch",List.of()).contains(old)||!(providers.get(m) instanceof LegacyBabricFabricContainer provider))continue;
            ClassLoader previous=Thread.currentThread().getContextClassLoader();Thread.currentThread().setContextClassLoader(shared);
            try{
                if(m.jar==null||m.jar.length()!=201941L||!"b227f59e7e2f3cd6b0f23aaf9dc3d59b045ad4e3b1487c90f1733a75c7469c21".equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(java.nio.file.Files.readAllBytes(m.jar.toPath()))))||!provider.ownsClass(old))return;
                Class<?> core=Class.forName(old,true,shared);if(core.getClassLoader()!=shared)throw new IllegalStateException("old GCAPI core ownership mismatch");
                Field loaded=core.getDeclaredField("loaded");loaded.setAccessible(true);if(loaded.getBoolean(null))return;
                core.getMethod("onPreLaunch").invoke(core.getDeclaredConstructor().newInstance());
                if(!loaded.getBoolean(null))throw new IllegalStateException("Old GCAPI original configs incomplete");
                Map<?,?> configs=(Map<?,?>)core.getField("MOD_CONFIGS").get(null);
                @SuppressWarnings("unchecked") Class<? extends Annotation> root=(Class<? extends Annotation>)Class.forName("net.glasslauncher.mods.api.gcapi.api.GConfig",false,shared);
                Class<?> tuple=Class.forName("uk.co.benjiweber.expressions.tuple.BiTuple",false,shared);
                Class<?> identifier=Class.forName("net.modificationstation.stationapi.api.util.Identifier",false,shared);
                for(var entry:LegacyBabricEntrypoints.declarations(shared)){
                    if(entry.instance()==null||entry.gcapi3Alias())continue;
                    if(entry.key.equals("gcapi")){
                        int roots=0;boolean ok=true;
                        for(Field f:entry.instance().getClass().getDeclaredFields()){
                            Annotation ann=f.getAnnotation(root);if(ann==null)continue;roots++;
                            Object id=identifier.getMethod("of",String.class).invoke(null,entry.mod.id+":"+root.getMethod("value").invoke(ann));Object pair=configs.get(id);
                            if(pair==null||tuple.getMethod("two").invoke(pair)==null||!(tuple.getMethod("one").invoke(pair) instanceof net.fabricmc.loader.api.entrypoint.EntrypointContainer<?> ec)||ec.getProvider()!=entry.provider){ok=false;entry.mod.fail("gcapi:"+entry.name,"Original old config root not initialized: "+id);}
                        }
                        if(!ok||roots==0)continue;
                    }else if(!entry.key.equals("gcapi:factory_provider"))continue;
                    entry.mod.successful.add(entry.key+":"+entry.name);
                }
                for(var owner:ordered)for(String key:List.of("gcapi","gcapi:factory_provider")){
                    List<String> expected=owner.entrypoints.get(key);if(expected!=null&&!expected.isEmpty()&&expected.stream().allMatch(name->owner.successful.contains(key+":"+name))&&"Custom entrypoint provider unavailable".equals(owner.unsupported.get("entrypoint:"+key)))owner.unsupported.remove("entrypoint:"+key);
                }
                m.successful.add(old);if(m.entrypoints.get("preLaunch").size()==1&&"Custom entrypoint provider unavailable".equals(m.unsupported.get("entrypoint:preLaunch")))m.unsupported.remove("entrypoint:preLaunch");
                Logger.info("[gcapi] Original 1.2.0 config lifecycle complete: "+configs.size()+" roots");
            }catch(Throwable t){Throwable cause=t instanceof InvocationTargetException&&t.getCause()!=null?t.getCause():t;if(cause instanceof VirtualMachineError v)throw v;if(cause instanceof ThreadDeath d)throw d;m.fail("gcapi:preLaunch",String.valueOf(cause));Logger.error("[gcapi] Original 1.2.0 config lifecycle failed: "+cause,cause);}
            finally{Thread.currentThread().setContextClassLoader(previous);}return;
        }
    }

    private static boolean gcapiKey(String key) {
        return key.equals("gcapi3")||key.equals("gcapi3:factory_provider")||key.equals("gcapi3:presave")||key.equals("gcapi3:postload");
    }
    private static boolean verified(BabricBridge.BabricMod m)throws Exception {
        if(m.jar==null||m.jar.length()<=0||m.jar.length()>16L*1024*1024)return false;
        MessageDigest hash=MessageDigest.getInstance("SHA-256");
        try(InputStream in=java.nio.file.Files.newInputStream(m.jar.toPath())) {
            byte[] buffer=new byte[16384];
            for(int n;(n=in.read(buffer))!=-1;)hash.update(buffer,0,n);
        }
        return SHA.equals(HexFormat.of().formatHex(hash.digest()));
    }
}
