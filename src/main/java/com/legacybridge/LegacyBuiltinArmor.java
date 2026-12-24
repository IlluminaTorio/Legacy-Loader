package com.legacybridge;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.util.helper.DamageType;

                                                                         
                                                                          
                                                              
public final class LegacyBuiltinArmor {
    private LegacyBuiltinArmor(){}
    public record Profile(String owner,String originalClass,String originalName,float combat,float blast,float fire,float fall,String mode,int originalDurability){
        public float value(DamageType type){
            return type==DamageType.COMBAT?combat/100f:type==DamageType.BLAST?blast/100f:type==DamageType.FIRE?fire/100f:type==DamageType.FALL?fall/100f:0;
        }
        public boolean charge(){return mode.equals("nano")||mode.equals("quantum");}
        public boolean utility(){return mode.equals("utility");}
    }
    private static final Map<String,Profile> PROFILES=load();
    private static String key(String owner,String name){return owner+"\t"+LegacyConfigManager.normalizeMatchName(name).replaceAll("[^\\p{L}\\p{N}]","");}
    private static Map<String,Profile> load(){
        Map<String,Profile> out=new HashMap<>();
        try(var in=LegacyBuiltinArmor.class.getResourceAsStream("/legacybridge/builtin-armor.tsv")){
            if(in==null)return out;
            try(var r=new BufferedReader(new InputStreamReader(in,StandardCharsets.UTF_8))){
                for(String line;(line=r.readLine())!=null;){
                    if(line.startsWith("#")||line.isBlank())continue;String[] f=line.split("\\t",-1);
                    if(f.length!=10)throw new IOException("invalid armor row "+line);
                    Profile p=new Profile(f[0],f[1],f[2],Float.parseFloat(f[3]),Float.parseFloat(f[4]),Float.parseFloat(f[5]),Float.parseFloat(f[6]),f[7],Integer.parseInt(f[8]));
                    String id=key(p.owner,p.originalName);Profile old=out.put(id,p);
                    if(old!=null&&!old.equals(p))throw new IOException("duplicate armor row "+line);
                    for(String alias:f[9].split("\\|"))if(!alias.isBlank()){
                        Profile prior=out.putIfAbsent(key(p.owner,alias),p);if(prior!=null&&!prior.equals(p))throw new IOException("ambiguous armor alias "+alias);
                    }
                }
            }
        }catch(Exception e){throw new IllegalStateException("Builtin armor data",e);}
        return Map.copyOf(out);
    }
    public static boolean damageType(DamageType type){return type==DamageType.COMBAT||type==DamageType.BLAST||type==DamageType.FIRE||type==DamageType.FALL;}
    public static Profile profile(String owner,Object item){
        if(!(item instanceof net.minecraft.src.Item shim)||shim.itemName==null)return null;
        if("trivia".equals(owner)&&BridgeRuntime.ownerOfClass("mod_Aether")!=null)owner="aether";
        if(owner==null)return null;
        Profile p=PROFILES.get(key(owner,shim.itemName));
        if(p==null&&shim.itemName.startsWith("item."))p=PROFILES.get(key(owner,shim.itemName.substring(5)));
        if(p==null||!item.getClass().getName().equals(p.originalClass))return null;
                                                                         
                                                                              
                                                                             
                                                                             
        var patch=LegacyConfigManager.builtinArmorFor(owner,p.originalClass,p.originalName,
                shim.itemName,shim.itemName.startsWith("item.")?shim.itemName.substring(5):shim.itemName);
        if(patch==null)return p;
        return new Profile(p.owner,p.originalClass,p.originalName,patch.combat,patch.blast,patch.fire,patch.fall,p.mode,p.originalDurability);
    }
    public static Profile profile(net.minecraft.core.item.Item item){
        return profile(LegacyArmorBridge.owningModId(item),item);
    }
    public static boolean hasDirect(Player p){
        if(p==null)return false;
        for(var s:p.inventory.armorInventory)if(s!=null){
            var custom=LegacyArmorBridge.patchedStatsFor(LegacyArmorBridge.owningModId(s.getItem()),s.getItem());
            if(custom!=null&&custom.directPiecePercent)return true;
            if(custom==null&&profile(s.getItem())!=null)return true;
        }
        return false;
    }
    public static float direct(Profile profile,ItemStack stack,DamageType type,boolean wear){
        float v=profile.value(type);if(v<=0||stack==null)return v;
        int max=stack.getMaxDamage(),d=stack.getMetadata();
        if(profile.charge()){
            if(max>0&&d>=max-1)return type==DamageType.FALL?0:profile.mode.equals("quantum")?.08f:.04f;
            return v;
        }
        if(!wear||max<=0)return v;
        float frac=profile.mode.equals("zanite")?(float)d/max:(float)(max-d)/max;
        return v*Math.max(.05f,Math.min(1,frac));
    }
                                                                       
                                                                      
                                                                    
    public static boolean handleChargeDamage(Player p,int nativeDamage,int rawDamage){
        boolean special=false,quantumChest=false;
        for(int i=0;i<p.inventory.armorInventory.length;i++){
            ItemStack s=p.inventory.armorInventory[i];if(s==null)continue;Profile q=profile(s.getItem());
            if(q==null)continue;
            if(q.charge()||q.utility())special=true;
            if(i==1&&q.mode.equals("quantum")&&s.getMetadata()<s.getMaxDamage()-1)quantumChest=true;
        }
        if(!special)return false;
        int chargeDamage=quantumChest?rawDamage*2/3:rawDamage;
        for(int i=0;i<p.getNumArmorSlots();i++){
            var slot=p.getArmorSlotByIndex(i);if(slot==null)continue;var s=p.getItemInArmorSlot(slot);if(s==null)continue;Profile q=profile(s.getItem());
            if(q!=null&&q.utility())continue;
            if(q!=null&&q.charge()){
                if(chargeDamage>0&&s.getMaxDamage()>0)s.setMetadata(Math.min(s.getMaxDamage()-1,s.getMetadata()+chargeDamage));
            }else if(nativeDamage>0)p.damageArmor(nativeDamage,slot);
        }
        return true;
    }
}
