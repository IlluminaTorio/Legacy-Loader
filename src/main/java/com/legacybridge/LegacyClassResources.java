package com.legacybridge;

import java.io.InputStream;
import java.net.URL;

                                                                        
                                                                          
                                                                             
                                                                    
public final class LegacyClassResources {
    private LegacyClassResources(){}
    public static URL getResource(Class<?> anchor,String request){
        if(anchor==null||request==null)return null;
        if(anchor.getName().equals("net.minecraft.client.Minecraft")&&request.startsWith("/")){
            LegacyModContainer owner=BridgeRuntime.owner(null);
            String normalized=LegacyResources.normalize(request);
            if(owner!=null&&normalized!=null&&owner.classLoader instanceof LegacyClassLoader loader){
                URL own=loader.resourceFrom(owner.loadedJar,normalized);
                if(own!=null)return own;
            }
        }
        return anchor.getResource(request);
    }
    public static InputStream getResourceAsStream(Class<?> anchor,String request){
        if(anchor==null||request==null)return null;
        if(!anchor.getName().equals("net.minecraft.client.Minecraft")||!request.startsWith("/"))return anchor.getResourceAsStream(request);
        try{return LegacyResources.open(getResource(anchor,request));}
        catch(java.io.IOException ex){return null;}
    }
}
