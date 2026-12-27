package com.legacybridge.bridge;

import com.legacybridge.BridgeRuntime;
import com.legacybridge.LegacyBabricFabricContainer;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.fabricmc.loader.api.entrypoint.EntrypointContainer;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;




public final class LegacyBabricEntrypoints {
    private static volatile State active;
    private LegacyBabricEntrypoints() {}

    private record State(ClassLoader loader, List<Declaration> entries) {}
    static final class Declaration {
        final BabricBridge.BabricMod mod;
        final LegacyBabricFabricContainer provider;
        final String key, name;
        final ClassLoader loader;
        private Object instance;
        private Throwable error;
        Declaration(BabricBridge.BabricMod mod, LegacyBabricFabricContainer provider,
                    String key, String name, ClassLoader loader) {
            this.mod=mod; this.provider=provider; this.key=key; this.name=name; this.loader=loader;
        }
        synchronized Object instance() { return instance; }
        synchronized Object get(Class<?> type) {
            if(error!=null) throw new IllegalStateException("Legacy entrypoint failed: "+mod.id+":"+name,error);
            try {
                if(instance==null) {
                    if(!provider.ownsClass(name)) throw new IllegalArgumentException("Entrypoint not owned by provider");
                    ClassLoader previous=Thread.currentThread().getContextClassLoader();
                    Thread.currentThread().setContextClassLoader(loader);
                    BridgeRuntime.pushOwner(provider.legacyContainer());
                    try {
                        Class<?> klass=Class.forName(name,true,loader);
                        if(klass.getClassLoader()!=loader||!type.isAssignableFrom(klass))
                            throw new IllegalArgumentException("Wrong legacy entrypoint type: "+name);
                        instance=klass.getDeclaredConstructor().newInstance();
                    }finally{
                        BridgeRuntime.popOwner();
                        Thread.currentThread().setContextClassLoader(previous);
                    }
                }
                return type.cast(instance);
            } catch(Throwable failure) {
                if(failure instanceof VirtualMachineError v)throw v;
                if(failure instanceof ThreadDeath d)throw d;
                error=failure;
                mod.fail(key+":"+name,String.valueOf(failure));
                throw new IllegalStateException("Legacy entrypoint failed: "+mod.id+":"+name,failure);
            }
        }



        boolean gcapi3Alias() {
            if(!key.equals("gcapi")||!provider.ownsClass(name))return false;
            try {
                Class<?> klass=Class.forName(name,false,loader);if(klass.getClassLoader()!=loader)return false;
                boolean modern=false;
                for(var field:klass.getDeclaredFields())for(var a:field.getDeclaredAnnotations()){
                    String annotation=a.annotationType().getName();
                    if(annotation.equals("net.glasslauncher.mods.api.gcapi.api.GConfig"))return false;
                    if(annotation.equals("net.glasslauncher.mods.gcapi3.api.ConfigRoot"))modern=true;
                }
                return modern;
            }catch(RuntimeException|ReflectiveOperationException|LinkageError bad){return false;}
        }
        boolean visible(FabricLoader loader) {
            return loader.getModContainer(mod.id).orElse(null)==provider;
        }
    }

    public static synchronized void install(ClassLoader shared,List<BabricBridge.BabricMod> ordered,
            Map<BabricBridge.BabricMod,? extends ModContainer> providers) {
        if(shared==null){active=null;return;}
        List<Declaration> declarations=new ArrayList<>();
        for(var m:ordered) {
            if(!(providers.get(m) instanceof LegacyBabricFabricContainer provider)||!m.applies())continue;
            for(var group:m.entrypoints.entrySet()) {
                String key=group.getKey();
                if(key.equals("main")||key.equals("client")||key.equals("server")||key.equals("preLaunch"))continue;
                for(String name:group.getValue()) {
                    if(!name.matches("[A-Za-z_$][A-Za-z0-9_$]*(\\.[A-Za-z_$][A-Za-z0-9_$]*)*"))continue;
                    declarations.add(new Declaration(m,provider,key,name,shared));
                }
            }
        }
        active=new State(shared,List.copyOf(declarations));
    }

    public static synchronized void clear(ClassLoader loader) {
        State state=active;
        if(state!=null&&state.loader==loader)active=null;
    }

    static List<Declaration> declarations(ClassLoader loader) {
        State state=active;
        return state!=null&&state.loader==loader?state.entries:List.of();
    }

    public static <T> List<EntrypointContainer<T>> getEntrypointContainers(FabricLoader fabric,
            String key,Class<T> type) {
        List<EntrypointContainer<T>> nativeEntries=fabric.getEntrypointContainers(key,type);
        State state=active;
        if(state==null)return nativeEntries;
        List<EntrypointContainer<T>> result=new ArrayList<>(nativeEntries);
        for(Declaration declaration:state.entries) {
            if(!declaration.visible(fabric))continue;
            boolean alias=declaration.gcapi3Alias()&&fabric.getModContainer("gcapi3").orElse(null) instanceof LegacyBabricFabricContainer;
            if(alias?!key.equals("gcapi3"):!declaration.key.equals(key))continue;
            result.add(new EntrypointContainer<T>() {
                @Override public T getEntrypoint(){return type.cast(declaration.get(type));}
                @Override public ModContainer getProvider(){return declaration.provider;}
                @Override public String getDefinition(){return declaration.name;}
            });
        }
        return List.copyOf(result);
    }
}
