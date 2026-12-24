package com.legacybridge;

import java.nio.file.*;
import java.util.HexFormat;
import java.security.MessageDigest;
import java.util.zip.ZipFile;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.enums.EnumSleepStatus;

                                                                            
                                                                      
public final class LegacyRefreshingBedsCompat {
    private LegacyRefreshingBedsCompat(){}
    private static volatile boolean active;
    private static volatile int healAmount=20;
    private static boolean source(ZipFile z,String n,String hash)throws Exception{
        var e=z.getEntry(n);
        return e!=null&&hash.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(LegacyArchiveLayout.readClass(z,e))));
    }
    public static boolean activate(LegacyModContainer c){
        if(c==null||!"refreshing_beds_b173".equals(c.id)||c.jar==null)return false;
        try(var z=new ZipFile(c.jar)){
            if(!source(z,"ve.class","53e9aad0e94be3ecdf3744184cdd4707f683329e68d10583d640334d0031a788")
                ||!source(z,"PropertyReader.class","f72696b628646aed69245637a7154b3402170c909e4cf1371b02da47717271cc"))return false;
            healAmount=readAmount();
            active=true;
            Logger.info("[RefreshingBeds] exact source base edit active; Heal Amount="+healAmount);
            return true;
        }catch(Exception|LinkageError err){return false;}
    }
    private static int readAmount(){
        try{
            Path parent=FabricPaths.gameDir().resolve("RefreshingBeds"),p=parent.resolve("RefreshingBeds.properties");
            if(Files.isSymbolicLink(parent)||Files.isSymbolicLink(p))return 20;
            Files.createDirectories(parent);
            if(Files.exists(p)&&(!Files.isRegularFile(p)||Files.size(p)>65536))return 20;
            if(Files.exists(p))for(String line:Files.readAllLines(p,java.nio.charset.StandardCharsets.ISO_8859_1)){
                if(line.startsWith("Heal Amount")&&line.contains("=")){
                    double val=Double.parseDouble(line.substring(line.indexOf('=')+1).trim());
                    return Double.isFinite(val)&&val>=0?(int)val:20;
                }
            }
            Files.writeString(p,"\nHeal Amount = 20\n# How much health will be restored from sleeping (Default 20)\n",StandardOpenOption.CREATE,StandardOpenOption.APPEND);
        }catch(Exception ignored){}
        return 20;
    }
    public static boolean active(){return active;}
    public static void onSuccessfulBed(Player player,EnumSleepStatus status){
        if(!active||status!=EnumSleepStatus.OK||player==null||player.world==null||player.world.isClientSide)return;
                                                                                 
        int health=player.getHealth(),max=player.getMaxHealth();
        if(health<20&&health<max)player.heal(Math.min(healAmount,max-health));
    }
}
