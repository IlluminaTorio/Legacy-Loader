package com.legacybridge.client;
import java.lang.reflect.Proxy;
import net.minecraft.client.option.GameSettings;
import net.minecraft.client.option.OptionBoolean;

public final class Legacy73RunningClient {
 private static final String KEY="staminamod.options.initialRunSetupFinished";
 private static Class<?> pending;private static boolean initialized;
 private Legacy73RunningClient(){}
 public static synchronized void defer(Class<?> main){if(pending!=null&&pending!=main)throw new IllegalStateException("Conflicting original source setup context");pending=main;}
 public static synchronized void initializeDeferred(){if(pending==null||initialized)return;Class<?> main=pending;setupOptions(main);try{Object hud=main.getField("hudManager").get(null);hud.getClass().getMethod("onInitialize").invoke(hud);initialized=true;}catch(ReflectiveOperationException e){throw new IllegalStateException("Original source HUD registration failed",e);}}
 public static void setupOptions(Class<?> main){try{
  Class<?> iface=Class.forName("jamdoggie.staminamod.config.IStaminaSettings",true,main.getClassLoader());
  var existing=GameSettings.getOption(KEY);OptionBoolean option;
  if(existing==null){option=new OptionBoolean(KEY,false);GameSettings.register(option);}else if(existing instanceof OptionBoolean b){option=b;}else throw new IllegalStateException("Source setup option key occupied");
  Object adapter=Proxy.newProxyInstance(main.getClassLoader(),new Class<?>[]{iface},(self,method,args)->{if(method.getName().equals("initialRunSetupFinished")&&method.getParameterCount()==0)return option;throw new UnsupportedOperationException("Unknown original source setup option method "+method.getName());});
  main.getField("options").set(null,adapter);
 }catch(ReflectiveOperationException e){throw new IllegalStateException("Original source setup option could not be bound",e);}}
}
