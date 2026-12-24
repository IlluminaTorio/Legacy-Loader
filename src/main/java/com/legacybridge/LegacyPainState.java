package com.legacybridge;
                                                                                 
public final class LegacyPainState{
 private LegacyPainState(){}
 public interface MobAccess{double lb$pain();int lb$hitTime();void lb$clearPain();}
 public interface PlayerAccess{double lb$adrenaline();boolean lb$adrenalineRush();void lb$addAdrenaline(int amount);}
 public static boolean active(){for(Object mod:BridgeRuntime.REGISTERED_MODS)if(mod.getClass().getName().equals("mod_PainMod"))return true;return false;}
}
