package com.legacybridge.bridge;

import com.legacybridge.BridgeRuntime;
import com.legacybridge.LegacyClassLoader;
import com.legacybridge.LegacyModContainer;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.HexFormat;


final class LegacyStationOldRegistry {
    private static final String API="net.modificationstation.stationapi.api.";
    private static final String REGISTRY_SHA="6ca953e41948dedfcd2f68c4306e3cb3faf0c948075c279fb065cf3427699dc7";
    private static final long REGISTRY_SIZE=406917L;
    private static final java.util.Map<ClassLoader,Boolean> verifiedSources=new java.util.WeakHashMap<>();
    private LegacyStationOldRegistry(){}
    static synchronized boolean verifiedRegistry(ClassLoader source){
        if(!(source instanceof LegacyClassLoader)||!LegacyStationOldToolTransform.verifiedDistributionPresent())return false;
        if(Boolean.TRUE.equals(verifiedSources.get(source)))return true;
        boolean result=verified(BridgeRuntime.ownerOfClass(API+"tag.TagFile"),source,"station-registry-api-v0",REGISTRY_SIZE,REGISTRY_SHA);
        if(result)verifiedSources.put(source,true);return result;
    }
    static boolean verifiedVanillaFix(Class<?> owner){
        if(!owner.getName().equals("net.modificationstation.stationapi.impl.vanillafix.block.VanillaBlockFixImpl")||!verifiedRegistry(owner.getClassLoader()))return false;
        return verified(BridgeRuntime.ownerOfClass(owner.getName()),owner.getClassLoader(),"station-vanilla-fix-v0",308729L,"c8dbfb5887990e7430ce9d52d04dda275f8db6500f30dffa9c7140d996b2cfcb");
    }
    private static boolean verified(LegacyModContainer owner,ClassLoader source,String id,long length,String sha){
        if(owner==null||owner.classLoader!=source||!id.equals(owner.id)||!"babric".equals(owner.kind)
                ||owner.jar==null||owner.jar.length()!=length)return false;
        try(var in=Files.newInputStream(owner.jar.toPath())) {
            var digest=MessageDigest.getInstance("SHA-256");byte[] b=new byte[32768];long count=0;
            for(int n;(n=in.read(b))!=-1;){count+=n;if(count>length)return false;digest.update(b,0,n);}
            return count==length&&sha.equals(HexFormat.of().formatHex(digest.digest()));
        }catch(java.io.IOException e){return false;}catch(java.security.NoSuchAlgorithmException e){throw new AssertionError(e);}
    }
}
