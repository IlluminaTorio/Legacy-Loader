package com.legacybridge.bridge;

import com.legacybridge.BridgeRuntime;
import com.legacybridge.LegacyBabricFabricContainer;
import com.legacybridge.LegacyModContainer;
import com.legacybridge.Logger;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.ArgumentTypeString;
import com.mojang.brigadier.builder.ArgumentBuilderLiteral;
import com.mojang.brigadier.builder.ArgumentBuilderRequired;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.net.command.CommandSource;
import net.minecraft.server.net.command.ConsoleCommandSource;
import java.lang.reflect.*;
import java.util.*;




public final class LegacyRetroConsole {
    private static final String BASE="com.matthewperiut.retrocommands.";
    private static final String MAIN=BASE+"RetroCommands";
    private static final String CHAT=BASE+"util.RetroChatUtil";
    private static final String SHARED=BASE+"util.SharedCommandSource";
    private static final String COMMAND=BASE+"api.Command";


    private static final Set<String> CONSOLE_IMPLEMENTATIONS=Set.of(BASE+"command.extra.Mods",BASE+"command.extra.WhoAmI",BASE+"command.extra.Mobs",BASE+"command.extra.Id");
    private LegacyRetroConsole(){}
    private static boolean console(CommandSource source){return source instanceof ConsoleCommandSource&&source.hasAdmin();}
    public static void register(CommandDispatcher<CommandSource> dispatcher){
        var found=FabricLoader.getInstance().getModContainer("retrocommands").orElse(null);
        if(!(found instanceof LegacyBabricFabricContainer provider))return;
        var owner=provider.legacyContainer();
        if(!owner.active()||!owner.failures.isEmpty()||!owner.entryClasses.contains(MAIN)||!LegacyRetroConsoleTransform.verified(owner.jar)||
                !provider.ownsClass(CHAT)||!provider.ownsClass(SHARED)||!provider.ownsClass(COMMAND))return;
        ClassLoader previous=Thread.currentThread().getContextClassLoader();
        BridgeRuntime.pushOwner(owner);
        try{
            Thread.currentThread().setContextClassLoader(owner.classLoader);
            Class<?> chat=Class.forName(CHAT,true,owner.classLoader),shared=Class.forName(SHARED,true,owner.classLoader),type=Class.forName(COMMAND,true,owner.classLoader);
            var plan=new Plan(owner,chat.getField("commands"),type.getMethod("name"),type.getMethod("needsPermissions"),
                    shared.getConstructor(Object.class),chat.getMethod("handleCommand",shared,String.class,boolean.class));
            var names=new LinkedHashMap<String,Object>();var duplicates=new HashSet<String>();
            for(Object command:plan.commands()){
                String name=plan.commandName(command);
                if(name==null||!name.matches("[a-z][a-z0-9_.-]{0,63}")||name.equals("help"))continue;
                if(names.putIfAbsent(name,command)!=null)duplicates.add(name);
            }
            int count=0;
            for(var entry:names.entrySet()){
                String name=entry.getKey();Object command=entry.getValue();
                if(duplicates.contains(name)||!CONSOLE_IMPLEMENTATIONS.contains(command.getClass().getName())||!provider.ownsClass(command.getClass().getName())||plan.privileged(command)||dispatcher.getRoot().getChild(name)!=null)continue;
                dispatcher.register(ArgumentBuilderLiteral.<CommandSource>literal(name).requires(LegacyRetroConsole::console)
                        .executes(c->plan.execute(name,"",command,c.getSource()))
                        .then(ArgumentBuilderRequired.<CommandSource,String>argument("arguments",ArgumentTypeString.greedyString())
                                .executes(c->plan.execute(name,ArgumentTypeString.getString(c,"arguments"),command,c.getSource()))));
                count++;
            }
            if(count>0)Logger.info("[retrocommands] Native dedicated console registry: "+count+" verified console source command(s), existing native names preserved");
        }catch(ReflectiveOperationException|RuntimeException|LinkageError failure){Logger.warn("[retrocommands] Native console registry unavailable: "+failure);}
        finally{Thread.currentThread().setContextClassLoader(previous);BridgeRuntime.popOwner();}
    }
    private record Plan(LegacyModContainer owner,Field registry,Method name,Method permissions,Constructor<?> source,Method handle){
        List<?> commands()throws IllegalAccessException{
            Object list=registry.get(null);if(!(list instanceof List<?> actual)||actual.size()>4096)throw new IllegalStateException("Unexpected source command registry");
            return new ArrayList<>(actual);
        }
        String commandName(Object c)throws ReflectiveOperationException{return c==null?null:(String)name.invoke(c);}
        boolean privileged(Object c)throws ReflectiveOperationException{return (Boolean)permissions.invoke(c);}
        int execute(String literal,String arguments,Object expected,CommandSource nativeSource){
            if(!console(nativeSource)||arguments==null||arguments.length()>4096||arguments.indexOf('\n')>=0||arguments.indexOf('\r')>=0||arguments.indexOf('\0')>=0)return 0;
            ClassLoader previous=Thread.currentThread().getContextClassLoader();BridgeRuntime.pushOwner(owner);
            try{
                Thread.currentThread().setContextClassLoader(owner.classLoader);
                if(!owner.active())return 0;
                Object selected=null;
                for(Object c:commands())if(literal.equals(commandName(c))){if(selected!=null)return 0;selected=c;}
                if(selected!=expected||privileged(selected))return 0;
                Object actualSource=source.newInstance(nativeSource);
                return Boolean.TRUE.equals(handle.invoke(null,actualSource,literal+(arguments.isEmpty()?"":" "+arguments),nativeSource.hasAdmin()))?1:0;
            }catch(ReflectiveOperationException|RuntimeException|LinkageError failure){
                Throwable cause=failure instanceof InvocationTargetException t&&t.getCause()!=null?t.getCause():failure;
                if(cause instanceof VirtualMachineError v)throw v;if(cause instanceof ThreadDeath d)throw d;
                Logger.warn("[retrocommands] Original console command failed: "+cause);nativeSource.sendMessage("Legacy command failed: "+cause.getClass().getSimpleName());return 0;
            }finally{Thread.currentThread().setContextClassLoader(previous);BridgeRuntime.popOwner();}
        }
    }
}
