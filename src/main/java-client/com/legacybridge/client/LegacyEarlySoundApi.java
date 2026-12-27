package com.legacybridge.client;
public final class LegacyEarlySoundApi {
    public static void addSound(String ns,String path){
        if(!ns.matches("[a-z0-9_-]+")||!path.matches("[a-z0-9_./-]+")||path.contains(".."))throw new IllegalArgumentException("Invalid legacy sound");
        if(LegacyEarlySoundApi.class.getClassLoader().getResource("assets/"+ns+"/sounds/"+path)==null)throw new IllegalStateException("Missing migrated sound "+ns+":"+path);
    }
}
