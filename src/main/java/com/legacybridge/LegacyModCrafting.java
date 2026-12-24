package com.legacybridge;
import net.minecraft.core.entity.player.Player;
import net.minecraft.src.ItemStack;
                                                                            
                                                                                   
public final class LegacyModCrafting {
 private static final java.util.Set<Class<?>> warned=new java.util.HashSet<>();
 private LegacyModCrafting(){}
 public static void taken(Player player,ItemStack result){
  if(player==null||result==null||result.stackSize<=0||player.world==null||com.legacybridge.bridge.LegacyEngineBridge.spIsRemote(player.world))return;
  for(var container:LegacyModManager.loaded())if(container.active())for(Object mod:container.baseMods){
   if(mod==null)continue;BridgeRuntime.pushOwner(container);try{var callback=mod.getClass().getMethod("TakenFromCrafting",Player.class,ItemStack.class);callback.invoke(mod,player,result);result.syncToBacking();}
   catch(NoSuchMethodException absent){}catch(ReflectiveOperationException|RuntimeException|LinkageError failure){if(warned.add(mod.getClass()))Logger.warn("[ModLoader] crafting callback "+mod.getClass().getName()+" "+failure);}finally{BridgeRuntime.popOwner();}
  }
 }
}
