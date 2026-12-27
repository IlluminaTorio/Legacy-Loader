package com.legacybridge.client;

import com.legacybridge.LegacyBabricFabricContainer;
import com.legacybridge.LegacyContentRegistry;
import com.legacybridge.Logger;
import com.legacybridge.bridge.BabricBridge;
import com.legacybridge.bridge.MinecraftFieldBridge;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.client.input.InputDevice;
import net.minecraft.client.option.GameSettings;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.gui.options.components.KeyBindingComponent;
import net.minecraft.client.gui.options.components.OptionsCategory;
import net.minecraft.client.gui.options.data.OptionsPages;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.lang.reflect.Method;
import java.lang.reflect.InvocationTargetException;
import java.util.*;


public final class LegacyStationKeys {
    private static final String REGISTER="net.modificationstation.stationapi.api.client.event.option.KeyBindingRegisterEvent";
    private static Plan plan;
    private static boolean attempted, registrationOk, uiInstalled, posting, keyEventsFailed;
    private static final Map<KeyBinding,net.minecraft.src.KeyBinding> custom=new IdentityHashMap<>();
    private static final List<KeyBinding> orderedKeys=new ArrayList<>();
    private record Plan(ClassLoader loader, Object bus, Method post, Method builder, Method list, Method build,
                        List<LegacyBabricFabricContainer> providers, Method keyBuilder, Method environment, Method keyBuild, Object inGame, Object inGui){}
    private LegacyStationKeys(){}

    public static void install(ClassLoader shared,List<BabricBridge.BabricMod> ordered,
                               Map<BabricBridge.BabricMod,? extends ModContainer> providers,Object bus,Class<?> busType,Class<?> eventType){
        var owner=ordered.stream().filter(m->m.applies()&&m.id.equals("station-keybindings-v0")).findFirst().orElse(null);
        if(owner==null||plan!=null)return;
        try{
            if(!(providers.get(owner) instanceof LegacyBabricFabricContainer provider)||!provider.ownsClass(REGISTER))
                throw new IllegalStateException("KeyBindingRegisterEvent ownership mismatch");
            Class<?> type=Class.forName(REGISTER,true,shared);
            if(type.getClassLoader()!=shared)throw new IllegalStateException("Original Station key event loader mismatch");
            Method builder=type.getMethod("builder");Class<?> b=builder.getReturnType();
            List<LegacyBabricFabricContainer> sources=new ArrayList<>();
            for(var mod:ordered)if(providers.get(mod) instanceof LegacyBabricFabricContainer p)sources.add(p);
            String state="net.modificationstation.stationapi.api.client.event.keyboard.KeyStateChangedEvent";
            if(!provider.ownsClass(state)||!provider.ownsClass(state+"$Environment"))throw new IllegalStateException("Original Station key-state ownership mismatch");
            Class<?> keyEvent=Class.forName(state,true,shared),env=Class.forName(state+"$Environment",true,shared);
            Method keyBuilder=keyEvent.getMethod("builder");Class<?> kb=keyBuilder.getReturnType();
            plan=new Plan(shared,bus,busType.getMethod("post",eventType),builder,b.getMethod("keyBindings",List.class),b.getMethod("build"),List.copyOf(sources),
                keyBuilder,kb.getMethod("environment",env),kb.getMethod("build"),env.getField("IN_GAME").get(null),env.getField("IN_GUI").get(null));
            owner.successful.add("stationapi:native-keybinding-plan");
        }catch(ReflectiveOperationException|RuntimeException|LinkageError failure){
            owner.fail("stationapi:keybindings",String.valueOf(failure));
            Logger.warn("[stationapi] Original key registration unavailable: "+failure);
        }
    }


    public static void register(){
        Plan p=plan;if(p==null||attempted)return;
        attempted=true;
        ClassLoader previous=Thread.currentThread().getContextClassLoader();
        try{
            Thread.currentThread().setContextClassLoader(p.loader);
            var settings=MinecraftFieldBridge.gameSettings((Object)null);
            List<net.minecraft.src.KeyBinding> source=new ArrayList<>(Arrays.asList(settings.keyBindings));
            Set<net.minecraft.src.KeyBinding> original=Collections.newSetFromMap(new IdentityHashMap<>());
            original.addAll(source);
            for(var key:source){KeyBinding actual=GameSettings.getKeyBinding(key.keyDescription);
                if(actual!=null)key.keyCode=code(actual);}
            Object b=p.builder.invoke(null);p.list.invoke(b,source);
            Object event=p.build.invoke(b);
            if(p.post.invoke(p.bus,event)!=event)throw new IllegalStateException("Unexpected original key registration result");
            Set<net.minecraft.src.KeyBinding> seen=Collections.newSetFromMap(new IdentityHashMap<>());
            List<net.minecraft.src.KeyBinding> merged=new ArrayList<>(Arrays.asList(settings.keyBindings));
            for(Object value:source){
                if(!(value instanceof net.minecraft.src.KeyBinding old)||original.contains(old)||!seen.add(old))continue;
                if(custom.size()>=256)break;
                String id=old.keyDescription;
                if(id==null||!id.matches("[A-Za-z0-9_.-]{1,160}")){
                    Logger.warn("[stationapi] Rejected invalid legacy key ID");continue;
                }
                if(GameSettings.getKeyBinding(id)!=null){
                    Logger.warn("[stationapi] Rejected duplicate legacy key: "+id);continue;
                }
                InputDevice device=old.keyCode<0?InputDevice.mouse:old.keyCode==0?null:InputDevice.keyboard;
                int code=old.keyCode<0?old.keyCode+100:old.keyCode;
                if(device!=null&&(!device.isKeyCodeValid(code)
                        ||device==InputDevice.keyboard&&(code>=org.lwjgl.input.Keyboard.KEYBOARD_SIZE||org.lwjgl.input.Keyboard.getKeyName(code)==null)
                        ||device==InputDevice.mouse&&code>=32)){Logger.warn("[stationapi] Invalid legacy key code: "+id);continue;}
                KeyBinding nativeKey=new KeyBinding(id).setDefault(device,code);
                GameSettings.register(nativeKey);
                custom.put(nativeKey,old);orderedKeys.add(nativeKey);merged.add(old);sync(nativeKey);
                String label=sourceLabel(p.providers,id);if(label!=null)LegacyContentRegistry.putTranslation(id,label);
            }
            settings.keyBindings=merged.toArray(new net.minecraft.src.KeyBinding[0]);
            registrationOk=true;
            Logger.info("[stationapi] Original KeyBindingRegisterEvent dispatched: "+custom.size()+" native bindings");
        }catch(ReflectiveOperationException|RuntimeException|LinkageError failure){
            Throwable cause=failure instanceof InvocationTargetException t&&t.getCause()!=null?t.getCause():failure;
            if(cause instanceof VirtualMachineError v)throw v;if(cause instanceof ThreadDeath d)throw d;
            Logger.error("[stationapi] Original native key registration failed",cause);
            for(var provider:p.providers)if(provider.legacyContainer().id.equals("station-keybindings-v0")){
                var mod=provider.legacyContainer();mod.failures.put("stationapi:keybindings",String.valueOf(cause));mod.status="partial";break;}
        }finally{Thread.currentThread().setContextClassLoader(previous);}
    }

    private static String sourceLabel(List<LegacyBabricFabricContainer> providers,String key){
        String label=null;
        for(var provider:providers){
            var mod=provider.legacyContainer();if(!mod.active()||!key.startsWith("key."+mod.id+"."))continue;
            try{
                var path=provider.findPath("assets/"+mod.id+"/stationapi/lang/en_US.lang");
                if(path.isEmpty()||!Files.isRegularFile(path.get())||Files.size(path.get())>1024*1024)continue;
                Properties entries=new Properties();
                try(var r=new InputStreamReader(Files.newInputStream(path.get()),StandardCharsets.UTF_8)){entries.load(r);}
                String value=entries.getProperty(key);
                if(value!=null&&!value.isBlank()&&value.length()<=256){if(label!=null&&!label.equals(value))return null;label=value;}
            }catch(java.io.IOException|RuntimeException ignored){}
        }
        return label;
    }


    public static void sync(KeyBinding key){
        var old=custom.get(key);if(old==null)return;
        InputDevice device=key.getInputDevice();
        old.keyCode=code(key);
        if(device==null)old.pressed=false;
    }

    private static int code(KeyBinding key){
        InputDevice device=key.getInputDevice();
        return device==InputDevice.keyboard?key.getKeyCode():device==InputDevice.mouse?key.getKeyCode()-100:0;
    }
    public static void tick(){
        if(orderedKeys.isEmpty())return;
        for(KeyBinding key:orderedKeys){
            var old=custom.get(key);sync(key);
            boolean held=key.isPressed();if(held&&!old.pressed)old.pressEvents++;
            old.pressed=held;
        }
    }


    public static void keyEvent(boolean gui){
        Plan p=plan;if(p==null||!registrationOk||posting||keyEventsFailed)return;
        posting=true;ClassLoader previous=Thread.currentThread().getContextClassLoader();
        try{
            int code=org.lwjgl.input.Keyboard.getEventKey();boolean held=org.lwjgl.input.Keyboard.getEventKeyState();
            for(KeyBinding nativeKey:orderedKeys)if(nativeKey.isKeyboardKey(code)){
                var old=custom.get(nativeKey);if(held&&!old.pressed)old.pressEvents++;old.pressed=held;
            }
            Thread.currentThread().setContextClassLoader(p.loader);
            Object b=p.keyBuilder.invoke(null);p.environment.invoke(b,gui?p.inGui:p.inGame);Object event=p.keyBuild.invoke(b);
            if(p.post.invoke(p.bus,event)!=event)throw new IllegalStateException("Unexpected original key-state event result");
        }catch(ReflectiveOperationException|RuntimeException|LinkageError failure){
            Throwable cause=failure instanceof InvocationTargetException t&&t.getCause()!=null?t.getCause():failure;
            if(cause instanceof VirtualMachineError v)throw v;if(cause instanceof ThreadDeath d)throw d;
            keyEventsFailed=true;Logger.error("[stationapi] Original key-state dispatch disabled after listener failure",cause);
        }finally{Thread.currentThread().setContextClassLoader(previous);posting=false;}
    }


    public static void addControls(){
        if(uiInstalled||orderedKeys.isEmpty()||OptionsPages.CONTROLS==null)return;
        OptionsCategory category=new OptionsCategory("legacybridge.station.keys");
        LegacyContentRegistry.putTranslation("legacybridge.station.keys","Legacy mod controls");
        for(KeyBinding key:orderedKeys)category.withComponent(new KeyBindingComponent(key));
        OptionsPages.CONTROLS.withComponent(category);uiInstalled=true;
        LegacyContentRegistry.applyTranslationsPublic();
    }
}
