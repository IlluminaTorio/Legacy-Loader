package com.legacybridge.client;

import com.legacybridge.*;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.TickType;
import net.minecraft.client.Minecraft;
import net.minecraft.src.FutureTickHook;
import java.lang.ref.WeakReference;
import java.util.concurrent.CopyOnWriteArrayList;



public final class FutureClientTicks {
    private FutureClientTicks(){}
    private static final FMLCommonHandler FML=FMLCommonHandler.instance();
    private static final class Subscription {
        final FutureTickHook hook;
        final boolean gui,clock;
        final LegacyModContainer owner;
        Subscription(FutureTickHook hook,boolean gui,boolean clock) {
            this.hook=hook;this.gui=gui;this.clock=clock;
            owner=BridgeRuntime.owner(hook.getClass().getClassLoader());
        }
    }
    private static final CopyOnWriteArrayList<Subscription> subscriptions=new CopyOnWriteArrayList<>();
    private static volatile boolean hasClock,hasFrame;
    private static WeakReference<Object> previousWorld=new WeakReference<>(null);
    private static WeakReference<Object> previousScreen=new WeakReference<>(null);
    private static void refresh(){
        hasClock=subscriptions.stream().anyMatch(s->s.clock);
        hasFrame=subscriptions.stream().anyMatch(s->!s.clock);
    }
    public static boolean hasClockHooks(){return hasClock;}
    public static boolean hasFrameHooks(){return hasFrame || FML.hasTickHandlers();}
    public static synchronized void register(FutureTickHook hook,boolean gui,boolean enable,boolean clock){
        subscriptions.removeIf(s->s.hook==hook && s.gui==gui);
        if(enable)subscriptions.add(new Subscription(hook,gui,clock));
        refresh();
    }
    private static synchronized void retire(Subscription old){

        if(subscriptions.remove(old))refresh();
    }
    private static void dispatch(Minecraft game,boolean clock,float partial){
        if(game==null || Boolean.getBoolean("legacybridge.notickhooks"))return;
        for(var s:subscriptions){
            if(s.clock!=clock || !subscriptions.contains(s))continue;
            if(s.owner!=null&&!s.owner.active()){retire(s);continue;}
            if(s.gui ? game.currentScreen==null : game.thePlayer==null || game.currentWorld==null)continue;
            if(clock && !s.gui && game.isGamePaused && !game.isMultiplayerWorld())continue;
            Thread thread=Thread.currentThread();
            var tccl=thread.getContextClassLoader();
            if(s.owner!=null)BridgeRuntime.pushOwner(s.owner);
            try{
                thread.setContextClassLoader(s.hook.getClass().getClassLoader());
                boolean keep=s.gui ? s.hook.ll$futureGuiTick(partial,game,LegacyInvTweaksViews.screen(game))
                                   : s.hook.ll$futureGameTick(partial,game);
                if(clock)LegacyTicker.completedClientCallback(s.hook,s.gui);
                if(!keep)retire(s);
            }catch(RuntimeException|LinkageError failure){
                retire(s);
                String key=s.hook.getClass().getName()+(s.gui?".onTickInGUI":".onTickInGame");
                if(s.owner!=null){s.owner.status="partial";s.owner.failures.put(key,failure.toString());}
                Logger.error("[future] disabled "+key,failure);
            }finally{
                if(s.owner!=null)BridgeRuntime.popOwner();
                thread.setContextClassLoader(tccl);
            }
        }
    }
    public static void clock(Minecraft game) {
        if(hasClock && game!=null)dispatch(game,true,game.timer==null?0F:game.timer.partialTicks);
    }
    public static void client(Minecraft game,boolean start){
        if(!FML.hasTickHandlers())return;
        if(start && previousWorld.get()!=game.currentWorld){
            previousWorld=new WeakReference<>(game.currentWorld);
            if(game.currentWorld!=null){
                FML.tick(TickType.WORLDLOAD,true,game.currentWorld);
                FML.tick(TickType.WORLDLOAD,false,game.currentWorld);
            }
        }
        FML.tick(TickType.CLIENT,start);
    }
    public static void frame(Minecraft game,boolean start,float partial){
        if(FML.hasTickHandlers()){
            if(start && previousScreen.get()!=game.currentScreen){
                previousScreen=new WeakReference<>(game.currentScreen);
                if(game.currentScreen!=null){
                    FML.tick(TickType.GUILOAD,true,game.currentScreen);
                    FML.tick(TickType.GUILOAD,false,game.currentScreen);
                }
            }
            FML.tick(TickType.RENDER,start,partial);
            if(game.currentScreen!=null)FML.tick(TickType.GUI,start,partial,game.currentScreen);
        }
        if(!start && hasFrame)dispatch(game,false,partial);
    }
}
