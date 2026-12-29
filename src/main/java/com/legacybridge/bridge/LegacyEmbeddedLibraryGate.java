package com.legacybridge.bridge;

import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.util.Set;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.LanguageAdapter;
import net.fabricmc.loader.api.LanguageAdapterException;
import net.fabricmc.loader.api.ModContainer;
import net.fabricmc.loader.api.metadata.ModOrigin;

public final class LegacyEmbeddedLibraryGate implements LanguageAdapter {
    private static final Set<String> IDS=Set.of("dragonfly");
    public static boolean needed(String id) {
        if(!IDS.contains(id))return false;
        for(ModContainer mod:FabricLoader.getInstance().getAllMods()) {
            String owner=mod.getMetadata().getId();
            if(owner.equals(id)||owner.equals("legacybridge"))continue;
            for(var dep:mod.getMetadata().getDependencies())
                if(dep.getKind().isPositive()&&dep.getModId().equals(id))return true;
        }
        return false;
    }
    @Override public <T> T create(ModContainer mod,String value,Class<T> type)throws LanguageAdapterException {
        String id=mod.getMetadata().getId();
        if(!IDS.contains(id)||mod.getOrigin().getKind()!=ModOrigin.Kind.NESTED
                ||!"legacybridge".equals(mod.getOrigin().getParentModId()))
            throw new LanguageAdapterException("Invalid bundled legacy library entrypoint: "+id);
        if(needed(id)) {
            if("dragonfly".equals(id)&&!FabricLoader.getInstance().isModLoaded("halplibe"))
                throw new LanguageAdapterException("The active legacy DragonFly compatibility API requires HalpLibe; install its BTA 8.0.1 release.");
            return LanguageAdapter.getDefault().create(mod,value,type);
        }
        if(!type.isInterface())throw new LanguageAdapterException("Unexpected inactive legacy library entrypoint type: "+type);
        for(var method:type.getMethods())if(Modifier.isAbstract(method.getModifiers())&&method.getReturnType()!=void.class)
            throw new LanguageAdapterException("Unexpected non-void inactive legacy library entrypoint: "+method);
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(),new Class<?>[]{type},(proxy,method,args)-> {
            if(method.getDeclaringClass()==Object.class)return switch(method.getName()) {
                case "toString" -> "Inactive LL library "+id;
                case "hashCode" -> System.identityHashCode(proxy);
                case "equals" -> proxy==args[0];
                default -> throw new UnsupportedOperationException(method.getName());
            };
            return null;
        }));
    }
}
