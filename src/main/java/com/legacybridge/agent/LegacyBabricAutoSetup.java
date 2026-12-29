package com.legacybridge.agent;

import com.legacybridge.bootstrap.BabricLauncherConfig;
import java.lang.management.ManagementFactory;
import java.nio.file.*;
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;


public final class LegacyBabricAutoSetup {
 private LegacyBabricAutoSetup(){}
 public static void prepare(){
  if(Boolean.getBoolean("legacybridge.disableAutomaticBabricAgent"))return;
  try{
   var fabric=FabricLoader.getInstance();
   if(fabric.getEnvironmentType()!=EnvType.CLIENT||!fabric.getModContainer("minecraft").map(m->"8.0.1".equals(m.getMetadata().getVersion().getFriendlyString())).orElse(false))return;

   if(System.getenv("INST_DIR")==null||System.getenv("INST_MC_DIR")==null||System.getenv("INST_ID")==null)return;
   var system=ClassLoader.getSystemClassLoader();
   var impl=Class.forName("net.fabricmc.loader.impl.FabricLoaderImpl",false,system);
   var location=impl.getProtectionDomain().getCodeSource();
   if(location==null||!BabricDropInAgent.verifiedProviderGame(system,Path.of(location.getLocation().toURI()).toAbsolutePath().normalize()))return;
   var own=LegacyBabricAutoSetup.class.getProtectionDomain().getCodeSource();if(own==null)return;
   BabricLauncherConfig.prepare(fabric.getGameDir(),Path.of(own.getLocation().toURI()),ManagementFactory.getRuntimeMXBean().getInputArguments());
  }catch(Exception|LinkageError failure){

   System.err.println("[LegacyBridge] Automatic Babric setup not applied ("+failure.getClass().getSimpleName()+"); existing launcher settings kept.");
  }
 }
}
