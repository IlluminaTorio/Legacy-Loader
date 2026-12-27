package com.legacybridge;

import java.nio.file.*;
import java.util.HexFormat;
import java.security.MessageDigest;
import java.util.zip.ZipFile;
import net.minecraft.core.entity.*;
import net.minecraft.core.entity.animal.*;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.*;


public final class LegacyMangoAnimalCompat {
    private static volatile boolean milk,gliding;
    private static volatile LegacyModContainer chickenOwner;
    private LegacyMangoAnimalCompat(){}
    public static boolean activate(LegacyModContainer c){
        if(c==null||c.jar==null)return false;
        try(var z=new ZipFile(c.jar)){
            for(String name:new String[]{"xt.class","ww.class"}){
                var e=z.getEntry(name);if(e==null)continue;
                String sha=HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(LegacyArchiveLayout.readClass(z,e)));
                if(name.equals("xt.class")&&sha.equals("d94ae96d929786d5318ae5fd7653712ba92c8157a4b95e8959a71f6ef8f94013")){
                    milk=true;Logger.info("[MangoPack] exact MilkSquid gameplay active");return true;
                }
                if(name.equals("ww.class")&&sha.equals("8db9e8c47f4fef592a4001da6f75845109a4824b01e3d88d5f162d0abfbf22d9")){
                    gliding=true;chickenOwner=c;Logger.info("[MangoPack] exact ChickenGliding gameplay active");return true;
                }
            }
        }catch(Exception|LinkageError err){return false;}
        return false;
    }
    public static boolean milking(Mob mob,Player p){
        if(!milk||!(mob instanceof MobSquid))return false;
        ItemStack held=p.getHeldItem();
        if(held==null||held.getItem()!=Items.BUCKET_IRON||!ItemBucket.STATE_EMPTY.equals(ItemBucket.getState(held))||ItemBucket.getCharges(held)!=0)return false;
        return ItemBucket.useBucket(held,p,p.world,ItemBucket.STATE_MILK);
    }
    public static boolean enabledChicken(){return gliding;}
    public static boolean interacts(MobChicken c,Player p){
        if(!gliding||!c.isAlive()||p==null||!p.isAlive())return false;
        if(p.getPassenger()!=null&&p.getPassenger()!=c)return false;
        if(c.vehicle!=null&&c.vehicle!=p)return false;
        if(c.vehicle==p){
            c.startRiding(null);
            c.xd=p.xd*4.0;c.yd=p.yd+0.5;c.zd=p.zd*4.0;
        }else{
            c.startRiding(p);
            if(c.vehicle!=p)return false;
            c.playHurtSound();
        }
        return true;
    }
    public static void tick(Mob m){
        if(!gliding||!(m instanceof MobChicken)||!(m.vehicle instanceof Player p))return;
        if(p.removed||!p.isAlive()){m.startRiding(null);return;}
        m.xRot=p.xRot;
        if(!p.onGround){
            if(p.yd<0){p.yd*=0.5;p.fallDistance=0;}
            else if(p.yd>0.10000000149011612&&p.yd<0.5)p.yd*=1.2000000476837158;
        }
    }
    public static void knock(Mob m,Entity attacker){
        if(!gliding||!(m instanceof MobChicken)||!(m.vehicle instanceof Player p)||p!=attacker)return;
        p.xd=Math.max(-5,Math.min(5,p.xd*2.5));p.yd=0.5;p.zd=Math.max(-5,Math.min(5,p.zd*2.5));
    }
    public static boolean held(Entity e){return gliding&&e instanceof MobChicken&&e.vehicle instanceof Player;}
    public static void writeAssets(Path root){
        if(chickenOwner==null)return;
        try(var z=new ZipFile(chickenOwner.jar)){
            for(String name:new String[]{"chickenheld.png","duck.png","duckheld.png"}){
                var e=z.getEntry("mob/"+name);if(e==null)continue;
                var dest=root.resolve("legacybridge/textures/entity/mango_glider").resolve(name);
                Files.createDirectories(dest.getParent());try(var in=z.getInputStream(e)){Files.copy(in,dest,StandardCopyOption.REPLACE_EXISTING);}
            }
            LegacyContentRegistry.registerNamespace("legacybridge");
        }catch(Exception e){Logger.warn("[MangoPack] glider source art: "+e);}
    }
}
