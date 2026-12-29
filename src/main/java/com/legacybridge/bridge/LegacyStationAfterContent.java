package com.legacybridge.bridge;

import com.legacybridge.BridgeRuntime;
import com.legacybridge.LegacyClassLoader;
import com.legacybridge.LegacyModContainer;
import com.legacybridge.Logger;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.Collections;
import java.util.HexFormat;
import java.util.Set;
import java.util.WeakHashMap;



public final class LegacyStationAfterContent {
    private static final String API="net.modificationstation.stationapi.api.";
    private static final String EVENT=API+"event.registry.AfterBlockAndItemRegisterEvent";
    private static final Set<ClassLoader> ATTEMPTED=Collections.newSetFromMap(new WeakHashMap<>());
    private LegacyStationAfterContent(){}


    public static int stockAchievementId(String sourceId){
        return 5242880+switch(sourceId){
            case "open_inventory"->0;case "mine_wood"->1;case "craft_workbench"->2;case "craft_pickaxe"->3;
            case "craft_furnace"->4;case "acquire_iron"->5;case "craft_hoe"->6;case "craft_bread"->7;
            case "craft_cake"->8;case "craft_stone_pickaxe"->9;case "cook_fish"->10;case "craft_rail"->11;
            case "craft_sword"->12;case "kill_enemy"->13;case "kill_cow"->14;case "fly_pig"->15;
            default->throw new IllegalArgumentException("Unreviewed source stock achievement "+sourceId);
        };
    }
    static boolean verifiedModule(ClassLoader source,String type,String id,long length,String sha){
        if(!(source instanceof LegacyClassLoader)||!LegacyStationToolTransform.verifiedDistributionPresent())return false;
        LegacyModContainer owner=BridgeRuntime.ownerOfClass(type);
        if(owner==null||owner.classLoader!=source||!id.equals(owner.id)||!"babric".equals(owner.kind)||owner.jar==null||owner.jar.length()!=length)return false;
        try(var in=Files.newInputStream(owner.jar.toPath())){
            var digest=MessageDigest.getInstance("SHA-256");byte[] b=new byte[32768];long count=0;
            for(int n;(n=in.read(b))!=-1;){count+=n;if(count>length)return false;digest.update(b,0,n);}
            return count==length&&sha.equals(HexFormat.of().formatHex(digest.digest()));
        }catch(java.io.IOException e){return false;}catch(java.security.NoSuchAlgorithmException e){throw new AssertionError(e);}
    }
    public static synchronized void dispatch(){
        ClassLoader source=LegacyClassLoader.sharedOrNull();
        if(source==null||ATTEMPTED.contains(source)||!verifiedModule(source,EVENT,"station-items-v0",341285L,"5848ee7fe70dd85015962423b1b2fb2881787c18d7f24add438c5c7658560e4f"))return;
        ATTEMPTED.add(source);
        ClassLoader previous=Thread.currentThread().getContextClassLoader();Thread.currentThread().setContextClassLoader(source);
        try{
            LegacyStationBlockItems.complete();
            LegacyStationRecipeTags.begin();
            Class<?> type=Class.forName(EVENT,true,source),station=Class.forName(API+"StationAPI",true,source);
            Class<?> eventBase=Class.forName("net.mine_diver.unsafeevents.Event",true,source),busType=Class.forName("net.mine_diver.unsafeevents.EventBus",true,source);
            if(type.getClassLoader()!=source||station.getClassLoader()!=source)throw new IllegalStateException("Foreign Station registry completion event");
            Object bus=station.getField("EVENT_BUS").get(null);var factory=type.getMethod("builder");
            Object builder=factory.invoke(null),event=factory.getReturnType().getMethod("build").invoke(builder);
            if(busType.getMethod("post",eventBase).invoke(bus,event)!=event)throw new IllegalStateException("Original Station registry completion event result mismatch");
            Logger.info("[stationapi] Original AfterBlockAndItemRegisterEvent dispatched");
        }catch(ReflectiveOperationException|RuntimeException|LinkageError failure){
            Logger.error("[stationapi] Original AfterBlockAndItemRegisterEvent incomplete",failure);
        }finally{
            try{LegacyStationEffects.install(source);}catch(ReflectiveOperationException|RuntimeException|LinkageError failure){Logger.error("[stationapi] Original entity effect registry unavailable",failure);}
            LegacyStationRecipeTags.end();Thread.currentThread().setContextClassLoader(previous);
        }
    }
}
